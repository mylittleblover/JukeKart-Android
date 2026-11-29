cmake_minimum_required(VERSION 3.22)
project(mkw_player_desktop_native LANGUAGES C CXX)

get_filename_component(MKW_ROOT "${CMAKE_CURRENT_LIST_DIR}/../.." ABSOLUTE)
set(ANDROID_CPP "${MKW_ROOT}/app/src/main/cpp/platform/audio/native")

# Locate JNI headers from JAVA_HOME
find_package(JNI REQUIRED)

# Optional bundled zlib source for Windows builds without system zlib
set(ZLIB_SOURCE_DIR "" CACHE PATH "Path to zlib source tree when system ZLIB is unavailable")
find_package(ZLIB QUIET)
if(NOT ZLIB_FOUND AND EXISTS "${ZLIB_SOURCE_DIR}/zlib.h")
    set(ZLIB_SRCS
        "${ZLIB_SOURCE_DIR}/adler32.c"
        "${ZLIB_SOURCE_DIR}/compress.c"
        "${ZLIB_SOURCE_DIR}/crc32.c"
        "${ZLIB_SOURCE_DIR}/deflate.c"
        "${ZLIB_SOURCE_DIR}/gzclose.c"
        "${ZLIB_SOURCE_DIR}/gzlib.c"
        "${ZLIB_SOURCE_DIR}/gzread.c"
        "${ZLIB_SOURCE_DIR}/gzwrite.c"
        "${ZLIB_SOURCE_DIR}/infback.c"
        "${ZLIB_SOURCE_DIR}/inffast.c"
        "${ZLIB_SOURCE_DIR}/inflate.c"
        "${ZLIB_SOURCE_DIR}/inftrees.c"
        "${ZLIB_SOURCE_DIR}/trees.c"
        "${ZLIB_SOURCE_DIR}/uncompr.c"
        "${ZLIB_SOURCE_DIR}/zutil.c"
    )
    add_library(jukekart_zlib STATIC ${ZLIB_SRCS})
    target_include_directories(jukekart_zlib PUBLIC "${ZLIB_SOURCE_DIR}")
    set_target_properties(jukekart_zlib PROPERTIES POSITION_INDEPENDENT_CODE ON)
    add_library(ZLIB::ZLIB ALIAS jukekart_zlib)
endif()

# Shared C++17 PLAYER2 engine (identical translation units as Android!)
add_subdirectory("${MKW_ROOT}/engine/native" "${CMAKE_CURRENT_BINARY_DIR}/engine")

# miniaudio single-header implementation (compiled as C to avoid strict C++ pedantic noise)
add_library(jukekart_miniaudio STATIC "${CMAKE_CURRENT_LIST_DIR}/DesktopMiniaudioImpl.c")
target_include_directories(jukekart_miniaudio PUBLIC "${MKW_ROOT}/third_party/miniaudio")
set_target_properties(jukekart_miniaudio PROPERTIES POSITION_INDEPENDENT_CODE ON)
if(WIN32)
    target_link_libraries(jukekart_miniaudio PUBLIC ole32)
elseif(APPLE)
    find_library(COREAUDIO_LIB CoreAudio)
    find_library(AUDIOTOOLBOX_LIB AudioToolbox)
    find_library(COREFOUNDATION_LIB CoreFoundation)
    target_link_libraries(jukekart_miniaudio PUBLIC ${COREAUDIO_LIB} ${AUDIOTOOLBOX_LIB} ${COREFOUNDATION_LIB})
else()
    target_link_libraries(jukekart_miniaudio PUBLIC dl pthread m)
endif()

