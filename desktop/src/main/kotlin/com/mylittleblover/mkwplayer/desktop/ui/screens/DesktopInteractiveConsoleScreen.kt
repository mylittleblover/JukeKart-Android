package com.mylittleblover.mkwplayer.desktop.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mylittleblover.mkwplayer.audio.EngineSnapshot
import com.mylittleblover.mkwplayer.audio.EqualizerPreset
import com.mylittleblover.mkwplayer.audio.MasterDspStateConfig
import com.mylittleblover.mkwplayer.audio.PlaybackRateConfig
import com.mylittleblover.mkwplayer.desktop.art.DesktopArtworkCache
import com.mylittleblover.mkwplayer.desktop.art.PackOrVectorArtwork
import com.mylittleblover.mkwplayer.desktop.art.rememberPackArtwork
import com.mylittleblover.mkwplayer.desktop.art.rememberVectorDrawable
import com.mylittleblover.mkwplayer.desktop.i18n.LocalDesktopStrings
import com.mylittleblover.mkwplayer.desktop.i18n.dstr
import com.mylittleblover.mkwplayer.desktop.i18n.str
import com.mylittleblover.mkwplayer.desktop.player.DesktopInteractiveUi
import com.mylittleblover.mkwplayer.desktop.player.DesktopPlayerController
import com.mylittleblover.mkwplayer.desktop.ui.kit.AppMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.DesktopKeycap
import com.mylittleblover.mkwplayer.desktop.ui.kit.LiveSpectrumVisualizer
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadge
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadgeTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwButtonSize
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwCard
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDangerButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDialog
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDivider
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwFilterPill
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwGhostButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButtonTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwInkButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwInsetBox
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwOptionRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwPrimaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwRoseButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSecondaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSectionHeader
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSegmentedBar
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSelectionOption
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSelectorRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSlider
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSurfaceTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSwitch
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwUtilityDock
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwUtilityTile
import com.mylittleblover.mkwplayer.desktop.ui.kit.SmoothProgressIndicator
import com.mylittleblover.mkwplayer.desktop.ui.kit.equalizerPresetLabel
import com.mylittleblover.mkwplayer.desktop.ui.kit.formatCountdownIntegerSeconds
import com.mylittleblover.mkwplayer.desktop.ui.kit.formatCountdownMs
import com.mylittleblover.mkwplayer.desktop.ui.kit.interactiveTimedActionLabel
import com.mylittleblover.mkwplayer.desktop.ui.kit.recordingVersionLabel
import com.mylittleblover.mkwplayer.desktop.ui.kit.rememberReducedMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.stageText
import com.mylittleblover.mkwplayer.desktop.ui.kit.suiteVariantLabel
import com.mylittleblover.mkwplayer.desktop.ui.kit.syncPointText
import com.mylittleblover.mkwplayer.player.InteractiveTimedAction
import com.mylittleblover.mkwplayer.ui.home.ExtraMusicCatalog
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.util.Locale

