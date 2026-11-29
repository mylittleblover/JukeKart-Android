package com.mylittleblover.mkwplayer.desktop

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberTrayState
import androidx.compose.ui.window.rememberWindowState
import com.mylittleblover.mkwplayer.desktop.art.DesktopArtworkCache
import com.mylittleblover.mkwplayer.desktop.i18n.LocalDesktopStrings
import com.mylittleblover.mkwplayer.desktop.os.DesktopOsBridge
import com.mylittleblover.mkwplayer.desktop.player.DesktopNavTab
import com.mylittleblover.mkwplayer.desktop.player.DesktopPlayerController
import com.mylittleblover.mkwplayer.desktop.ui.shell.DesktopDetail
import com.mylittleblover.mkwplayer.desktop.ui.shell.DesktopMiniPlayerWindow
import com.mylittleblover.mkwplayer.desktop.ui.shell.DesktopShell
import com.mylittleblover.mkwplayer.desktop.ui.theme.DesktopThemeAccent
import com.mylittleblover.mkwplayer.desktop.ui.theme.JukeKartDesktopTheme
import com.mylittleblover.mkwplayer.desktop.ui.unlock.DesktopCeremonyWindow
import kotlinx.coroutines.delay
import java.awt.Dimension
import java.awt.datatransfer.DataFlavor
import java.awt.dnd.DnDConstants
import java.awt.dnd.DropTarget
import java.awt.dnd.DropTargetDragEvent
import java.awt.dnd.DropTargetDropEvent
import java.awt.dnd.DropTargetEvent
import java.awt.dnd.DropTargetListener
import java.io.File

