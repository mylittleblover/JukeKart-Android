package com.mylittleblover.mkwplayer.desktop.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mylittleblover.mkwplayer.desktop.art.DesktopArtworkCache
import com.mylittleblover.mkwplayer.desktop.art.DesktopMapArtwork
import com.mylittleblover.mkwplayer.desktop.art.rememberPackArtwork
import com.mylittleblover.mkwplayer.desktop.art.rememberVectorDrawable
import com.mylittleblover.mkwplayer.desktop.i18n.LocalDesktopStrings
import com.mylittleblover.mkwplayer.desktop.i18n.dstr
import com.mylittleblover.mkwplayer.desktop.i18n.str
import com.mylittleblover.mkwplayer.desktop.player.DesktopPlayerController
import com.mylittleblover.mkwplayer.desktop.ui.kit.AppMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadge
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadgeTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwButtonSize
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwCard
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDialog
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDivider
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwFloatingPanel
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwGhostButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButtonTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwInsetBox
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwMotion.directionalStep
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwOptionRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwPrimaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSecondaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSegmentedBar
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSelectionOption
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSelectorRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSurfaceTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSwitch
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwTextField
import com.mylittleblover.mkwplayer.desktop.ui.kit.rememberReducedMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.roadRuleModeLabel
import com.mylittleblover.mkwplayer.desktop.ui.kit.routeSuiteModeLabel
import com.mylittleblover.mkwplayer.library.MapAnchors
import com.mylittleblover.mkwplayer.routes.CustomRouteEdgeConfig
import com.mylittleblover.mkwplayer.routes.OfficialRoute
import com.mylittleblover.mkwplayer.routes.OfficialRouteKind
import com.mylittleblover.mkwplayer.routes.RoadJukeboxCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.atan2
import kotlin.math.min
import kotlin.math.roundToInt

private enum class MapWorkbenchTab {
    BUILDER,
    OFFICIAL,
    SAVED,
}

/** Exact port of Android `MapCamera` (resolution-independent camera coordinates). */
private data class DesktopMapCamera(
    val zoom: Float = 1f,
    val centerU: Float = 0.5f,
    val centerV: Float = 0.5f,
)

/**
 * Exact 1:1 port of Android `MapTransform`:
 * the world map bitmap, highlight masks, tiled highway road sprites, and naked diorama icons
 * all share this exact single projection transform — guaranteeing 0.0px drift at every zoom.
 */
