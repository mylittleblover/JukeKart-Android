package com.mylittleblover.mkwplayer.desktop.ui.shell

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mylittleblover.mkwplayer.desktop.i18n.LocalDesktopStrings
import com.mylittleblover.mkwplayer.desktop.i18n.dstr
import com.mylittleblover.mkwplayer.desktop.i18n.str
import com.mylittleblover.mkwplayer.desktop.player.DesktopInspectorTab
import com.mylittleblover.mkwplayer.desktop.player.DesktopPlayerController
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadge
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadgeTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwButtonSize
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwCard
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwFilterPill
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwGhostButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwInsetBox
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwOptionRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwPrimaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwRoseButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSecondaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSegmentedBar
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSurfaceTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.formatCountdownIntegerSeconds
import com.mylittleblover.mkwplayer.desktop.ui.kit.formatMillisMmSs
import com.mylittleblover.mkwplayer.desktop.ui.kit.recordingVersionLabel
import com.mylittleblover.mkwplayer.desktop.ui.kit.rememberReducedMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.stageText
import com.mylittleblover.mkwplayer.player.LinearQueue

/**
 * Collapsible right inspector panel (Queue, Stage Pad, Track Markers).
 * Timing Diagnostics has been removed for exact 1:1 Android Beta 0.1.6 parity.
 */
