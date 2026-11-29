#include "DesktopAudioOutput.hpp"
#include "miniaudio.h"
#include <algorithm>
#include <chrono>
#include <cmath>
#include <cstdio>
#include <cstring>
#include <mutex>

#if defined(_WIN32)
#ifndef NOMINMAX
#define NOMINMAX
#endif
#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
#else
#include <time.h>
#endif

namespace player2::platform {

namespace {

std::mutex gDeviceConfigMutex;
std::string gPreferredDeviceId;
std::atomic<float> gMasterVolume{1.0f};

// Serialize global miniaudio context access for device enumeration & device init.
std::mutex gMaContextMutex;
ma_context gMaContext;
bool gMaContextReady = false;

bool ensureMaContextLocked() noexcept {
    if (gMaContextReady) return true;
    ma_context_config cfg = ma_context_config_init();
    if (ma_context_init(nullptr, 0, &cfg, &gMaContext) == MA_SUCCESS) {
        gMaContextReady = true;
        return true;
    }
    return false;
}

std::string encodeDeviceId(const ma_device_id& id) {
    static constexpr char kHex[] = "0123456789abcdef";
    const auto* bytes = reinterpret_cast<const std::uint8_t*>(&id);
    std::string out;
    out.reserve(sizeof(ma_device_id) * 2);
    for (std::size_t i = 0; i < sizeof(ma_device_id); ++i) {
        out.push_back(kHex[(bytes[i] >> 4) & 0x0F]);
        out.push_back(kHex[bytes[i] & 0x0F]);
    }
    return out;
}

bool decodeDeviceId(const std::string& hex, ma_device_id& out) {
    if (hex.size() != sizeof(ma_device_id) * 2) return false;
    auto hexVal = [](char c) -> int {
        if (c >= '0' && c <= '9') return c - '0';
        if (c >= 'a' && c <= 'f') return c - 'a' + 10;
        if (c >= 'A' && c <= 'F') return c - 'A' + 10;
        return -1;
    };
    auto* bytes = reinterpret_cast<std::uint8_t*>(&out);
    for (std::size_t i = 0; i < sizeof(ma_device_id); ++i) {
        int hi = hexVal(hex[i * 2]);
        int lo = hexVal(hex[i * 2 + 1]);
        if (hi < 0 || lo < 0) return false;
        bytes[i] = static_cast<std::uint8_t>((hi << 4) | lo);
    }
    return true;
}

inline bool readTimingClocks(std::uint64_t& wallNs, std::uint64_t& cpuNs) noexcept {
#if defined(_WIN32)
    static const double kQpcToNs = []() {
        LARGE_INTEGER freq{};
        ::QueryPerformanceFrequency(&freq);
        return freq.QuadPart > 0 ? (1e9 / static_cast<double>(freq.QuadPart)) : 0.0;
    }();
    LARGE_INTEGER now{};
    if (kQpcToNs <= 0.0 || !::QueryPerformanceCounter(&now)) return false;
    wallNs = static_cast<std::uint64_t>(static_cast<double>(now.QuadPart) * kQpcToNs);
    FILETIME createT{}, exitT{}, kernelT{}, userT{};
    if (!::GetThreadTimes(::GetCurrentThread(), &createT, &exitT, &kernelT, &userT)) {
        cpuNs = wallNs;
        return true;
    }
    const auto to100ns = [](const FILETIME& ft) -> std::uint64_t {
        return (static_cast<std::uint64_t>(ft.dwHighDateTime) << 32) | ft.dwLowDateTime;
    };
    cpuNs = (to100ns(kernelT) + to100ns(userT)) * 100ULL;
    return true;
#else
    timespec wall{}, cpu{};
    if (clock_gettime(CLOCK_MONOTONIC, &wall) != 0) return false;
    wallNs = static_cast<std::uint64_t>(wall.tv_sec) * 1000000000ULL + static_cast<std::uint64_t>(wall.tv_nsec);
    if (clock_gettime(CLOCK_THREAD_CPUTIME_ID, &cpu) == 0) {
        cpuNs = static_cast<std::uint64_t>(cpu.tv_sec) * 1000000000ULL + static_cast<std::uint64_t>(cpu.tv_nsec);
    } else {
        cpuNs = wallNs;
    }
    return true;
#endif
}

inline std::int16_t floatToPcm16(float sample) noexcept {
    const float clamped = std::clamp(sample, -1.0f, 1.0f);
    return static_cast<std::int16_t>(std::lrintf(clamped * 32767.0f));
}

} // namespace

struct NativeOutput::State {
    std::atomic<api::EngineHandle*> engine_;
    std::atomic<std::uint64_t> callbackGen_{0};
    std::atomic<bool> running_{false};
    std::atomic<bool> recover_{false};
    std::atomic<bool> external_{false};
    std::atomic<int> lastError_{0};
    std::atomic<std::uint64_t> callbacks_{0};
    std::atomic<float> smoothedVolume_{1.0f};
    CallbackTiming timing_;
    std::mutex wakeMutex_;
    std::condition_variable wake_;
    explicit State(api::EngineHandle* engine) : engine_(engine) {
        smoothedVolume_.store(gMasterVolume.load(std::memory_order_relaxed), std::memory_order_relaxed);
    }
};

struct NativeOutput::DeviceHolder {
    std::shared_ptr<State> state;
    AudioCallbackLifetime callbackLifetime;
    ma_device device{};
    bool initialized{false};
    int sampleRate{48000};
};

static void maDataCallback(ma_device* pDevice, void* pOutput, const void*, ma_uint32 frameCount) {
    auto* holder = static_cast<NativeOutput::DeviceHolder*>(pDevice->pUserData);
    auto* out = static_cast<float*>(pOutput);
    const std::size_t totalSamples = static_cast<std::size_t>(frameCount) * 2U;
    if (!holder || !holder->state || !out || frameCount == 0) {
        if (out && frameCount > 0) std::memset(out, 0, totalSamples * sizeof(float));
        return;
    }
    AudioCallbackLifetime::Lease lease(holder->callbackLifetime);
    if (!lease || !holder->state->running_.load(std::memory_order_acquire)) {
        std::memset(out, 0, totalSamples * sizeof(float));
        return;
    }

    std::uint64_t wallStart = 0, cpuStart = 0, wallEnd = 0, cpuEnd = 0;
    const bool started = readTimingClocks(wallStart, cpuStart);

    holder->state->callbackGen_.fetch_add(1, std::memory_order_seq_cst);
    auto* eng = holder->state->engine_.load(std::memory_order_seq_cst);
    const int rate = holder->sampleRate > 0 ? holder->sampleRate : static_cast<int>(pDevice->sampleRate);
    if (!eng) {
        std::memset(out, 0, totalSamples * sizeof(float));
        holder->state->callbackGen_.fetch_add(1, std::memory_order_release);
        return;
    }

    for (ma_uint32 offset = 0; offset < frameCount;) {
        const auto count = std::min<ma_uint32>(4096U, frameCount - offset);
        api::renderEngineDevice(eng, out + static_cast<std::size_t>(offset) * 2U, static_cast<std::int32_t>(count), rate);
        offset += count;
    }

    // Apply click-free smoothed desktop software volume trim.
    const float targetVol = std::clamp(gMasterVolume.load(std::memory_order_relaxed), 0.0f, 1.5f);
    float curVol = holder->state->smoothedVolume_.load(std::memory_order_relaxed);
    if (std::fabs(targetVol - curVol) > 1e-4f) {
        const float step = (targetVol - curVol) / static_cast<float>(frameCount);
        for (ma_uint32 i = 0; i < frameCount; ++i) {
            curVol += step;
            out[i * 2U] *= curVol;
            out[i * 2U + 1U] *= curVol;
        }
        holder->state->smoothedVolume_.store(targetVol, std::memory_order_relaxed);
    } else if (std::fabs(targetVol - 1.0f) > 1e-4f) {
        for (std::size_t i = 0; i < totalSamples; ++i) {
            out[i] *= targetVol;
        }
    }

    holder->state->callbackGen_.fetch_add(1, std::memory_order_release);

    const bool ended = readTimingClocks(wallEnd, cpuEnd);
    if (started && ended && wallEnd >= wallStart && cpuEnd >= cpuStart && rate > 0) {
        const std::uint64_t budgetNs = static_cast<std::uint64_t>(frameCount) * 1000000000ULL / static_cast<std::uint64_t>(rate);
        holder->state->timing_.record(cpuEnd - cpuStart, wallEnd - wallStart, budgetNs);
    } else {
        holder->state->timing_.clockFailure();
    }
    holder->state->callbacks_.fetch_add(1, std::memory_order_relaxed);
}

static void maNotificationCallback(const ma_device_notification* pNotification) {
    if (!pNotification || !pNotification->pDevice) return;
    auto* holder = static_cast<NativeOutput::DeviceHolder*>(pNotification->pDevice->pUserData);
    if (!holder || !holder->state) return;
    if (pNotification->type == ma_device_notification_type_stopped ||
        pNotification->type == ma_device_notification_type_rerouted) {
        if (holder->state->running_.load(std::memory_order_acquire)) {
            holder->state->recover_.store(true, std::memory_order_release);
            holder->state->wake_.notify_one();
        }
    }
}

NativeOutput::NativeOutput(api::EngineHandle* engine)
    : state_(std::make_shared<State>(engine)), engine_(engine), worker_([this] { recoverLoop(); }) {}

NativeOutput::~NativeOutput() {
    stop();
    exit_.store(true, std::memory_order_release);
    state_->wake_.notify_one();
    if (worker_.joinable()) worker_.join();
}

bool NativeOutput::openLocked() {
    std::lock_guard<std::mutex> maLock(gMaContextMutex);
    if (!ensureMaContextLocked()) {
        state_->lastError_.store(-1, std::memory_order_release);
        return false;
    }

    auto holder = std::make_unique<DeviceHolder>();
    holder->state = state_;

    ma_device_config cfg = ma_device_config_init(ma_device_type_playback);
    cfg.playback.format = ma_format_f32;
    cfg.playback.channels = 2;
    cfg.sampleRate = requestedRate_ > 0 ? static_cast<ma_uint32>(requestedRate_) : 48000U;
    cfg.periodSizeInMilliseconds = 20;
    cfg.periods = 4;
    cfg.dataCallback = maDataCallback;
    cfg.notificationCallback = maNotificationCallback;
    cfg.pUserData = holder.get();

    ma_device_id preferredId{};
    bool usePreferred = false;
    {
        std::lock_guard<std::mutex> devLock(gDeviceConfigMutex);
        if (!gPreferredDeviceId.empty() && decodeDeviceId(gPreferredDeviceId, preferredId)) {
            usePreferred = true;
        }
    }
    if (usePreferred) {
        cfg.playback.pDeviceID = &preferredId;
    }

    ma_result res = ma_device_init(&gMaContext, &cfg, &holder->device);
    if (res != MA_SUCCESS && usePreferred) {
        // Fallback to system default playback device if the saved device was unplugged.
        cfg.playback.pDeviceID = nullptr;
        res = ma_device_init(&gMaContext, &cfg, &holder->device);
    }
    if (res != MA_SUCCESS) {
        state_->lastError_.store(static_cast<int>(res), std::memory_order_release);
        return false;
    }

    holder->initialized = true;
    holder->sampleRate = static_cast<int>(holder->device.sampleRate > 0 ? holder->device.sampleRate : 48000U);
    holder->callbackLifetime.open();
    rate_.store(holder->sampleRate, std::memory_order_release);

    res = ma_device_start(&holder->device);
    if (res != MA_SUCCESS) {
        holder->callbackLifetime.close();
        ma_device_uninit(&holder->device);
        state_->lastError_.store(static_cast<int>(res), std::memory_order_release);
        rate_.store(0, std::memory_order_release);
        return false;
    }

    device_ = std::move(holder);
    state_->lastError_.store(0, std::memory_order_release);
    return true;
}

void NativeOutput::closeLocked() {
    if (!device_) return;
    device_->callbackLifetime.close();
    if (device_->initialized) {
        ma_device_stop(&device_->device);
        device_->callbackLifetime.joinControl();
        ma_device_uninit(&device_->device);
        device_->initialized = false;
    }
    device_.reset();
    rate_.store(0, std::memory_order_release);
}

bool NativeOutput::start(int requestedRate) {
    std::lock_guard<std::mutex> lock(control_);
    if (!engine_) return false;
    if (state_->running_.load(std::memory_order_acquire) && device_) return true;
    requestedRate_ = requestedRate;
    if (!api::claimEngineOutput(engine_)) return false;
    state_->external_.store(false, std::memory_order_release);
    state_->running_.store(true, std::memory_order_release);
    if (!openLocked()) {
        state_->running_.store(false, std::memory_order_release);
        api::releaseEngineOutput(engine_);
        return false;
    }
    return true;
}

bool NativeOutput::attachExternal(int rate) {
    std::lock_guard<std::mutex> lock(control_);
    if (!engine_ || rate <= 0) return false;
    if (state_->running_.load(std::memory_order_acquire)) {
        closeLocked();
        api::releaseEngineOutput(engine_);
    }
    if (!api::claimEngineOutput(engine_)) return false;
    requestedRate_ = rate;
    rate_.store(rate, std::memory_order_release);
    state_->external_.store(true, std::memory_order_release);
    state_->running_.store(true, std::memory_order_release);
    return true;
}

bool NativeOutput::renderExternalPcm16(std::int16_t* pcm16, std::int32_t frames) noexcept {
    if (!pcm16 || frames <= 0 || !state_->running_.load(std::memory_order_acquire) ||
        !state_->external_.load(std::memory_order_acquire)) {
        return false;
    }
    const int rate = rate_.load(std::memory_order_acquire);
    if (rate <= 0) return false;
    state_->callbackGen_.fetch_add(1, std::memory_order_seq_cst);
    auto* eng = state_->engine_.load(std::memory_order_seq_cst);
    if (!eng) {
        state_->callbackGen_.fetch_add(1, std::memory_order_release);
        return false;
    }
    constexpr std::int32_t Chunk = 2048;
    float scratch[Chunk * 2];
    for (std::int32_t offset = 0; offset < frames;) {
        const auto count = std::min<std::int32_t>(Chunk, frames - offset);
        api::renderEngineDevice(eng, scratch, count, rate);
        for (std::int32_t i = 0; i < count * 2; ++i) {
            pcm16[offset * 2 + i] = floatToPcm16(scratch[i]);
        }
        offset += count;
    }
    state_->callbackGen_.fetch_add(1, std::memory_order_release);
    state_->callbacks_.fetch_add(1, std::memory_order_relaxed);
    return true;
}

void NativeOutput::stop() {
    std::lock_guard<std::mutex> lock(control_);
    const bool wasRunning = state_->running_.exchange(false, std::memory_order_acq_rel);
    state_->recover_.store(false, std::memory_order_release);
    closeLocked();
    state_->external_.store(false, std::memory_order_release);
    if (wasRunning && engine_) {
        api::releaseEngineOutput(engine_);
    }
}

bool NativeOutput::rebuild(int requestedRate) {
    std::lock_guard<std::mutex> lock(control_);
    if (!engine_ || !state_->running_.load(std::memory_order_acquire) ||
        state_->external_.load(std::memory_order_acquire)) {
        return false;
    }
    if (requestedRate > 0) requestedRate_ = requestedRate;
    closeLocked();
    rebuilds_.fetch_add(1, std::memory_order_relaxed);
    return openLocked();
}

bool NativeOutput::rebind(api::EngineHandle* nextEngine, int requestedRate) {
    std::lock_guard<std::mutex> lock(control_);
    if (!nextEngine || !state_->running_.load(std::memory_order_acquire)) return false;
    if (nextEngine == engine_) return true;
    if (!api::claimEngineOutput(nextEngine)) return false;

    api::EngineHandle* prevEngine = engine_;
    state_->engine_.store(nextEngine, std::memory_order_seq_cst);
    // Spin until any active audio callback reading prevEngine finishes.
    while ((state_->callbackGen_.load(std::memory_order_seq_cst) & 1ULL) != 0ULL) {
        std::this_thread::yield();
    }
    engine_ = nextEngine;
    if (prevEngine) api::releaseEngineOutput(prevEngine);
    if (requestedRate > 0 && !state_->external_.load(std::memory_order_acquire)) {
        requestedRate_ = requestedRate;
    }
    return true;
}

int NativeOutput::lastError() const noexcept { return state_->lastError_.load(std::memory_order_acquire); }
std::uint64_t NativeOutput::callbacks() const noexcept { return state_->callbacks_.load(std::memory_order_acquire); }

std::array<std::int64_t, 20> NativeOutput::timingSnapshot() {
    std::lock_guard<std::mutex> lock(control_);
    const auto s = state_->timing_.snapshot();
    return {
        1, s.capacity, s.captured, s.total, s.missed, s.clockFailures, s.clipped, s.saturated,
        static_cast<std::int64_t>(s.cpu.p50), static_cast<std::int64_t>(s.cpu.p95),
        static_cast<std::int64_t>(s.cpu.p99), static_cast<std::int64_t>(s.cpu.p999),
        static_cast<std::int64_t>(s.cpu.maximum),
        static_cast<std::int64_t>(s.wall.p50), static_cast<std::int64_t>(s.wall.p95),
        static_cast<std::int64_t>(s.wall.p99), static_cast<std::int64_t>(s.wall.p999),
        static_cast<std::int64_t>(s.wall.maximum),
        0,
        static_cast<std::int64_t>(s.lastBudgetMicros) * 1000
    };
}

void NativeOutput::recoverLoop() {
    std::unique_lock<std::mutex> wait(state_->wakeMutex_);
    while (!exit_.load(std::memory_order_acquire)) {
        state_->wake_.wait_for(wait, std::chrono::milliseconds(150), [this] {
            return exit_.load(std::memory_order_acquire) || state_->recover_.load(std::memory_order_acquire);
        });
        if (exit_.load(std::memory_order_acquire)) break;
        if (!state_->recover_.exchange(false, std::memory_order_acq_rel)) continue;
        wait.unlock();
        std::this_thread::sleep_for(std::chrono::milliseconds(150));
        {
            std::lock_guard<std::mutex> lock(control_);
            if (state_->running_.load(std::memory_order_acquire) &&
                !state_->external_.load(std::memory_order_acquire) &&
                !exit_.load(std::memory_order_acquire)) {
                closeLocked();
                rebuilds_.fetch_add(1, std::memory_order_relaxed);
                openLocked();
            }
        }
        wait.lock();
    }
}

std::vector<DesktopAudioDeviceInfo> NativeOutput::listOutputDevices() {
    std::vector<DesktopAudioDeviceInfo> result;
    std::lock_guard<std::mutex> maLock(gMaContextMutex);
    if (!ensureMaContextLocked()) return result;
    ma_device_info* pPlaybackInfos = nullptr;
    ma_uint32 playbackCount = 0;
    if (ma_context_get_devices(&gMaContext, &pPlaybackInfos, &playbackCount, nullptr, nullptr) != MA_SUCCESS) {
        return result;
    }
    result.reserve(playbackCount);
    for (ma_uint32 i = 0; i < playbackCount; ++i) {
        DesktopAudioDeviceInfo info;
        info.id = encodeDeviceId(pPlaybackInfos[i].id);
        info.name = pPlaybackInfos[i].name;
        info.isDefault = pPlaybackInfos[i].isDefault != 0;
        result.push_back(std::move(info));
    }
    return result;
}

void NativeOutput::setPreferredDeviceId(const std::string& deviceId) {
    std::lock_guard<std::mutex> lock(gDeviceConfigMutex);
    gPreferredDeviceId = deviceId;
}

std::string NativeOutput::preferredDeviceId() {
    std::lock_guard<std::mutex> lock(gDeviceConfigMutex);
    return gPreferredDeviceId;
}

void NativeOutput::setMasterVolume(float linearGain) noexcept {
    gMasterVolume.store(std::clamp(linearGain, 0.0f, 1.5f), std::memory_order_relaxed);
}

float NativeOutput::masterVolume() noexcept {
    return gMasterVolume.load(std::memory_order_relaxed);
}

} // namespace player2::platform