fun main() = application {
    val controller = remember { DesktopPlayerController() }
    val settings by controller.settings.collectAsState()
    val strings by controller.strings.collectAsState()
    val reducedMotion by controller.reducedMotion.collectAsState()
    val nowPlaying by controller.nowPlaying.collectAsState()
    val packDir by controller.activePackDir.collectAsState()
    val ceremonyVisible by controller.ceremonyVisible.collectAsState()
    val ceremonyPreview by controller.ceremonyPreviewOnly.collectAsState()

    val initialTab = remember {
        val prop = System.getProperty("jukekart.initialTab")?.trim().orEmpty()
        DesktopNavTab.entries.firstOrNull { it.name.equals(prop, ignoreCase = true) } ?: DesktopNavTab.HOME
    }
    val detailStack = remember {
        mutableStateListOf<DesktopDetail>().apply {
            val prop = System.getProperty("jukekart.initialDetail")?.trim().orEmpty()
            when {
                prop.startsWith("course:", ignoreCase = true) -> add(DesktopDetail.Course(prop.substringAfter(':')))
                prop.startsWith("route:", ignoreCase = true) -> add(DesktopDetail.Route(officialId = prop.substringAfter(':')))
                prop.startsWith("flow:", ignoreCase = true) -> add(DesktopDetail.FlowEditor(prop.substringAfter(':')))
                prop.equals("interactive", ignoreCase = true) || prop.startsWith("interactive:", ignoreCase = true) -> add(DesktopDetail.Interactive)
                prop.equals("eq", ignoreCase = true) -> add(DesktopDetail.Equalizer)
            }
        }
    }

    LaunchedEffect(Unit) {
        val autoCourse = System.getProperty("jukekart.autoInteractive")?.trim().orEmpty()
        val autoStart = System.getProperty("jukekart.autoInteractiveStart")?.equals("true", ignoreCase = true) == true
        if (autoCourse.isNotEmpty()) {
            delay(500L)
            controller.openInteractiveCourse(autoCourse, autoStart = autoStart)
            if (detailStack.lastOrNull() !is DesktopDetail.Interactive) {
                detailStack.add(DesktopDetail.Interactive)
            }
        }
    }

    var mainWindowVisible by remember { mutableStateOf(true) }
    var miniPlayerOpen by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var isDragHoveringFile by remember { mutableStateOf(false) }

    val searchFocusRequester = remember { FocusRequester() }
    val trayState = rememberTrayState()
    val windowState = rememberWindowState(
        size = DpSize(settings.windowWidthDp.dp, settings.windowHeightDp.dp),
    )

    val appIconImage = remember { DesktopArtworkCache.loadResourceImage("mkw-res/mipmap-xxxhdpi/ic_launcher.png") }
    val appIconPainter = remember(appIconImage) { appIconImage?.let { BitmapPainter(it.bitmap) } }

    fun quitApp() {
        controller.shutdown()
        exitApplication()
    }

    if (appIconPainter != null) {
        Tray(
            state = trayState,
            icon = appIconPainter,
            tooltip = if (nowPlaying.title.isNotBlank()) "JukeKart — ${nowPlaying.title}" else strings.desktop("app_window_title"),
            onAction = { mainWindowVisible = true },
            menu = {
                Item(strings.desktop("tray_show")) { mainWindowVisible = true }
                Separator()
                Item(
                    if (nowPlaying.playing && !nowPlaying.paused) strings.get("interactive_pause")
                    else strings.get("interactive_resume"),
                ) {
                    controller.togglePlayPause()
                }
                Item(strings.get("jukebox_next")) { controller.skipNext() }
                Item(strings.get("jukebox_previous")) { controller.skipPrevious() }
                Separator()
                Item(strings.desktop("mini_player")) { miniPlayerOpen = !miniPlayerOpen }
                Separator()
                Item(strings.desktop("tray_quit")) { quitApp() }
            },
        )
    }

    val accent = DesktopThemeAccent.fromId(settings.themeAccentId)

    CompositionLocalProvider(LocalDesktopStrings provides strings) {
        JukeKartDesktopTheme(accent = accent, reducedMotion = reducedMotion) {
            if (mainWindowVisible) {
                Window(
                    onCloseRequest = {
                        if (settings.minimizeToTray && appIconPainter != null) {
                            mainWindowVisible = false
                        } else {
                            quitApp()
                        }
                    },
                    state = windowState,
                    title = if (nowPlaying.active && nowPlaying.title.isNotBlank()) {
                        "${nowPlaying.title} — JukeKart"
                    } else {
                        strings.desktop("app_window_title")
                    },
                    icon = appIconPainter,
                    onPreviewKeyEvent = { evt ->
                        if (evt.type != KeyEventType.KeyDown) return@Window false
                        val ctrlOrMeta = evt.isCtrlPressed || evt.isMetaPressed
                        val focusOwner = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner
                        val typingInText = focusOwner is javax.swing.text.JTextComponent

                        when {
                            ctrlOrMeta && evt.isShiftPressed && evt.key == Key.M -> {
                                miniPlayerOpen = !miniPlayerOpen
                                true
                            }
                            ctrlOrMeta && evt.key == Key.F -> {
                                detailStack.clear()
                                if (activeTab != DesktopNavTab.MEDIA && activeTab != DesktopNavTab.PLAYLISTS) {
                                    activeTab = DesktopNavTab.MEDIA
                                }
                                runCatching { searchFocusRequester.requestFocus() }
                                true
                            }
                            ctrlOrMeta && !evt.isShiftPressed && evt.key == Key.M -> {
                                controller.addMarkerAtCurrentPosition()
                                true
                            }
                            ctrlOrMeta && evt.key == Key.DirectionLeft -> {
                                controller.skipPrevious()
                                true
                            }
                            ctrlOrMeta && evt.key == Key.DirectionRight -> {
                                controller.skipNext()
                                true
                            }
                            evt.key == Key.Escape -> {
                                when {
                                    ceremonyVisible && ceremonyPreview -> {
                                        controller.exitCeremony()
                                        true
                                    }
                                    detailStack.isNotEmpty() -> {
                                        val popped = detailStack.removeAt(detailStack.lastIndex)
                                        if (popped is DesktopDetail.Interactive) {
                                            controller.onExitedInteractiveMode()
                                        }
                                        true
                                    }
                                    searchQuery.isNotEmpty() -> {
                                        searchQuery = ""
                                        true
                                    }
                                    else -> false
                                }
                            }
                            typingInText -> false
                            evt.key == Key.Spacebar -> { controller.togglePlayPause(); true }
                            evt.key == Key.DirectionLeft -> { controller.seekRelativeSeconds(-5); true }
                            evt.key == Key.DirectionRight -> { controller.seekRelativeSeconds(+5); true }
                            evt.key == Key.DirectionUp -> { controller.adjustVolume(+0.05f); true }
                            evt.key == Key.DirectionDown -> { controller.adjustVolume(-0.05f); true }
                            evt.key == Key.M -> { controller.toggleMute(); true }
                            evt.key == Key.N -> { controller.triggerInteractiveAdvance(); true }
                            evt.key == Key.L -> { controller.triggerInteractiveFinalLap(); true }
                            evt.key == Key.E -> { controller.triggerInteractiveOutro(); true }
                            evt.key == Key.Backspace -> { controller.cancelInteractivePending(); true }
                            evt.key == Key.One -> { controller.triggerInteractiveHotkey(1); true }
                            evt.key == Key.Two -> { controller.triggerInteractiveHotkey(2); true }
                            evt.key == Key.Three -> { controller.triggerInteractiveHotkey(3); true }
                            evt.key == Key.Four -> { controller.triggerInteractiveHotkey(4); true }
                            evt.key == Key.Five -> { controller.triggerInteractiveHotkey(5); true }
                            else -> false
                        }
                    },
                ) {
                    DisposableEffect(window) {
                        window.minimumSize = Dimension(980, 640)
                        DesktopOsBridge.initSmtc(window)

                        val dropTarget = DropTarget(
                            window,
                            DnDConstants.ACTION_COPY,
                            object : DropTargetListener {
                                override fun dragEnter(dtde: DropTargetDragEvent) {
                                    if (dtde.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                                        dtde.acceptDrag(DnDConstants.ACTION_COPY)
                                        isDragHoveringFile = true
                                    } else {
                                        dtde.rejectDrag()
                                    }
                                }
                                override fun dragOver(dtde: DropTargetDragEvent) = Unit
                                override fun dropActionChanged(dtde: DropTargetDragEvent) = Unit
                                override fun dragExit(dte: DropTargetEvent) { isDragHoveringFile = false }

                                @Suppress("UNCHECKED_CAST")
                                override fun drop(dtde: DropTargetDropEvent) {
                                    isDragHoveringFile = false
                                    if (!dtde.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                                        dtde.rejectDrop()
                                        return
                                    }
                                    dtde.acceptDrop(DnDConstants.ACTION_COPY)
                                    val dropped = runCatching {
                                        dtde.transferable.getTransferData(DataFlavor.javaFileListFlavor) as? List<File>
                                    }.getOrNull().orEmpty()
                                    val packOrAudio = dropped.firstOrNull { f ->
                                        f.isDirectory || f.extension.lowercase() in setOf("mkwpack", "zip", "bwav")
                                    }
                                    if (packOrAudio != null) {
                                        if (packOrAudio.isDirectory) {
                                            controller.mountExternalPackDirectory(packOrAudio)
                                        } else {
                                            controller.importPackFile(packOrAudio)
                                        }
                                    }
                                    dtde.dropComplete(true)
                                }
                            },
                            true,
                        )
                        window.dropTarget = dropTarget
                        onDispose { window.dropTarget = null }
                    }

                    DesktopShell(
                        controller = controller,
                        activeTab = activeTab,
                        onSelectTab = { activeTab = it },
                        activeDetail = detailStack.lastOrNull(),
                        onPushDetail = { detail ->
                            if (detailStack.lastOrNull() != detail) {
                                detailStack.add(detail)
                            }
                        },
                        onPopDetail = {
                            if (detailStack.isNotEmpty()) detailStack.removeAt(detailStack.lastIndex)
                        },
                        onClearDetail = { detailStack.clear() },
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        searchFocusRequester = searchFocusRequester,
                        miniPlayerOpen = miniPlayerOpen,
                        onToggleMiniPlayer = { miniPlayerOpen = !miniPlayerOpen },
                        isDragHoveringFile = isDragHoveringFile,
                    )
                }
            }

            DesktopMiniPlayerWindow(
                visible = miniPlayerOpen,
                controller = controller,
                onClose = { miniPlayerOpen = false },
            )

            DesktopCeremonyWindow(
                visible = ceremonyVisible,
                packDirectory = packDir,
                playbackPositionMs = nowPlaying.positionMs,
                audioDurationMs = nowPlaying.durationMs,
                isPreviewOnly = ceremonyPreview,
                onExit = { controller.exitCeremony() },
            )
        }
    }
}
