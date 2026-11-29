package com.mylittleblover.mkwplayer.desktop.audio

import com.mylittleblover.mkwplayer.audio.SessionAudioOutput
import com.mylittleblover.player2.platform.audio.DesktopNativeBridge
import com.mylittleblover.player2.platform.audio.NativeAudioLibrary

/**
 * Desktop real-time audio output backed by miniaudio (WASAPI / CoreAudio / PipeWire-PulseAudio)
 * inside `mkw_native`, implementing [SessionAudioOutput] identically to Android's AudioOutput.
 */
class DesktopAudioOutput private constructor(
    private var engineHandle: Long,
    private val outputHandle: Long,
    initialSampleRate: Int,
) : SessionAudioOutput {

    @Volatile
    var sampleRate: Int = initialSampleRate
        private set

    @Volatile
    private var closed: Boolean = false

    private val lock = Any()

    override fun timingSnapshot(): LongArray? {
        if (closed) return null
        return synchronized(lock) {
            if (closed) null else NativeAudioLibrary.outputTimingSnapshot(outputHandle)
        }
    }

    override fun suspendStream(): Boolean = synchronized(lock) {
        if (closed) return@synchronized false
        NativeAudioLibrary.stopOutput(outputHandle)
        true
    }

    override fun resumeStream(sampleRate: Int): Boolean = synchronized(lock) {
        if (closed) return@synchronized false
        val rate = if (sampleRate in 8_000..192_000) sampleRate else this.sampleRate
        this.sampleRate = rate
        NativeAudioLibrary.startOutput(outputHandle, rate)
    }

    override fun rebindEngine(engineHandle: Long, sampleRate: Int): Boolean =
        rebindEngine(engineHandle, sampleRate, flush = true)

    override fun rebindEngine(engineHandle: Long, sampleRate: Int, flush: Boolean): Boolean = synchronized(lock) {
        if (closed || engineHandle == 0L) return@synchronized false
        val rate = if (sampleRate in 8_000..192_000) sampleRate else this.sampleRate
        this.engineHandle = engineHandle
        this.sampleRate = rate
        NativeAudioLibrary.rebindOutput(outputHandle, engineHandle, rate)
    }

    override fun rebuildStream(sampleRate: Int): Boolean = synchronized(lock) {
        if (closed) return@synchronized false
        val rate = if (sampleRate in 8_000..192_000) sampleRate else this.sampleRate
        this.sampleRate = rate
        NativeAudioLibrary.rebuildOutput(outputHandle, rate)
    }

    override fun close() = synchronized(lock) {
        if (closed) return
        closed = true
        NativeAudioLibrary.destroyOutput(outputHandle)
    }

    companion object {
        fun open(engineHandle: Long, sampleRate: Int): DesktopAudioOutput? {
            if (engineHandle == 0L || !DesktopNativeBridge.ensureLoaded()) return null
            val targetRate = if (sampleRate in 8_000..192_000) sampleRate else 48_000
            val handle = NativeAudioLibrary.createOutput(engineHandle)
            if (handle == 0L) return null
            if (!NativeAudioLibrary.startOutput(handle, targetRate)) {
                NativeAudioLibrary.destroyOutput(handle)
                return null
            }
            return DesktopAudioOutput(engineHandle, handle, targetRate)
        }
    }
}
