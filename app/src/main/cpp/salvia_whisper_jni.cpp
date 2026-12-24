// Salvia Offline AI — JNI bridge to whisper.cpp (ggml-org/whisper.cpp v1.9.5).
//
// Shares libsalvia_llama.so with the llama.cpp bridge and links the SAME ggml
// (whisper.cpp reuses the parent-provided ggml target). One model at a time,
// cancelled through an atomic flag, audio in as 16 kHz mono float32.

#include <jni.h>

#include <android/log.h>

#include <atomic>
#include <cstdio>
#include <cstring>
#include <mutex>
#include <string>
#include <vector>
#include <unistd.h>

#include "whisper.h"
#include "ggml-backend.h"

#define LOG_TAG "SalviaWhisper"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

namespace {

std::mutex             g_mutex;
whisper_context *      g_ctx = nullptr;
std::atomic<bool>      g_cancel{false};
std::string            g_last_transcript;
std::string            g_last_language;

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

jstring to_jstring_utf8(JNIEnv * env, const std::string & s) {
  if (!ensure_string_ctor_cache(env)) {
    return nullptr;
  }
  const jsize byte_len = static_cast<jsize>(s.size());
  jbyteArray bytes = env->NewByteArray(byte_len);
  if (bytes == nullptr) {
    if (env->ExceptionCheck()) env->ExceptionClear();
    return nullptr;
  }
  if (byte_len > 0) {
    env->SetByteArrayRegion(bytes, 0, byte_len, reinterpret_cast<const jbyte *>(s.data()));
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

bool abort_callback_fn(void * /*user_data*/) {
  return g_cancel.load(std::memory_order_relaxed);
}

// True only when this build of ggml actually carries a GPU (e.g. Vulkan)
// device. A CPU-only build (the default APK) reports false — whisper must
// never claim GPU work that cannot run.
bool gpu_backend_available() {
  return ggml_backend_dev_by_type(GGML_BACKEND_DEVICE_TYPE_GPU) != nullptr;
}

whisper_context * load_from_owned_fd(int fd) {
  char proc_path[64];
  snprintf(proc_path, sizeof(proc_path), "/proc/self/fd/%d", static_cast<int>(fd));

  whisper_context_params cparams = whisper_context_default_params();
  cparams.use_gpu = gpu_backend_available();
  cparams.flash_attn = true;

  whisper_context * ctx = whisper_init_from_file_with_params(proc_path, cparams);
  if (ctx != nullptr) {
    close(static_cast<int>(fd));
    return ctx;
  }

  // Fallback for FDs that cannot be re-opened: read into memory once.
  FILE * f = fdopen(static_cast<int>(fd), "rb");
  if (f == nullptr) {
    close(static_cast<int>(fd));
    return nullptr;
  }
  static constexpr size_t kMaxWhisperBufferBytes = 2ULL * 1024 * 1024 * 1024;
  std::vector<unsigned char> buffer;
  unsigned char chunk[1 << 20];
  size_t n;
  while ((n = fread(chunk, 1, sizeof(chunk), f)) > 0) {
    if (buffer.size() + n > kMaxWhisperBufferBytes) {
      LOGE("whisper model exceeds fallback in-memory safety cap (2 GB)");
      fclose(f);
      return nullptr;
    }
    buffer.insert(buffer.end(), chunk, chunk + n);
  }
  fclose(f); // consumes fd
  if (buffer.empty()) {
    return nullptr;
  }
  return whisper_init_from_buffer_with_params(buffer.data(), buffer.size(), cparams);
}

} // namespace

extern "C" {

JNIEXPORT jstring JNICALL
Java_com_example_core_asr_NativeWhisper_nativeWhisperLoadFromFd(JNIEnv * env, jobject, jint fd) {
  std::lock_guard<std::mutex> lock(g_mutex);
  if (g_ctx != nullptr) {
    whisper_free(g_ctx);
    g_ctx = nullptr;
  }
  g_ctx = load_from_owned_fd(static_cast<int>(fd));
  if (g_ctx == nullptr) {
    return to_jstring_utf8(env, "whisper.cpp could not load this model file");
  }
  LOGI("whisper model loaded");
  return nullptr;
}

JNIEXPORT jstring JNICALL
Java_com_example_core_asr_NativeWhisper_nativeWhisperLoadFromPath(JNIEnv * env, jobject,
                                                                  jstring jpath) {
  std::lock_guard<std::mutex> lock(g_mutex);
  if (g_ctx != nullptr) {
    whisper_free(g_ctx);
    g_ctx = nullptr;
  }
  const std::string path = jstring_to_std(env, jpath);
  whisper_context_params cparams = whisper_context_default_params();
  cparams.use_gpu = gpu_backend_available();
  cparams.flash_attn = true;
  g_ctx = whisper_init_from_file_with_params(path.c_str(), cparams);
  if (g_ctx == nullptr) {
    return to_jstring_utf8(env, "whisper.cpp could not load this model file");
  }
  LOGI("whisper model loaded from path");
  return nullptr;
}

JNIEXPORT void JNICALL
Java_com_example_core_asr_NativeWhisper_nativeWhisperFree(JNIEnv *, jobject) {
  std::lock_guard<std::mutex> lock(g_mutex);
  if (g_ctx != nullptr) {
    whisper_free(g_ctx);
    g_ctx = nullptr;
  }
  g_last_transcript.clear();
  g_last_language.clear();
}

// Deliberately does NOT take g_mutex: nativeWhisperTranscribe holds that mutex
// for the whole run, so the only way to interrupt a long transcription is to
// flip the atomic cancel flag from another thread while it is running.
JNIEXPORT void JNICALL
Java_com_example_core_asr_NativeWhisper_nativeWhisperCancel(JNIEnv *, jobject) {
  g_cancel.store(true, std::memory_order_relaxed);
}

JNIEXPORT jstring JNICALL
Java_com_example_core_asr_NativeWhisper_nativeWhisperTranscribe(
    JNIEnv * env, jobject, jfloatArray jsamples, jint n_samples,
    jint n_threads, jstring jlanguage, jboolean translate) {
  std::lock_guard<std::mutex> lock(g_mutex);
  if (g_ctx == nullptr) {
    return to_jstring_utf8(env, "no whisper model is loaded");
  }
  if (jsamples == nullptr || n_samples <= 0) {
    return to_jstring_utf8(env, "empty audio");
  }
  const jsize arr_len = env->GetArrayLength(jsamples);
  if (n_samples > arr_len) {
    return to_jstring_utf8(env, "invalid sample count");
  }

  std::vector<float> samples(static_cast<size_t>(n_samples));
  env->GetFloatArrayRegion(jsamples, 0, n_samples, samples.data());
  if (env->ExceptionCheck()) {
    env->ExceptionClear();
    return to_jstring_utf8(env, "could not read audio samples");
  }

  g_cancel.store(false, std::memory_order_relaxed);

  whisper_full_params params = whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
  params.n_threads = n_threads > 0 ? (n_threads > 8 ? 8 : n_threads) : 4;
  params.translate = translate == JNI_TRUE;
  params.print_progress = false;
  params.print_realtime = false;
  params.print_timestamps = false;
  params.print_special = false;
  params.no_context = false;
  params.abort_callback = abort_callback_fn;
  params.abort_callback_user_data = nullptr;

  std::string language = jstring_to_std(env, jlanguage);
  params.language = language.empty() ? nullptr : language.c_str();
  params.detect_language = language.empty();

  const int rc = whisper_full(g_ctx, params, samples.data(), n_samples);
  if (rc != 0) {
    return to_jstring_utf8(env, g_cancel.load() ? "transcription cancelled" : "whisper_full failed");
  }

  std::string out;
  const int n_segments = whisper_full_n_segments(g_ctx);
  for (int i = 0; i < n_segments; i++) {
    const char * text = whisper_full_get_segment_text(g_ctx, i);
    if (text != nullptr) {
      out += text;
    }
  }

  g_last_transcript = out;
  const int lang_id = whisper_full_lang_id(g_ctx);
  g_last_language = lang_id >= 0 ? whisper_lang_str(lang_id) : (language.empty() ? "auto" : language);
  return nullptr;
}

JNIEXPORT jstring JNICALL
Java_com_example_core_asr_NativeWhisper_nativeWhisperTranscript(JNIEnv * env, jobject) {
  std::lock_guard<std::mutex> lock(g_mutex);
  return to_jstring_utf8(env, g_last_transcript);
}

JNIEXPORT jstring JNICALL
Java_com_example_core_asr_NativeWhisper_nativeWhisperLastLanguage(JNIEnv * env, jobject) {
  std::lock_guard<std::mutex> lock(g_mutex);
  return to_jstring_utf8(env, g_last_language);
}

JNIEXPORT jstring JNICALL
Java_com_example_core_asr_NativeWhisper_nativeWhisperModelLabel(JNIEnv * env, jobject) {
  std::lock_guard<std::mutex> lock(g_mutex);
  return to_jstring_utf8(env, g_ctx != nullptr ? "whisper.cpp" : "");
}

} // extern "C"
