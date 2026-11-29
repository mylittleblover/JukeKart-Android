#include <jni.h>
#include "api/EngineApi.hpp"
#include "NativeFileSourceInput.hpp"
#include "NativeSourceInputArguments.hpp"
#include "DesktopAudioOutput.hpp"
#include "DesktopSmtcWin.hpp"
#include "DesktopVideoDecoder.hpp"
#include <array>
#include <cstdint>
#include <string>

namespace player2::platform {
FileSourceInputResult openFileSourceInputPath(const char* utf8Path) noexcept;
}

namespace {

#define DESKTOP_JNI(name) Java_com_mylittleblover_player2_platform_audio_DesktopNativeBridge_##name

player2::api::EngineHandle* asEngine(jlong value) noexcept {
    return reinterpret_cast<player2::api::EngineHandle*>(static_cast<std::intptr_t>(value));
}

player2::desktop::DesktopVideoDecoder* asVideo(jlong value) noexcept {
    return reinterpret_cast<player2::desktop::DesktopVideoDecoder*>(static_cast<std::intptr_t>(value));
}

class JniUtf8 {
    JNIEnv* env_;
    jstring str_;
    const char* chars_{nullptr};

public:
    JniUtf8(JNIEnv* env, jstring s) : env_(env), str_(s) {
        if (s && !env->ExceptionCheck()) chars_ = env->GetStringUTFChars(s, nullptr);
    }
    ~JniUtf8() {
        if (chars_) env_->ReleaseStringUTFChars(str_, chars_);
    }
    const char* c_str() const noexcept { return chars_; }
};

player2::api::EngineStatus preparePathInput(
    JNIEnv* env,
    jlong engine,
    jint asset,
    jstring provider,
    jstring path,
    bool linear,
    bool loop,
    jint preparation,
    jstring root,
    jbyteArray expectedDigest
) {
    using player2::api::EngineStatus;
    if (!engine || !provider || !path || !root) return EngineStatus::InvalidRequest;
    JniUtf8 id(env, provider), pathPin(env, path), rootPin(env, root);
    if (env->ExceptionCheck() || !pathPin.c_str()) return EngineStatus::ResourceLimit;
    auto lease = player2::platform::openFileSourceInputPath(pathPin.c_str());
    if (!lease.input) {
        return lease.status == player2::audio::SourceStatus::ResourceLimit
            ? EngineStatus::ResourceLimit
            : EngineStatus::InvalidRequest;
    }
    player2::api::SourceOpenRequest request;
    request.providerId = id.c_str();
    request.assetId = rootPin.c_str();
    std::array<std::uint8_t, 32> digest{};
    if (!player2::platform::sourceDigest(env, expectedDigest, digest, request.expectedRootSha256)) {
        return EngineStatus::InvalidRequest;
    }
    if (request.expectedRootSha256 != nullptr) request.trustExpectedDigest = true;
    return linear
        ? player2::api::loadLinearSourceInput(
              asEngine(engine), request, std::move(lease.input), loop,
              static_cast<player2::api::SourcePreparation>(preparation))
        : player2::api::bindEngineSourceInput(
              asEngine(engine), asset, request, std::move(lease.input),
              static_cast<player2::api::SourcePreparation>(preparation));
}

} // namespace

extern "C" JNIEXPORT jint JNICALL DESKTOP_JNI(bindSourcePath)(
    JNIEnv* env, jobject, jlong engine, jint asset, jstring provider, jstring path,
    jint preparation, jstring root, jbyteArray expectedDigest
) {
    return static_cast<jint>(preparePathInput(env, engine, asset, provider, path, false, false, preparation, root, expectedDigest));
}

extern "C" JNIEXPORT jint JNICALL DESKTOP_JNI(loadLinearPath)(
    JNIEnv* env, jobject, jlong engine, jstring provider, jstring path, jboolean loop,
    jint preparation, jstring root, jbyteArray expectedDigest
) {
    return static_cast<jint>(preparePathInput(env, engine, 0, provider, path, true, loop != JNI_FALSE, preparation, root, expectedDigest));
}

extern "C" JNIEXPORT jobjectArray JNICALL DESKTOP_JNI(listOutputDevices)(JNIEnv* env, jobject) {
    const auto devices = player2::platform::NativeOutput::listOutputDevices();
    auto stringCls = env->FindClass("java/lang/String");
    if (!stringCls) return nullptr;
    auto arr = env->NewObjectArray(static_cast<jsize>(devices.size()), stringCls, nullptr);
    env->DeleteLocalRef(stringCls);
    if (!arr) return nullptr;
    for (std::size_t i = 0; i < devices.size(); ++i) {
        std::string row = (devices[i].isDefault ? "1|" : "0|") + devices[i].id + "|" + devices[i].name;
        auto jstr = env->NewStringUTF(row.c_str());
        if (!jstr) return nullptr;
        env->SetObjectArrayElement(arr, static_cast<jsize>(i), jstr);
        env->DeleteLocalRef(jstr);
    }
    return arr;
}

