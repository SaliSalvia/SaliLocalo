# Sali-Localo

**Fully offline AI assistant for Android — run GGUF language models on-device with llama.cpp, with local retrieval, offline transcription and vision. No account, no server, no data leaving the phone.**

![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![Offline](https://img.shields.io/badge/Execution-100%25%20Offline-0A7F5A)
![Runtime](https://img.shields.io/badge/Runtime-llama.cpp-blue)
![Models](https://img.shields.io/badge/Model%20Format-GGUF-purple)

Full Persian version: [docs/README.fa.md](docs/README.fa.md) · [فارسی کامل](docs/README.fa.md)

---

## 1. Overview

Sali-Localo is a native Android environment for running local language models. The user picks a **GGUF** model file and inference runs on the device's CPU via the **llama.cpp** engine, generating answers token-by-token. The app is designed for internet-free use and, per the project docs, holds no internet permission — so conversations, imported files and processed audio are never sent to a server.

The goal is more than a chat shell: the project focuses on native runtime integration, memory management, thermal control, local knowledge retrieval and keeping the experience usable on mobile hardware.

## 2. Key Features

| Area | Capability |
| --- | --- |
| Local inference | Run GGUF models with the llama.cpp engine, token-by-token generation |
| Chat | Multi-turn conversations, cancel generation, history management |
| Resource management | mmap-based loading, thread-count control, memory-pressure and thermal monitoring |
| Knowledge retrieval | Local BM25 search that injects relevant document chunks into model context |
| File import | ZIP extraction and supported documents for use in chat |
| Vision | Image processing via the mtmd path and mmproj projector on compatible models |
| Audio | Offline transcription with whisper.cpp and a local Whisper model |
| Accessibility | Text-to-speech through Android's system TTS and Markdown output |

### Feature transparency

Shipping features must be distinguished from planned ones. For example, the project explicitly documents that the diffusion-based image-generation engine is **not** bundled in the app. The presence of a UI section alone does not mean an execution engine exists.

## 3. Architecture and Tech Stack

| Layer | Technology |
| --- | --- |
| App | Kotlin, Jetpack Compose |
| Inference | Native llama.cpp engine, GGUF models |
| Audio | whisper.cpp for offline transcription |
| Vision | mtmd multimodal path with compatible projector |
| Retrieval | Local BM25 with Persian text normalization (Arabic/Persian letters, digits, ZWNJ) |
| Native layer | JNI bindings to C/C++ libraries |
| Resources | Conservative Context management, thread control, memory and thermal state |

## 4. Build from Source

~~~bash
./gradlew assembleDebug
~~~

For the native sources and a release build, follow the build guide inside the repository: part of the native dependencies are fetched at build time and are not necessarily kept as standalone files in Git.

## 5. Usage

Choose a GGUF model file in the app and conversations run locally. Import ZIP archives or documents to ground the chat, ask questions that BM25 retrieval answers from your files, transcribe audio offline and use the system TTS to read responses out loud.

## 6. Compatibility and Performance

The app is designed to run models on Android devices; the memory required, generation speed and the feasibility of larger models depend on the model size, quantization, free RAM, CPU and the thermal state of the device.

The docs currently mention tuning for mid-range hardware such as the Redmi Note 14 Pro (Helio G100-Ultra). This is not a guarantee of identical performance on all phones.

## 7. Privacy

- Model execution and document retrieval happen on the local path.
- No cloud account is needed to use local capabilities.
- Conversations, files and processed audio stay on the device.

## 8. Limitations and Development Status

- Output quality and speed depend on the chosen model and hardware.
- Language-model output can be wrong; human review is required for sensitive decisions.
- Vision and audio compatibility depends on the model architecture and model files.
- This repository focuses on **verifiable local inference**; check the feature table and recorded changes for the status of each capability. This README is not a substitute for independent testing on a target device.

## 9. License

Before redistributing, check that the project license and the licenses of the GGUF models and native dependencies are compatible with your use case. Model licenses can differ from the app code license. See [LICENSES.md](LICENSES.md) for dependency notices.

## 10. Contributing

Bug reports should include the app version, device model, Android version and steps to reproduce.

## خلاصه فارسی

**Sali-Localo** دستیار هوش مصنوعی کاملاً آفلاین روی اندروید است؛ مدل زبانی با قالب GGUF روی خود گوشی و با موتور llama.cpp اجرا می‌شود، بدون حساب کاربری، سرور ابری یا ارسال داده به بیرون. گفت‌وگوهای چندنوبتی، بازیابی دانش محلی BM25 با نرمال‌سازی متن فارسی، رونویسی آفلاین صوت با whisper.cpp، پردازش تصویر روی مدل‌های سازگار، بارگذاری مبتنی بر mmap و پایش حافظه و حرارت، همه در مسیر محلی انجام می‌شوند. کیفیت و سرعت خروجی به مدل انتخابی و سخت‌افزار وابسته است و خروجی مدل زبانی ممکن است نادرست باشد. نسخه کامل فارسی: [docs/README.fa.md](docs/README.fa.md)

---

<div align="center">

**Sali-Localo — local AI, with more control over your data and device resources.**

Designed and developed by [SaliSalvia](https://github.com/SaliSalvia)

</div>
