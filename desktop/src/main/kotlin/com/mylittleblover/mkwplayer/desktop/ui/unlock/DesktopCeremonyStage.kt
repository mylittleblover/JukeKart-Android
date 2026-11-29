package com.mylittleblover.mkwplayer.desktop.ui.unlock

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.rememberWindowState
import com.mylittleblover.player2.platform.audio.DesktopNativeBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image as SkiaImage
import org.jetbrains.skia.ImageInfo
import java.io.File
import java.nio.ByteBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Fullscreen Special Cup unlock ceremony window for Desktop.
 *
 * Plays `<packDir>/artwork/rainbow_appears.webm` (or `.mp4` / `.mkv`) silently via LGPL FFmpeg
 * (`DesktopNativeBridge.videoOpen` / `videoDecodeAt`) rendered directly as Skia BGRA frames under
 * the 1-second pure-black Compose fade veil, synchronized frame-accurately to `playbackPositionMs`
 * from `engine/native`'s `Dm_RainbowAppears` audio clock.
 *
 * Automatically falls back to [DesktopCeremonyPrismHorizonCanvas] when no external video file is
 * present in the active pack.
 */
@Composable
fun DesktopCeremonyWindow(
    visible: Boolean,
    packDirectory: File?,
    playbackPositionMs: Long,
    audioDurationMs: Long,
    isPreviewOnly: Boolean,
    onExit: () -> Unit,
) {
    if (!visible) return

    val strings = com.mylittleblover.mkwplayer.desktop.i18n.LocalDesktopStrings.current
    val windowState = rememberWindowState(placement = WindowPlacement.Fullscreen)
    Window(
        onCloseRequest = onExit,
        state = windowState,
        title = strings.desktop("ceremony_window_title"),
        undecorated = true,
        alwaysOnTop = true,
        resizable = false,
    ) {
        DesktopCeremonyStage(
            packDirectory = packDirectory,
            playbackPositionMs = playbackPositionMs,
            audioDurationMs = audioDurationMs,
            isPreviewOnly = isPreviewOnly,
            onExit = onExit,
        )
    }
}

