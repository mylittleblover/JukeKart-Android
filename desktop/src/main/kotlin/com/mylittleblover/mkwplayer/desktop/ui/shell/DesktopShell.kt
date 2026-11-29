package com.mylittleblover.mkwplayer.desktop.ui.shell

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mylittleblover.mkwplayer.audio.NonInteractiveLoopConfig
import com.mylittleblover.mkwplayer.audio.NonInteractiveLoopMode
import com.mylittleblover.mkwplayer.audio.PlaybackRateConfig
import com.mylittleblover.mkwplayer.desktop.art.DesktopArtworkCache
import com.mylittleblover.mkwplayer.desktop.art.PackOrVectorArtwork
import com.mylittleblover.mkwplayer.desktop.art.rememberPackArtwork
import com.mylittleblover.mkwplayer.desktop.i18n.LocalDesktopStrings
import com.mylittleblover.mkwplayer.desktop.i18n.dstr
import com.mylittleblover.mkwplayer.desktop.i18n.str
import com.mylittleblover.mkwplayer.desktop.os.DesktopOsBridge
import com.mylittleblover.mkwplayer.desktop.player.DesktopInspectorTab
import com.mylittleblover.mkwplayer.desktop.player.DesktopNavTab
import com.mylittleblover.mkwplayer.desktop.player.DesktopPlayerController
import com.mylittleblover.mkwplayer.desktop.ui.kit.AppMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.DesktopSearchField
import com.mylittleblover.mkwplayer.desktop.ui.kit.DesktopTooltipGroupState
import com.mylittleblover.mkwplayer.desktop.ui.kit.LiveSpectrumVisualizer
import com.mylittleblover.mkwplayer.desktop.ui.kit.LocalTooltipGroup
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadge
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadgeTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwButtonSize
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwCard
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDialog
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDivider
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwFilterPill
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwFloatingPanel
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwGhostButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButtonTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwLinearIndeterminateBar
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwPrimaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSecondaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSegmentedBar
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSlider
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSliderMarker
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSurfaceTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSwitch
import com.mylittleblover.mkwplayer.desktop.ui.kit.SmoothProgressIndicator
import com.mylittleblover.mkwplayer.desktop.ui.kit.formatCountdownMs
import com.mylittleblover.mkwplayer.desktop.ui.kit.formatMillisMmSs
import com.mylittleblover.mkwplayer.desktop.ui.kit.rememberPressScale
import com.mylittleblover.mkwplayer.desktop.ui.kit.rememberReducedMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.stageText
import com.mylittleblover.mkwplayer.desktop.ui.screens.DesktopCourseDetailScreen
import com.mylittleblover.mkwplayer.desktop.ui.screens.DesktopEqualizerDetailScreen
import com.mylittleblover.mkwplayer.desktop.ui.screens.DesktopFlowEditorScreen
import com.mylittleblover.mkwplayer.desktop.ui.screens.DesktopHomeScreen
import com.mylittleblover.mkwplayer.desktop.ui.screens.DesktopInteractiveConsoleScreen
import com.mylittleblover.mkwplayer.desktop.ui.screens.DesktopMediaScreen
import com.mylittleblover.mkwplayer.desktop.ui.screens.DesktopPlaylistDetailScreen
import com.mylittleblover.mkwplayer.desktop.ui.screens.DesktopPlaylistsScreen
import com.mylittleblover.mkwplayer.desktop.ui.screens.DesktopRouteDetailScreen
import com.mylittleblover.mkwplayer.desktop.ui.screens.DesktopSettingsAndPackScreen
import com.mylittleblover.mkwplayer.desktop.ui.screens.DesktopWorldMapScreen
import com.mylittleblover.mkwplayer.desktop.ui.unlock.DesktopLockedMysteryCourseDialog
import com.mylittleblover.mkwplayer.desktop.ui.unlock.DesktopPersistentUnlockCeremonyBanner
import com.mylittleblover.mkwplayer.desktop.ui.unlock.DesktopRemainingCourseItem
import com.mylittleblover.mkwplayer.desktop.ui.unlock.DesktopSpecialCupCongratsDialog
import com.mylittleblover.mkwplayer.player.LinearQueue
import com.mylittleblover.mkwplayer.player.SleepTimerMode
import java.util.Locale

sealed interface DesktopDetail {
    data class Course(val code: String) : DesktopDetail
    data object Interactive : DesktopDetail
    data class FlowEditor(val courseCode: String, val presetId: String? = null) : DesktopDetail
    data class Route(val officialId: String? = null, val customId: String? = null) : DesktopDetail
    data class Playlist(val playlistId: String? = null, val isFavorites: Boolean = false) : DesktopDetail
    data object Equalizer : DesktopDetail
}

