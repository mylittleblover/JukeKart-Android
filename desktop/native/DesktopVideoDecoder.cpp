#include "DesktopVideoDecoder.hpp"

#ifdef JUKEKART_HAS_FFMPEG
extern "C" {
#include <libavcodec/avcodec.h>
#include <libavformat/avformat.h>
#include <libavutil/imgutils.h>
#include <libswscale/swscale.h>
}
#endif

#include <algorithm>
#include <cmath>
#include <cstring>

namespace player2::desktop {

#ifdef JUKEKART_HAS_FFMPEG
struct DesktopVideoDecoder::Impl {
    AVFormatContext* fmt{nullptr};
    AVCodecContext* codec{nullptr};
    SwsContext* sws{nullptr};
    AVFrame* frame{nullptr};
    AVPacket* packet{nullptr};
    int streamIndex{-1};
    int width{0};
    int height{0};
    std::int64_t durationMs{0};
    AVRational timeBase{1, 1000};
    std::int64_t lastPtsMs{-1};
    bool hasFrame{false};
    bool eof{false};

    void reset() noexcept {
        if (packet) { av_packet_free(&packet); packet = nullptr; }
        if (frame) { av_frame_free(&frame); frame = nullptr; }
        if (sws) { sws_freeContext(sws); sws = nullptr; }
        if (codec) { avcodec_free_context(&codec); codec = nullptr; }
        if (fmt) { avformat_close_input(&fmt); fmt = nullptr; }
        streamIndex = -1;
        width = 0;
        height = 0;
        durationMs = 0;
        lastPtsMs = -1;
        hasFrame = false;
        eof = false;
    }

    std::int64_t framePtsMs(const AVFrame* f) const noexcept {
        std::int64_t pts = f->best_effort_timestamp;
        if (pts == AV_NOPTS_VALUE) pts = f->pts;
        if (pts == AV_NOPTS_VALUE) return lastPtsMs >= 0 ? lastPtsMs + 16 : 0;
        const double sec = static_cast<double>(pts) * av_q2d(timeBase);
        return static_cast<std::int64_t>(std::llround(sec * 1000.0));
    }

    bool readNextVideoFrame() noexcept {
        while (true) {
            int ret = avcodec_receive_frame(codec, frame);
            if (ret == 0) {
                hasFrame = true;
                lastPtsMs = framePtsMs(frame);
                return true;
            }
            if (ret == AVERROR_EOF) {
                eof = true;
                return false;
            }
            if (ret != AVERROR(EAGAIN)) {
                eof = true;
                return false;
            }
            int readRet = 0;
            while ((readRet = av_read_frame(fmt, packet)) >= 0) {
                if (packet->stream_index == streamIndex) {
                    avcodec_send_packet(codec, packet);
                    av_packet_unref(packet);
                    break;
                }
                av_packet_unref(packet);
            }
            if (readRet < 0) {
                avcodec_send_packet(codec, nullptr);
            }
        }
    }

