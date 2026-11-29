package com.mylittleblover.mkwplayer.desktop

import com.mylittleblover.mkwplayer.audio.AudioEngine
import com.mylittleblover.mkwplayer.interactive.InteractiveAudioIdentities
import com.mylittleblover.mkwplayer.pack.PackManifest
import com.mylittleblover.player2.platform.audio.DesktopNativeBridge
import com.mylittleblover.player2.platform.audio.NativeAudioLibrary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.util.zip.ZipFile
import kotlin.math.abs

class DesktopNativeSmokeTest {

    @Test
    fun nativeEngineAndDevicesWorkOnDesktop() {
        assertTrue(
            "Failed to load mkw_native: ${DesktopNativeBridge.lastLoadError}",
            DesktopNativeBridge.ensureLoaded(),
        )
        assertEquals(48_000, NativeAudioLibrary.transportSampleRate())

        val engine = AudioEngine.create()
        assertNotNull("AudioEngine.create() returned null", engine)
        try {
            assertTrue(engine!!.sampleRate > 0)
        } finally {
            engine?.close()
        }

        // Master volume roundtrip
        DesktopNativeBridge.setMasterVolume(0.75f)
        assertEquals(0.75f, DesktopNativeBridge.getMasterVolume(), 0.001f)
        DesktopNativeBridge.setMasterVolume(1.0f)

        // Reduced motion query should never crash
        val reduced = DesktopNativeBridge.queryReducedMotion()
        println("Desktop prefersReducedMotion = $reduced")

        // Enumerate real OS playback devices via miniaudio
        val devices = DesktopNativeBridge.queryOutputDevices()
        println("Desktop audio output devices (${devices.size}): ${devices.joinToString { "${it.name}${if (it.isDefault) " [default]" else ""}" }}")
    }