private enum class ConsoleRailTab {
    COURSES,
    EXTRA_INTERACTIVE,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesktopInteractiveConsoleScreen(
    controller: DesktopPlayerController,
    onOpenFlowEditor: (String) -> Unit,
) {
    val strings = LocalDesktopStrings.current
    val courses by controller.courses.collectAsState()
    val selectedCourse by controller.selectedConsoleCourse.collectAsState()
    val interactiveUi by controller.interactiveUi.collectAsState()
    val nowPlaying by controller.nowPlaying.collectAsState()
    val settings by controller.settings.collectAsState()
    val packDir by controller.activePackDir.collectAsState()
    val favorites by controller.favorites.collectAsState()
    val spectrumBars by controller.spectrumBars.collectAsState()
    val interactiveTimer by controller.interactiveTimer.collectAsState()
    val reduceMotion = rememberReducedMotion()

    var railTab by remember { mutableStateOf(ConsoleRailTab.COURSES) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }
    var showEqDialog by remember { mutableStateOf(false) }
    var showFadeDialog by remember { mutableStateOf(false) }

    val unlockUi by controller.unlockUi.collectAsState()
    val staffUnlocked by controller.staffCreditsUnlocked.collectAsState()
    val interactiveTitleItem = remember(controller.extraMusicCatalog, unlockUi.specialUnlocked, staffUnlocked) {
        controller.extraMusicCatalog.otherMusic
            .filterIsInstance<ExtraMusicCatalog.OtherMusicItem.InteractiveTitle>()
            .firstOrNull { controller.isExtraTrackVisible(it.id) }
    }
    val sfcTracks = remember(controller.extraMusicCatalog, unlockUi.specialUnlocked, staffUnlocked) {
        controller.extraMusicCatalog.sfcCourses.filter { controller.isExtraTrackVisible(it.id) }
    }
    val battleTracks = remember(controller.extraMusicCatalog, unlockUi.specialUnlocked, staffUnlocked) {
        controller.extraMusicCatalog.battleTracks.filter { controller.isExtraTrackVisible(it.id) }
    }

    val activeUi = interactiveUi
    val displayCourseCode = activeUi?.courseCode ?: selectedCourse
    val courseItem = courses.firstOrNull { it.code.equals(displayCourseCode, ignoreCase = true) }
    val activeKey = activeUi?.targetId ?: "course:$displayCourseCode"
    val isFavorite = activeKey in favorites
    val isExtraActive = activeUi != null && activeUi.courseCode == null

    Row(modifier = Modifier.fillMaxSize()) {
        // ── Left Interactive Selector Rail (Courses + Title / SFC / Battle) ──
        Column(
            modifier = Modifier
                .width(276.dp)
                .fillMaxHeight()
                .background(MkwKitTokens.Palette.card)
                .padding(MkwKitTokens.Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(MkwKitTokens.Spacing.sm),
        ) {
            Text(
                text = dstr("console_course_list"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MkwKitTokens.Palette.ink,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            MkwSegmentedBar(
                items = ConsoleRailTab.entries,
                selected = railTab,
                labelOf = { tab ->
                    when (tab) {
                        ConsoleRailTab.COURSES -> strings.desktop("console_group_courses")
                        ConsoleRailTab.EXTRA_INTERACTIVE -> strings.desktop("console_group_extra")
                    }
                },
                onSelect = { railTab = it },
            )

            when (railTab) {
                ConsoleRailTab.COURSES -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(courses, key = { it.code }) { item ->
                            val isSelected = !isExtraActive && displayCourseCode.equals(item.code, ignoreCase = true)
                            val isLive = activeUi?.performing == true && activeUi.courseCode.equals(item.code, ignoreCase = true)
                            ConsoleRailRow(
                                title = strings.localizedName(item.code, item.code),
                                subtitle = if (item.hasPackAudio) {
                                    dstr("medleys_count", item.medleys.size)
                                } else {
                                    str("interactive_audio_missing")
                                },
                                courseCode = item.code,
                                packDir = packDir,
                                selected = isSelected,
                                live = isLive,
                                enabled = item.hasPackAudio,
                                onClick = {
                                    controller.selectConsoleCourse(item.code)
                                    if (item.hasPackAudio) {
                                        controller.openInteractiveCourse(item.code, autoStart = false)
                                    }
                                },
                            )
                        }
                    }
                }
                ConsoleRailTab.EXTRA_INTERACTIVE -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (interactiveTitleItem != null) {
                            item(key = "extra_title") {
                                val titleName = interactiveTitleItem.localizedName(strings.languageTag)
                                ConsoleRailRow(
                                    title = titleName,
                                    subtitle = str("discovery_other"),
                                    courseCode = null,
                                    packDir = packDir,
                                    packCandidates = listOfNotNull(interactiveTitleItem.artwork, "media_other_music.png", "album.webp"),
                                    selected = activeUi?.targetId == "extra:title",
                                    live = activeUi?.performing == true && activeUi.targetId == "extra:title",
                                    enabled = packDir != null,
                                    onClick = { controller.openInteractiveTitle(autoStart = false) },
                                )
                            }
                        }
                        if (sfcTracks.isNotEmpty()) {
                            item(key = "hdr_sfc") {
                                Text(
                                    text = str("discovery_vs_sfc"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MkwKitTokens.Palette.inkSecondary,
                                    modifier = Modifier.padding(start = 6.dp, top = 8.dp, bottom = 2.dp),
                                )
                            }
                            items(sfcTracks, key = { "sfc:${it.id}" }) { track ->
                                val id = "sfc:${track.id}"
                                ConsoleRailRow(
                                    title = track.localizedName(strings.languageTag),
                                    subtitle = str("discovery_interactive"),
                                    courseCode = null,
                                    packDir = packDir,
                                    packCandidates = listOfNotNull(track.artwork, "mode_vs.png", "album.webp"),
                                    selected = activeUi?.targetId == id,
                                    live = activeUi?.performing == true && activeUi.targetId == id,
                                    enabled = packDir != null,
                                    onClick = { controller.openInteractiveTwoState(track, isBattle = false, autoStart = false) },
                                )
                            }
                        }
                        if (battleTracks.isNotEmpty()) {
                            item(key = "hdr_battle") {
                                Text(
                                    text = str("discovery_battle"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MkwKitTokens.Palette.inkSecondary,
                                    modifier = Modifier.padding(start = 6.dp, top = 8.dp, bottom = 2.dp),
                                )
                            }
                            items(battleTracks, key = { "battle:${it.id}" }) { track ->
                                val id = "battle:${track.id}"
                                ConsoleRailRow(
                                    title = track.localizedName(strings.languageTag),
                                    subtitle = str("discovery_battle"),
                                    courseCode = null,
                                    packDir = packDir,
                                    packCandidates = listOfNotNull(track.artwork, "mode_balloon.png", "album.webp"),
                                    selected = activeUi?.targetId == id,
                                    live = activeUi?.performing == true && activeUi.targetId == id,
                                    enabled = packDir != null,
                                    onClick = { controller.openInteractiveTwoState(track, isBattle = true, autoStart = false) },
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(Modifier.fillMaxHeight().width(1.dp).background(MkwKitTokens.Palette.hairline))

        // ── Right Main Performance Workspace (Engine-Faithful Android Parity) ──
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Track / Course Header Card
            val headerTitle = activeUi?.title ?: strings.localizedName(displayCourseCode, displayCourseCode)
            val coverCandidates = if (isExtraActive) {
                nowPlaying.artworkCandidates.ifEmpty { listOf("album.webp", "album.png") }
            } else {
                DesktopArtworkCache.courseCoverCandidates(displayCourseCode)
            }
            val coverArt = rememberPackArtwork(packDir, coverCandidates)
            val stageIconVec = rememberVectorDrawable(
                if (isExtraActive) null else DesktopArtworkCache.stageVectorName(displayCourseCode),
            )

            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(MkwKitTokens.Shape.control)
                            .background(MkwKitTokens.Palette.inset)
                            .border(MkwKitTokens.Stroke.hairline, MkwKitTokens.Palette.hairline, MkwKitTokens.Shape.control),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (coverArt != null) {
                            Image(
                                bitmap = coverArt.bitmap,
                                contentDescription = headerTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (!isExtraActive) {
                                PackOrVectorArtwork(
                                    packDir = packDir,
                                    packCandidates = DesktopArtworkCache.mapStagePinCandidates(displayCourseCode),
                                    vectorName = DesktopArtworkCache.stageVectorName(displayCourseCode),
                                    modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp).size(34.dp),
                                )
                            }
                        } else if (!isExtraActive) {
                            PackOrVectorArtwork(
                                packDir = packDir,
                                packCandidates = DesktopArtworkCache.mapStagePinCandidates(displayCourseCode),
                                vectorName = DesktopArtworkCache.stageVectorName(displayCourseCode),
                                contentDescription = headerTitle,
                                fallbackIcon = Icons.Rounded.GraphicEq,
                                fallbackTint = MkwKitTokens.Palette.crimson,
                                modifier = Modifier.size(62.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = MkwKitTokens.Palette.crimson,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MkwBadge(
                                text = str("interactive_title"),
                                tone = if (activeUi?.performing == true) MkwBadgeTone.Crimson else MkwBadgeTone.Rose,
                            )
                            if (activeUi != null) {
                                MkwBadge(
                                    text = stageText(activeUi.stageKey, activeUi.courseCode),
                                    tone = MkwBadgeTone.Neutral,
                                )
                            }
                            if (interactiveTimer.active) {
                                MkwBadge(
                                    text = "${formatCountdownMs(interactiveTimer.remainingMs)} · ${
                                        interactiveTimer.action?.let { interactiveTimedActionLabel(strings, it) }.orEmpty()
                                    }",
                                    tone = MkwBadgeTone.Ink,
                                    leadingIcon = Icons.Rounded.Alarm,
                                )
                            }
                        }
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MkwKitTokens.Palette.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            DesktopKeycap("Space")
                            DesktopKeycap("N")
                            DesktopKeycap("L")
                            DesktopKeycap("E")
                            DesktopKeycap("1–5")
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MkwIconButton(
                            icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) str("discovery_favorite_remove") else str("discovery_favorite_add"),
                            tone = if (isFavorite) MkwIconButtonTone.Rose else MkwIconButtonTone.Bordered,
                            tintOverride = if (isFavorite) MkwKitTokens.Palette.crimson else null,
                            onClick = { controller.toggleFavorite(activeKey) },
                        )
                        if (!isExtraActive) {
                            MkwSecondaryButton(
                                text = dstr("discover_flow_cta"),
                                size = MkwButtonSize.Compact,
                                leadingIcon = Icons.Rounded.Tune,
                                onClick = { onOpenFlowEditor(displayCourseCode) },
                            )
                        }
                    }
                }
            }

            // Optional Live Spectrum Visualizer
            AnimatedVisibility(
                visible = settings.liveVisualizerEnabled && activeUi?.performing == true,
                enter = MkwMotion.panelEnter(reduceMotion),
                exit = MkwMotion.panelExit(reduceMotion),
            ) {
                MkwCard(tone = MkwSurfaceTone.White, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
                    LiveSpectrumVisualizer(
                        bands = spectrumBars,
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                    )
                }
            }

            // 2. Authentic Engine Control Surface (Strictly mirrors Android InteractivePlaybackControls)
            if (activeUi == null) {
                MkwCard(tone = MkwSurfaceTone.White, contentPadding = PaddingValues(20.dp)) {
                    MkwSectionHeader(
                        title = dstr("console_engine_controls"),
                        subtitle = dstr("console_engine_idle_hint"),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MkwPrimaryButton(
                            text = str("interactive_start"),
                            size = MkwButtonSize.Hero,
                            leadingIcon = Icons.Rounded.PlayArrow,
                            enabled = courseItem?.hasPackAudio == true,
                            onClick = { controller.openInteractiveCourse(displayCourseCode, autoStart = true) },
                        )
                        if (courseItem?.hasPackAudio != true) {
                            Text(
                                text = str("interactive_audio_missing"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MkwKitTokens.Palette.inkSecondary,
                            )
                        }
                    }
                }
            } else {
                // Read-only Engine Source Clock (NEVER seekable in Interactive Mode!)
                val sourceFrame = activeUi.sourceFrame ?: 0L
                val sourceFrames = activeUi.sourceFrames?.coerceAtLeast(1L) ?: 1L
                val sourceFraction = (sourceFrame.toFloat() / sourceFrames.toFloat()).coerceIn(0f, 1f)
                val sr = activeUi.transportRate.coerceAtLeast(1)

                MkwCard(tone = MkwSurfaceTone.White, contentPadding = PaddingValues(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PulsingStatusDot(
                                active = activeUi.performing && !nowPlaying.paused && !activeUi.fading,
                                paused = nowPlaying.paused,
                                fading = activeUi.fading,
                            )
                            Text(
                                text = str("interactive_current_stage_label"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MkwKitTokens.Palette.inkSecondary,
                            )
                            Text(
                                text = stageText(activeUi.stageKey, activeUi.courseCode),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MkwKitTokens.Palette.ink,
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (activeUi.performing) {
                                Text(
                                    text = str("interactive_voice_count", activeUi.voiceCount),
                                    style = MkwKitTokens.tabular(MaterialTheme.typography.labelMedium),
                                    color = MkwKitTokens.Palette.inkSecondary,
                                )
                            }
                            Text(
                                text = "${EngineSnapshot.formatPosition(sourceFrame, sr)} / ${EngineSnapshot.formatPosition(sourceFrames, sr)}",
                                style = MkwKitTokens.tabular(MaterialTheme.typography.labelLarge),
                                fontWeight = FontWeight.SemiBold,
                                color = MkwKitTokens.Palette.ink,
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    SmoothProgressIndicator(
                        progress = if (activeUi.performing) sourceFraction else 0f,
                        modifier = Modifier.fillMaxWidth(),
                        barHeight = 6.dp,
                        resetKey = "${activeUi.targetId}:${activeUi.currentSegment}",
                    )
                    val loopStart = activeUi.loopStart
                    val loopEnd = activeUi.loopEnd
                    if (loopStart != null && loopEnd != null) {
                        Text(
                            text = str(
                                "interactive_loop_range",
                                EngineSnapshot.formatPosition(loopStart, sr),
                                EngineSnapshot.formatPosition(loopEnd, sr),
                            ),
                            style = MkwKitTokens.tabular(MaterialTheme.typography.bodySmall),
                            color = MkwKitTokens.Palette.inkSecondary,
                        )
                    }

                    // Queued Transition Countdown Banner (MkwMotion.panelEnter / panelExit)
                    AnimatedVisibility(
                        visible = activeUi.pendingSegment != null && activeUi.pendingStageKey != null,
                        enter = MkwMotion.panelEnter(reduceMotion),
                        exit = MkwMotion.panelExit(reduceMotion),
                    ) {
                        val targetLabel = stageText(activeUi.pendingStageKey.orEmpty(), activeUi.courseCode)
                        val countdownSec = activeUi.pendingCountdownFrames?.let { formatCountdownIntegerSeconds(it, sr) }
                        val bannerText = if (countdownSec != null) {
                            str("interactive_pending_countdown", targetLabel, countdownSec)
                        } else {
                            val syncDesc = syncPointText(
                                strings = strings,
                                sync = activeUi.pendingSyncPoint,
                                courseCode = activeUi.courseCode,
                                stageKey = activeUi.stageKey,
                                sourceCue = activeUi.pendingSourceCue,
                            )
                            if (syncDesc != null) {
                                str("interactive_pending_with_sync", targetLabel, syncDesc)
                            } else {
                                str("interactive_pending_next_cue", targetLabel)
                            }
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            shape = MkwKitTokens.Shape.control,
                            color = MkwKitTokens.Palette.rose,
                            border = BorderStroke(MkwKitTokens.Stroke.hairline, MkwKitTokens.Palette.crimson.copy(alpha = 0.35f)),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = bannerText,
                                    style = MkwKitTokens.tabular(MaterialTheme.typography.bodyMedium),
                                    fontWeight = FontWeight.SemiBold,
                                    color = MkwKitTokens.Palette.crimsonDeep,
                                    modifier = Modifier.weight(1f),
                                )
                                if (activeUi.canCancelPending) {
                                    MkwSecondaryButton(
                                        text = str("interactive_action_cancel"),
                                        size = MkwButtonSize.Compact,
                                        leadingIcon = Icons.Rounded.Cancel,
                                        onClick = { controller.cancelInteractivePending() },
                                    )
                                }
                            }
                        }
                    }

                    // Active Fade-out Banner
                    AnimatedVisibility(
                        visible = activeUi.fading,
                        enter = MkwMotion.panelEnter(reduceMotion),
                        exit = MkwMotion.panelExit(reduceMotion),
                    ) {
                        val remSec = activeUi.fadeRemainingFrames?.let {
                            String.format(Locale.ROOT, "%.1f", it.toDouble() / sr.toDouble())
                        }
                        val fadeText = when {
                            remSec != null && nowPlaying.paused -> str("interactive_fade_paused", remSec)
                            remSec != null -> str("interactive_fade_remaining", remSec)
                            else -> str("interactive_fading")
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            shape = MkwKitTokens.Shape.control,
                            color = MkwKitTokens.Palette.dangerTint,
                            border = BorderStroke(MkwKitTokens.Stroke.hairline, MkwKitTokens.Palette.danger.copy(alpha = 0.35f)),
                        ) {
                            Text(
                                text = fadeText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                style = MkwKitTokens.tabular(MaterialTheme.typography.bodyMedium),
                                fontWeight = FontWeight.SemiBold,
                                color = MkwKitTokens.Palette.danger,
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Stopped vs Performing Primary Engine Action Zone
                    if (!activeUi.performing) {
                        // InteractiveEntryChooser (filtering Final/Final_Pre for Rainbow matching Android!)
                        val filteredEntries = activeUi.initialEntryChoices.filter { (_, label) ->
                            !(activeUi.courseCode == "Rainbow" && label in setOf("Final", "Final_Pre"))
                        }
                        if (filteredEntries.size > 1) {
                            val selectedLabel = stageText(
                                filteredEntries[activeUi.selectedEntrySegment]
                                    ?: activeUi.initialEntryChoices[activeUi.selectedEntrySegment].orEmpty(),
                                activeUi.courseCode,
                            )
                            MkwSelectorRow(
                                label = str("interactive_entry_hint"),
                                selectedLabel = selectedLabel,
                                sheetTitle = str("interactive_entry_sheet_title"),
                                sheetSubtitle = str("interactive_entry_sheet_subtitle"),
                                options = filteredEntries.entries.map { (segId, label) ->
                                    MkwSelectionOption(
                                        value = segId,
                                        label = stageText(label, activeUi.courseCode),
                                        selected = segId == activeUi.selectedEntrySegment,
                                    )
                                },
                                selectedValue = activeUi.selectedEntrySegment,
                                onSelect = { controller.selectInitialEntry(it) },
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        MkwPrimaryButton(
                            text = str("interactive_start"),
                            size = MkwButtonSize.Hero,
                            leadingIcon = Icons.Rounded.PlayArrow,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { controller.startInteractivePerformance() },
                        )
                    } else {
                        // Dynamic Engine-Legal InteractiveActionBar with smooth weight choreography
                        val showNext = activeUi.canAdvance && activeUi.currentRegion != 5
                        val showFast = activeUi.canFast
                        val showEnd = activeUi.canEnd && activeUi.currentRegion != 5

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MkwIconButton(
                                icon = if (nowPlaying.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = if (nowPlaying.paused) str("interactive_resume") else str("interactive_pause"),
                                tone = MkwIconButtonTone.Ink,
                                visualSize = 48.dp,
                                iconSize = 24.dp,
                                shortcut = "Space",
                                onClick = { controller.togglePlayPause() },
                            )

                            val nextW by animateFloatAsState(if (showNext) 1f else 0.001f, AppMotion.snapSpring, label = "w-next")
                            val fastW by animateFloatAsState(if (showFast) 1f else 0.001f, AppMotion.snapSpring, label = "w-fast")
                            val endW by animateFloatAsState(if (showEnd) 1f else 0.001f, AppMotion.snapSpring, label = "w-end")

                            if (showNext) {
                                MkwPrimaryButton(
                                    text = "${str("interactive_action_next")}  [N]",
                                    size = MkwButtonSize.Hero,
                                    leadingIcon = Icons.Rounded.SkipNext,
                                    enabled = !activeUi.fading,
                                    modifier = Modifier.weight(nextW.coerceAtLeast(0.1f)),
                                    onClick = { controller.triggerInteractiveAdvance() },
                                )
                            }
                            if (showFast) {
                                val fastLabel = if (activeUi.isBattleTrack) {
                                    stageText("BattleFast", null)
                                } else {
                                    str("interactive_action_fast")
                                }
                                MkwRoseButton(
                                    text = "$fastLabel  [L]",
                                    size = MkwButtonSize.Hero,
                                    leadingIcon = Icons.Rounded.Bolt,
                                    enabled = !activeUi.fading,
                                    modifier = Modifier.weight(fastW.coerceAtLeast(0.1f)),
                                    onClick = { controller.triggerInteractiveFinalLap() },
                                )
                            }
                            if (showEnd) {
                                MkwInkButton(
                                    text = "${str("interactive_action_end")}  [E]",
                                    size = MkwButtonSize.Hero,
                                    leadingIcon = Icons.Rounded.Flag,
                                    enabled = !activeUi.fading,
                                    modifier = Modifier.weight(endW.coerceAtLeast(0.1f)),
                                    onClick = { controller.triggerInteractiveOutro(null) },
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Hold-to-Fade-Stop InteractiveStopBar (Asymmetric press/release choreography!)
                        InteractiveStopBar(
                            enabled = activeUi.canFadeStop,
                            onTapStop = { controller.stopInteractivePerformance() },
                            onHoldFadeStop = { showFadeDialog = true },
                        )
                    }
                }

                // 3. Arrangement Controls Card (Outross, Recording Versions, DK 5-Lap Regions, Koopa Speaker)
                val hasArrangementControls = activeUi.performing && (
                    (activeUi.reachableOutros.size > 1 && activeUi.canEnd) ||
                        activeUi.versionNumbers.isNotEmpty() ||
                        activeUi.regionNumbers.isNotEmpty() ||
                        activeUi.hasSpeakerOverlay
                    )
                AnimatedVisibility(
                    visible = hasArrangementControls,
                    enter = MkwMotion.panelEnter(reduceMotion),
                    exit = MkwMotion.panelExit(reduceMotion),
                ) {
                    MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Specific Outro Chooser
                            if (activeUi.reachableOutros.size > 1 && activeUi.canEnd) {
                                MkwSelectorRow(
                                    label = str("interactive_outro_label"),
                                    selectedLabel = str("interactive_outro_pick"),
                                    sheetTitle = str("interactive_outro_pick"),
                                    sheetSubtitle = str("interactive_ending_hint"),
                                    showSelectionRadio = false,
                                    enabled = !activeUi.fading,
                                    options = activeUi.reachableOutros.map { num ->
                                        MkwSelectionOption(
                                            value = num,
                                            label = stageText("Outro%02d".format(num), activeUi.courseCode),
                                        )
                                    },
                                    onSelect = { num -> controller.triggerInteractiveOutro(num) },
                                )
                            }

                            // Recording Version Chooser (Boo Cinema / Starview Peak)
                            if (activeUi.versionNumbers.isNotEmpty()) {
                                val versionHint = when (activeUi.courseCode) {
                                    "SnowMountain" -> str("recording_version_hint_snow")
                                    "Cinema" -> str("recording_version_hint_cinema")
                                    else -> str("recording_version_hint")
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = str("recording_version"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MkwKitTokens.Palette.ink,
                                    )
                                    Text(
                                        text = versionHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MkwKitTokens.Palette.inkSecondary,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        activeUi.versionNumbers.forEach { num ->
                                            val isCur = activeUi.currentVersion == num
                                            val isAvail = num in activeUi.availableVersions && !activeUi.fading
                                            MkwFilterPill(
                                                label = recordingVersionLabel(num, activeUi.courseCode),
                                                selected = isCur,
                                                enabled = isCur || isAvail,
                                                onClick = { if (!isCur) controller.selectRecordingVersion(num) },
                                            )
                                        }
                                    }
                                }
                            }

                            // DK Spaceport 5-Lap Regions
                            if (activeUi.regionNumbers.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = str("music_region"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MkwKitTokens.Palette.ink,
                                    )
                                    Text(
                                        text = str("music_region_hint"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MkwKitTokens.Palette.inkSecondary,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        activeUi.regionNumbers.forEach { num ->
                                            val isCur = activeUi.currentRegion == num
                                            val isAvail = num in activeUi.availableRegions && !activeUi.fading
                                            MkwFilterPill(
                                                label = str("music_region_number", num),
                                                selected = isCur,
                                                enabled = isCur || isAvail,
                                                onClick = { if (!isCur) controller.selectMusicRegion(num) },
                                            )
                                        }
                                    }
                                }
                            }

                            // Koopa Troopa Beach Phase-Locked Speaker Overlay
                            if (activeUi.hasSpeakerOverlay) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Speaker,
                                        contentDescription = null,
                                        tint = MkwKitTokens.Palette.crimson,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = str("discovery_speaker_overlay"),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MkwKitTokens.Palette.ink,
                                        )
                                        Text(
                                            text = str("discovery_speaker_overlay_hint"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MkwKitTokens.Palette.inkSecondary,
                                        )
                                    }
                                    MkwSwitch(
                                        checked = activeUi.speakerEnabled,
                                        onCheckedChange = { controller.toggleSpeakerOverlay() },
                                        enabled = !activeUi.fading,
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Authentic MkwUtilityDock (Interactive Timer · Speed/Pitch · 5-Band EQ · Fade Stop)
                MkwUtilityDock {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        MkwUtilityTile(
                            icon = Icons.Rounded.Alarm,
                            label = if (interactiveTimer.active) {
                                formatCountdownMs(interactiveTimer.remainingMs)
                            } else {
                                str("interactive_timer_button")
                            },
                            active = interactiveTimer.active,
                            enabled = activeUi.performing,
                            modifier = Modifier.weight(1f),
                            onClick = { showTimerDialog = true },
                        )
                        val rateModified = kotlin.math.abs(settings.rateConfig.speed - 1f) > 0.005f ||
                            kotlin.math.abs(settings.rateConfig.pitchSemitones) > 0.05f
                        MkwUtilityTile(
                            icon = Icons.Rounded.Speed,
                            label = if (rateModified) {
                                String.format(Locale.ROOT, "%.2fx", settings.rateConfig.speed)
                            } else {
                                str("speed_pitch_button")
                            },
                            active = rateModified,
                            modifier = Modifier.weight(1f),
                            onClick = { showRateDialog = true },
                        )
                        val eqActive = settings.dspConfig.eqEnabled ||
                            settings.dspConfig.bassBoostPercent > 0 ||
                            settings.dspConfig.loudnessDb > 0.05f
                        MkwUtilityTile(
                            icon = Icons.Rounded.Equalizer,
                            label = str("eq_short_label"),
                            active = eqActive,
                            modifier = Modifier.weight(1f),
                            onClick = { showEqDialog = true },
                        )
                        MkwUtilityTile(
                            icon = Icons.Rounded.Stop,
                            label = str("interactive_fade_choose"),
                            active = activeUi.fading,
                            enabled = activeUi.canFadeStop,
                            modifier = Modifier.weight(1f),
                            onClick = { showFadeDialog = true },
                        )
                    }
                }

                // Available Stage Structure Badges
                if (activeUi.availableStageKeys.isNotEmpty()) {
                    MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            activeUi.availableStageKeys.forEach { key ->
                                val isCur = key == activeUi.stageKey
                                val isPend = key == activeUi.pendingStageKey
                                MkwBadge(
                                    text = stageText(key, activeUi.courseCode),
                                    tone = when {
                                        isCur -> MkwBadgeTone.Crimson
                                        isPend -> MkwBadgeTone.Rose
                                        else -> MkwBadgeTone.Neutral
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // 5. Official Course Medleys & Connected Map Destinations (when viewing a course)
            if (!isExtraActive && courseItem != null) {
                if (courseItem.medleys.isNotEmpty()) {
                    MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(16.dp)) {
                        MkwSectionHeader(title = dstr("console_medleys_section"))
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            courseItem.medleys.forEach { medley ->
                                MkwSecondaryButton(
                                    text = "${suiteVariantLabel(strings, medley.normalizedSuiteVariant)} · ${
                                        EngineSnapshot.formatPosition(medley.totalFrames, 48_000)
                                    }",
                                    size = MkwButtonSize.Compact,
                                    leadingIcon = Icons.Rounded.PlayArrow,
                                    onClick = { controller.playCourseMedley(medley) },
                                )
                            }
                        }
                    }
                }

                val outgoing = controller.stageConnections?.neighbours(displayCourseCode).orEmpty()
                if (outgoing.isNotEmpty()) {
                    MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(16.dp)) {
                        MkwSectionHeader(title = dstr("console_connected_routes"))
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            outgoing.forEach { dest ->
                                val cleanDest = dest.removeSuffix("_00")
                                MkwFilterPill(
                                    label = strings.localizedName(cleanDest, cleanDest),
                                    selected = false,
                                    onClick = {
                                        controller.selectConsoleCourse(cleanDest)
                                        controller.openInteractiveCourse(cleanDest, autoStart = false)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ── Dialogs (Interactive Timer, Speed/Pitch, 5-Band EQ, Fade Stop) ──
    if (showTimerDialog && activeUi != null) {
        InteractiveTimerDialog(
            ui = activeUi,
            timerState = interactiveTimer,
            onArm = { sec, action ->
                controller.startInteractiveTimerSeconds(sec, action)
                showTimerDialog = false
            },
            onCancelTimer = {
                controller.cancelInteractiveTimer()
                showTimerDialog = false
            },
            onDismiss = { showTimerDialog = false },
        )
    }

    if (showRateDialog) {
        SpeedPitchQuickDialog(
            config = settings.rateConfig,
            onChange = { next -> controller.updateSettings { it.copy(rateConfig = next.normalized()) } },
            onDismiss = { showRateDialog = false },
        )
    }

    if (showEqDialog) {
        EqualizerQuickDialog(
            dsp = settings.dspConfig,
            onChange = { next -> controller.updateSettings { it.copy(dspConfig = next) } },
            onDismiss = { showEqDialog = false },
        )
    }

    if (showFadeDialog && activeUi != null) {
        MkwDialog(
            onDismissRequest = { showFadeDialog = false },
            title = str("interactive_fade_choose"),
            confirmButton = {
                MkwGhostButton(text = str("interactive_close"), onClick = { showFadeDialog = false })
            },
        ) {
            Text(
                text = str("interactive_fade_hint"),
                style = MaterialTheme.typography.bodySmall,
                color = MkwKitTokens.Palette.inkSecondary,
            )
            Spacer(Modifier.height(6.dp))
            listOf(1, 3, 5, 10).forEach { sec ->
                MkwOptionRow(
                    headline = str("interactive_fade_seconds", sec),
                    onClick = {
                        controller.fadeStopPerformance(sec)
                        showFadeDialog = false
                    },
                )
            }
        }
    }
}

@Composable
private fun ConsoleRailRow(
    title: String,
    subtitle: String,
    courseCode: String?,
    packDir: java.io.File?,
    selected: Boolean,
    live: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    packCandidates: List<String> = emptyList(),
) {
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    val effectiveCandidates = remember(courseCode, packCandidates) {
        if (packCandidates.isNotEmpty()) packCandidates
        else courseCode?.let { DesktopArtworkCache.mapStagePinCandidates(it) }.orEmpty()
    }
    val packArt = rememberPackArtwork(packDir, effectiveCandidates)
    val stageVec = if (packArt == null) rememberVectorDrawable(DesktopArtworkCache.stageVectorName(courseCode)) else null
    val bg by animateColorAsState(
        targetValue = when {
            selected -> MkwKitTokens.Palette.rose
            hovered && enabled -> MkwKitTokens.Palette.track
            else -> Color.Transparent
        },
        animationSpec = tween(130),
        label = "rail-bg",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MkwKitTokens.Shape.control)
            .background(bg)
            .border(
                width = if (selected) MkwKitTokens.Stroke.hairline else 0.dp,
                color = if (selected) MkwKitTokens.Palette.crimson.copy(alpha = 0.35f) else Color.Transparent,
                shape = MkwKitTokens.Shape.control,
            )
            .hoverable(src, enabled = enabled)
            .clickable(enabled = enabled, onClick = onClick)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (courseCode != null) {
            // Naked transparent stage_*.png diorama (pack-first, zero white square frame!)
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    packArt != null -> Image(
                        bitmap = packArt.bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        filterQuality = androidx.compose.ui.graphics.FilterQuality.High,
                        modifier = Modifier.fillMaxSize(),
                    )
                    stageVec != null -> Icon(
                        imageVector = stageVec,
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(30.dp),
                    )
                    else -> Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = if (selected) MkwKitTokens.Palette.crimson else MkwKitTokens.Palette.inkSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(MkwKitTokens.Shape.thumb)
                    .background(MkwKitTokens.Palette.ground)
                    .border(MkwKitTokens.Stroke.hairline, MkwKitTokens.Palette.hairline, MkwKitTokens.Shape.thumb),
                contentAlignment = Alignment.Center,
            ) {
                if (packArt != null) {
                    Image(
                        bitmap = packArt.bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        filterQuality = androidx.compose.ui.graphics.FilterQuality.High,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = if (selected) MkwKitTokens.Palette.crimson else MkwKitTokens.Palette.inkSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected || live) FontWeight.SemiBold else FontWeight.Medium,
                color = when {
                    !enabled -> MkwKitTokens.Palette.inkSecondary.copy(alpha = 0.5f)
                    selected -> MkwKitTokens.Palette.crimsonDeep
                    else -> MkwKitTokens.Palette.ink
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MkwKitTokens.Palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (live) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MkwKitTokens.Palette.crimson),
            )
        }
    }
}

/**
 * Emil's asymmetric press/release choreography:
 * - Quick click -> immediate `stopInteractivePerformance()`
 * - Press & hold (550ms linear fill sweep across crimson tint) -> triggers Fade-Out Stop dialog!
 * - Early release -> crisp `140ms easeOut` snap-back.
 */
@Composable
private fun InteractiveStopBar(
    enabled: Boolean,
    onTapStop: () -> Unit,
    onHoldFadeStop: () -> Unit,
) {
    val reduceMotion = rememberReducedMotion()
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Surface(
        shape = MkwKitTokens.Shape.pill,
        color = MkwKitTokens.Palette.dangerTint.copy(alpha = if (enabled) 0.7f else 0.35f),
        border = BorderStroke(MkwKitTokens.Stroke.border, MkwKitTokens.Palette.danger.copy(alpha = if (enabled) 0.35f else 0.15f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(MkwKitTokens.Shape.pill)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        var holdCompleted = false
                        val fillJob = scope.launch {
                            progress.snapTo(0f)
                            progress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = if (reduceMotion) 180 else 560, easing = LinearEasing),
                            )
                            holdCompleted = true
                            onHoldFadeStop()
                        }
                        val released = tryAwaitRelease()
                        fillJob.cancel()
                        if (!holdCompleted && released) {
                            onTapStop()
                        }
                        scope.launch {
                            progress.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = if (reduceMotion) 0 else 140, easing = AppMotion.easeOut),
                            )
                        }
                    },
                )
            },
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            // Hold fill bar
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                    .align(Alignment.CenterStart)
                    .background(MkwKitTokens.Palette.danger.copy(alpha = 0.24f)),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Stop,
                    contentDescription = null,
                    tint = MkwKitTokens.Palette.danger,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "${str("interactive_stop")} · ${str("interactive_stop_hold_hint")}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MkwKitTokens.Palette.danger,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PulsingStatusDot(active: Boolean, paused: Boolean, fading: Boolean) {
    val reduceMotion = rememberReducedMotion()
    val alpha = if (active && !reduceMotion) {
        val inf = rememberInfiniteTransition(label = "live-dot")
        inf.animateFloat(
            initialValue = 1f,
            targetValue = 0.3f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "live-dot-alpha",
        ).value
    } else 1f
    val color = when {
        fading -> MkwKitTokens.Palette.danger
        active -> MkwKitTokens.Palette.crimson
        paused -> MkwKitTokens.Palette.inkSecondary
        else -> MkwKitTokens.Palette.outlineInk
    }
    Box(
        modifier = Modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha)),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractiveTimerDialog(
    ui: DesktopInteractiveUi,
    timerState: com.mylittleblover.mkwplayer.player.InteractiveTimerState,
    onArm: (Long, InteractiveTimedAction) -> Unit,
    onCancelTimer: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalDesktopStrings.current
    val actions = remember(ui.targetId, ui.canAdvance, ui.canFast, ui.canEnd, ui.hasSpeakerOverlay) {
        buildList {
            if (ui.canAdvance) add(InteractiveTimedAction.Advance)
            if (ui.canFast) add(InteractiveTimedAction.ToggleFast)
            if (ui.canEnd) add(InteractiveTimedAction.TakeOutro(null))
            if (ui.hasSpeakerOverlay) add(InteractiveTimedAction.ToggleSpeakerOverlay)
            add(InteractiveTimedAction.FadeStop(3))
            add(InteractiveTimedAction.FadeStop(0))
        }
    }
    var selectedAction by remember(actions) { mutableStateOf(actions.first()) }
    var selectedSeconds by remember { mutableIntStateOf(60) }

    MkwDialog(
        onDismissRequest = onDismiss,
        title = str("interactive_timer_title"),
        dismissButton = {
            if (timerState.active) {
                MkwDangerButton(text = str("interactive_timer_cancel"), onClick = onCancelTimer)
            } else {
                MkwGhostButton(text = str("interactive_close"), onClick = onDismiss)
            }
        },
        confirmButton = {
            MkwPrimaryButton(
                text = str("interactive_timer_start"),
                onClick = { onArm(selectedSeconds.toLong(), selectedAction) },
            )
        },
    ) {
        Text(
            text = str("interactive_timer_hint"),
            style = MaterialTheme.typography.bodySmall,
            color = MkwKitTokens.Palette.inkSecondary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = str("interactive_timer_action_label"),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MkwKitTokens.Palette.inkSecondary,
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            actions.forEach { act ->
                MkwOptionRow(
                    headline = interactiveTimedActionLabel(strings, act),
                    selected = act == selectedAction,
                    onClick = { selectedAction = act },
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = str("interactive_timer_duration_label"),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MkwKitTokens.Palette.inkSecondary,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(15, 30, 60, 120, 300, 600).forEach { sec ->
                val label = if (sec < 60) str("interactive_timer_sec_fmt", sec) else str("interactive_timer_min_fmt", sec / 60)
                MkwFilterPill(
                    label = label,
                    selected = selectedSeconds == sec,
                    onClick = { selectedSeconds = sec },
                )
            }
        }
    }
}

@Composable
private fun SpeedPitchQuickDialog(
    config: PlaybackRateConfig,
    onChange: (PlaybackRateConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    MkwDialog(
        onDismissRequest = onDismiss,
        title = str("speed_pitch_title"),
        dismissButton = {
            MkwGhostButton(
                text = str("speed_pitch_reset"),
                onClick = { onChange(PlaybackRateConfig()) },
            )
        },
        confirmButton = {
            MkwPrimaryButton(text = str("interactive_close"), onClick = onDismiss)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(str("speed_label"), style = MaterialTheme.typography.labelLarge, color = MkwKitTokens.Palette.ink)
                Text(
                    String.format(Locale.ROOT, "%.2fx", config.speed),
                    style = MkwKitTokens.tabular(MaterialTheme.typography.labelLarge),
                    fontWeight = FontWeight.SemiBold,
                    color = MkwKitTokens.Palette.crimson,
                )
            }
            MkwSlider(
                value = config.speed,
                valueRange = 0.5f..2.0f,
                onValueChange = { onChange(config.copy(speed = it)) },
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(str("pitch_label"), style = MaterialTheme.typography.labelLarge, color = MkwKitTokens.Palette.ink)
                Text(
                    str("speed_pitch_semitones_fmt", config.pitchSemitones),
                    style = MkwKitTokens.tabular(MaterialTheme.typography.labelLarge),
                    fontWeight = FontWeight.SemiBold,
                    color = MkwKitTokens.Palette.crimson,
                )
            }
            MkwSlider(
                value = config.pitchSemitones,
                valueRange = -12f..12f,
                centerZero = true,
                onValueChange = { onChange(config.copy(pitchSemitones = it)) },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = str("preserve_pitch_label"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MkwKitTokens.Palette.ink,
                    modifier = Modifier.weight(1f),
                )
                MkwSwitch(
                    checked = config.preservePitch,
                    onCheckedChange = { onChange(config.copy(preservePitch = it)) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EqualizerQuickDialog(
    dsp: MasterDspStateConfig,
    onChange: (MasterDspStateConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalDesktopStrings.current
    val bandLabels = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "12kHz")

    MkwDialog(
        onDismissRequest = onDismiss,
        title = str("eq_title"),
        dismissButton = {
            MkwGhostButton(text = str("eq_reset"), onClick = { onChange(MasterDspStateConfig()) })
        },
        confirmButton = {
            MkwPrimaryButton(text = str("interactive_close"), onClick = onDismiss)
        },
    ) {
        Column(
            modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(str("eq_enabled"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                MkwSwitch(checked = dsp.eqEnabled, onCheckedChange = { onChange(dsp.copy(eqEnabled = it)) })
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                EqualizerPreset.entries.filterNot { it == EqualizerPreset.CUSTOM }.forEach { preset ->
                    MkwFilterPill(
                        label = equalizerPresetLabel(strings, preset),
                        selected = dsp.preset == preset,
                        onClick = {
                            onChange(dsp.copy(eqEnabled = true, preset = preset, bandsDb = preset.bandsDb))
                        },
                    )
                }
            }
            bandLabels.forEachIndexed { idx, freq ->
                val v = dsp.bandsDb.getOrElse(idx) { 0f }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = freq,
                        style = MkwKitTokens.tabular(MaterialTheme.typography.labelMedium),
                        color = MkwKitTokens.Palette.inkSecondary,
                        modifier = Modifier.width(48.dp),
                    )
                    MkwSlider(
                        value = v,
                        valueRange = -12f..12f,
                        centerZero = true,
                        enabled = dsp.eqEnabled,
                        modifier = Modifier.weight(1f),
                        onValueChange = { nv ->
                            val next = dsp.bandsDb.toMutableList().apply { this[idx] = nv }
                            onChange(dsp.copy(bandsDb = next, preset = EqualizerPreset.matchingOrCustom(next)))
                        },
                    )
                    Text(
                        text = str("eq_db_fmt", v),
                        style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                        color = MkwKitTokens.Palette.ink,
                        modifier = Modifier.width(56.dp),
                    )
                }
            }
            MkwDivider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(str("eq_bass_boost", dsp.bassBoostPercent), style = MaterialTheme.typography.labelLarge)
            }
            MkwSlider(
                value = dsp.bassBoostPercent.toFloat(),
                valueRange = 0f..100f,
                onValueChange = { onChange(dsp.copy(bassBoostPercent = it.toInt().coerceIn(0, 100))) },
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(str("eq_loudness_gain", dsp.loudnessDb), style = MaterialTheme.typography.labelLarge)
            }
            MkwSlider(
                value = dsp.loudnessDb,
                valueRange = 0f..9f,
                onValueChange = { onChange(dsp.copy(loudnessDb = it.coerceIn(0f, 9f))) },
            )
        }
    }
}