@Composable
fun DesktopShell(
    controller: DesktopPlayerController,
    activeTab: DesktopNavTab,
    onSelectTab: (DesktopNavTab) -> Unit,
    activeDetail: DesktopDetail?,
    onPushDetail: (DesktopDetail) -> Unit,
    onPopDetail: () -> Unit,
    onClearDetail: () -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchFocusRequester: FocusRequester,
    miniPlayerOpen: Boolean,
    onToggleMiniPlayer: () -> Unit,
    isDragHoveringFile: Boolean,
) {
    val settings by controller.settings.collectAsState()
    val nowPlaying by controller.nowPlaying.collectAsState()
    val queueSnap by controller.queueSnapshot.collectAsState()
    val interactiveUi by controller.interactiveUi.collectAsState()
    val interactiveLoading by controller.interactiveLoading.collectAsState()
    val packDir by controller.activePackDir.collectAsState()
    val manifest by controller.activeManifest.collectAsState()
    val favorites by controller.favorites.collectAsState()
    val markers by controller.markers.collectAsState()
    val spectrumBars by controller.spectrumBars.collectAsState()
    val sleepTimer by controller.sleepTimer.collectAsState()
    val abStart by controller.abLoopStartFrame.collectAsState()
    val abEnd by controller.abLoopEndFrame.collectAsState()
    val statusBanner by controller.statusBanner.collectAsState()
    val packImport by controller.packImport.collectAsState()
    val unlockUi by controller.unlockUi.collectAsState()
    val debugBannerVisible by controller.debugUnlockBannerVisible.collectAsState()
    val ceremonyVisible by controller.ceremonyVisible.collectAsState()
    val reducedMotion = rememberReducedMotion()
    val strings = LocalDesktopStrings.current

    var inspectorTab by remember { mutableStateOf(DesktopInspectorTab.QUEUE) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showSpeedPitchDialog by remember { mutableStateOf(false) }
    var showLoopPolicyDialog by remember { mutableStateOf(false) }
    var showMysteryDialog by remember {
        mutableStateOf(System.getProperty("jukekart.openMysteryDialog")?.equals("true", ignoreCase = true) == true)
    }
    val tooltipGroup = remember { DesktopTooltipGroupState() }

    // Mirror Android MkwApp: trigger deferred Staff Credits unlock when exiting Interactive detail!
    var wasInInteractive by remember { mutableStateOf(activeDetail is DesktopDetail.Interactive) }
    LaunchedEffect(activeDetail) {
        val nowIn = activeDetail is DesktopDetail.Interactive
        if (wasInInteractive && !nowIn) {
            controller.onExitedInteractiveMode()
        }
        wasInInteractive = nowIn
    }

    val showRealBanner = !ceremonyVisible && unlockUi.shouldShowPersistentBanner
    val showDebugBanner = !ceremonyVisible && debugBannerVisible && !showRealBanner

    CompositionLocalProvider(LocalTooltipGroup provides tooltipGroup) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MkwKitTokens.Palette.ground),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (interactiveLoading || packImport.busy) {
                    MkwLinearIndeterminateBar(
                        modifier = Modifier.fillMaxWidth(),
                        color = MkwKitTokens.Palette.crimson,
                        barHeight = 3.dp,
                    )
                }

                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    // 1. Exact 1:1 Android Beta 0.1.6 Left Sidebar (4 Tabs + Settings)
                    DesktopSidebar(
                        activeTab = activeTab,
                        hasDetail = activeDetail != null,
                        onSelectTab = { tab ->
                            onClearDetail()
                            onSelectTab(tab)
                        },
                        packLoadedCount = manifest?.tracks?.size ?: 0,
                        isInteractiveActive = interactiveUi?.performing == true,
                        onOpenActiveConsole = { onPushDetail(DesktopDetail.Interactive) },
                        onQuickImportPack = {
                            DesktopOsBridge.choosePackFile(strings.desktop("import_pack_btn"))
                                ?.let { controller.importPackFile(it) }
                        },
                    )

                    Box(Modifier.fillMaxHeight().width(1.dp).background(MkwKitTokens.Palette.hairline))

                    // 2. Center Primary Workspace Column
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(MkwKitTokens.Palette.ground),
                    ) {
                        // Top contextual toolbar with Back button when in Detail screen
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (activeDetail != null) {
                                MkwIconButton(
                                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = str("common_back"),
                                    visualSize = 34.dp,
                                    iconSize = 20.dp,
                                    onClick = onPopDetail,
                                )
                            }
                            Text(
                                text = workspaceTitle(activeTab, activeDetail),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MkwKitTokens.Palette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )

                            Spacer(Modifier.width(8.dp))

                            if (activeDetail == null && (activeTab == DesktopNavTab.MEDIA || activeTab == DesktopNavTab.PLAYLISTS)) {
                                DesktopSearchField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    placeholder = dstr("search_placeholder"),
                                    shortcutHint = "Ctrl+F",
                                    modifier = Modifier
                                        .widthIn(min = 240.dp, max = 420.dp)
                                        .weight(1f, fill = false)
                                        .focusRequester(searchFocusRequester),
                                )
                            }

                            Spacer(Modifier.weight(1f))

                            if (nowPlaying.active && !nowPlaying.isInteractive && nowPlaying.totalFrames > 0L) {
                                val sr = nowPlaying.sampleRate.coerceAtLeast(1)
                                val abLabel = when {
                                    abStart != null && abEnd != null -> str(
                                        "ab_loop_badge_ab",
                                        formatMillisMmSs(abStart!! * 1000L / sr),
                                        formatMillisMmSs(abEnd!! * 1000L / sr),
                                    )
                                    abStart != null -> str(
                                        "ab_loop_badge_a",
                                        formatMillisMmSs(abStart!! * 1000L / sr),
                                    )
                                    else -> str("ab_loop_button")
                                }
                                MkwFilterPill(
                                    label = abLabel,
                                    selected = abStart != null,
                                    onClick = {
                                        when {
                                            abStart == null -> controller.setAbLoopA()
                                            abEnd == null -> controller.setAbLoopB()
                                            else -> controller.clearAbLoop()
                                        }
                                    },
                                )
                            }

                            MkwFilterPill(
                                label = when (sleepTimer.mode) {
                                    SleepTimerMode.COUNTDOWN -> formatCountdownMs(sleepTimer.remainingMs)
                                    SleepTimerMode.AFTER_CURRENT_TRACK -> str("sleep_timer_after_track")
                                    SleepTimerMode.OFF -> str("sleep_short_label")
                                },
                                selected = sleepTimer.active,
                                leadingIcon = Icons.Rounded.Bedtime,
                                onClick = { showSleepDialog = true },
                            )

                            MkwIconButton(
                                icon = Icons.Rounded.PictureInPictureAlt,
                                contentDescription = dstr("mini_player"),
                                shortcut = "Ctrl+Shift+M",
                                tone = if (miniPlayerOpen) MkwIconButtonTone.Rose else MkwIconButtonTone.Plain,
                                onClick = onToggleMiniPlayer,
                            )

                            MkwIconButton(
                                icon = Icons.AutoMirrored.Rounded.ViewSidebar,
                                contentDescription = dstr("inspector_toggle"),
                                tone = if (settings.inspectorOpen) MkwIconButtonTone.Rose else MkwIconButtonTone.Plain,
                                onClick = { controller.updateSettings { it.copy(inspectorOpen = !it.inspectorOpen) } },
                            )
                        }

                        MkwDivider()

                        // Persistent Special Cup Unlock Ceremony Banner (non-dismissible until watched!)
                        DesktopPersistentUnlockCeremonyBanner(
                            visible = showRealBanner || showDebugBanner,
                            onEnterCeremony = { controller.launchSpecialCupCeremony(previewOnly = false) },
                            onDismissDebug = if (showDebugBanner) ({ controller.dismissDebugUnlockBanner() }) else null,
                        )

                        // Status / Feedback notification strip
                        AnimatedVisibility(
                            visible = !statusBanner.isNullOrBlank(),
                            enter = fadeIn(tween(150)),
                            exit = fadeOut(tween(110)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MkwKitTokens.Palette.rose.copy(alpha = 0.72f))
                                    .padding(horizontal = 20.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = statusBanner.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MkwKitTokens.Palette.crimsonDeep,
                                    modifier = Modifier.weight(1f),
                                )
                                MkwIconButton(
                                    icon = Icons.Rounded.Close,
                                    contentDescription = str("interactive_close"),
                                    visualSize = 26.dp,
                                    iconSize = 15.dp,
                                    tintOverride = MkwKitTokens.Palette.crimsonDeep,
                                    onClick = { controller.dismissStatusBanner() },
                                )
                            }
                        }

                        // Workspace Content (Detail overlay OR active Android Tab)
                        AnimatedContent(
                            targetState = Pair(activeTab, activeDetail),
                            transitionSpec = {
                                val dir = when {
                                    targetState.second != null && initialState.second == null -> 1
                                    targetState.second == null && initialState.second != null -> -1
                                    targetState.first.ordinal >= initialState.first.ordinal -> 1
                                    else -> -1
                                }
                                AppMotion.page(direction = dir, reduceMotion = reducedMotion)
                            },
                            label = "desktop-workspace",
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        ) { (tab, detail) ->
                            when (detail) {
                                is DesktopDetail.Course -> DesktopCourseDetailScreen(
                                    controller = controller,
                                    courseCode = detail.code,
                                    onOpenInteractive = { code ->
                                        controller.openInteractiveCourse(code, autoStart = true)
                                        onPushDetail(DesktopDetail.Interactive)
                                    },
                                    onOpenFlowEditor = { code, presetId ->
                                        onPushDetail(DesktopDetail.FlowEditor(code, presetId))
                                    },
                                )
                                is DesktopDetail.Interactive -> DesktopInteractiveConsoleScreen(
                                    controller = controller,
                                    onOpenFlowEditor = { code ->
                                        onPushDetail(DesktopDetail.FlowEditor(code, null))
                                    },
                                )
                                is DesktopDetail.FlowEditor -> DesktopFlowEditorScreen(
                                    controller = controller,
                                    initialCourseCode = detail.courseCode,
                                    initialPresetId = detail.presetId,
                                )
                                is DesktopDetail.Route -> DesktopRouteDetailScreen(
                                    controller = controller,
                                    officialRouteId = detail.officialId,
                                    customRouteId = detail.customId,
                                    onOpenCourse = { code -> onPushDetail(DesktopDetail.Course(code)) },
                                    onOpenWorldMap = {
                                        onClearDetail()
                                        onSelectTab(DesktopNavTab.WORLD_MAP)
                                    },
                                    onBack = onPopDetail,
                                )
                                is DesktopDetail.Playlist -> DesktopPlaylistDetailScreen(
                                    controller = controller,
                                    playlistId = detail.playlistId,
                                    isFavorites = detail.isFavorites,
                                    onOpenCourse = { code -> onPushDetail(DesktopDetail.Course(code)) },
                                    onBack = onPopDetail,
                                )
                                is DesktopDetail.Equalizer -> DesktopEqualizerDetailScreen(
                                    controller = controller,
                                )
                                null -> when (tab) {
                                    DesktopNavTab.HOME -> DesktopHomeScreen(
                                        controller = controller,
                                        onOpenCourseDetail = { code -> onPushDetail(DesktopDetail.Course(code)) },
                                        onOpenActiveConsole = { onPushDetail(DesktopDetail.Interactive) },
                                        onOpenMedia = { onSelectTab(DesktopNavTab.MEDIA) },
                                    )
                                    DesktopNavTab.MEDIA -> DesktopMediaScreen(
                                        controller = controller,
                                        searchQuery = searchQuery,
                                        onOpenCourseDetail = { code -> onPushDetail(DesktopDetail.Course(code)) },
                                        onOpenCourseConsole = { code ->
                                            controller.openInteractiveCourse(code, autoStart = true)
                                            onPushDetail(DesktopDetail.Interactive)
                                        },
                                        onOpenInteractiveExtra = { onPushDetail(DesktopDetail.Interactive) },
                                        onOpenFlowEditor = { code -> onPushDetail(DesktopDetail.FlowEditor(code, null)) },
                                        onLockedMysteryCourseClick = { showMysteryDialog = true },
                                    )
                                    DesktopNavTab.WORLD_MAP -> DesktopWorldMapScreen(
                                        controller = controller,
                                        onOpenCourseConsole = { code ->
                                            controller.openInteractiveCourse(code, autoStart = true)
                                            onPushDetail(DesktopDetail.Interactive)
                                        },
                                    )
                                    DesktopNavTab.PLAYLISTS -> DesktopPlaylistsScreen(
                                        controller = controller,
                                        searchQuery = searchQuery,
                                        onOpenWorldMap = { onSelectTab(DesktopNavTab.WORLD_MAP) },
                                        onOpenOfficialRouteDetail = { id -> onPushDetail(DesktopDetail.Route(officialId = id)) },
                                        onOpenCustomRouteDetail = { id -> onPushDetail(DesktopDetail.Route(customId = id)) },
                                        onOpenPlaylistDetail = { pid, isFav -> onPushDetail(DesktopDetail.Playlist(pid, isFav)) },
                                    )
                                    DesktopNavTab.SETTINGS -> DesktopSettingsAndPackScreen(
                                        controller = controller,
                                        onOpenEqualizer = { onPushDetail(DesktopDetail.Equalizer) },
                                    )
                                }
                            }
                        }
                    }

                    // 3. Collapsible Right Inspector Drawer (Queue, Stage Pad, Markers — NO Timing Diagnostics!)
                    AnimatedVisibility(
                        visible = settings.inspectorOpen,
                        enter = if (reducedMotion) fadeIn(tween(110))
                        else slideInHorizontally(tween(180, easing = AppMotion.easeOut)) { it / 3 } + fadeIn(tween(150)),
                        exit = if (reducedMotion) fadeOut(tween(90))
                        else slideOutHorizontally(tween(130, easing = AppMotion.easeOut)) { it / 3 } + fadeOut(tween(110)),
                    ) {
                        Row(Modifier.fillMaxHeight()) {
                            Box(Modifier.fillMaxHeight().width(1.dp).background(MkwKitTokens.Palette.hairline))
                            DesktopInspectorPanel(
                                controller = controller,
                                selectedTab = inspectorTab,
                                onSelectTab = { inspectorTab = it },
                                modifier = Modifier.width(304.dp).fillMaxHeight(),
                            )
                        }
                    }
                }

                // 4. Full-Width Bottom Studio Transport Dock (with Speed/Pitch, Loop Policy & Equalizer controls!)
                MkwDivider()
                DesktopTransportDock(
                    controller = controller,
                    packDir = packDir,
                    nowPlaying = nowPlaying,
                    queueSnap = queueSnap,
                    interactiveUi = interactiveUi,
                    favorites = favorites,
                    markers = markers,
                    spectrumBars = spectrumBars,
                    visualizerEnabled = settings.liveVisualizerEnabled,
                    masterVolume = settings.masterVolume,
                    abStartFrame = abStart,
                    abEndFrame = abEnd,
                    speedModified = settings.rateConfig.speed != 1f || settings.rateConfig.pitchSemitones != 0f,
                    eqActive = settings.dspConfig.eqEnabled || settings.dspConfig.bassBoostPercent > 0 || settings.dspConfig.loudnessDb >= 0.05f,
                    onOpenConsole = { onPushDetail(DesktopDetail.Interactive) },
                    onOpenSpeedPitch = { showSpeedPitchDialog = true },
                    onOpenLoopPolicy = { showLoopPolicyDialog = true },
                    onOpenEqualizer = { onPushDetail(DesktopDetail.Equalizer) },
                )
            }

            // Full-window Drag-and-Drop Overlay
            AnimatedVisibility(
                visible = isDragHoveringFile,
                enter = fadeIn(tween(130)),
                exit = fadeOut(tween(100)),
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MkwKitTokens.Palette.ground.copy(alpha = 0.88f))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    MkwFloatingPanel(shape = MkwKitTokens.Shape.card, shadowElevation = 10.dp) {
                        Column(
                            modifier = Modifier
                                .border(2.dp, MkwKitTokens.Palette.crimson, MkwKitTokens.Shape.card)
                                .padding(horizontal = 48.dp, vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(44.dp), tint = MkwKitTokens.Palette.crimson)
                            Text(dstr("drop_pack_title"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(dstr("drop_pack_subtitle"), style = MaterialTheme.typography.bodyMedium, color = MkwKitTokens.Palette.inkSecondary)
                        }
                    }
                }
            }
        }
    }

    // 1. Locked Mystery Course 2-Column Dialog (Remaining Courses + 10-Question Special Cup Quiz!)
    DesktopLockedMysteryCourseDialog(
        visible = showMysteryDialog,
        packDir = packDir,
        completedCount = unlockUi.completedCount,
        totalCount = unlockUi.eligibleCount,
        remainingCourses = unlockUi.remainingStages.map { code ->
            DesktopRemainingCourseItem(
                stageCode = code,
                displayName = strings.localizedName(code, code),
                listenedSeconds = unlockUi.stageSeconds[code] ?: 0,
            )
        },
        ceremonyReady = unlockUi.ceremonyReady,
        onDismiss = { showMysteryDialog = false },
        onCourseClick = { code ->
            showMysteryDialog = false
            onPushDetail(DesktopDetail.Course(code))
        },
        onQuizPassedAndStartCeremony = {
            showMysteryDialog = false
            controller.passUnlockQuizAndStartCeremony()
        },
    )

    // 2. Post-Ceremony Special Cup Congratulations Dialog (UI-13)
    DesktopSpecialCupCongratsDialog(
        visible = unlockUi.congratulationOwed && !ceremonyVisible,
        packDir = packDir,
        onEnterCup = {
            controller.dismissCongratulations()
            onSelectTab(DesktopNavTab.PLAYLISTS)
            onPushDetail(DesktopDetail.Route(officialId = "special_cup"))
        },
        onDismiss = { controller.dismissCongratulations() },
    )

    // 3. Sleep Timer Dialog
    if (showSleepDialog) {
        DesktopSleepTimerDialog(
            sleepTimer = sleepTimer,
            onStartMinutes = { controller.startSleepTimerMinutes(it); showSleepDialog = false },
            onAfterTrack = { controller.startSleepTimerAfterCurrentTrack(); showSleepDialog = false },
            onExtend5m = { controller.extendSleepTimerMinutes(5) },
            onCancel = { controller.cancelSleepTimer(); showSleepDialog = false },
            onDismiss = { showSleepDialog = false },
        )
    }

    // 4. Speed & Pitch Utility Dialog (exact Android player utility control!)
    if (showSpeedPitchDialog) {
        val rate = settings.rateConfig
        MkwDialog(
            onDismissRequest = { showSpeedPitchDialog = false },
            title = str("speed_pitch_title"),
            dismissButton = {
                MkwGhostButton(
                    text = str("speed_pitch_reset"),
                    onClick = { controller.updateSettings { it.copy(rateConfig = PlaybackRateConfig()) } },
                )
            },
            confirmButton = {
                MkwSecondaryButton(text = str("interactive_close"), size = MkwButtonSize.Compact, onClick = { showSpeedPitchDialog = false })
            },
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(str("speed_label"), style = MaterialTheme.typography.labelLarge)
                Text(String.format(Locale.ROOT, "%.2fx", rate.speed), style = MkwKitTokens.tabular(MaterialTheme.typography.labelLarge), color = MkwKitTokens.Palette.crimson)
            }
            MkwSlider(
                value = rate.speed,
                valueRange = 0.5f..2.0f,
                onValueChange = { v -> controller.updateSettings { it.copy(rateConfig = it.rateConfig.copy(speed = v).normalized()) } },
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(str("pitch_label"), style = MaterialTheme.typography.labelLarge)
                Text(str("speed_pitch_semitones_fmt", rate.pitchSemitones), style = MkwKitTokens.tabular(MaterialTheme.typography.labelLarge), color = MkwKitTokens.Palette.crimson)
            }
            MkwSlider(
                value = rate.pitchSemitones,
                valueRange = -12f..12f,
                centerZero = true,
                onValueChange = { v -> controller.updateSettings { it.copy(rateConfig = it.rateConfig.copy(pitchSemitones = v).normalized()) } },
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(str("preserve_pitch_label"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                MkwSwitch(
                    checked = rate.preservePitch,
                    onCheckedChange = { c -> controller.updateSettings { it.copy(rateConfig = it.rateConfig.copy(preservePitch = c).normalized()) } },
                )
            }
        }
    }

    // 5. Loop & Duration Policy Dialog (exact Android LoopDurationConfigDialog!)
    if (showLoopPolicyDialog) {
        val loopCfg = settings.loopPolicy
        MkwDialog(
            onDismissRequest = { showLoopPolicyDialog = false },
            title = str("loop_config_dialog_title"),
            dismissButton = {
                MkwGhostButton(
                    text = str("loop_config_reset_default"),
                    onClick = { controller.updateSettings { it.copy(loopPolicy = NonInteractiveLoopConfig.Default) } },
                )
            },
            confirmButton = {
                MkwPrimaryButton(text = str("loop_config_apply"), size = MkwButtonSize.Compact, onClick = { showLoopPolicyDialog = false })
            },
        ) {
            Text(str("loop_config_dialog_hint"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.inkSecondary)
            Spacer(Modifier.height(6.dp))
            MkwSegmentedBar(
                items = NonInteractiveLoopMode.entries,
                selected = loopCfg.mode,
                labelOf = { m ->
                    when (m) {
                        NonInteractiveLoopMode.LOOP_COUNT -> strings.get("loop_config_mode_count")
                        NonInteractiveLoopMode.TARGET_DURATION -> strings.get("loop_config_mode_duration")
                    }
                },
                onSelect = { m -> controller.updateSettings { it.copy(loopPolicy = it.loopPolicy.copy(mode = m).normalized()) } },
            )
            if (loopCfg.mode == NonInteractiveLoopMode.LOOP_COUNT) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(str("loop_config_count_label"), style = MaterialTheme.typography.labelLarge)
                    Text("${loopCfg.loopCount}×", style = MkwKitTokens.tabular(MaterialTheme.typography.labelLarge), color = MkwKitTokens.Palette.crimson)
                }
                MkwSlider(
                    value = loopCfg.loopCount.toFloat(),
                    valueRange = 1f..10f,
                    steps = 8,
                    onValueChange = { v -> controller.updateSettings { it.copy(loopPolicy = it.loopPolicy.copy(loopCount = v.toInt().coerceIn(1, 99)).normalized()) } },
                )
            } else {
                val sec = (loopCfg.targetDurationMs / 1000L).toInt().coerceIn(30, 600)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(str("loop_config_duration_label"), style = MaterialTheme.typography.labelLarge)
                    Text("${sec}s", style = MkwKitTokens.tabular(MaterialTheme.typography.labelLarge), color = MkwKitTokens.Palette.crimson)
                }
                MkwSlider(
                    value = sec.toFloat(),
                    valueRange = 30f..600f,
                    onValueChange = { v -> controller.updateSettings { it.copy(loopPolicy = it.loopPolicy.copy(targetDurationMs = v.toLong() * 1000L).normalized()) } },
                )
            }
        }
    }
}

