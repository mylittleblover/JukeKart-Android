package com.mylittleblover.mkwplayer.desktop.ui.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.mylittleblover.mkwplayer.desktop.ui.theme.DesktopThemeAccent
import kotlin.math.floor

/**
 * Exact 1:1 port of Android `MkwSliderSpecialStyle` for Staff Credits progress bar theming,
 * supporting Solid, SplitDual, and RainbowFlow with a 420ms left-to-right wipe + white sheen sweep.
 */
sealed interface MkwSliderSpecialStyle {
    val key: String

    data class Solid(
        override val key: String,
        val color: Color,
    ) : MkwSliderSpecialStyle

    data class SplitDual(
        override val key: String,
        val leftColor: Color,
        val rightColor: Color,
        val splitFraction: Float = 0.5f,
    ) : MkwSliderSpecialStyle

    data class RainbowFlow(
        override val key: String,
        val colors: List<Color>,
        val periodMillis: Int = 3800,
    ) : MkwSliderSpecialStyle
}

data class SpecialBarVisualState(
    val currentStyle: MkwSliderSpecialStyle?,
    val previousStyle: MkwSliderSpecialStyle?,
    val wipeProgress: Float,
    val rainbowPhase: Float,
)

private const val SPECIAL_WIPE_DURATION_MS = 420

@Composable
fun rememberSpecialBarVisualState(
    specialStyle: MkwSliderSpecialStyle?,
    resetKey: Any?,
    reduceMotion: Boolean,
): SpecialBarVisualState {
    var currentStyle by remember(resetKey) { mutableStateOf(specialStyle) }
    var previousStyle by remember(resetKey) { mutableStateOf<MkwSliderSpecialStyle?>(null) }
    val wipeAnim = remember(resetKey) { Animatable(1f) }

    LaunchedEffect(specialStyle?.key, resetKey, reduceMotion) {
        if (specialStyle == null) {
            previousStyle = null
            currentStyle = null
            wipeAnim.snapTo(1f)
            return@LaunchedEffect
        }
        val active = currentStyle
        if (active == null) {
            currentStyle = specialStyle
            previousStyle = null
            wipeAnim.snapTo(1f)
            return@LaunchedEffect
        }
        if (active.key != specialStyle.key) {
            if (reduceMotion) {
                previousStyle = null
                currentStyle = specialStyle
                wipeAnim.snapTo(1f)
            } else {
                previousStyle = active
                currentStyle = specialStyle
                wipeAnim.snapTo(0f)
                wipeAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = SPECIAL_WIPE_DURATION_MS, easing = AppMotion.easeOut),
                )
                previousStyle = null
            }
        } else if (active != specialStyle) {
            currentStyle = specialStyle
        }
    }

    val needsRainbowFlow = !reduceMotion && (
        currentStyle is MkwSliderSpecialStyle.RainbowFlow ||
            previousStyle is MkwSliderSpecialStyle.RainbowFlow
        )
    val rainbowPhase = if (needsRainbowFlow) {
        val period = (currentStyle as? MkwSliderSpecialStyle.RainbowFlow)?.periodMillis
            ?: (previousStyle as? MkwSliderSpecialStyle.RainbowFlow)?.periodMillis
            ?: 3800
        val transition = rememberInfiniteTransition(label = "special-bar-rainbow-flow")
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = period.coerceAtLeast(1200), easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "special-bar-rainbow-phase",
        )
        phase
    } else {
        0f
    }

    return SpecialBarVisualState(
        currentStyle = currentStyle,
        previousStyle = previousStyle,
        wipeProgress = wipeAnim.value.coerceIn(0f, 1f),
        rainbowPhase = rainbowPhase,
    )
}

fun sampleSpecialStyleColor(
    style: MkwSliderSpecialStyle,
    fraction: Float,
    rainbowPhase: Float,
): Color {
    val f = fraction.coerceIn(0f, 1f)
    return when (style) {
        is MkwSliderSpecialStyle.Solid -> style.color
        is MkwSliderSpecialStyle.SplitDual -> if (f < style.splitFraction) style.leftColor else style.rightColor
        is MkwSliderSpecialStyle.RainbowFlow -> {
            val cols = style.colors
            if (cols.isEmpty()) return MkwKitTokens.Palette.crimson
            if (cols.size == 1) return cols[0]
            val shifted = ((f - rainbowPhase) % 1f + 1f) % 1f
            val scaled = shifted * (cols.size - 1)
            val idx = floor(scaled).toInt().coerceIn(0, cols.size - 2)
            val frac = (scaled - idx).coerceIn(0f, 1f)
            lerp(cols[idx], cols[idx + 1], frac)
        }
    }
}

