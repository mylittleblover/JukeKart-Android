#pragma once
#include "api/EngineApi.hpp"
#include "AudioCallbackLifetime.hpp"
#include "CallbackTiming.hpp"
#include <array>
#include <atomic>
#include <condition_variable>
#include <cstdint>
#include <memory>
#include <mutex>
#include <string>
#include <thread>
#include <vector>

namespace player2::platform {

struct DesktopAudioDeviceInfo {
    std::string id;
    std::string name;
    bool isDefault{false};
};

// Desktop drop-in equivalent of Android's NativeOutput, powered by miniaudio
// (WASAPI on Windows, CoreAudio on macOS, PipeWire/PulseAudio/ALSA on Linux).
class NativeOutput final {
public:
    struct State;
    struct DeviceHolder;
private:
    std::shared_ptr<State> state_;
    std::unique_ptr<DeviceHolder> device_;
    api::EngineHandle* engine_;
    std::mutex control_;
    std::atomic<bool> exit_{false};
    std::atomic<int> rate_{0};
    std::atomic<int> rebuilds_{0};
    int requestedRate_{0};
    std::thread worker_;

    bool openLocked();
    void closeLocked();
    void recoverLoop();

public:
    explicit NativeOutput(api::EngineHandle* engine);
    ~NativeOutput();

    bool start(int requestedRate = 0);
    bool attachExternal(int rate);
    bool renderExternalPcm16(std::int16_t* pcm16, std::int32_t frames) noexcept;
    void stop();
    bool rebuild(int requestedRate = 0);
    bool rebind(api::EngineHandle* nextEngine, int requestedRate = 0);

    int rate() const noexcept { return rate_.load(std::memory_order_acquire); }
    int lastError() const noexcept;
    int rebuilds() const noexcept { return rebuilds_.load(std::memory_order_acquire); }
    std::uint64_t callbacks() const noexcept;
    std::array<std::int64_t, 20> timingSnapshot();

    // Desktop-only global volume & output device selection controls.
    static std::vector<DesktopAudioDeviceInfo> listOutputDevices();
    static void setPreferredDeviceId(const std::string& deviceId);
    static std::string preferredDeviceId();
    static void setMasterVolume(float linearGain) noexcept;
    static float masterVolume() noexcept;
};

} // namespace player2::platform
