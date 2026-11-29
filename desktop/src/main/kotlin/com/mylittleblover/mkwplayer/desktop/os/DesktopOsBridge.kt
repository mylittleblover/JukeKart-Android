package com.mylittleblover.mkwplayer.desktop.os

import com.mylittleblover.player2.platform.audio.DesktopNativeBridge
import com.sun.jna.Native
import java.awt.Desktop
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.io.FilenameFilter
import java.util.Locale
import javax.swing.JFileChooser

/**
 * Desktop OS integration helpers:
 * - Native Windows `HWND` extraction via JNA for WinRT System Media Transport Controls (SMTC).
 * - Native OS Open/Save file dialogs (`java.awt.FileDialog` for Windows/macOS native file pickers,
 *   `JFileChooser` for directory selection).
 * - "Reveal in Explorer / Finder / File Manager" for exported WAV/backup/M3U files.
 */
object DesktopOsBridge {

    val isWindows: Boolean = System.getProperty("os.name", "").lowercase(Locale.ROOT).contains("win")
    val isMac: Boolean = System.getProperty("os.name", "").lowercase(Locale.ROOT).let {
        it.contains("mac") || it.contains("darwin")
    }

    /** Extracts the native Win32 `HWND` for an AWT/Swing window using JNA. */
    fun extractWindowHwnd(window: java.awt.Window?): Long {
        if (!isWindows || window == null) return 0L
        return runCatching {
            val ptr = Native.getComponentPointer(window)
            if (ptr != null) com.sun.jna.Pointer.nativeValue(ptr) else 0L
        }.getOrDefault(0L)
    }

    fun initSmtc(window: java.awt.Window?): Boolean {
        if (!isWindows || !DesktopNativeBridge.ensureLoaded()) return false
        val hwnd = extractWindowHwnd(window)
        if (hwnd == 0L) return false
        return runCatching { DesktopNativeBridge.smtcInit(hwnd) }.getOrDefault(false)
    }

    fun updateSmtcMetadata(title: String, artist: String, album: String) {
        if (!isWindows || !DesktopNativeBridge.isLoaded) return
        runCatching { DesktopNativeBridge.smtcUpdateMetadata(title, artist, album) }
    }

    fun updateSmtcStatus(playing: Boolean, paused: Boolean) {
        if (!isWindows || !DesktopNativeBridge.isLoaded) return
        val code = when {
            playing -> DesktopNativeBridge.SMTC_STATUS_PLAYING
            paused -> DesktopNativeBridge.SMTC_STATUS_PAUSED
            else -> DesktopNativeBridge.SMTC_STATUS_STOPPED
        }
        runCatching { DesktopNativeBridge.smtcUpdatePlaybackStatus(code) }
    }

    fun pollSmtcCommand(): Int {
        if (!isWindows || !DesktopNativeBridge.isLoaded) return DesktopNativeBridge.SMTC_CMD_NONE
        return runCatching { DesktopNativeBridge.smtcPollCommand() }
            .getOrDefault(DesktopNativeBridge.SMTC_CMD_NONE)
    }

    fun shutdownSmtc() {
        if (!isWindows || !DesktopNativeBridge.isLoaded) return
        runCatching { DesktopNativeBridge.smtcShutdown() }
    }

    /** Native OS Open File Picker (blocks caller thread; run on Swing/AWT or IO thread). */
    fun chooseOpenFile(
        title: String,
        extensions: List<String>,
        owner: Frame? = null,
    ): File? {
        val dlg = FileDialog(owner, title, FileDialog.LOAD)
        if (extensions.isNotEmpty()) {
            val normalized = extensions.map { it.lowercase(Locale.ROOT).removePrefix(".") }.toSet()
            dlg.filenameFilter = FilenameFilter { _, name ->
                val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                ext in normalized
            }
            if (isWindows) {
                dlg.file = normalized.joinToString(";") { "*.$it" }
            }
        }
        dlg.isVisible = true
        val dir = dlg.directory ?: return null
        val file = dlg.file ?: return null
        return File(dir, file).takeIf { it.isFile }
    }

    /** Native OS Save File Picker. */
    fun chooseSaveFile(
        title: String,
        defaultFileName: String,
        owner: Frame? = null,
    ): File? {
        val dlg = FileDialog(owner, title, FileDialog.SAVE)
        dlg.file = defaultFileName
        dlg.isVisible = true
        val dir = dlg.directory ?: return null
        val file = dlg.file ?: return null
        return File(dir, file)
    }

    /** Directory picker (e.g. for mounting an already-extracted pack directory). */
    fun chooseDirectory(title: String, initialDir: File? = null): File? {
        val chooser = JFileChooser(initialDir).apply {
            dialogTitle = title
            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
            isAcceptAllFileFilterUsed = false
        }
        val rc = chooser.showOpenDialog(null)
        return if (rc == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
    }

    /** Reveals a file in Windows Explorer / macOS Finder / Linux File Manager. */
    fun revealInFileManager(file: File) {
        runCatching {
            when {
                isWindows -> {
                    if (file.isFile) {
                        ProcessBuilder("explorer.exe", "/select,${file.absolutePath}").start()
                    } else {
                        ProcessBuilder("explorer.exe", file.absolutePath).start()
                    }
                }
                isMac -> {
                    ProcessBuilder("open", "-R", file.absolutePath).start()
                }
                else -> {
                    val target = if (file.isFile) file.parentFile ?: file else file
                    if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().open(target)
                    } else {
                        ProcessBuilder("xdg-open", target.absolutePath).start()
                    }
                }
            }
        }
    }

    fun openExternalUrl(url: String) {
        runCatching {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(java.net.URI(url))
            }
        }
    }

    fun choosePackFile(title: String, owner: Frame? = null): File? =
        chooseOpenFile(title = title, extensions = listOf("mkwpack", "zip", "bwav"), owner = owner)

    fun copyToClipboard(text: String) {
        runCatching {
            val clipboard = java.awt.Toolkit.getDefaultToolkit().systemClipboard
            clipboard.setContents(java.awt.datatransfer.StringSelection(text), null)
        }
    }
}
