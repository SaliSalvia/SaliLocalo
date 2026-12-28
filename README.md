<div align="center">

# Sali-Localo
### Fully Offline AI Assistant on Android

**The language model runs on your phone — no account, no cloud server, no data ever leaves the device.**

![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![Offline](https://img.shields.io/badge/Execution-100%25%20Offline-0A7F5A)
![Runtime](https://img.shields.io/badge/Runtime-llama.cpp-blue)
![Models](https://img.shields.io/badge/Model%20Format-GGUF-purple)
![License](https://img.shields.io/badge/License-MIT-0A7F5A)

</div>

---

## What is this?

**Sali-Localo** is a native Android environment for running local language models. The user picks a **GGUF** model file and inference runs on the device CPU. The app is designed for offline use and — per the project's own documentation — holds **no internet permission**: conversations, files and processed audio are never sent to a server.

The goal is not just another chat UI. The focus is on native runtime integration, memory management, thermal control, local retrieval and keeping the experience usable on mid-range hardware.

## Capabilities

| Area | Capability |
|---|---|
| Local inference | GGUF models on llama.cpp with token-by-token generation |
| Conversation | Multi-turn chat, generation cancel, history management |
| Resource management | mmap-based loading, thread control, memory pressure + thermal monitoring |
| Knowledge retrieval | Local BM25 search with Persian text normalization (Arabic/Persian chars, digits, ZWNJ) and context injection into the model |
| File intake | ZIP extraction and supported document formats |
| Vision | Image processing via the mtmd path with a compatible mmproj projector |
| Audio | Offline transcription with whisper.cpp and a local Whisper model |
| Accessibility | Text-to-speech via Android system TTS, Markdown output |

### Capability transparency

Shipped features are separated from planned ones. For example, the README explicitly states that a Diffusion-based image-generation engine is **not** included in the app package — the presence of a UI section alone never implies a working engine.

## Tech stack

- **Android:** Kotlin, Jetpack Compose, Material 3
- **Inference:** native llama.cpp engine, GGUF models
- **Audio:** whisper.cpp offline transcription
- **Vision:** mtmd multimodal path
- **Retrieval:** local BM25 with Persian normalization
- **Native layer:** JNI bindings to C/C++ libraries

## Build from source

```bash
./gradlew assembleDebug
```

Native dependencies are fetched at build time per the repository's build guide; a signed release requires the repo's documented native toolchain setup and CI configuration.

## Privacy & limitations

- Model execution and document retrieval happen locally
- No cloud account is needed
- Output quality and speed depend on model size, quantization, free RAM, CPU and thermal state
- Model output can be wrong — human review is required for critical decisions

## License

MIT — see [LICENSE](LICENSE). GGUF models and native dependencies may carry different licenses; check them before redistribution.

---

<div dir="rtl">

# Sali-Localo
### دستیار هوش مصنوعی کاملاً آفلاین روی اندروید

**مدل زبانی روی خود گوشی اجرا می‌شود؛ بدون حساب کاربری، سرور ابری یا ارسال داده به بیرون.**

## معرفی

**Sali-Localo** یک محیط بومی اندروید برای اجرای مدل‌های زبانی محلی است. کاربر فایل مدل **GGUF** را انتخاب می‌کند و استنتاج روی پردازنده دستگاه انجام می‌شود. طبق مستندات پروژه، برنامه مجوز دسترسی به اینترنت ندارد؛ بنابراین گفتگوها، فایل‌ها و صوت‌های پردازش‌شده به هیچ سروری ارسال نمی‌شوند.

هدف پروژه صرفاً نمایش یک رابط چت نیست؛ تمرکز آن روی اتصال Runtime بومی llama.cpp، مدیریت حافظه، کنترل حرارت، بازیابی محلی اطلاعات و حفظ تجربه قابل استفاده روی سخت‌افزار موبایل است.

## قابلیت‌ها

| بخش | قابلیت |
|---|---|
| استنتاج محلی | اجرای مدل‌های GGUF با موتور llama.cpp و تولید توکن‌به‌توکن |
| گفت‌وگو | مکالمه چندنوبتی، لغو تولید و مدیریت تاریخچه |
| مدیریت منابع | بارگذاری mmap، کنترل نخ‌ها و پایش حافظه و حرارت |
| بازیابی دانش | BM25 محلی با نرمال‌سازی متن فارسی (حروف، ارقام، نیم‌فاصله) |
| ورود فایل | استخراج ZIP و اسناد پشتیبانی‌شده |
| بینایی | مسیر mtmd با پروژکتور mmproj سازگار |
| صوت | رونویسی آفلاین با whisper.cpp |
| دسترس‌پذیری | TTS سیستم اندروید و خروجی Markdown |

## فناوری‌ها

Kotlin و Jetpack Compose · llama.cpp · whisper.cpp · BM25 محلی · JNI

## ساخت از سورس

```bash
./gradlew assembleDebug
```

وابستگی‌های Native در زمان Build دریافت می‌شوند؛ ساخت نسخه Release مطابق راهنمای مخزن انجام می‌شود.

## حریم خصوصی و محدودیت‌ها

- اجرای مدل و بازیابی اسناد کاملاً محلی است
- خروجی مدل ممکن است نادرست باشد و برای تصمیم‌های حساس نیازمند بررسی انسانی است
- مجوز مدل‌های GGUF ممکن است با مجوز کد متفاوت باشد

## مجوز

MIT — فایل [LICENSE](LICENSE).

</div>