@Composable
fun DesktopInspectorPanel(
    controller: DesktopPlayerController,
    selectedTab: DesktopInspectorTab,
    onSelectTab: (DesktopInspectorTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val queueSnap by controller.queueSnapshot.collectAsState()
    val interactiveUi by controller.interactiveUi.collectAsState()
    val markers by controller.markers.collectAsState()
    val nowPlaying by controller.nowPlaying.collectAsState()
    val reducedMotion = rememberReducedMotion()
    val strings = LocalDesktopStrings.current

    Column(
        modifier = modifier
            .background(MkwKitTokens.Palette.card)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        MkwSegmentedBar(
            items = DesktopInspectorTab.entries,
            selected = selectedTab,
            labelOf = { tab ->
                when (tab) {
                    DesktopInspectorTab.QUEUE -> strings.desktop("inspector_queue")
                    DesktopInspectorTab.STAGE_PAD -> strings.desktop("inspector_stage")
                    DesktopInspectorTab.MARKERS -> strings.desktop("inspector_markers")
                }
            },
            onSelect = onSelectTab,
        )

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { MkwMotion.viewSwap(reducedMotion) },
            label = "inspector-pane",
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { tab ->
            when (tab) {
                DesktopInspectorTab.QUEUE -> QueueInspectorTab(
                    queueSnap = queueSnap,
                    onJump = { controller.jumpToQueueEntry(it) },
                    onClear = { controller.clearQueue() },
                )
                DesktopInspectorTab.STAGE_PAD -> StagePadInspectorTab(
                    ui = interactiveUi,
                    onStart = { controller.startInteractivePerformance() },
                    onAdvance = { controller.triggerInteractiveAdvance() },
                    onFast = { controller.triggerInteractiveFinalLap() },
                    onEnd = { controller.triggerInteractiveOutro() },
                    onCancelPending = { controller.cancelInteractivePending() },
                    onSelectRegion = { controller.selectMusicRegion(it) },
                    onSelectVersion = { controller.selectRecordingVersion(it) },
                )
                DesktopInspectorTab.MARKERS -> MarkersInspectorTab(
                    nowPlayingKey = nowPlaying.trackKey,
                    markers = markers,
                    onAddMarker = { controller.addMarkerAtCurrentPosition() },
                    onJump = { controller.jumpToMarker(it) },
                    onDelete = { controller.deleteMarker(it) },
                )
            }
        }
    }
}

@Composable
private fun QueueInspectorTab(
    queueSnap: LinearQueue.Snapshot,
    onJump: (String) -> Unit,
    onClear: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = str("jukebox_queue"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MkwKitTokens.Palette.ink,
            )
            if (queueSnap.current != null || queueSnap.upNext.isNotEmpty() || queueSnap.tempQueue.isNotEmpty()) {
                MkwGhostButton(
                    text = str("queue_clear_upcoming"),
                    size = MkwButtonSize.Compact,
                    onClick = onClear,
                )
            }
        }

        if (queueSnap.current == null && queueSnap.tempQueue.isEmpty() && queueSnap.upNext.isEmpty()) {
            MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = str("jukebox_queue_empty"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MkwKitTokens.Palette.inkSecondary,
                )
            }
            return
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            queueSnap.current?.let { cur ->
                item(key = "hdr-cur") {
                    Text(
                        text = str("jukebox_now_playing"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MkwKitTokens.Palette.crimsonDeep,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    )
                }
                item(key = "cur-${cur.key}") {
                    MkwOptionRow(
                        headline = cur.title,
                        supporting = listOfNotNull(
                            cur.subtitle.takeIf { it.isNotBlank() },
                            cur.nativeTransitionSourceLabel?.takeIf { it.isNotBlank() },
                        ).joinToString(" · ").takeIf { it.isNotBlank() },
                        selected = true,
                        onClick = {},
                        trailing = {
                            Text(
                                text = formatMillisMmSs(cur.durationMs),
                                style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                                color = MkwKitTokens.Palette.crimsonDeep,
                            )
                        },
                    )
                }
            }
            if (queueSnap.tempQueue.isNotEmpty()) {
                item(key = "hdr-temp") {
                    Text(
                        text = str("jukebox_up_next_temp"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MkwKitTokens.Palette.inkSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    )
                }
                items(queueSnap.tempQueue, key = { "tmp-${it.key}" }) { entry ->
                    MkwOptionRow(
                        headline = entry.title,
                        supporting = entry.subtitle.takeIf { it.isNotBlank() },
                        onClick = { onJump(entry.key) },
                    )
                }
            }
            if (queueSnap.upNext.isNotEmpty()) {
                item(key = "hdr-next") {
                    Text(
                        text = str("jukebox_up_next_list"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MkwKitTokens.Palette.inkSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    )
                }
                items(queueSnap.upNext.take(40), key = { "up-${it.key}" }) { entry ->
                    MkwOptionRow(
                        headline = entry.title,
                        supporting = listOfNotNull(
                            entry.subtitle.takeIf { it.isNotBlank() },
                            entry.nativeTransitionSourceLabel?.takeIf { it.isNotBlank() },
                        ).joinToString(" · ").takeIf { it.isNotBlank() },
                        onClick = { onJump(entry.key) },
                        trailing = {
                            Text(
                                text = formatMillisMmSs(entry.durationMs),
                                style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                                color = MkwKitTokens.Palette.inkSecondary,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun StagePadInspectorTab(
    ui: com.mylittleblover.mkwplayer.desktop.player.DesktopInteractiveUi?,
    onStart: () -> Unit,
    onAdvance: () -> Unit,
    onFast: () -> Unit,
    onEnd: () -> Unit,
    onCancelPending: () -> Unit,
    onSelectRegion: (Int) -> Unit,
    onSelectVersion: (Int) -> Unit,
) {
    if (ui == null) {
        MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = dstr("inspector_no_interactive"),
                style = MaterialTheme.typography.bodySmall,
                color = MkwKitTokens.Palette.inkSecondary,
            )
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        MkwCard(tone = MkwSurfaceTone.White, contentPadding = PaddingValues(12.dp)) {
            Text(
                text = ui.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MkwKitTokens.Palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = str("interactive_current_stage_label"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MkwKitTokens.Palette.inkSecondary,
                )
                MkwBadge(
                    text = stageText(ui.stageKey, ui.courseCode),
                    tone = if (ui.performing) MkwBadgeTone.Crimson else MkwBadgeTone.Neutral,
                    tabular = false,
                )
            }
            if (ui.pendingStageKey != null) {
                val pendingName = stageText(ui.pendingStageKey, ui.courseCode)
                val countdown = ui.pendingCountdownFrames?.let { formatCountdownIntegerSeconds(it, ui.transportRate) }
                Text(
                    text = if (countdown != null) str("interactive_pending_countdown", pendingName, countdown)
                    else str("interactive_pending_next_cue", pendingName),
                    style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                    color = MkwKitTokens.Palette.crimsonDeep,
                )
                if (ui.canCancelPending) {
                    MkwRoseButton(
                        text = str("interactive_action_cancel"),
                        leadingIcon = Icons.AutoMirrored.Rounded.Undo,
                        size = MkwButtonSize.Compact,
                        onClick = onCancelPending,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (!ui.performing) {
            MkwPrimaryButton(
                text = str("interactive_start"),
                leadingIcon = Icons.Rounded.PlayArrow,
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            if (ui.canAdvance && ui.currentRegion != 5) {
                MkwPrimaryButton(
                    text = str("interactive_action_next"),
                    leadingIcon = Icons.Rounded.SkipNext,
                    onClick = onAdvance,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (ui.canFast) {
                MkwRoseButton(
                    text = str(if (ui.isBattleTrack) "stage_battle_fast" else "interactive_action_fast"),
                    leadingIcon = Icons.Rounded.Speed,
                    onClick = onFast,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (ui.canEnd && ui.currentRegion != 5) {
                MkwSecondaryButton(
                    text = str("interactive_action_end"),
                    leadingIcon = Icons.Rounded.Flag,
                    onClick = onEnd,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (ui.regionNumbers.isNotEmpty()) {
            Text(
                text = str("music_region"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MkwKitTokens.Palette.inkSecondary,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ui.regionNumbers.forEach { num ->
                    MkwFilterPill(
                        label = str("music_region_number", num),
                        selected = ui.currentRegion == num,
                        enabled = num in ui.availableRegions || num == ui.currentRegion,
                        onClick = { onSelectRegion(num) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (ui.versionNumbers.isNotEmpty()) {
            Text(
                text = str("recording_version"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MkwKitTokens.Palette.inkSecondary,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ui.versionNumbers.forEach { num ->
                    MkwFilterPill(
                        label = recordingVersionLabel(num, ui.courseCode),
                        selected = ui.currentVersion == num,
                        enabled = num in ui.availableVersions || num == ui.currentVersion,
                        onClick = { onSelectVersion(num) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun MarkersInspectorTab(
    nowPlayingKey: String?,
    markers: List<com.mylittleblover.mkwplayer.library.TrackMarker>,
    onAddMarker: () -> Unit,
    onJump: (com.mylittleblover.mkwplayer.library.TrackMarker) -> Unit,
    onDelete: (String) -> Unit,
) {
    val relevant = if (nowPlayingKey != null) markers.filter { it.trackId == nowPlayingKey } else markers
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MkwRoseButton(
            text = str("marker_add_chip"),
            leadingIcon = Icons.Rounded.BookmarkAdd,
            size = MkwButtonSize.Compact,
            enabled = nowPlayingKey != null,
            onClick = onAddMarker,
            modifier = Modifier.fillMaxWidth(),
        )
        if (relevant.isEmpty()) {
            MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = str("marker_sheet_empty"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MkwKitTokens.Palette.inkSecondary,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(relevant, key = { it.id }) { marker ->
                    MkwOptionRow(
                        headline = marker.label,
                        supporting = formatMillisMmSs(marker.positionMs),
                        onClick = { onJump(marker) },
                        leading = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(marker.colorArgb)),
                            )
                        },
                        trailing = {
                            MkwIconButton(
                                icon = Icons.Rounded.DeleteOutline,
                                contentDescription = str("marker_action_delete"),
                                visualSize = 30.dp,
                                iconSize = 16.dp,
                                onClick = { onDelete(marker.id) },
                            )
                        },
                    )
                }
            }
        }
    }
}
