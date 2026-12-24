package com.example.core.localization

import com.example.core.model.CompatibilityLevel
import com.example.core.model.ModelCapability
import com.example.files.FileCategory
import com.example.hardware.PerformanceMode

object AppStrings {
  // Navigation Tabs
  fun tabChat(lang: AppLanguage) = if (lang == AppLanguage.FA) "گفت‌وگو" else "Chat"
  fun tabModels(lang: AppLanguage) = if (lang == AppLanguage.FA) "مدل‌ها" else "Models"
  fun tabFiles(lang: AppLanguage) = if (lang == AppLanguage.FA) "اسناد و RAG" else "Files & RAG"
  fun tabImage(lang: AppLanguage) = if (lang == AppLanguage.FA) "تصویرساز" else "Image"
  fun tabVoice(lang: AppLanguage) = if (lang == AppLanguage.FA) "صوت" else "Voice"
  fun tabPerformance(lang: AppLanguage) = if (lang == AppLanguage.FA) "سخت‌افزار" else "Hardware"
  fun tabSettings(lang: AppLanguage) = if (lang == AppLanguage.FA) "تنظیمات" else "Settings"

  fun screenTitle(lang: AppLanguage, name: String): String = when (name) {
    "CHAT" -> tabChat(lang)
    "MODELS" -> tabModels(lang)
    "FILES" -> tabFiles(lang)
    "IMAGE" -> tabImage(lang)
    "VOICE" -> tabVoice(lang)
    "PERFORMANCE" -> tabPerformance(lang)
    "SETTINGS" -> tabSettings(lang)
    else -> name
  }

  // App Title & Tagline
  fun appTitle(lang: AppLanguage) = "Sali-Localo"
  fun appSubtitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "استنتاج آفلاین روی دستگاه • بهینه‌شده برای شیائومی و HyperOS"
  else
    "On-device offline inference • Tuned for Xiaomi & HyperOS"

  fun drawerHeaderSubtitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "موتور محلی llama.cpp & whisper.cpp روی دستگاه"
  else
    "On-device llama.cpp & whisper.cpp workspace"

