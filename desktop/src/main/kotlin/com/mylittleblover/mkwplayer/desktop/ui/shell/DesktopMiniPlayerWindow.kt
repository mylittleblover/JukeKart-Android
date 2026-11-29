package com.mylittleblover.mkwplayer.desktop.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.mylittleblover.mkwplayer.desktop.art.DesktopArtworkCache
import com.mylittleblover.mkwplayer.desktop.art.rememberPackArtwork
import com.mylittleblover.mkwplayer.desktop.art.rememberVectorDrawable
import com.mylittleblover.mkwplayer.desktop.i18n.dstr
import com.mylittleblover.mkwplayer.desktop.i18n.str
import com.mylittleblover.mkwplayer.desktop.player.DesktopPlayerController
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwButtonSize
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwFloatingPanel
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButtonTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwPrimaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwRoseButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSecondaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.SmoothProgressIndicator
import com.mylittleblover.mkwplayer.desktop.ui.kit.rememberReducedMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.stageText

@Composable
fun DesktopMiniPlayerWindow(
    visible: Boolean,
    controller: DesktopPlayerController,
    onClose: () -> Unit,
) {
    if (!visible) return

    val nowPlaying by controller.nowPlaying.collectAsState()
    val interactiveUi by controller.interactiveUi.collectAsState()
    val packDir by controller.activePackDir.collectAsState()
    val reducedMotion = rememberReducedMotion()
    var pinned by remember { mutableStateOf(true) }
    var stageBarExpanded by remember { mutableStateOf(false) }

    val heightDp = if (stageBarExpanded && nowPlaying.isInteractive) 154.dp else 102.dp
    val windowState = rememberWindowState(
        size = DpSize(368.dp, heightDp),
        position = WindowPosition.Aligned(Alignment.BottomEnd),
    )

    Window(
        onCloseRequest = onClose,
        state = windowState,
        title = dstr("mini_player"),
        undecorated = true,
        transparent = true,
        alwaysOnTop = pinned,
        resizable = false,
    ) {
        val cover = rememberPackArtwork(packDir, nowPlaying.artworkCandidates)
        val stageVec = rememberVectorDrawable(DesktopArtworkCache.stageVectorName(nowPlaying.courseCode))

        WindowDraggableArea(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            MkwFloatingPanel(
                modifier = Modifier.fillMaxSize(),
                shape = MkwKitTokens.Shape.card,
                shadowElevation = 8.dp,
                alpha = 0.98f,
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    SmoothProgressIndicator(
                        progress = if (nowPlaying.isInteractive && interactiveUi != null) {
                            val len = interactiveUi!!.sourceFrames ?: 0L
                            val pos = interactiveUi!!.sourceFrame ?: 0L
                            if (len > 0L) (pos.toFloat() / len.toFloat()).coerceIn(0f, 1f) else 0f
                        } else nowPlaying.fraction,
                        specialStyle = nowPlaying.specialStyle,
                        resetKey = nowPlaying.trackKey,
                        barHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = MkwKitTokens.Shape.thumb,
                            color = MkwKitTokens.Palette.inset,
                            border = BorderStroke(1.dp, MkwKitTokens.Palette.hairline),
                            modifier = Modifier.size(44.dp),
                        ) {
                            when {
                                cover != null -> Image(cover.bitmap, null, contentScale = ContentScale.Crop)
                                stageVec != null -> Image(stageVec, null, modifier = Modifier.padding(4.dp))
                                else -> Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.MusicNote, null, tint = MkwKitTokens.Palette.outlineInk)
                                }
                            }
                        }

                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = nowPlaying.title.ifBlank { dstr("nothing_playing") },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MkwKitTokens.Palette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (nowPlaying.isInteractive && interactiveUi != null) {
                                    stageText(interactiveUi!!.stageKey, interactiveUi!!.courseCode)
                                } else {
                                    nowPlaying.subtitle.ifBlank { dstr("app_window_title") }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MkwKitTokens.Palette.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            if (!nowPlaying.isInteractive) {
                                MkwIconButton(
                                    icon = Icons.Rounded.SkipPrevious,
                                    contentDescription = str("jukebox_previous"),
                                    visualSize = 30.dp,
                                    iconSize = 18.dp,
                                    onClick = { controller.skipPrevious() },
                                )
                            }
                            MkwIconButton(
                                icon = if (nowPlaying.playing && !nowPlaying.paused) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = str(if (nowPlaying.playing && !nowPlaying.paused) "interactive_pause" else "interactive_resume"),
                                tone = MkwIconButtonTone.Ink,
                                visualSize = 34.dp,
                                iconSize = 19.dp,
                                onClick = { controller.togglePlayPause() },
                            )
                            if (!nowPlaying.isInteractive) {
                                MkwIconButton(
                                    icon = Icons.Rounded.SkipNext,
                                    contentDescription = str("jukebox_next"),
                                    visualSize = 30.dp,
                                    iconSize = 18.dp,
                                    onClick = { controller.skipNext() },
                                )
                            } else {
                                MkwIconButton(
                                    icon = if (stageBarExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = dstr("expand_stage_bar"),
                                    visualSize = 28.dp,
                                    iconSize = 16.dp,
                                    onClick = { stageBarExpanded = !stageBarExpanded },
                                )
                            }
                            MkwIconButton(
                                icon = Icons.Rounded.PushPin,
                                contentDescription = dstr("pin_on_top"),
                                tone = if (pinned) MkwIconButtonTone.Rose else MkwIconButtonTone.Plain,
                                visualSize = 28.dp,
                                iconSize = 15.dp,
                                onClick = { pinned = !pinned },
                            )
                            MkwIconButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = str("interactive_close"),
                                visualSize = 28.dp,
                                iconSize = 15.dp,
                                onClick = onClose,
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = stageBarExpanded && nowPlaying.isInteractive && interactiveUi != null,
                        enter = MkwMotion.panelEnter(reducedMotion),
                        exit = MkwMotion.panelExit(reducedMotion),
                    ) {
                        val ui = interactiveUi ?: return@AnimatedVisibility
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (ui.canAdvance && ui.currentRegion != 5) {
                                MkwPrimaryButton(
                                    text = str("interactive_action_next"),
                                    size = MkwButtonSize.Compact,
                                    onClick = { controller.triggerInteractiveAdvance() },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (ui.canFast) {
                                MkwRoseButton(
                                    text = str(if (ui.isBattleTrack) "stage_battle_fast" else "interactive_action_fast"),
                                    leadingIcon = Icons.Rounded.Speed,
                                    size = MkwButtonSize.Compact,
                                    onClick = { controller.triggerInteractiveFinalLap() },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (ui.canEnd && ui.currentRegion != 5) {
                                MkwSecondaryButton(
                                    text = str("interactive_action_end"),
                                    leadingIcon = Icons.Rounded.Flag,
                                    size = MkwButtonSize.Compact,
                                    onClick = { controller.triggerInteractiveOutro() },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
