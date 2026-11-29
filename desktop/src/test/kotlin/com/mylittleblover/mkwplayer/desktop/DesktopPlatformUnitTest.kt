package com.mylittleblover.mkwplayer.desktop

import com.mylittleblover.mkwplayer.desktop.art.DesktopArtworkCache
import com.mylittleblover.mkwplayer.desktop.i18n.DesktopStrings
import com.mylittleblover.mkwplayer.desktop.player.DesktopInspectorTab
import com.mylittleblover.mkwplayer.desktop.player.DesktopNavTab
import com.mylittleblover.mkwplayer.desktop.storage.DesktopSettings
import com.mylittleblover.mkwplayer.desktop.storage.DesktopStorage
import com.mylittleblover.mkwplayer.desktop.ui.kit.DesktopStaffCreditsTheme
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSliderMath
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSliderSpecialStyle
import com.mylittleblover.mkwplayer.desktop.ui.kit.recordingVersionLabel
import com.mylittleblover.mkwplayer.desktop.ui.kit.stageText
import com.mylittleblover.mkwplayer.desktop.unlock.DesktopSpecialCupQuiz
import com.mylittleblover.mkwplayer.ui.home.ExtraMusicCatalog
import com.mylittleblover.mkwplayer.unlock.SpecialCupRules
import com.mylittleblover.mkwplayer.unlock.StaffCreditsTrigger
import com.mylittleblover.mkwplayer.unlock.StaffCreditsUnlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class DesktopPlatformUnitTest {

    @Test
    fun allDesktopStringsHaveNonBlankFourLanguageCoverage() {
        val langs = listOf("en", "zh-Hans", "zh-Hant", "ja")
        for ((key, translations) in DesktopStrings.DESKTOP_STRINGS) {
            for (lang in langs) {
                val value = translations[lang]
                assertTrue("Missing $lang translation for DESKTOP_STRINGS[$key]", !value.isNullOrBlank())
            }
        }
    }

    @Test
    fun fourLanguageXmlStageTextAndLocalizedNamesLoadCleanly() {
        val sampleKeys = listOf(
            "theme_accent_mario_red",
            "interactive_title",
            "interactive_start",
            "interactive_action_next",
            "interactive_action_fast",
            "interactive_action_end",
            "interactive_stop_hold_hint",
            "map_title",
            "flow_editor_title",
            "settings_backup_title",
            "quiz_title",
            "eq_title",
            "sleep_timer_title",
            "speed_pitch_title",
            "media_course_locked_name",
            "media_course_locked_progress",
            "staff_credits_unlocked_toast",
            "route_pure_freeroam_title",
            "route_pure_freeroam_pool_route",
            "route_pure_freeroam_pool_game",
            "unlock_mystery_banner_title",
            "unlock_ceremony_congrats_title",
        )
        for (lang in listOf("en", "zh-Hans", "zh-Hant", "ja")) {
            val s = DesktopStrings.load(lang)
            assertEquals(lang, s.languageTag)
            val courseName = s.localizedName("FirstCircuit")
            assertTrue("Missing localized course name for $lang", courseName.isNotBlank() && courseName != "FirstCircuit")
            for (k in sampleKeys) {
                val resolved = s.get(k)
                assertTrue("Key $k leaked raw key in $lang", resolved.isNotBlank() && resolved != k)
            }
            val mainStage = stageText(s, "Main", "FirstCircuit")
            assertTrue("stageText Main leaked key in $lang: $mainStage", mainStage.isNotBlank() && !mainStage.contains("stage_main"))
            if (lang != "en") {
                assertTrue("stageText Main should be localized in $lang, got: $mainStage", mainStage != "Main")
            }
            val snowWater = recordingVersionLabel(s, 2, "SnowMountain")
            assertTrue("SnowMountain version 2 leaked in $lang: $snowWater", snowWater.isNotBlank() && !snowWater.contains("stage_pattern_water"))
            val dkLap = stageText(s, "Region3", "DonkeyKong")
            assertTrue("DK Region3 leaked in $lang: $dkLap", dkLap.isNotBlank() && dkLap != "Region3")
        }
    }

    @Test
    fun androidBeta016NavigationAndInspectorParityHold() {
        assertEquals(
            listOf(DesktopNavTab.HOME, DesktopNavTab.MEDIA, DesktopNavTab.WORLD_MAP, DesktopNavTab.PLAYLISTS, DesktopNavTab.SETTINGS),
            DesktopNavTab.entries,
        )
        assertEquals(
            listOf(DesktopInspectorTab.QUEUE, DesktopInspectorTab.STAGE_PAD, DesktopInspectorTab.MARKERS),
            DesktopInspectorTab.entries,
        )
    }

    @Test
    fun specialCup27CourseAndStaffCredits30CourseUnlockAndVisibilityParity() {
        val eligible = StaffCreditsUnlock.ALL_MAIN_COURSE_CODES
            .filterNot { SpecialCupRules.isExcludedFromUnlock(it) }
            .toSet()
        assertEquals(27, eligible.size)
        assertFalse("Rainbow" in eligible)
        assertFalse("BigTree" in eligible)
        assertFalse("SFCMarioCircuit" in eligible)

        // Special Cup & Staff Credits extra track gating
        assertFalse(ExtraMusicCatalog.isVisible("opening_special", specialUnlocked = false, staffCreditsUnlocked = false))
        assertTrue(ExtraMusicCatalog.isVisible("opening_special", specialUnlocked = true, staffCreditsUnlocked = false))
        assertFalse(ExtraMusicCatalog.isVisible("staff_credits", specialUnlocked = true, staffCreditsUnlocked = false))
        assertTrue(ExtraMusicCatalog.isVisible("staff_credits", specialUnlocked = true, staffCreditsUnlocked = true))
        assertFalse(ExtraMusicCatalog.isVisible("nm_special_119", specialUnlocked = true, staffCreditsUnlocked = false))
        assertTrue(ExtraMusicCatalog.isVisible("nm_special_119", specialUnlocked = true, staffCreditsUnlocked = true))

        // Staff Credits 29 -> 30 linear auto-queue & interactive defer behavior
        val scLinear = StaffCreditsUnlock()
        val first29 = StaffCreditsUnlock.ALL_MAIN_COURSE_CODES.take(29)
        val lastOne = StaffCreditsUnlock.ALL_MAIN_COURSE_CODES.last()
        first29.forEach { code ->
            assertEquals(StaffCreditsTrigger.NONE, scLinear.onCourseCompleted(code, isInteractiveMode = false))
        }
        assertFalse(scLinear.isUnlocked)
        assertEquals(StaffCreditsTrigger.QUEUE_NEXT_LINEAR, scLinear.onCourseCompleted(lastOne, isInteractiveMode = false))
        assertTrue(scLinear.isUnlocked)
        assertEquals(StaffCreditsTrigger.NONE, scLinear.onCourseCompleted(lastOne, isInteractiveMode = false))

        val scInteractive = StaffCreditsUnlock()
        scInteractive.seedCompletedCourses(first29.toSet())
        assertEquals(StaffCreditsTrigger.DEFER_UNTIL_INTERACTIVE_EXIT, scInteractive.onCourseCompleted(lastOne, isInteractiveMode = true))
        assertTrue(scInteractive.consumeDeferredInteractiveTrigger())
        assertFalse(scInteractive.consumeDeferredInteractiveTrigger())
    }

    @Test
    fun bundledAndroidCupRallyAndStageVectorDrawablesParseIntoImageVector() {
        for (cup in listOf("cup_mushroom", "cup_flower", "cup_star", "cup_shell", "cup_banana", "cup_leaf", "cup_lightning", "cup_special")) {
            val vec = DesktopArtworkCache.loadVectorDrawable(cup)
            assertNotNull("Expected bundled VectorDrawable $cup.xml to parse", vec)
        }
        assertEquals("sv_00", DesktopArtworkCache.rallyVectorName("golden_rally"))
        assertEquals(listOf("sv_00.png", "sv_00.webp"), DesktopArtworkCache.routeEmblemCandidates("golden_rally"))
        for (course in listOf("FirstCircuit", "Rainbow", "DonkeyKong", "KoopaTroopaBeach", "Cinema", "SnowMountain")) {
            val drawableName = DesktopArtworkCache.stageVectorName(course)
            assertNotNull("Missing stageVectorName for $course", drawableName)
            val vec = DesktopArtworkCache.loadVectorDrawable(drawableName!!)
            assertNotNull("Expected bundled VectorDrawable $drawableName.xml to parse", vec)
        }
    }

    @Test
    fun staffCredits18SegmentThemeAndSliderMathMatchSpec() {
        val c0 = DesktopStaffCreditsTheme.resolveCue("extra:staff_credits", null, 1_000L)
        assertTrue(c0?.style is MkwSliderSpecialStyle.Solid)
        val c15 = DesktopStaffCreditsTheme.resolveCue("extra:staff_credits", null, 245_000L)
        assertTrue("Expected SplitDual at 245s", c15?.style is MkwSliderSpecialStyle.SplitDual)
        val c17 = DesktopStaffCreditsTheme.resolveCue("extra:staff_credits", null, 280_000L)
        assertTrue("Expected RainbowFlow at 280s", c17?.style is MkwSliderSpecialStyle.RainbowFlow)

        assertEquals(0.5f, MkwSliderMath.fractionForValue(0f, -12f..12f), 0.0001f)
        val (s, e) = MkwSliderMath.fillFractions(0.25f, -12f..12f, centerZero = true)
        assertEquals(0.25f, s, 0.0001f)
        assertEquals(0.5f, e, 0.0001f)
    }

    @Test
    fun settingsRoundTripAndQuizPassLogicWork() {
        val tmp = Files.createTempDirectory("jukekart-desktop-settings").toFile()
        try {
            val storage = DesktopStorage(tmp)
            val custom = DesktopSettings(
                languageTag = "ja",
                themeAccentId = "rosalina_blue",
                masterVolume = 0.62f,
                minimizeToTray = false,
            )
            storage.saveSettings(custom)
            val reloaded = storage.loadSettings()
            assertEquals("ja", reloaded.languageTag)
            assertEquals("rosalina_blue", reloaded.themeAccentId)
            assertEquals(0.62f, reloaded.masterVolume, 0.001f)
            assertEquals(false, reloaded.minimizeToTray)
        } finally {
            tmp.deleteRecursively()
        }

        var session = DesktopSpecialCupQuiz.SessionState()
        for (q in DesktopSpecialCupQuiz.questions) {
            val (next, _) = session.submitAnswer(q.correctIndex)
            session = next
        }
        assertTrue(session.completed)
    }

    @Test
    fun artworkCacheRespectsCandidatePriorityWhenFallbackWasCachedFirst() {
        val tmp = Files.createTempDirectory("jukekart-art-priority").toFile()
        try {
            val artDir = java.io.File(tmp, "artwork").apply { mkdirs() }
            fun writePng(file: java.io.File, width: Int, height: Int, rgb: Int) {
                val img = java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB)
                for (y in 0 until height) for (x in 0 until width) img.setRGB(x, y, rgb)
                javax.imageio.ImageIO.write(img, "png", file)
            }
            writePng(java.io.File(artDir, "cover_coaster.png"), 16, 9, 0xFFCC0000.toInt())
            writePng(java.io.File(artDir, "stage_coaster.png"), 8, 8, 0xFF00AA00.toInt())
            writePng(java.io.File(artDir, "album.png"), 10, 10, 0xFF0000CC.toInt())

            DesktopArtworkCache.evictAll()
            // Simulate World Map / Console caching stage_coaster.png & album.png first
            val stageImg = DesktopArtworkCache.loadSync(tmp, DesktopArtworkCache.mapStagePinCandidates("Coaster"))
            assertNotNull(stageImg)
            assertEquals(8, stageImg!!.width)
            val albumImg = DesktopArtworkCache.loadSync(tmp, listOf("album.png"))
            assertNotNull(albumImg)
            assertEquals(10, albumImg!!.width)

            val coverCandidates = DesktopArtworkCache.courseCoverCandidates("Coaster")
            assertFalse("courseCoverCandidates must not include stage_*.png cutouts", coverCandidates.any { it.startsWith("stage_") })
            // getCached MUST return null (not album.png!) because cover_coaster.webp/.png haven't been checked yet
            assertEquals(null, DesktopArtworkCache.getCached(tmp, coverCandidates))

            // loadSync must pick cover_coaster.png (16x9) instead of already-cached album.png (10x10)
            val coverImg = DesktopArtworkCache.loadSync(tmp, coverCandidates)
            assertNotNull(coverImg)
            assertEquals(16, coverImg!!.width)
            assertEquals(9, coverImg.height)
            // Now that cover_coaster.webp is recorded missing and cover_coaster.png is cached, getCached hits cleanly
            assertEquals(16, DesktopArtworkCache.getCached(tmp, coverCandidates)?.width)
        } finally {
            DesktopArtworkCache.evictAll()
            tmp.deleteRecursively()
        }
    }
}
