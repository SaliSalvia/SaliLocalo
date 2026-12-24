# Salvia Offline AI — native inference layer (llama.cpp JNI bridge)
#
# The llama.cpp sources are vendored at build time into ./llama.cpp and are NOT
# committed to git (see .github/workflows/build-android-apk.yml and .gitignore).
cmake_minimum_required(VERSION 3.22)
project(salvia_llama C CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

if(NOT EXISTS "${CMAKE_CURRENT_SOURCE_DIR}/llama.cpp/CMakeLists.txt")
  message(FATAL_ERROR
    "llama.cpp sources are missing at ${CMAKE_CURRENT_SOURCE_DIR}/llama.cpp. "
    "Fetch them first, e.g.: "
    "curl -sSL https://codeload.github.com/ggml-org/llama.cpp/tar.gz/refs/tags/v0.6.0 | tar xz --strip-components=1 -C app/src/main/cpp/llama.cpp")
endif()
if(NOT EXISTS "${CMAKE_CURRENT_SOURCE_DIR}/whisper.cpp/CMakeLists.txt")
  message(FATAL_ERROR
    "whisper.cpp sources are missing at ${CMAKE_CURRENT_SOURCE_DIR}/whisper.cpp. "
    "Fetch them first, e.g.: "
    "curl -sSL https://codeload.github.com/ggml-org/whisper.cpp/tar.gz/refs/tags/v1.9.5 | tar xz --strip-components=1 -C app/src/main/cpp/whisper.cpp")
endif()

# Build only the llama/ggml libraries — no tests, tools, examples or server.
set(LLAMA_BUILD_TESTS    OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TOOLS    OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_SERVER   OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_APP      OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_COMMON   OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_IS_DEV   OFF CACHE BOOL "" FORCE)
set(LLAMA_CURL           OFF CACHE BOOL "" FORCE)
# Multimodal (vision) support: build the standalone libmtmd for mmproj projectors.
# llama.cpp only wires tools/mtmd in when the tools/common tree is off (our
# case), and the vendored decoders (stb) ship as regular files in its tarball.
set(LLAMA_BUILD_MTMD     ON CACHE BOOL "" FORCE)
# whisper.cpp: reuse the ggml targets created by llama.cpp above (no second copy).
set(WHISPER_BUILD_TESTS    OFF CACHE BOOL "" FORCE)
set(WHISPER_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(WHISPER_BUILD_SERVER   OFF CACHE BOOL "" FORCE)
set(WHISPER_BUILD_IS_DEV   OFF CACHE BOOL "" FORCE)
set(WHISPER_CURL           OFF CACHE BOOL "" FORCE)
# Cross-compiling for mid-range & high-end Android arm64-v8a devices:
# Cortex-A76/A78/A710/A720/X-series natively support ARMv8.2-A DotProd (UDOT/SDOT)
# and FP16, giving 2-3.5x faster Q4_0/Q4_K_M/Q8_0 inference.
set(SALVIA_ARM_ARCH "armv8.2-a+dotprod+fp16" CACHE STRING "Target ARM64 march string")
set(GGML_NATIVE          OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP          OFF CACHE BOOL "" FORCE)
set(GGML_CPU_KLEIDIAI    OFF CACHE BOOL "" FORCE)
set(GGML_CPU_ARM_ARCH    "${SALVIA_ARM_ARCH}" CACHE STRING "" FORCE)
set(SALVIA_OPT_FLAGS     "-O3 -fomit-frame-pointer -DNDEBUG -ffunction-sections -fdata-sections -march=${SALVIA_ARM_ARCH}")
set(CMAKE_C_FLAGS_RELEASE   "${CMAKE_C_FLAGS_RELEASE} ${SALVIA_OPT_FLAGS}")
set(CMAKE_CXX_FLAGS_RELEASE "${CMAKE_CXX_FLAGS_RELEASE} ${SALVIA_OPT_FLAGS}")
# Static llama/ggml linked into one shared JNI library: a single .so in the APK.
set(BUILD_SHARED_LIBS    OFF CACHE BOOL "" FORCE)

# Optional GPU (Vulkan) build — OFF by default. Mali-G57 MC2 shares LPDDR4X
# memory bandwidth with CPU and has driver overhead; ARMv8.2 DotProd CPU is faster
# and far more stable on Helio G100-Ultra.
option(SALVIA_ENABLE_VULKAN "Build ggml with the Vulkan GPU backend" OFF)
if(SALVIA_ENABLE_VULKAN)
  set(GGML_VULKAN ON CACHE BOOL "" FORCE)
endif()

add_subdirectory(${CMAKE_CURRENT_SOURCE_DIR}/llama.cpp ${CMAKE_CURRENT_BINARY_DIR}/llama.cpp-build)
# whisper.cpp detects the parent-provided `ggml` target and links it directly.
add_subdirectory(${CMAKE_CURRENT_SOURCE_DIR}/whisper.cpp ${CMAKE_CURRENT_BINARY_DIR}/whisper.cpp-build)

add_library(salvia_llama SHARED salvia_llama_jni.cpp salvia_whisper_jni.cpp)

target_compile_options(salvia_llama PRIVATE -fvisibility=hidden -O3 -fomit-frame-pointer -DNDEBUG -ffunction-sections -fdata-sections -march=${SALVIA_ARM_ARCH})
# Never export symbols from the static third-party archives: both llama.cpp and
# whisper.cpp embed ggml ABI details that must not interpose each other.
# --gc-sections strips unused code from static archives to keep the APK lean.
# -z,max-page-size=16384 aligns PT_LOAD segments for Android 15/16 16 KB page-size devices.
target_link_options(salvia_llama PRIVATE
  "-Wl,--exclude-libs,ALL"
  "-Wl,--gc-sections"
  "-Wl,--as-needed"
  "-Wl,-z,max-page-size=16384")

find_library(log-lib log)
target_link_libraries(salvia_llama PRIVATE llama whisper mtmd ${log-lib})