@Composable
private fun DesktopSidebar(
    activeTab: DesktopNavTab,
    hasDetail: Boolean,
    onSelectTab: (DesktopNavTab) -> Unit,
    packLoadedCount: Int,
    isInteractiveActive: Boolean,
    onOpenActiveConsole: () -> Unit,
    onQuickImportPack: () -> Unit,
) {
    val logo = remember { DesktopArtworkCache.loadResourceImage("mkw-res/mipmap-xxxhdpi/ic_launcher.png") }

    Column(
        modifier = Modifier
            .width(228.dp)
            .fillMaxHeight()
            .background(MkwKitTokens.Palette.card)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // Brand Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = MkwKitTokens.Shape.thumb,
                color = MkwKitTokens.Palette.ground,
                border = BorderStroke(1.dp, MkwKitTokens.Palette.hairline),
                modifier = Modifier.size(36.dp),
            ) {
                if (logo != null) {
                    Image(logo.bitmap, contentDescription = null, contentScale = ContentScale.Crop)
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MusicNote, null, tint = MkwKitTokens.Palette.crimson)
                    }
                }
            }
            Column(Modifier.weight(1f)) {
                Text("JukeKart", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MkwKitTokens.Palette.ink)
                Text(
                    text = if (packLoadedCount > 0) dstr("sidebar_pack_loaded", packLoadedCount) else dstr("sidebar_no_pack"),
                    style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                    color = if (packLoadedCount > 0) MkwKitTokens.Palette.crimsonDeep else MkwKitTokens.Palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Exact 4 Android Beta 0.1.6 Primary Tabs
        SidebarNavItem(
            icon = Icons.Rounded.Home,
            label = str("discovery_home"),
            selected = !hasDetail && activeTab == DesktopNavTab.HOME,
            onClick = { onSelectTab(DesktopNavTab.HOME) },
        )
        SidebarNavItem(
            icon = Icons.Rounded.LibraryMusic,
            label = str("discovery_media"),
            selected = !hasDetail && activeTab == DesktopNavTab.MEDIA,
            onClick = { onSelectTab(DesktopNavTab.MEDIA) },
        )
        SidebarNavItem(
            icon = Icons.Rounded.Map,
            label = str("nav_map"),
            selected = !hasDetail && activeTab == DesktopNavTab.WORLD_MAP,
            onClick = { onSelectTab(DesktopNavTab.WORLD_MAP) },
        )
        SidebarNavItem(
            icon = Icons.AutoMirrored.Rounded.QueueMusic,
            label = str("discovery_playlists"),
            selected = !hasDetail && activeTab == DesktopNavTab.PLAYLISTS,
            onClick = { onSelectTab(DesktopNavTab.PLAYLISTS) },
        )

        if (isInteractiveActive) {
            Spacer(Modifier.height(8.dp))
            MkwDivider()
            Spacer(Modifier.height(4.dp))
            SidebarNavItem(
                icon = Icons.Rounded.GraphicEq,
                label = str("discovery_interactive"),
                selected = false,
                liveDot = true,
                onClick = onOpenActiveConsole,
            )
        }

        Spacer(Modifier.weight(1f))

        if (packLoadedCount == 0) {
            MkwCard(tone = MkwSurfaceTone.White, contentPadding = PaddingValues(12.dp)) {
                Text(str("settings_library_hint"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.inkSecondary)
                MkwPrimaryButton(
                    text = dstr("import_pack_btn"),
                    leadingIcon = Icons.Rounded.FolderOpen,
                    size = MkwButtonSize.Compact,
                    onClick = onQuickImportPack,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        MkwDivider()
        Spacer(Modifier.height(4.dp))
        SidebarNavItem(
            icon = Icons.Rounded.Settings,
            label = str("settings_title"),
            selected = !hasDetail && activeTab == DesktopNavTab.SETTINGS,
            onClick = { onSelectTab(DesktopNavTab.SETTINGS) },
        )
    }
}

@Composable
private fun SidebarNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    liveDot: Boolean = false,
    onClick: () -> Unit,
) {
    val (pressScale, src) = rememberPressScale(pressedScale = 0.98f)
    val hovered by src.collectIsHoveredAsState()
    val bg = when {
        selected -> MkwKitTokens.Palette.rose
        hovered -> MkwKitTokens.Palette.track
        else -> Color.Transparent
    }
    val fg = if (selected) MkwKitTokens.Palette.crimsonDeep else MkwKitTokens.Palette.ink

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(MkwKitTokens.Shape.control)
            .background(bg)
            .hoverable(src)
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .then(pressScale)
            .pointerHoverIcon(PointerIcon.Hand)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(19.dp),
            tint = if (selected) MkwKitTokens.Palette.crimson else MkwKitTokens.Palette.inkSecondary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (liveDot) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(MkwKitTokens.Palette.crimson))
        }
    }
}

