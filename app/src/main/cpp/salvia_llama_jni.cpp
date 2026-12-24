// Salvia Offline AI — JNI bridge to llama.cpp (ggml-org/llama.cpp v0.6.0).
//
// Design notes:
//  * One model/context at a time (single product policy), guarded by a mutex.
//  * Models are opened through a caller-owned file descriptor so multi-GB GGUF
//    files are never copied into app storage: the /proc/self/fd/N path keeps
//    mmap support, with an fdopen fallback that reads through FILE*.
//  * Tokens stream to Java as complete UTF-8 text only (token pieces can split
//    code points; we buffer until a full character is available).
//  * Cancellation is a lock-free flag checked between decode steps and by the
//    context's abort callback, so a long llama_decode() can be interrupted.
//  * Xiaomi / Helio G100-Ultra (2x Cortex-A76 + 6x Cortex-A55) tuning:
//    - Flash Attention + Q8_0 KV cache (with automatic F16 fallback) halves
//      LPDDR4X bandwidth traffic and KV RAM footprint.
//    - sysfs big-core detection + sched_setaffinity pinning prevents thread
//      migration jitter when running 1..N_big worker threads.

#include <jni.h>

#include <android/log.h>

#include <algorithm>
#include <atomic>
#include <chrono>
#include <cstdio>
#include <cstring>
#include <fstream>
#include <mutex>
#include <sched.h>
#include <string>
#include <thread>
#include <type_traits>
#include <unistd.h>
#include <vector>

#include "llama.h"
#include "ggml-backend.h"
#include "mtmd.h"
#include "mtmd-helper.h"

#define LOG_TAG "SalviaLlama"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

namespace {

std::mutex              g_model_mutex;    // load/unload
std::mutex              g_generate_mutex; // serialize generation runs
llama_model *           g_model = nullptr;
llama_context *         g_ctx = nullptr;
// llama_model_load_from_file_ptr does not own the FILE*, so keep it alive while
// the model exists. Closing it immediately after load could break lazy reads.
FILE *                  g_model_file = nullptr;
uint32_t                g_ctx_size = 0;
bool                    g_ctx_req_kv_q8 = true;
std::atomic<bool>       g_ctx_actual_kv_q8{false};
std::atomic<bool>       g_ctx_pinned{false};
int                     g_ctx_threads = 0;
std::atomic<bool>       g_cancel{false};
std::atomic<bool>       g_backend_ready{false};
int                     g_last_status = 0; // 0 = completed, 1 = cancelled

// Last-run statistics: [promptTokens, promptMs, genTokens, genMs, tokensPerSec]
std::mutex              g_stats_mutex;
float                   g_stats[5] = {0, 0, 0, 0, 0};

// Token sequence currently stored in the KV cache (prompt + generated tokens)
// so consecutive chat turns only decode the new suffix. Invalidated on load,
// unload, context recreation, cancellation and errors.
std::vector<llama_token> g_prev_tokens;
bool                     g_prev_valid = false;
// Multimodal projector (mmproj) attached to the current text model. mtmd keeps
// a pointer to the model, so it MUST be freed before the model everywhere.
mtmd_context *          g_mtmd = nullptr;

struct Callbacks {
  JNIEnv *    env = nullptr;
  jobject     obj = nullptr;        // global ref for the duration of one call
  jmethodID   on_token = nullptr;   // void onToken(String)
  jmethodID   on_progress = nullptr; // void onLoadProgress(float)
};

// ---------------------------------------------------------------------------
// Compile-time SFINAE traits for llama_context_params across minor revisions
// ---------------------------------------------------------------------------

template <typename T, typename = void>
struct has_flash_attn_type : std::false_type {};
template <typename T>
struct has_flash_attn_type<T, std::void_t<decltype(std::declval<T>().flash_attn_type)>>
    : std::true_type {};

template <typename T, typename = void>
struct has_flash_attn_bool : std::false_type {};
template <typename T>
struct has_flash_attn_bool<T, std::void_t<decltype(std::declval<T>().flash_attn)>>
    : std::true_type {};

template <typename T, typename = void>
struct has_type_kv : std::false_type {};
template <typename T>
struct has_type_kv<T, std::void_t<decltype(std::declval<T>().type_k),
                                  decltype(std::declval<T>().type_v)>>
    : std::true_type {};

template <typename T>
bool configure_flash_and_kv(T & cparams, bool enable_kv_q8) {
  bool fa_enabled = false;
  if constexpr (has_flash_attn_type<T>::value) {
    cparams.flash_attn_type = enable_kv_q8
        ? LLAMA_FLASH_ATTN_TYPE_ENABLED
        : LLAMA_FLASH_ATTN_TYPE_AUTO;
    fa_enabled = enable_kv_q8;
  } else if constexpr (has_flash_attn_bool<T>::value) {
    cparams.flash_attn = enable_kv_q8;
    fa_enabled = enable_kv_q8;
  }

  if constexpr (has_type_kv<T>::value) {
    if (enable_kv_q8 && fa_enabled) {
      cparams.type_k = GGML_TYPE_Q8_0;
      cparams.type_v = GGML_TYPE_Q8_0;
      return true;
    } else {
      cparams.type_k = GGML_TYPE_F16;
      cparams.type_v = GGML_TYPE_F16;
    }
  }
  return false;
}

template <typename T>
void reset_flash_and_kv_f16(T & cparams) {
  if constexpr (has_flash_attn_type<T>::value) {
    cparams.flash_attn_type = LLAMA_FLASH_ATTN_TYPE_DISABLED;
  } else if constexpr (has_flash_attn_bool<T>::value) {
    cparams.flash_attn = false;
  }
  if constexpr (has_type_kv<T>::value) {
    cparams.type_k = GGML_TYPE_F16;
    cparams.type_v = GGML_TYPE_F16;
  }
}

// ---------------------------------------------------------------------------
// Big.LITTLE CPU topology & sched_setaffinity helper
// ---------------------------------------------------------------------------

struct BigCoreTopology {
  bool      known = false;
  int       big_count = 0;
  cpu_set_t big_mask{};
};

BigCoreTopology detect_big_core_topology() {
  static BigCoreTopology cached = []() {
    BigCoreTopology topo;
    CPU_ZERO(&topo.big_mask);
    const unsigned int hw = std::thread::hardware_concurrency();
    const int n_cores = hw > 0 ? std::min<int>(static_cast<int>(hw), CPU_SETSIZE) : 0;
    if (n_cores < 2) {
      return topo;
    }

    std::vector<long> freqs(static_cast<size_t>(n_cores), -1);
    long max_freq = -1;
    long min_freq = -1;
    for (int i = 0; i < n_cores; i++) {
      char path[96];
      snprintf(path, sizeof(path), "/sys/devices/system/cpu/cpu%d/cpufreq/cpuinfo_max_freq", i);
      std::ifstream ifs(path);
      long val = -1;
      if (ifs >> val && val > 0) {
        freqs[static_cast<size_t>(i)] = val;
        if (max_freq < 0 || val > max_freq) max_freq = val;
        if (min_freq < 0 || val < min_freq) min_freq = val;
      } else {
        return topo;
      }
    }

    if (max_freq <= 0 || min_freq == max_freq) {
      return topo;
    }

    const long threshold = static_cast<long>(static_cast<double>(max_freq) * 0.90);
    int big_cnt = 0;
    for (int i = 0; i < n_cores; i++) {
      if (freqs[static_cast<size_t>(i)] >= threshold) {
        CPU_SET(i, &topo.big_mask);
        big_cnt++;
      }
    }
    if (big_cnt > 0 && big_cnt < n_cores) {
      topo.known = true;
      topo.big_count = big_cnt;
      LOGI("detected heterogeneous CPU: %d big cores / %d total", big_cnt, n_cores);
    }
    return topo;
  }();
  return cached;
}

class AffinityScope {
public:
  AffinityScope(bool enable_pin, int gen_threads) {
    if (!enable_pin) return;
    const BigCoreTopology topo = detect_big_core_topology();
    if (!topo.known || gen_threads > topo.big_count) {
      return;
    }
    if (sched_getaffinity(0, sizeof(cpu_set_t), &saved_mask_) == 0) {
      cpu_set_t mask = topo.big_mask;
      if (sched_setaffinity(0, sizeof(cpu_set_t), &mask) == 0) {
        active_ = true;
      }
    }
  }