fun sampleSpecialBarThumbColor(
    visualState: SpecialBarVisualState,
    fraction: Float,
    fallbackColor: Color,
): Color {
    val current = visualState.currentStyle ?: return fallbackColor
    val prev = visualState.previousStyle
    val active = if (prev != null && visualState.wipeProgress < 0.999f && fraction > visualState.wipeProgress) {
        prev
    } else {
        current
    }
    return sampleSpecialStyleColor(active, fraction, visualState.rainbowPhase)
}

fun DrawScope.drawSpecialProgressBar(
    visualState: SpecialBarVisualState,
    trackLeft: Float,
    barTop: Float,
    usableW: Float,
    barH: Float,
    corner: CornerRadius,
    fillLeft: Float,
    fillWidth: Float,
    baseTrackColor: Color,
    enabled: Boolean = true,
) {
    val current = visualState.currentStyle ?: return
    val prev = visualState.previousStyle
    val wipe = visualState.wipeProgress

    if (prev != null && wipe < 0.999f) {
        drawStyledLayer(
            style = prev,
            trackLeft = trackLeft,
            barTop = barTop,
            usableW = usableW,
            barH = barH,
            corner = corner,
            fillLeft = fillLeft,
            fillWidth = fillWidth,
            baseTrackColor = baseTrackColor,
            rainbowPhase = visualState.rainbowPhase,
            enabled = enabled,
        )
        val wipeX = trackLeft + usableW * wipe
        if (wipeX > trackLeft + 0.5f) {
            clipRect(left = trackLeft, top = 0f, right = wipeX, bottom = size.height) {
                drawStyledLayer(
                    style = current,
                    trackLeft = trackLeft,
                    barTop = barTop,
                    usableW = usableW,
                    barH = barH,
                    corner = corner,
                    fillLeft = fillLeft,
                    fillWidth = fillWidth,
                    baseTrackColor = baseTrackColor,
                    rainbowPhase = visualState.rainbowPhase,
                    enabled = enabled,
                )
            }
        }
        if (wipe in 0.015f..0.985f) {
            val sheenHalfW = 7.dp.toPx()
            val pillPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = trackLeft,
                        top = barTop,
                        right = trackLeft + usableW,
                        bottom = barTop + barH,
                        cornerRadius = corner,
                    ),
                )
            }
            clipPath(pillPath) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.52f),
                            Color.Transparent,
                        ),
                        startX = wipeX - sheenHalfW,
                        endX = wipeX + sheenHalfW,
                    ),
                    topLeft = Offset(wipeX - sheenHalfW, barTop),
                    size = Size(sheenHalfW * 2f, barH),
                )
            }
        }
    } else {
        drawStyledLayer(
            style = current,
            trackLeft = trackLeft,
            barTop = barTop,
            usableW = usableW,
            barH = barH,
            corner = corner,
            fillLeft = fillLeft,
            fillWidth = fillWidth,
            baseTrackColor = baseTrackColor,
            rainbowPhase = visualState.rainbowPhase,
            enabled = enabled,
        )
    }
}

