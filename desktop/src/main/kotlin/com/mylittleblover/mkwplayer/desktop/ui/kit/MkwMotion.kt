package com.mylittleblover.mkwplayer.desktop.ui.kit

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.mylittleblover.mkwplayer.desktop.ui.theme.LocalReducedMotion

/**
 * Exact Desktop port of Android `AppMotion` curves, springs, and page transitions, honoring live
 * OS reduced-motion preference (`LocalReducedMotion`).
 */
object AppMotion {
    val easeOut = CubicBezierEasing(.23f, 1f, .32f, 1f)
    val easeInOut = CubicBezierEasing(.77f, 0f, .175f, 1f)
    const val duration = 220

    val snapSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    val snapDpSpring = spring<Dp>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    val dragReleaseSpring = spring<Float>(
        dampingRatio = 0.8f,
        stiffness = Spring.StiffnessMediumLow,
    )

    val pressSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessHigh,
    )

    fun page(direction: Int, reduceMotion: Boolean = false): ContentTransform {
        if (reduceMotion || direction == 0) {
            return (fadeIn(tween(150)) togetherWith fadeOut(tween(130)))
        }
        return ((slideInHorizontally(tween(duration, easing = easeOut)) { direction * it / 10 } +
            fadeIn(tween(180, easing = easeOut))) togetherWith
            (slideOutHorizontally(tween(160, easing = easeOut)) { -direction * it / 16 } +
                fadeOut(tween(130))))
    }

    fun playerSheet(opening: Boolean, reduceMotion: Boolean = false): ContentTransform {
        if (reduceMotion) {
            return (fadeIn(tween(160)) togetherWith fadeOut(tween(140)))
        }
        return if (opening) {
            (slideInVertically(tween(260, easing = easeOut)) { (it * 0.24f).toInt().coerceAtLeast(1) } +
                fadeIn(tween(210, easing = easeOut))) togetherWith
                fadeOut(tween(150))
        } else {
            (fadeIn(tween(190, easing = easeOut)) togetherWith
                (slideOutVertically(tween(220, easing = easeOut)) { (it * 0.24f).toInt().coerceAtLeast(1) } +
                    fadeOut(tween(170))))
        }.apply {
            targetContentZIndex = if (opening) 1f else 0f
        }
    }
}

/**
 * Exact Desktop port of Android `MkwMotion` shared motion tokens and choreography primitives.
 */
object MkwMotion {
    val EaseOut = AppMotion.easeOut
    val EaseInOut = AppMotion.easeInOut
    val EaseDrawer = AppMotion.easeOut

    const val PressMs = 90
    const val MicroMs = 120
    const val ExitMs = 120
    const val StandardMs = 160
    const val PanelMs = 180
    const val DrawerMs = 200
    const val CelebrationMs = 220

    fun <T> snappySpring(): FiniteAnimationSpec<T> =
        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessHigh)

    fun <T> tactileSpring(): FiniteAnimationSpec<T> =
        spring(dampingRatio = AppMotion.snapSpring.dampingRatio, stiffness = AppMotion.snapSpring.stiffness)

    fun <T> gentleSpring(): FiniteAnimationSpec<T> =
        spring(dampingRatio = AppMotion.snapSpring.dampingRatio, stiffness = AppMotion.snapSpring.stiffness)

    fun <T> playfulSpring(): FiniteAnimationSpec<T> =
        spring(dampingRatio = AppMotion.snapSpring.dampingRatio, stiffness = AppMotion.snapSpring.stiffness)

    fun sizeSpring(): FiniteAnimationSpec<IntSize> =
        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)

    @Composable
    fun rememberPrefersReducedMotion(): Boolean = rememberReducedMotion()

    /** Crisp vertical expand + fade enter transition for collapsible panels. */
    fun panelEnter(reducedMotion: Boolean = false): EnterTransition =
        if (reducedMotion) {
            fadeIn(tween(100))
        } else {
            fadeIn(tween(150, easing = AppMotion.easeOut)) +
                expandVertically(tween(PanelMs, easing = AppMotion.easeOut))
        }

    /** Faster vertical shrink + fade exit transition matching [panelEnter]. */
    fun panelExit(reducedMotion: Boolean = false): ExitTransition =
        if (reducedMotion) {
            fadeOut(tween(90))
        } else {
            fadeOut(tween(ExitMs)) +
                shrinkVertically(tween(150, easing = AppMotion.easeOut))
        }

    fun <S> AnimatedContentTransitionScope<S>.directionalStep(
        forward: Boolean,
        reducedMotion: Boolean = false,
    ): ContentTransform {
        if (reducedMotion) {
            return (fadeIn(tween(100)) togetherWith fadeOut(tween(90)))
                .using(SizeTransform(clip = false))
        }
        val sign = if (forward) 1 else -1
        val enter = slideInHorizontally(tween(150, easing = AppMotion.easeOut)) { sign * it / 8 } +
            fadeIn(tween(150, easing = AppMotion.easeOut))
        val exit = slideOutHorizontally(tween(120, easing = AppMotion.easeOut)) { -sign * it / 14 } +
            fadeOut(tween(120))
        return (enter togetherWith exit).using(
            SizeTransform(clip = false) { _, _ -> sizeSpring() },
        )
    }

    fun viewSwap(reducedMotion: Boolean = false): ContentTransform {
        if (reducedMotion) {
            return ContentTransform(
                targetContentEnter = fadeIn(tween(100)),
                initialContentExit = fadeOut(tween(90)),
                sizeTransform = SizeTransform(clip = false),
            )
        }
        return ContentTransform(
            targetContentEnter = fadeIn(tween(150, easing = AppMotion.easeOut)),
            initialContentExit = fadeOut(tween(120)),
            sizeTransform = SizeTransform(clip = false) { _, _ -> sizeSpring() },
        )
    }
}

