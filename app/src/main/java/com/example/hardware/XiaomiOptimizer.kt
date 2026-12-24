package com.example.hardware

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Process
import com.example.core.localization.AppLanguage
import com.example.core.performance.CpuTopologyDetector
import java.util.Locale

// These profiles only select app-side scheduling preferences. Android/HyperOS retain control of
// CPU affinity, clocks, GPU power and thermal protection.
enum class PerformanceMode(val title: String, val description: String, val threadsMultiplier: Float) {
  HYPER_TURBO("عملکرد حداکثریِ ایمن", "بیشترین موازی‌سازی برنامه؛ محدود به گارد حافظه و حرارت اندروید", 1.0f),
  BALANCED("متعادل", "تعادل بین پاسخ‌گویی، مصرف باتری و گرما", 0.7f),
  ECO_BATTERY("کم‌مصرف", "موازی‌سازی کمتر برای کاهش مصرف و گرمای تولیدشده", 0.4f)
}

data class HardwareTelemetry(
  val isXiaomiDevice: Boolean,
  val deviceModel: String,
  val brandName: String,
  val hyperOsVersion: String,
  val cpuCores: Int,
  /** Zero means the public system interfaces did not reveal the CPU cluster topology. */
  val performanceCores: Int,
  val efficiencyCores: Int,
  val totalRamGb: Float,
  val availRamGb: Float,
  val ramUsagePercent: Int,
  /** -1 means unavailable. */
  val batteryLevel: Int,
  /** Battery temperature, not CPU/GPU temperature. */
  val batteryTempCelsius: Float?,
  val isCharging: Boolean,
  val chipsetName: String
)

/**
 * Device-specific starting point. Threads are split deliberately: generation is
 * memory-bandwidth bound, so it uses four workers on this 2+6 CPU instead of all eight;
 * prompt ingestion can use two more workers because it is throughput bound. Android still
 * owns scheduling, so this is a worker count rather than a CPU-affinity pin.
 * These are conservative recommendations, not measured tokens/sec numbers.
 */
data class DeviceTuningProfile(
  val isTargetDevice: Boolean,
  val deviceLabel: String,
  val generationThreads: Int,
  val promptThreads: Int,
  val contextTokens: Int,
  val recommendedModel: String,
  val notes: List<String>,
  val kvCacheModeLabel: String = "Q8_0 + Flash Attention",
  val bigCorePinningRecommended: Boolean = true
)

data class ThreadBenchmarkSample(
  val threads: Int,
  val promptMs: Long,
  val genMs: Long,
  val promptTokensPerSec: Float,
  val genTokensPerSec: Float,
  val kvQ8Active: Boolean,
  val batteryTempCelsius: Float?
)

data class BenchmarkAutoSelection(
  val optimalGenThreads: Int,
  val optimalPromptThreads: Int,
  val recommendedMode: PerformanceMode,
  val peakGenTokPerSec: Float,
  val peakPromptTokPerSec: Float
)

object XiaomiOptimizer {
  fun isXiaomiFamily(): Boolean {
    val brand = Build.BRAND.lowercase(Locale.ROOT)
    val manufacturer = Build.MANUFACTURER.lowercase(Locale.ROOT)
    return brand.contains("xiaomi") || brand.contains("redmi") || brand.contains("poco") ||
      manufacturer.contains("xiaomi") || manufacturer.contains("redmi")
  }