@Composable
fun DesktopCeremonyStage(
    packDirectory: File?,
    playbackPositionMs: Long,
    audioDurationMs: Long,
    isPreviewOnly: Boolean,
    onExit: () -> Unit,
) {
    val videoFile = remember(packDirectory?.absolutePath) { resolveCeremonyVideoFile(packDirectory) }
    var useFallbackCanvas by remember(videoFile?.absolutePath) { mutableStateOf(videoFile == null) }
    var videoReady by remember(videoFile?.absolutePath) { mutableStateOf(videoFile == null) }
    var videoDurationMs by remember(videoFile?.absolutePath) {
        mutableLongStateOf(audioDurationMs.takeIf { it > 0L } ?: 68_000L)
    }
    var videoCompleted by remember(videoFile?.absolutePath) { mutableStateOf(false) }
    var fadeOutStarted by remember(videoFile?.absolutePath) { mutableStateOf(false) }
    var currentFrame by remember(videoFile?.absolutePath) { mutableStateOf<ImageBitmap?>(null) }

    // Track real preview clock when running standalone VFX preview without audio track
    var previewElapsedMs by remember(isPreviewOnly) { mutableLongStateOf(0L) }
    LaunchedEffect(isPreviewOnly) {
        if (!isPreviewOnly) return@LaunchedEffect
        val start = System.currentTimeMillis()
        while (isActive) {
            previewElapsedMs = System.currentTimeMillis() - start
            delay(16L)
        }
    }
    val effectivePosMs = if (isPreviewOnly) previewElapsedMs else playbackPositionMs

    // Native FFmpeg decoder lifecycle & 30fps BGRA frame pump synchronized to effectivePosMs
    val latestPosRef = remember { java.util.concurrent.atomic.AtomicLong(0L) }
    latestPosRef.set(effectivePosMs)

    if (videoFile != null && !useFallbackCanvas) {
        LaunchedEffect(videoFile.absolutePath) {
            val handle = withContext(Dispatchers.IO) {
                if (DesktopNativeBridge.ensureLoaded()) DesktopNativeBridge.videoOpen(videoFile.absolutePath) else 0L
            }
            if (handle == 0L) {
                useFallbackCanvas = true
                videoReady = true
                return@LaunchedEffect
            }
            try {
                val info = withContext(Dispatchers.IO) { DesktopNativeBridge.queryVideoInfo(handle) }
                if (info == null || info.width <= 0 || info.height <= 0) {
                    useFallbackCanvas = true
                    videoReady = true
                    return@LaunchedEffect
                }
                if (info.durationMs > 0L) {
                    videoDurationMs = info.durationMs
                }
                val width = info.width
                val height = info.height
                val rowBytes = width * 4
                val directBuf = ByteBuffer.allocateDirect(rowBytes * height)
                val managedBytes = ByteArray(rowBytes * height)
                val imageInfo = ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.OPAQUE)

                var lastDecodedMs = -1000L
                while (isActive) {
                    val targetMs = latestPosRef.get().coerceAtLeast(0L)
                    if (abs(targetMs - lastDecodedMs) >= 14L || lastDecodedMs < 0L) {
                        val rc = withContext(Dispatchers.IO) {
                            DesktopNativeBridge.videoDecodeAt(handle, targetMs, directBuf)
                        }
                        when (rc) {
                            1 -> {
                                directBuf.rewind()
                                directBuf.get(managedBytes)
                                val skiaImg = SkiaImage.makeRaster(imageInfo, managedBytes, rowBytes)
                                currentFrame = skiaImg.toComposeImageBitmap()
                                lastDecodedMs = targetMs
                                if (!videoReady) videoReady = true
                            }
                            0 -> {
                                // Current frame on screen is still synchronized with audio clock; keep displaying it.
                                lastDecodedMs = targetMs
                            }
                            2 -> {
                                // Clean EOF: keep showing the final frame while the black fade-out & audio tail finish.
                                videoCompleted = true
                                break
                            }
                            else -> {
                                if (!videoReady) {
                                    useFallbackCanvas = true
                                    videoReady = true
                                } else {
                                    videoCompleted = true
                                }
                                break
                            }
                        }
                    }
                    delay(16L)
                }
            } finally {
                withContext(NonCancellable + Dispatchers.IO) {
                    DesktopNativeBridge.videoClose(handle)
                }
            }
        }
    }

    // 1-second black fade-in and 1-second black fade-out
    val blackVeilAlpha = remember { Animatable(1f) }
    LaunchedEffect(videoReady) {
        if (videoReady && !fadeOutStarted) {
            blackVeilAlpha.animateTo(0f, tween(1000, easing = LinearEasing))
        }
    }
    LaunchedEffect(isPreviewOnly, videoReady) {
        if (isPreviewOnly && videoReady) {
            delay(8_000L)
            fadeOutStarted = true
        }
    }
    LaunchedEffect(videoReady, effectivePosMs, videoDurationMs, videoCompleted, isPreviewOnly) {
        if (!videoReady || fadeOutStarted) return@LaunchedEffect
        val triggerMs = (videoDurationMs - 1_000L).coerceAtLeast(1_500L)
        if (!isPreviewOnly && (videoCompleted || effectivePosMs >= triggerMs)) {
            fadeOutStarted = true
        }
    }
    LaunchedEffect(fadeOutStarted) {
        if (fadeOutStarted) {
            blackVeilAlpha.animateTo(1f, tween(1000, easing = LinearEasing))
            if (isPreviewOnly) onExit()
        }
    }

    DisposableEffect(Unit) {
        onDispose { }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .then(
                if (isPreviewOnly) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onExit,
                    )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        val frame = currentFrame
        if (!useFallbackCanvas && frame != null) {
            Image(
                bitmap = frame,
                contentDescription = "Special Cup Unlock Ceremony",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (useFallbackCanvas) {
            DesktopCeremonyPrismHorizonCanvas(
                playbackPositionMs = effectivePosMs,
                durationMs = videoDurationMs.coerceAtLeast(1L).toInt(),
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Pure black 1s fade-in / fade-out veil
        if (blackVeilAlpha.value > 0.001f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = blackVeilAlpha.value.coerceIn(0f, 1f))),
            )
        }

        // Subtle Esc exit hint for preview or early exit
        val strings = com.mylittleblover.mkwplayer.desktop.i18n.LocalDesktopStrings.current
        if (isPreviewOnly) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 28.dp),
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.55f),
            ) {
                Text(
                    text = strings.desktop(
                        "ceremony_preview_hint",
                        if (videoFile != null && !useFallbackCanvas) videoFile.name else "Prism Horizon",
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        }
    }
}