  ~AffinityScope() {
    if (active_) {
      sched_setaffinity(0, sizeof(cpu_set_t), &saved_mask_);
    }
  }

  bool is_pinned() const { return active_; }

private:
  cpu_set_t saved_mask_{};
  bool      active_ = false;
};

// ---------------------------------------------------------------------------
// UTF-8 helpers
// ---------------------------------------------------------------------------

// Length of the longest prefix of `s` that ends on a complete UTF-8 sequence.
size_t utf8_complete_prefix(const std::string & s) {
  const size_t n = s.size();
  if (n == 0) {
    return 0;
  }
  size_t back = 0;
  while (back < 3 && back < n && (static_cast<unsigned char>(s[n - 1 - back]) & 0xC0) == 0x80) {
    back++;
  }
  if (back == 0) {
    return n;
  }
  const unsigned char lead = static_cast<unsigned char>(s[n - 1 - back]);
  int expected = 0;
  if ((lead & 0xE0) == 0xC0) {
    expected = 2;
  } else if ((lead & 0xF0) == 0xE0) {
    expected = 3;
  } else if ((lead & 0xF8) == 0xF0) {
    expected = 4;
  } else {
    return n;
  }
  const int have = static_cast<int>(back) + 1;
  return have < expected ? n - have : n;
}

struct StringCtorCache {
  std::mutex        mutex;
  std::atomic<bool> ready{false};
  jclass            str_class = nullptr; // GlobalRef
  jmethodID         ctor = nullptr;      // <init>([BLjava/lang/String;)V
  jstring           utf8_name = nullptr; // GlobalRef to "UTF-8"
};

StringCtorCache g_str_cache;

bool ensure_string_ctor_cache(JNIEnv * env) {
  if (g_str_cache.ready.load(std::memory_order_acquire)) {
    return true;
  }
  std::lock_guard<std::mutex> lock(g_str_cache.mutex);
  if (g_str_cache.ready.load(std::memory_order_relaxed)) {
    return true;
  }
  jclass local_cls = env->FindClass("java/lang/String");
  if (local_cls == nullptr) {
    if (env->ExceptionCheck()) env->ExceptionClear();
    return false;
  }
  jmethodID ctor = env->GetMethodID(local_cls, "<init>", "([BLjava/lang/String;)V");
  if (ctor == nullptr) {
    if (env->ExceptionCheck()) env->ExceptionClear();
    env->DeleteLocalRef(local_cls);
    return false;
  }
  jstring local_utf8 = env->NewStringUTF("UTF-8");
  if (local_utf8 == nullptr) {
    if (env->ExceptionCheck()) env->ExceptionClear();
    env->DeleteLocalRef(local_cls);
    return false;
  }
  auto global_cls = static_cast<jclass>(env->NewGlobalRef(local_cls));
  auto global_utf8 = static_cast<jstring>(env->NewGlobalRef(local_utf8));
  env->DeleteLocalRef(local_cls);
  env->DeleteLocalRef(local_utf8);
  if (global_cls == nullptr || global_utf8 == nullptr) {
    if (global_cls != nullptr) env->DeleteGlobalRef(global_cls);
    if (global_utf8 != nullptr) env->DeleteGlobalRef(global_utf8);
    if (env->ExceptionCheck()) env->ExceptionClear();
    return false;
  }
  g_str_cache.str_class = global_cls;
  g_str_cache.ctor = ctor;
  g_str_cache.utf8_name = global_utf8;
  g_str_cache.ready.store(true, std::memory_order_release);
  return true;
}

jstring to_jstring_utf8(JNIEnv * env, const char * data, size_t len) {
  if (!ensure_string_ctor_cache(env)) {
    return nullptr;
  }
  const jsize byte_len = static_cast<jsize>(len);
  jbyteArray bytes = env->NewByteArray(byte_len);
  if (bytes == nullptr) {
    if (env->ExceptionCheck()) env->ExceptionClear();
    return nullptr;
  }
  if (byte_len > 0) {
    env->SetByteArrayRegion(bytes, 0, byte_len, reinterpret_cast<const jbyte *>(data));
  }
  jstring result = static_cast<jstring>(
      env->NewObject(g_str_cache.str_class, g_str_cache.ctor, bytes, g_str_cache.utf8_name));
  env->DeleteLocalRef(bytes);
  if (env->ExceptionCheck()) {
    env->ExceptionClear();
    return nullptr;
  }
  return result;
}

jstring to_jstring_utf8(JNIEnv * env, const std::string & s) {
  return to_jstring_utf8(env, s.data(), s.size());
}

// Safely converts any llama_token to its UTF-8 piece without truncating tokens > 256 bytes
// (important for multi-byte Persian sequences and long code/JSON tokens).
std::string token_to_piece_str(const llama_vocab * vocab, llama_token tok) {
  char stack_buf[256];
  const int n = llama_token_to_piece(vocab, tok, stack_buf,
                                     static_cast<int32_t>(sizeof(stack_buf)), 0, false);
  if (n > 0) {
    return std::string(stack_buf, static_cast<size_t>(n));
  }
  if (n < 0) {
    const int needed = -n;
    std::string dyn(static_cast<size_t>(needed), '\0');
    const int written = llama_token_to_piece(vocab, tok, &dyn[0], needed, 0, false);
    if (written > 0) {
      dyn.resize(static_cast<size_t>(written));
      return dyn;
    }
  }
  return std::string();
}

// Avoids double-BOS when the model's chat template already begins with the BOS token text.
bool prompt_starts_with_bos(const llama_vocab * vocab, const std::string & prompt) {
  const llama_token bos = llama_vocab_bos(vocab);
  if (bos == LLAMA_TOKEN_NULL) {
    return false;
  }
  char bos_buf[64];
  const int n = llama_token_to_piece(vocab, bos, bos_buf, static_cast<int32_t>(sizeof(bos_buf)), 0, true);
  if (n <= 0) {
    return false;
  }
  return prompt.size() >= static_cast<size_t>(n) &&
         std::memcmp(prompt.data(), bos_buf, static_cast<size_t>(n)) == 0;
}

void throw_runtime(JNIEnv * env, const std::string & msg) {
  LOGE("%s", msg.c_str());
  jclass cls = env->FindClass("java/lang/RuntimeException");
  if (cls != nullptr) {
    env->ThrowNew(cls, msg.c_str());
    env->DeleteLocalRef(cls);
  }
}

std::string jstring_to_std(JNIEnv * env, jstring js) {
  if (js == nullptr) {
    return std::string();
  }
  const char * chars = env->GetStringUTFChars(js, nullptr);
  std::string out(chars != nullptr ? chars : "");
  if (chars != nullptr) {
    env->ReleaseStringUTFChars(js, chars);
  }
  return out;
}

// ---------------------------------------------------------------------------
// llama.cpp callbacks & context lifecycle
// ---------------------------------------------------------------------------

bool abort_callback_fn(void * /*user_data*/) {
  return g_cancel.load(std::memory_order_relaxed);
}

bool progress_callback_fn(float progress, void * user_data) {
  auto * cb = static_cast<Callbacks *>(user_data);
  if (cb != nullptr && cb->env != nullptr && cb->obj != nullptr && cb->on_progress != nullptr) {
    cb->env->CallVoidMethod(cb->obj, cb->on_progress, static_cast<jfloat>(progress * 100.0f));
    if (cb->env->ExceptionCheck()) {
      cb->env->ExceptionClear();
    }
  }
  return true;
}

// Releases context, multimodal projector, model, and backing FILE* in strict
// dependency order (mtmd retains a pointer to g_model so it must be freed first).
// Caller MUST hold both g_generate_mutex and g_model_mutex.
void release_model_and_ctx_locked() {
  if (g_ctx != nullptr) {
    llama_free(g_ctx);
    g_ctx = nullptr;
  }
  g_ctx_size = 0;
  g_ctx_actual_kv_q8.store(false, std::memory_order_relaxed);
  g_ctx_pinned.store(false, std::memory_order_relaxed);
  g_ctx_threads = 0;
  if (g_mtmd != nullptr) {
    mtmd_free(g_mtmd);
    g_mtmd = nullptr;
  }
  if (g_model != nullptr) {
    llama_model_free(g_model);
    g_model = nullptr;
  }
  if (g_model_file != nullptr) {
    fclose(g_model_file);
    g_model_file = nullptr;
  }
  g_prev_tokens.clear();
  g_prev_valid = false;
}

bool ensure_context(uint32_t want_ctx,
                    uint32_t want_batch,
                    uint32_t want_ubatch,
                    int gen_threads,
                    int batch_threads,
                    bool kv_q8,
                    bool pin_big_cores) {
  const BigCoreTopology topo = detect_big_core_topology();
  const bool want_pin = pin_big_cores && topo.known && gen_threads <= topo.big_count;

  const bool need_recreate = (g_ctx == nullptr) ||
                             (g_ctx_size != want_ctx) ||
                             (g_ctx_req_kv_q8 != kv_q8) ||
                             (g_ctx_pinned.load(std::memory_order_relaxed) != want_pin) ||
                             (want_pin && g_ctx_threads != gen_threads);

  if (!need_recreate) {
    llama_set_n_threads(g_ctx, gen_threads, batch_threads);
    g_ctx_threads = gen_threads;
    return true;
  }

  if (g_ctx != nullptr) {
    llama_free(g_ctx);
    g_ctx = nullptr;
    g_ctx_size = 0;
    g_ctx_actual_kv_q8.store(false, std::memory_order_relaxed);
    g_ctx_pinned.store(false, std::memory_order_relaxed);
    g_prev_valid = false;
  }

  // Worker threads created inside llama_init_from_model inherit the creator's affinity.
  AffinityScope pin_guard(want_pin, gen_threads);

  llama_context_params cparams = llama_context_default_params();
  cparams.n_ctx = want_ctx;
  cparams.n_batch = want_batch;
  cparams.n_ubatch = want_ubatch;
  cparams.n_threads = gen_threads;
  cparams.n_threads_batch = batch_threads;
  cparams.abort_callback = abort_callback_fn;
  cparams.abort_callback_data = nullptr;

  bool actual_q8 = configure_flash_and_kv(cparams, kv_q8);
  g_ctx = llama_init_from_model(g_model, cparams);

  if (g_ctx == nullptr && actual_q8) {
    LOGW("Q8_0 KV cache / Flash Attention unsupported for this model; falling back to F16");
    reset_flash_and_kv_f16(cparams);
    actual_q8 = false;
    g_ctx = llama_init_from_model(g_model, cparams);
  }

  if (g_ctx == nullptr) {
    return false;
  }

  g_ctx_size = want_ctx;
  g_ctx_req_kv_q8 = kv_q8;
  g_ctx_actual_kv_q8.store(actual_q8, std::memory_order_relaxed);
  g_ctx_pinned.store(pin_guard.is_pinned(), std::memory_order_relaxed);
  g_ctx_threads = gen_threads;
  g_prev_valid = false;
  return true;
}

// ---------------------------------------------------------------------------
// Generation core
// ---------------------------------------------------------------------------

std::string apply_chat_template(const llama_model * model,
                                const std::vector<std::string> & roles,
                                const std::vector<std::string> & contents) {
  const size_t n = roles.size();
  std::vector<llama_chat_message> msgs(n);
  for (size_t i = 0; i < n; i++) {
    msgs[i].role = roles[i].c_str();
    msgs[i].content = contents[i].c_str();
  }

  const char * tmpl = llama_model_chat_template(model, nullptr);
  int32_t needed = llama_chat_apply_template(tmpl, msgs.data(), n, true, nullptr, 0);
  if (needed > 0) {
    std::string out(static_cast<size_t>(needed) + 1, '\0');
    int32_t written = llama_chat_apply_template(tmpl, msgs.data(), n, true, &out[0],
                                                static_cast<int32_t>(out.size()));
    if (written >= 0) {
      out.resize(static_cast<size_t>(written < needed ? written : needed));
      return out;
    }
  }

  std::string out;
  for (size_t i = 0; i < n; i++) {
    out += roles[i];
    out += ": ";
    out += contents[i];
    out += "\n";
  }
  out += "assistant:";
  return out;
}

struct RunStats {
  int32_t prompt_tokens = 0;
  double prompt_ms = 0;
  int32_t gen_tokens = 0;
  double gen_ms = 0;
};

bool run_generation(JNIEnv * env,
                    const jobject cb_obj,
                    const jmethodID on_token,
                    const std::string & prompt,
                    int32_t max_tokens,
                    float temperature,
                    float top_p,
                    int32_t top_k,
                    float repeat_penalty,
                    uint32_t n_ctx_req,
                    int32_t n_threads,
                    int32_t n_prompt_threads,
                    bool kv_q8,
                    bool pin_big_cores,
                    std::string & out_text,
                    RunStats & stats) {
  using clock = std::chrono::steady_clock;

  const llama_vocab * vocab = llama_model_get_vocab(g_model);

  // Parse special tokens emitted by the chat template (<|im_start|>, <|eot_id|>, etc.)
  // while avoiding a duplicate BOS token if the template already begins with one.
  const bool add_bos = !prompt_starts_with_bos(vocab, prompt);
  int32_t n_prompt = llama_tokenize(vocab, prompt.c_str(), static_cast<int32_t>(prompt.size()),
                                    nullptr, 0, add_bos, true);
  if (n_prompt < 0) {
    n_prompt = -n_prompt;
  }
  std::vector<llama_token> prompt_tokens(static_cast<size_t>(n_prompt));
  int32_t got = llama_tokenize(vocab, prompt.c_str(), static_cast<int32_t>(prompt.size()),
                               prompt_tokens.data(), n_prompt, add_bos, true);
  if (got < 0) {
    throw_runtime(env, "tokenize failed");
    return false;
  }
  prompt_tokens.resize(static_cast<size_t>(got));
  stats.prompt_tokens = got;
  if (prompt_tokens.empty()) {
    g_prev_valid = false;
    throw_runtime(env, "prompt produced no tokens");
    return false;
  }

  const int32_t n_train = llama_model_n_ctx_train(g_model);
  uint32_t want_ctx = n_ctx_req;
  if (want_ctx == 0) {
    want_ctx = 2048;
  }
  if (n_train > 0 && want_ctx > static_cast<uint32_t>(n_train)) {
    want_ctx = static_cast<uint32_t>(n_train);
  }
  const int32_t headroom = static_cast<int32_t>(want_ctx) -
      static_cast<int32_t>(prompt_tokens.size()) - 8;
  if (headroom <= 0) {
    throw_runtime(env, "conversation is longer than the selected context window");
    return false;
  }
  if (max_tokens > headroom) {
    max_tokens = headroom;
  }

  const int gen_threads = n_threads > 0 ? n_threads : 4;
  const unsigned int reported_hw_threads = std::thread::hardware_concurrency();
  const int hw_threads = reported_hw_threads > 0
                             ? static_cast<int>(reported_hw_threads)
                             : gen_threads;
  const int batch_threads = n_prompt_threads > 0
      ? std::min(hw_threads, std::max(gen_threads, n_prompt_threads))
      : std::min(hw_threads, gen_threads + 2);

  // Use 512 batch / 256 ubatch for better L2 cache locality on Cortex-A76 (512 KB L2).
  const uint32_t want_batch = std::min<uint32_t>(512, want_ctx);
  const uint32_t want_ubatch = std::min<uint32_t>(256, want_batch);

  if (!ensure_context(want_ctx, want_batch, want_ubatch, gen_threads, batch_threads,
                      kv_q8, pin_big_cores)) {
    throw_runtime(env, "failed to create llama context (out of memory?)");
    return false;
  }

  // --- KV-cache reuse across chat turns ----------------------------------
  size_t reuse = 0;
  if (g_prev_valid && !g_prev_tokens.empty()) {
    while (reuse < g_prev_tokens.size() && reuse < prompt_tokens.size() &&
           g_prev_tokens[reuse] == prompt_tokens[reuse]) {
      reuse++;
    }
    if (reuse >= prompt_tokens.size()) {
      reuse = prompt_tokens.size() - 1;
    }
    if (!llama_memory_seq_rm(llama_get_memory(g_ctx), 0, (llama_pos) reuse, -1)) {
      llama_memory_clear(llama_get_memory(g_ctx), true);
      reuse = 0;
    }
  } else {
    llama_memory_clear(llama_get_memory(g_ctx), true);
    g_prev_valid = false;
  }

  // --- sampler chain ------------------------------------------------------
  const int32_t n_vocab = llama_vocab_n_tokens(vocab);
  std::vector<llama_token> gen_tokens;
  llama_sampler * smpl = llama_sampler_chain_init(llama_sampler_chain_default_params());
  if (temperature <= 0.05f) {
    llama_sampler_chain_add(smpl, llama_sampler_init_greedy());
  } else {
    llama_sampler_chain_add(smpl,
        llama_sampler_init_penalties(n_vocab, 64, repeat_penalty, 0.0f, 0.0f));
    if (top_k > 0) {
      llama_sampler_chain_add(smpl, llama_sampler_init_top_k(top_k));
    }
    llama_sampler_chain_add(smpl, llama_sampler_init_top_p(top_p, 1));
    llama_sampler_chain_add(smpl, llama_sampler_init_temp(temperature));
    llama_sampler_chain_add(smpl, llama_sampler_init_dist(LLAMA_DEFAULT_SEED));
  }

  auto finish = [&](bool completed) {
    llama_sampler_free(smpl);
    if (completed) {
      g_prev_tokens.assign(prompt_tokens.begin(), prompt_tokens.end());
      g_prev_tokens.insert(g_prev_tokens.end(), gen_tokens.begin(), gen_tokens.end());
      g_prev_valid = true;
    } else {
      g_prev_valid = false;
    }
    return completed;
  };

  // --- prompt prefill (chunked, skipping the reused KV prefix) ------------
  const uint32_t n_batch = llama_n_batch(g_ctx);
  for (size_t i = 0; i < reuse; i++) {
    llama_sampler_accept(smpl, prompt_tokens[i]);
  }
  const auto t0 = clock::now();
  for (size_t i = reuse; i < prompt_tokens.size(); i += n_batch) {
    if (g_cancel.load(std::memory_order_relaxed)) {
      stats.prompt_ms = std::chrono::duration<double, std::milli>(clock::now() - t0).count();
      return finish(false);
    }
    const size_t chunk = std::min<size_t>(n_batch, prompt_tokens.size() - i);
    llama_batch batch = llama_batch_get_one(prompt_tokens.data() + i,
                                            static_cast<int32_t>(chunk));
    if (llama_decode(g_ctx, batch) != 0) {
      throw_runtime(env, g_cancel.load() ? "generation cancelled" : "llama_decode failed during prompt evaluation");
      return finish(false);
    }
    for (size_t j = 0; j < chunk; j++) {
      llama_sampler_accept(smpl, prompt_tokens[i + j]);
    }
  }
  stats.prompt_ms = std::chrono::duration<double, std::milli>(clock::now() - t0).count();

  // --- token generation loop ---------------------------------------------
  AffinityScope gen_affinity(pin_big_cores, gen_threads);
  const auto t1 = clock::now();
  std::string pending_utf8;
  int32_t n_gen = 0;

  while (n_gen < max_tokens) {
    if (g_cancel.load(std::memory_order_relaxed)) {
      break;
    }

    llama_token tok = llama_sampler_sample(smpl, g_ctx, -1);

    if (llama_vocab_is_eog(vocab, tok)) {
      stats.gen_tokens = n_gen;
      stats.gen_ms = std::chrono::duration<double, std::milli>(clock::now() - t1).count();
      return finish(true);
    }

    const std::string piece = token_to_piece_str(vocab, tok);
    if (!piece.empty()) {
      pending_utf8.append(piece);
      out_text.append(piece);
      const size_t complete = utf8_complete_prefix(pending_utf8);
      if (complete > 0 && cb_obj != nullptr && on_token != nullptr) {
        jstring js = to_jstring_utf8(env, pending_utf8.data(), complete);
        if (js != nullptr) {
          env->CallVoidMethod(cb_obj, on_token, js);
          env->DeleteLocalRef(js);
          if (env->ExceptionCheck()) {
            env->ExceptionClear();
          }
        }
        pending_utf8.erase(0, complete);
      }
    }
    n_gen++;

    // Skip decoding the final sampled token when hitting max_tokens to avoid
    // an unneeded forward pass; leaving it out of gen_tokens keeps KV reuse exact.
    if (n_gen >= max_tokens) {
      break;
    }

    gen_tokens.push_back(tok);
    llama_batch batch = llama_batch_get_one(&tok, 1);
    if (llama_decode(g_ctx, batch) != 0) {
      if (g_cancel.load(std::memory_order_relaxed)) {
        break;
      }
      stats.gen_tokens = n_gen;
      stats.gen_ms = std::chrono::duration<double, std::milli>(clock::now() - t1).count();
      throw_runtime(env, "llama_decode failed during generation");
      return finish(false);
    }
  }

  if (!pending_utf8.empty() && cb_obj != nullptr && on_token != nullptr) {
    const size_t complete = utf8_complete_prefix(pending_utf8);
    if (complete > 0) {
      jstring js = to_jstring_utf8(env, pending_utf8.data(), complete);
      if (js != nullptr) {
        env->CallVoidMethod(cb_obj, on_token, js);
        env->DeleteLocalRef(js);
        if (env->ExceptionCheck()) {
          env->ExceptionClear();
        }
      }
    }
  }

  stats.gen_tokens = n_gen;
  stats.gen_ms = std::chrono::duration<double, std::milli>(clock::now() - t1).count();
  return finish(!g_cancel.load(std::memory_order_relaxed));
}

// ---------------------------------------------------------------------------
// Vision generation (mtmd): one user turn = a single image + a question.
// ---------------------------------------------------------------------------

bool run_generation_vision(JNIEnv * env,
                           const jobject cb_obj,
                           const jmethodID on_token,
                           const std::string & question,
                           const std::vector<unsigned char> & image_bytes,
                           int32_t max_tokens,
                           float temperature,
                           float top_p,
                           int32_t top_k,
                           float repeat_penalty,
                           uint32_t n_ctx_req,
                           int32_t n_threads,
                           int32_t n_prompt_threads,
                           bool kv_q8,
                           bool pin_big_cores,
                           std::string & out_text,
                           RunStats & stats) {
  using clock = std::chrono::steady_clock;

  const llama_vocab * vocab = llama_model_get_vocab(g_model);

  mtmd_helper_init_opt helper_opt = mtmd_helper_init_opt_default();
  mtmd_helper_bitmap_wrapper wrapper =
      mtmd_helper_bitmap_init_from_buf(g_mtmd, image_bytes.data(), image_bytes.size(),
                                       false, helper_opt);
  mtmd_bitmap * bitmap = wrapper.bitmap;
  if (bitmap == nullptr) {
    throw_runtime(env, "could not decode this image (unsupported format?)");
    return false;
  }

  const char * marker = mtmd_get_marker(g_mtmd);
  if (marker == nullptr) {
    marker = mtmd_default_marker();
  }
  const std::string user_content = std::string(marker) + "\n" + question;
  const std::string prompt = apply_chat_template(
      g_model, std::vector<std::string>{"user"}, std::vector<std::string>{user_content});

  mtmd_input_text input_text;
  input_text.text = prompt.c_str();
  input_text.text_len = prompt.size();
  input_text.add_special = false;
  input_text.parse_special = true;

  mtmd_input_chunks * chunks = mtmd_input_chunks_init();
  const mtmd_bitmap * bitmaps[1] = {bitmap};
  const int32_t tokenize_rc = mtmd_tokenize(g_mtmd, chunks, &input_text, bitmaps, 1);
  if (tokenize_rc != 0) {
    mtmd_input_chunks_free(chunks);
    mtmd_bitmap_free(bitmap);
    throw_runtime(env, tokenize_rc == 2 ? "image preprocessing failed"
                                        : "media marker mismatch in prompt");
    return false;
  }

  const size_t n_prompt_tokens = mtmd_helper_get_n_tokens(chunks);

  const int32_t n_train = llama_model_n_ctx_train(g_model);
  uint32_t want_ctx = n_ctx_req;
  if (want_ctx == 0) {
    want_ctx = 2048;
  }
  if (n_train > 0 && want_ctx > static_cast<uint32_t>(n_train)) {
    want_ctx = static_cast<uint32_t>(n_train);
  }
  const int32_t headroom = static_cast<int32_t>(want_ctx) -
      static_cast<int32_t>(n_prompt_tokens) - 8;
  if (headroom <= 0) {
    mtmd_input_chunks_free(chunks);
    mtmd_bitmap_free(bitmap);
    throw_runtime(env, "image + question exceed the selected context window");
    return false;
  }
  if (max_tokens > headroom) {
    max_tokens = headroom;
  }

  const int gen_threads = n_threads > 0 ? n_threads : 4;
  const unsigned int reported_hw_threads = std::thread::hardware_concurrency();
  const int hw_threads = reported_hw_threads > 0
                             ? static_cast<int>(reported_hw_threads)
                             : gen_threads;
  const int batch_threads = n_prompt_threads > 0
      ? std::min(hw_threads, std::max(gen_threads, n_prompt_threads))
      : std::min(hw_threads, gen_threads + 2);

  // Non-causal vision models require image tokens to fit inside one ubatch.
  const uint32_t want_batch = std::min<uint32_t>(1024, want_ctx);
  const uint32_t want_ubatch = std::min<uint32_t>(1024, want_ctx);
  if (!ensure_context(want_ctx, want_batch, want_ubatch, gen_threads, batch_threads,
                      kv_q8, pin_big_cores)) {
    mtmd_input_chunks_free(chunks);
    mtmd_bitmap_free(bitmap);
    throw_runtime(env, "failed to create llama context (out of memory?)");
    return false;
  }

  llama_memory_clear(llama_get_memory(g_ctx), true);
  g_prev_valid = false;

  const int32_t n_vocab = llama_vocab_n_tokens(vocab);
  llama_sampler * smpl = llama_sampler_chain_init(llama_sampler_chain_default_params());
  if (temperature <= 0.05f) {
    llama_sampler_chain_add(smpl, llama_sampler_init_greedy());
  } else {
    llama_sampler_chain_add(smpl,
        llama_sampler_init_penalties(n_vocab, 64, repeat_penalty, 0.0f, 0.0f));
    if (top_k > 0) {
      llama_sampler_chain_add(smpl, llama_sampler_init_top_k(top_k));
    }
    llama_sampler_chain_add(smpl, llama_sampler_init_top_p(top_p, 1));
    llama_sampler_chain_add(smpl, llama_sampler_init_temp(temperature));
    llama_sampler_chain_add(smpl, llama_sampler_init_dist(LLAMA_DEFAULT_SEED));
  }

  auto cleanup = [&]() {
    llama_sampler_free(smpl);
    mtmd_input_chunks_free(chunks);
    mtmd_bitmap_free(bitmap);
    g_prev_valid = false;
  };

  if (g_cancel.load(std::memory_order_relaxed)) {
    cleanup();
    return false;
  }

  const auto t0 = clock::now();
  llama_pos new_n_past = 0;
  const int32_t n_batch = static_cast<int32_t>(llama_n_batch(g_ctx));
  const int32_t eval_rc = mtmd_helper_eval_chunks(g_mtmd, g_ctx, chunks,
                                                  0, 0, n_batch, true, &new_n_past);
  stats.prompt_tokens = static_cast<int32_t>(n_prompt_tokens);
  stats.prompt_ms = std::chrono::duration<double, std::milli>(clock::now() - t0).count();
  if (eval_rc != 0) {
    const bool cancelled = g_cancel.load(std::memory_order_relaxed);
    cleanup();
    if (!cancelled) {
      throw_runtime(env, "image evaluation failed (out of memory?)");
    }
    return false;
  }

  const size_t n_chunks = mtmd_input_chunks_size(chunks);
  for (size_t i = 0; i < n_chunks; i++) {
    const mtmd_input_chunk * chunk = mtmd_input_chunks_get(chunks, i);
    if (mtmd_input_chunk_get_type(chunk) == MTMD_INPUT_CHUNK_TYPE_TEXT) {
      size_t n_text = 0;
      const llama_token * text_tokens = mtmd_input_chunk_get_tokens_text(chunk, &n_text);
      for (size_t j = 0; j < n_text; j++) {
        llama_sampler_accept(smpl, text_tokens[j]);
      }
    }
  }

  AffinityScope gen_affinity(pin_big_cores, gen_threads);
  const auto t1 = clock::now();
  std::string pending_utf8;
  int32_t n_gen = 0;

  while (n_gen < max_tokens) {
    if (g_cancel.load(std::memory_order_relaxed)) {
      break;
    }

    llama_token tok = llama_sampler_sample(smpl, g_ctx, -1);

    if (llama_vocab_is_eog(vocab, tok)) {
      stats.gen_tokens = n_gen;
      stats.gen_ms = std::chrono::duration<double, std::milli>(clock::now() - t1).count();
      cleanup();
      return true;
    }

    const std::string piece = token_to_piece_str(vocab, tok);
    if (!piece.empty()) {
      pending_utf8.append(piece);
      out_text.append(piece);
      const size_t complete = utf8_complete_prefix(pending_utf8);
      if (complete > 0 && cb_obj != nullptr && on_token != nullptr) {
        jstring js = to_jstring_utf8(env, pending_utf8.data(), complete);
        if (js != nullptr) {
          env->CallVoidMethod(cb_obj, on_token, js);
          env->DeleteLocalRef(js);
          if (env->ExceptionCheck()) {
            env->ExceptionClear();
          }
        }
        pending_utf8.erase(0, complete);
      }
    }
    n_gen++;

    if (n_gen >= max_tokens) {
      break;
    }

    llama_batch batch = llama_batch_get_one(&tok, 1);
    if (llama_decode(g_ctx, batch) != 0) {
      const bool cancelled = g_cancel.load(std::memory_order_relaxed);
      stats.gen_tokens = n_gen;
      stats.gen_ms = std::chrono::duration<double, std::milli>(clock::now() - t1).count();
      cleanup();
      if (!cancelled) {
        throw_runtime(env, "llama_decode failed during vision generation");
      }
      return false;
    }
  }

  if (!pending_utf8.empty() && cb_obj != nullptr && on_token != nullptr) {
    const size_t complete = utf8_complete_prefix(pending_utf8);
    if (complete > 0) {
      jstring js = to_jstring_utf8(env, pending_utf8.data(), complete);
      if (js != nullptr) {
        env->CallVoidMethod(cb_obj, on_token, js);
        env->DeleteLocalRef(js);
        if (env->ExceptionCheck()) {
          env->ExceptionClear();
        }
      }
    }
  }

  stats.gen_tokens = n_gen;
  stats.gen_ms = std::chrono::duration<double, std::milli>(clock::now() - t1).count();
  const bool completed = !g_cancel.load(std::memory_order_relaxed);
  cleanup();
  return completed;
}

} // namespace