@Composable
private fun DesktopTransportDock(
    controller: DesktopPlayerController,
    packDir: java.io.File?,
    nowPlaying: com.mylittleblover.mkwplayer.desktop.player.DesktopNowPlayingUi,
    queueSnap: LinearQueue.Snapshot,
    interactiveUi: com.mylittleblover.mkwplayer.desktop.player.DesktopInteractiveUi?,
    favorites: Set<String>,
    markers: List<com.mylittleblover.mkwplayer.library.TrackMarker>,
    spectrumBars: FloatArray,
    visualizerEnabled: Boolean,
    masterVolume: Float,
    abStartFrame: Long?,
    abEndFrame: Long?,
    speedModified: Boolean,
    eqActive: Boolean,
    onOpenConsole: () -> Unit,
    onOpenSpeedPitch: () -> Unit,
    onOpenLoopPolicy: () -> Unit,
    onOpenEqualizer: () -> Unit,
) {
    val cover = rememberPackArtwork(packDir, nowPlaying.artworkCandidates)
    val isFav = nowPlaying.trackKey != null && nowPlaying.trackKey in favorites
    var scrubbing by remember(nowPlaying.trackKey) { mutableStateOf(false) }
    var scrubFraction by remember(nowPlaying.trackKey) { mutableStateOf(0f) }
    var pendingSeek by remember(nowPlaying.trackKey) { mutableStateOf<Float?>(null) }

    LaunchedEffect(nowPlaying.fraction, pendingSeek) {
        val target = pendingSeek ?: return@LaunchedEffect
        if (kotlin.math.abs(nowPlaying.fraction - target) < 0.02f) {
            pendingSeek = null
        }
    }
    LaunchedEffect(pendingSeek) {
        if (pendingSeek != null) {
            kotlinx.coroutines.delay(1500L)
            pendingSeek = null
        }
    }

    val displayedProgress = when {
        scrubbing -> scrubFraction
        pendingSeek != null -> pendingSeek!!
        else -> nowPlaying.fraction
    }
    val activeMarkers = remember(markers, nowPlaying.trackKey, nowPlaying.durationMs, abStartFrame, abEndFrame, nowPlaying.totalFrames) {
        buildList {
            if (abStartFrame != null && nowPlaying.totalFrames > 0L) {
                val startF = (abStartFrame.toFloat() / nowPlaying.totalFrames.toFloat()).coerceIn(0f, 1f)
                val endF = abEndFrame?.let { (it.toFloat() / nowPlaying.totalFrames.toFloat()).coerceIn(0f, 1f) }
                add(MkwSliderMarker(startFraction = startF, endFraction = endF, color = MkwKitTokens.Palette.crimson))
            }
            if (nowPlaying.durationMs > 0L && nowPlaying.trackKey != null) {
                markers.filter { it.trackId == nowPlaying.trackKey }.forEach { m ->
                    add(
                        MkwSliderMarker(
                            startFraction = (m.positionMs.toFloat() / nowPlaying.durationMs.toFloat()).coerceIn(0f, 1f),
                            color = Color(m.colorArgb),
                            label = m.label,
                        ),
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MkwKitTokens.Palette.card),
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            if (nowPlaying.isInteractive && interactiveUi != null) {
                val srcLen = interactiveUi.sourceFrames ?: 0L
                val srcPos = interactiveUi.sourceFrame ?: 0L
                val frac = if (srcLen > 0L) (srcPos.toFloat() / srcLen.toFloat()).coerceIn(0f, 1f) else 0f
                SmoothProgressIndicator(progress = frac, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), barHeight = 5.dp)
            } else {
                MkwSlider(
                    value = displayedProgress,
                    onValueChange = { fraction ->
                        scrubbing = true
                        scrubFraction = fraction.coerceIn(0f, 1f)
                    },
                    onValueChangeFinished = {
                        val target = scrubFraction
                        pendingSeek = target
                        scrubbing = false
                        controller.seekToFraction(target)
                    },
                    enabled = nowPlaying.active && nowPlaying.totalFrames > 0L,
                    showThumb = nowPlaying.active && nowPlaying.totalFrames > 0L,
                    smoothProgress = true,
                    snapImmediate = scrubbing || pendingSeek != null,
                    resetKey = nowPlaying.trackKey,
                    specialStyle = nowPlaying.specialStyle,
                    markers = activeMarkers,
                    hoverLabelProvider = { f ->
                        if (nowPlaying.durationMs > 0L) {
                            val ms = (nowPlaying.durationMs * f).toLong()
                            val base = formatMillisMmSs(ms)
                            val ch = nowPlaying.specialChapterLabel
                            if (!ch.isNullOrBlank()) "$base · $ch" else base
                        } else null
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Left: Artwork + Title + Favorite + Marker
            Row(
                modifier = Modifier.weight(1.05f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = MkwKitTokens.Shape.thumb,
                    color = MkwKitTokens.Palette.inset,
                    border = BorderStroke(1.dp, MkwKitTokens.Palette.hairline),
                    modifier = Modifier
                        .size(46.dp)
                        .clip(MkwKitTokens.Shape.thumb)
                        .clickable(enabled = nowPlaying.isInteractive) { onOpenConsole() },
                ) {
                    if (cover != null) {
                        Image(cover.bitmap, contentDescription = null, contentScale = ContentScale.Crop)
                    } else {
                        PackOrVectorArtwork(
                            packDir = packDir,
                            packCandidates = nowPlaying.courseCode?.let { DesktopArtworkCache.mapStagePinCandidates(it) }.orEmpty(),
                            vectorName = DesktopArtworkCache.stageVectorName(nowPlaying.courseCode),
                            fallbackIcon = Icons.Rounded.MusicNote,
                            fallbackTint = MkwKitTokens.Palette.outlineInk,
                            modifier = Modifier.padding(4.dp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = nowPlaying.title.ifBlank { dstr("nothing_playing") },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (nowPlaying.active) MkwKitTokens.Palette.ink else MkwKitTokens.Palette.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (nowPlaying.isInteractive && interactiveUi != null) {
                            MkwBadge(text = stageText(interactiveUi.stageKey, interactiveUi.courseCode), tone = MkwBadgeTone.Rose, tabular = false)
                        } else if (!nowPlaying.specialChapterLabel.isNullOrBlank()) {
                            MkwBadge(text = nowPlaying.specialChapterLabel, tone = MkwBadgeTone.Rose, tabular = false)
                        }
                    }
                    if (nowPlaying.subtitle.isNotBlank()) {
                        Text(
                            text = nowPlaying.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MkwKitTokens.Palette.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (nowPlaying.trackKey != null) {
                    MkwIconButton(
                        icon = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = str(if (isFav) "discovery_favorite_remove" else "discovery_favorite_add"),
                        tintOverride = if (isFav) MkwKitTokens.Palette.crimson else MkwKitTokens.Palette.inkSecondary,
                        visualSize = 32.dp,
                        onClick = { controller.toggleFavorite(nowPlaying.trackKey) },
                    )
                    if (!nowPlaying.isInteractive) {
                        MkwIconButton(
                            icon = Icons.Rounded.BookmarkAdd,
                            contentDescription = str("marker_add_chip"),
                            shortcut = "Ctrl+M",
                            visualSize = 32.dp,
                            onClick = { controller.addMarkerAtCurrentPosition() },
                        )
                    }
                }
            }

            // Center: Primary Transport Controls
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!nowPlaying.isInteractive) {
                    MkwIconButton(
                        icon = Icons.Rounded.Shuffle,
                        contentDescription = str(if (queueSnap.shuffle) "jukebox_shuffle_on" else "jukebox_shuffle"),
                        tone = if (queueSnap.shuffle) MkwIconButtonTone.Rose else MkwIconButtonTone.Plain,
                        visualSize = 34.dp,
                        onClick = { controller.toggleShuffle() },
                    )
                    MkwIconButton(
                        icon = Icons.Rounded.SkipPrevious,
                        contentDescription = str("jukebox_previous"),
                        shortcut = "Ctrl+←",
                        visualSize = 36.dp,
                        enabled = nowPlaying.active,
                        onClick = { controller.skipPrevious() },
                    )
                }

                MkwIconButton(
                    icon = if (nowPlaying.playing && !nowPlaying.paused) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = str(if (nowPlaying.playing && !nowPlaying.paused) "interactive_pause" else "interactive_resume"),
                    shortcut = "Space",
                    tone = MkwIconButtonTone.Ink,
                    visualSize = 44.dp,
                    iconSize = 24.dp,
                    enabled = nowPlaying.active || interactiveUi != null,
                    onClick = { controller.togglePlayPause() },
                )

                if (!nowPlaying.isInteractive) {
                    MkwIconButton(
                        icon = Icons.Rounded.SkipNext,
                        contentDescription = str("jukebox_next"),
                        shortcut = "Ctrl+→",
                        visualSize = 36.dp,
                        enabled = nowPlaying.active,
                        onClick = { controller.skipNext() },
                    )
                    MkwIconButton(
                        icon = if (queueSnap.repeatMode == LinearQueue.RepeatMode.SINGLE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = str(
                            when (queueSnap.repeatMode) {
                                LinearQueue.RepeatMode.OFF -> "jukebox_repeat_off"
                                LinearQueue.RepeatMode.LIST -> "jukebox_repeat_list"
                                LinearQueue.RepeatMode.SINGLE -> "jukebox_repeat_single"
                            },
                        ),
                        tone = if (queueSnap.repeatMode != LinearQueue.RepeatMode.OFF) MkwIconButtonTone.Rose else MkwIconButtonTone.Plain,
                        visualSize = 34.dp,
                        onClick = { controller.cycleRepeatMode() },
                    )
                } else {
                    MkwIconButton(
                        icon = Icons.Rounded.Stop,
                        contentDescription = str("interactive_stop"),
                        tone = MkwIconButtonTone.Bordered,
                        tintOverride = MkwKitTokens.Palette.danger,
                        visualSize = 36.dp,
                        enabled = nowPlaying.active,
                        onClick = { controller.stopInteractivePerformance() },
                    )
                }
            }

            // Right: Utility Controls (Speed/Pitch, Loop Policy, Equalizer) + Visualizer + Clock + Volume
            Row(
                modifier = Modifier.weight(1.1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
            ) {
                if (visualizerEnabled && nowPlaying.playing) {
                    LiveSpectrumVisualizer(bands = spectrumBars, modifier = Modifier.width(56.dp).height(22.dp))
                }

                MkwIconButton(
                    icon = Icons.Rounded.Speed,
                    contentDescription = str("speed_pitch_title"),
                    tone = if (speedModified) MkwIconButtonTone.Rose else MkwIconButtonTone.Plain,
                    visualSize = 30.dp,
                    iconSize = 17.dp,
                    onClick = onOpenSpeedPitch,
                )
                if (!nowPlaying.isInteractive) {
                    MkwIconButton(
                        icon = Icons.Rounded.Loop,
                        contentDescription = dstr("loop_policy_short"),
                        visualSize = 30.dp,
                        iconSize = 17.dp,
                        onClick = onOpenLoopPolicy,
                    )
                }
                MkwIconButton(
                    icon = Icons.Rounded.Equalizer,
                    contentDescription = str("eq_short_label"),
                    tone = if (eqActive) MkwIconButtonTone.Rose else MkwIconButtonTone.Plain,
                    visualSize = 30.dp,
                    iconSize = 17.dp,
                    onClick = onOpenEqualizer,
                )

                val timeLabel = if (nowPlaying.isInteractive && interactiveUi != null) {
                    val sr = interactiveUi.transportRate.coerceAtLeast(1)
                    "${formatMillisMmSs((interactiveUi.sourceFrame ?: 0L) * 1000L / sr)} / ${formatMillisMmSs((interactiveUi.sourceFrames ?: 0L) * 1000L / sr)}"
                } else {
                    val displayPosMs = if (scrubbing || pendingSeek != null) {
                        (nowPlaying.durationMs * displayedProgress).toLong()
                    } else {
                        nowPlaying.positionMs
                    }
                    "${formatMillisMmSs(displayPosMs)} / ${formatMillisMmSs(nowPlaying.durationMs)}"
                }
                Text(
                    text = timeLabel,
                    style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                    color = MkwKitTokens.Palette.inkSecondary,
                )

                MkwIconButton(
                    icon = if (masterVolume <= 0.005f) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = dstr("mute_toggle"),
                    shortcut = "M",
                    visualSize = 30.dp,
                    iconSize = 17.dp,
                    onClick = { controller.toggleMute() },
                )

                MkwSlider(
                    value = masterVolume,
                    onValueChange = { controller.setMasterVolume(it) },
                    showThumb = true,
                    modifier = Modifier.width(86.dp),
                )
            }
        }
    }
}

@Composable
private fun DesktopSleepTimerDialog(
    sleepTimer: com.mylittleblover.mkwplayer.player.SleepTimerState,
    onStartMinutes: (Int) -> Unit,
    onAfterTrack: () -> Unit,
    onExtend5m: () -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
) {
    MkwDialog(
        onDismissRequest = onDismiss,
        title = str("sleep_timer_title"),
        dismissButton = if (sleepTimer.active) {
            { MkwGhostButton(text = str("sleep_timer_cancel"), onClick = onCancel) }
        } else null,
        confirmButton = {
            MkwSecondaryButton(text = str("interactive_close"), size = MkwButtonSize.Compact, onClick = onDismiss)
        },
    ) {
        if (sleepTimer.active) {
            MkwCard(tone = MkwSurfaceTone.RoseTint, selected = true, contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = when (sleepTimer.mode) {
                            SleepTimerMode.COUNTDOWN -> str("sleep_timer_remaining_fmt", formatCountdownMs(sleepTimer.remainingMs))
                            SleepTimerMode.AFTER_CURRENT_TRACK -> str("sleep_timer_after_track_hint")
                            SleepTimerMode.OFF -> str("sleep_timer_off")
                        },
                        style = MkwKitTokens.tabular(MaterialTheme.typography.labelLarge),
                        fontWeight = FontWeight.SemiBold,
                        color = MkwKitTokens.Palette.crimsonDeep,
                    )
                    if (sleepTimer.mode == SleepTimerMode.COUNTDOWN) {
                        MkwSecondaryButton(text = str("sleep_timer_extend_5m"), size = MkwButtonSize.Compact, onClick = onExtend5m)
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (mins in listOf(15, 30, 45, 60)) {
                MkwFilterPill(
                    label = str("sleep_timer_minutes_fmt", mins),
                    selected = false,
                    onClick = { onStartMinutes(mins) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        MkwSecondaryButton(
            text = str("sleep_timer_after_track"),
            leadingIcon = Icons.Rounded.AutoAwesome,
            onClick = onAfterTrack,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun workspaceTitle(tab: DesktopNavTab, detail: DesktopDetail?): String = when (detail) {
    is DesktopDetail.Course -> LocalDesktopStrings.current.localizedName(detail.code, str("nav_course"))
    is DesktopDetail.Interactive -> str("discovery_interactive")
    is DesktopDetail.FlowEditor -> str("flow_editor_title")
    is DesktopDetail.Route -> str("nav_routes")
    is DesktopDetail.Playlist -> if (detail.isFavorites) str("pinned_favorites_title") else str("discovery_playlists")
    is DesktopDetail.Equalizer -> str("eq_title")
    null -> when (tab) {
        DesktopNavTab.HOME -> str("discovery_home")
        DesktopNavTab.MEDIA -> str("discovery_media")
        DesktopNavTab.WORLD_MAP -> str("nav_map")
        DesktopNavTab.PLAYLISTS -> str("discovery_playlists")
        DesktopNavTab.SETTINGS -> str("settings_title")
    }
}