extern "C" JNIEXPORT void JNICALL DESKTOP_JNI(setPreferredOutputDevice)(JNIEnv* env, jobject, jstring deviceId) {
    if (!deviceId) {
        player2::platform::NativeOutput::setPreferredDeviceId("");
        return;
    }
    JniUtf8 id(env, deviceId);
    player2::platform::NativeOutput::setPreferredDeviceId(id.c_str() ? id.c_str() : "");
}

extern "C" JNIEXPORT void JNICALL DESKTOP_JNI(setMasterVolume)(JNIEnv*, jobject, jfloat linearGain) {
    player2::platform::NativeOutput::setMasterVolume(linearGain);
}

extern "C" JNIEXPORT jfloat JNICALL DESKTOP_JNI(getMasterVolume)(JNIEnv*, jobject) {
    return player2::platform::NativeOutput::masterVolume();
}

extern "C" JNIEXPORT jboolean JNICALL DESKTOP_JNI(prefersReducedMotion)(JNIEnv*, jobject) {
    return player2::desktop::desktopPrefersReducedMotion() ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jboolean JNICALL DESKTOP_JNI(smtcInit)(JNIEnv*, jobject, jlong hwnd) {
    return player2::desktop::smtcInitialize(static_cast<std::intptr_t>(hwnd)) ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT void JNICALL DESKTOP_JNI(smtcUpdateMetadata)(
    JNIEnv* env, jobject, jstring title, jstring artist, jstring album
) {
    JniUtf8 t(env, title), a(env, artist), al(env, album);
    player2::desktop::smtcUpdateMetadata(t.c_str(), a.c_str(), al.c_str());
}

extern "C" JNIEXPORT void JNICALL DESKTOP_JNI(smtcUpdatePlaybackStatus)(JNIEnv*, jobject, jint status) {
    player2::desktop::smtcUpdatePlaybackStatus(status);
}

extern "C" JNIEXPORT jint JNICALL DESKTOP_JNI(smtcPollCommand)(JNIEnv*, jobject) {
    return player2::desktop::smtcPollCommand();
}

extern "C" JNIEXPORT void JNICALL DESKTOP_JNI(smtcShutdown)(JNIEnv*, jobject) {
    player2::desktop::smtcShutdown();
}

extern "C" JNIEXPORT jlong JNICALL DESKTOP_JNI(videoOpen)(JNIEnv* env, jobject, jstring path) {
    if (!path) return 0;
    JniUtf8 p(env, path);
    if (!p.c_str()) return 0;
    auto* dec = new (std::nothrow) player2::desktop::DesktopVideoDecoder();
    if (!dec) return 0;
    if (!dec->open(p.c_str())) {
        delete dec;
        return 0;
    }
    return static_cast<jlong>(reinterpret_cast<std::intptr_t>(dec));
}

extern "C" JNIEXPORT jlongArray JNICALL DESKTOP_JNI(videoInfo)(JNIEnv* env, jobject, jlong handle) {
    auto* dec = asVideo(handle);
    if (!dec) return nullptr;
    const jlong fields[3] = { dec->width(), dec->height(), dec->durationMs() };
    auto out = env->NewLongArray(3);
    if (out) env->SetLongArrayRegion(out, 0, 3, fields);
    return out;
}

extern "C" JNIEXPORT jint JNICALL DESKTOP_JNI(videoDecodeAt)(
    JNIEnv* env, jobject, jlong handle, jlong positionMs, jobject directBgraBuffer
) {
    auto* dec = asVideo(handle);
    if (!dec || !directBgraBuffer) return -1;
    auto* ptr = static_cast<std::uint8_t*>(env->GetDirectBufferAddress(directBgraBuffer));
    const jlong cap = env->GetDirectBufferCapacity(directBgraBuffer);
    if (!ptr || cap <= 0) return -1;
    return dec->decodeFrameAt(static_cast<std::int64_t>(positionMs), ptr, static_cast<std::size_t>(cap));
}

extern "C" JNIEXPORT void JNICALL DESKTOP_JNI(videoClose)(JNIEnv*, jobject, jlong handle) {
    delete asVideo(handle);
}
