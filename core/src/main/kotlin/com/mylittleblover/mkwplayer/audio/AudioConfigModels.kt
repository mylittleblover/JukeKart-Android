package com.mylittleblover.mkwplayer.audio

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.roundToInt

enum class EqualizerPreset(val bandsDb: List<Float>) {
    FLAT(listOf(0f, 0f, 0f, 0f, 0f)),
    BASS_BOOST(listOf(6f, 4f, 0f, 0f, 1f)),
    RACING(listOf(4f, 1.5f, -1f, 3f, 4.5f)),
    VOCAL(listOf(-2f, 0f, 4f, 3.5f, 1f)),
    ELECTRONIC(listOf(5f, 2f, -1.5f, 2.5f, 4.5f)),
    ACOUSTIC(listOf(2.5f, 1f, 1.5f, 2f, 3f)),
    TREBLE(listOf(-1f, 0f, 1f, 4f, 6f)),
    CUSTOM(listOf(0f, 0f, 0f, 0f, 0f)),
    ;

    companion object {
        fun matchingOrCustom(bands: List<Float>): EqualizerPreset =
            entries.firstOrNull { preset ->
                preset != CUSTOM &&
                    preset.bandsDb.size == bands.size &&
                    preset.bandsDb.indices.all { i -> abs(preset.bandsDb[i] - bands[i]) < 0.05f }
            } ?: CUSTOM
    }
}

data class MasterDspStateConfig(
    val eqEnabled: Boolean = false,
    val bandsDb: List<Float> = listOf(0f, 0f, 0f, 0f, 0f),
    val preset: EqualizerPreset = EqualizerPreset.FLAT,
    val bassBoostPercent: Int = 0,
    val loudnessDb: Float = 0f,
) {
    val bassBoostDb: Double
        get() = (bassBoostPercent.coerceIn(0, 100) / 100.0) * 9.0

    fun bandArrayDoubles(): DoubleArray = DoubleArray(5) { idx ->
        bandsDb.getOrElse(idx) { 0f }.toDouble().coerceIn(-12.0, 12.0)
    }

    companion object {
        val BAND_FREQUENCIES_HZ = listOf(60, 230, 910, 3600, 12000)
    }
}

data class PlaybackRateConfig(
    val speed: Float = 1.0f,
    val pitchSemitones: Float = 0f,
    val preservePitch: Boolean = true,
) {
    fun normalized(): PlaybackRateConfig {
        val cleanSpeed = ((speed.coerceIn(0.5f, 2.0f) * 20f).roundToInt()) / 20f
        val cleanPitch = if (preservePitch) {
            (pitchSemitones.coerceIn(-12f, 12f) * 2f).roundToInt() / 2f
        } else {
            semitonesForSpeed(cleanSpeed)
        }
        return copy(speed = cleanSpeed, pitchSemitones = cleanPitch)
    }

    companion object {
        fun semitonesForSpeed(speed: Float): Float {
            val safe = speed.coerceIn(0.5f, 2.0f)
            return ((12.0 * ln(safe.toDouble()) / ln(2.0)).toFloat() * 10f).roundToInt() / 10f
        }
    }
}

data class PlaybackBehaviorConfig(
    val segmentSwitchFadeOutMs: Int = 0,
    val perfectBeatEnabled: Boolean = false,
    val liveVisualizerEnabled: Boolean = false,
    val nonInteractiveLoopConfig: NonInteractiveLoopConfig = NonInteractiveLoopConfig.Default,
) {
    companion object {
        const val MAX_SEGMENT_SWITCH_FADEOUT_MS = 30_000
    }
}

data class AudioExportConfig(
    val exportTreeUri: String? = null,
    val exportDisplayPath: String? = null,
) {
    val usesCustomDirectory: Boolean get() = !exportTreeUri.isNullOrBlank()
}