private fun DrawScope.drawStyledLayer(
    style: MkwSliderSpecialStyle,
    trackLeft: Float,
    barTop: Float,
    usableW: Float,
    barH: Float,
    corner: CornerRadius,
    fillLeft: Float,
    fillWidth: Float,
    baseTrackColor: Color,
    rainbowPhase: Float,
    enabled: Boolean,
) {
    val trackEnd = trackLeft + usableW.coerceAtLeast(1f)
    val trackBrush: Brush
    val fillBrush: Brush

    when (style) {
        is MkwSliderSpecialStyle.Solid -> {
            val tint = lerp(baseTrackColor, style.color, 0.22f)
            val fill = if (enabled) style.color else style.color.copy(alpha = 0.4f)
            trackBrush = SolidColor(tint)
            fillBrush = SolidColor(fill)
        }
        is MkwSliderSpecialStyle.SplitDual -> {
            val split = style.splitFraction.coerceIn(0.1f, 0.9f)
            val edgeA = (split - 0.005f).coerceAtLeast(0f)
            val edgeB = (split + 0.005f).coerceAtMost(1f)
            val leftTint = lerp(baseTrackColor, style.leftColor, 0.22f)
            val rightTint = lerp(baseTrackColor, style.rightColor, 0.22f)
            val leftFill = if (enabled) style.leftColor else style.leftColor.copy(alpha = 0.4f)
            val rightFill = if (enabled) style.rightColor else style.rightColor.copy(alpha = 0.4f)
            trackBrush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0f to leftTint,
                    edgeA to leftTint,
                    edgeB to rightTint,
                    1f to rightTint,
                ),
                startX = trackLeft,
                endX = trackEnd,
            )
            fillBrush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0f to leftFill,
                    edgeA to leftFill,
                    edgeB to rightFill,
                    1f to rightFill,
                ),
                startX = trackLeft,
                endX = trackEnd,
            )
        }
        is MkwSliderSpecialStyle.RainbowFlow -> {
            val cols = if (style.colors.size >= 2) style.colors else listOf(MkwKitTokens.Palette.crimson, MkwKitTokens.Palette.crimson)
            val periodPx = usableW.coerceAtLeast(1f)
            val shiftPx = rainbowPhase * periodPx
            val trackCols = cols.map { lerp(baseTrackColor, it, 0.26f) }
            val fillCols = if (enabled) cols else cols.map { it.copy(alpha = 0.4f) }
            trackBrush = Brush.horizontalGradient(
                colors = trackCols,
                startX = trackLeft + shiftPx,
                endX = trackLeft + shiftPx + periodPx,
                tileMode = TileMode.Repeated,
            )
            fillBrush = Brush.horizontalGradient(
                colors = fillCols,
                startX = trackLeft + shiftPx,
                endX = trackLeft + shiftPx + periodPx,
                tileMode = TileMode.Repeated,
            )
        }
    }

    drawRoundRect(
        brush = trackBrush,
        topLeft = Offset(trackLeft, barTop),
        size = Size(usableW, barH),
        cornerRadius = corner,
    )
    if (fillWidth > 0.5f) {
        drawRoundRect(
            brush = fillBrush,
            topLeft = Offset(fillLeft, barTop),
            size = Size(fillWidth, barH),
            cornerRadius = corner,
        )
    }
}

/**
 * Exact 18-segment Staff Credits progress bar timeline matching Android `StaffCreditsProgressTheme`.
 */
object DesktopStaffCreditsTheme {
    data class Cue(
        val index: Int,
        val baseStartMs: Long,
        val label: String,
        val courseCodes: List<String>,
        val style: MkwSliderSpecialStyle,
    )

    const val GAME_RIP_SHA = "46fb33ea6bfe63bd82ba48530d45a9675860fb7cdff419b8d07f574460b03660"
    const val NM_SPECIAL_SHA = "e04fce97f0bdba127741a362e0236be1f20ac0b2725a5ed07038ed7150f5b956"
    const val DEFAULT_NM_OFFSET_MS = -2_920L

    private val MAIN_MENU_RED = DesktopThemeAccent.Default.primary
    val RAINBOW_SPECTRUM = listOf(
        Color(0xFFE56B9A),
        Color(0xFFF29268),
        Color(0xFFF2D25B),
        Color(0xFF4AD99B),
        Color(0xFF4EC4E6),
        Color(0xFF5C86DF),
        Color(0xFFB96CE0),
        Color(0xFFE56B9A),
    )