# Optional LGPL FFmpeg shared dev libraries for `.mkwpack` ceremony `.webm` / `.mp4` playback
set(FFMPEG_ROOT "" CACHE PATH "Path to FFmpeg dev directory containing include/ and lib/")
set(HAS_FFMPEG OFF)
if(EXISTS "${FFMPEG_ROOT}/include/libavformat/avformat.h")
    find_library(AVFORMAT_LIB NAMES avformat PATHS "${FFMPEG_ROOT}/lib" NO_DEFAULT_PATH)
    find_library(AVCODEC_LIB NAMES avcodec PATHS "${FFMPEG_ROOT}/lib" NO_DEFAULT_PATH)
    find_library(AVUTIL_LIB NAMES avutil PATHS "${FFMPEG_ROOT}/lib" NO_DEFAULT_PATH)
    find_library(SWSCALE_LIB NAMES swscale PATHS "${FFMPEG_ROOT}/lib" NO_DEFAULT_PATH)
    if(AVFORMAT_LIB AND AVCODEC_LIB AND AVUTIL_LIB AND SWSCALE_LIB)
        set(HAS_FFMPEG ON)
        message(STATUS "JukeKart Desktop: FFmpeg ceremony video decoding ENABLED (${FFMPEG_ROOT})")
    endif()
endif()

add_library(mkw_native SHARED
    "${ANDROID_CPP}/jni/NativeAudioBridge.cpp"
    "${ANDROID_CPP}/jni/StreamSourceBridge.cpp"
    "${ANDROID_CPP}/jni/AudioSourceBridge.cpp"
    "${ANDROID_CPP}/jni/ModuleBridge.cpp"
    "${ANDROID_CPP}/jni/Mo3Bridge.cpp"
    "${CMAKE_CURRENT_LIST_DIR}/DesktopAudioOutputBridge.cpp"
    "${CMAKE_CURRENT_LIST_DIR}/DesktopAudioOutput.cpp"
    "${CMAKE_CURRENT_LIST_DIR}/DesktopFileSourceInput.cpp"
    "${CMAKE_CURRENT_LIST_DIR}/DesktopVideoDecoder.cpp"
    "${CMAKE_CURRENT_LIST_DIR}/DesktopSmtcWin.cpp"
    "${CMAKE_CURRENT_LIST_DIR}/DesktopNativeBridge.cpp"
)

# Remove default "lib" prefix on MinGW so System.loadLibrary("mkw_native") finds `mkw_native.dll`!
if(WIN32)
    set_target_properties(mkw_native PROPERTIES PREFIX "")
endif()

target_include_directories(mkw_native PRIVATE
    ${JNI_INCLUDE_DIRS}
    "${CMAKE_CURRENT_LIST_DIR}"
    "${ANDROID_CPP}/decode"
    "${ANDROID_CPP}/jni"
    "${ANDROID_CPP}/oboe"
)

target_link_libraries(mkw_native PRIVATE player2_engine jukekart_miniaudio)
target_compile_features(mkw_native PRIVATE cxx_std_17)
target_compile_options(mkw_native PRIVATE -Wall -Wextra -O2)

if(HAS_FFMPEG)
    target_compile_definitions(mkw_native PRIVATE JUKEKART_HAS_FFMPEG=1)
    target_include_directories(mkw_native PRIVATE "${FFMPEG_ROOT}/include")
    target_link_libraries(mkw_native PRIVATE ${AVFORMAT_LIB} ${AVCODEC_LIB} ${AVUTIL_LIB} ${SWSCALE_LIB})
endif()

if(WIN32)
    target_link_libraries(mkw_native PRIVATE ole32 runtimeobject synchronization user32)
    # Static-link C++/pthreads runtime on MinGW so mkw_native.dll & libgme.dll run on any clean Windows PC!
    if(MINGW)
        target_link_options(mkw_native PRIVATE -static-libgcc -static-libstdc++ -Wl,-Bstatic -lwinpthread -Wl,-Bdynamic)
        if(TARGET gme_shared)
            target_link_options(gme_shared PRIVATE -static-libgcc -static-libstdc++ -Wl,-Bstatic -lwinpthread -Wl,-Bdynamic)
        endif()
    endif()
endif()
