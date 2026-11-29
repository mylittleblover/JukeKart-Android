package com.mylittleblover.player2.platform.audio

import com.mylittleblover.mkwplayer.audio.AudioEngine
import com.mylittleblover.mkwplayer.audio.AudioEngineFileBinder
import java.io.File
import java.nio.ByteBuffer
import java.util.Locale

/**
 * Desktop-only JNI boundary hosted inside `mkw_native` alongside [NativeAudioLibrary].
 *
 * Keeps Android's [NativeAudioLibrary] exported symbol set 100% unchanged while giving
 * Desktop direct UTF-8 file paths, miniaudio output device enumeration & software master volume,
 * Windows reduced-motion query, Windows SMTC media controls, and FFmpeg ceremony video decoding.
 */
object DesktopNativeBridge {

    data class OutputDevice(
        val id: String,
        val name: String,
        val isDefault: Boolean,
    )

    data class VideoInfo(
        val width: Int,
        val height: Int,
        val durationMs: Long,
    )

    @Volatile
    private var loaded: Boolean = false

    @Volatile
    private var loadError: Throwable? = null

    val isLoaded: Boolean get() = loaded
    val lastLoadError: Throwable? get() = loadError

    fun ensureLoaded(): Boolean {
        if (loaded) return true
        return synchronized(this) {
            if (loaded) return@synchronized true
            try {
                loadNativeLibraries()
                AudioEngine.fileBinder = DesktopAudioEngineBinder
                // Trigger NativeAudioLibrary init with jukekart.native.lib already set
                NativeAudioLibrary.transportSampleRate()
                loaded = true
                loadError = null
                true
            } catch (t: Throwable) {
                loadError = t
                false
            }
        }
    }

    private fun loadNativeLibraries() {
        val osName = System.getProperty("os.name", "").lowercase(Locale.ROOT)
        val isWindows = osName.contains("win")
        val isMac = osName.contains("mac") || osName.contains("darwin")
        val libFileName = when {
            isWindows -> "mkw_native.dll"
            isMac -> "libmkw_native.dylib"
            else -> "libmkw_native.so"
        }

        val nativeDir = resolveNativeDirectory(libFileName, isWindows)
        if (nativeDir != null) {
            if (isWindows) {
                // Pre-load LGPL shared dependencies in topological order before mkw_native.dll
                // (match FFmpeg DLLs by prefix so any ABI version—8.x, 9.x, master—loads cleanly).
                val dllFiles = nativeDir.listFiles()
                    ?.filter { it.isFile && it.name.endsWith(".dll", ignoreCase = true) }
                    .orEmpty()
                val depPrefixes = listOf(
                    "avutil-",
                    "swresample-",
                    "swscale-",
                    "avcodec-",
                    "avformat-",
                )
                for (prefix in depPrefixes) {
                    dllFiles
                        .filter { it.name.startsWith(prefix, ignoreCase = true) }
                        .sortedBy { it.name }
                        .forEach { System.load(it.absolutePath) }
                }
                val gmeDll = File(nativeDir, "libgme.dll")
                if (gmeDll.isFile) {
                    System.load(gmeDll.absolutePath)
                }
            } else {
                val gmeLib = File(nativeDir, if (isMac) "libgme.dylib" else "libgme.so")
                if (gmeLib.isFile) System.load(gmeLib.absolutePath)
            }
            val mainLib = File(nativeDir, libFileName)
            if (mainLib.isFile) {
                System.setProperty("jukekart.native.lib", mainLib.absolutePath)
                System.load(mainLib.absolutePath)
                return
            }
        }
        // Fallback to standard java.library.path
        System.loadLibrary("mkw_native")
    }

    private fun resolveNativeDirectory(libFileName: String, isWindows: Boolean): File? {
        val candidates = buildList {
            System.getProperty("jukekart.native.dir")?.takeIf { it.isNotBlank() }?.let { add(File(it)) }
            System.getenv("JUKEKART_NATIVE_DIR")?.takeIf { it.isNotBlank() }?.let { add(File(it)) }
            // Compose jpackage app resources directory (`compose.application.resources.dir`)
            System.getProperty("compose.application.resources.dir")?.takeIf { it.isNotBlank() }?.let { resDir ->
                add(File(resDir))
                add(File(resDir, "natives"))
            }
            // Directory containing the JAR / executable
            runCatching {
                val codeLoc = DesktopNativeBridge::class.java.protectionDomain?.codeSource?.location?.toURI()
                if (codeLoc != null) {
                    val base = File(codeLoc).let { if (it.isFile) it.parentFile else it }
                    if (base != null) {
                        add(base)
                        add(File(base, "natives"))
                        base.parentFile?.let { parent ->
                            add(File(parent, "natives"))
                            add(File(parent, "app/resources"))
                        }
                    }
                }
            }
            // Dev workspace build output paths (relative to repo root or :desktop module)
            val cwd = File(System.getProperty("user.dir", "."))
            val platformDir = if (isWindows) "native-win64" else "native"
            add(File(cwd, "desktop/build/staged-natives"))
            add(File(cwd, "build/staged-natives"))
            add(File(cwd, "desktop/build/$platformDir"))
            add(File(cwd, "build/$platformDir"))
        }

        for (dir in candidates) {
            if (File(dir, libFileName).isFile) {
                return dir
            }
        }

        // Last resort: extract bundled classpath natives (if packaged inside JAR)
        return extractBundledNatives(libFileName, isWindows)
    }