    val CUES: List<Cue> = listOf(
        Cue(0, 0L, "Main Menu", emptyList(), MkwSliderSpecialStyle.Solid("sc_00_main_menu", MAIN_MENU_RED)),
        Cue(1, 15_974L, "Peach Stadium", listOf("Central_00"), MkwSliderSpecialStyle.Solid("sc_01_central", Color(0xFFD83A76))),
        Cue(2, 33_049L, "Mario Bros. Circuit", listOf("FirstCircuit"), MkwSliderSpecialStyle.Solid("sc_02_firstcircuit", Color(0xFFD95A2B))),
        Cue(3, 58_051L, "DK Spaceport", listOf("DonkeyKong"), MkwSliderSpecialStyle.Solid("sc_03_donkeykong", Color(0xFF0A78B8))),
        Cue(4, 76_553L, "Salty Salty Speedway", listOf("LagoonCity_00"), MkwSliderSpecialStyle.Solid("sc_04_lagooncity", Color(0xFF1FBCE0))),
        Cue(5, 87_749L, "Crown City", listOf("WestCity"), MkwSliderSpecialStyle.Solid("sc_05_westcity", Color(0xFFD19E22))),
        Cue(6, 120_871L, "Cheep Cheep Falls", listOf("RaftingRiver_00"), MkwSliderSpecialStyle.Solid("sc_06_raftingriver", Color(0xFF16B88D))),
        Cue(7, 133_268L, "Bowser's Castle", listOf("Lava_00"), MkwSliderSpecialStyle.Solid("sc_07_lava", Color(0xFFC83518))),
        Cue(8, 144_276L, "Dry Bones Burnout", listOf("DinoBones_00"), MkwSliderSpecialStyle.Solid("sc_08_dinobones", Color(0xFFEB7F21))),
        Cue(9, 152_929L, "Boo Cinema", listOf("Cinema_00"), MkwSliderSpecialStyle.Solid("sc_09_cinema", Color(0xFF274775))),
        Cue(10, 159_926L, "Starview Peak", listOf("SnowMountain_00"), MkwSliderSpecialStyle.Solid("sc_10_snowmountain", Color(0xFF38C4D4))),
        Cue(11, 176_437L, "Great ? Block Ruins", listOf("StormClouds_00"), MkwSliderSpecialStyle.Solid("sc_11_stormclouds", Color(0xFFD49B1A))),
        Cue(12, 190_862L, "Mario Circuit", listOf("SFCMarioCircuit_00"), MkwSliderSpecialStyle.Solid("sc_12_sfcmariocircuit", Color(0xFF39A320))),
        Cue(13, 198_243L, "Main Menu 2", emptyList(), MkwSliderSpecialStyle.Solid("sc_13_main_menu_2", MAIN_MENU_RED)),
        Cue(14, 233_275L, "Acorn Heights", listOf("BigTree_00"), MkwSliderSpecialStyle.Solid("sc_14_bigtree", Color(0xFF258536))),
        Cue(15, 241_751L, "Acorn Heights + Dandelion Depths", listOf("BigTree_00", "Cave_00"), MkwSliderSpecialStyle.SplitDual("sc_15_bigtree_cave", Color(0xFF258536), Color(0xFF2858B8), 0.5f)),
        Cue(16, 250_434L, "Whistlestop Summit + Faraway Oasis", listOf("Coaster", "DKJungleParkway_00"), MkwSliderSpecialStyle.SplitDual("sc_16_coaster_oasis", Color(0xFFDC4A1C), Color(0xFFD8A22B), 0.5f)),
        Cue(17, 275_205L, "Rainbow Road", listOf("Rainbow_00"), MkwSliderSpecialStyle.RainbowFlow("sc_17_rainbow", RAINBOW_SPECTRUM, 3800)),
    )

    fun resolveCue(
        trackKey: String?,
        sha256: String?,
        positionMs: Long,
        nmOffsetMs: Long = DEFAULT_NM_OFFSET_MS,
    ): Cue? {
        val sha = sha256?.trim()?.lowercase()
        val key = trackKey?.trim()?.lowercase()
        val isNm = sha == NM_SPECIAL_SHA ||
            key == "extra:nm_special_119" ||
            key == "nm_special_119" ||
            key?.contains("nm_special_119") == true
        val isGameRip = sha == GAME_RIP_SHA ||
            key == "extra:staff_credits" ||
            key == "staff_credits" ||
            key?.contains("staffroll") == true
        if (!isNm && !isGameRip) return null
        val shift = if (isNm) nmOffsetMs else 0L
        val pos = positionMs.coerceAtLeast(0L)
        var matched = CUES.first()
        for (i in 1 until CUES.size) {
            val cue = CUES[i]
            val effectiveStart = (cue.baseStartMs + shift).coerceAtLeast(0L)
            if (pos >= effectiveStart) matched = cue else break
        }
        return matched
    }
}