  fun newChat(lang: AppLanguage) = if (lang == AppLanguage.FA) "گفت‌وگوی جدید" else "New Chat"
  fun recentSessions(lang: AppLanguage) = if (lang == AppLanguage.FA) "گفت‌وگوهای اخیر" else "Recent Sessions"
  fun noChatsYet(lang: AppLanguage) = if (lang == AppLanguage.FA) "هنوز گفت‌وگویی ثبت نشده است" else "No chat sessions yet"
  fun activeHardwareStatus(lang: AppLanguage) = if (lang == AppLanguage.FA) "وضعیت سخت‌افزار" else "Hardware Telemetry"
  fun freeRamShort(lang: AppLanguage) = if (lang == AppLanguage.FA) "رم آزاد" else "Free RAM"
  fun temperatureShort(lang: AppLanguage) = if (lang == AppLanguage.FA) "دما" else "Temp"
  fun exportMarkdown(lang: AppLanguage) = if (lang == AppLanguage.FA) "خروجی Markdown" else "Export Markdown"
  fun exportedMarkdownNotice(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "متن کامل گفت‌وگو با فرمت Markdown کپی شد."
  else
    "Full conversation copied in Markdown format."

  // Chat Screen
  fun inputPlaceholder(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "پیام خود را بنویسید (کد، پرسش، تحلیل فایل یا تصویر)..."
  else
    "Ask anything offline (code, Q&A, file/ZIP analysis, vision)..."

  fun send(lang: AppLanguage) = if (lang == AppLanguage.FA) "ارسال" else "Send"
  fun stop(lang: AppLanguage) = if (lang == AppLanguage.FA) "توقف" else "Stop"
  fun attachFile(lang: AppLanguage) = if (lang == AppLanguage.FA) "پیوست فایل" else "Attach file"
  fun openDrawerDesc(lang: AppLanguage) = if (lang == AppLanguage.FA) "باز کردن منوی نشست‌ها" else "Open sessions menu"
  fun closeDialogDesc(lang: AppLanguage) = if (lang == AppLanguage.FA) "بستن" else "Close"
  fun switchModelSlot(lang: AppLanguage) = if (lang == AppLanguage.FA) "مدل‌ها" else "Models"
  fun tuningBadgeLabel(lang: AppLanguage) = if (lang == AppLanguage.FA) "تنظیم شیائومی" else "Xiaomi Tune"
  fun noModelLoadedBadge(lang: AppLanguage) = if (lang == AppLanguage.FA) "مدلی بارگذاری نشده" else "No model loaded"
  fun loadModelAction(lang: AppLanguage) = if (lang == AppLanguage.FA) "بارگذاری مدل" else "Load Model"
  fun readyBadge(lang: AppLanguage) = if (lang == AppLanguage.FA) "آماده" else "Ready"
  fun visionReadyBadge(lang: AppLanguage) = if (lang == AppLanguage.FA) "بینایی فعال" else "Vision On"
  fun offlineIndicatorBadge(lang: AppLanguage) = if (lang == AppLanguage.FA) "حالت آفلاین" else "Offline Mode"
  fun thinking(lang: AppLanguage) = if (lang == AppLanguage.FA) "در حال استدلال و تولید پاسخ..." else "Thinking & generating..."
  fun streamingLabel(lang: AppLanguage) = if (lang == AppLanguage.FA) "در حال استنتاج" else "Streaming"
  fun copyText(lang: AppLanguage) = if (lang == AppLanguage.FA) "کپی" else "Copy"
  fun copiedText(lang: AppLanguage) = if (lang == AppLanguage.FA) "کپی شد" else "Copied"
  fun readAloud(lang: AppLanguage) = if (lang == AppLanguage.FA) "خواندن صوتی" else "Read aloud"
  fun stopSpeech(lang: AppLanguage) = if (lang == AppLanguage.FA) "توقف صدا" else "Stop audio"
  fun translateToPersian(lang: AppLanguage) = if (lang == AppLanguage.FA) "ترجمه به فارسی" else "Translate to Persian"
  fun translationResultTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "ترجمهٔ آفلاین" else "Offline Translation"
  fun userRoleLabel(lang: AppLanguage) = if (lang == AppLanguage.FA) "شما" else "You"
  fun assistantRoleLabel(lang: AppLanguage) = "Sali AI"

  fun thinkingDuration(lang: AppLanguage, seconds: String) = if (lang == AppLanguage.FA)
    "مدت تفکر: $seconds ثانیه"
  else
    "Thought for $seconds s"

  fun tokensPerSec(lang: AppLanguage, speed: String) = if (lang == AppLanguage.FA)
    "$speed توکن/ثانیه"
  else
    "$speed tok/s"

  fun modelThinkingProcess(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "زنجیرهٔ تفکر مدل (Reasoning Trace)"
  else
    "Model Reasoning Trace"

  fun clickToExpandThinking(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "نمایش"
  else
    "Expand"

  fun clickToCollapseThinking(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "بستن"
  else
    "Collapse"

  // Quick Action Prompts
  fun promptCode(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "یک اسکریپت پایتون بنویس"
  else
    "Write a Python script"

  fun promptImage(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "یک تصویر بنفش ویولت و نارنجی ذغالی بکش"
  else
    "Draw a violet & glowing ember artwork"

  fun promptZip(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "تحلیل ساختار فایل ZIP"
  else
    "Inspect & analyze ZIP archive"

  fun promptXiaomi(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "تنظیمات سخت‌افزار شیائومی"
  else
    "Xiaomi hardware tuning"

  // Models Hub
  fun modelsTitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "مدیریت مدل‌های محلی"
  else
    "Local AI Models Manager"

  fun modelsSubtitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "مدل‌های ذخیره‌شده با دسترسی دائمی و اسلات فعال RAM"
  else
    "Persisted GGUF models & active RAM execution slot"

  fun importModel(lang: AppLanguage) = if (lang == AppLanguage.FA) "وارد کردن GGUF" else "Import GGUF"
  fun importMmproj(lang: AppLanguage) = if (lang == AppLanguage.FA) "پروژکتور بینایی (mmproj)" else "Vision Projector (mmproj)"
  fun activeSlotsTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "اسلات‌های حافظه" else "Memory Slots"
  fun slotA(lang: AppLanguage) = if (lang == AppLanguage.FA) "اسلات متنی (llama.cpp)" else "Text Slot (llama.cpp)"
  fun slotB(lang: AppLanguage) = if (lang == AppLanguage.FA) "اسلات تصویر (پیش‌نمایش رویه‌ای)" else "Image Slot (Procedural Preview)"
  fun loadToRam(lang: AppLanguage) = if (lang == AppLanguage.FA) "بارگذاری در RAM" else "Load to RAM"
  fun unloadFromRam(lang: AppLanguage) = if (lang == AppLanguage.FA) "تخلیه از RAM" else "Unload"
  fun deleteModel(lang: AppLanguage) = if (lang == AppLanguage.FA) "حذف از فهرست" else "Remove"
  fun activeInRamBadge(lang: AppLanguage) = if (lang == AppLanguage.FA) "فعال در RAM" else "Loaded in RAM"
  fun contextLength(lang: AppLanguage) = if (lang == AppLanguage.FA) "طول کانتکست" else "Context"
  fun quantType(lang: AppLanguage) = if (lang == AppLanguage.FA) "کوانتیزاسیون" else "Quantization"
  fun importedModelsSection(lang: AppLanguage) = if (lang == AppLanguage.FA) "مدل‌های واردشدهٔ شما" else "Your Imported Models"
  fun catalogPresetsSection(lang: AppLanguage) = if (lang == AppLanguage.FA) "پیشنهادهای بهینه برای گوشی" else "Recommended Device Models"

  // Files & RAG
  fun filesTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "اسناد، تحلیل ZIP و RAG آفلاین" else "Files, ZIP Inspector & Local RAG"
  fun filesSubtitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "ایندکس اسناد محلی و جستجوی واژگانی BM25 بدون اینترنت"
  else
    "Offline document indexing and BM25 lexical retrieval"

  fun uploadDocument(lang: AppLanguage) = if (lang == AppLanguage.FA) "پیوست سند / کد / ZIP" else "Attach Document / Code / ZIP"
  fun indexForRag(lang: AppLanguage) = if (lang == AppLanguage.FA) "حافظهٔ RAG محلی" else "Local RAG Memory"
  fun clearRagAction(lang: AppLanguage) = if (lang == AppLanguage.FA) "پاکسازی" else "Clear"
  fun inspectZip(lang: AppLanguage) = if (lang == AppLanguage.FA) "مشاهدهٔ ساختار ZIP" else "Inspect ZIP"
  fun searchRagPlaceholder(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "جستجو در بخش‌های ایندکس‌شده..."
  else
    "Search indexed document chunks..."
  fun indexedDocsLabel(lang: AppLanguage) = if (lang == AppLanguage.FA) "اسناد ایندکس‌شده" else "Indexed Docs"
  fun indexedChunksLabel(lang: AppLanguage) = if (lang == AppLanguage.FA) "قطعات متنی" else "Chunks"
  fun bm25EngineLabel(lang: AppLanguage) = if (lang == AppLanguage.FA) "امتیاز BM25" else "BM25 Match"
  fun attachedFilesTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "پرونده‌های پیوست‌شده" else "Attached Files"
  fun noAttachedFilesHint(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "فایلی انتخاب نشده است. اسناد متنی، کد یا آرشیو ZIP را برای تحلیل بارگذاری کنید."
  else
    "No files attached yet. Pick text, code, or a ZIP archive to inspect and index."
  fun ragResultsTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "نتایج بازیابی محلی" else "Retrieved Chunks"
  fun zipBombGuardTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "سپر ضد Zip-Bomb فعال است" else "Zip-Bomb Protection Active"

  // Image Hub
  fun imageTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "آتلیهٔ تصویرساز رویه‌ای" else "Procedural Image Preview"
  fun imageSubtitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "تولید الگوهای هنری و گرادیان محلی در بوم گوشی"
  else
    "Local procedural artwork generator with custom palettes"
  fun imageNoticeBanner(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "توضیح شفاف: این نسخه موتور عصبی Diffusion ندارد و خروجی یک بوم هنری رویه‌ای بر اساس سبک و مراحل انتخابی شماست."
  else
    "Honest runtime note: No diffusion weights are bundled; this studio renders layered procedural artwork on-device."
  fun imageStyleTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "سبک بصری بوم" else "Visual Style"
  fun imageStepsLabel(lang: AppLanguage) = if (lang == AppLanguage.FA) "مراحل لایه‌چینی" else "Render Layers"
  fun imagePromptHint(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "موضوع یا حال‌وهوای تصویر را توصیف کنید..."
  else
    "Describe colors, mood, or shapes..."
  fun generatePreviewAction(lang: AppLanguage) = if (lang == AppLanguage.FA) "رسم تصویر محلی" else "Render Preview"
  fun galleryTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "آثار اخیر نشست" else "Recent Session Previews"
  fun noImagesYet(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "هنوز تصویری در این نشست ساخته نشده است."
  else
    "No artworks generated in this session yet."

  // Voice Hub
  fun voiceTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "صوت، ضبط و Whisper آفلاین" else "Voice, Mic & Offline Whisper"
  fun voiceSubtitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "تبدیل گفتار به متن با whisper.cpp و پخش صوتی سیستمی"
  else
    "On-device whisper.cpp transcription & system TTS"
  fun voiceWhisperModelTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "مدل گفتار Whisper" else "Whisper ASR Model"
  fun importWhisperBtn(lang: AppLanguage) = if (lang == AppLanguage.FA) "انتخاب مدل Whisper" else "Pick Whisper Model"
  fun transcribeFileBtn(lang: AppLanguage) = if (lang == AppLanguage.FA) "رونویسی فایل صوتی" else "Transcribe Audio File"
  fun startRecordingBtn(lang: AppLanguage) = if (lang == AppLanguage.FA) "شروع ضبط میکروفون" else "Start Mic Recording"
  fun stopRecordingBtn(lang: AppLanguage) = if (lang == AppLanguage.FA) "توقف ضبط و رونویسی" else "Stop & Transcribe"
  fun transcriptTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "متن استخراج‌شده (Whisper)" else "Transcribed Text (Whisper)"
  fun sendToChatBtn(lang: AppLanguage) = if (lang == AppLanguage.FA) "ارسال به گفت‌وگو" else "Send to Chat"
  fun ttsSpeedTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "سرعت خوانش صدا (TTS)" else "Speech Playback Speed (TTS)"
  fun testTtsBtn(lang: AppLanguage) = if (lang == AppLanguage.FA) "تست خوانش صوتی" else "Test System TTS"
  fun testTtsSample(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "سلام! موتور صوتی آفلاین Sali-Localo آماده است."
  else
    "Hello! Sali-Localo offline speech playback is ready."

  // Hardware Hub
  fun hardwareTitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "پایش منابع و بهینه‌سازی شیائومی"
  else
    "Device Telemetry & Xiaomi Tuning"

  fun hardwareSubtitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "پروفایل واقعی Helio / HyperOS، مصرف رم و بنچمارک ۲ تا ۶ نخ"
  else
    "Live hardware profile, RAM headroom & 2–6 thread benchmark"

  fun profileBeastTurbo(lang: AppLanguage) = if (lang == AppLanguage.FA) "عملکرد حداکثری ایمن" else "Max Safe Turbo"
  fun profileBalanced(lang: AppLanguage) = if (lang == AppLanguage.FA) "حالت متعادل (Balanced)" else "Balanced Profile"
  fun profileEcoBattery(lang: AppLanguage) = if (lang == AppLanguage.FA) "حالت کم‌مصرف (Eco)" else "Eco Battery Profile"

  fun ramBudget(lang: AppLanguage) = if (lang == AppLanguage.FA) "حافظهٔ آزاد" else "Free RAM"
  fun sustainedCpu(lang: AppLanguage) = if (lang == AppLanguage.FA) "معماری هسته‌ها" else "CPU Topology"
  fun thermalTemp(lang: AppLanguage) = if (lang == AppLanguage.FA) "دما و حرارت" else "Thermals"
  fun runBenchmark(lang: AppLanguage) = if (lang == AppLanguage.FA) "اجرای بنچمارک ۲ تا ۶ نخ" else "Run 2–6 Thread Benchmark"
  fun stopBenchmark(lang: AppLanguage) = if (lang == AppLanguage.FA) "توقف بنچمارک" else "Stop Benchmark"
  fun benchmarkChartTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "نمودار سرعت واقعی بر اساس نخ (tok/s)" else "Measured Thread Scaling (tok/s)"
  fun hyperOsSectionTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "پایداری پس‌زمینه HyperOS" else "HyperOS Background Stability"
  fun batteryOptOk(lang: AppLanguage) = if (lang == AppLanguage.FA) "بهینه‌سازی باتری: بدون محدودیت ✅" else "Battery Saver: Unrestricted ✅"
  fun batteryOptNeedsFix(lang: AppLanguage) = if (lang == AppLanguage.FA) "بهینه‌سازی باتری: محدودیت سیستم فعال ⚠️" else "Battery Saver: Restricted ⚠️"
  fun openBatterySettingsBtn(lang: AppLanguage) = if (lang == AppLanguage.FA) "تنظیم باتری بدون محدودیت" else "Battery Unrestricted"
  fun openAutostartBtn(lang: AppLanguage) = if (lang == AppLanguage.FA) "تنظیم Autostart" else "Autostart Settings"

  // Settings
  fun settingsTitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "تنظیمات ایستگاه کاری هوش مصنوعی"
  else
    "AI Workstation Settings"

  fun settingsSubtitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "زبان برنامه، حالت کاربری و پارامترهای استنتاج"
  else
    "Language, user tier & inference parameters"

  fun languageSettingTitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "زبان اپلیکیشن (App Language)"
  else
    "App Language (زبان برنامه)"

  fun languageSettingSubtitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "تغییر آنی بین فارسی (راست‌به‌چپ) و انگلیسی (چپ‌به‌راست)"
  else
    "Instant switch between Persian (RTL) and English (LTR)"

  fun airplaneModeTest(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "نشانگر رابط کاربریِ تست آفلاین"
  else
    "Offline test UI badge (does not alter system radio)"

  fun clearCache(lang: AppLanguage) = if (lang == AppLanguage.FA) "پاکسازی حافظه RAG" else "Clear Local RAG Index"
  fun userLevel(lang: AppLanguage) = if (lang == AppLanguage.FA) "سطح نمایش کنترل‌ها" else "Control Density"
  fun securityGuaranteesTitle(lang: AppLanguage) = if (lang == AppLanguage.FA) "حریم خصوصی و معماری کاملاً محلی" else "Local Privacy Guarantees"

  // Generation parameters (real llama.cpp sampling knobs)
  fun genParamsTitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "پارامترهای تولید مدل"
  else
    "Model Generation Parameters"

  fun genParamsSubtitle(lang: AppLanguage) = if (lang == AppLanguage.FA)
    "کنترل دقیق دما، تنوع، طول پاسخ و بار پردازنده در محدودهٔ امن دستگاه"
  else
    "Fine control of temperature, diversity, token limit, and CPU load within safe limits"

  fun genTemperature(lang: AppLanguage) = if (lang == AppLanguage.FA) "دما (Temperature)" else "Temperature"
  fun genTopP(lang: AppLanguage) = if (lang == AppLanguage.FA) "نمونه‌برداری هسته‌ای (Top-p)" else "Nucleus sampling (Top-p)"
  fun genTopK(lang: AppLanguage) = if (lang == AppLanguage.FA) "برش Top-k" else "Top-k"
  fun genMaxTokens(lang: AppLanguage) = if (lang == AppLanguage.FA) "حداکثر توکن پاسخ" else "Max answer tokens"
  fun genRepeatPenalty(lang: AppLanguage) = if (lang == AppLanguage.FA) "جریمهٔ تکرار" else "Repeat penalty"
  fun genContext(lang: AppLanguage) = if (lang == AppLanguage.FA) "پنجرهٔ کانتکست (Context)" else "Context window"
  fun genThreads(lang: AppLanguage) = if (lang == AppLanguage.FA) "نخ‌های تولید پاسخ (Decode)" else "Decode CPU threads"
  fun genPromptThreads(lang: AppLanguage) = if (lang == AppLanguage.FA) "نخ‌های پردازش پرامپت (Prefill)" else "Prompt prefill threads"
  fun genKvCacheQ8(lang: AppLanguage) = if (lang == AppLanguage.FA) "کش KV کوانتایز Q8_0 + Flash Attention" else "Q8_0 KV cache + Flash Attention"
  fun genBigCorePinning(lang: AppLanguage) = if (lang == AppLanguage.FA) "قفل روی هسته‌های پرقدرت (2×A76)" else "Pin workers to big cores"
  fun genReset(lang: AppLanguage) = if (lang == AppLanguage.FA) "بازگشت به پیش‌فرض امن" else "Reset to safe defaults"

  // Localized Enum helpers (keeps existing domain properties untouched for tests)
  fun performanceModeTitle(mode: PerformanceMode, lang: AppLanguage): String = when (mode) {
    PerformanceMode.HYPER_TURBO -> profileBeastTurbo(lang)
    PerformanceMode.BALANCED -> profileBalanced(lang)
    PerformanceMode.ECO_BATTERY -> profileEcoBattery(lang)
  }

  fun performanceModeDesc(mode: PerformanceMode, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
    mode.description
  } else {
    when (mode) {
      PerformanceMode.HYPER_TURBO -> "Peak app thread throughput bounded by RAM & thermal guard"
      PerformanceMode.BALANCED -> "Balanced latency, battery efficiency, and thermals"
      PerformanceMode.ECO_BATTERY -> "Fewer threads for cooler sustained temperature and battery life"
    }
  }

  fun fileCategoryLabel(category: FileCategory, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
    category.label
  } else {
    when (category) {
      FileCategory.ZIP -> "ZIP Archive"
      FileCategory.IMAGE -> "Image"
      FileCategory.CODE -> "Source Code"
      FileCategory.DOCUMENT -> "Document"
      FileCategory.GGUF -> "GGUF Model"
      FileCategory.OTHER -> "Data File"
    }
  }

  fun modelCapabilityLabel(cap: ModelCapability, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
    cap.labelFa
  } else {
    when (cap) {
      ModelCapability.TEXT -> "Text LLM"
      ModelCapability.CODE -> "Code"
      ModelCapability.VISION -> "Vision"
      ModelCapability.IMAGE_GENERATION -> "Image Gen"
      ModelCapability.SPEECH_TO_TEXT -> "Speech-to-Text"
      ModelCapability.TEXT_TO_SPEECH -> "Text-to-Speech"
      ModelCapability.OCR -> "OCR"
      ModelCapability.EMBEDDING -> "Embedding"
      ModelCapability.RERANKER -> "Reranker"
    }
  }

  fun compatibilityTitle(level: CompatibilityLevel, lang: AppLanguage): String = if (lang == AppLanguage.FA) {
    level.titleFa
  } else {
    when (level) {
      CompatibilityLevel.READY -> "Compatible & Ready ✅"
      CompatibilityLevel.LIMITED -> "Memory Constrained ⚠️"
      CompatibilityLevel.REQUIRES_CONVERSION -> "Conversion Required 🔄"
      CompatibilityLevel.UNSUPPORTED -> "Unsupported ❌"
    }
  }
}
