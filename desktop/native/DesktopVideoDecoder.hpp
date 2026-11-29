#pragma once
#include <cstddef>
#include <cstdint>

namespace player2::desktop {

/**
 * Silent, audio-clock-synchronized video frame decoder for `.mkwpack` ceremony videos
 * (`rainbow_appears.webm` / `rainbow_appears.mp4`), backed by LGPL FFmpeg libraries
 * (`libavformat`, `libavcodec`, `libswscale`, `libavutil`).
 *
 * Outputs tightly packed BGRA_8888 frames directly into a JVM DirectByteBuffer so Compose
 * Desktop / Skiko can draw them underneath the 1-second Compose fade veil with zero
 * heavyweight AWT overlap issues.
 */
class DesktopVideoDecoder final {
    struct Impl;
    Impl* impl_{nullptr};

public:
    DesktopVideoDecoder();
    ~DesktopVideoDecoder();
    DesktopVideoDecoder(const DesktopVideoDecoder&) = delete;
    DesktopVideoDecoder& operator=(const DesktopVideoDecoder&) = delete;

    bool open(const char* utf8Path) noexcept;
    void close() noexcept;

    int width() const noexcept;
    int height() const noexcept;
    std::int64_t durationMs() const noexcept;

    /**
     * Decodes or reuses the video frame matching [targetMs] into [bgraOut].
     * Returns:
     *   1  if a new frame was written into [bgraOut]
     *   0  if the previously written frame is still current for [targetMs]
     *  -1  if playback reached end-of-stream or decoder is closed
     */
    int decodeFrameAt(std::int64_t targetMs, std::uint8_t* bgraOut, std::size_t bgraCapacity) noexcept;
};

} // namespace player2::desktop