@Composable
fun rememberReducedMotion(): Boolean = LocalReducedMotion.current

@Composable
fun rememberPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.97f,
): Float {
    val reduceMotion = rememberReducedMotion()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) pressedScale else 1f,
        animationSpec = AppMotion.pressSpring,
        label = "mkw-press-scale",
    )
    return scale
}

@Composable
fun rememberPressScale(
    pressedScale: Float = 0.97f,
): Pair<Modifier, MutableInteractionSource> {
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberPressScale(interactionSource = interactionSource, pressedScale = pressedScale)
    return Modifier.graphicsLayer { scaleX = scale; scaleY = scale } to interactionSource
}

fun Modifier.mkwPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.97f,
    enabled: Boolean = true,
): Modifier = composed {
    val reducedMotion = rememberReducedMotion()
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed && !reducedMotion) pressedScale else 1f,
        animationSpec = AppMotion.pressSpring,
        label = "mkwPressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun SmoothProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MkwKitTokens.Palette.crimson,
    trackColor: Color = MkwKitTokens.Palette.trackStrong,
    barHeight: Dp = 5.dp,
    specialStyle: MkwSliderSpecialStyle? = null,
    resetKey: Any? = null,
) {
    val reduceMotion = rememberReducedMotion()
    val safe = progress.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f
    val value by animateFloatAsState(
        targetValue = safe,
        animationSpec = tween(if (reduceMotion) 0 else AppMotion.duration, easing = LinearEasing),
        label = "playback-progress",
    )
    val specialState = rememberSpecialBarVisualState(
        specialStyle = specialStyle,
        resetKey = resetKey,
        reduceMotion = reduceMotion,
    )
    Canvas(modifier = modifier.height(barHeight)) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        val fillWidth = (size.width * value).coerceIn(0f, size.width)
        if (specialState.currentStyle != null) {
            drawSpecialProgressBar(
                visualState = specialState,
                trackLeft = 0f,
                barTop = 0f,
                usableW = size.width,
                barH = size.height,
                corner = radius,
                fillLeft = 0f,
                fillWidth = fillWidth,
                baseTrackColor = trackColor,
                enabled = true,
            )
        } else {
            drawRoundRect(color = trackColor, size = size, cornerRadius = radius)
            if (fillWidth > 0.5f) {
                drawRoundRect(color = color, size = Size(fillWidth, size.height), cornerRadius = radius)
            }
        }
    }
}

/**
 * Top horizontal marquee progress bar shown while preparing interactive audio graphs or importing.
 */
@Composable
fun MkwLinearIndeterminateBar(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MkwKitTokens.Palette.trackStrong,
    barHeight: Dp = 4.dp,
) {
    val reduceMotion = rememberReducedMotion()
    if (reduceMotion) {
        Canvas(modifier = modifier.height(barHeight)) {
            drawRoundRect(color = trackColor, size = size)
            drawRoundRect(
                color = color.copy(alpha = 0.72f),
                topLeft = Offset(size.width * 0.2f, 0f),
                size = Size(size.width * 0.6f, size.height),
            )
        }
        return
    }
    val transition = rememberInfiniteTransition(label = "indeterminate-linear")
    val phase by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "indeterminate-phase",
    )
    Canvas(modifier = modifier.height(barHeight)) {
        drawRect(color = trackColor, size = size)
        val segWidth = size.width * 0.36f
        val left = (phase * size.width).coerceAtLeast(0f)
        val right = ((phase * size.width) + segWidth).coerceAtMost(size.width)
        val visibleWidth = right - left
        if (visibleWidth > 0.5f) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = color,
                topLeft = Offset(left, 0f),
                size = Size(visibleWidth, size.height),
                cornerRadius = radius,
            )
        }
    }
}
