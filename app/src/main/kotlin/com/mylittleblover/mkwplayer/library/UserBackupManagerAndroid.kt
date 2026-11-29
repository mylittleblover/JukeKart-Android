package com.mylittleblover.mkwplayer.library

import android.content.Context
import com.mylittleblover.mkwplayer.audio.AudioEffectSettings
import com.mylittleblover.mkwplayer.audio.OutputTrim
import com.mylittleblover.mkwplayer.audio.OutputTrimSettings
import com.mylittleblover.mkwplayer.audio.PlaybackBehaviorConfig
import com.mylittleblover.mkwplayer.audio.PlaybackBehaviorSettings
import com.mylittleblover.mkwplayer.routes.CustomRouteStore
import java.io.File

internal fun UserBackupManager.exportAllFromContext(context: Context, appVersion: String): Result<String> =
    runCatching {
        val dir = context.applicationContext.filesDir
        val playlists = PlaylistStore(File(dir, "user-playlists.json")).read().getOrDefault(emptyList())
        val favorites = FavoriteStore(File(dir, "user-favorites.json")).read().getOrDefault(emptySet())
        val presets = CoursePresetStore(File(dir, "course-presets.json")).read().getOrDefault(emptyList())
        val routes = CustomRouteStore(File(dir, "routes/custom_routes.json")).read().getOrDefault(emptyList())
        val recent = RecentCourseStore(File(dir, "recent-courses.json")).read().getOrDefault(emptyList())
        val playStats = PlayStatsRepository.readSnapshot(context)
        val markers = TrackMarkerStore.inFilesDir(dir).allMarkers()
        val trim = OutputTrimSettings.current(context)
        val behavior: PlaybackBehaviorConfig = PlaybackBehaviorSettings.current(context)
        val dsp = AudioEffectSettings.currentDsp(context)
        val rate = AudioEffectSettings.currentRate(context)
        exportToJson(
            playlists = playlists,
            favorites = favorites,
            presets = presets,
            customRoutes = routes,
            recentCourses = recent,
            playStats = playStats,
            preferences = BackupPreferencesSnapshot(
                outputTrimGainDb = trim.gainDb,
                outputTrimCeilingDb = trim.ceilingDb,
                segmentSwitchFadeOutMs = behavior.segmentSwitchFadeOutMs,
                perfectBeatEnabled = behavior.perfectBeatEnabled,
                liveVisualizerEnabled = behavior.liveVisualizerEnabled,
                dspConfig = dsp,
                rateConfig = rate,
            ),
            appVersion = appVersion,
            markers = markers,
        )
    }

internal fun UserBackupManager.applyBackupToContext(
    context: Context,
    payload: UserBackupPayload,
    mode: BackupRestoreMode,
): Result<BackupRestoreSummary> = runCatching {
    val dir = context.applicationContext.filesDir
    val playlistStore = PlaylistStore(File(dir, "user-playlists.json"))
    val favoriteStore = FavoriteStore(File(dir, "user-favorites.json"))
    val presetStore = CoursePresetStore(File(dir, "course-presets.json"))
    val routeStore = CustomRouteStore(File(dir, "routes/custom_routes.json"))
    val recentStore = RecentCourseStore(File(dir, "recent-courses.json"))
    val markerStore = TrackMarkerStore.inFilesDir(dir)

    val playlists = when (mode) {
        BackupRestoreMode.REPLACE -> playlistStore.replaceAll(payload.playlists)
        BackupRestoreMode.MERGE -> playlistStore.mergeAll(payload.playlists)
    }.getOrThrow()
    val favorites = when (mode) {
        BackupRestoreMode.REPLACE -> favoriteStore.replaceAll(payload.favorites)
        BackupRestoreMode.MERGE -> favoriteStore.mergeAll(payload.favorites)
    }.getOrThrow()
    val presets = when (mode) {
        BackupRestoreMode.REPLACE -> presetStore.replaceAll(payload.presets)
        BackupRestoreMode.MERGE -> presetStore.mergeAll(payload.presets)
    }.getOrThrow()
    val routes = when (mode) {
        BackupRestoreMode.REPLACE -> routeStore.replaceAll(payload.customRoutes)
        BackupRestoreMode.MERGE -> routeStore.mergeAll(payload.customRoutes)
    }.getOrThrow()
    val recent = when (mode) {
        BackupRestoreMode.REPLACE -> recentStore.replaceAll(payload.recentCourses)
        BackupRestoreMode.MERGE -> recentStore.mergeAll(payload.recentCourses)
    }.getOrThrow()
    val statMap = payload.playStats.associateBy { it.trackId }
    val stats = when (mode) {
        BackupRestoreMode.REPLACE -> PlayStatsRepository.replaceAll(context, statMap)
        BackupRestoreMode.MERGE -> PlayStatsRepository.merge(context, statMap)
    }.getOrThrow()
    val markers = when (mode) {
        BackupRestoreMode.REPLACE -> markerStore.replaceAll(payload.markers)
        BackupRestoreMode.MERGE -> markerStore.mergeAll(payload.markers)
    }

    if (mode == BackupRestoreMode.REPLACE) {
        OutputTrimSettings.select(
            context,
            OutputTrim.of(payload.preferences.outputTrimGainDb, payload.preferences.outputTrimCeilingDb),
        )
        PlaybackBehaviorSettings.setSegmentSwitchFadeOutMs(context, payload.preferences.segmentSwitchFadeOutMs)
        PlaybackBehaviorSettings.setPerfectBeatEnabled(context, payload.preferences.perfectBeatEnabled)
        PlaybackBehaviorSettings.setLiveVisualizerEnabled(context, payload.preferences.liveVisualizerEnabled)
        AudioEffectSettings.saveDsp(context, payload.preferences.dspConfig)
        AudioEffectSettings.saveRate(context, payload.preferences.rateConfig)
    }

    BackupRestoreSummary(
        playlistsCount = playlists.size,
        favoritesCount = favorites.size,
        presetsCount = presets.size,
        routesCount = routes.size,
        recentCount = recent.size,
        statsCount = stats.size,
        markersCount = markers.size,
    )
}