    bool writeFrameBgra(std::uint8_t* bgraOut, std::size_t bgraCapacity) noexcept {
        if (!hasFrame || !bgraOut || width <= 0 || height <= 0) return false;
        const std::size_t needed = static_cast<std::size_t>(width) * static_cast<std::size_t>(height) * 4U;
        if (bgraCapacity < needed) return false;
        sws = sws_getCachedContext(
            sws,
            frame->width, frame->height, static_cast<AVPixelFormat>(frame->format),
            width, height, AV_PIX_FMT_BGRA,
            SWS_BILINEAR, nullptr, nullptr, nullptr
        );
        if (!sws) return false;
        uint8_t* dstSlice[4] = { bgraOut, nullptr, nullptr, nullptr };
        int dstStride[4] = { width * 4, 0, 0, 0 };
        sws_scale(sws, frame->data, frame->linesize, 0, frame->height, dstSlice, dstStride);
        return true;
    }
};

DesktopVideoDecoder::DesktopVideoDecoder() : impl_(new Impl()) {}
DesktopVideoDecoder::~DesktopVideoDecoder() {
    close();
    delete impl_;
}

bool DesktopVideoDecoder::open(const char* utf8Path) noexcept {
    if (!impl_ || !utf8Path || !*utf8Path) return false;
    impl_->reset();
    if (avformat_open_input(&impl_->fmt, utf8Path, nullptr, nullptr) < 0) {
        impl_->reset();
        return false;
    }
    if (avformat_find_stream_info(impl_->fmt, nullptr) < 0) {
        impl_->reset();
        return false;
    }
    const AVCodec* dec = nullptr;
    const int idx = av_find_best_stream(impl_->fmt, AVMEDIA_TYPE_VIDEO, -1, -1, &dec, 0);
    if (idx < 0 || !dec) {
        impl_->reset();
        return false;
    }
    impl_->streamIndex = idx;
    AVStream* st = impl_->fmt->streams[idx];
    impl_->timeBase = st->time_base;
    impl_->codec = avcodec_alloc_context3(dec);
    if (!impl_->codec || avcodec_parameters_to_context(impl_->codec, st->codecpar) < 0) {
        impl_->reset();
        return false;
    }
    impl_->codec->thread_count = 4;
    if (avcodec_open2(impl_->codec, dec, nullptr) < 0) {
        impl_->reset();
        return false;
    }
    impl_->width = impl_->codec->width;
    impl_->height = impl_->codec->height;
    if (impl_->width <= 0 || impl_->height <= 0) {
        impl_->reset();
        return false;
    }
    if (st->duration != AV_NOPTS_VALUE && st->duration > 0) {
        impl_->durationMs = static_cast<std::int64_t>(std::llround(static_cast<double>(st->duration) * av_q2d(st->time_base) * 1000.0));
    } else if (impl_->fmt->duration != AV_NOPTS_VALUE && impl_->fmt->duration > 0) {
        impl_->durationMs = impl_->fmt->duration / (AV_TIME_BASE / 1000);
    } else {
        impl_->durationMs = 68000;
    }
    impl_->frame = av_frame_alloc();
    impl_->packet = av_packet_alloc();
    if (!impl_->frame || !impl_->packet) {
        impl_->reset();
        return false;
    }
    return true;
}

void DesktopVideoDecoder::close() noexcept {
    if (impl_) impl_->reset();
}

int DesktopVideoDecoder::width() const noexcept { return impl_ ? impl_->width : 0; }
int DesktopVideoDecoder::height() const noexcept { return impl_ ? impl_->height : 0; }
std::int64_t DesktopVideoDecoder::durationMs() const noexcept { return impl_ ? impl_->durationMs : 0; }

int DesktopVideoDecoder::decodeFrameAt(std::int64_t targetMs, std::uint8_t* bgraOut, std::size_t bgraCapacity) noexcept {
    if (!impl_ || !impl_->fmt || !impl_->codec) return -1;
    if (targetMs < 0) targetMs = 0;

    // If user jumped backwards or far ahead (> 2.5s), seek cleanly to nearest keyframe.
    const bool needSeek = impl_->hasFrame && (targetMs + 120 < impl_->lastPtsMs || targetMs > impl_->lastPtsMs + 2500);
    if (needSeek) {
        const std::int64_t seekTs = av_rescale_q(targetMs, AVRational{1, 1000}, impl_->timeBase);
        av_seek_frame(impl_->fmt, impl_->streamIndex, seekTs, AVSEEK_FLAG_BACKWARD);
        avcodec_flush_buffers(impl_->codec);
        impl_->hasFrame = false;
        impl_->lastPtsMs = -1;
        impl_->eof = false;
    }

    if (impl_->hasFrame && impl_->lastPtsMs >= targetMs - 8) {
        return 0; // Existing frame on screen is still synchronized.
    }

    bool decodedAny = false;
    int guard = 0;
    while (guard++ < 180) {
        if (!impl_->readNextVideoFrame()) {
            if (decodedAny) break;
            return -1;
        }
        decodedAny = true;
        if (impl_->lastPtsMs >= targetMs - 8) break;
    }

    if (!decodedAny) return impl_->eof ? -1 : 0;
    return impl_->writeFrameBgra(bgraOut, bgraCapacity) ? 1 : -1;
}

#else
struct DesktopVideoDecoder::Impl {};
DesktopVideoDecoder::DesktopVideoDecoder() = default;
DesktopVideoDecoder::~DesktopVideoDecoder() = default;
bool DesktopVideoDecoder::open(const char*) noexcept { return false; }
void DesktopVideoDecoder::close() noexcept {}
int DesktopVideoDecoder::width() const noexcept { return 0; }
int DesktopVideoDecoder::height() const noexcept { return 0; }
std::int64_t DesktopVideoDecoder::durationMs() const noexcept { return 0; }
int DesktopVideoDecoder::decodeFrameAt(std::int64_t, std::uint8_t*, std::size_t) noexcept { return -1; }
#endif

} // namespace player2::desktop