  fun getChipsetRecommendation(lang: AppLanguage = AppLanguage.FA): String {
    val detectedSoc = detectSocName(lang)
    val isFa = lang == AppLanguage.FA
    return if (isHelioG100Family()) {
      if (isFa) {
        "تراشهٔ Helio G100-Ultra / G99 ($detectedSoc) شناسایی شد: مسیر ARMv8.2 DotProd+FP16، کش KV کوانتایزشده Q8_0 و قفل هسته‌های بزرگ 2×A76 آماده است."
      } else {
        "Helio G100-Ultra / G99 ($detectedSoc) detected: ARMv8.2 DotProd+FP16 path, Q8_0 quantized KV cache, and 2×A76 big-core scheduling ready."
      }
    } else if (isXiaomiFamily()) {
      if (isFa) {
        "دستگاه Xiaomi/Redmi شناسایی شد؛ SoC گزارش‌شده توسط Android: $detectedSoc. کش KV Q8_0 و بنچمارک خودکار نخ‌ها فعال است."
      } else {
        "Xiaomi/Redmi device detected; reported SoC: $detectedSoc. Q8_0 KV cache and automatic thread benchmark are active."
      }
    } else {
      if (isFa) {
        "SoC گزارش‌شده توسط Android: $detectedSoc. پروفایل محافظه‌کارانهٔ ARM64 فعال است."
      } else {
        "Reported Android SoC: $detectedSoc. Conservative ARM64 profile active."
      }
    }
  }

  fun getHyperOsVersion(lang: AppLanguage = AppLanguage.FA): String {
    val version = getSystemProperty("ro.mi.os.version.name")
    if (version.isNotBlank()) return "HyperOS $version"
    val miuiVersion = getSystemProperty("ro.miui.ui.version.name")
    if (miuiVersion.isNotBlank()) return "MIUI $miuiVersion"
    return if (lang == AppLanguage.FA) "نسخهٔ HyperOS نامشخص" else "HyperOS version unknown"
  }

  private fun getSystemProperty(key: String): String = try {
    val clazz = Class.forName("android.os.SystemProperties")
    val getMethod = clazz.getMethod("get", String::class.java)
    (getMethod.invoke(null, key) as? String).orEmpty()
  } catch (_: Exception) {
    ""
  }

