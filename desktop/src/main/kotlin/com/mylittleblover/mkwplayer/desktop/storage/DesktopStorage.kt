package com.mylittleblover.mkwplayer.desktop.storage

import com.mylittleblover.mkwplayer.audio.EqualizerPreset
import com.mylittleblover.mkwplayer.audio.MasterDspStateConfig
import com.mylittleblover.mkwplayer.audio.NonInteractiveLoopConfig
import com.mylittleblover.mkwplayer.audio.NonInteractiveLoopMode
import com.mylittleblover.mkwplayer.audio.OutputTrim
import com.mylittleblover.mkwplayer.audio.PlaybackRateConfig
import com.mylittleblover.mkwplayer.library.BackupPreferencesSnapshot
import com.mylittleblover.mkwplayer.library.CoursePresetStore
import com.mylittleblover.mkwplayer.library.DailySelectionStore
import com.mylittleblover.mkwplayer.library.FavoriteStore
import com.mylittleblover.mkwplayer.library.PlayStatsStore
import com.mylittleblover.mkwplayer.library.PlaylistStore
import com.mylittleblover.mkwplayer.library.RecentCourseStore
import com.mylittleblover.mkwplayer.library.TrackMarkerStore
import com.mylittleblover.mkwplayer.pack.InternalPackLibrary
import com.mylittleblover.mkwplayer.pack.PackImportCheckpointStore
import com.mylittleblover.mkwplayer.player.LinearSessionStore
import com.mylittleblover.mkwplayer.routes.CustomRouteStore
import com.mylittleblover.mkwplayer.unlock.StaffCreditsStore
import com.mylittleblover.mkwplayer.unlock.UnlockStore
import com.mylittleblover.mkwplayer.unlock.UnlockTestStore
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale

data class DesktopSettings(
    val languageTag: String = "",
    val themeAccentId: String = "mario_red",
    val preferredOutputDeviceId: String = "",
    val masterVolume: Float = 0.85f,
    val outputTrimGainDb: Double = OutputTrim.default.gainDb,
    val outputTrimCeilingDb: Double = OutputTrim.default.ceilingDb,
    val dspConfig: MasterDspStateConfig = MasterDspStateConfig(),
    val rateConfig: PlaybackRateConfig = PlaybackRateConfig(),
    val segmentSwitchFadeOutMs: Int = 0,
    val perfectBeatEnabled: Boolean = false,
    val liveVisualizerEnabled: Boolean = false,
    val loopPolicy: NonInteractiveLoopConfig = NonInteractiveLoopConfig.Default,
    val minimizeToTray: Boolean = true,
    val freeRoamFullLibrary: Boolean = false,
    val inspectorOpen: Boolean = true,
    val windowWidthDp: Int = 1280,
    val windowHeightDp: Int = 800,
    val lastExternalPackDir: String = "",
) {
    fun toBackupPreferences(): BackupPreferencesSnapshot = BackupPreferencesSnapshot(
        outputTrimGainDb = outputTrimGainDb,
        outputTrimCeilingDb = outputTrimCeilingDb,
        segmentSwitchFadeOutMs = segmentSwitchFadeOutMs,
        perfectBeatEnabled = perfectBeatEnabled,
        liveVisualizerEnabled = liveVisualizerEnabled,
        dspConfig = dspConfig,
        rateConfig = rateConfig,
    )

    fun applyingBackupPreferences(p: BackupPreferencesSnapshot): DesktopSettings = copy(
        outputTrimGainDb = p.outputTrimGainDb,
        outputTrimCeilingDb = p.outputTrimCeilingDb,
        segmentSwitchFadeOutMs = p.segmentSwitchFadeOutMs,
        perfectBeatEnabled = p.perfectBeatEnabled,
        liveVisualizerEnabled = p.liveVisualizerEnabled,
        dspConfig = p.dspConfig,
        rateConfig = p.rateConfig,
    )
}

/**
 * Owns Desktop persistent data directory (`%APPDATA%\JukeKart`, macOS Application Support,
 * Linux XDG config, or portable `./data` when `portable.flag` sits beside the executable).
 *
 * Uses the exact same JSON store filenames as Android so `UserBackupManager` backups move
 * seamlessly between Android and Desktop with zero conversion.
 */
class DesktopStorage(val rootDir: File = resolveDefaultDataDir()) {

    init {
        rootDir.mkdirs()
    }

    val packsDir: File = File(rootDir, "packs").apply { mkdirs() }
    val routesDir: File = File(rootDir, "routes").apply { mkdirs() }
    private val settingsFile: File = File(rootDir, "desktop-settings.json")