    private fun extractBundledNatives(libFileName: String, isWindows: Boolean): File? {
        val cl = DesktopNativeBridge::class.java.classLoader ?: return null
        val prefix = if (isWindows) "natives/windows-x64" else "natives/posix"
        if (cl.getResource("$prefix/$libFileName") == null) return null

        val files = if (isWindows) {
            listOf(
                "avutil-60.dll",
                "swresample-6.dll",
                "swscale-9.dll",
                "avcodec-62.dll",
                "avformat-62.dll",
                "libgme.dll",
                "mkw_native.dll",
            )
        } else {
            listOf(libFileName)
        }
        val cacheRoot = File(
            System.getProperty("java.io.tmpdir", "."),
            "jukekart-natives-0.1.6",
        ).apply { mkdirs() }

        for (name in files) {
            val stream = cl.getResourceAsStream("$prefix/$name") ?: continue
            val target = File(cacheRoot, name)
            stream.use { input ->
                val bytes = input.readBytes()
                if (!target.isFile || target.length() != bytes.size.toLong()) {
                    target.writeBytes(bytes)
                }
            }
        }
        return if (File(cacheRoot, libFileName).isFile) cacheRoot else null
    }

    // ---- File path source binding (Desktop replacement for Android ParcelFileDescriptor) ----
    external fun bindSourcePath(
        engine: Long,
        asset: Int,
        provider: String,
        path: String,
        preparation: Int,
        root: String,
        expectedDigest: ByteArray?,
    ): Int

    external fun loadLinearPath(
        engine: Long,
        provider: String,
        path: String,
        loop: Boolean,
        preparation: Int,
        root: String,
        expectedDigest: ByteArray?,
    ): Int

    // ---- Output devices & software master volume ----
    external fun listOutputDevices(): Array<String>?
    external fun setPreferredOutputDevice(deviceId: String?)
    external fun setMasterVolume(linearGain: Float)
    external fun getMasterVolume(): Float

    fun queryOutputDevices(): List<OutputDevice> {
        if (!ensureLoaded()) return emptyList()
        val rows = runCatching { listOutputDevices() }.getOrNull().orEmpty()
        return rows.mapNotNull { row ->
            val firstSep = row.indexOf('|')
            if (firstSep < 0) return@mapNotNull null
            val secondSep = row.indexOf('|', firstSep + 1)
            if (secondSep < 0) return@mapNotNull null
            val isDefault = row.substring(0, firstSep) == "1"
            val id = row.substring(firstSep + 1, secondSep)
            val name = row.substring(secondSep + 1)
            OutputDevice(id = id, name = name, isDefault = isDefault)
        }
    }

    // ---- OS Accessibility (Reduced Motion) ----
    external fun prefersReducedMotion(): Boolean

    fun queryReducedMotion(): Boolean =
        if (ensureLoaded()) runCatching { prefersReducedMotion() }.getOrDefault(false) else false

    // ---- Windows System Media Transport Controls (SMTC) ----
    const val SMTC_STATUS_STOPPED = 0
    const val SMTC_STATUS_PLAYING = 1
    const val SMTC_STATUS_PAUSED = 2

    const val SMTC_CMD_NONE = 0
    const val SMTC_CMD_PLAY = 1
    const val SMTC_CMD_PAUSE = 2
    const val SMTC_CMD_STOP = 3
    const val SMTC_CMD_NEXT = 4
    const val SMTC_CMD_PREVIOUS = 5

    external fun smtcInit(hwnd: Long): Boolean
    external fun smtcUpdateMetadata(title: String?, artist: String?, album: String?)
    external fun smtcUpdatePlaybackStatus(status: Int)
    external fun smtcPollCommand(): Int
    external fun smtcShutdown()

    // ---- LGPL FFmpeg Ceremony Video Decoder (silent video-only BGRA frames) ----
    external fun videoOpen(path: String): Long
    external fun videoInfo(handle: Long): LongArray?
    external fun videoDecodeAt(handle: Long, positionMs: Long, directBgraBuffer: ByteBuffer): Int
    external fun videoClose(handle: Long)

    fun queryVideoInfo(handle: Long): VideoInfo? {
        if (handle == 0L || !ensureLoaded()) return null
        val arr = videoInfo(handle) ?: return null
        if (arr.size < 3) return null
        return VideoInfo(
            width = arr[0].toInt(),
            height = arr[1].toInt(),
            durationMs = arr[2],
        )
    }
}

object DesktopAudioEngineBinder : AudioEngineFileBinder {
    override fun bindBwavFile(
        handle: Long,
        assetIndex: Int,
        file: File,
        assetId: String,
        streamed: Boolean,
        expectedSha256: ByteArray?,
    ): Int {
        if (!DesktopNativeBridge.ensureLoaded()) return AudioEngine.CLOSED
        return DesktopNativeBridge.bindSourcePath(
            engine = handle,
            asset = assetIndex,
            provider = AudioEngine.PROVIDER_BWAV,
            path = file.absolutePath,
            preparation = if (streamed) AudioEngine.PREPARATION_STREAMED else AudioEngine.PREPARATION_PREPARED,
            root = assetId,
            expectedDigest = expectedSha256,
        )
    }

    override fun loadLinearFile(
        handle: Long,
        file: File,
        assetId: String,
        loop: Boolean,
        streamed: Boolean,
        expectedSha256: ByteArray?,
    ): Int {
        if (!DesktopNativeBridge.ensureLoaded()) return AudioEngine.CLOSED
        return DesktopNativeBridge.loadLinearPath(
            engine = handle,
            provider = AudioEngine.PROVIDER_BWAV,
            path = file.absolutePath,
            loop = loop,
            preparation = if (streamed) AudioEngine.PREPARATION_STREAMED else AudioEngine.PREPARATION_PREPARED,
            root = assetId,
            expectedDigest = expectedSha256,
        )
    }
}