    @Test
    fun realPackAudioAndCeremonyVideoDecodeWhenAvailable() {
        assertTrue(DesktopNativeBridge.ensureLoaded())
        val envPack = System.getenv("JUKEKART_TEST_PACK")?.takeIf { it.isNotBlank() }?.let(::File)
        val siblingPack = File(System.getProperty("user.dir", ".")).canonicalFile
            .let { dir -> listOfNotNull(dir.parentFile, dir.parentFile?.parentFile) }
            .map { File(it, "MKW-Player-dist/JukeKart-Complete-All.mkwpack") }
            .firstOrNull { it.isFile }
        val pack = envPack?.takeIf { it.isFile } ?: siblingPack
        if (pack == null || !pack.isFile) {
            println("Skipping real pack decode smoke test (pack not present on this machine)")
            return
        }

        val tempDir = File(System.getProperty("java.io.tmpdir"), "jukekart-desktop-smoke").apply { mkdirs() }
        try {
            ZipFile(pack).use { zip ->
                // 1) Test real BWAV file-path streaming decode via DesktopAudioEngineBinder + player2_engine
                val bwavEntry = zip.entries().asSequence()
                    .first { it.name.startsWith("audio/") && it.size in 50_000L..1_500_000L }
                val sha256 = bwavEntry.name.removePrefix("audio/")
                val bwavFile = File(tempDir, "$sha256.bwav")
                zip.getInputStream(bwavEntry).use { input ->
                    bwavFile.outputStream().use { out -> input.copyTo(out) }
                }

                val engine = requireNotNull(AudioEngine.create())
                try {
                    val loadStatus = engine.loadLinearFile(bwavFile, sha256, loop = false, streamed = true)
                    assertEquals("loadLinearFile failed with status=$loadStatus", AudioEngine.STATUS_OK, loadStatus)
                    assertEquals(AudioEngine.STATUS_OK, engine.play(AudioEngine.PLAY_LINEAR))
                    var maxAbs = 0f
                    repeat(8) {
                        val pcm = engine.render(1024)
                        assertNotNull("render returned null", pcm)
                        for (s in pcm!!) {
                            val a = abs(s)
                            if (a > maxAbs) maxAbs = a
                        }
                    }
                    println("Real BWAV ($sha256) decoded max amplitude = $maxAbs")
                    assertTrue("Expected audible PCM from real BWAV, got silence ($maxAbs)", maxAbs > 1e-4f)
                } finally {
                    engine.close()
                }

                // 2) Test real ceremony video `.webm` decode via LGPL FFmpeg DesktopVideoDecoder
                val videoEntry = zip.getEntry("artwork/rainbow_appears.webm")
                if (videoEntry != null) {
                    val videoFile = File(tempDir, "rainbow_appears.webm")
                    if (!videoFile.isFile || videoFile.length() != videoEntry.size) {
                        zip.getInputStream(videoEntry).use { input ->
                            videoFile.outputStream().use { out -> input.copyTo(out) }
                        }
                    }
                    val handle = DesktopNativeBridge.videoOpen(videoFile.absolutePath)
                    assertTrue("videoOpen returned 0 for rainbow_appears.webm", handle != 0L)
                    try {
                        val info = requireNotNull(DesktopNativeBridge.queryVideoInfo(handle))
                        println("Ceremony video info: ${info.width}x${info.height}, duration=${info.durationMs}ms")
                        assertTrue("Invalid width: ${info.width}", info.width > 0)
                        assertTrue("Invalid height: ${info.height}", info.height > 0)
                        assertTrue("Invalid duration: ${info.durationMs}", info.durationMs > 10_000L)

                        val bgra = ByteBuffer.allocateDirect(info.width * info.height * 4)
                        val rc = DesktopNativeBridge.videoDecodeAt(handle, 15_000L, bgra)
                        assertEquals("videoDecodeAt failed rc=$rc", 1, rc)
                        var nonZeroBytes = 0
                        for (i in 0 until minOf(bgra.capacity(), 200_000) step 4) {
                            val b = bgra.get(i).toInt() and 0xFF
                            val g = bgra.get(i + 1).toInt() and 0xFF
                            val r = bgra.get(i + 2).toInt() and 0xFF
                            if (b > 0 || g > 0 || r > 0) nonZeroBytes++
                        }
                        println("Ceremony video decoded frame at 15s: non-black sampled pixels = $nonZeroBytes")
                        assertTrue("Expected visible non-black video pixels at t=15s", nonZeroBytes > 100)
                    } finally {
                        DesktopNativeBridge.videoClose(handle)
                    }
                }

                // 3) Verify full pack manifest resolves all 30 official stages + primary audio assets cleanly
                val manifestEntry = zip.getEntry(PackManifest.MEMBER_NAME)
                assertNotNull("Pack missing ${PackManifest.MEMBER_NAME}", manifestEntry)
                val manifestText = zip.getInputStream(manifestEntry!!).bufferedReader().use { it.readText() }
                val manifest = requireNotNull(PackManifest.parse(manifestText).manifestOrNull())
                val identsText = DesktopNativeSmokeTest::class.java.classLoader
                    .getResourceAsStream("interactive_audio_identities.json")
                    ?.bufferedReader()?.use { it.readText() }
                val idents = requireNotNull(identsText?.let(InteractiveAudioIdentities::parse))
                assertEquals("Expected all 30 courses in complete pack manifest", 30, manifest.stages.size)
                for (stage in manifest.stages) {
                    val primary = stage.tracks.mapNotNull { manifest.track(it) }.firstOrNull { tr ->
                        val ident = idents.identityForDigest(tr.primary.sha256)
                        ident != null && (ident.role == "Main" || ident.stage == "Rainbow")
                    }
                    assertNotNull("Stage ${stage.code} did not resolve primary Main/Rainbow track", primary)
                    assertNotNull(
                        "Stage ${stage.code} primary audio missing in pack zip",
                        zip.getEntry("audio/${primary!!.primary.sha256}"),
                    )
                }
            }
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