    val packLibrary = InternalPackLibrary(rootDir)
    val importCheckpointStore = PackImportCheckpointStore(File(rootDir, "pack-import-checkpoint.json"))
    val favoriteStore = FavoriteStore(File(rootDir, "user-favorites.json"))
    val playlistStore = PlaylistStore(File(rootDir, "user-playlists.json"))
    val coursePresetStore = CoursePresetStore(File(rootDir, "course-presets.json"))
    val customRouteStore = CustomRouteStore(File(routesDir, "custom_routes.json"))
    val recentCourseStore = RecentCourseStore(File(rootDir, "recent-courses.json"))
    val playStatsStore = PlayStatsStore(File(rootDir, "play-stats.json"))
    val markerStore = TrackMarkerStore.inFilesDir(rootDir)
    val unlockStore = UnlockStore(File(rootDir, "unlock-state.json"))
    val staffCreditsStore = StaffCreditsStore(File(rootDir, "staff-credits-unlock.json"))
    val unlockTestStore = UnlockTestStore(File(rootDir, "unlock-test.json"))
    val dailySelectionStore = DailySelectionStore(File(rootDir, "daily-selection.json"))
    val linearSessionStore = LinearSessionStore(File(rootDir, "linear-session.json"))

    fun loadSettings(): DesktopSettings {
        if (!settingsFile.isFile) return DesktopSettings()
        return runCatching {
            val root = JSONObject(settingsFile.readText(Charsets.UTF_8))
            val bandsArr = root.optJSONArray("eqBandsDb")
            val bands = (0 until 5).map { idx ->
                (bandsArr?.optDouble(idx, 0.0) ?: 0.0).toFloat().coerceIn(-12f, 12f)
            }
            val eqPresetName = root.optString("eqPreset", "")
            val eqPreset = EqualizerPreset.entries.firstOrNull { it.name == eqPresetName }
                ?: EqualizerPreset.matchingOrCustom(bands)
            val loopModeName = root.optString("loopMode", NonInteractiveLoopMode.LOOP_COUNT.name)
            val loopMode = NonInteractiveLoopMode.entries.firstOrNull { it.name == loopModeName }
                ?: NonInteractiveLoopMode.LOOP_COUNT

            DesktopSettings(
                languageTag = root.optString("languageTag", ""),
                themeAccentId = root.optString("themeAccentId", "mario_red"),
                preferredOutputDeviceId = root.optString("preferredOutputDeviceId", ""),
                masterVolume = root.optDouble("masterVolume", 0.85).toFloat().coerceIn(0f, 1f),
                outputTrimGainDb = root.optDouble("outputTrimGainDb", OutputTrim.default.gainDb),
                outputTrimCeilingDb = root.optDouble("outputTrimCeilingDb", OutputTrim.default.ceilingDb),
                dspConfig = MasterDspStateConfig(
                    eqEnabled = root.optBoolean("eqEnabled", false),
                    bandsDb = bands,
                    preset = eqPreset,
                    bassBoostPercent = root.optInt("bassBoostPercent", 0).coerceIn(0, 100),
                    loudnessDb = root.optDouble("loudnessDb", 0.0).toFloat().coerceIn(0f, 9f),
                ),
                rateConfig = PlaybackRateConfig(
                    speed = root.optDouble("playbackSpeed", 1.0).toFloat(),
                    pitchSemitones = root.optDouble("playbackPitch", 0.0).toFloat(),
                    preservePitch = root.optBoolean("preservePitch", true),
                ).normalized(),
                segmentSwitchFadeOutMs = root.optInt("segmentSwitchFadeOutMs", 0).coerceIn(0, 5000),
                perfectBeatEnabled = root.optBoolean("perfectBeatEnabled", false),
                liveVisualizerEnabled = root.optBoolean("liveVisualizerEnabled", false),
                loopPolicy = NonInteractiveLoopConfig(
                    mode = loopMode,
                    loopCount = root.optInt("loopCount", NonInteractiveLoopConfig.DEFAULT_LOOP_COUNT),
                    targetDurationMs = root.optLong("targetDurationMs", NonInteractiveLoopConfig.DEFAULT_TARGET_DURATION_MS),
                    fadeOutMs = root.optLong("fadeOutMs", NonInteractiveLoopConfig.DEFAULT_FADEOUT_MS),
                ).normalized(),
                minimizeToTray = root.optBoolean("minimizeToTray", true),
                freeRoamFullLibrary = root.optBoolean("freeRoamFullLibrary", false),
                inspectorOpen = root.optBoolean("inspectorOpen", true),
                windowWidthDp = root.optInt("windowWidthDp", 1280).coerceIn(960, 3840),
                windowHeightDp = root.optInt("windowHeightDp", 800).coerceIn(640, 2160),
                lastExternalPackDir = root.optString("lastExternalPackDir", ""),
            )
        }.getOrDefault(DesktopSettings())
    }

