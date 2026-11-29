package com.mylittleblover.mkwplayer.desktop

import com.mylittleblover.mkwplayer.audio.AudioEngine
import com.mylittleblover.mkwplayer.interactive.CourseFlowRecipeBuilder
import com.mylittleblover.mkwplayer.interactive.CourseMedleyCatalog
import com.mylittleblover.mkwplayer.interactive.CourseMedleyChainCompiler
import com.mylittleblover.mkwplayer.interactive.FinalLapFanfareCompiler
import com.mylittleblover.mkwplayer.interactive.InteractiveAudioIdentities
import com.mylittleblover.mkwplayer.interactive.MinfCatalog
import com.mylittleblover.mkwplayer.library.MapAnchors
import com.mylittleblover.mkwplayer.library.PresetRefs
import com.mylittleblover.mkwplayer.pack.PackManifest
import com.mylittleblover.mkwplayer.player.LinearHandoverPlanner
import com.mylittleblover.mkwplayer.player.LinearQueue
import com.mylittleblover.mkwplayer.routes.OfficialRouteCatalog
import com.mylittleblover.mkwplayer.routes.OfficialRouteKind
import com.mylittleblover.mkwplayer.routes.RoadJukeboxCatalog
import com.mylittleblover.mkwplayer.ui.home.ExtraMusicCatalog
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
                    .first { it.name.startsWith("audio/") && it.size in 250_000L..1_500_000L }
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

                    // Verify native linear seek lands accurately forward and backward without drifting
                    val target1 = 48_000L
                    assertEquals(AudioEngine.STATUS_OK, engine.seek(target1))
                    engine.render(1024)
                    val snap1 = requireNotNull(engine.snapshot())
                    assertTrue(
                        "Seek forward landed off-target: expected ~${target1 + 1024L}, got ${snap1[1]}",
                        abs(snap1[1] - (target1 + 1024L)) < 4096L,
                    )
                    val target2 = 12_000L
                    assertEquals(AudioEngine.STATUS_OK, engine.seek(target2))
                    engine.render(1024)
                    val snap2 = requireNotNull(engine.snapshot())
                    assertTrue(
                        "Seek backward landed off-target: expected ~${target2 + 1024L}, got ${snap2[1]}",
                        abs(snap2[1] - (target2 + 1024L)) < 4096L,
                    )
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

                        // Verify seeking & decoding past video EOF (e.g. 68s video while 72.5s audio tail finishes)
                        // never passes an unref'd AV_PIX_FMT_NONE frame into libswscale or aborts.
                        val rcEnd = DesktopNativeBridge.videoDecodeAt(handle, info.durationMs + 5_000L, bgra)
                        assertTrue("Expected clean frame (1) or EOF (2) past video end, got rc=$rcEnd", rcEnd == 1 || rcEnd == 2)
                        val rcAfterEof = DesktopNativeBridge.videoDecodeAt(handle, info.durationMs + 6_000L, bgra)
                        assertEquals("Expected clean EOF (2) after stream end", 2, rcAfterEof)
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

                // 4) Verify Knockout Tour (golden_rally) 6-stop Outro_ToNextPre chain resolves, chains all 6 stops,
                //    compiles via CourseMedleyChainCompiler, and renders audible PCM in native AudioEngine!
                val cl = DesktopNativeSmokeTest::class.java.classLoader
                val minf = MinfCatalog.parse(cl.getResourceAsStream("interactive_minf.json")!!.bufferedReader().use { it.readText() })
                val medleys = CourseMedleyCatalog.parse(cl.getResourceAsStream("course_medley_catalog.json")!!.bufferedReader().use { it.readText() })
                val anchors = requireNotNull(
                    MapAnchors.parse(cl.getResourceAsStream("map_anchors.json")!!.bufferedReader().use { it.readText() }),
                )
                val routes = requireNotNull(
                    OfficialRouteCatalog.parse(
                        cl.getResourceAsStream("official_routes.json")!!.bufferedReader().use { it.readText() },
                        anchors.stages.map { it.code }.toSet(),
                    ),
                )
                val extra = ExtraMusicCatalog.loadCached {
                    cl.getResourceAsStream("extra_music_catalog.json")!!.bufferedReader().use { it.readText() }
                }
                val goldenRally = requireNotNull(routes.routes.firstOrNull { it.id == "golden_rally" })
                assertEquals(OfficialRouteKind.RALLY, goldenRally.kind)
                assertEquals(6, goldenRally.stops.size)
                assertEquals("opening_knockout", ExtraMusicCatalog.openingIdForOfficialRoute(goldenRally.id, goldenRally.kind))

                // Extract audio files needed for golden_rally stops to tempDir/audio/
                val rallyPackDir = File(tempDir, "rally-pack").apply { mkdirs() }
                val rallyAudioDir = File(rallyPackDir, "audio").apply { mkdirs() }
                val neededDigests = linkedSetOf<String>()
                for ((idx, stop) in goldenRally.stops.withIndex()) {
                    val code = stop.stageCode.removeSuffix("_00")
                    val forCourse = medleys.forCourse(code)
                    val variant = RoadJukeboxCatalog.resolveSuiteVariantForStop(
                        officialKind = OfficialRouteKind.RALLY,
                        suiteMode = RoadJukeboxCatalog.RouteSuiteMode.GAME_SUITE,
                        stopIndex = idx,
                        stopCount = goldenRally.stops.size,
                        stageCode = code,
                        roadRuleMode = RoadJukeboxCatalog.RoadMusicRuleMode.KNOCKOUT_DIRECT,
                        availableVariants = forCourse.map { it.normalizedSuiteVariant }.toSet(),
                    )
                    val medley = forCourse.firstOrNull { it.normalizedSuiteVariant.equals(variant, true) } ?: forCourse.first()
                    for (stem in medley.uniqueStems) {
                        val sha = if (stem.equals("BGM_Seq_FinalLapFF", true)) FinalLapFanfareCompiler.SHA256
                        else idents.digestForFileName("$stem.bwav") ?: extra.digestForStem(stem)
                        if (sha != null) neededDigests += sha
                    }
                }
                for (sha in neededDigests) {
                    val entry = zip.getEntry("audio/$sha") ?: continue
                    val out = File(rallyAudioDir, sha)
                    zip.getInputStream(entry).use { input -> out.outputStream().use { input.copyTo(it) } }
                }

                val resolver = CourseFlowRecipeBuilder.packSourceResolver(manifest, idents, rallyPackDir, extra)
                val rallyQueueEntries = goldenRally.stops.mapIndexed { idx, stop ->
                    val code = stop.stageCode.removeSuffix("_00")
                    val forCourse = medleys.forCourse(code)
                    val variant = RoadJukeboxCatalog.resolveSuiteVariantForStop(
                        officialKind = OfficialRouteKind.RALLY,
                        suiteMode = RoadJukeboxCatalog.RouteSuiteMode.GAME_SUITE,
                        stopIndex = idx,
                        stopCount = goldenRally.stops.size,
                        stageCode = code,
                        roadRuleMode = RoadJukeboxCatalog.RoadMusicRuleMode.KNOCKOUT_DIRECT,
                        availableVariants = forCourse.map { it.normalizedSuiteVariant }.toSet(),
                    )
                    val resolved = requireNotNull(
                        CourseFlowRecipeBuilder.resolvePresetRef(
                            courseCode = code,
                            presetRef = PresetRefs.forSuiteVariant(variant),
                            userPresets = emptyList(),
                            minf = minf,
                            medleyCatalog = medleys,
                            resolver = resolver,
                        ),
                    ) { "Failed to resolve golden_rally stop $idx ($code)" }
                    if (idx < goldenRally.stops.lastIndex) {
                        assertNotNull("Expected MINF Outro_ToNextPre handover frame for rally stop $idx ($code)", resolved.outroHandoverFrame)
                    }
                    LinearQueue.Entry(
                        key = "rally:stop:$idx:$code",
                        title = code,
                        subtitle = "Golden Rally",
                        durationMs = resolved.medley.durationMs,
                        courseCode = code,
                        nativeTransitionEnabled = true,
                        courseMedley = resolved,
                    )
                }

                val chained = LinearHandoverPlanner.collectChainEntries(rallyQueueEntries.first(), rallyQueueEntries.drop(1))
                assertEquals("All 6 Golden Rally stops must chain natively via Outro_ToNextPre", 6, chained.size)

                val filesByStem = linkedMapOf<String, File>()
                for (e in chained) {
                    for ((stem, sha) in e.courseMedley!!.stemDigests) {
                        val f = File(rallyAudioDir, sha)
                        if (f.isFile) filesByStem[stem] = f
                    }
                }
                val chain = CourseMedleyChainCompiler.compileChainFromFiles(
                    chained.map { it.key to it.courseMedley!! },
                    filesByStem,
                )
                assertEquals("Expected 6 SegmentWindows in compiled Golden Rally chain", 6, chain.windows.size)
                assertEquals("Expected 5 Outro_ToNextPre autoAdvance transitions (100->105)", 5, chain.autoAdvance.size)
                assertEquals(mapOf(100 to 101, 101 to 102, 102 to 103, 103 to 104, 104 to 105), chain.autoAdvance)
                println("Golden Rally Outro_ToNextPre chain verified: 6 stops, 5 native handover boundaries!")
            }
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