  private fun detectSocName(lang: AppLanguage = AppLanguage.FA): String {
    val systemSoc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      listOf(Build.SOC_MANUFACTURER, Build.SOC_MODEL)
        .filter(String::isNotBlank)
        .joinToString(" ")
    } else {
      ""
    }
    val fallback = if (lang == AppLanguage.FA) "نامشخص" else "Unknown"
    return systemSoc.ifBlank { Build.HARDWARE.takeIf(String::isNotBlank) ?: fallback }
  }

  fun getTelemetry(context: Context): HardwareTelemetry {
    val appContext = context.applicationContext
    val activityManager = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    activityManager?.getMemoryInfo(memInfo)

    val totalRamGb = memInfo.totalMem / (1024f * 1024f * 1024f)
    val availRamGb = memInfo.availMem / (1024f * 1024f * 1024f)
    val ramPercent = if (memInfo.totalMem > 0L) {
      (((memInfo.totalMem - memInfo.availMem).toFloat() / memInfo.totalMem) * 100f).toInt().coerceIn(0, 100)
    } else {
      0
    }

    val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
    val topology = CpuTopologyDetector.detect(cores)
    val batteryStatus: Intent? = appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val batteryPct = if (level >= 0 && scale > 0) ((level / scale.toFloat()) * 100).toInt().coerceIn(0, 100) else -1
    val tempRaw = batteryStatus?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
    val batteryTempC = if (tempRaw >= 0) tempRaw / 10f else null
    val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

    return HardwareTelemetry(
      isXiaomiDevice = isXiaomiFamily(),
      deviceModel = Build.MODEL.takeIf(String::isNotBlank) ?: "Android device",
      brandName = Build.BRAND.takeIf(String::isNotBlank)?.replaceFirstChar { it.uppercase() } ?: "Unknown",
      hyperOsVersion = getHyperOsVersion(),
      cpuCores = cores,
      performanceCores = topology.performanceCores,
      efficiencyCores = topology.efficiencyCores,
      totalRamGb = (totalRamGb * 10).toInt() / 10f,
      availRamGb = (availRamGb * 10).toInt() / 10f,
      ramUsagePercent = ramPercent,
      batteryLevel = batteryPct,
      batteryTempCelsius = batteryTempC,
      isCharging = isCharging,
      chipsetName = detectSocName()
    )
  }

  /**
   * Generation threads for this profile. More threads than physical big cores often make
   * generation slower and hotter because llama.cpp is memory-bandwidth bound. On the Redmi
   * Note 14 Pro 4G (Helio G100-Ultra / 2×A76 + 6×A55), 2–4 workers avoid A55 stragglers.
   */
  fun getOptimalThreadCount(mode: PerformanceMode): Int {
    val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
    val topology = CpuTopologyDetector.detect(cores)
    val bigCores = if (topology.isKnown) {
      topology.performanceCores
    } else {
      (cores / 4).coerceAtLeast(1)
    }
    val ceiling = (bigCores * 2).coerceIn(2, 6).coerceAtMost(cores)
    val threads = when (mode) {
      PerformanceMode.HYPER_TURBO -> ceiling
      PerformanceMode.BALANCED -> maxOf(bigCores, (ceiling * 3) / 4)
      PerformanceMode.ECO_BATTERY -> minOf(bigCores, ceiling / 2).coerceAtLeast(1)
    }
    return threads.coerceIn(1, cores)
  }

  fun getDeviceTuningProfile(mode: PerformanceMode, lang: AppLanguage = AppLanguage.FA): DeviceTuningProfile {
    val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
    val generationThreads = getOptimalThreadCount(mode)
    val promptThreads = (generationThreads + 2)
      .coerceAtMost(6)
      .coerceAtMost(cores)
      .coerceAtLeast(generationThreads)
    val isG100Family = isHelioG100Family()
    val modelName = Build.MODEL.takeIf(String::isNotBlank) ?: "Android device"
    val isFa = lang == AppLanguage.FA

    return if (isG100Family) {
      DeviceTuningProfile(
        isTargetDevice = true,
        deviceLabel = "$modelName • Helio G100-Ultra (2×A76 + 6×A55)",
        generationThreads = generationThreads,
        promptThreads = promptThreads,
        contextTokens = 2048,
        recommendedModel = if (isFa) {
          "بهترین مدل روزمره: Qwen2.5-3B یا Llama-3.2-3B با Q4_K_M (بسیار روان)؛ با کش KV کوانتایز Q8_0 مدل‌های 7B/8B نیز با رم کمتر اجرا می‌شوند."
        } else {
          "Best daily pick: Qwen2.5-3B or Llama-3.2-3B (Q4_K_M) for smooth output; Q8_0 KV cache lets 7B/8B models run with far less RAM."
        },
        notes = if (isFa) {
          listOf(
            "Flash Attention + Q8_0 KV Cache مصرف رم KV را نزدیک به نصف کاهش می‌دهد.",
            "مسیر ARMv8.2 DotProd+FP16 (بدون Vulkan/KleidiAI) گرما و پهنای‌باند LPDDR4X را بهینه نگه می‌دارد.",
            "HyperOS: Autostart را روشن و صرفه‌جویی باتری Sali-Localo را روی «بدون محدودیت» بگذارید.",
            "دمای باتری بالای ۴۲°C یعنی شروع throttling؛ بنچمارک ۲ تا ۶ نخ بهترین تعادل گرما و سرعت را انتخاب می‌کند."
          )
        } else {
          listOf(
            "Flash Attention + Q8_0 KV Cache cuts KV memory usage nearly in half.",
            "ARMv8.2 DotProd+FP16 path keeps thermals and LPDDR4X bandwidth balanced.",
            "HyperOS: Enable Autostart and set battery saver for Sali-Localo to Unrestricted.",
            "Battery temps above 42°C signal throttling; the 2–6 thread sweep picks the coolest sweet spot."
          )
        },
        kvCacheModeLabel = "Q8_0 + Flash Attention",
        bigCorePinningRecommended = true
      )
    } else {
      DeviceTuningProfile(
        isTargetDevice = false,
        deviceLabel = "$modelName • ${detectSocName(lang)}",
        generationThreads = generationThreads,
        promptThreads = promptThreads,
        contextTokens = 2048,
        recommendedModel = if (isFa) {
          "با بنچمارک ۲ تا ۶ نخ روی دستگاه انتخاب کنید؛ ۳B–۴B Q4_K_M نقطهٔ شروع بسیار روان است."
        } else {
          "Run the 2–6 thread on-device sweep to tune; 3B–4B Q4_K_M is a smooth starting point."
        },
        notes = if (isFa) {
          listOf(
            "تعداد نخ تولید و پردازش پرامپت جداگانه تنظیم می‌شوند تا پهنای‌باند رم اشباع نشود.",
            "کش KV Q8_0 به‌همراه سرویس پس‌زمینه HyperOS برای پاسخ‌های طولانی فعال است."
          )
        } else {
          listOf(
            "Decode and prefill thread counts are tuned separately to avoid saturating memory bandwidth.",
            "Q8_0 KV cache works with the foreground service for uninterrupted long answers."
          )
        },
        kvCacheModeLabel = "Q8_0 + Flash Attention",
        bigCorePinningRecommended = true
      )
    }
  }

  /**
   * Selects the best thread configuration from real on-device sweep measurements.
   * Decode is memory-bandwidth bound, so if a lower thread count reaches >= 95% of
   * peak decode tok/s it wins for noticeably cooler sustained thermals.
   */
  fun selectOptimalBenchmarkConfig(samples: List<ThreadBenchmarkSample>): BenchmarkAutoSelection? {
    val valid = samples.filter { it.genTokensPerSec > 0f }
    if (valid.isEmpty()) return null

    val peakGen = valid.maxOf { it.genTokensPerSec }
    val genThreshold = peakGen * 0.95f
    val bestGenSample = valid
      .filter { it.genTokensPerSec >= genThreshold }
      .minWithOrNull(compareBy<ThreadBenchmarkSample> { it.threads }.thenByDescending { it.genTokensPerSec })
      ?: valid.maxBy { it.genTokensPerSec }

    val bestPromptSample = valid.maxByOrNull { it.promptTokensPerSec } ?: bestGenSample
    val recommendedMode = when {
      bestGenSample.threads <= 2 -> PerformanceMode.ECO_BATTERY
      bestGenSample.threads <= 3 -> PerformanceMode.BALANCED
      else -> PerformanceMode.HYPER_TURBO
    }

    return BenchmarkAutoSelection(
      optimalGenThreads = bestGenSample.threads,
      optimalPromptThreads = maxOf(bestGenSample.threads, bestPromptSample.threads),
      recommendedMode = recommendedMode,
      peakGenTokPerSec = bestGenSample.genTokensPerSec,
      peakPromptTokPerSec = bestPromptSample.promptTokensPerSec
    )
  }

  private fun isHelioG100Family(): Boolean {
    val hardware = buildString {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        append(Build.SOC_MODEL).append(' ').append(Build.SOC_MANUFACTURER).append(' ')
      }
      append(Build.HARDWARE).append(' ')
      append(Build.BOARD).append(' ')
      append(Build.DEVICE).append(' ')
      append(Build.MODEL)
    }.lowercase(Locale.ROOT)
    return hardware.contains("g100") ||
      hardware.contains("g99") ||
      hardware.contains("mt6789") ||
      hardware.contains("obsidian") ||
      hardware.contains("24116")
  }

  /** Must only be called from a worker thread; never raise the Android UI thread priority. */
  fun applyThreadPriority(mode: PerformanceMode) {
    try {
      val priority = when (mode) {
        PerformanceMode.HYPER_TURBO, PerformanceMode.BALANCED -> Process.THREAD_PRIORITY_DEFAULT
        PerformanceMode.ECO_BATTERY -> Process.THREAD_PRIORITY_BACKGROUND
      }
      Process.setThreadPriority(priority)
    } catch (_: Exception) {
      // Scheduling is controlled by Android/HyperOS; failure is non-fatal.
    }
  }
}