    fun saveSettings(settings: DesktopSettings) {
        runCatching {
            val json = JSONObject()
                .put("languageTag", settings.languageTag)
                .put("themeAccentId", settings.themeAccentId)
                .put("preferredOutputDeviceId", settings.preferredOutputDeviceId)
                .put("masterVolume", settings.masterVolume.toDouble())
                .put("outputTrimGainDb", settings.outputTrimGainDb)
                .put("outputTrimCeilingDb", settings.outputTrimCeilingDb)
                .put("eqEnabled", settings.dspConfig.eqEnabled)
                .put("eqPreset", settings.dspConfig.preset.name)
                .put("eqBandsDb", JSONArray(settings.dspConfig.bandsDb.map { it.toDouble() }))
                .put("bassBoostPercent", settings.dspConfig.bassBoostPercent)
                .put("loudnessDb", settings.dspConfig.loudnessDb.toDouble())
                .put("playbackSpeed", settings.rateConfig.speed.toDouble())
                .put("playbackPitch", settings.rateConfig.pitchSemitones.toDouble())
                .put("preservePitch", settings.rateConfig.preservePitch)
                .put("segmentSwitchFadeOutMs", settings.segmentSwitchFadeOutMs)
                .put("perfectBeatEnabled", settings.perfectBeatEnabled)
                .put("liveVisualizerEnabled", settings.liveVisualizerEnabled)
                .put("loopMode", settings.loopPolicy.mode.name)
                .put("loopCount", settings.loopPolicy.loopCount)
                .put("targetDurationMs", settings.loopPolicy.targetDurationMs)
                .put("fadeOutMs", settings.loopPolicy.fadeOutMs)
                .put("minimizeToTray", settings.minimizeToTray)
                .put("freeRoamFullLibrary", settings.freeRoamFullLibrary)
                .put("inspectorOpen", settings.inspectorOpen)
                .put("windowWidthDp", settings.windowWidthDp)
                .put("windowHeightDp", settings.windowHeightDp)
                .put("lastExternalPackDir", settings.lastExternalPackDir)
            val tmp = File(rootDir, "desktop-settings.json.tmp")
            tmp.writeText(json.toString(2), Charsets.UTF_8)
            if (settingsFile.exists()) settingsFile.delete()
            tmp.renameTo(settingsFile)
        }
    }

    companion object {
        const val APP_VERSION = "Beta 0.1.6"

        fun resolveDefaultDataDir(): File {
            // 0. Explicit override via JVM property (isolated testing / portable automation)
            System.getProperty("jukekart.dataDir")?.trim()?.takeIf { it.isNotEmpty() }?.let { custom ->
                return File(custom).apply { mkdirs() }
            }

            // 1. Portable mode check: `portable.flag` beside executable or CWD
            val cwd = File(System.getProperty("user.dir", "."))
            if (File(cwd, "portable.flag").isFile) {
                return File(cwd, "data").apply { mkdirs() }
            }
            val resDir = System.getProperty("compose.application.resources.dir")?.takeIf { it.isNotBlank() }?.let(::File)
            if (resDir != null) {
                val appBase = resDir.parentFile?.parentFile
                if (appBase != null && File(appBase, "portable.flag").isFile) {
                    return File(appBase, "data").apply { mkdirs() }
                }
            }

            // 2. Standard per-OS user data directory
            val os = System.getProperty("os.name", "").lowercase(Locale.ROOT)
            val home = File(System.getProperty("user.home", "."))
            return when {
                os.contains("win") -> {
                    val appData = System.getenv("APPDATA")?.takeIf { it.isNotBlank() }?.let(::File)
                        ?: File(home, "AppData/Roaming")
                    File(appData, "JukeKart")
                }
                os.contains("mac") || os.contains("darwin") -> {
                    File(home, "Library/Application Support/JukeKart")
                }
                else -> {
                    val xdg = System.getenv("XDG_CONFIG_HOME")?.takeIf { it.isNotBlank() }?.let(::File)
                        ?: File(home, ".config")
                    File(xdg, "JukeKart")
                }
            }
        }
    }
}