fun resolveCeremonyVideoFile(packDirectory: File?): File? {
    packDirectory ?: return null
    val artDir = File(packDirectory, "artwork")
    if (!artDir.isDirectory) return null
    val candidates = listOf(
        "rainbow_appears.webm",
        "rainbow_appears.mp4",
        "rainbow_appears.mkv",
        "ceremony_rainbow.webm",
        "ceremony_rainbow.mp4",
    )
    return candidates.map { File(artDir, it) }.firstOrNull { it.isFile && it.length() > 1024L }
}

@Composable
fun DesktopCeremonyPrismHorizonCanvas(
    playbackPositionMs: Long,
    durationMs: Int,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "desktop-ceremony-prism")
    val continuousPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "ceremony-orbit",
    )
    val trackProgress = (playbackPositionMs.toFloat() / durationMs.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val phase = ((continuousPhase + trackProgress * 2.5f) * 2.0 * PI).toFloat()

    val bands = remember {
        listOf(
            Color(0xFFFF3B5C),
            Color(0xFFFF8A1F),
            Color(0xFFFFD83B),
            Color(0xFF39D98A),
            Color(0xFF28B5F4),
            Color(0xFF6366F1),
            Color(0xFFD946EF),
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF030511),
                    Color(0xFF0A102E),
                    Color(0xFF161347),
                    Color(0xFF060818),
                ),
            ),
        )
        val horizonX = size.width * 0.5f + cos(phase * 0.5).toFloat() * size.width * 0.04f
        val horizonY = size.height * 0.44f
        val glowRadius = size.maxDimension * 0.65f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55A78BFA), Color(0x2838BDF8), Color.Transparent),
                center = Offset(horizonX, horizonY),
                radius = glowRadius,
            ),
            radius = glowRadius,
            center = Offset(horizonX, horizonY),
        )
        for (i in 0 until 48) {
            val seed = (i * 7919) % 997
            val sx = ((seed / 997f) + continuousPhase * (0.04f + (i % 5) * 0.015f)) % 1f * size.width
            val sy = ((seed * 31 % 617) / 617f) * size.height * 0.85f
            val twinkle = 0.25f + 0.65f * abs(sin((phase * 1.5f + i * 0.7f).toDouble())).toFloat()
            drawCircle(
                color = Color.White.copy(alpha = twinkle),
                radius = (1.5f + (i % 3) * 1.1f) * density,
                center = Offset(sx, sy),
            )
        }
        val bandHalf = size.width * 0.14f
        bands.forEachIndexed { idx, color ->
            val offsetNorm = (idx - 3) / 3.5f
            val sway = sin((phase + idx * 0.22f).toDouble()).toFloat() * size.width * 0.06f
            val startX = horizonX + offsetNorm * size.width * 0.025f
            val endX = size.width * 0.5f + offsetNorm * bandHalf * 2.2f + sway
            val ctrlX = (startX + endX) * 0.5f - sway * 0.7f
            val ctrlY = size.height * 0.68f
            val path = Path().apply {
                moveTo(startX, horizonY)
                quadraticTo(ctrlX, ctrlY, endX, size.height * 1.05f)
            }
            drawPath(
                path = path,
                color = color.copy(alpha = 0.72f),
                style = Stroke(width = (10f + idx * 0.6f) * density, cap = StrokeCap.Round),
            )
        }
    }
}