// ---------------------------------------------------------------------------
// JNI exports
// ---------------------------------------------------------------------------

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_example_core_llm_NativeLlama_nativeBootstrap(JNIEnv *, jclass) {
  static std::once_flag once;
  std::call_once(once, [] {
    llama_backend_init();
    detect_big_core_topology();
    g_backend_ready.store(true);
    LOGI("llama.cpp backend initialized");
  });
  return g_backend_ready.load() ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jstring JNICALL
Java_com_example_core_llm_NativeLlama_nativeLoadFromFd(JNIEnv * env, jclass,
                                                       jint fd, jint n_gpu_layers,
                                                       jobject callback) {
  std::lock_guard<std::mutex> run_lock(g_generate_mutex);
  std::lock_guard<std::mutex> lock(g_model_mutex);

  release_model_and_ctx_locked();

  Callbacks cb;
  cb.env = env;
  cb.obj = callback;
  if (callback != nullptr) {
    jclass cls = env->GetObjectClass(callback);
    cb.on_progress = env->GetMethodID(cls, "onLoadProgress", "(F)V");
    env->DeleteLocalRef(cls);
    if (env->ExceptionCheck()) {
      env->ExceptionClear();
      cb.on_progress = nullptr;
    }
  }

  llama_model_params mparams = llama_model_default_params();
  mparams.n_gpu_layers = n_gpu_layers;
  mparams.load_mode = LLAMA_LOAD_MODE_AUTO;
  mparams.progress_callback = progress_callback_fn;
  mparams.progress_callback_user_data = &cb;

  char proc_path[64];
  snprintf(proc_path, sizeof(proc_path), "/proc/self/fd/%d", static_cast<int>(fd));
  g_model = llama_model_load_from_file(proc_path, mparams);

  if (g_model == nullptr) {
    FILE * f = fdopen(static_cast<int>(fd), "rb");
    if (f != nullptr) {
      g_model = llama_model_load_from_file_ptr(f, mparams);
      if (g_model != nullptr) {
        g_model_file = f;
      } else {
        fclose(f);
      }
    } else {
      close(static_cast<int>(fd));
    }
  } else {
    close(static_cast<int>(fd));
  }

  if (g_model == nullptr) {
    return to_jstring_utf8(env, "llama.cpp could not load this GGUF file");
  }
  LOGI("model loaded (fd path)");
  return nullptr;
}

JNIEXPORT jstring JNICALL
Java_com_example_core_llm_NativeLlama_nativeLoadFromPath(JNIEnv * env, jclass,
                                                         jstring jpath, jint n_gpu_layers,
                                                         jobject callback) {
  std::lock_guard<std::mutex> run_lock(g_generate_mutex);
  std::lock_guard<std::mutex> lock(g_model_mutex);

  release_model_and_ctx_locked();

  const std::string path = jstring_to_std(env, jpath);

  Callbacks cb;
  cb.env = env;
  cb.obj = callback;
  if (callback != nullptr) {
    jclass cls = env->GetObjectClass(callback);
    cb.on_progress = env->GetMethodID(cls, "onLoadProgress", "(F)V");
    env->DeleteLocalRef(cls);
    if (env->ExceptionCheck()) {
      env->ExceptionClear();
      cb.on_progress = nullptr;
    }
  }

  llama_model_params mparams = llama_model_default_params();
  mparams.n_gpu_layers = n_gpu_layers;
  mparams.load_mode = LLAMA_LOAD_MODE_AUTO;
  mparams.progress_callback = progress_callback_fn;
  mparams.progress_callback_user_data = &cb;

  g_model = llama_model_load_from_file(path.c_str(), mparams);
  if (g_model == nullptr) {
    return to_jstring_utf8(env, "llama.cpp could not load this GGUF file");
  }
  LOGI("model loaded from path");
  return nullptr;
}

JNIEXPORT void JNICALL
Java_com_example_core_llm_NativeLlama_nativeUnload(JNIEnv *, jclass) {
  std::lock_guard<std::mutex> run_lock(g_generate_mutex);
  std::lock_guard<std::mutex> lock(g_model_mutex);
  release_model_and_ctx_locked();
  LOGI("model unloaded");
}

JNIEXPORT void JNICALL
Java_com_example_core_llm_NativeLlama_nativeCancel(JNIEnv *, jclass) {
  g_cancel.store(true, std::memory_order_relaxed);
}

JNIEXPORT jint JNICALL
Java_com_example_core_llm_NativeLlama_nativeLastRunStatus(JNIEnv *, jclass) {
  return g_last_status;
}

JNIEXPORT jfloatArray JNICALL
Java_com_example_core_llm_NativeLlama_nativeLastStats(JNIEnv * env, jclass) {
  float copy[5];
  {
    std::lock_guard<std::mutex> lock(g_stats_mutex);
    std::memcpy(copy, g_stats, sizeof(copy));
  }
  jfloatArray out = env->NewFloatArray(5);
  if (out != nullptr) {
    env->SetFloatArrayRegion(out, 0, 5, copy);
  }
  return out;
}

JNIEXPORT jobjectArray JNICALL
Java_com_example_core_llm_NativeLlama_nativeModelInfo(JNIEnv * env, jclass) {
  std::lock_guard<std::mutex> lock(g_generate_mutex);
  if (g_model == nullptr) {
    return nullptr;
  }

  auto meta_str = [&](const char * key) -> std::string {
    char buf[512];
    const int n = llama_model_meta_val_str(g_model, key, buf, sizeof(buf));
    return n >= 0 ? std::string(buf) : std::string();
  };

  std::string name = meta_str("general.name");
  if (name.empty()) {
    name = meta_str("general.name.en");
  }
  const std::string arch = meta_str("general.architecture");
  const char * raw_tmpl = llama_model_chat_template(g_model, nullptr);
  const std::string tmpl_name = raw_tmpl != nullptr ? raw_tmpl : "";

  std::vector<std::string> fields = {
      name,
      arch,
      std::to_string(llama_model_n_ctx_train(g_model)),
      std::to_string(llama_vocab_n_tokens(llama_model_get_vocab(g_model))),
      tmpl_name,
  };

  jclass str_cls = env->FindClass("java/lang/String");
  jobjectArray arr = env->NewObjectArray(static_cast<jsize>(fields.size()), str_cls, nullptr);
  for (size_t i = 0; i < fields.size(); i++) {
    jstring js = to_jstring_utf8(env, fields[i]);
    env->SetObjectArrayElement(arr, static_cast<jsize>(i), js);
    env->DeleteLocalRef(js);
  }
  env->DeleteLocalRef(str_cls);
  return arr;
}

JNIEXPORT jstring JNICALL
Java_com_example_core_llm_NativeLlama_nativeGenerate(
    JNIEnv * env, jclass,
    jobjectArray jroles, jobjectArray jcontents,
    jint max_tokens, jfloat temperature, jfloat top_p, jint top_k,
    jfloat repeat_penalty, jint n_ctx, jint n_threads,
    jint n_prompt_threads, jboolean kv_cache_q8, jboolean pin_big_cores,
    jobject callback) {
  std::lock_guard<std::mutex> run_lock(g_generate_mutex);

  g_cancel.store(false, std::memory_order_relaxed);
  g_last_status = 0;
  {
    std::lock_guard<std::mutex> stats_lock(g_stats_mutex);
    g_stats[0] = g_stats[1] = g_stats[2] = g_stats[3] = g_stats[4] = 0;
  }

  {
    std::lock_guard<std::mutex> model_lock(g_model_mutex);
    if (g_model == nullptr) {
      throw_runtime(env, "no model is loaded");
      return nullptr;
    }
  }

  const jsize n = env->GetArrayLength(jroles);
  if (n == 0 || env->GetArrayLength(jcontents) != n) {
    throw_runtime(env, "empty or inconsistent chat history");
    return nullptr;
  }

  std::vector<std::string> roles(static_cast<size_t>(n));
  std::vector<std::string> contents(static_cast<size_t>(n));
  for (jsize i = 0; i < n; i++) {
    auto role = static_cast<jstring>(env->GetObjectArrayElement(jroles, i));
    auto content = static_cast<jstring>(env->GetObjectArrayElement(jcontents, i));
    roles[static_cast<size_t>(i)] = jstring_to_std(env, role);
    contents[static_cast<size_t>(i)] = jstring_to_std(env, content);
    env->DeleteLocalRef(role);
    env->DeleteLocalRef(content);
  }

  const std::string prompt = apply_chat_template(g_model, roles, contents);

  Callbacks cb;
  cb.env = env;
  cb.obj = nullptr;
  if (callback != nullptr) {
    cb.obj = env->NewGlobalRef(callback);
    jclass cls = env->GetObjectClass(callback);
    cb.on_token = env->GetMethodID(cls, "onToken", "(Ljava/lang/String;)V");
    env->DeleteLocalRef(cls);
    if (env->ExceptionCheck()) {
      env->ExceptionClear();
      cb.on_token = nullptr;
    }
  }

  std::string out_text;
  RunStats stats;
  bool completed = false;
  try {
    completed = run_generation(env, cb.obj, cb.on_token, prompt,
                               static_cast<int32_t>(max_tokens),
                               static_cast<float>(temperature),
                               static_cast<float>(top_p),
                               static_cast<int32_t>(top_k),
                               static_cast<float>(repeat_penalty),
                               static_cast<uint32_t>(n_ctx),
                               static_cast<int32_t>(n_threads),
                               static_cast<int32_t>(n_prompt_threads),
                               kv_cache_q8 == JNI_TRUE,
                               pin_big_cores == JNI_TRUE,
                               out_text, stats);
  } catch (...) {
    if (cb.obj != nullptr) {
      env->DeleteGlobalRef(cb.obj);
    }
    throw_runtime(env, "unexpected native failure during generation");
    return nullptr;
  }

  if (cb.obj != nullptr) {
    env->DeleteGlobalRef(cb.obj);
  }

  if (env->ExceptionCheck()) {
    return nullptr;
  }

  g_last_status = completed ? 0 : 1;
  {
    std::lock_guard<std::mutex> stats_lock(g_stats_mutex);
    g_stats[0] = static_cast<float>(stats.prompt_tokens);
    g_stats[1] = static_cast<float>(stats.prompt_ms);
    g_stats[2] = static_cast<float>(stats.gen_tokens);
    g_stats[3] = static_cast<float>(stats.gen_ms);
    g_stats[4] = stats.gen_ms > 0.0
                     ? static_cast<float>(stats.gen_tokens * 1000.0 / stats.gen_ms)
                     : 0.0f;
  }

  return to_jstring_utf8(env, out_text);
}

JNIEXPORT jstring JNICALL
Java_com_example_core_llm_NativeLlama_nativeBackendInfo(JNIEnv * env, jclass) {
  std::string info = "cpu (arm64 dotprod+fp16)";
  ggml_backend_dev_t gpu = ggml_backend_dev_by_type(GGML_BACKEND_DEVICE_TYPE_GPU);
  if (gpu != nullptr) {
    const char * name = ggml_backend_dev_name(gpu);
    if (name != nullptr && name[0] != '\0') {
      info = std::string("cpu+gpu:") + name;
    }
  }
  return to_jstring_utf8(env, info);
}

JNIEXPORT jstring JNICALL
Java_com_example_core_llm_NativeLlama_nativeKvCacheInfo(JNIEnv * env, jclass) {
  std::string info = g_ctx_actual_kv_q8.load(std::memory_order_relaxed) ? "Q8_0+FA" : "F16";
  if (g_ctx_pinned.load(std::memory_order_relaxed)) {
    info += "+BigCorePin";
  }
  return to_jstring_utf8(env, info);
}

// Synthetic on-device throughput benchmark on the currently loaded model.
// Clears KV state before/after so chat history is never affected.
// Returns [promptMs, genMs, promptTokPerSec, genTokPerSec, kvQ8Active, genTokens].
JNIEXPORT jfloatArray JNICALL
Java_com_example_core_llm_NativeLlama_nativeRunBenchmark(
    JNIEnv * env, jclass,
    jint n_prompt_tokens_req, jint n_gen_tokens_req,
    jint n_threads, jint n_prompt_threads,
    jboolean kv_cache_q8, jboolean pin_big_cores) {
  using clock = std::chrono::steady_clock;
  std::lock_guard<std::mutex> run_lock(g_generate_mutex);

  g_cancel.store(false, std::memory_order_relaxed);

  {
    std::lock_guard<std::mutex> model_lock(g_model_mutex);
    if (g_model == nullptr) {
      throw_runtime(env, "no model is loaded");
      return nullptr;
    }
  }

  const int32_t target_prompt = std::clamp<int32_t>(n_prompt_tokens_req, 16, 512);
  const int32_t target_gen = std::clamp<int32_t>(n_gen_tokens_req, 8, 128);
  const llama_vocab * vocab = llama_model_get_vocab(g_model);

  const std::string seed_text =
      "Explain step by step how CPU cache locality, memory bandwidth, and quantized matrix "
      "multiplication affect transformer inference speed on mobile ARM processors: ";
  int32_t n_tok = llama_tokenize(vocab, seed_text.c_str(), static_cast<int32_t>(seed_text.size()),
                                 nullptr, 0, true, false);
  if (n_tok < 0) n_tok = -n_tok;
  std::vector<llama_token> base_tokens(static_cast<size_t>(std::max(1, n_tok)));
  int32_t got = llama_tokenize(vocab, seed_text.c_str(), static_cast<int32_t>(seed_text.size()),
                               base_tokens.data(), static_cast<int32_t>(base_tokens.size()),
                               true, false);
  if (got <= 0) {
    throw_runtime(env, "benchmark tokenize failed");
    return nullptr;
  }
  base_tokens.resize(static_cast<size_t>(got));

  std::vector<llama_token> prompt_tokens;
  prompt_tokens.reserve(static_cast<size_t>(target_prompt));
  while (static_cast<int32_t>(prompt_tokens.size()) < target_prompt) {
    for (llama_token t : base_tokens) {
      prompt_tokens.push_back(t);
      if (static_cast<int32_t>(prompt_tokens.size()) >= target_prompt) break;
    }
  }

  const int gen_threads = std::clamp<int>(n_threads, 1, 8);
  const unsigned int reported_hw = std::thread::hardware_concurrency();
  const int hw_threads = reported_hw > 0 ? static_cast<int>(reported_hw) : gen_threads;
  const int batch_threads = n_prompt_threads > 0
      ? std::min(hw_threads, std::max(gen_threads, static_cast<int>(n_prompt_threads)))
      : std::min(hw_threads, gen_threads + 2);

  const uint32_t want_ctx = static_cast<uint32_t>(std::max<int32_t>(1024, target_prompt + target_gen + 64));
  const uint32_t want_batch = std::min<uint32_t>(512, want_ctx);
  const uint32_t want_ubatch = std::min<uint32_t>(256, want_batch);

  if (!ensure_context(want_ctx, want_batch, want_ubatch, gen_threads, batch_threads,
                      kv_cache_q8 == JNI_TRUE, pin_big_cores == JNI_TRUE)) {
    throw_runtime(env, "failed to initialize benchmark context");
    return nullptr;
  }

  llama_memory_clear(llama_get_memory(g_ctx), true);
  g_prev_valid = false;

  const auto t0 = clock::now();
  const uint32_t n_batch = llama_n_batch(g_ctx);
  for (size_t i = 0; i < prompt_tokens.size(); i += n_batch) {
    if (g_cancel.load(std::memory_order_relaxed)) {
      llama_memory_clear(llama_get_memory(g_ctx), true);
      throw_runtime(env, "benchmark cancelled");
      return nullptr;
    }
    const size_t chunk = std::min<size_t>(n_batch, prompt_tokens.size() - i);
    llama_batch batch = llama_batch_get_one(prompt_tokens.data() + i, static_cast<int32_t>(chunk));
    if (llama_decode(g_ctx, batch) != 0) {
      llama_memory_clear(llama_get_memory(g_ctx), true);
      throw_runtime(env, "benchmark prompt decode failed");
      return nullptr;
    }
  }
  const double prompt_ms = std::chrono::duration<double, std::milli>(clock::now() - t0).count();

  llama_sampler * smpl = llama_sampler_chain_init(llama_sampler_chain_default_params());
  llama_sampler_chain_add(smpl, llama_sampler_init_greedy());

  AffinityScope gen_affinity(pin_big_cores == JNI_TRUE, gen_threads);
  const auto t1 = clock::now();
  int32_t n_gen = 0;
  for (int32_t step = 0; step < target_gen; step++) {
    if (g_cancel.load(std::memory_order_relaxed)) {
      break;
    }
    llama_token tok = llama_sampler_sample(smpl, g_ctx, -1);
    if (llama_vocab_is_eog(vocab, tok)) {
      // Substitute a non-EOG token during synthetic throughput measurement so
      // short EOS replies do not skew the sustained decode rate.
      tok = base_tokens[static_cast<size_t>(step) % base_tokens.size()];
    }
    n_gen++;
    if (step + 1 < target_gen) {
      llama_batch batch = llama_batch_get_one(&tok, 1);
      if (llama_decode(g_ctx, batch) != 0) {
        break;
      }
    }
  }
  const double gen_ms = std::chrono::duration<double, std::milli>(clock::now() - t1).count();

  llama_sampler_free(smpl);
  llama_memory_clear(llama_get_memory(g_ctx), true);
  g_prev_valid = false;

  if (g_cancel.load(std::memory_order_relaxed)) {
    throw_runtime(env, "benchmark cancelled");
    return nullptr;
  }

  const float prompt_tps = prompt_ms > 0.0
      ? static_cast<float>(prompt_tokens.size() * 1000.0 / prompt_ms)
      : 0.0f;
  const float gen_tps = gen_ms > 0.0
      ? static_cast<float>(n_gen * 1000.0 / gen_ms)
      : 0.0f;

  float results[6] = {
      static_cast<float>(prompt_ms),
      static_cast<float>(gen_ms),
      prompt_tps,
      gen_tps,
      g_ctx_actual_kv_q8.load(std::memory_order_relaxed) ? 1.0f : 0.0f,
      static_cast<float>(n_gen)
  };
  jfloatArray out = env->NewFloatArray(6);
  if (out != nullptr) {
    env->SetFloatArrayRegion(out, 0, 6, results);
  }
  return out;
}

// --- Vision projector (mmproj) ---------------------------------------------

JNIEXPORT jstring JNICALL
Java_com_example_core_llm_NativeLlama_nativeMtmdLoadFromFd(JNIEnv * env, jclass, jint fd) {
  std::lock_guard<std::mutex> run_lock(g_generate_mutex);
  std::lock_guard<std::mutex> lock(g_model_mutex);

  if (g_mtmd != nullptr) {
    mtmd_free(g_mtmd);
    g_mtmd = nullptr;
  }
  if (g_model == nullptr) {
    close(static_cast<int>(fd));
    return to_jstring_utf8(env, "load the text model first; the vision projector attaches to it");
  }

  char proc_path[64];
  snprintf(proc_path, sizeof(proc_path), "/proc/self/fd/%d", static_cast<int>(fd));

  mtmd_context_params mp = mtmd_context_params_default();
  mp.use_gpu = ggml_backend_dev_by_type(GGML_BACKEND_DEVICE_TYPE_GPU) != nullptr;
  mp.print_timings = false;
  mp.warmup = false;

  g_mtmd = mtmd_init_from_file(proc_path, g_model, mp);
  close(static_cast<int>(fd));
  if (g_mtmd == nullptr) {
    return to_jstring_utf8(env, "mtmd could not load this mmproj file (does it match the loaded text model?)");
  }
  if (!mtmd_support_vision(g_mtmd)) {
    mtmd_free(g_mtmd);
    g_mtmd = nullptr;
    return to_jstring_utf8(env, "this mmproj does not provide vision input");
  }
  LOGI("vision projector loaded");
  return nullptr;
}

JNIEXPORT void JNICALL
Java_com_example_core_llm_NativeLlama_nativeMtmdUnload(JNIEnv *, jclass) {
  std::lock_guard<std::mutex> run_lock(g_generate_mutex);
  std::lock_guard<std::mutex> lock(g_model_mutex);
  if (g_mtmd != nullptr) {
    mtmd_free(g_mtmd);
    g_mtmd = nullptr;
    LOGI("vision projector unloaded");
  }
}

JNIEXPORT jboolean JNICALL
Java_com_example_core_llm_NativeLlama_nativeMtmdIsVisionReady(JNIEnv *, jclass) {
  std::lock_guard<std::mutex> lock(g_model_mutex);
  return (g_mtmd != nullptr && mtmd_support_vision(g_mtmd)) ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jstring JNICALL
Java_com_example_core_llm_NativeLlama_nativeGenerateVision(
    JNIEnv * env, jclass,
    jstring jquestion, jbyteArray jimage,
    jint max_tokens, jfloat temperature, jfloat top_p, jint top_k,
    jfloat repeat_penalty, jint n_ctx, jint n_threads,
    jint n_prompt_threads, jboolean kv_cache_q8, jboolean pin_big_cores,
    jobject callback) {
  std::lock_guard<std::mutex> run_lock(g_generate_mutex);

  g_cancel.store(false, std::memory_order_relaxed);
  g_last_status = 0;
  {
    std::lock_guard<std::mutex> stats_lock(g_stats_mutex);
    g_stats[0] = g_stats[1] = g_stats[2] = g_stats[3] = g_stats[4] = 0;
  }

  {
    std::lock_guard<std::mutex> model_lock(g_model_mutex);
    if (g_model == nullptr) {
      throw_runtime(env, "no text model is loaded");
      return nullptr;
    }
    if (g_mtmd == nullptr) {
      throw_runtime(env, "no vision projector is loaded");
      return nullptr;
    }
  }

  const std::string question = jstring_to_std(env, jquestion);
  if (question.empty()) {
    throw_runtime(env, "empty question");
    return nullptr;
  }
  if (jimage == nullptr || env->GetArrayLength(jimage) <= 0) {
    throw_runtime(env, "empty image");
    return nullptr;
  }
  const jsize image_len = env->GetArrayLength(jimage);
  std::vector<unsigned char> image_bytes(static_cast<size_t>(image_len));
  env->GetByteArrayRegion(jimage, 0, image_len,
                          reinterpret_cast<jbyte *>(image_bytes.data()));
  if (env->ExceptionCheck()) {
    env->ExceptionClear();
    throw_runtime(env, "could not read image bytes");
    return nullptr;
  }

  Callbacks cb;
  cb.env = env;
  cb.obj = nullptr;
  if (callback != nullptr) {
    cb.obj = env->NewGlobalRef(callback);
    jclass cls = env->GetObjectClass(callback);
    cb.on_token = env->GetMethodID(cls, "onToken", "(Ljava/lang/String;)V");
    env->DeleteLocalRef(cls);
    if (env->ExceptionCheck()) {
      env->ExceptionClear();
      cb.on_token = nullptr;
    }
  }

  std::string out_text;
  RunStats stats;
  bool completed = false;
  try {
    completed = run_generation_vision(env, cb.obj, cb.on_token, question, image_bytes,
                                      static_cast<int32_t>(max_tokens),
                                      static_cast<float>(temperature),
                                      static_cast<float>(top_p),
                                      static_cast<int32_t>(top_k),
                                      static_cast<float>(repeat_penalty),
                                      static_cast<uint32_t>(n_ctx),
                                      static_cast<int32_t>(n_threads),
                                      static_cast<int32_t>(n_prompt_threads),
                                      kv_cache_q8 == JNI_TRUE,
                                      pin_big_cores == JNI_TRUE,
                                      out_text, stats);
  } catch (...) {
    if (cb.obj != nullptr) {
      env->DeleteGlobalRef(cb.obj);
    }
    throw_runtime(env, "unexpected native failure during vision generation");
    return nullptr;
  }

  if (cb.obj != nullptr) {
    env->DeleteGlobalRef(cb.obj);
  }

  if (env->ExceptionCheck()) {
    return nullptr;
  }

  g_last_status = completed ? 0 : 1;
  {
    std::lock_guard<std::mutex> stats_lock(g_stats_mutex);
    g_stats[0] = static_cast<float>(stats.prompt_tokens);
    g_stats[1] = static_cast<float>(stats.prompt_ms);
    g_stats[2] = static_cast<float>(stats.gen_tokens);
    g_stats[3] = static_cast<float>(stats.gen_ms);
    g_stats[4] = stats.gen_ms > 0.0
                     ? static_cast<float>(stats.gen_tokens * 1000.0 / stats.gen_ms)
                     : 0.0f;
  }

  return to_jstring_utf8(env, out_text);
}

} // extern "C"
