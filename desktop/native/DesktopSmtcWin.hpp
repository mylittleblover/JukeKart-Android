#pragma once
#include <cstdint>

namespace player2::desktop {

enum class MediaKeyCommand : int {
    None = 0,
    Play = 1,
    Pause = 2,
    Stop = 3,
    Next = 4,
    Previous = 5,
};

/**
 * Windows System Media Transport Controls (SMTC) + OS accessibility bridge.
 * On non-Windows platforms, degrades cleanly to no-op stubs (macOS/Linux can plug in
 * MPNowPlayingInfoCenter / MPRIS2 through the exact same interface).
 */
bool smtcInitialize(std::intptr_t nativeWindowHandle) noexcept;
void smtcUpdateMetadata(const char* titleUtf8, const char* artistUtf8, const char* albumUtf8) noexcept;
void smtcUpdatePlaybackStatus(int status) noexcept; // 0=Stopped, 1=Playing, 2=Paused
int smtcPollCommand() noexcept;
void smtcShutdown() noexcept;

bool desktopPrefersReducedMotion() noexcept;

} // namespace player2::desktop