private class DesktopMapTransform private constructor(
    val viewportWidth: Float,
    val viewportHeight: Float,
    val imageAspect: Float,
    val camera: DesktopMapCamera,
    val drawnWidth: Float,
    val drawnHeight: Float,
    val left: Float,
    val top: Float,
    val fitPadding: Float,
) {
    fun withCamera(next: DesktopMapCamera): DesktopMapTransform =
        create(viewportWidth, viewportHeight, imageAspect, next, fitPadding)
    fun sourcePixelsToScreen(pixels: Float, sourceCanvasWidth: Float): Float =
        if (pixels.isFinite() && pixels > 0f && sourceCanvasWidth.isFinite() && sourceCanvasWidth > 0f) {
            pixels * drawnWidth / sourceCanvasWidth
        } else 0f

    fun project(u: Float, v: Float): Offset = Offset(left + u * drawnWidth, top + v * drawnHeight)

    fun inverse(screen: Offset): Offset = if (drawnWidth > 0f && drawnHeight > 0f) {
        Offset((screen.x - left) / drawnWidth, (screen.y - top) / drawnHeight)
    } else Offset(0.5f, 0.5f)

    fun gesture(centroid: Offset, pan: Offset, zoomFactor: Float): DesktopMapCamera {
        if (drawnWidth <= 0f || drawnHeight <= 0f) return camera
        val origin = Offset(
            centroid.x.takeIf(Float::isFinite) ?: (viewportWidth / 2f),
            centroid.y.takeIf(Float::isFinite) ?: (viewportHeight / 2f),
        )
        val anchor = inverse(origin)
        val factor = zoomFactor.takeIf { it.isFinite() && it > 0f } ?: 1f
        val zoom = (camera.zoom * factor).coerceIn(MIN_ZOOM, MAX_ZOOM)
        val width = drawnWidth * zoom / camera.zoom
        val height = drawnHeight * zoom / camera.zoom
        val next = DesktopMapCamera(
            zoom = zoom,
            centerU = anchor.x - (origin.x + (pan.x.takeIf(Float::isFinite) ?: 0f) - viewportWidth / 2f) / width,
            centerV = anchor.y - (origin.y + (pan.y.takeIf(Float::isFinite) ?: 0f) - viewportHeight / 2f) / height,
        )
        return create(viewportWidth, viewportHeight, imageAspect, next, fitPadding).camera
    }

    fun fitTo(points: List<Offset>, padding: Float, maxZoom: Float = 2.6f, scaleMultiplier: Float = 0.88f): DesktopMapCamera {
        val valid = points.filter { it.x.isFinite() && it.y.isFinite() && it.x in 0f..1f && it.y in 0f..1f }
        if (valid.isEmpty() || drawnWidth <= 0f || drawnHeight <= 0f) return camera
        val minU = valid.minOf { it.x }
        val maxU = valid.maxOf { it.x }
        val minV = valid.minOf { it.y }
        val maxV = valid.maxOf { it.y }
        val inset = padding.coerceAtLeast(0f)
        val width = (viewportWidth - 2f * inset).coerceAtLeast(1f)
        val height = (viewportHeight - 2f * inset).coerceAtLeast(1f)
        val horizontal = if (maxU > minU) width / ((maxU - minU) * drawnWidth / camera.zoom) else Float.POSITIVE_INFINITY
        val vertical = if (maxV > minV) height / ((maxV - minV) * drawnHeight / camera.zoom) else Float.POSITIVE_INFINITY
        val zoom = (min(horizontal, vertical).takeIf(Float::isFinite)?.let { it * scaleMultiplier } ?: 2.0f)
            .coerceIn(MIN_ZOOM, maxZoom.coerceIn(MIN_ZOOM, MAX_ZOOM))
        return create(
            viewportWidth,
            viewportHeight,
            imageAspect,
            DesktopMapCamera(zoom, (minU + maxU) / 2f, (minV + maxV) / 2f),
            fitPadding,
        ).camera
    }

    companion object {
        const val MIN_ZOOM = 1f
        const val MAX_ZOOM = 6f

        fun create(
            viewportWidth: Float,
            viewportHeight: Float,
            imageAspect: Float,
            camera: DesktopMapCamera,
            fitPadding: Float = 0f,
        ): DesktopMapTransform {
            val width = viewportWidth.takeIf(Float::isFinite)?.coerceAtLeast(0f) ?: 0f
            val height = viewportHeight.takeIf(Float::isFinite)?.coerceAtLeast(0f) ?: 0f
            val padding = fitPadding.takeIf(Float::isFinite)?.coerceIn(0f, min(width, height) / 2f) ?: 0f
            val innerWidth = width - 2f * padding
            val innerHeight = height - 2f * padding
            val zoom = camera.zoom.takeIf(Float::isFinite)?.coerceIn(MIN_ZOOM, MAX_ZOOM) ?: 1f
            val validImage = imageAspect.isFinite() && imageAspect > 0f && innerWidth > 0f && innerHeight > 0f
            val fittedWidth = if (!validImage) 0f else min(innerWidth, innerHeight * imageAspect)
            val fittedHeight = if (!validImage) 0f else fittedWidth / imageAspect
            val drawnWidth = fittedWidth * zoom
            val drawnHeight = fittedHeight * zoom
            val corrected = DesktopMapCamera(
                zoom = zoom,
                centerU = if (drawnWidth > 0f) camera.centerU.coerceIn(0f, 1f) else 0.5f,
                centerV = if (drawnHeight > 0f) camera.centerV.coerceIn(0f, 1f) else 0.5f,
            )
            return DesktopMapTransform(
                viewportWidth = width,
                viewportHeight = height,
                imageAspect = imageAspect,
                camera = corrected,
                drawnWidth = drawnWidth,
                drawnHeight = drawnHeight,
                left = width / 2f - corrected.centerU * drawnWidth,
                top = height / 2f - corrected.centerV * drawnHeight,
                fitPadding = padding,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun DesktopWorldMapScreen(
    controller: DesktopPlayerController,
    onOpenCourseConsole: (String) -> Unit,
) {
    val strings = LocalDesktopStrings.current
    val packDir by controller.activePackDir.collectAsState()
    val customRoutes by controller.customRoutes.collectAsState()
    val jukeboxCatalog by controller.jukeboxCatalog.collectAsState()
    val reduceMotion = rememberReducedMotion()

    val mapAnchors = controller.mapAnchors
    val connections = controller.stageConnections
    val officialRoutes = controller.officialRoutes
    val specialUnlocked = controller.isSpecialCupEffectivelyUnlocked

    val visibleAnchors = remember(mapAnchors, specialUnlocked) {
        mapAnchors?.stages.orEmpty().filter { stage ->
            specialUnlocked || !stage.code.startsWith("Rainbow", ignoreCase = true)
        }
    }
    val sourceCanvasWidth = (mapAnchors?.canvasWidth ?: 2857).toFloat()

    val initialOfficialRoute = remember(officialRoutes) {
        val prop = System.getProperty("jukekart.mapOfficialRoute")?.trim().orEmpty()
        if (prop.isNotEmpty()) officialRoutes?.routes?.firstOrNull { it.id.equals(prop, ignoreCase = true) } else null
    }
    var workbenchTab by remember {
        mutableStateOf(if (initialOfficialRoute != null) MapWorkbenchTab.OFFICIAL else MapWorkbenchTab.BUILDER)
    }
    var draftStops by remember { mutableStateOf<List<String>>(emptyList()) }
    var draftEdgeConfigs by remember { mutableStateOf<Map<Int, CustomRouteEdgeConfig>>(emptyMap()) }
    var selectedOfficialRoute by remember { mutableStateOf<OfficialRoute?>(initialOfficialRoute) }
    var inspectedStage by remember { mutableStateOf<String?>(null) }

    var roadRuleMode by remember { mutableStateOf(RoadJukeboxCatalog.RoadMusicRuleMode.AUTO) }
    var routeSuiteMode by remember { mutableStateOf(RoadJukeboxCatalog.RouteSuiteMode.GAME_SUITE) }
    var pureFreeRoam by remember { mutableStateOf(false) }
    var loopWholeRoute by remember { mutableStateOf(false) }

    var showSaveDialog by remember { mutableStateOf(false) }
    var routeNameDraft by remember { mutableStateOf("") }
    var editingEdgeIndex by remember { mutableStateOf<Int?>(null) }

    // Resolution-independent Android MapCamera state with zero-latency live transform ref
    var camera by remember { mutableStateOf(DesktopMapCamera()) }
    var isDragging by remember { mutableStateOf(false) }
    var animateCamera by remember { mutableStateOf(false) }
    val liveTransformRef = remember { arrayOfNulls<DesktopMapTransform>(1) }

    fun setCameraImmediate(next: DesktopMapCamera) {
        animateCamera = false
        camera = next
        liveTransformRef[0] = liveTransformRef[0]?.withCamera(next)
    }

    fun setCameraAnimated(next: DesktopMapCamera) {
        animateCamera = !reduceMotion
        camera = next
        liveTransformRef[0] = liveTransformRef[0]?.withCamera(next)
    }

    // Async load feathered world_map + Nintendo shader road sprites + official spotlight highlight mask
    val worldMapBitmap by produceState<ImageBitmap?>(null, packDir, mapAnchors, connections) {
        value = withContext(Dispatchers.IO) {
            DesktopMapArtwork.loadWorldMap(packDir, mapAnchors, connections)
        }
    }
    val routeSprites by produceState<DesktopMapArtwork.RouteSprites?>(null, packDir) {
        value = withContext(Dispatchers.IO) { DesktopMapArtwork.loadRouteSprites(packDir) }
    }

    val isBuilderMode = workbenchTab == MapWorkbenchTab.BUILDER
    val activeOfficialRoute = if (workbenchTab == MapWorkbenchTab.OFFICIAL) selectedOfficialRoute else null
    val draftPairs: List<Pair<String, String>> = remember(draftStops, isBuilderMode) {
        if (!isBuilderMode || draftStops.size < 2) emptyList() else draftStops.zipWithNext()
    }
    val lastDraftStop = if (isBuilderMode) draftStops.lastOrNull() else null
    val legalNextFromLast: List<String> = remember(lastDraftStop, connections, specialUnlocked) {
        if (lastDraftStop == null || connections == null) emptyList()
        else connections.neighbours(lastDraftStop)
            .map { it.removeSuffix("_00") }
            .filter { specialUnlocked || !it.equals("Rainbow", ignoreCase = true) }
    }
    val legalNextSet = remember(legalNextFromLast) { legalNextFromLast.toSet() }

    // Official Route Highlight Mask dual-layer crossfade (exact Android OfficialMapScreen parity!)
    val highlightRouteId = activeOfficialRoute?.id
    val loadedMask by produceState<Pair<String, ImageBitmap>?>(null, packDir, highlightRouteId) {
        value = if (highlightRouteId != null) {
            withContext(Dispatchers.IO) {
                DesktopMapArtwork.loadHighlightMask(packDir, highlightRouteId)?.let { highlightRouteId to it }
            }
        } else null
    }
    var currentMask by remember { mutableStateOf<Pair<String, ImageBitmap>?>(null) }
    var outgoingMask by remember { mutableStateOf<Pair<String, ImageBitmap>?>(null) }
    val currentMaskAlpha = remember { Animatable(0f) }
    val outgoingMaskAlpha = remember { Animatable(0f) }
    LaunchedEffect(highlightRouteId, loadedMask, reduceMotion) {
        val fadeDuration = if (reduceMotion) 0 else 360
        if (highlightRouteId == null || loadedMask == null) {
            outgoingMask?.let {
                launch {
                    outgoingMaskAlpha.animateTo(0f, tween(fadeDuration, easing = FastOutSlowInEasing))
                    outgoingMask = null
                }
            }
            if (currentMask != null) {
                currentMaskAlpha.animateTo(0f, tween(if (reduceMotion) 0 else 280, easing = FastOutSlowInEasing))
                currentMask = null
            }
        } else if (loadedMask?.first == highlightRouteId && currentMask?.first != highlightRouteId) {
            val prev = currentMask
            val prevAlpha = currentMaskAlpha.value
            if (prev != null && prevAlpha > 0.01f && !reduceMotion) {
                outgoingMask = prev
                outgoingMaskAlpha.snapTo(prevAlpha)
                launch {
                    outgoingMaskAlpha.animateTo(0f, tween(fadeDuration, easing = FastOutSlowInEasing))
                    outgoingMask = null
                }
            } else {
                outgoingMask = null
                outgoingMaskAlpha.snapTo(0f)
            }
            currentMask = loadedMask
            currentMaskAlpha.snapTo(0f)
            currentMaskAlpha.animateTo(1f, tween(fadeDuration, easing = FastOutSlowInEasing))
        }
    }

    // Sequential reveal for official routes
    var renderedRoute by remember { mutableStateOf<OfficialRoute?>(activeOfficialRoute) }
    val routeReveal = remember { Animatable(if (activeOfficialRoute != null) 1f else 0f) }
    LaunchedEffect(activeOfficialRoute?.id, reduceMotion) {
        if (activeOfficialRoute != null) {
            if (renderedRoute != null && renderedRoute?.id != activeOfficialRoute.id && routeReveal.value > 0.01f && !reduceMotion) {
                routeReveal.animateTo(0f, tween(150, easing = AppMotion.easeOut))
            }
            renderedRoute = activeOfficialRoute
            if (reduceMotion) {
                routeReveal.snapTo(1f)
            } else {
                routeReveal.snapTo(0f)
                val dur = ((activeOfficialRoute.stops.size - 1).coerceAtLeast(1) * 140).coerceIn(360, 920)
                routeReveal.animateTo(1f, tween(dur, easing = FastOutSlowInEasing))
            }
        } else if (renderedRoute != null) {
            if (!reduceMotion && routeReveal.value > 0.01f) {
                routeReveal.animateTo(0f, tween(220, easing = AppMotion.easeOut))
            } else {
                routeReveal.snapTo(0f)
            }
            renderedRoute = null
        }
    }

    // Radial growth strictly for reachable outgoing roads of active draft tail stop
    val neighbourReveal = remember { Animatable(0f) }
    LaunchedEffect(lastDraftStop, legalNextFromLast, reduceMotion) {
        if (lastDraftStop != null && legalNextFromLast.isNotEmpty()) {
            if (reduceMotion) {
                neighbourReveal.snapTo(1f)
            } else {
                neighbourReveal.snapTo(0f)
                neighbourReveal.animateTo(1f, tween(260, easing = MkwMotion.EaseOut))
            }
        } else {
            neighbourReveal.snapTo(0f)
        }
    }

    // Progressive growth for newly appended custom draft leg
    val draftLastReveal = remember { Animatable(1f) }
    var prevDraftCount by remember { mutableIntStateOf(draftPairs.size) }
    LaunchedEffect(draftPairs.size, reduceMotion) {
        if (draftPairs.size > prevDraftCount && draftPairs.isNotEmpty() && !reduceMotion) {
            draftLastReveal.snapTo(0f)
            draftLastReveal.animateTo(1f, tween(260, easing = AppMotion.easeOut))
        } else {
            draftLastReveal.snapTo(1f)
        }
        prevDraftCount = draftPairs.size
    }

    fun onPinClicked(cleanCode: String) {
        inspectedStage = cleanCode
        if (!isBuilderMode) return
        if (draftStops.isEmpty()) {
            draftStops = listOf(cleanCode)
        } else if (cleanCode in legalNextSet) {
            draftStops = draftStops + cleanCode
        } else if (draftStops.size == 1 && draftStops.first() == cleanCode) {
            draftStops = emptyList()
        }
    }

    val zoomAnim = remember { Animatable(camera.zoom) }
    val centerUAnim = remember { Animatable(camera.centerU) }
    val centerVAnim = remember { Animatable(camera.centerV) }
    LaunchedEffect(camera, animateCamera, reduceMotion) {
        if (!animateCamera || reduceMotion) {
            zoomAnim.snapTo(camera.zoom)
            centerUAnim.snapTo(camera.centerU)
            centerVAnim.snapTo(camera.centerV)
        } else {
            val spec = spring<Float>(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow)
            launch { zoomAnim.animateTo(camera.zoom, spec) }
            launch { centerUAnim.animateTo(camera.centerU, spec) }
            launch { centerVAnim.animateTo(camera.centerV, spec) }
        }
    }
    val useDirectCamera = isDragging || !animateCamera || reduceMotion
    val renderZoom = if (useDirectCamera) camera.zoom else zoomAnim.value
    val renderCenterU = if (useDirectCamera) camera.centerU else centerUAnim.value
    val renderCenterV = if (useDirectCamera) camera.centerV else centerVAnim.value

    val activeFocusCode = if (isBuilderMode) (lastDraftStop ?: inspectedStage) else inspectedStage
    val infiniteTransition = rememberInfiniteTransition(label = "pin-halo")
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "pin-pulse",
    )

    val selectedRouteStages = remember(activeOfficialRoute?.id) {
        activeOfficialRoute?.stops?.mapTo(linkedSetOf()) { it.stageCode.removeSuffix("_00") }.orEmpty()
    }
    val draftStageSet = remember(draftStops, isBuilderMode) {
        if (isBuilderMode) draftStops.toSet() else emptySet()
    }
    val highlightedStages = remember(isBuilderMode, selectedRouteStages, inspectedStage, draftStageSet, legalNextSet) {
        buildSet {
            if (!isBuilderMode) {
                addAll(selectedRouteStages)
                inspectedStage?.let { add(it) }
            } else {
                addAll(draftStageSet)
                addAll(legalNextSet)
                if (draftStageSet.isEmpty()) inspectedStage?.let { add(it) }
            }
        }
    }
    val spotlightActive = loadedMask == null && highlightedStages.isNotEmpty()
    val spotlightAlpha by animateFloatAsState(
        targetValue = if (spotlightActive) 1f else 0f,
        animationSpec = tween(if (reduceMotion) 0 else 280, easing = FastOutSlowInEasing),
        label = "map-spotlight",
    )

    val officialOccurrences = remember(activeOfficialRoute?.id) {
        activeOfficialRoute?.stops?.groupBy { it.stageCode.removeSuffix("_00") }.orEmpty()
    }
    val draftOccurrences = remember(draftStops, isBuilderMode) {
        if (!isBuilderMode) emptyMap()
        else draftStops.withIndex().groupBy({ it.value }, { it.index + 1 })
    }

    Row(modifier = Modifier.fillMaxSize()) {
        // ── Left Authentic Android 1:1 World Map Canvas (Naked Transparent Dioramas!) ──
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF214E6B), Color(0xFF14354C)),
                    ),
                )
                .clipToBounds()
                .pointerHoverIcon(
                    PointerIcon(
                        java.awt.Cursor.getPredefinedCursor(
                            if (isDragging) java.awt.Cursor.MOVE_CURSOR else java.awt.Cursor.HAND_CURSOR,
                        ),
                    ),
                )
                .onPointerEvent(PointerEventType.Scroll) { evt ->
                    val change = evt.changes.firstOrNull() ?: return@onPointerEvent
                    val delta = change.scrollDelta.y
                    val tr = liveTransformRef[0] ?: return@onPointerEvent
                    if (delta != 0f) {
                        change.consume()
                        val factor = if (delta < 0f) 1.18f else (1f / 1.18f)
                        setCameraImmediate(tr.gesture(change.position, Offset.Zero, factor))
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = { tapOffset ->
                            val tr = liveTransformRef[0] ?: return@detectTapGestures
                            val next = if (tr.camera.zoom >= 2.1f) {
                                DesktopMapCamera()
                            } else {
                                val targetZoom = (tr.camera.zoom * 2.1f).coerceIn(1.9f, DesktopMapTransform.MAX_ZOOM)
                                tr.gesture(tapOffset, Offset.Zero, targetZoom / tr.camera.zoom)
                            }
                            setCameraAnimated(next)
                        },
                    )
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            // Catch any in-flight programmatic animation cleanly at its exact live position!
                            val caught = if (animateCamera) {
                                DesktopMapCamera(zoomAnim.value, centerUAnim.value, centerVAnim.value)
                            } else {
                                camera
                            }
                            isDragging = true
                            setCameraImmediate(caught)
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val tr = liveTransformRef[0] ?: return@detectDragGestures
                            val next = tr.gesture(change.position, dragAmount, 1f)
                            camera = next
                            liveTransformRef[0] = tr.withCamera(next)
                        },
                    )
                },
        ) {
            val density = LocalDensity.current
            val fitPaddingPx = with(density) { 18.dp.toPx() }
            val image = worldMapBitmap
            val imageAspect = if (image != null && image.height > 0) {
                image.width.toFloat() / image.height.toFloat()
            } else {
                2857f / 2400f
            }

            val transform = DesktopMapTransform.create(
                viewportWidth = constraints.maxWidth.toFloat(),
                viewportHeight = constraints.maxHeight.toFloat(),
                imageAspect = imageAspect,
                camera = DesktopMapCamera(renderZoom, renderCenterU, renderCenterV),
                fitPadding = fitPaddingPx,
            )
            liveTransformRef[0] = DesktopMapTransform.create(
                viewportWidth = constraints.maxWidth.toFloat(),
                viewportHeight = constraints.maxHeight.toFloat(),
                imageAspect = imageAspect,
                camera = camera,
                fitPadding = fitPaddingPx,
            )

            val accent = MkwKitTokens.Palette.crimson
            val connectionAccent = Color(0xFF42C8F5).copy(alpha = 0.85f)

            // 1. Unified Canvas: World Map Bitmap + Official Highlight Masks + Spotlight Veil + Tiled Highway Sprites + Pulse Halo
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (image != null && transform.drawnWidth > 0f && transform.drawnHeight > 0f) {
                    withTransform({
                        translate(transform.left, transform.top)
                        scale(
                            transform.drawnWidth / image.width.toFloat(),
                            transform.drawnHeight / image.height.toFloat(),
                            pivot = Offset.Zero,
                        )
                    }) {
                        drawImage(image, filterQuality = FilterQuality.High)
                    }

                    // Official route spotlight mask (exact Android map_light_gpXX / svXX DstOut cutout!)
                    val outBmp = outgoingMask?.second
                    val outAlpha = if (outBmp != null) outgoingMaskAlpha.value else 0f
                    val curBmp = currentMask?.second
                    val curAlpha = if (curBmp != null) currentMaskAlpha.value else 0f
                    val combinedAlpha = (outAlpha + curAlpha).coerceIn(0f, 1f)
                    if (combinedAlpha > 0.01f) {
                        val layerPaint = Paint().apply { alpha = combinedAlpha }
                        drawContext.canvas.saveLayer(Rect(Offset.Zero, size), layerPaint)
                        drawRect(Color(0x91060C1A))
                        if (outBmp != null && outAlpha > 0.01f) {
                            val norm = (outAlpha / combinedAlpha).coerceIn(0f, 1f)
                            withTransform({
                                translate(transform.left, transform.top)
                                scale(transform.drawnWidth / outBmp.width, transform.drawnHeight / outBmp.height, pivot = Offset.Zero)
                            }) {
                                drawImage(outBmp, alpha = norm, blendMode = BlendMode.DstOut, filterQuality = FilterQuality.High)
                            }
                        }
                        if (curBmp != null && curAlpha > 0.01f) {
                            val norm = (curAlpha / combinedAlpha).coerceIn(0f, 1f)
                            withTransform({
                                translate(transform.left, transform.top)
                                scale(transform.drawnWidth / curBmp.width, transform.drawnHeight / curBmp.height, pivot = Offset.Zero)
                            }) {
                                drawImage(curBmp, alpha = norm, blendMode = BlendMode.DstOut, filterQuality = FilterQuality.High)
                            }
                        }
                        drawContext.canvas.restore()
                    }

                    // Dynamic radial spotlight cutout when inspecting a stage or editing a custom route
                    if (spotlightAlpha > 0.01f && highlightedStages.isNotEmpty()) {
                        val layerPaint = Paint().apply { alpha = spotlightAlpha }
                        drawContext.canvas.saveLayer(Rect(Offset.Zero, size), layerPaint)
                        drawRect(Color(0x66060C1A))
                        for (code in highlightedStages) {
                            val pin = visibleAnchors.firstOrNull { it.code.removeSuffix("_00") == code } ?: continue
                            val center = transform.project(pin.u, pin.v)
                            val isFocus = code == activeFocusCode
                            val spotRadius = transform.sourcePixelsToScreen(
                                pin.artSize * if (isFocus) 1.55f else 1.05f,
                                sourceCanvasWidth,
                            ).coerceAtLeast(36f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0f to Color.White,
                                    0.55f to Color.White.copy(alpha = 0.78f),
                                    1f to Color.Transparent,
                                    center = center,
                                    radius = spotRadius,
                                ),
                                radius = spotRadius,
                                center = center,
                                blendMode = BlendMode.DstOut,
                            )
                        }
                        drawContext.canvas.restore()
                    }
                }

                // Official Route Highway Sprites (Gold wavy highway + glowing chevron arrows!)
                val officialLegs = renderedRoute?.stops?.zipWithNext().orEmpty()
                val officialCount = officialLegs.size.coerceAtLeast(1)
                for ((legIdx, pair) in officialLegs.withIndex()) {
                    val (from, to) = pair
                    val a = visibleAnchors.firstOrNull { it.code.removeSuffix("_00") == from.stageCode.removeSuffix("_00") } ?: continue
                    val b = visibleAnchors.firstOrNull { it.code.removeSuffix("_00") == to.stageCode.removeSuffix("_00") } ?: continue
                    val legProg = ((routeReveal.value * officialCount - legIdx) * 1.15f).coerceIn(0f, 1f)
                    if (legProg > 0.01f) {
                        drawRouteConnection(
                            start = transform.project(a.u, a.v),
                            end = transform.project(b.u, b.v),
                            startRadius = transform.sourcePixelsToScreen(a.artSize * 0.38f, sourceCanvasWidth),
                            endRadius = transform.sourcePixelsToScreen(b.artSize * 0.38f, sourceCanvasWidth),
                            roadSprite = routeSprites?.officialRoad,
                            arrowSprite = routeSprites?.arrowGlow,
                            roadThickness = transform.sourcePixelsToScreen(42f, sourceCanvasWidth),
                            arrowSize = transform.sourcePixelsToScreen(48f, sourceCanvasWidth),
                            arrowFraction = 0.56f,
                            progress = legProg,
                            fallbackColor = accent,
                            fallbackStroke = transform.sourcePixelsToScreen(8f, sourceCanvasWidth),
                            fallbackArrowSize = transform.sourcePixelsToScreen(28f, sourceCanvasWidth),
                        )
                    }
                }

                // Reachable Outgoing Connections ONLY for active draft stop in Builder mode (Cyan straight road!)
                if (lastDraftStop != null && legalNextFromLast.isNotEmpty() && neighbourReveal.value > 0.01f) {
                    val origin = visibleAnchors.firstOrNull { it.code.removeSuffix("_00") == lastDraftStop }
                    if (origin != null) {
                        val start = transform.project(origin.u, origin.v)
                        val startR = transform.sourcePixelsToScreen(origin.artSize * 0.38f, sourceCanvasWidth)
                        for ((nIdx, target) in legalNextFromLast.withIndex()) {
                            val pin = visibleAnchors.firstOrNull { it.code.removeSuffix("_00") == target } ?: continue
                            val stagger = (nIdx * 0.05f).coerceAtMost(0.24f)
                            val prog = ((neighbourReveal.value * (1f + stagger)) - stagger).coerceIn(0f, 1f)
                            if (prog > 0.01f) {
                                drawRouteConnection(
                                    start = start,
                                    end = transform.project(pin.u, pin.v),
                                    startRadius = startR,
                                    endRadius = transform.sourcePixelsToScreen(pin.artSize * 0.38f, sourceCanvasWidth),
                                    roadSprite = routeSprites?.neighbourRoad,
                                    arrowSprite = routeSprites?.arrowSharp,
                                    roadThickness = transform.sourcePixelsToScreen(30f, sourceCanvasWidth),
                                    arrowSize = transform.sourcePixelsToScreen(36f, sourceCanvasWidth),
                                    arrowFraction = 0.62f,
                                    alpha = 0.92f,
                                    progress = prog,
                                    fallbackColor = connectionAccent,
                                    fallbackStroke = transform.sourcePixelsToScreen(5f, sourceCanvasWidth),
                                )
                            }
                        }
                    }
                }

                // Custom Draft Highway (Rose wavy highway + glowing chevron arrows!)
                for ((edgeIdx, pair) in draftPairs.withIndex()) {
                    val (from, to) = pair
                    val a = visibleAnchors.firstOrNull { it.code.removeSuffix("_00") == from } ?: continue
                    val b = visibleAnchors.firstOrNull { it.code.removeSuffix("_00") == to } ?: continue
                    val prog = if (edgeIdx == draftPairs.lastIndex) draftLastReveal.value else 1f
                    if (prog > 0.01f) {
                        drawRouteConnection(
                            start = transform.project(a.u, a.v),
                            end = transform.project(b.u, b.v),
                            startRadius = transform.sourcePixelsToScreen(a.artSize * 0.38f, sourceCanvasWidth),
                            endRadius = transform.sourcePixelsToScreen(b.artSize * 0.38f, sourceCanvasWidth),
                            roadSprite = routeSprites?.draftRoad,
                            arrowSprite = routeSprites?.arrowGlow,
                            roadThickness = transform.sourcePixelsToScreen(44f, sourceCanvasWidth),
                            arrowSize = transform.sourcePixelsToScreen(46f, sourceCanvasWidth),
                            arrowFraction = 0.55f,
                            progress = prog,
                            fallbackColor = accent,
                            fallbackStroke = transform.sourcePixelsToScreen(9f, sourceCanvasWidth),
                        )
                    }
                }

                // Soft breathing halo ring around currently focused / active course pin
                if (activeFocusCode != null && !reduceMotion) {
                    val focusPin = visibleAnchors.firstOrNull { it.code.removeSuffix("_00") == activeFocusCode }
                    if (focusPin != null) {
                        val center = transform.project(focusPin.u, focusPin.v)
                        val baseR = transform.sourcePixelsToScreen(focusPin.artSize * 0.56f, sourceCanvasWidth).coerceAtLeast(14f)
                        drawCircle(
                            color = accent.copy(alpha = (1f - pulsePhase) * 0.42f),
                            radius = baseR * (1f + pulsePhase * 0.45f),
                            center = center,
                        )
                    }
                }
            }

            // 2. Naked Transparent Stage Diorama Icons (EXACT Android OfficialMapScreen 1:1 — ZERO WHITE CIRCLES!)
            for (pin in visibleAnchors) {
                val code = pin.code.removeSuffix("_00")
                val point = transform.project(pin.u, pin.v)
                val iconPixels = transform.sourcePixelsToScreen(pin.artSize, sourceCanvasWidth)
                if (iconPixels < 4f) continue
                val iconSize = with(density) { iconPixels.toDp() }
                if (point.x < -iconPixels || point.y < -iconPixels ||
                    point.x > transform.viewportWidth + iconPixels || point.y > transform.viewportHeight + iconPixels
                ) continue

                val isActive = code == activeFocusCode
                val isDimmed = highlightedStages.isNotEmpty() && code !in highlightedStages
                val visitNumbers: List<Int> = when {
                    isBuilderMode -> draftOccurrences[code].orEmpty()
                    activeOfficialRoute != null -> officialOccurrences[code]?.map { it.ordinal }.orEmpty()
                    else -> emptyList()
                }

                AndroidParityStageDioramaPin(
                    anchorCode = pin.code,
                    cleanCode = code,
                    label = strings.localizedName(code, code),
                    packDir = packDir,
                    iconPixels = iconPixels,
                    iconSize = iconSize,
                    centerPoint = point,
                    isActive = isActive,
                    isDimmed = isDimmed,
                    visitNumbers = visitNumbers,
                    reduceMotion = reduceMotion,
                    onClick = { onPinClicked(code) },
                )
            }

            // 3. Clickable Midpoint Road Music Badges on Draft Custom Legs (exact Android 26.dp badge!)
            if (draftPairs.isNotEmpty()) {
                val badgePx = with(density) { 26.dp.toPx() }
                for ((edgeIdx, edge) in draftPairs.withIndex()) {
                    val a = visibleAnchors.firstOrNull { it.code.removeSuffix("_00") == edge.first } ?: continue
                    val b = visibleAnchors.firstOrNull { it.code.removeSuffix("_00") == edge.second } ?: continue
                    val mid = transform.project((a.u + b.u) / 2f, (a.v + b.v) / 2f)
                    val cfg = draftEdgeConfigs[edgeIdx]
                    val musicOn = cfg?.musicEnabled ?: true
                    val vis = if (edgeIdx == draftPairs.lastIndex) {
                        ((draftLastReveal.value - 0.35f) / 0.65f).coerceIn(0f, 1f)
                    } else 1f
                    if (vis > 0.02f) {
                        Surface(
                            onClick = { editingEdgeIndex = edgeIdx },
                            shape = CircleShape,
                            color = if (musicOn) MkwKitTokens.Palette.rose else MkwKitTokens.Palette.card,
                            contentColor = if (musicOn) MkwKitTokens.Palette.crimsonDeep else MkwKitTokens.Palette.inkSecondary,
                            border = BorderStroke(MkwKitTokens.Stroke.hairline, MkwKitTokens.Palette.hairline),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .offset { IntOffset((mid.x - badgePx / 2f).roundToInt(), (mid.y - badgePx / 2f).roundToInt()) }
                                .graphicsLayer { scaleX = vis; scaleY = vis; alpha = vis }
                                .size(26.dp)
                                .zIndex(2f)
                                .pointerHoverIcon(PointerIcon.Hand),
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (musicOn) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                    contentDescription = str("route_pick_edge_track"),
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 4. Top-Left Authentic Android Floating Title Pill
            MkwFloatingPanel(
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                shape = MkwKitTokens.Shape.pill,
                shadowElevation = 3.dp,
                alpha = 0.96f,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = str("map_title"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MkwKitTokens.Palette.ink,
                        maxLines = 1,
                    )
                    Text(
                        text = str("map_subtitle", visibleAnchors.size),
                        style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                        color = MkwKitTokens.Palette.inkSecondary,
                        maxLines = 1,
                    )
                }
            }

            // 5. Top-Right Vertical Zoom & Reset Floating Pill (exact Android MapControl cluster!)
            MkwFloatingPanel(
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                shape = MkwKitTokens.Shape.pill,
                shadowElevation = 3.dp,
                alpha = 0.96f,
            ) {
                Column(
                    modifier = Modifier.padding(4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    MkwIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = str("map_zoom_in"),
                        enabled = camera.zoom < DesktopMapTransform.MAX_ZOOM,
                        visualSize = 34.dp,
                        iconSize = 19.dp,
                        onClick = {
                            val tr = liveTransformRef[0] ?: return@MkwIconButton
                            setCameraAnimated(tr.gesture(Offset(tr.viewportWidth / 2f, tr.viewportHeight / 2f), Offset.Zero, 1.3f))
                        },
                    )
                    MkwIconButton(
                        icon = Icons.Rounded.Remove,
                        contentDescription = str("map_zoom_out"),
                        enabled = camera.zoom > DesktopMapTransform.MIN_ZOOM,
                        visualSize = 34.dp,
                        iconSize = 19.dp,
                        onClick = {
                            val tr = liveTransformRef[0] ?: return@MkwIconButton
                            setCameraAnimated(tr.gesture(Offset(tr.viewportWidth / 2f, tr.viewportHeight / 2f), Offset.Zero, 1f / 1.3f))
                        },
                    )
                    MkwIconButton(
                        icon = Icons.Rounded.MyLocation,
                        contentDescription = str("map_reset"),
                        visualSize = 34.dp,
                        iconSize = 18.dp,
                        onClick = { setCameraAnimated(DesktopMapCamera()) },
                    )
                }
            }

            // 6. Bottom-Right Quick Stage Action Floating Card when a course pin is clicked
            inspectedStage?.let { clean ->
                MkwFloatingPanel(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
                    shadowElevation = 4.dp,
                    alpha = 0.97f,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column {
                            Text(
                                text = strings.localizedName(clean, clean),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MkwKitTokens.Palette.ink,
                            )
                            val count = connections?.neighbours(clean)?.size ?: 0
                            Text(
                                text = if (count > 0) str("route_legs_count", count) else str("map_course_sink"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MkwKitTokens.Palette.inkSecondary,
                            )
                        }
                        MkwSecondaryButton(
                            text = dstr("discover_interactive_cta"),
                            size = MkwButtonSize.Compact,
                            leadingIcon = Icons.Rounded.GraphicEq,
                            onClick = { onOpenCourseConsole(clean) },
                        )
                    }
                }
            }
        }

        Box(Modifier.fillMaxHeight().width(1.dp).background(MkwKitTokens.Palette.hairline))

        // ── Right Route Workbench Drawer (Builder / Official / Saved) ──
        Column(
            modifier = Modifier
                .width(332.dp)
                .fillMaxHeight()
                .background(MkwKitTokens.Palette.ground)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MkwSegmentedBar(
                items = MapWorkbenchTab.entries,
                selected = workbenchTab,
                labelOf = { tab ->
                    when (tab) {
                        MapWorkbenchTab.BUILDER -> strings.desktop("map_tab_builder")
                        MapWorkbenchTab.OFFICIAL -> strings.desktop("map_tab_official")
                        MapWorkbenchTab.SAVED -> strings.desktop("map_tab_saved")
                    }
                },
                onSelect = { tab ->
                    workbenchTab = tab
                    if (tab != MapWorkbenchTab.OFFICIAL) {
                        selectedOfficialRoute = null
                    }
                },
            )

            AnimatedContent(
                targetState = workbenchTab,
                transitionSpec = {
                    directionalStep(
                        forward = targetState.ordinal >= initialState.ordinal,
                        reducedMotion = reduceMotion,
                    )
                },
                label = "map-workbench-tab",
                modifier = Modifier.weight(1f),
            ) { tab ->
                when (tab) {
                    MapWorkbenchTab.BUILDER -> {
                        Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = str("map_edit_title"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MkwKitTokens.Palette.ink,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        MkwIconButton(
                                            icon = Icons.AutoMirrored.Rounded.Undo,
                                            contentDescription = str("map_edit_undo"),
                                            visualSize = 30.dp,
                                            iconSize = 17.dp,
                                            enabled = draftStops.isNotEmpty(),
                                            onClick = {
                                                draftStops = draftStops.dropLast(1)
                                                draftEdgeConfigs = draftEdgeConfigs - (draftStops.size - 1)
                                            },
                                        )
                                        MkwIconButton(
                                            icon = Icons.Rounded.Clear,
                                            contentDescription = str("map_edit_clear"),
                                            visualSize = 30.dp,
                                            iconSize = 17.dp,
                                            enabled = draftStops.isNotEmpty(),
                                            onClick = {
                                                draftStops = emptyList()
                                                draftEdgeConfigs = emptyMap()
                                                inspectedStage = null
                                            },
                                        )
                                    }
                                }

                                if (draftStops.isEmpty()) {
                                    Text(
                                        text = dstr("map_select_start_hint"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MkwKitTokens.Palette.inkSecondary,
                                    )
                                } else {
                                    draftStops.forEachIndexed { idx, code ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            MkwBadge(text = "${idx + 1}", tone = MkwBadgeTone.Crimson)
                                            Text(
                                                text = strings.localizedName(code, code),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MkwKitTokens.Palette.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        if (idx < draftStops.lastIndex) {
                                            val cfg = draftEdgeConfigs[idx]
                                            val roadStatus = when {
                                                cfg != null && !cfg.musicEnabled -> str("route_edge_music_muted")
                                                cfg?.selectedJukeboxKey != null -> str(
                                                    "route_edge_music_override",
                                                    controller.resolveRefTitle(cfg.selectedJukeboxKey!!),
                                                )
                                                else -> str("route_edge_music_auto")
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 18.dp, top = 2.dp, bottom = 2.dp)
                                                    .clip(MkwKitTokens.Shape.thumb)
                                                    .background(MkwKitTokens.Palette.ground)
                                                    .border(MkwKitTokens.Stroke.hairline, MkwKitTokens.Palette.hairline, MkwKitTokens.Shape.thumb)
                                                    .clickable { editingEdgeIndex = idx }
                                                    .pointerHoverIcon(PointerIcon.Hand)
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.MusicNote,
                                                    contentDescription = null,
                                                    tint = MkwKitTokens.Palette.crimson,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                                Text(
                                                    text = roadStatus,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MkwKitTokens.Palette.inkSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            MkwSelectorRow(
                                label = str("route_rule_mode_label"),
                                selectedLabel = roadRuleModeLabel(strings, roadRuleMode),
                                sheetTitle = str("route_rule_mode_label"),
                                compact = true,
                                options = RoadJukeboxCatalog.RoadMusicRuleMode.entries.map { mode ->
                                    MkwSelectionOption(
                                        value = mode,
                                        label = roadRuleModeLabel(strings, mode),
                                        selected = mode == roadRuleMode,
                                    )
                                },
                                selectedValue = roadRuleMode,
                                onSelect = { roadRuleMode = it },
                            )
                            MkwSelectorRow(
                                label = str("route_suite_mode_label"),
                                selectedLabel = routeSuiteModeLabel(strings, routeSuiteMode),
                                sheetTitle = str("route_suite_mode_label"),
                                compact = true,
                                options = RoadJukeboxCatalog.RouteSuiteMode.entries.map { mode ->
                                    MkwSelectionOption(
                                        value = mode,
                                        label = routeSuiteModeLabel(strings, mode),
                                        selected = mode == routeSuiteMode,
                                    )
                                },
                                selectedValue = routeSuiteMode,
                                onSelect = { routeSuiteMode = it },
                            )

                            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(str("route_pure_freeroam_title"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(str("route_pure_freeroam_desc"), style = MaterialTheme.typography.labelSmall, color = MkwKitTokens.Palette.inkSecondary)
                                    }
                                    MkwSwitch(checked = pureFreeRoam, onCheckedChange = { pureFreeRoam = it })
                                }
                                MkwDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(str("route_loop_whole"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(str("route_loop_whole_desc"), style = MaterialTheme.typography.labelSmall, color = MkwKitTokens.Palette.inkSecondary)
                                    }
                                    MkwSwitch(checked = loopWholeRoute, onCheckedChange = { loopWholeRoute = it })
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MkwPrimaryButton(
                                    text = str("route_play"),
                                    leadingIcon = Icons.Rounded.PlayArrow,
                                    enabled = draftStops.isNotEmpty(),
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        val edges = (0 until draftStops.lastIndex).map { i ->
                                            draftEdgeConfigs[i] ?: CustomRouteEdgeConfig(draftStops[i], draftStops[i + 1])
                                        }
                                        controller.playRouteStops(
                                            routeTitle = strings.get("route_default_name"),
                                            stops = draftStops,
                                            edgeConfigs = edges,
                                            loopWholeRoute = loopWholeRoute,
                                            roadRuleMode = roadRuleMode,
                                            routeSuiteMode = routeSuiteMode,
                                            pureFreeRoamConfig = RoadJukeboxCatalog.PureFreeRoamConfig(enabled = pureFreeRoam),
                                        )
                                    },
                                )
                                MkwSecondaryButton(
                                    text = str("map_edit_save_short"),
                                    leadingIcon = Icons.Rounded.Save,
                                    enabled = draftStops.size >= 2,
                                    onClick = {
                                        routeNameDraft = ""
                                        showSaveDialog = true
                                    },
                                )
                            }
                        }
                    }

                    MapWorkbenchTab.OFFICIAL -> {
                        val routes = remember(officialRoutes, specialUnlocked) {
                            officialRoutes?.routes.orEmpty().filter { specialUnlocked || !it.requiresSpecialUnlock }
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(routes, key = { it.id }) { route ->
                                val isSelected = selectedOfficialRoute?.id == route.id
                                val emblemImg = rememberPackArtwork(packDir, DesktopMapArtwork.routeEmblemCandidates(route.id))
                                val emblemVec = rememberVectorDrawable(DesktopMapArtwork.routeEmblemVectorName(route.id))
                                MkwCard(
                                    onClick = {
                                        selectedOfficialRoute = if (isSelected) null else route
                                        inspectedStage = null
                                        if (!isSelected) {
                                            val pts = route.stops.mapNotNull { st ->
                                                mapAnchors?.stageTolerant(st.stageCode)?.let { Offset(it.u, it.v) }
                                            }
                                            liveTransformRef[0]?.let { tr ->
                                                setCameraAnimated(tr.fitTo(pts, padding = 48f))
                                            }
                                        } else {
                                            setCameraAnimated(DesktopMapCamera())
                                        }
                                    },
                                    selected = isSelected,
                                    contentPadding = PaddingValues(12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        if (emblemImg != null) {
                                            Image(
                                                bitmap = emblemImg.bitmap,
                                                contentDescription = null,
                                                modifier = Modifier.size(38.dp),
                                            )
                                        } else if (emblemVec != null) {
                                            Icon(
                                                imageVector = emblemVec,
                                                contentDescription = null,
                                                tint = Color.Unspecified,
                                                modifier = Modifier.size(36.dp),
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                MkwBadge(
                                                    text = if (route.kind == OfficialRouteKind.GRAND_PRIX) str("map_grand_prix") else str("map_rallies"),
                                                    tone = if (route.kind == OfficialRouteKind.GRAND_PRIX) MkwBadgeTone.Rose else MkwBadgeTone.Ink,
                                                )
                                                Text(
                                                    text = str("map_route_stops", route.stops.size),
                                                    style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                                                    color = MkwKitTokens.Palette.inkSecondary,
                                                )
                                            }
                                            Text(
                                                text = route.displayName(strings.languageTag),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MkwKitTokens.Palette.ink,
                                            )
                                            Text(
                                                text = route.stops.joinToString(" → ") { strings.localizedName(it.stageCode, it.stageCode) },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MkwKitTokens.Palette.inkSecondary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        MkwIconButton(
                                            icon = Icons.Rounded.PlayArrow,
                                            contentDescription = str("route_play"),
                                            tone = MkwIconButtonTone.Rose,
                                            onClick = {
                                                selectedOfficialRoute = route
                                                controller.playOfficialRoute(
                                                    route = route,
                                                    loopWholeRoute = loopWholeRoute,
                                                    roadRuleMode = roadRuleMode,
                                                    routeSuiteMode = routeSuiteMode,
                                                    pureFreeRoamConfig = RoadJukeboxCatalog.PureFreeRoamConfig(enabled = pureFreeRoam),
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    MapWorkbenchTab.SAVED -> {
                        if (customRoutes.isEmpty()) {
                            MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = dstr("map_no_saved_routes"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MkwKitTokens.Palette.inkSecondary,
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(customRoutes, key = { it.id }) { route ->
                                    MkwCard(contentPadding = PaddingValues(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = route.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MkwKitTokens.Palette.ink,
                                                )
                                                Text(
                                                    text = route.stops.joinToString(" → ") { strings.localizedName(it.stageCode, it.stageCode) },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MkwKitTokens.Palette.inkSecondary,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            MkwIconButton(
                                                icon = Icons.Rounded.PlayArrow,
                                                contentDescription = str("route_play"),
                                                tone = MkwIconButtonTone.Rose,
                                                onClick = { controller.playCustomRoute(route) },
                                            )
                                            MkwIconButton(
                                                icon = Icons.Rounded.DeleteOutline,
                                                contentDescription = str("route_delete"),
                                                tintOverride = MkwKitTokens.Palette.danger,
                                                onClick = { controller.deleteCustomRoute(route.id) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        MkwDialog(
            onDismissRequest = { showSaveDialog = false },
            title = str("map_edit_save"),
            dismissButton = { MkwGhostButton(text = str("discovery_cancel"), onClick = { showSaveDialog = false }) },
            confirmButton = {
                MkwPrimaryButton(
                    text = str("route_save_changes"),
                    onClick = {
                        val edges = (0 until draftStops.lastIndex).map { i ->
                            draftEdgeConfigs[i] ?: CustomRouteEdgeConfig(draftStops[i], draftStops[i + 1])
                        }
                        controller.saveCustomRoute(
                            name = routeNameDraft,
                            stops = draftStops,
                            edgeConfigs = edges,
                            loopWholeRoute = loopWholeRoute,
                            roadRuleMode = roadRuleMode,
                            routeSuiteMode = routeSuiteMode,
                            pureFreeRoam = pureFreeRoam,
                        )
                        showSaveDialog = false
                        workbenchTab = MapWorkbenchTab.SAVED
                    },
                )
            },
        ) {
            MkwTextField(
                value = routeNameDraft,
                onValueChange = { routeNameDraft = it },
                label = str("route_name_label"),
                placeholder = str("route_default_name"),
            )
        }
    }

    editingEdgeIndex?.let { edgeIdx ->
        if (edgeIdx in 0 until draftStops.lastIndex) {
            val fromCode = draftStops[edgeIdx]
            val toCode = draftStops[edgeIdx + 1]
            val cands = remember(fromCode, toCode, jukeboxCatalog) {
                val codes = controller.roadPool?.candidatesFor(fromCode, toCode).orEmpty().toSet()
                val matched = jukeboxCatalog.allItems.map { it.first }.filter { it.jukeboxCode in codes }
                matched.ifEmpty { jukeboxCatalog.allItems.map { it.first }.take(40) }
            }
            val curCfg = draftEdgeConfigs[edgeIdx]
            MkwDialog(
                onDismissRequest = { editingEdgeIndex = null },
                title = "${strings.localizedName(fromCode)} → ${strings.localizedName(toCode)}",
                confirmButton = { MkwGhostButton(text = str("interactive_close"), onClick = { editingEdgeIndex = null }) },
            ) {
                Column(
                    modifier = Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MkwOptionRow(
                        headline = str("route_edge_music_auto"),
                        selected = curCfg == null || (curCfg.musicEnabled && curCfg.selectedJukeboxKey == null),
                        onClick = {
                            draftEdgeConfigs = draftEdgeConfigs - edgeIdx
                            editingEdgeIndex = null
                        },
                    )
                    MkwOptionRow(
                        headline = str("route_edge_music_muted"),
                        selected = curCfg != null && !curCfg.musicEnabled,
                        onClick = {
                            draftEdgeConfigs = draftEdgeConfigs + (edgeIdx to CustomRouteEdgeConfig(fromCode, toCode, musicEnabled = false))
                            editingEdgeIndex = null
                        },
                    )
                    MkwDivider()
                    cands.forEach { item ->
                        MkwOptionRow(
                            headline = item.localizedTitle(strings.languageTag),
                            selected = curCfg?.selectedJukeboxKey == item.track.key,
                            onClick = {
                                draftEdgeConfigs = draftEdgeConfigs + (
                                    edgeIdx to CustomRouteEdgeConfig(
                                        from = fromCode,
                                        to = toCode,
                                        musicEnabled = true,
                                        selectedJukeboxKey = item.track.key,
                                    )
                                    )
                                editingEdgeIndex = null
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Exact 1:1 port of Android `OfficialMapScreen` diorama pin rendering:
 * - NO circular white box or card border!
 * - Renders the raw transparent `stage_*.png` diorama (or bundled vector fallback) directly over `world_map`
 * - Smooth `1.24f` selection spring + 2D EDT silhouette white contour outline hugging the icon alpha shape
 * - Atomic `saveLayer` dimming (`BlendMode.SrcAtop`) when another route/stage is spotlighted
 * - Crisp ordinal visit badge (`1`, `2`, ...) only when part of an active route
 */
@Composable
private fun AndroidParityStageDioramaPin(
    anchorCode: String,
    cleanCode: String,
    label: String,
    packDir: java.io.File?,
    iconPixels: Float,
    iconSize: androidx.compose.ui.unit.Dp,
    centerPoint: Offset,
    isActive: Boolean,
    isDimmed: Boolean,
    visitNumbers: List<Int>,
    reduceMotion: Boolean,
    onClick: () -> Unit,
) {
    val packPinArt = rememberPackArtwork(packDir, DesktopArtworkCache.mapStagePinCandidates(anchorCode))
    val stageVector = rememberVectorDrawable(DesktopArtworkCache.stageVectorName(anchorCode))

    val selectionScale by animateFloatAsState(
        targetValue = if (isActive) 1.24f else 1f,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "pin-scale-$cleanCode",
    )
    val outlineAlpha by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(if (reduceMotion) 0 else MkwMotion.MicroMs, easing = MkwMotion.EaseOut),
        label = "pin-outline-$cleanCode",
    )
    val dimProgress by animateFloatAsState(
        targetValue = if (isDimmed) 1f else 0f,
        animationSpec = tween(if (reduceMotion) 0 else 280, easing = FastOutSlowInEasing),
        label = "pin-dim-$cleanCode",
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (visitNumbers.isNotEmpty()) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "pin-badge-$cleanCode",
    )

    val bitmap = packPinArt?.bitmap
    val smoothOutline by produceState<DesktopMapArtwork.SmoothIconOutline?>(
        initialValue = null,
        key1 = cleanCode,
        key2 = bitmap,
        key3 = isActive || outlineAlpha > 0.005f,
    ) {
        if (bitmap != null && (isActive || outlineAlpha > 0.005f)) {
            value = withContext(Dispatchers.Default) {
                DesktopMapArtwork.getOrBuildSmoothOutline(cleanCode, bitmap)
            }
        }
    }

    Box(
        modifier = Modifier
            .offset { IntOffset((centerPoint.x - iconPixels / 2f).roundToInt(), (centerPoint.y - iconPixels / 2f).roundToInt()) }
            .size(iconSize)
            .zIndex(if (isActive) 1f else 0f)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = label
                selected = isActive
            },
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            val painter = remember(bitmap) { BitmapPainter(bitmap, filterQuality = FilterQuality.High) }
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { scaleX = selectionScale; scaleY = selectionScale }
                    .drawWithContent {
                        val padX = smoothOutline?.let { size.width * it.padFracX } ?: 0f
                        val padY = smoothOutline?.let { size.height * it.padFracY } ?: 0f
                        val layerRect = Rect(
                            left = -padX,
                            top = -padY,
                            right = size.width + padX,
                            bottom = size.height + padY,
                        )
                        val applyDimLayer = dimProgress > 0.005f
                        if (applyDimLayer) {
                            val layerPaint = Paint().apply {
                                alpha = (1f - 0.16f * dimProgress).coerceIn(0f, 1f)
                            }
                            drawContext.canvas.saveLayer(layerRect, layerPaint)
                        }
                        if (smoothOutline != null && outlineAlpha > 0.005f) {
                            val outlineBmp = smoothOutline!!.bitmap
                            val dstW = size.width + padX * 2f
                            val dstH = size.height + padY * 2f
                            withTransform({
                                translate(left = -padX, top = -padY)
                                scale(
                                    scaleX = dstW / outlineBmp.width.coerceAtLeast(1),
                                    scaleY = dstH / outlineBmp.height.coerceAtLeast(1),
                                    pivot = Offset.Zero,
                                )
                            }) {
                                drawImage(
                                    image = outlineBmp,
                                    alpha = outlineAlpha.coerceIn(0f, 1f),
                                    filterQuality = FilterQuality.High,
                                )
                            }
                        }
                        drawContent()
                        if (applyDimLayer) {
                            drawRect(
                                color = Color(0xFF060C1A).copy(alpha = 0.56f * dimProgress),
                                topLeft = layerRect.topLeft,
                                size = layerRect.size,
                                blendMode = BlendMode.SrcAtop,
                            )
                            drawContext.canvas.restore()
                        }
                    },
            )
        } else if (stageVector != null) {
            Icon(
                imageVector = stageVector,
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = selectionScale
                        scaleY = selectionScale
                        alpha = (1f - 0.52f * dimProgress).coerceIn(0.35f, 1f)
                    },
            )
        }

        if (visitNumbers.isNotEmpty() && badgeScale > 0.02f) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = iconSize * 0.1f, y = -iconSize * 0.1f)
                    .graphicsLayer {
                        scaleX = badgeScale
                        scaleY = badgeScale
                        alpha = badgeScale.coerceIn(0f, 1f)
                    },
                shape = CircleShape,
                color = MkwKitTokens.Palette.crimson,
                contentColor = Color.White,
            ) {
                Text(
                    text = visitNumbers.joinToString("·"),
                    modifier = Modifier.padding(horizontal = iconSize * 0.08f, vertical = iconSize * 0.025f),
                    fontSize = (iconSize.value * 0.22f).coerceIn(9f, 16f).sp,
                    lineHeight = (iconSize.value * 0.25f).coerceIn(11f, 18f).sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/** Exact 1:1 port of Android `OfficialMapScreen.drawRouteConnection` tiling Nintendo road sprites + chevron arrows. */
private fun DrawScope.drawRouteConnection(
    start: Offset,
    end: Offset,
    startRadius: Float,
    endRadius: Float,
    roadSprite: ImageBitmap?,
    arrowSprite: ImageBitmap?,
    roadThickness: Float,
    arrowSize: Float,
    arrowFraction: Float,
    alpha: Float = 1f,
    progress: Float = 1f,
    fallbackColor: Color,
    fallbackStroke: Float,
    fallbackArrowSize: Float = 0f,
) {
    val difference = end - start
    val length = difference.getDistance()
    if (length <= startRadius + endRadius) return
    val clampedProgress = progress.coerceIn(0f, 1f)
    if (clampedProgress <= 0f) return
    val unit = difference / length
    val fullSegLen = length - startRadius - endRadius
    val visibleSegLen = fullSegLen * clampedProgress
    if (visibleSegLen < 1f) return
    val segStart = start + unit * startRadius
    val visibleSegEnd = segStart + unit * visibleSegLen
    if (roadSprite == null) {
        drawLine(
            color = fallbackColor.copy(alpha = fallbackColor.alpha * alpha),
            start = segStart,
            end = visibleSegEnd,
            strokeWidth = fallbackStroke,
            cap = StrokeCap.Round,
        )
        val arrowAlpha = ((clampedProgress - (arrowFraction - 0.12f)) / 0.2f).coerceIn(0f, 1f) * alpha
        if (fallbackArrowSize > 0f && arrowAlpha > 0.01f) {
            val middle = segStart + unit * (fullSegLen * arrowFraction)
            val perpendicular = Offset(-unit.y, unit.x)
            val arrow = Path().apply {
                val tip = middle + unit * fallbackArrowSize
                val left = middle - unit * fallbackArrowSize * 0.7f + perpendicular * fallbackArrowSize * 0.7f
                val right = middle - unit * fallbackArrowSize * 0.7f - perpendicular * fallbackArrowSize * 0.7f
                moveTo(tip.x, tip.y)
                lineTo(left.x, left.y)
                lineTo(right.x, right.y)
                close()
            }
            drawPath(arrow, fallbackColor.copy(alpha = fallbackColor.alpha * arrowAlpha))
        }
        return
    }
    val angleDeg = Math.toDegrees(atan2(unit.y.toDouble(), unit.x.toDouble())).toFloat()
    val tileH = roadThickness.coerceAtLeast(4f)
    val tileW = (tileH * roadSprite.width.toFloat() / roadSprite.height.toFloat()).coerceAtLeast(tileH)
    val topY = (-tileH / 2f).roundToInt()
    val dstH = tileH.roundToInt().coerceAtLeast(1)
    withTransform({
        translate(left = segStart.x, top = segStart.y)
        rotate(degrees = angleDeg, pivot = Offset.Zero)
    }) {
        var offsetX = 0f
        while (offsetX < visibleSegLen - 0.5f) {
            val chunkW = minOf(tileW, visibleSegLen - offsetX)
            val srcW = ((chunkW / tileW) * roadSprite.width).roundToInt().coerceIn(1, roadSprite.width)
            val dstStart = offsetX.roundToInt()
            val dstEnd = (offsetX + chunkW).roundToInt()
            val dstW = (dstEnd - dstStart).coerceAtLeast(1)
            drawImage(
                image = roadSprite,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(srcW, roadSprite.height),
                dstOffset = IntOffset(dstStart, topY),
                dstSize = IntSize(dstW, dstH),
                alpha = alpha,
                filterQuality = FilterQuality.Medium,
            )
            offsetX += chunkW
        }
        val arrowRevealAlpha = ((clampedProgress - (arrowFraction - 0.12f)) / 0.22f).coerceIn(0f, 1f)
        if (arrowSprite != null && arrowSize >= 4f && fullSegLen > arrowSize * 0.6f && arrowRevealAlpha > 0.01f) {
            val px = arrowSize.roundToInt().coerceAtLeast(1)
            val arrowX = (fullSegLen * arrowFraction - px / 2f).roundToInt()
            drawImage(
                image = arrowSprite,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(arrowSprite.width, arrowSprite.height),
                dstOffset = IntOffset(arrowX, (-px / 2f).roundToInt()),
                dstSize = IntSize(px, px),
                alpha = alpha * arrowRevealAlpha,
                filterQuality = FilterQuality.Medium,
            )
        }
    }
}
