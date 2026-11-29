package com.mylittleblover.mkwplayer.desktop.player

import com.mylittleblover.mkwplayer.audio.AudioEngine
import com.mylittleblover.mkwplayer.audio.BwavHeader
import com.mylittleblover.mkwplayer.audio.BwavWaveformExtractor
import com.mylittleblover.mkwplayer.audio.EngineSnapshot
import com.mylittleblover.mkwplayer.audio.FlowAudioRenderer
import com.mylittleblover.mkwplayer.audio.MasterDspStateConfig
import com.mylittleblover.mkwplayer.audio.NonInteractiveLoopConfig
import com.mylittleblover.mkwplayer.audio.NonInteractiveLoopPolicy
import com.mylittleblover.mkwplayer.audio.OutputTrim
import com.mylittleblover.mkwplayer.audio.PlaybackRateConfig
import com.mylittleblover.mkwplayer.desktop.art.DesktopArtworkCache
import com.mylittleblover.mkwplayer.desktop.audio.DesktopAudioOutput
import com.mylittleblover.mkwplayer.desktop.i18n.DesktopStrings
import com.mylittleblover.mkwplayer.desktop.os.DesktopOsBridge
import com.mylittleblover.mkwplayer.desktop.storage.DesktopSettings
import com.mylittleblover.mkwplayer.desktop.storage.DesktopStorage
import com.mylittleblover.mkwplayer.desktop.ui.kit.DesktopStaffCreditsTheme
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSliderSpecialStyle
import com.mylittleblover.mkwplayer.desktop.ui.kit.formatMillisMmSs
import com.mylittleblover.mkwplayer.desktop.ui.kit.suiteVariantLabel
import com.mylittleblover.mkwplayer.graph.MusicGraphBuilder
import com.mylittleblover.mkwplayer.interactive.CourseFlowRecipeBuilder
import com.mylittleblover.mkwplayer.interactive.CourseMedleyCatalog
import com.mylittleblover.mkwplayer.interactive.CourseMedleyChainCompiler
import com.mylittleblover.mkwplayer.interactive.CourseMedleyCompiler
import com.mylittleblover.mkwplayer.interactive.ExtraInteractiveCompilers
import com.mylittleblover.mkwplayer.interactive.ExtraMedleyCatalog
import com.mylittleblover.mkwplayer.interactive.FinalLapFanfareCompiler
import com.mylittleblover.mkwplayer.interactive.InteractiveAudioIdentities
import com.mylittleblover.mkwplayer.interactive.InteractivePlaybackPlan
import com.mylittleblover.mkwplayer.interactive.MinfCatalog
import com.mylittleblover.mkwplayer.interactive.NativeInteractiveDriver
import com.mylittleblover.mkwplayer.interactive.PackInteractiveSources
import com.mylittleblover.mkwplayer.interactive.RainbowInteractiveCompiler
import com.mylittleblover.mkwplayer.interactive.SpeakerOverlayCompiler
import com.mylittleblover.mkwplayer.jukebox.FreeRoamJukeboxCatalog
import com.mylittleblover.mkwplayer.jukebox.FreeRoamJukeboxEngine
import com.mylittleblover.mkwplayer.library.BackupRestoreMode
import com.mylittleblover.mkwplayer.library.BackupRestoreSummary
import com.mylittleblover.mkwplayer.library.BrowseCatalog
import com.mylittleblover.mkwplayer.library.CoursePreset
import com.mylittleblover.mkwplayer.library.DailyRecommendations
import com.mylittleblover.mkwplayer.library.MapAnchors
import com.mylittleblover.mkwplayer.library.PlaylistConstants
import com.mylittleblover.mkwplayer.library.PlaylistEntryConfig
import com.mylittleblover.mkwplayer.library.PlaylistItemRef
import com.mylittleblover.mkwplayer.library.PresetRefs
import com.mylittleblover.mkwplayer.library.RecommendationCandidate
import com.mylittleblover.mkwplayer.library.RecommendationKind
import com.mylittleblover.mkwplayer.library.StageConnections
import com.mylittleblover.mkwplayer.library.TrackMarker
import com.mylittleblover.mkwplayer.library.TrackMarkerColors
import com.mylittleblover.mkwplayer.library.TrackPlayStat
import com.mylittleblover.mkwplayer.library.UserBackupManager
import com.mylittleblover.mkwplayer.library.UserPlaylist
import com.mylittleblover.mkwplayer.pack.PackManifest
import com.mylittleblover.mkwplayer.pack.PackPlayback
import com.mylittleblover.mkwplayer.pack.StreamingPackInstaller
import com.mylittleblover.mkwplayer.player.InteractiveTimedAction
import com.mylittleblover.mkwplayer.player.InteractiveTimerState
import com.mylittleblover.mkwplayer.player.LinearHandoverPlanner
import com.mylittleblover.mkwplayer.player.LinearQueue
import com.mylittleblover.mkwplayer.player.LinearSessionStore
import com.mylittleblover.mkwplayer.player.PlaybackSession
import com.mylittleblover.mkwplayer.player.PlaybackTimers
import com.mylittleblover.mkwplayer.player.SleepTimerMode
import com.mylittleblover.mkwplayer.player.SleepTimerState
import com.mylittleblover.mkwplayer.routes.CustomRoute
import com.mylittleblover.mkwplayer.routes.CustomRouteEdgeConfig
import com.mylittleblover.mkwplayer.routes.CustomRouteStop
import com.mylittleblover.mkwplayer.routes.LocalizedNames
import com.mylittleblover.mkwplayer.routes.OfficialRoute
import com.mylittleblover.mkwplayer.routes.OfficialRouteCatalog
import com.mylittleblover.mkwplayer.routes.OfficialRouteKind
import com.mylittleblover.mkwplayer.routes.RoadJukeboxCatalog
import com.mylittleblover.mkwplayer.ui.home.ExtraMusicCatalog
import com.mylittleblover.mkwplayer.ui.home.JukeboxCatalog
import com.mylittleblover.mkwplayer.ui.settings.DevOptionsTapTracker
import com.mylittleblover.mkwplayer.ui.settings.UpdateCheckResult
import com.mylittleblover.mkwplayer.ui.settings.UpdateChecker
import com.mylittleblover.mkwplayer.unlock.ListeningProgress
import com.mylittleblover.mkwplayer.unlock.SpecialCupRules
import com.mylittleblover.mkwplayer.unlock.SpecialCupUnlock
import com.mylittleblover.mkwplayer.unlock.StaffCreditsTrigger
import com.mylittleblover.mkwplayer.unlock.StaffCreditsUnlock
import com.mylittleblover.mkwplayer.unlock.UnlockTestMode
import com.mylittleblover.player2.platform.audio.DesktopNativeBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

/** Exact 1:1 Android Beta 0.1.6 top-level navigation destinations + Settings. */
enum class DesktopNavTab {
    HOME,
    MEDIA,
    WORLD_MAP,
    PLAYLISTS,
    SETTINGS,
}

/** Right inspector tabs (Timing Diagnostics removed to match Android Beta 0.1.6). */
enum class DesktopInspectorTab {
    QUEUE,
    STAGE_PAD,
    MARKERS,
}

data class DesktopUnlockUi(
    val completedCount: Int = 0,
    val eligibleCount: Int = 27,
    val remainingStages: List<String> = emptyList(),
    val stageSeconds: Map<String, Int> = emptyMap(),
    val ceremonyReady: Boolean = false,
    val shouldShowPersistentBanner: Boolean = false,
    val congratulationOwed: Boolean = false,
    val ceremonyPlaying: Boolean = false,
    val specialUnlocked: Boolean = false,
)

data class DesktopCourseItem(
    val code: String,
    val cupId: String,
    val hasPackAudio: Boolean,
    val primaryTrackKey: String?,
    val medleys: List<CourseMedleyCatalog.Medley>,
    val isSpecialCup: Boolean,
)

data class DesktopDailyRecItem(
    val id: String,
    val kind: RecommendationKind,
    val title: String,
    val subtitle: String,
    val courseCode: String?,
    val jukeboxTrack: JukeboxCatalog.TrackItem?,
    val artworkCandidates: List<String>,
)

/**
 * Full engine-faithful interactive performance state matching Android `PlayerViewModel.FlowUi` 1:1.
 */
data class DesktopInteractiveUi(
    val targetId: String,
    val courseCode: String?,
    val title: String,
    val plan: InteractivePlaybackPlan,
    val performing: Boolean,
    val finished: Boolean,
    val currentSegment: Int,
    val stageKey: String,
    val pendingSegment: Int?,
    val pendingStageKey: String?,
    val pendingSyncPoint: MusicGraphBuilder.SyncPoint?,
    val pendingSourceCue: String?,
    val pendingCountdownFrames: Long?,
    val canAdvance: Boolean,
    val canFast: Boolean,
    val canEnd: Boolean,
    val canCancelPending: Boolean,
    val canFadeStop: Boolean,
    val isFast: Boolean,
    val isBattleTrack: Boolean,
    val hasSpeakerOverlay: Boolean,
    val speakerEnabled: Boolean,
    val isRainbowMelodyOverlay: Boolean,
    val versionNumbers: List<Int>,
    val currentVersion: Int?,
    val availableVersions: Set<Int>,
    val regionNumbers: List<Int>,
    val currentRegion: Int?,
    val availableRegions: Set<Int>,
    val reachableOutros: List<Int>,
    val initialEntryChoices: Map<Int, String>,
    val selectedEntrySegment: Int,
    val availableStageKeys: List<String>,
    val sourceFrame: Long?,
    val sourceFrames: Long?,
    val loopStart: Long?,
    val loopEnd: Long?,
    val voiceCount: Int,
    val transportRate: Int,
    val fading: Boolean,
    val fadeRemainingFrames: Long?,
    val observation: NativeInteractiveDriver.Observation?,
)

data class DesktopPackImportUi(
    val busy: Boolean = false,
    val fileName: String = "",
    val fraction: Float = 0f,
    val detail: String = "",
    val error: String? = null,
    val successMessage: String? = null,
)

data class DesktopExportUi(
    val busy: Boolean = false,
    val fraction: Float = 0f,
    val outputFile: File? = null,
    val error: String? = null,
)

data class DesktopNowPlayingUi(
    val active: Boolean = false,
    val playing: Boolean = false,
    val paused: Boolean = false,
    val loading: Boolean = false,
    val isInteractive: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val trackKey: String? = null,
    val assetSha256: String? = null,
    val courseCode: String? = null,
    val artworkCandidates: List<String> = emptyList(),
    val positionFrames: Long = 0L,
    val totalFrames: Long = 0L,
    val sampleRate: Int = 48_000,
    val specialStyle: MkwSliderSpecialStyle? = null,
    val specialChapterLabel: String? = null,
    val error: String? = null,
) {
    val positionMs: Long get() = EngineSnapshot.framesToMillis(positionFrames, sampleRate)
    val durationMs: Long get() = EngineSnapshot.framesToMillis(totalFrames, sampleRate)
    val fraction: Float get() = if (totalFrames > 0L) (positionFrames.toFloat() / totalFrames.toFloat()).coerceIn(0f, 1f) else 0f
}

/**
 * Process-wide Desktop playback, catalog, interactive performance engine, pack manager,
 * route builder, flow editor, unlock/ceremony, and OS integration controller powered directly
 * by `:core` & `mkw_native` with 100% Android `Beta 0.1.6` engine parity.
 */
class DesktopPlayerController(
    val storage: DesktopStorage = DesktopStorage(),
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // ---- Bundled static game catalogs from ../app/src/main/assets ----
    val minfCatalog: MinfCatalog? = readAssetText("interactive_minf.json")?.let { runCatching { MinfCatalog.parse(it) }.getOrNull() }
    val audioIdentities: InteractiveAudioIdentities? = readAssetText("interactive_audio_identities.json")?.let {
        runCatching { InteractiveAudioIdentities.parse(it) }.getOrNull()
    }
    val courseMedleyCatalog: CourseMedleyCatalog.Catalog? = readAssetText("course_medley_catalog.json")?.let {
        runCatching { CourseMedleyCatalog.parse(it) }.getOrNull()
    }
    val extraMedleyCatalog: ExtraMedleyCatalog.Catalog? = readAssetText("extra_medley_catalog.json")?.let {
        runCatching { ExtraMedleyCatalog.parse(it) }.getOrNull()
    }
    val extraMusicCatalog: ExtraMusicCatalog.Catalog = ExtraMusicCatalog.loadCached {
        readAssetText("extra_music_catalog.json") ?: "{}"
    }
    val stageConnections: StageConnections.Catalog? = readAssetText("stage_connections.json")?.let {
        StageConnections.parse(it)
    }
    val mapAnchors: MapAnchors.Catalog? = readAssetText("map_anchors.json")?.let {
        MapAnchors.parse(it)
    }
    val localizedNames: LocalizedNames? = readAssetText("localized_names.json")?.let {
        LocalizedNames.parse(it)
    }
    val officialRoutes: OfficialRouteCatalog? = readAssetText("official_routes.json")?.let { text ->
        val codes = mapAnchors?.stages?.map { it.code }?.toSet().orEmpty()
        OfficialRouteCatalog.parse(text, codes)
    }
    val browseCatalog: BrowseCatalog? = if (officialRoutes != null && localizedNames != null && mapAnchors != null) {
        BrowseCatalog.create(officialRoutes, localizedNames, mapAnchors)
    } else null
    val jukeboxMetadata: JukeboxCatalog.Metadata? = readAssetText("jukebox_catalog.json")?.let {
        JukeboxCatalog.parseMetadata(it)
    }
    val freeRoamData: FreeRoamJukeboxCatalog.Data? = readAssetText("jukebox_playlists.json")?.let {
        FreeRoamJukeboxCatalog.parse(it)
    }
    val freeRoamEngine: FreeRoamJukeboxEngine? = freeRoamData?.let { FreeRoamJukeboxEngine(it) }
    val routeMusicCatalog: RoadJukeboxCatalog.RouteMusicCatalog? = readAssetText("route_music_catalog.json")?.let {
        RoadJukeboxCatalog.RouteMusicCatalog.parse(it)
    }
    val roadPool: RoadJukeboxCatalog.CandidatePool? = readAssetText("route_music_catalog.json")?.let {
        RoadJukeboxCatalog.CandidatePool.parse(it)
    }

    // ---- Native PlaybackSession & Linear Queue ----
    val session = PlaybackSession(
        createEngine = { AudioEngine.create() },
        openOutput = { engineHandle, sampleRate -> DesktopAudioOutput.open(engineHandle, sampleRate) },
    )
    private val queue = LinearQueue()
    private val flowRenderer = FlowAudioRenderer(createEngine = { AudioEngine.create() })

    // ---- Authentic Interactive Engine State (Mirrors Android PlayerViewModel 1:1) ----
    @Volatile private var activeDriver: NativeInteractiveDriver? = null
    @Volatile private var activeInteractivePlan: InteractivePlaybackPlan? = null
    @Volatile private var activeInteractiveBytes: Map<String, ByteArray> = emptyMap()
    @Volatile private var activeInteractiveTargetId: String? = null
    @Volatile private var activeInteractiveCourseCode: String? = null
    @Volatile private var activeInteractiveTitle: String = ""
    @Volatile private var activeInteractiveIsBattle: Boolean = false
    @Volatile private var activeInteractiveIsRainbowMelody: Boolean = false
    @Volatile private var activeInteractiveTotalFrames: Long = 0L
    @Volatile private var speakerEnabled: Boolean = false
    private val interactiveRequestGen = AtomicLong(0L)

    @Volatile private var indexedPlan: InteractivePlaybackPlan? = null
    @Volatile private var indexedSegments: Map<Int, MusicGraphBuilder.Segment> = emptyMap()
    @Volatile private var indexedTransitions: Map<Long, MusicGraphBuilder.Transition> = emptyMap()

    @Volatile private var cachedFinalLapFanfare: ByteArray? = null
    @Volatile private var activeTrackKey: String? = null
    @Volatile private var activeTrackSha: String? = null
    @Volatile private var activeCourseCode: String? = null
    @Volatile private var activeArtworkCandidates: List<String> = emptyList()
    @Volatile private var activeSubtitle: String = ""
    @Volatile private var preMuteVolume: Float = 0.85f
    private var importCancelFlag = AtomicBoolean(false)
    private var lastSmtcSignature = ""
    private var lastSmtcPlaying = false
    private var lastSmtcPaused = false
    private val devTapTracker = DevOptionsTapTracker()

    // ---- Reactive UI StateFlows ----
    private val _settings = MutableStateFlow(storage.loadSettings())
    val settings: StateFlow<DesktopSettings> = _settings.asStateFlow()

    private val _strings = MutableStateFlow(DesktopStrings.load(_settings.value.languageTag))
    val strings: StateFlow<DesktopStrings> = _strings.asStateFlow()

    private val _reducedMotion = MutableStateFlow(false)
    val reducedMotion: StateFlow<Boolean> = _reducedMotion.asStateFlow()

    private val _nativeReady = MutableStateFlow(false)
    val nativeReady: StateFlow<Boolean> = _nativeReady.asStateFlow()

    private val _outputDevices = MutableStateFlow<List<DesktopNativeBridge.OutputDevice>>(emptyList())
    val outputDevices: StateFlow<List<DesktopNativeBridge.OutputDevice>> = _outputDevices.asStateFlow()

    private val _activePackDir = MutableStateFlow<File?>(null)
    val activePackDir: StateFlow<File?> = _activePackDir.asStateFlow()

    private val _activeManifest = MutableStateFlow<PackManifest?>(null)
    val activeManifest: StateFlow<PackManifest?> = _activeManifest.asStateFlow()

    private val _courses = MutableStateFlow<List<DesktopCourseItem>>(emptyList())
    val courses: StateFlow<List<DesktopCourseItem>> = _courses.asStateFlow()

    private val _jukeboxCatalog = MutableStateFlow<JukeboxCatalog.Catalog>(JukeboxCatalog.buildCatalog(emptyList()))
    val jukeboxCatalog: StateFlow<JukeboxCatalog.Catalog> = _jukeboxCatalog.asStateFlow()

    private val _dailyRecommendations = MutableStateFlow<List<DesktopDailyRecItem>>(emptyList())
    val dailyRecommendations: StateFlow<List<DesktopDailyRecItem>> = _dailyRecommendations.asStateFlow()

    private val _nowPlaying = MutableStateFlow(DesktopNowPlayingUi())
    val nowPlaying: StateFlow<DesktopNowPlayingUi> = _nowPlaying.asStateFlow()

    private val _queueSnapshot = MutableStateFlow(queue.snapshot())
    val queueSnapshot: StateFlow<LinearQueue.Snapshot> = _queueSnapshot.asStateFlow()

    private val _interactiveUi = MutableStateFlow<DesktopInteractiveUi?>(null)
    val interactiveUi: StateFlow<DesktopInteractiveUi?> = _interactiveUi.asStateFlow()

    private val _interactiveLoading = MutableStateFlow(false)
    val interactiveLoading: StateFlow<Boolean> = _interactiveLoading.asStateFlow()

    private val _spectrumBars = MutableStateFlow(FloatArray(24))
    val spectrumBars: StateFlow<FloatArray> = _spectrumBars.asStateFlow()

    private val _abLoopStartFrame = MutableStateFlow<Long?>(null)
    val abLoopStartFrame: StateFlow<Long?> = _abLoopStartFrame.asStateFlow()

    private val _abLoopEndFrame = MutableStateFlow<Long?>(null)
    val abLoopEndFrame: StateFlow<Long?> = _abLoopEndFrame.asStateFlow()

    val sleepTimer: StateFlow<SleepTimerState> = PlaybackTimers.sleepState
    val interactiveTimer: StateFlow<InteractiveTimerState> = PlaybackTimers.interactiveState

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _playlists = MutableStateFlow<List<UserPlaylist>>(emptyList())
    val playlists: StateFlow<List<UserPlaylist>> = _playlists.asStateFlow()

    private val _recentCourses = MutableStateFlow<List<String>>(emptyList())
    val recentCourses: StateFlow<List<String>> = _recentCourses.asStateFlow()

    private val _playStats = MutableStateFlow<Map<String, TrackPlayStat>>(emptyMap())
    val playStats: StateFlow<Map<String, TrackPlayStat>> = _playStats.asStateFlow()

    private val _markers = MutableStateFlow<List<TrackMarker>>(emptyList())
    val markers: StateFlow<List<TrackMarker>> = _markers.asStateFlow()

    private val _customRoutes = MutableStateFlow<List<CustomRoute>>(emptyList())
    val customRoutes: StateFlow<List<CustomRoute>> = _customRoutes.asStateFlow()

    private val _coursePresets = MutableStateFlow<List<CoursePreset>>(emptyList())
    val coursePresets: StateFlow<List<CoursePreset>> = _coursePresets.asStateFlow()

    private val _unlockState = MutableStateFlow(SpecialCupUnlock.UnlockState.initial())
    val unlockState: StateFlow<SpecialCupUnlock.UnlockState> = _unlockState.asStateFlow()

    private val _unlockUi = MutableStateFlow(DesktopUnlockUi())
    val unlockUi: StateFlow<DesktopUnlockUi> = _unlockUi.asStateFlow()

    private val _staffCreditsUnlocked = MutableStateFlow(false)
    val staffCreditsUnlocked: StateFlow<Boolean> = _staffCreditsUnlocked.asStateFlow()

    private val _staffCreditsCount = MutableStateFlow(0)
    val staffCreditsCount: StateFlow<Int> = _staffCreditsCount.asStateFlow()

    private val _debugUnlockBannerVisible = MutableStateFlow(false)
    val debugUnlockBannerVisible: StateFlow<Boolean> = _debugUnlockBannerVisible.asStateFlow()

    private val _unlockTestMode = MutableStateFlow(UnlockTestMode.NORMAL)
    val unlockTestMode: StateFlow<UnlockTestMode> = _unlockTestMode.asStateFlow()

    private val _devOptionsUnlocked = MutableStateFlow(false)
    val devOptionsUnlocked: StateFlow<Boolean> = _devOptionsUnlocked.asStateFlow()

    private val _ceremonyVisible = MutableStateFlow(false)
    val ceremonyVisible: StateFlow<Boolean> = _ceremonyVisible.asStateFlow()

    private val _ceremonyPreviewOnly = MutableStateFlow(false)
    val ceremonyPreviewOnly: StateFlow<Boolean> = _ceremonyPreviewOnly.asStateFlow()

    private val _packImport = MutableStateFlow(DesktopPackImportUi())
    val packImport: StateFlow<DesktopPackImportUi> = _packImport.asStateFlow()

    private val _exportUi = MutableStateFlow(DesktopExportUi())
    val exportUi: StateFlow<DesktopExportUi> = _exportUi.asStateFlow()

    private val _updateResult = MutableStateFlow<UpdateCheckResult?>(null)
    val updateResult: StateFlow<UpdateCheckResult?> = _updateResult.asStateFlow()

    private val _checkingUpdate = MutableStateFlow(false)
    val checkingUpdate: StateFlow<Boolean> = _checkingUpdate.asStateFlow()

    private val _selectedConsoleCourse = MutableStateFlow("FirstCircuit")
    val selectedConsoleCourse: StateFlow<String> = _selectedConsoleCourse.asStateFlow()

    private val _freeRoamMode = MutableStateFlow(FreeRoamJukeboxCatalog.FreeRoamMode.AUTO_CLOCK)
    val freeRoamMode: StateFlow<FreeRoamJukeboxCatalog.FreeRoamMode> = _freeRoamMode.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _continueListening = MutableStateFlow<LinearSessionStore.Snapshot?>(null)
    val continueListening: StateFlow<LinearSessionStore.Snapshot?> = _continueListening.asStateFlow()

    @Volatile private var lastLinearSessionSaveMs: Long = 0L

    private var unlockEngine: SpecialCupUnlock? = null
    private var listeningBridge: ListeningProgress? = null
    private var lastUnlockSeekSeq: Long = -1L
    private var lastUnlockWallMs: Long = 0L
    private var lastUnlockSaveMs: Long = 0L

    private var staffCreditsUnlock: StaffCreditsUnlock = StaffCreditsUnlock()
    private var extraCourseListener: ListeningProgress = ListeningProgress(SpecialCupUnlock(EXTRA_MAIN_COURSES))
    private var extraLastSeekSeq: Long = -1L
    private var extraLastWallMs: Long = 0L

    private var pollJob: Job? = null

    private data class PreparedNextEntry(
        val entryKey: String,
        val chainKeys: List<String>,
        val singleLoop: Boolean,
        val loopConfig: NonInteractiveLoopConfig,
        val prepared: PlaybackSession.Prepared,
        val totalFrames: Long,
        val baseFrames: Long,
        val sampleRate: Int,
        val hasLoopPoints: Boolean = false,
        val loopStart: Long = -1L,
        val loopEnd: Long = -1L,
        val chainWindows: List<CourseMedleyChainCompiler.SegmentWindow> = emptyList(),
    )

    @Volatile
    private var activeChainWindows: List<CourseMedleyChainCompiler.SegmentWindow> = emptyList()

    @Volatile
    private var activeChainIndex: Int = 0

    @Volatile
    private var activeBaseFrames: Long = 0L

    @Volatile
    private var activeHasLoopPoints: Boolean = false

    @Volatile
    private var activeLoopStart: Long = -1L

    @Volatile
    private var activeLoopEnd: Long = -1L

    @Volatile
    private var linearInterTrackGapMs: Long = 0L

    @Volatile
    private var dynamicNextSupplier: (() -> LinearQueue.Entry?)? = null

    @Volatile
    private var dynamicTargetBuffer: Int = 12

    @Volatile
    private var isFreeRoamRadioSession: Boolean = false

    private val preloadGen = AtomicLong(0L)
    private var preloadJob: Job? = null
    private var gapJob: Job? = null
    private var pureFreeRoamDurationJob: Job? = null
    private val seekEpoch = AtomicLong(0L)
    private var seekJob: Job? = null

    @Volatile
    private var pendingSeekLocalFrame: Long? = null

    @Volatile
    private var preparedNext: PreparedNextEntry? = null

    val isSpecialCupEffectivelyUnlocked: Boolean
        get() = when (_unlockTestMode.value) {
            UnlockTestMode.FORCE_UNLOCKED -> true
            UnlockTestMode.FORCE_LOCKED -> false
            UnlockTestMode.NORMAL -> _unlockState.value.specialUnlocked
        }

    val isStaffCreditsEffectivelyUnlocked: Boolean
        get() = when (_unlockTestMode.value) {
            UnlockTestMode.FORCE_UNLOCKED -> true
            UnlockTestMode.FORCE_LOCKED -> false
            UnlockTestMode.NORMAL -> _staffCreditsUnlocked.value
        }

    fun isExtraTrackVisible(id: String): Boolean =
        ExtraMusicCatalog.isVisible(id, isSpecialCupEffectivelyUnlocked, isStaffCreditsEffectivelyUnlocked)

    init {
        initializePlatform()
    }

    private fun initializePlatform() {
        val loaded = DesktopNativeBridge.ensureLoaded()
        _nativeReady.value = loaded
        if (loaded) {
            _reducedMotion.value = DesktopNativeBridge.queryReducedMotion()
            val s = _settings.value
            DesktopNativeBridge.setMasterVolume(s.masterVolume)
            if (s.preferredOutputDeviceId.isNotBlank()) {
                DesktopNativeBridge.setPreferredOutputDevice(s.preferredOutputDeviceId)
            }
            refreshOutputDevices()
            applyAudioSettingsToSession(s)
        }

        // Hook global Sleep Timer and Interactive Scheduled Timer callbacks
        PlaybackTimers.onSleepExpired = {
            if (!session.uninterruptible && session.state.value.active) {
                if (!_nowPlaying.value.isInteractive) {
                    stopPlayback()
                } else if (_interactiveUi.value?.canFadeStop == true) {
                    fadeStopPerformance(3)
                } else {
                    stopPlayback()
                }
            }
        }
        PlaybackTimers.onInteractiveActionTriggered = { action ->
            executeInteractiveTimedAction(action)
        }

        scope.launch {
            reloadUserStores()
            reloadInstalledPack()
        }

        session.onLinearCompleted = {
            handleNaturalTrackEnd()
        }
        session.onLinearSegmentAdvanced = { segId, _ ->
            handleChainSegmentAdvanced(segId)
        }
        session.onLinearSeek = { frame ->
            seekLinearLocalFrame(frame)
        }
        session.onSkipNext = {
            skipNext()
            true
        }
        session.onSkipPrevious = {
            skipPrevious()
            true
        }
        session.canSkipQueue = {
            queue.snapshot().hasQueue || queue.snapshot().current != null
        }

        startPollingLoop()
    }

    private fun startPollingLoop() {
        pollJob?.cancel()
        pollJob = scope.launch {
            var tick = 0
            val spectrumScratch = FloatArray(24)
            while (isActive) {
                delay(45L)
                pollPlaybackTick(++tick, spectrumScratch)
                pollSmtcCommands()
            }
        }
    }

    private fun pollPlaybackTick(tick: Int, spectrumScratch: FloatArray) {
        val st = session.poll()
        PlaybackTimers.tickFromSession(session)
        PlaybackTimers.engine.syncInteractiveContext(
            isInteractiveActive = st.active && !st.linear,
            courseKey = activeInteractiveTargetId,
        )

        val driver = activeDriver
        val plan = activeInteractivePlan
        val isInteractiveLoaded = plan != null && (!st.active || !st.linear)

        if (!st.linear && driver != null && plan != null) {
            val obs = session.interactiveObservation()
            if (obs != null) {
                driver.observe(obs)
                if (driver.finished) {
                    val wasFading = driver.isFading
                    activeDriver = null
                    session.stop()
                    publishInteractiveSnapshot(plan, driver = null, stoppedStatus = if (wasFading) "Stopped" else "Finished")
                } else {
                    publishInteractiveSnapshot(plan, driver = driver)
                }
            }
        }

        // Real-time 24-band spectrum visualizer when enabled
        if (_settings.value.liveVisualizerEnabled && st.playing && !st.paused && session.visualizerSpectrum(spectrumScratch)) {
            _spectrumBars.value = spectrumScratch.copyOf()
        } else if (_spectrumBars.value.any { it != 0f }) {
            _spectrumBars.value = FloatArray(24)
        }

        // Linear A-B loop enforcement (polling fallback ONLY for compiled graphs/chains; standalone BWAVs loop natively!)
        val abStart = _abLoopStartFrame.value
        val abEnd = _abLoopEndFrame.value
        val currentQueueEntry = queue.snapshot().current
        if (st.linear && st.playing && !session.isSeeking &&
            abStart != null && abEnd != null && abEnd > abStart &&
            !supportsNativeAbLoop(currentQueueEntry) &&
            st.positionFrames >= abEnd
        ) {
            seekLinearLocalFrame(abStart)
        }

        val posFrames = pendingSeekLocalFrame ?: st.positionFrames
        val posMs = EngineSnapshot.framesToMillis(posFrames, st.sampleRate)
        val staffCue = DesktopStaffCreditsTheme.resolveCue(activeTrackKey, activeTrackSha, posMs)

        if (_ceremonyVisible.value && !_ceremonyPreviewOnly.value && st.naturalEnd) {
            completeSpecialCupCeremony()
        }

        if (tick % 10 == 0 && !session.uninterruptible && activeCourseCode != null) {
            creditUnlockListening(st, activeCourseCode!!)
        }

        if (tick % 110 == 0 && st.linear && st.active && !session.uninterruptible) {
            persistContinueListeningSnapshot(st)
        }

        _nowPlaying.value = DesktopNowPlayingUi(
            active = st.active,
            playing = st.playing,
            paused = st.paused,
            loading = _interactiveLoading.value,
            isInteractive = isInteractiveLoaded,
            title = if (isInteractiveLoaded) activeInteractiveTitle.ifBlank { st.title } else if (st.active) st.title else "",
            subtitle = if (isInteractiveLoaded || st.active) activeSubtitle else "",
            trackKey = if (isInteractiveLoaded || st.active) activeTrackKey else null,
            assetSha256 = if (isInteractiveLoaded || st.active) activeTrackSha else null,
            courseCode = if (isInteractiveLoaded || st.active) activeCourseCode else null,
            artworkCandidates = if (isInteractiveLoaded || st.active) activeArtworkCandidates else emptyList(),
            positionFrames = if (st.active) posFrames else 0L,
            totalFrames = if (st.active) st.totalFrames else 0L,
            sampleRate = st.sampleRate.takeIf { it > 0 } ?: 48_000,
            specialStyle = staffCue?.style,
            specialChapterLabel = staffCue?.let { cue ->
                if (cue.courseCodes.isNotEmpty()) {
                    cue.courseCodes.joinToString(" + ") { _strings.value.localizedName(it, cue.label) }
                } else {
                    cue.label
                }
            },
            error = st.detail,
        )

        val sig = "${st.title}|$activeSubtitle"
        if (sig != lastSmtcSignature && st.title.isNotBlank()) {
            lastSmtcSignature = sig
            DesktopOsBridge.updateSmtcMetadata(
                title = st.title,
                artist = activeSubtitle.ifBlank { "Mario Kart World" },
                album = _strings.value.desktop("app_window_title"),
            )
        }
        if (st.playing != lastSmtcPlaying || st.paused != lastSmtcPaused) {
            lastSmtcPlaying = st.playing
            lastSmtcPaused = st.paused
            DesktopOsBridge.updateSmtcStatus(st.playing, st.paused)
        }
    }

    private fun pollSmtcCommands() {
        when (DesktopOsBridge.pollSmtcCommand()) {
            DesktopNativeBridge.SMTC_CMD_PLAY -> togglePlayPause(forceResume = true)
            DesktopNativeBridge.SMTC_CMD_PAUSE -> togglePlayPause(forcePause = true)
            DesktopNativeBridge.SMTC_CMD_STOP -> stopPlayback()
            DesktopNativeBridge.SMTC_CMD_NEXT -> skipNext()
            DesktopNativeBridge.SMTC_CMD_PREVIOUS -> skipPrevious()
        }
    }

    private fun handleNaturalTrackEnd(): Boolean {
        if (_ceremonyVisible.value && !_ceremonyPreviewOnly.value) {
            completeSpecialCupCeremony()
            return false
        }
        if (PlaybackTimers.engine.consumeAfterCurrentTrackOnNaturalEnd()) {
            stopPlayback()
            return false
        }
        val activeEntry = queue.snapshot().current
        val aFrame = _abLoopStartFrame.value
        val bFrame = _abLoopEndFrame.value
        if (activeEntry != null && aFrame != null && bFrame != null && bFrame > aFrame) {
            openLinearEntry(activeEntry, initialSeekFrames = aFrame, allowChaining = false, flushOutput = false)
            return true
        }
        topUpDynamicQueueIfNeeded()
        val step = queue.onNaturalEnd()
        return when (step) {
            is LinearQueue.StepResult.Play -> {
                clearAbLoop()
                topUpDynamicQueueIfNeeded()
                val gapMs = linearInterTrackGapMs
                if (gapMs > 0L) {
                    val gapReq = interactiveRequestGen.incrementAndGet()
                    gapJob?.cancel()
                    _queueSnapshot.value = queue.snapshot()
                    gapJob = scope.launch {
                        delay(gapMs)
                        if (!isActive || gapReq != interactiveRequestGen.get()) return@launch
                        openLinearEntry(step.entry, flushOutput = false)
                    }
                } else {
                    openLinearEntry(step.entry, flushOutput = false)
                }
                true
            }
            is LinearQueue.StepResult.RestartCurrent -> {
                queue.snapshot().current?.let { openLinearEntry(it, flushOutput = false) }
                true
            }
            is LinearQueue.StepResult.Ended -> {
                clearAbLoop()
                activeChainWindows = emptyList()
                activeChainIndex = 0
                _queueSnapshot.value = queue.snapshot()
                false
            }
        }
    }

    // ---- Stores & Pack Loading ----

    private fun reloadUserStores() {
        _favorites.value = storage.favoriteStore.read().getOrDefault(emptySet())
        _playlists.value = storage.playlistStore.read().getOrDefault(emptyList())
        _recentCourses.value = storage.recentCourseStore.read().getOrDefault(emptyList())
        _playStats.value = storage.playStatsStore.read().getOrDefault(emptyMap())
        _markers.value = storage.markerStore.allMarkers()
        _customRoutes.value = storage.customRouteStore.read().getOrDefault(emptyList())
        _coursePresets.value = storage.coursePresetStore.read().getOrDefault(emptyList())
        _unlockTestMode.value = storage.unlockTestStore.read().getOrDefault(UnlockTestMode.NORMAL)
        if (_unlockTestMode.value != UnlockTestMode.NORMAL) {
            _devOptionsUnlocked.value = true
            devTapTracker.seedUnlocked(true)
        }

        val eligible = eligibleUnlockCourses()
        val storedUnlock = storage.unlockStore.load().state ?: SpecialCupUnlock.UnlockState.initial()
        val freshRules = SpecialCupUnlock(eligible, storedUnlock)
        val bridge = ListeningProgress(freshRules)
        val reconciledChanged = bridge.reconcile()
        val reconciledState = bridge.snapshot
        unlockEngine = freshRules.withState(reconciledState)
        listeningBridge = bridge
        lastUnlockSeekSeq = -1L
        lastUnlockWallMs = 0L
        _unlockState.value = reconciledState
        if (reconciledChanged) {
            scope.launch(Dispatchers.IO) { storage.unlockStore.save(reconciledState) }
        }

        val storedStaff = storage.staffCreditsStore.load().state ?: StaffCreditsUnlock.State()
        val scModel = StaffCreditsUnlock(storedStaff)
        val beforeSeed = scModel.snapshot
        val afterSeed = scModel.seedCompletedCourses(reconciledState.completedStages)
        staffCreditsUnlock = scModel
        extraCourseListener = ListeningProgress(SpecialCupUnlock(EXTRA_MAIN_COURSES))
        extraLastSeekSeq = -1L
        extraLastWallMs = 0L
        _staffCreditsUnlocked.value = scModel.isUnlocked
        _staffCreditsCount.value = scModel.snapshot.completedCount
        if (afterSeed != beforeSeed) {
            scope.launch(Dispatchers.IO) { storage.staffCreditsStore.save(afterSeed) }
        }
        syncUnlockUi()
        _continueListening.value = storage.linearSessionStore.read().getOrNull()
    }

    /** Exact 1:1 Android Beta 0.1.6 eligible Special Cup unlock pool: all 30 MKW main courses minus [SpecialCupRules.EXCLUDED_STAGES] (27 courses). */
    fun eligibleUnlockCourses(): Set<String> =
        StaffCreditsUnlock.ALL_MAIN_COURSE_CODES
            .filterNot { SpecialCupRules.isExcludedFromUnlock(it) }
            .toCollection(LinkedHashSet())

    fun reloadInstalledPack() {
        val merged = storage.packLibrary.loadOrMaterialize()
        if (merged != null) {
            applyLoadedPack(merged.directory, merged.manifest)
            return
        }
        val extPath = _settings.value.lastExternalPackDir
        if (extPath.isNotBlank()) {
            val extDir = File(extPath)
            val mfFile = File(extDir, PackManifest.MEMBER_NAME)
            if (mfFile.isFile) {
                val parsed = runCatching { PackManifest.parse(mfFile.readText()).manifestOrNull() }.getOrNull()
                if (parsed != null) {
                    applyLoadedPack(extDir, parsed)
                    return
                }
            }
        }
        _activePackDir.value = null
        _activeManifest.value = null
        rebuildCourseAndJukeboxLists(null, null)
    }

    private fun applyLoadedPack(dir: File, manifest: PackManifest) {
        DesktopArtworkCache.evictAll()
        cachedFinalLapFanfare = null
        _activePackDir.value = dir
        _activeManifest.value = manifest
        rebuildCourseAndJukeboxLists(dir, manifest)
    }

    private fun rebuildCourseAndJukeboxLists(dir: File?, manifest: PackManifest?) {
        val specialUnlocked = isSpecialCupEffectivelyUnlocked
        val gpRoutes = officialRoutes?.routes?.filter { it.kind == OfficialRouteKind.GRAND_PRIX }.orEmpty()
        val medleys = courseMedleyCatalog

        val trackByCourse = buildMap<String, PackManifest.Track> {
            val idents = audioIdentities
            if (manifest != null) {
                // Mirror Android PlayerViewModel: prefer declared manifest.stages entries first.
                for (stage in manifest.stages) {
                    val code = stage.code.removeSuffix("_00")
                    val stageTracks = stage.tracks.mapNotNull { manifest.track(it) }
                    val primary = stageTracks.firstOrNull { tr ->
                        val ident = idents?.identityForDigest(tr.primary.sha256)
                        ident != null && (ident.role == "Main" || ident.stage == "Rainbow")
                    } ?: stageTracks.firstOrNull()
                    if (primary != null) putIfAbsent(code, primary)
                }
                if (idents != null) {
                    for (track in manifest.tracks) {
                        val identity = idents.identityForDigest(track.primary.sha256) ?: continue
                        if (identity.role == "Main" || identity.stage == "Rainbow") {
                            putIfAbsent(identity.stage.removeSuffix("_00"), track)
                        }
                    }
                }
            }
        }

        // Map each course to its Grand Prix cup (preferring non-Special cups so Knockout-visible courses show cleanly).
        val cupByCourse = buildMap<String, Pair<String, Boolean>> {
            for (cup in gpRoutes) {
                for (stop in cup.stops) {
                    val code = stop.stageCode.removeSuffix("_00")
                    putIfAbsent(code, cup.id to cup.requiresSpecialUnlock)
                }
            }
        }

        // Exact 1:1 Android BrowseCatalog ordering: 29 visible courses when locked (BigTree & SFCMarioCircuit stay visible),
        // 30 courses when Special Cup is unlocked (Rainbow added).
        val visibleCodes = browseCatalog?.courses(specialUnlocked)
            ?: gpRoutes.flatMap { it.stops }.map { it.stageCode }.distinct().filter {
                specialUnlocked || !it.removeSuffix("_00").equals("Rainbow", ignoreCase = true)
            }

        val items = visibleCodes.map { rawCode ->
            val code = rawCode.removeSuffix("_00")
            val (cupId, isSpecial) = cupByCourse[code] ?: ("special_cup" to (code == "Rainbow"))
            val track = trackByCourse[code]
            val hasAudio = track != null && dir != null && File(dir, "audio/${track.primary.sha256}").isFile
            DesktopCourseItem(
                code = code,
                cupId = cupId,
                hasPackAudio = hasAudio,
                primaryTrackKey = track?.key,
                medleys = medleys?.forCourse(code).orEmpty(),
                isSpecialCup = isSpecial || code == "Rainbow",
            )
        }
        _courses.value = items

        val juke = if (manifest != null && dir != null) {
            JukeboxCatalog.buildFromManifest(manifest, dir, jukeboxMetadata)
        } else {
            JukeboxCatalog.buildCatalog(emptyList())
        }
        _jukeboxCatalog.value = juke
        rebuildDailyRecommendations(items, juke)
    }

    private fun rebuildDailyRecommendations(
        courseItems: List<DesktopCourseItem>,
        juke: JukeboxCatalog.Catalog,
    ) {
        val today = LocalDate.now()
        val candidates = buildList {
            for (c in courseItems) {
                add(RecommendationCandidate("course:${c.code}", RecommendationKind.COURSE, available = c.hasPackAudio))
            }
            for ((item, _) in juke.allItems) {
                add(RecommendationCandidate("juke:${item.track.key}", RecommendationKind.FREE_DRIVING, available = true))
            }
        }
        val selectedIds = storage.dailySelectionStore.select(today, candidates).getOrDefault(emptyList())
        val strings = _strings.value
        val lang = strings.languageTag
        val coursesByCode = courseItems.associateBy { it.code }
        val jukeByKey = juke.allItems.associate { (t, g) -> t.track.key to (t to g) }

        _dailyRecommendations.value = selectedIds.mapNotNull { id ->
            when {
                id.startsWith("course:") -> {
                    val code = id.removePrefix("course:")
                    val item = coursesByCode[code] ?: return@mapNotNull null
                    DesktopDailyRecItem(
                        id = id,
                        kind = RecommendationKind.COURSE,
                        title = strings.localizedName(code, code),
                        subtitle = strings.get("discovery_course_music"),
                        courseCode = code,
                        jukeboxTrack = null,
                        artworkCandidates = DesktopArtworkCache.courseCoverCandidates(code),
                    )
                }
                id.startsWith("juke:") -> {
                    val key = id.removePrefix("juke:")
                    val (track, game) = jukeByKey[key] ?: return@mapNotNull null
                    val artList = listOfNotNull(
                        track.ostIndex?.let { "t_%03d.webp".format(java.util.Locale.ROOT, it) },
                        extraMusicCatalog.jukeboxGameArtwork[game.id],
                        "album.webp",
                    )
                    DesktopDailyRecItem(
                        id = id,
                        kind = RecommendationKind.FREE_DRIVING,
                        title = track.displayTitle(lang),
                        subtitle = game.localizedName(lang),
                        courseCode = null,
                        jukeboxTrack = track,
                        artworkCandidates = artList,
                    )
                }
                else -> null
            }
        }
    }

    // ---- Pack Import / Mount / Standalone BWAV ----

    fun importPackFile(file: File) {
        if (!file.isFile) return
        if (file.extension.equals("bwav", ignoreCase = true)) {
            playStandaloneBwav(file)
            return
        }
        if (_packImport.value.busy) return
        val s = _strings.value
        importCancelFlag.set(false)
        _packImport.value = DesktopPackImportUi(
            busy = true,
            fileName = file.name,
            fraction = 0.02f,
            detail = s.get("settings_import_reading_fmt", file.name),
        )
        scope.launch(Dispatchers.IO) {
            val result = runCatching {
                FileChannel.open(file.toPath(), StandardOpenOption.READ).use { channel ->
                    StreamingPackInstaller.installFromChannel(
                        channel = channel,
                        libraryRoot = storage.rootDir,
                        appFilesDir = storage.rootDir,
                        displayName = file.name,
                        sourceUri = file.absolutePath,
                        cancelFlag = importCancelFlag,
                        listener = object : StreamingPackInstaller.Listener {
                            override fun onProbed(manifest: PackManifest, totalMembers: Int, totalBytes: Long) {
                                _packImport.value = DesktopPackImportUi(
                                    busy = true,
                                    fileName = file.name,
                                    fraction = 0.08f,
                                    detail = "${manifest.packId} v${manifest.packVersion} ($totalMembers)",
                                )
                            }

                            override fun onMemberProgress(
                                processedMembers: Int,
                                totalMembers: Int,
                                memberName: String,
                                bytesProcessed: Long,
                                totalBytes: Long,
                            ) {
                                val f = if (totalBytes > 0L) {
                                    (bytesProcessed.toFloat() / totalBytes.toFloat()).coerceIn(0.05f, 0.96f)
                                } else {
                                    (processedMembers.toFloat() / totalMembers.coerceAtLeast(1)).coerceIn(0.05f, 0.96f)
                                }
                                _packImport.value = DesktopPackImportUi(
                                    busy = true,
                                    fileName = file.name,
                                    fraction = f,
                                    detail = _strings.value.get(
                                        "settings_import_progress_members",
                                        processedMembers,
                                        totalMembers,
                                        memberName.substringAfterLast('/'),
                                    ),
                                )
                            }

                            override fun onEnteringCommit() {
                                _packImport.value = _packImport.value.copy(
                                    fraction = 0.98f,
                                    detail = _strings.value.get("settings_import_committing"),
                                )
                            }
                        },
                    )
                }
            }.getOrElse { StreamingPackInstaller.Result.Refused(it.message ?: _strings.value.get("import_err_failed")) }

            when (result) {
                is StreamingPackInstaller.Result.Installed -> {
                    reloadInstalledPack()
                    _packImport.value = DesktopPackImportUi(
                        busy = false,
                        fileName = file.name,
                        fraction = 1f,
                        successMessage = _strings.value.desktop(
                            "status_pack_imported_fmt",
                            result.manifest.packId,
                            result.manifest.packVersion,
                            result.manifest.tracks.size,
                        ),
                    )
                }
                is StreamingPackInstaller.Result.Refused -> {
                    _packImport.value = DesktopPackImportUi(busy = false, fileName = file.name, error = result.reason)
                }
                is StreamingPackInstaller.Result.Cancelled -> {
                    _packImport.value = DesktopPackImportUi(busy = false, fileName = file.name, detail = _strings.value.get("settings_import_cancelled_status"))
                }
                is StreamingPackInstaller.Result.SourceMismatch -> {
                    _packImport.value = DesktopPackImportUi(busy = false, fileName = file.name, error = result.reason)
                }
            }
        }
    }

    fun cancelPackImport() {
        importCancelFlag.set(true)
    }

    fun mountExternalPackDirectory(dir: File) {
        val mfFile = File(dir, PackManifest.MEMBER_NAME)
        if (!mfFile.isFile) {
            _packImport.value = DesktopPackImportUi(error = _strings.value.get("import_err_open_selected"))
            return
        }
        val parsed = runCatching { PackManifest.parse(mfFile.readText()).manifestOrNull() }.getOrNull()
        if (parsed == null) {
            _packImport.value = DesktopPackImportUi(error = _strings.value.get("import_err_failed"))
            return
        }
        updateSettings { it.copy(lastExternalPackDir = dir.absolutePath) }
        applyLoadedPack(dir, parsed)
        _packImport.value = DesktopPackImportUi(
            successMessage = _strings.value.desktop(
                "status_pack_mounted_fmt",
                parsed.packId,
                parsed.packVersion,
                parsed.tracks.size,
            ),
        )
    }

    fun playStandaloneBwav(file: File) {
        scope.launch(Dispatchers.IO) {
            val header = when (val parsed = BwavHeader.readFile(file)) {
                is BwavHeader.Result.Ok -> parsed.info
                is BwavHeader.Result.Rejected -> {
                    _statusBanner.value = "${_strings.value.get("player_err_play_file")}: ${parsed.reason}"
                    return@launch
                }
            }
            clearInteractiveState()
            clearAbLoop()
            val prep = session.prepareLinearFile(
                title = file.nameWithoutExtension,
                file = file,
                assetId = file.absolutePath,
                frames = header.frames.toLong(),
                loop = header.loopStart != null && header.loopEnd != null,
                streamed = true,
                loopStart = header.loopStart?.toLong(),
                loopEnd = header.loopEnd?.toLong(),
            )
            if (prep is PlaybackSession.PrepareResult.Ok) {
                activeTrackKey = "file:${file.absolutePath}"
                activeTrackSha = null
                activeCourseCode = null
                activeSubtitle = _strings.value.desktop("status_local_bwav_fmt", header.sampleRate)
                activeArtworkCandidates = listOf("album.webp", "album.png")
                session.commitPrepared(prep.prepared, flushOutput = true)
            } else if (prep is PlaybackSession.PrepareResult.Failed) {
                _statusBanner.value = prep.reason
            }
        }
    }

    // ---- Authentic Android Beta 0.1.6 Interactive Audio Engine ----

    private fun ensurePlanIndexed(plan: InteractivePlaybackPlan) {
        if (indexedPlan === plan) return
        indexedPlan = plan
        indexedSegments = plan.spec.segments.associateBy { it.index }
        val map = HashMap<Long, MusicGraphBuilder.Transition>(plan.spec.transitions.size * 2)
        for (t in plan.spec.transitions) {
            for (src in t.sources) {
                for (dst in t.destinations) {
                    val key = (src.toLong() shl 32) or (dst.toLong() and 0xFFFFFFFFL)
                    if (key !in map) map[key] = t
                }
            }
        }
        indexedTransitions = map
    }

    private fun loadFinalLapFanfareBytes(packDir: File?): ByteArray? {
        cachedFinalLapFanfare?.let { return it }
        if (packDir != null) {
            val packFile = File(packDir, "audio/${FinalLapFanfareCompiler.SHA256}")
            if (packFile.isFile) {
                runCatching { packFile.readBytes() }.getOrNull()?.let {
                    cachedFinalLapFanfare = it
                    return it
                }
            }
        }
        val bundled = runCatching {
            DesktopPlayerController::class.java.classLoader
                .getResourceAsStream("audio/${FinalLapFanfareCompiler.ASSET}")
                ?.use { it.readBytes() }
        }.getOrNull()
        if (bundled != null) cachedFinalLapFanfare = bundled
        return bundled
    }

    private fun currentInteractiveOptions(): InteractivePlaybackPlan.Options = InteractivePlaybackPlan.Options(
        segmentSwitchFadeOutMs = _settings.value.segmentSwitchFadeOutMs,
        perfectBeatEnabled = _settings.value.perfectBeatEnabled,
        allowPreludeToFast = true,
    )

    private fun currentLayerGains(plan: InteractivePlaybackPlan): Map<Int, Double> {
        if (plan.overlayTrackIndices.isEmpty()) return emptyMap()
        val db = if (speakerEnabled) 0.0 else -96.0
        return plan.overlayTrackIndices.associateWith { db }
    }

    fun selectConsoleCourse(courseCode: String) {
        _selectedConsoleCourse.value = courseCode.removeSuffix("_00")
    }

    /**
     * Opens any official Mario Kart World course in the authentic native interactive engine,
     * including FinalLapFanfareCompiler, SpeakerOverlayCompiler (Koopa Troopa Beach),
     * DonkeyRegionCompiler (5-Lap DK Spaceport), FullVersionCompiler (Boo Cinema / Starview Peak),
     * DirectBridgeCompiler, and RainbowInteractiveCompiler (Rainbow Road Area 1..Final + melody split-fade).
     */
    fun openInteractiveCourse(
        courseCode: String,
        startLabel: String? = null,
        autoStart: Boolean = true,
    ) {
        if (activeDriver?.isFading == true) return
        val clean = courseCode.removeSuffix("_00")
        _selectedConsoleCourse.value = clean
        val dir = _activePackDir.value
        val manifest = _activeManifest.value
        val minf = minfCatalog
        val idents = audioIdentities
        if (dir == null || manifest == null || minf == null || idents == null) {
            _statusBanner.value = _strings.value.desktop("status_need_pack")
            return
        }
        val item = _courses.value.firstOrNull { it.code.equals(clean, ignoreCase = true) }
        val track = item?.primaryTrackKey?.let { manifest.track(it) }
        if (track == null) {
            _statusBanner.value = _strings.value.get("interactive_err_no_source", _strings.value.localizedName(clean, clean))
            return
        }

        val reqId = interactiveRequestGen.incrementAndGet()
        _interactiveLoading.value = true
        scope.launch(Dispatchers.IO) {
            val playable = when (val res = PackPlayback.prepare(manifest, track, dir)) {
                is PackPlayback.Result.Ok -> res.playable
                is PackPlayback.Result.Refused -> {
                    if (reqId == interactiveRequestGen.get()) {
                        _interactiveLoading.value = false
                        _statusBanner.value = res.reason
                    }
                    return@launch
                }
            }
            val resolved = runCatching {
                PackInteractiveSources.resolve(manifest, track, dir, playable, idents)
            }.getOrNull()
            if (resolved == null) {
                if (reqId == interactiveRequestGen.get()) {
                    _interactiveLoading.value = false
                    _statusBanner.value = _strings.value.get("player_err_identify_sources")
                }
                return@launch
            }

            val opts = currentInteractiveOptions()
            val ffAsset = FinalLapFanfareCompiler.ASSET
            val ffBytes = loadFinalLapFanfareBytes(dir)
            val previousPlanName = activeInteractivePlan?.name
            val previousSpeaker = speakerEnabled

            val builtPair: Pair<InteractivePlaybackPlan, Map<String, ByteArray>> = runCatching {
                when (resolved) {
                    is PackInteractiveSources.Resolved.Normal -> {
                        var bytes = if (ffBytes != null) resolved.bytes + (ffAsset to ffBytes) else resolved.bytes
                        val ks = extraMusicCatalog.koopaSpeaker
                        if (ks != null && resolved.flow.name == "BGM_Stage_${ks.stageCode}") {
                            val normalFile = File(dir, "audio/${ks.normalAsset.sha256}")
                            val fastFile = File(dir, "audio/${ks.fastAsset.sha256}")
                            if (normalFile.isFile && fastFile.isFile) {
                                bytes = bytes + mapOf(
                                    "${ks.normalAsset.stem}.bwav" to normalFile.readBytes(),
                                    "${ks.fastAsset.stem}.bwav" to fastFile.readBytes(),
                                )
                            }
                        }
                        var built = InteractivePlaybackPlan.normal(resolved.flow, bytes, minf, opts)
                        if (startLabel != null) {
                            built = runCatching { built.startingAt(startLabel) }.getOrDefault(built)
                        }
                        if (ks != null && resolved.flow.name == "BGM_Stage_${ks.stageCode}") {
                            val normalBytes = bytes["${ks.normalAsset.stem}.bwav"]
                            val fastBytes = bytes["${ks.fastAsset.stem}.bwav"]
                            if (normalBytes != null && fastBytes != null) {
                                built = SpeakerOverlayCompiler.extend(built, ks, normalBytes, fastBytes)
                            }
                        }
                        built to bytes
                    }
                    is PackInteractiveSources.Resolved.Rainbow -> {
                        val bytes = if (ffBytes != null) resolved.bytes + (ffAsset to ffBytes) else resolved.bytes
                        var built = InteractivePlaybackPlan.rainbow(bytes, minf, opts)
                        if (startLabel != null) {
                            built = runCatching { built.startingAt(startLabel) }.getOrDefault(built)
                        }
                        built to bytes
                    }
                }
            }.getOrElse { err ->
                if (reqId == interactiveRequestGen.get()) {
                    _interactiveLoading.value = false
                    _statusBanner.value = "${_strings.value.get("player_err_prepare_flow")}: ${err.message}"
                }
                return@launch
            }

            if (reqId != interactiveRequestGen.get()) return@launch
            val (plan, bytesMap) = builtPair
            val isRainbow = resolved is PackInteractiveSources.Resolved.Rainbow
            val wantSpeaker = when {
                plan.overlayTrackIndices.isEmpty() -> false
                previousPlanName != plan.name -> plan.overlayDefaultEnabled
                else -> previousSpeaker
            }
            speakerEnabled = wantSpeaker

            val title = _strings.value.localizedName(clean, clean)
            activeInteractivePlan = plan
            activeInteractiveBytes = bytesMap
            activeInteractiveTargetId = "course:$clean"
            activeInteractiveCourseCode = clean
            activeInteractiveTitle = title
            activeInteractiveIsBattle = false
            activeInteractiveIsRainbowMelody = isRainbow
            activeInteractiveTotalFrames = plan.spec.segments.sumOf { it.exit }
            activeTrackKey = "course:$clean"
            activeTrackSha = track.primary.sha256
            activeCourseCode = clean
            activeSubtitle = _strings.value.get("interactive_title")
            activeArtworkCandidates = DesktopArtworkCache.courseCoverCandidates(clean)
            clearAbLoop()
            yieldLinearSessionForInteractive()

            if (autoStart) {
                commitAndStartInteractivePlan(plan, bytesMap, title, reqId)
                recordRecentCourse(clean)
                recordPlayStat("course:$clean")
            } else {
                session.stop()
                activeDriver = null
                _interactiveLoading.value = false
                publishInteractiveSnapshot(plan, driver = null, stoppedStatus = "Waiting")
            }
        }
    }

    /** Opens the official Interactive Main Theme (Harmonica Extended / Normal / BrassCut + Outros 1..3). */
    fun openInteractiveTitle(autoStart: Boolean = true) {
        if (activeDriver?.isFading == true) return
        val dir = _activePackDir.value
        val item = extraMusicCatalog.otherMusic
            .filterIsInstance<ExtraMusicCatalog.OtherMusicItem.InteractiveTitle>()
            .firstOrNull()
        if (dir == null || item == null) {
            _statusBanner.value = _strings.value.get("player_err_no_pack_track")
            return
        }
        val reqId = interactiveRequestGen.incrementAndGet()
        _interactiveLoading.value = true
        scope.launch(Dispatchers.IO) {
            val loaded = runCatching {
                val refs = listOf(item.harmonica, item.main, item.brassCut) + item.outros.map { it.asset }
                val byStem = mutableMapOf<String, ByteArray>()
                val byPath = mutableMapOf<String, ByteArray>()
                refs.forEach { ref ->
                    if (ref.stem !in byStem) {
                        val file = File(dir, "audio/${ref.sha256}")
                        if (!file.isFile) error("Missing audio ${ref.stem}")
                        val b = file.readBytes()
                        byStem[ref.stem] = b
                        byPath["${ref.stem}.bwav"] = b
                    }
                }
                val plan = ExtraInteractiveCompilers.compileTitlePlan(
                    item = item,
                    bytesByStem = byStem,
                    segmentSwitchFadeOutMs = _settings.value.segmentSwitchFadeOutMs,
                )
                plan to byPath
            }.getOrElse { err ->
                if (reqId == interactiveRequestGen.get()) {
                    _interactiveLoading.value = false
                    _statusBanner.value = "${_strings.value.get("player_err_prepare_track")}: ${err.message}"
                }
                return@launch
            }

            if (reqId != interactiveRequestGen.get()) return@launch
            val (plan, byPath) = loaded
            val title = item.localizedName(_strings.value.languageTag)
            speakerEnabled = false
            activeInteractivePlan = plan
            activeInteractiveBytes = byPath
            activeInteractiveTargetId = "extra:title"
            activeInteractiveCourseCode = null
            activeInteractiveTitle = title
            activeInteractiveIsBattle = false
            activeInteractiveIsRainbowMelody = false
            activeInteractiveTotalFrames = item.main.frames
            activeTrackKey = "extra:title"
            activeTrackSha = item.main.sha256
            activeCourseCode = null
            activeSubtitle = _strings.value.get("discovery_other")
            activeArtworkCandidates = listOfNotNull(item.artwork, "album.webp")
            clearAbLoop()
            yieldLinearSessionForInteractive()

            if (autoStart) {
                commitAndStartInteractivePlan(plan, byPath, title, reqId)
                recordPlayStat("extra:title")
            } else {
                session.stop()
                activeDriver = null
                _interactiveLoading.value = false
                publishInteractiveSnapshot(plan, driver = null, stoppedStatus = "Waiting")
            }
        }
    }

    /** Opens any Interactive SFC Course (with FinalLapFanfare) or Battle Track (2-state Main/BattleFast). */
    fun openInteractiveTwoState(
        track: ExtraMusicCatalog.TwoStateTrack,
        isBattle: Boolean,
        autoStart: Boolean = true,
    ) {
        if (activeDriver?.isFading == true) return
        val dir = _activePackDir.value
        if (dir == null) {
            _statusBanner.value = _strings.value.desktop("status_need_pack")
            return
        }
        val reqId = interactiveRequestGen.incrementAndGet()
        _interactiveLoading.value = true
        scope.launch(Dispatchers.IO) {
            val loaded = runCatching {
                val mainFile = File(dir, "audio/${track.main.sha256}")
                val fastFile = File(dir, "audio/${track.fast.sha256}")
                if (!mainFile.isFile || !fastFile.isFile) error("Missing audio for ${track.id}")
                val mainBytes = mainFile.readBytes()
                val fastBytes = fastFile.readBytes()
                val ffAsset = FinalLapFanfareCompiler.ASSET
                val ffBytes = loadFinalLapFanfareBytes(dir)
                val byStem = buildMap {
                    put(track.main.stem, mainBytes)
                    put(track.fast.stem, fastBytes)
                    if (ffBytes != null) put(ffAsset, ffBytes)
                }
                val byPath = buildMap {
                    put("${track.main.stem}.bwav", mainBytes)
                    put("${track.fast.stem}.bwav", fastBytes)
                    if (ffBytes != null) put(ffAsset, ffBytes)
                }
                val plan = ExtraInteractiveCompilers.compileTwoStateLoopPlan(
                    track = track,
                    isBattle = isBattle,
                    bytesByStem = byStem,
                    perfectBeatEnabled = _settings.value.perfectBeatEnabled,
                    segmentSwitchFadeOutMs = _settings.value.segmentSwitchFadeOutMs,
                )
                plan to byPath
            }.getOrElse { err ->
                if (reqId == interactiveRequestGen.get()) {
                    _interactiveLoading.value = false
                    _statusBanner.value = "${_strings.value.get("player_err_prepare_track")}: ${err.message}"
                }
                return@launch
            }

            if (reqId != interactiveRequestGen.get()) return@launch
            val (plan, byPath) = loaded
            val canonicalId = if (isBattle) "battle:${track.id}" else "sfc:${track.id}"
            val title = track.localizedName(_strings.value.languageTag)
            speakerEnabled = false
            activeInteractivePlan = plan
            activeInteractiveBytes = byPath
            activeInteractiveTargetId = canonicalId
            activeInteractiveCourseCode = null
            activeInteractiveTitle = title
            activeInteractiveIsBattle = isBattle
            activeInteractiveIsRainbowMelody = false
            activeInteractiveTotalFrames = track.main.frames
            activeTrackKey = canonicalId
            activeTrackSha = track.main.sha256
            activeCourseCode = null
            activeSubtitle = _strings.value.get(if (isBattle) "discovery_battle" else "discovery_vs_sfc")
            activeArtworkCandidates = listOfNotNull(track.artwork, "album.webp")
            clearAbLoop()
            yieldLinearSessionForInteractive()

            if (autoStart) {
                commitAndStartInteractivePlan(plan, byPath, title, reqId)
                recordPlayStat(canonicalId)
            } else {
                session.stop()
                activeDriver = null
                _interactiveLoading.value = false
                publishInteractiveSnapshot(plan, driver = null, stoppedStatus = "Waiting")
            }
        }
    }

    /** Starts (or restarts from the chosen initial entry segment) the currently loaded interactive plan. */
    fun startInteractivePerformance() {
        val plan = activeInteractivePlan ?: return
        val bytes = activeInteractiveBytes
        if (bytes.isEmpty()) return
        val reqId = interactiveRequestGen.incrementAndGet()
        _interactiveLoading.value = true
        scope.launch(Dispatchers.IO) {
            commitAndStartInteractivePlan(plan, bytes, activeInteractiveTitle, reqId)
        }
    }

    private fun commitAndStartInteractivePlan(
        plan: InteractivePlaybackPlan,
        bytesMap: Map<String, ByteArray>,
        title: String,
        reqId: Long,
    ) {
        val assets = plan.assetPaths.map { path -> path to bytesMap.getValue(path) }
        val preparedSet = plan.preparedAssets + plan.entryPreparedAssets[plan.entry].orEmpty()
        val prequeueInitial = plan.entry in plan.entryAutomaticNext
        val initialGains = currentLayerGains(plan)

        val prep = session.prepareFlow(
            title = title,
            packet = plan.packet,
            assets = assets,
            frames = activeInteractiveTotalFrames,
            startSegment = plan.entry,
            streamed = plan.streamed,
            autoAdvance = plan.automaticNext,
            preparedAssets = preparedSet,
            prequeueInitial = prequeueInitial,
            initialLayerGains = initialGains,
            linear = false,
        )
        if (reqId != interactiveRequestGen.get()) {
            if (prep is PlaybackSession.PrepareResult.Ok) prep.prepared.discard()
            return
        }
        when (prep) {
            is PlaybackSession.PrepareResult.Ok -> {
                val state = session.commitPrepared(prep.prepared, flushOutput = true)
                _interactiveLoading.value = false
                if (state.detail != null) {
                    _statusBanner.value = state.detail
                    return
                }
                val driver = NativeInteractiveDriver(
                    spec = plan.spec,
                    entry = plan.entry,
                    next = plan.next,
                    outros = plan.outros,
                    fast = plan.fast,
                    request = { seg -> session.playSegment(seg).detail },
                    versions = plan.versions,
                    outroVariants = plan.outroVariants,
                    regions = plan.regions,
                    cancelRequest = session::cancelPendingTransition,
                    mandatoryAutomaticSources = plan.entryAutomaticNext.keys,
                    advanceViaOutro = plan.advanceViaOutro,
                    onTransitionRequested = { fromSeg, toSeg ->
                        if (RainbowInteractiveCompiler.isArea1ToArea2(plan, fromSeg, toSeg)) {
                            RainbowInteractiveCompiler.area1MelodyTrackId(plan.spec)?.let { melodyId ->
                                session.setLayerGain(melodyId, -96.0, RainbowInteractiveCompiler.AREA1_MELODY_FADE_MS)
                            }
                        }
                    },
                    onTransitionCancelled = { fromSeg, cancelledSeg ->
                        if (RainbowInteractiveCompiler.isArea1ToArea2(plan, fromSeg, cancelledSeg) && speakerEnabled) {
                            RainbowInteractiveCompiler.area1MelodyTrackId(plan.spec)?.let { melodyId ->
                                session.setLayerGain(melodyId, 0.0, RainbowInteractiveCompiler.AREA1_MELODY_FADE_MS)
                            }
                        }
                    },
                )
                activeDriver = driver
                session.interactiveObservation()?.let { driver.observe(it) }
                PlaybackTimers.engine.syncInteractiveContext(true, activeInteractiveTargetId)
                publishInteractiveSnapshot(plan, driver)
            }
            is PlaybackSession.PrepareResult.Failed -> {
                _interactiveLoading.value = false
                _statusBanner.value = prep.reason
            }
        }
    }

    /** Selects the starting stage BEFORE starting playback (mirrors Android `selectInitialEntry`). */
    fun selectInitialEntry(segment: Int) {
        val plan = activeInteractivePlan ?: return
        if (session.state.value.active || activeDriver?.isFading == true || segment !in plan.initialSegments) return
        val updated = plan.copy(entry = segment)
        activeInteractivePlan = updated
        publishInteractiveSnapshot(updated, driver = null, stoppedStatus = "Waiting")
    }

    fun triggerInteractiveAdvance() {
        val driver = activeDriver ?: return
        val err = driver.advance()
        if (err != null) _statusBanner.value = err
        activeInteractivePlan?.let { publishInteractiveSnapshot(it, driver) }
    }

    fun triggerInteractiveFinalLap() {
        val driver = activeDriver ?: return
        val err = driver.enterFast()
        if (err != null) _statusBanner.value = err
        activeInteractivePlan?.let { publishInteractiveSnapshot(it, driver) }
    }

    fun triggerInteractiveOutro(outroNumber: Int? = null) {
        val driver = activeDriver ?: return
        val err = if (outroNumber != null) driver.takeOutro(outroNumber) else driver.takeOutro()
        if (err != null) _statusBanner.value = err
        activeInteractivePlan?.let { publishInteractiveSnapshot(it, driver) }
    }

    fun cancelInteractivePending() {
        val driver = activeDriver ?: return
        val err = driver.cancelPending()
        if (err != null) _statusBanner.value = err
        activeInteractivePlan?.let { publishInteractiveSnapshot(it, driver) }
    }

    fun selectMusicRegion(number: Int) {
        val driver = activeDriver ?: return
        val err = driver.selectRegion(number)
        if (err != null) _statusBanner.value = err
        activeInteractivePlan?.let { publishInteractiveSnapshot(it, driver) }
    }

    fun selectRecordingVersion(number: Int) {
        val driver = activeDriver ?: return
        val err = driver.selectVersion(number)
        if (err != null) _statusBanner.value = err
        activeInteractivePlan?.let { publishInteractiveSnapshot(it, driver) }
    }

    /** Toggles Koopa Troopa Beach phase-locked Speaker overlay (1.0s fade between 0 dB and -96 dB). */
    fun toggleSpeakerOverlay() {
        val plan = activeInteractivePlan ?: return
        if (plan.overlayTrackIndices.isEmpty() || activeInteractiveIsRainbowMelody) return
        speakerEnabled = !speakerEnabled
        val db = if (speakerEnabled) 0.0 else -96.0
        if (session.state.value.loaded) {
            plan.overlayTrackIndices.forEach { trackIdx ->
                session.setLayerGain(trackIdx, db, fadeMs = 1000)
            }
        }
        publishInteractiveSnapshot(plan, activeDriver)
    }

    /** Executes real native engine fade-out stop (`1`, `3`, `5`, or `10` seconds). */
    fun fadeStopPerformance(seconds: Int) {
        if (session.uninterruptible) return
        if (seconds !in listOf(1, 3, 5, 10)) return
        val plan = activeInteractivePlan ?: return
        val driver = activeDriver ?: return
        if (driver.isFading || !session.state.value.loaded) return
        if (session.state.value.paused) session.resume()
        val beats = seconds * plan.spec.bpm / 60.0
        val err = session.fadeStop(beats)
        if (err == null) {
            driver.markFadeRequested()
        } else {
            _statusBanner.value = err
        }
        publishInteractiveSnapshot(plan, driver)
    }

    /** Stops the interactive performance while keeping the course loaded so the user can pick a new entry stage! */
    fun stopInteractivePerformance() {
        if (session.uninterruptible) return
        interactiveRequestGen.incrementAndGet()
        activeDriver = null
        session.stop()
        PlaybackTimers.engine.cancelInteractiveTimer()
        activeInteractivePlan?.let { plan ->
            publishInteractiveSnapshot(plan, driver = null, stoppedStatus = "Stopped")
        }
        consumeDeferredInteractiveStaffCreditsIfArmed()
    }

    /** Called when leaving the Interactive Console detail view back to browsing tabs. */
    fun onExitedInteractiveMode() {
        if (session.uninterruptible) return
        consumeDeferredInteractiveStaffCreditsIfArmed()
    }

    private fun consumeDeferredInteractiveStaffCreditsIfArmed() {
        if (staffCreditsUnlock.consumeDeferredInteractiveTrigger()) {
            val snap = staffCreditsUnlock.snapshot
            scope.launch(Dispatchers.IO) { storage.staffCreditsStore.save(snap) }
            playStaffCreditsTrack()
            _statusBanner.value = _strings.value.get("staff_credits_unlocked_toast")
        }
    }

    /** Keyboard `[1]`–`[5]` switches DK Regions or Recording Versions cleanly through `NativeInteractiveDriver`. */
    fun triggerInteractiveHotkey(slotOneBased: Int) {
        val ui = _interactiveUi.value ?: return
        when {
            slotOneBased in ui.availableRegions -> selectMusicRegion(slotOneBased)
            slotOneBased in ui.availableVersions -> selectRecordingVersion(slotOneBased)
        }
    }

    private fun publishInteractiveSnapshot(
        plan: InteractivePlaybackPlan,
        driver: NativeInteractiveDriver?,
        stoppedStatus: String = "Stopped",
    ) {
        ensurePlanIndexed(plan)
        val obs = driver?.observationState
        val curSeg = driver?.current ?: plan.entry
        val segObj = indexedSegments[curSeg]
        val stageKey = when {
            driver == null -> stoppedStatus
            driver.finished -> "Finished"
            else -> plan.labels[curSeg] ?: "Waiting"
        }
        val pendingId = if (driver != null && !driver.finished) driver.pending else null
        val pendingTrans = pendingId?.let { target ->
            indexedTransitions[(curSeg.toLong() shl 32) or (target.toLong() and 0xFFFFFFFFL)]
        }
        val liveFadeRemaining = obs?.fadeEndFrame?.let { end ->
            obs.transportFrame?.let { (end - it).coerceAtLeast(0L) }
        }
        val entryChoices = plan.initialSegments.associateWith { plan.labels[it].orEmpty() }
        val isActiveSession = driver != null && !driver.finished && session.state.value.active

        _interactiveUi.value = DesktopInteractiveUi(
            targetId = activeInteractiveTargetId ?: plan.name,
            courseCode = activeInteractiveCourseCode,
            title = activeInteractiveTitle,
            plan = plan,
            performing = isActiveSession,
            finished = driver?.finished == true || stoppedStatus == "Finished",
            currentSegment = curSeg,
            stageKey = stageKey,
            pendingSegment = pendingId,
            pendingStageKey = pendingId?.let { plan.labels[it] },
            pendingSyncPoint = pendingTrans?.sync,
            pendingSourceCue = pendingTrans?.sourceCue,
            pendingCountdownFrames = driver?.estimatedFramesUntilPendingSwitch(obs?.sourceFrame),
            canAdvance = driver?.canAdvance == true,
            canFast = driver?.canFast == true,
            canEnd = driver?.canEnd == true,
            canCancelPending = driver?.canCancelPending == true,
            canFadeStop = isActiveSession && driver?.isFading != true && !session.uninterruptible,
            isFast = driver?.isFast == true,
            isBattleTrack = activeInteractiveIsBattle,
            hasSpeakerOverlay = plan.overlayTrackIndices.isNotEmpty() && !activeInteractiveIsRainbowMelody,
            speakerEnabled = speakerEnabled,
            isRainbowMelodyOverlay = activeInteractiveIsRainbowMelody,
            versionNumbers = plan.versions.map { it.number },
            currentVersion = driver?.currentVersion,
            availableVersions = driver?.availableVersions ?: emptySet(),
            regionNumbers = plan.regions.keys.sorted(),
            currentRegion = driver?.currentRegion,
            availableRegions = driver?.availableRegions ?: emptySet(),
            reachableOutros = driver?.reachableOutros?.sorted() ?: plan.outros.keys.sorted(),
            initialEntryChoices = entryChoices,
            selectedEntrySegment = plan.entry,
            availableStageKeys = plan.spec.segments.mapNotNull { plan.labels[it.index] }.distinct(),
            sourceFrame = obs?.sourceFrame,
            sourceFrames = segObj?.exit,
            loopStart = segObj?.loop?.start,
            loopEnd = segObj?.loop?.end,
            voiceCount = obs?.voices ?: 0,
            transportRate = plan.spec.transportSampleRate.takeIf { it > 0 } ?: 48_000,
            fading = driver?.isFading == true,
            fadeRemainingFrames = if (driver?.isFading == true) liveFadeRemaining else null,
            observation = obs,
        )
    }

    private fun executeInteractiveTimedAction(action: InteractiveTimedAction) {
        if (session.uninterruptible || activeDriver == null) return
        when (action) {
            is InteractiveTimedAction.FadeStop -> {
                if (action.fadeSeconds <= 0) {
                    stopInteractivePerformance()
                } else {
                    val closest = listOf(1, 3, 5, 10).minByOrNull { abs(it - action.fadeSeconds) } ?: 3
                    fadeStopPerformance(closest)
                }
            }
            InteractiveTimedAction.Advance -> triggerInteractiveAdvance()
            InteractiveTimedAction.ToggleFast -> triggerInteractiveFinalLap()
            is InteractiveTimedAction.TakeOutro -> triggerInteractiveOutro(action.number)
            is InteractiveTimedAction.SelectRegion -> selectMusicRegion(action.region)
            is InteractiveTimedAction.SelectVersion -> selectRecordingVersion(action.version)
            InteractiveTimedAction.ToggleSpeakerOverlay -> toggleSpeakerOverlay()
        }
    }

    // ---- Course Medleys, Extra Medleys, Jukebox, Free Roam Radio, Playlists & Routes ----

    fun playCourseMedley(medley: CourseMedleyCatalog.Medley) {
        val entry = buildMedleyEntry(medley) ?: run {
            _statusBanner.value = _strings.value.get("route_missing_medley_audio")
            return
        }
        startLinearQueue(listOf(entry), 0)
    }

    fun playExtraMedley(entry: ExtraMedleyCatalog.ExtraMedleyEntry) {
        val dir = _activePackDir.value ?: run {
            _statusBanner.value = _strings.value.desktop("status_need_pack")
            return
        }
        val idents = audioIdentities ?: return
        val resolved = CourseMedleyCompiler.resolveMedley(
            medley = entry.medley,
            sampleRate = extraMedleyCatalog?.sampleRate ?: 48_000,
            identities = idents,
            packDir = dir,
            extraCatalog = extraMusicCatalog,
        )
        if (resolved == null) {
            _statusBanner.value = _strings.value.get("route_missing_medley_audio")
            return
        }
        val lang = _strings.value.languageTag
        val fallbackTitle = extraMusicCatalog.otherMusic.firstOrNull { it.id == entry.targetId }?.localizedName(lang)
            ?: extraMusicCatalog.sfcCourses.firstOrNull { it.id == entry.targetId }?.localizedName(lang)
            ?: extraMusicCatalog.battleTracks.firstOrNull { it.id == entry.targetId }?.localizedName(lang)
            ?: entry.targetId
        val queueEntry = LinearQueue.Entry(
            key = "extra_medley:${entry.medley.id}",
            title = entry.localizedLabel(lang, fallbackTitle),
            subtitle = _strings.value.get("extra_medley_section_title"),
            durationMs = entry.medley.durationMs,
            artworkName = entry.artwork,
            medleyId = entry.medley.id,
            courseMedley = resolved,
            sourceType = LinearSessionStore.SourceType.MEDLEY,
        )
        startLinearQueue(listOf(queueEntry), 0)
    }

    fun playJukeboxTracks(items: List<JukeboxCatalog.TrackItem>, startIndex: Int, shuffle: Boolean = false) {
        val lang = _strings.value.languageTag
        val gamesById = _jukeboxCatalog.value.games.associateBy { it.id }
        val entries = items.map { item ->
            val gameName = gamesById[item.gameId]?.localizedName(lang) ?: item.gameId
            val artName = item.ostIndex?.let { "t_%03d.webp".format(java.util.Locale.ROOT, it) }
                ?: extraMusicCatalog.jukeboxGameArtwork[item.gameId]
            LinearQueue.Entry(
                key = item.track.key,
                title = item.displayTitle(lang),
                subtitle = gameName,
                gameId = item.gameId,
                gameTitle = gameName,
                arrangement = item.localizedArrangement(lang),
                ostIndex = item.ostIndex,
                durationMs = item.durationMs,
                artworkName = artName,
                assetSha256 = item.track.primary.sha256,
                sourceType = LinearSessionStore.SourceType.JUKEBOX,
                sourceTrackKey = item.track.key,
            )
        }
        queue.setShuffle(shuffle)
        startLinearQueue(entries, startIndex)
    }

    fun enqueueJukeboxTrackNext(item: JukeboxCatalog.TrackItem) {
        val lang = _strings.value.languageTag
        val gameName = _jukeboxCatalog.value.games.firstOrNull { it.id == item.gameId }?.localizedName(lang) ?: item.gameId
        val artName = item.ostIndex?.let { "t_%03d.webp".format(java.util.Locale.ROOT, it) }
            ?: extraMusicCatalog.jukeboxGameArtwork[item.gameId]
        enqueuePlayNext(
            LinearQueue.Entry(
                key = item.track.key,
                title = item.displayTitle(lang),
                subtitle = gameName,
                gameId = item.gameId,
                gameTitle = gameName,
                arrangement = item.localizedArrangement(lang),
                ostIndex = item.ostIndex,
                durationMs = item.durationMs,
                artworkName = artName,
                assetSha256 = item.track.primary.sha256,
                sourceType = LinearSessionStore.SourceType.JUKEBOX,
                sourceTrackKey = item.track.key,
            ),
        )
        _statusBanner.value = _strings.value.get("jukebox_added_next")
    }

    private fun buildJukeboxQueueEntry(
        item: JukeboxCatalog.TrackItem,
        gameName: String,
        subtitleOverride: String? = null,
        uniqueKeyPrefix: String? = null,
    ): LinearQueue.Entry {
        val lang = _strings.value.languageTag
        val artName = item.ostIndex?.let { "t_%03d.webp".format(java.util.Locale.ROOT, it) }
            ?: extraMusicCatalog.jukeboxGameArtwork[item.gameId]
        val baseKey = item.track.key
        return LinearQueue.Entry(
            key = if (uniqueKeyPrefix != null) "$uniqueKeyPrefix:$baseKey" else baseKey,
            title = item.displayTitle(lang),
            subtitle = subtitleOverride ?: gameName,
            gameId = item.gameId,
            gameTitle = gameName,
            arrangement = item.localizedArrangement(lang),
            ostIndex = item.ostIndex,
            durationMs = item.durationMs,
            artworkName = artName,
            assetSha256 = item.track.primary.sha256,
            sourceType = LinearSessionStore.SourceType.JUKEBOX,
            sourceTrackKey = baseKey,
        )
    }

    fun playFreeRoamMode(mode: FreeRoamJukeboxCatalog.FreeRoamMode) {
        _freeRoamMode.value = mode
        val eng = freeRoamEngine ?: return
        val byCode = _jukeboxCatalog.value.allItems.map { it.first }.mapNotNull { t -> t.jukeboxCode?.let { it to t } }.toMap()
        if (byCode.isEmpty()) {
            _statusBanner.value = _strings.value.desktop("status_need_pack")
            return
        }
        val gamesById = _jukeboxCatalog.value.games.associateBy { it.id }
        val lang = _strings.value.languageTag
        val seq = AtomicLong(0L)
        val supplier: () -> LinearQueue.Entry? = {
            val picked = eng.pickNextFreeRoam(mode, byCode.keys)
            val item = picked?.let { byCode[it] }
            item?.let {
                val gName = gamesById[it.gameId]?.localizedName(lang) ?: it.gameId
                buildJukeboxQueueEntry(it, gName, uniqueKeyPrefix = "freeroam:${mode.name}:${seq.incrementAndGet()}")
            }
        }
        val gapMs = freeRoamData?.settings?.freeRunIntervalMs ?: 1_500L
        if (isFreeRoamRadioSession && session.state.value.linear && session.state.value.active) {
            // 1:1 Android: switch Free Roam station seamlessly without cutting the active song.
            dynamicNextSupplier = supplier
            dynamicTargetBuffer = 12
            linearInterTrackGapMs = gapMs
            queue.clearUpcoming()
            topUpDynamicQueueIfNeeded()
            invalidatePreload()
            refreshPreloadIfNeeded()
            _queueSnapshot.value = queue.snapshot()
            return
        }
        val initial = (0 until 12).mapNotNull { supplier() }
        if (initial.isEmpty()) {
            _statusBanner.value = _strings.value.get("player_err_nothing_playable")
            return
        }
        startLinearQueue(
            entries = initial,
            startIndex = 0,
            interTrackGapMs = gapMs,
            dynamicSupplier = supplier,
            targetBuffer = 12,
            freeRoamRadio = true,
        )
    }

    fun playFreeRoamStation(playlistId: String) {
        val eng = freeRoamEngine ?: return
        val byCode = _jukeboxCatalog.value.allItems.map { it.first }.mapNotNull { t -> t.jukeboxCode?.let { it to t } }.toMap()
        if (byCode.isEmpty()) {
            _statusBanner.value = _strings.value.desktop("status_need_pack")
            return
        }
        val mode = when (playlistId) {
            FreeRoamJukeboxCatalog.PLAYLIST_DEFAULT -> FreeRoamJukeboxCatalog.FreeRoamMode.SOLO_DAY
            FreeRoamJukeboxCatalog.PLAYLIST_NIGHT -> FreeRoamJukeboxCatalog.FreeRoamMode.SOLO_NIGHT
            FreeRoamJukeboxCatalog.PLAYLIST_SOLO_ALL -> FreeRoamJukeboxCatalog.FreeRoamMode.SOLO_ALL
            FreeRoamJukeboxCatalog.PLAYLIST_FREEROAM_ONLY -> FreeRoamJukeboxCatalog.FreeRoamMode.FREEROAM_ONLY
            FreeRoamJukeboxCatalog.PLAYLIST_RACE -> FreeRoamJukeboxCatalog.FreeRoamMode.ONLINE_DAY
            FreeRoamJukeboxCatalog.PLAYLIST_RACE_NIGHT -> FreeRoamJukeboxCatalog.FreeRoamMode.ONLINE_NIGHT
            else -> null
        }
        if (mode != null) {
            playFreeRoamMode(mode)
            return
        }
        val pl = freeRoamData?.playlists?.firstOrNull { it.id == playlistId } ?: return
        val pool = pl.slots.filter { it in byCode }
        if (pool.isEmpty()) {
            _statusBanner.value = _strings.value.get("player_err_nothing_playable")
            return
        }
        val gamesById = _jukeboxCatalog.value.games.associateBy { it.id }
        val lang = _strings.value.languageTag
        val seq = AtomicLong(0L)
        val supplier: () -> LinearQueue.Entry? = {
            val code = pool.randomOrNull()
            val item = code?.let { byCode[it] }
            item?.let {
                val gName = gamesById[it.gameId]?.localizedName(lang) ?: it.gameId
                buildJukeboxQueueEntry(it, gName, uniqueKeyPrefix = "station:$playlistId:${seq.incrementAndGet()}")
            }
        }
        val gapMs = freeRoamData?.settings?.freeRunIntervalMs ?: 1_500L
        val initial = (0 until 12).mapNotNull { supplier() }
        if (initial.isEmpty()) {
            _statusBanner.value = _strings.value.get("player_err_nothing_playable")
            return
        }
        startLinearQueue(
            entries = initial,
            startIndex = 0,
            interTrackGapMs = gapMs,
            dynamicSupplier = supplier,
            targetBuffer = 12,
            freeRoamRadio = true,
        )
    }

    fun playExtraMusicItem(
        item: ExtraMusicCatalog.OtherMusicItem,
        bypassVisibility: Boolean = false,
    ) {
        if (!bypassVisibility && !isExtraTrackVisible(item.id)) {
            _statusBanner.value = _strings.value.get("player_blocked_special_locked")
            return
        }
        if (item is ExtraMusicCatalog.OtherMusicItem.InteractiveTitle) {
            openInteractiveTitle(autoStart = true)
            return
        }
        val lang = _strings.value.languageTag
        val subtitle = _strings.value.get("discovery_other")
        val entry = when (item) {
            is ExtraMusicCatalog.OtherMusicItem.LinearAsset -> LinearQueue.Entry(
                key = "extra:${item.id}",
                title = item.localizedName(lang),
                subtitle = subtitle,
                durationMs = item.durationMs,
                artworkName = item.artwork,
                assetSha256 = item.asset.sha256,
                loop = item.asset.loop,
                loopStart = item.asset.loopStart,
                loopEnd = item.asset.loopEnd,
                sourceType = LinearSessionStore.SourceType.EXTRA,
            )
            is ExtraMusicCatalog.OtherMusicItem.OverlaidOpening -> LinearQueue.Entry(
                key = "extra:${item.id}",
                title = item.localizedName(lang),
                subtitle = _strings.value.get("route_opening_badge"),
                durationMs = item.durationMs,
                artworkName = item.artwork,
                overlaidOpening = item,
                sourceType = LinearSessionStore.SourceType.EXTRA,
            )
            is ExtraMusicCatalog.OtherMusicItem.ChainedSequence -> LinearQueue.Entry(
                key = "extra:${item.id}",
                title = item.localizedName(lang),
                subtitle = subtitle,
                durationMs = item.durationMs,
                artworkName = item.artwork,
                chainedSequence = item,
                sourceType = LinearSessionStore.SourceType.EXTRA,
            )
            is ExtraMusicCatalog.OtherMusicItem.InteractiveTitle -> return
        }
        startLinearQueue(listOf(entry), 0)
    }

    fun playSimpleExtraTrack(item: ExtraMusicCatalog.SimpleTrackItem, subtitle: String) {
        if (!isExtraTrackVisible(item.id)) {
            _statusBanner.value = _strings.value.get("player_blocked_special_locked")
            return
        }
        val lang = _strings.value.languageTag
        val entry = LinearQueue.Entry(
            key = "extra:${item.id}",
            title = item.localizedName(lang),
            subtitle = subtitle,
            durationMs = item.durationMs,
            artworkName = item.artwork,
            assetSha256 = item.asset.sha256,
            loop = item.asset.loop,
            loopStart = item.asset.loopStart,
            loopEnd = item.asset.loopEnd,
            sourceType = LinearSessionStore.SourceType.EXTRA,
        )
        startLinearQueue(listOf(entry), 0)
    }

    fun playRouteStops(
        routeTitle: String,
        stops: List<String>,
        edgeConfigs: List<CustomRouteEdgeConfig> = emptyList(),
        loopWholeRoute: Boolean = false,
        roadRuleMode: RoadJukeboxCatalog.RoadMusicRuleMode = RoadJukeboxCatalog.RoadMusicRuleMode.AUTO,
        routeSuiteMode: RoadJukeboxCatalog.RouteSuiteMode = RoadJukeboxCatalog.RouteSuiteMode.GAME_SUITE,
        pureFreeRoamConfig: RoadJukeboxCatalog.PureFreeRoamConfig = RoadJukeboxCatalog.PureFreeRoamConfig(),
        officialKind: OfficialRouteKind? = null,
        officialRouteId: String? = null,
        stopPresetIds: List<String?> = emptyList(),
    ) {
        if (stops.isEmpty()) return
        val dir = _activePackDir.value
        val catalog = _jukeboxCatalog.value
        val byCode = catalog.allItems.map { it.first }.mapNotNull { t -> t.jukeboxCode?.let { it to t } }.toMap()
        val byKey = catalog.allItems.map { it.first }.associateBy { it.track.key }
        val lang = _strings.value.languageTag
        val presetsById = _coursePresets.value.associateBy { it.id }
        val pureFreeRoam = pureFreeRoamConfig.enabled
        val useGameFreeRoamPool = pureFreeRoam && pureFreeRoamConfig.trackPool == RoadJukeboxCatalog.PureFreeRoamTrackPool.GAME_FREE_ROAM
        val effectiveRule = if (roadRuleMode == RoadJukeboxCatalog.RoadMusicRuleMode.AUTO && officialKind == OfficialRouteKind.RALLY) {
            RoadJukeboxCatalog.RoadMusicRuleMode.KNOCKOUT_DIRECT
        } else {
            roadRuleMode
        }
        fun edgeHasExplicitOverride(edgeIdx: Int): Boolean {
            val cfg = edgeConfigs.getOrNull(edgeIdx) ?: return false
            return cfg.musicEnabled && !cfg.selectedJukeboxKey.isNullOrBlank()
        }
        val gapMs = freeRoamData?.settings?.freeRunIntervalMs ?: 1_500L

        // 1:1 Android Pure Free Roam DURATION mode: stream road music per leg and switch legs by configured duration
        if (pureFreeRoam && pureFreeRoamConfig.controlMode == RoadJukeboxCatalog.PureFreeRoamControlMode.DURATION && stops.size >= 2 && byCode.isNotEmpty()) {
            val legs = (0 until stops.lastIndex).map { idx ->
                val from = stops[idx].removeSuffix("_00")
                val to = stops[idx + 1].removeSuffix("_00")
                val cfg = edgeConfigs.getOrNull(idx)
                val durationMs = ((cfg?.freeRoamDurationMinutesOverride ?: pureFreeRoamConfig.defaultMinutesPerLeg).coerceIn(1, 120)) * 60_000L
                Triple(from to to, cfg, durationMs)
            }
            val seq = AtomicLong(0L)
            fun pickForLeg(legIdx: Int): LinearQueue.Entry? {
                val (pair, cfg, _) = legs.getOrNull(legIdx) ?: return null
                val (prev, next) = pair
                val overrideItem = cfg?.selectedJukeboxKey?.let { key ->
                    byKey[key] ?: byKey[key.removePrefix(PlaylistItemRef.PREFIX_JUKEBOX)]
                }
                val roadItem = overrideItem ?: run {
                    val roadCode = when {
                        useGameFreeRoamPool -> freeRoamEngine?.pickNextFreeRoam(pureFreeRoamConfig.freeRoamMode, byCode.keys)
                        effectiveRule == RoadJukeboxCatalog.RoadMusicRuleMode.VS_NIGHT ->
                            freeRoamEngine?.pickNextFreeRoam(FreeRoamJukeboxCatalog.FreeRoamMode.ONLINE_NIGHT, byCode.keys)
                        else -> {
                            val cands = roadPool?.candidatesFor(prev, next).orEmpty().filter { it in byCode }
                            if (cands.isNotEmpty()) freeRoamEngine?.pickGrandPrixEdgeSong(cands) ?: cands.random()
                            else freeRoamEngine?.pickNextFreeRoam(FreeRoamJukeboxCatalog.FreeRoamMode.AUTO_CLOCK, byCode.keys)
                        }
                    }
                    roadCode?.let { byCode[it] }
                } ?: return null
                val sub = "${_strings.value.localizedName(prev)} → ${_strings.value.localizedName(next)}"
                return buildJukeboxQueueEntry(roadItem, sub, subtitleOverride = sub, uniqueKeyPrefix = "pfr-dur:$legIdx:${seq.incrementAndGet()}")
            }
            var activeLegIdx = 0
            val firstEntry = pickForLeg(0)
            if (firstEntry == null) {
                _statusBanner.value = _strings.value.get("route_cannot_play")
                return
            }
            val supplier: () -> LinearQueue.Entry? = { pickForLeg(activeLegIdx) }
            queue.setRepeatMode(if (loopWholeRoute) LinearQueue.RepeatMode.LIST else LinearQueue.RepeatMode.OFF)
            startLinearQueue(
                entries = listOf(firstEntry),
                startIndex = 0,
                interTrackGapMs = gapMs,
                dynamicSupplier = supplier,
                targetBuffer = 2,
            )
            val routeGen = interactiveRequestGen.get()
            pureFreeRoamDurationJob?.cancel()
            pureFreeRoamDurationJob = scope.launch {
                var legElapsedMs = 0L
                var lastWallMs = System.currentTimeMillis()
                while (isActive) {
                    delay(500L)
                    if (routeGen != interactiveRequestGen.get() && !session.state.value.linear) break
                    val nowWall = System.currentTimeMillis()
                    val delta = (nowWall - lastWallMs).coerceIn(0L, 2_000L)
                    lastWallMs = nowWall
                    if (!session.state.value.playing) continue
                    legElapsedMs += delta
                    val legDuration = legs.getOrNull(activeLegIdx)?.third ?: break
                    if (legElapsedMs >= legDuration) {
                        legElapsedMs = 0L
                        val nextIdx = activeLegIdx + 1
                        if (nextIdx < legs.size) {
                            activeLegIdx = nextIdx
                            pickForLeg(activeLegIdx)?.let { nextEntry ->
                                enqueuePlayNext(nextEntry)
                                skipNext()
                            }
                        } else if (loopWholeRoute) {
                            activeLegIdx = 0
                            pickForLeg(0)?.let { nextEntry ->
                                enqueuePlayNext(nextEntry)
                                skipNext()
                            }
                        } else {
                            stopPlayback()
                            break
                        }
                    }
                }
            }
            return
        }

        val entries = mutableListOf<LinearQueue.Entry>()
        val handoverLabel = _strings.value.get("route_handover_outro_next_pre")

        // 1:1 Android: prepend official OverlaidOpening (Grand Prix / Knockout Tour / Special Cup) when available
        if (!pureFreeRoam && dir != null && officialRouteId != null && officialKind != null) {
            val openingId = ExtraMusicCatalog.openingIdForOfficialRoute(officialRouteId, officialKind)
            if (openingId != null && isExtraTrackVisible(openingId)) {
                val opening = extraMusicCatalog.otherMusic
                    .filterIsInstance<ExtraMusicCatalog.OtherMusicItem.OverlaidOpening>()
                    .firstOrNull { it.id == openingId }
                if (opening != null &&
                    File(dir, "audio/${opening.op.sha256}").isFile &&
                    File(dir, "audio/${opening.telop.sha256}").isFile
                ) {
                    entries += LinearQueue.Entry(
                        key = "official:$officialRouteId:opening:${opening.id}",
                        title = opening.localizedName(lang),
                        subtitle = routeTitle,
                        sourceType = LinearSessionStore.SourceType.EXTRA,
                        ostIndex = opening.ostIndex,
                        durationMs = opening.durationMs,
                        artworkName = opening.artwork,
                        overlaidOpening = opening,
                    )
                }
            }
        }

        stops.forEachIndexed { idx, rawCode ->
            val code = rawCode.removeSuffix("_00")
            val prevLegDirect = !pureFreeRoam && idx > 0 &&
                effectiveRule == RoadJukeboxCatalog.RoadMusicRuleMode.KNOCKOUT_DIRECT &&
                !edgeHasExplicitOverride(idx - 1)
            val nextLegDirect = !pureFreeRoam && idx < stops.lastIndex &&
                effectiveRule == RoadJukeboxCatalog.RoadMusicRuleMode.KNOCKOUT_DIRECT &&
                !edgeHasExplicitOverride(idx)

            if (idx > 0 && byCode.isNotEmpty() && !prevLegDirect) {
                val prev = stops[idx - 1].removeSuffix("_00")
                val cfg = edgeConfigs.getOrNull(idx - 1)
                if (cfg == null || cfg.musicEnabled) {
                    val overrideItem = cfg?.selectedJukeboxKey?.let { key ->
                        byKey[key] ?: byKey[key.removePrefix(PlaylistItemRef.PREFIX_JUKEBOX)]
                    }
                    val tracksForLeg = if (pureFreeRoam) {
                        (cfg?.freeRoamTrackCountOverride ?: pureFreeRoamConfig.defaultTracksPerLeg).coerceIn(1, 10)
                    } else 1
                    repeat(tracksForLeg) { legStep ->
                        val roadItem = (if (legStep == 0) overrideItem else null) ?: run {
                            val roadCode = when {
                                useGameFreeRoamPool -> freeRoamEngine?.pickNextFreeRoam(pureFreeRoamConfig.freeRoamMode, byCode.keys)
                                effectiveRule == RoadJukeboxCatalog.RoadMusicRuleMode.VS_NIGHT ->
                                    freeRoamEngine?.pickNextFreeRoam(FreeRoamJukeboxCatalog.FreeRoamMode.ONLINE_NIGHT, byCode.keys)
                                else -> {
                                    val cands = roadPool?.candidatesFor(prev, code).orEmpty().filter { it in byCode }
                                    if (cands.isNotEmpty()) {
                                        freeRoamEngine?.pickGrandPrixEdgeSong(cands) ?: cands.random()
                                    } else {
                                        freeRoamEngine?.pickNextFreeRoam(FreeRoamJukeboxCatalog.FreeRoamMode.AUTO_CLOCK, byCode.keys)
                                    }
                                }
                            }
                            roadCode?.let { byCode[it] }
                        }
                        if (roadItem != null) {
                            val artName = roadItem.ostIndex?.let { "t_%03d.webp".format(java.util.Locale.ROOT, it) }
                                ?: extraMusicCatalog.jukeboxGameArtwork[roadItem.gameId]
                            entries += LinearQueue.Entry(
                                key = "route-road:$prev->$code:$legStep:${roadItem.track.key}",
                                title = roadItem.displayTitle(lang),
                                subtitle = "${_strings.value.localizedName(prev)} → ${_strings.value.localizedName(code)}",
                                durationMs = roadItem.durationMs,
                                artworkName = artName,
                                assetSha256 = roadItem.track.primary.sha256,
                                sourceType = LinearSessionStore.SourceType.JUKEBOX,
                                sourceTrackKey = roadItem.track.key,
                            )
                        }
                    }
                }
            }
            if (!pureFreeRoam) {
                val stopKey = "route:$routeTitle:stop:$idx:$code"
                val explicitPreset = stopPresetIds.getOrNull(idx)?.let { presetsById[it] }
                val customEntry = explicitPreset?.let { preset ->
                    buildPresetEntry(
                        preset = preset,
                        subtitleOverride = routeTitle,
                        keyOverride = stopKey,
                        enableOutgoingHandover = nextLegDirect,
                        enableIncomingHandover = prevLegDirect,
                        handoverSourceLabel = handoverLabel,
                    )
                }
                if (customEntry != null) {
                    entries += customEntry
                } else {
                    val medleysForCourse = courseMedleyCatalog?.forCourse(code).orEmpty()
                    val availableVariants = medleysForCourse.map { it.normalizedSuiteVariant }.toSet()
                    val preferredVariant = RoadJukeboxCatalog.resolveSuiteVariantForStop(
                        officialKind = officialKind,
                        suiteMode = routeSuiteMode,
                        stopIndex = idx,
                        stopCount = stops.size,
                        stageCode = code,
                        roadRuleMode = effectiveRule,
                        availableVariants = availableVariants,
                    )
                    val medley = medleysForCourse.firstOrNull { it.normalizedSuiteVariant.equals(preferredVariant, true) }
                        ?: medleysForCourse.firstOrNull()
                    val medleyEntry = medley?.let {
                        buildMedleyEntry(
                            medley = it,
                            subtitleOverride = routeTitle,
                            keyOverride = stopKey,
                            enableOutgoingHandover = nextLegDirect,
                            enableIncomingHandover = prevLegDirect,
                            handoverSourceLabel = handoverLabel,
                        )
                    }
                    if (medleyEntry != null) {
                        entries += medleyEntry
                    }
                }
            }
        }
        if (entries.isEmpty()) {
            _statusBanner.value = _strings.value.get("route_cannot_play")
            return
        }
        queue.setRepeatMode(if (loopWholeRoute) LinearQueue.RepeatMode.LIST else LinearQueue.RepeatMode.OFF)
        startLinearQueue(entries, 0, interTrackGapMs = if (pureFreeRoam) gapMs else 0L)
    }

    fun playOfficialRoute(
        route: OfficialRoute,
        loopWholeRoute: Boolean = false,
        roadRuleMode: RoadJukeboxCatalog.RoadMusicRuleMode = RoadJukeboxCatalog.RoadMusicRuleMode.AUTO,
        routeSuiteMode: RoadJukeboxCatalog.RouteSuiteMode = RoadJukeboxCatalog.RouteSuiteMode.GAME_SUITE,
        pureFreeRoamConfig: RoadJukeboxCatalog.PureFreeRoamConfig = RoadJukeboxCatalog.PureFreeRoamConfig(),
        edgeConfigs: List<CustomRouteEdgeConfig> = emptyList(),
    ) {
        playRouteStops(
            routeTitle = route.displayName(_strings.value.languageTag),
            stops = route.stops.map { it.stageCode },
            edgeConfigs = edgeConfigs,
            loopWholeRoute = loopWholeRoute,
            roadRuleMode = if (roadRuleMode == RoadJukeboxCatalog.RoadMusicRuleMode.AUTO && route.kind == OfficialRouteKind.RALLY) {
                RoadJukeboxCatalog.RoadMusicRuleMode.KNOCKOUT_DIRECT
            } else roadRuleMode,
            routeSuiteMode = routeSuiteMode,
            pureFreeRoamConfig = pureFreeRoamConfig,
            officialKind = route.kind,
            officialRouteId = route.id,
        )
    }

    fun playCustomRoute(route: CustomRoute) {
        playRouteStops(
            routeTitle = route.name,
            stops = route.stops.map { it.stageCode },
            edgeConfigs = route.edges,
            loopWholeRoute = route.loopWholeRoute,
            roadRuleMode = route.roadRuleMode,
            routeSuiteMode = route.routeSuiteMode,
            pureFreeRoamConfig = route.pureFreeRoamConfig,
            stopPresetIds = route.stops.map { it.presetId },
        )
    }

    fun updateCustomRoute(updated: CustomRoute) {
        scope.launch(Dispatchers.IO) {
            val stamped = updated.copy(updatedAtEpochMs = System.currentTimeMillis())
            val next = _customRoutes.value.map { if (it.id == stamped.id) stamped else it }
            storage.customRouteStore.replaceAll(next)
            _customRoutes.value = next
        }
    }

    private fun buildPresetEntry(
        preset: CoursePreset,
        subtitleOverride: String? = null,
        keyOverride: String? = null,
        enableOutgoingHandover: Boolean = false,
        enableIncomingHandover: Boolean = false,
        nativeTransitionOverride: Boolean? = null,
        handoverSourceLabel: String? = null,
    ): LinearQueue.Entry? {
        val dir = _activePackDir.value ?: return null
        val minf = minfCatalog ?: return null
        val medleys = courseMedleyCatalog ?: return null
        val idents = audioIdentities ?: return null
        val resolver = CourseFlowRecipeBuilder.packSourceResolver(_activeManifest.value, idents, dir, extraMusicCatalog)
        val inventory = CourseFlowRecipeBuilder.inspectCourse(preset.courseCode, minf, medleys, resolver)
        val resolved = CourseFlowRecipeBuilder.compileUserPreset(
            preset = preset,
            inventory = inventory,
            minf = minf,
            resolver = resolver,
            segmentSwitchFadeOutMs = _settings.value.segmentSwitchFadeOutMs,
        ) ?: return null
        val handoverOut = enableOutgoingHandover && resolved.outroHandoverFrame != null
        val enableHandover = handoverOut || enableIncomingHandover
        return LinearQueue.Entry(
            key = keyOverride ?: "preset:${preset.id}",
            title = "${_strings.value.localizedName(preset.courseCode)} · ${preset.name}",
            subtitle = subtitleOverride ?: _strings.value.get("preset_user_title"),
            durationMs = resolved.medley.durationMs,
            courseCode = preset.courseCode,
            presetId = preset.id,
            nativeTransitionEnabled = enableHandover,
            nativeTransitionOverride = nativeTransitionOverride,
            nativeTransitionSourceLabel = if (handoverOut) handoverSourceLabel else null,
            courseMedley = resolved,
            sourceType = LinearSessionStore.SourceType.PRESET,
        )
    }

    private fun buildMedleyEntry(
        medley: CourseMedleyCatalog.Medley,
        subtitleOverride: String? = null,
        keyOverride: String? = null,
        enableOutgoingHandover: Boolean = false,
        enableIncomingHandover: Boolean = false,
        nativeTransitionOverride: Boolean? = null,
        handoverSourceLabel: String? = null,
    ): LinearQueue.Entry? {
        val dir = _activePackDir.value ?: return null
        val idents = audioIdentities ?: return null
        val minf = minfCatalog
        val catalog = courseMedleyCatalog
        val resolved = if (minf != null && catalog != null) {
            val resolver = CourseFlowRecipeBuilder.packSourceResolver(_activeManifest.value, idents, dir, extraMusicCatalog)
            CourseFlowRecipeBuilder.resolvePresetRef(
                courseCode = medley.courseCode,
                presetRef = PresetRefs.forSuiteVariant(medley.normalizedSuiteVariant),
                userPresets = emptyList(),
                minf = minf,
                medleyCatalog = catalog,
                resolver = resolver,
                segmentSwitchFadeOutMs = _settings.value.segmentSwitchFadeOutMs,
            )
        } else {
            null
        } ?: CourseMedleyCompiler.resolveMedley(
            medley = medley,
            sampleRate = courseMedleyCatalog?.sampleRate ?: 48_000,
            identities = idents,
            packDir = dir,
            extraCatalog = extraMusicCatalog,
        ) ?: return null
        val courseTitle = _strings.value.localizedName(medley.courseCode, medley.courseCode)
        val variantLabel = suiteVariantLabel(_strings.value, medley.normalizedSuiteVariant)
        val handoverOut = enableOutgoingHandover && resolved.outroHandoverFrame != null
        val enableHandover = handoverOut || enableIncomingHandover
        return LinearQueue.Entry(
            key = keyOverride ?: "medley:${medley.id}",
            title = "$courseTitle · $variantLabel",
            subtitle = subtitleOverride ?: _strings.value.get("discovery_suite"),
            durationMs = resolved.medley.durationMs,
            courseCode = medley.courseCode,
            medleyId = medley.id,
            nativeTransitionEnabled = enableHandover,
            nativeTransitionOverride = nativeTransitionOverride,
            nativeTransitionSourceLabel = if (handoverOut) handoverSourceLabel else null,
            courseMedley = resolved,
            sourceType = LinearSessionStore.SourceType.MEDLEY,
        )
    }

    fun startLinearQueue(
        entries: List<LinearQueue.Entry>,
        startIndex: Int,
        interTrackGapMs: Long = 0L,
        dynamicSupplier: (() -> LinearQueue.Entry?)? = null,
        targetBuffer: Int = 12,
        freeRoamRadio: Boolean = false,
    ) {
        pureFreeRoamDurationJob?.cancel()
        pureFreeRoamDurationJob = null
        gapJob?.cancel()
        gapJob = null
        invalidatePreload()
        linearInterTrackGapMs = interTrackGapMs
        dynamicNextSupplier = dynamicSupplier
        dynamicTargetBuffer = targetBuffer
        isFreeRoamRadioSession = freeRoamRadio
        val first = queue.startSession(entries, startIndex) ?: return
        topUpDynamicQueueIfNeeded()
        _queueSnapshot.value = queue.snapshot()
        openLinearEntry(first)
    }

    private fun cancelActiveSeek() {
        seekEpoch.incrementAndGet()
        seekJob?.cancel()
        seekJob = null
        pendingSeekLocalFrame = null
    }

    private fun yieldLinearSessionForInteractive() {
        cancelActiveSeek()
        gapJob?.cancel()
        gapJob = null
        pureFreeRoamDurationJob?.cancel()
        pureFreeRoamDurationJob = null
        dynamicNextSupplier = null
        isFreeRoamRadioSession = false
        linearInterTrackGapMs = 0L
        activeChainWindows = emptyList()
        activeChainIndex = 0
        activeBaseFrames = 0L
        activeHasLoopPoints = false
        activeLoopStart = -1L
        activeLoopEnd = -1L
        invalidatePreload()
        queue.clear()
        _queueSnapshot.value = queue.snapshot()
    }

    private fun topUpDynamicQueueIfNeeded() {
        val supplier = dynamicNextSupplier ?: return
        val target = dynamicTargetBuffer.coerceAtLeast(2)
        val missing = (target - queue.snapshot().upNext.size).coerceAtLeast(0)
        if (missing <= 0) return
        val batch = mutableListOf<LinearQueue.Entry>()
        repeat(missing) {
            val next = supplier() ?: return@repeat
            batch += next
        }
        if (batch.isNotEmpty()) {
            queue.enqueueEndBatch(batch)
        }
    }

    private fun invalidateChainIfHeadChanged(): Boolean {
        val expectedNextKey = activeChainWindows.getOrNull(activeChainIndex + 1)?.entryKey
        val current = queue.snapshot().current
        val firstUpcomingKey = queue.peekNextEntries(1).firstOrNull()?.key
        if (activeChainWindows.isNotEmpty() && current != null && firstUpcomingKey != expectedNextKey) {
            val pos = session.state.value.positionFrames.coerceAtLeast(0L)
            activeChainWindows = emptyList()
            activeChainIndex = 0
            invalidatePreload()
            openLinearEntry(current, initialSeekFrames = pos, allowChaining = false)
            return true
        }
        return false
    }

    fun enqueuePlayNext(entry: LinearQueue.Entry) {
        queue.enqueueNext(entry)
        if (!invalidateChainIfHeadChanged()) {
            refreshPreloadIfNeeded()
        }
        _queueSnapshot.value = queue.snapshot()
    }

    fun jumpToQueueEntry(entryKey: String) {
        val snap = queue.snapshot()
        val tempIdx = snap.tempQueue.indexOfFirst { it.key == entryKey }
        if (tempIdx >= 0) {
            val chosen = queue.jumpToTemp(tempIdx) ?: return
            _queueSnapshot.value = queue.snapshot()
            openLinearEntry(chosen)
            return
        }
        val upIdx = snap.upNext.indexOfFirst { it.key == entryKey }
        if (upIdx >= 0) {
            val chosen = queue.jumpToUpcoming(upIdx) ?: return
            _queueSnapshot.value = queue.snapshot()
            openLinearEntry(chosen)
        }
    }

    fun clearQueue() {
        pureFreeRoamDurationJob?.cancel()
        pureFreeRoamDurationJob = null
        gapJob?.cancel()
        gapJob = null
        dynamicNextSupplier = null
        isFreeRoamRadioSession = false
        linearInterTrackGapMs = 0L
        invalidatePreload()
        queue.clear()
        _queueSnapshot.value = queue.snapshot()
        stopPlayback()
    }

    fun toggleShuffle() {
        queue.setShuffle(!queue.shuffle)
        if (!invalidateChainIfHeadChanged()) {
            refreshPreloadIfNeeded()
        }
        _queueSnapshot.value = queue.snapshot()
    }

    fun cycleRepeatMode() {
        val nextMode = queue.repeatMode.next()
        queue.setRepeatMode(nextMode)
        val current = queue.snapshot().current
        val st = session.state.value
        val aFrame = _abLoopStartFrame.value
        val bFrame = _abLoopEndFrame.value
        if (aFrame != null && bFrame != null && bFrame > aFrame) {
            refreshPreloadIfNeeded()
            _queueSnapshot.value = queue.snapshot()
            return
        }
        if (st.linear && st.active && supportsNativeAbLoop(current)) {
            val single = nextMode == LinearQueue.RepeatMode.SINGLE
            if (activeHasLoopPoints) {
                if (single) {
                    session.setLinearFadeWindow(-1L, 0L, activeBaseFrames)
                } else {
                    val sr = st.sampleRate.takeIf { it > 0 } ?: 48_000
                    val timing = NonInteractiveLoopPolicy.computeEffectiveFrames(
                        baseFrames = activeBaseFrames,
                        loopStart = activeLoopStart,
                        loopEnd = activeLoopEnd,
                        hasLoop = true,
                        sampleRate = sr,
                        config = _settings.value.loopPolicy,
                    )
                    val curTransport = session.currentTransportFrame()
                    val sourcePos = session.currentLinearSourceFrame()
                    session.setLinearFadeWindow(timing.totalFrames, timing.fadeOutFrames, timing.totalFrames)
                    if (curTransport >= timing.fadeStartFrame && sourcePos != null) {
                        val rebased = sourcePos.coerceIn(0L, (timing.totalFrames - 1L).coerceAtLeast(0L))
                        seekLinearLocalFrame(rebased)
                    }
                }
            } else {
                session.setLinearRepeat(single, activeLoopStart, activeLoopEnd)
            }
        } else if (nextMode == LinearQueue.RepeatMode.SINGLE && activeChainWindows.isNotEmpty() && current != null) {
            val pos = st.positionFrames.coerceAtLeast(0L)
            activeChainWindows = emptyList()
            activeChainIndex = 0
            invalidatePreload()
            openLinearEntry(current, initialSeekFrames = pos, allowChaining = false)
            _queueSnapshot.value = queue.snapshot()
            return
        }
        refreshPreloadIfNeeded()
        _queueSnapshot.value = queue.snapshot()
    }

    private fun supportsNativeAbLoop(entry: LinearQueue.Entry?): Boolean =
        entry != null &&
            entry.overlaidOpening == null &&
            entry.chainedSequence == null &&
            entry.courseMedley == null &&
            activeChainWindows.isEmpty()

    private fun applyNativeRepeatForCurrentState() {
        val current = queue.snapshot().current
        val st = session.state.value
        if (!st.linear || !st.active || !supportsNativeAbLoop(current)) return
        val a = _abLoopStartFrame.value
        val b = _abLoopEndFrame.value
        if (a != null && b != null && b > a) {
            if (activeHasLoopPoints) {
                session.setLinearFadeWindow(-1L, 0L, st.totalFrames.coerceAtLeast(activeBaseFrames))
            }
            session.setLinearRepeat(true, a, b)
            return
        }
        val single = queue.repeatMode == LinearQueue.RepeatMode.SINGLE
        if (activeHasLoopPoints) {
            session.setLinearRepeat(true, activeLoopStart, activeLoopEnd)
            if (single) {
                session.setLinearFadeWindow(-1L, 0L, activeBaseFrames)
            } else {
                val sr = st.sampleRate.takeIf { it > 0 } ?: 48_000
                val timing = NonInteractiveLoopPolicy.computeEffectiveFrames(
                    baseFrames = activeBaseFrames,
                    loopStart = activeLoopStart,
                    loopEnd = activeLoopEnd,
                    hasLoop = true,
                    sampleRate = sr,
                    config = _settings.value.loopPolicy,
                )
                session.setLinearFadeWindow(timing.totalFrames, timing.fadeOutFrames, timing.totalFrames)
            }
        } else {
            session.setLinearRepeat(single, activeLoopStart, activeLoopEnd)
        }
    }

    private fun applyLiveNonInteractiveLoopConfig(config: NonInteractiveLoopConfig) {
        val current = queue.snapshot().current
        val st = session.state.value
        val single = queue.repeatMode == LinearQueue.RepeatMode.SINGLE
        val hasAb = _abLoopStartFrame.value != null && _abLoopEndFrame.value != null
        if (st.linear && st.active && supportsNativeAbLoop(current) && activeHasLoopPoints && !single && !hasAb) {
            val sr = st.sampleRate.takeIf { it > 0 } ?: 48_000
            val timing = NonInteractiveLoopPolicy.computeEffectiveFrames(
                baseFrames = activeBaseFrames,
                loopStart = activeLoopStart,
                loopEnd = activeLoopEnd,
                hasLoop = true,
                sampleRate = sr,
                config = config,
            )
            val currentPos = session.currentTransportFrame()
            session.setLinearFadeWindow(timing.totalFrames, timing.fadeOutFrames, timing.totalFrames)
            if (currentPos >= timing.totalFrames) {
                val targetPos = timing.fadeStartFrame.coerceIn(0L, (timing.totalFrames - 1L).coerceAtLeast(0L))
                seekLinearLocalFrame(targetPos)
            }
        }
        invalidatePreload()
        refreshPreloadIfNeeded()
    }

    private fun invalidatePreload() {
        preloadGen.incrementAndGet()
        preloadJob?.cancel()
        preloadJob = null
        val stale = preparedNext
        preparedNext = null
        if (stale != null) {
            scope.launch(NonCancellable + Dispatchers.IO) { stale.prepared.discard() }
        }
    }

    private fun refreshPreloadIfNeeded() {
        if (!session.state.value.linear || !session.state.value.active) return
        val singleLoop = queue.repeatMode == LinearQueue.RepeatMode.SINGLE
        val expectedTarget = if (singleLoop) {
            queue.snapshot().current?.takeIf { !supportsNativeAbLoop(it) }
        } else {
            queue.peekNextEntries(1).firstOrNull()
        }
        val curPreload = preparedNext
        if (curPreload != null) {
            val chainValid = if (curPreload.chainWindows.isEmpty()) {
                true
            } else if (singleLoop || expectedTarget == null) {
                false
            } else {
                val expectedChain = LinearHandoverPlanner.collectChainEntries(
                    expectedTarget,
                    queue.peekNextEntries(LinearHandoverPlanner.MAX_CHAIN_SEGMENTS).drop(1),
                ).map { it.key }
                expectedChain == curPreload.chainKeys
            }
            if (expectedTarget != null &&
                curPreload.entryKey == expectedTarget.key &&
                curPreload.singleLoop == singleLoop &&
                curPreload.loopConfig == _settings.value.loopPolicy &&
                chainValid
            ) {
                return
            }
            invalidatePreload()
        }
        schedulePreloadNext(interactiveRequestGen.get())
    }

    private fun consumePreparedIfMatching(
        entry: LinearQueue.Entry,
        initialSeekFrames: Long,
        allowChaining: Boolean,
    ): PreparedNextEntry? {
        if (initialSeekFrames != 0L) {
            invalidatePreload()
            return null
        }
        val cand = preparedNext ?: return null
        val singleLoop = queue.repeatMode == LinearQueue.RepeatMode.SINGLE
        if (cand.entryKey != entry.key ||
            cand.singleLoop != singleLoop ||
            cand.loopConfig != _settings.value.loopPolicy
        ) {
            invalidatePreload()
            return null
        }
        val canChain = allowChaining &&
            !singleLoop &&
            entry.courseMedley != null &&
            PlaybackTimers.sleepState.value.mode != SleepTimerMode.AFTER_CURRENT_TRACK
        if (cand.chainWindows.isNotEmpty()) {
            val expectedKeys = if (canChain) {
                LinearHandoverPlanner.collectChainEntries(
                    entry,
                    queue.peekNextEntries(LinearHandoverPlanner.MAX_CHAIN_SEGMENTS - 1),
                ).map { it.key }
            } else emptyList()
            if (expectedKeys != cand.chainKeys) {
                invalidatePreload()
                return null
            }
        } else if (canChain) {
            val chainEntries = LinearHandoverPlanner.collectChainEntries(
                entry,
                queue.peekNextEntries(LinearHandoverPlanner.MAX_CHAIN_SEGMENTS - 1),
            )
            if (chainEntries.size >= 2) {
                invalidatePreload()
                return null
            }
        }
        preparedNext = null
        preloadGen.incrementAndGet()
        preloadJob?.cancel()
        preloadJob = null
        return cand
    }

    private fun schedulePreloadNext(reqGen: Long) {
        val dir = _activePackDir.value ?: return
        if (session.uninterruptible) return
        if (PlaybackTimers.sleepState.value.mode == SleepTimerMode.AFTER_CURRENT_TRACK) return
        if (activeChainWindows.isNotEmpty() && activeChainIndex < activeChainWindows.lastIndex) return
        val singleLoop = queue.repeatMode == LinearQueue.RepeatMode.SINGLE
        val loopCfg = _settings.value.loopPolicy
        val nextEntry = if (singleLoop) {
            val current = queue.snapshot().current ?: return
            if (supportsNativeAbLoop(current)) return
            current
        } else {
            queue.peekNextEntries(1).firstOrNull() ?: return
        }
        if (nextEntry.key.contains("special_cup_appears", ignoreCase = true)) return
        if (preparedNext?.entryKey == nextEntry.key &&
            preparedNext?.singleLoop == singleLoop &&
            preparedNext?.loopConfig == loopCfg
        ) return
        val upcomingAfterNext = if (singleLoop) emptyList() else queue.peekNextEntries(LinearHandoverPlanner.MAX_CHAIN_SEGMENTS).drop(1)
        val chainEntries = if (!singleLoop && nextEntry.courseMedley != null) {
            LinearHandoverPlanner.collectChainEntries(nextEntry, upcomingAfterNext)
        } else emptyList()
        val myPreload = preloadGen.incrementAndGet()
        preloadJob?.cancel()
        preloadJob = scope.launch {
            delay(200L)
            if (!isActive || reqGen != interactiveRequestGen.get() || myPreload != preloadGen.get()) return@launch
            val built = withContext(Dispatchers.IO) {
                runCatching { prepareLinearOffMain(nextEntry, chainEntries, dir, singleLoop, loopCfg) }.getOrNull()
            } ?: return@launch
            if (!isActive || reqGen != interactiveRequestGen.get() || myPreload != preloadGen.get()) {
                withContext(NonCancellable + Dispatchers.IO) { built.prepared.discard() }
                return@launch
            }
            val old = preparedNext
            preparedNext = built
            if (old != null) {
                withContext(NonCancellable + Dispatchers.IO) { old.prepared.discard() }
            }
        }
    }

    private fun prepareLinearOffMain(
        entry: LinearQueue.Entry,
        chainEntries: List<LinearQueue.Entry>,
        dir: File,
        singleLoop: Boolean,
        loopCfg: NonInteractiveLoopConfig,
    ): PreparedNextEntry? {
        if (entry.overlaidOpening != null) {
            val op = entry.overlaidOpening!!
            val opBytes = File(dir, "audio/${op.op.sha256}").readBytes()
            val telopBytes = File(dir, "audio/${op.telop.sha256}").readBytes()
            val compiled = ExtraInteractiveCompilers.compileOverlaidOpeningGraph(op, opBytes, telopBytes)
            val prep = session.prepareFlow(
                title = entry.title,
                packet = compiled.packet,
                assets = compiled.assets,
                frames = compiled.totalFrames,
                startSegment = 100,
                streamed = true,
                linear = true,
            )
            return (prep as? PlaybackSession.PrepareResult.Ok)?.let {
                PreparedNextEntry(entry.key, emptyList(), singleLoop, loopCfg, it.prepared, compiled.totalFrames, compiled.totalFrames, op.op.sampleRate)
            }
        }
        if (entry.chainedSequence != null) {
            val ch = entry.chainedSequence!!
            val bytesMap = ch.parts.associate { it.asset.stem to File(dir, "audio/${it.asset.sha256}").readBytes() }
            val compiled = ExtraInteractiveCompilers.compileChainedSequenceGraph(ch, bytesMap)
            val sr = ch.parts.firstOrNull()?.asset?.sampleRate ?: 48_000
            val prep = session.prepareFlow(
                title = entry.title,
                packet = compiled.packet,
                assets = compiled.assets,
                frames = compiled.totalFrames,
                startSegment = 100,
                streamed = true,
                linear = true,
            )
            return (prep as? PlaybackSession.PrepareResult.Ok)?.let {
                PreparedNextEntry(entry.key, emptyList(), singleLoop, loopCfg, it.prepared, compiled.totalFrames, compiled.totalFrames, sr)
            }
        }
        if (entry.courseMedley != null) {
            if (!singleLoop && chainEntries.size >= 2) {
                val (filesByStem, fallbackBytes) = resolveMedleyStemsOnDisk(
                    chainEntries.flatMap { item -> item.courseMedley?.stemDigests?.entries?.map { it.key to it.value }.orEmpty() },
                    dir,
                )
                val pairs = chainEntries.map { item -> item.key to item.courseMedley!! }
                val chain = CourseMedleyChainCompiler.compileChainFromFiles(pairs, filesByStem, fallbackBytes)
                val chainSeekLimit = chain.windows.lastOrNull()?.let { it.originTransportFrame + it.displayTotalFrames } ?: chain.firstTotalFrames
                val prep = session.prepareFlowFromFiles(
                    title = entry.title,
                    packet = chain.packet,
                    assets = chain.assets,
                    frames = chain.firstTotalFrames,
                    startSegment = 100,
                    streamed = true,
                    autoAdvance = chain.autoAdvance,
                    prequeueInitial = true,
                    linear = true,
                    seekLimitFrames = chainSeekLimit,
                )
                return (prep as? PlaybackSession.PrepareResult.Ok)?.let {
                    PreparedNextEntry(
                        entryKey = entry.key,
                        chainKeys = chainEntries.map { c -> c.key },
                        singleLoop = false,
                        loopConfig = loopCfg,
                        prepared = it.prepared,
                        totalFrames = chain.firstTotalFrames,
                        baseFrames = chain.firstTotalFrames,
                        sampleRate = chain.sampleRate,
                        chainWindows = chain.windows,
                    )
                }
            }
            val resolved = entry.courseMedley!!
            val (files, fallbackBytes) = resolveMedleyStemsOnDisk(resolved.stemDigests.entries.map { it.key to it.value }, dir)
            val compiled = CourseMedleyCompiler.compileGraphFromFiles(
                medley = resolved.medley,
                sampleRate = resolved.sampleRate,
                filesByStem = files,
                knownDigestsHex = resolved.stemDigests,
                fallbackBytesByStem = fallbackBytes,
            )
            val prep = session.prepareFlowFromFiles(
                title = entry.title,
                packet = compiled.packet,
                assets = compiled.assets,
                frames = compiled.totalFrames,
                startSegment = 100,
                streamed = true,
                linear = true,
            )
            return (prep as? PlaybackSession.PrepareResult.Ok)?.let {
                PreparedNextEntry(entry.key, emptyList(), singleLoop, loopCfg, it.prepared, compiled.totalFrames, compiled.totalFrames, resolved.sampleRate)
            }
        }
        val sha = entry.assetSha256 ?: return null
        val file = File(dir, "audio/$sha")
        if (!file.isFile) return null
        val header = (BwavHeader.readFile(file) as? BwavHeader.Result.Ok)?.info
        val baseFrames = header?.frames?.toLong() ?: (entry.durationMs * 48L).coerceAtLeast(48_000L)
        val sr = header?.sampleRate ?: 48_000
        val loopStart = entry.loopStart ?: header?.loopStart?.toLong()
        val loopEnd = entry.loopEnd ?: header?.loopEnd?.toLong()
        val hasLoopPoints = NonInteractiveLoopPolicy.hasValidLoopPoints(
            baseFrames = baseFrames,
            loopStart = loopStart,
            loopEnd = loopEnd,
            hasLoop = entry.loop || (loopStart != null && loopEnd != null),
        )
        val timing = if (hasLoopPoints && !singleLoop) {
            NonInteractiveLoopPolicy.computeEffectiveFrames(
                baseFrames = baseFrames,
                loopStart = loopStart,
                loopEnd = loopEnd,
                hasLoop = true,
                sampleRate = sr,
                config = loopCfg,
            )
        } else null
        val total = timing?.totalFrames ?: baseFrames
        val prep = session.prepareLinearFile(
            title = entry.title,
            file = file,
            assetId = sha,
            frames = baseFrames,
            loop = singleLoop || hasLoopPoints,
            streamed = true,
            loopStart = loopStart,
            loopEnd = loopEnd,
            fadeEndFrames = timing?.totalFrames ?: -1L,
            fadeOutFrames = timing?.fadeOutFrames ?: 0L,
            displayTotalFrames = total,
        )
        return (prep as? PlaybackSession.PrepareResult.Ok)?.let {
            PreparedNextEntry(
                entryKey = entry.key,
                chainKeys = emptyList(),
                singleLoop = singleLoop,
                loopConfig = loopCfg,
                prepared = it.prepared,
                totalFrames = total,
                baseFrames = baseFrames,
                sampleRate = sr,
                hasLoopPoints = hasLoopPoints,
                loopStart = loopStart ?: -1L,
                loopEnd = loopEnd ?: -1L,
            )
        }
    }

    private fun resolveMedleyStemsOnDisk(
        stemDigests: List<Pair<String, String>>,
        packDir: File,
    ): Pair<Map<String, File>, Map<String, ByteArray>> {
        val files = linkedMapOf<String, File>()
        val fallbackBytes = linkedMapOf<String, ByteArray>()
        for ((stem, sha) in stemDigests) {
            if (stem in files || stem in fallbackBytes) continue
            val diskFile = File(packDir, "audio/$sha")
            if (diskFile.isFile) {
                files[stem] = diskFile
            } else if (stem.equals("BGM_Seq_FinalLapFF", ignoreCase = true)) {
                loadFinalLapFanfareBytes(packDir)?.let { fallbackBytes[stem] = it }
            }
        }
        return files to fallbackBytes
    }

    private fun handleChainSegmentAdvanced(segmentId: Int) {
        if (PlaybackTimers.engine.consumeAfterCurrentTrackOnNaturalEnd()) {
            activeChainWindows = emptyList()
            activeChainIndex = 0
            stopPlayback()
            return
        }
        val windows = activeChainWindows
        val winIdx = windows.indexOfFirst { it.segmentId == segmentId }
        if (winIdx <= activeChainIndex || winIdx !in windows.indices) return
        val targetWindow = windows[winIdx]
        val advanced = queue.advanceSilentForHandover(targetWindow.entryKey)
        if (advanced == null) {
            activeChainWindows = emptyList()
            activeChainIndex = 0
            handleNaturalTrackEnd()
            return
        }
        activeChainIndex = winIdx
        clearAbLoop()
        session.updateLinearWindow(
            title = advanced.title,
            totalFrames = targetWindow.displayTotalFrames,
            transportOriginFrames = targetWindow.originTransportFrame,
            artworkName = advanced.artworkName,
            courseCode = advanced.courseCode,
            subtitle = advanced.subtitle,
        )
        activeTrackKey = advanced.key
        activeTrackSha = advanced.assetSha256
        activeCourseCode = advanced.courseCode
        activeSubtitle = advanced.subtitle
        activeArtworkCandidates = when {
            !advanced.artworkName.isNullOrBlank() -> listOf(advanced.artworkName!!, "album.webp")
            !advanced.courseCode.isNullOrBlank() -> DesktopArtworkCache.courseCoverCandidates(advanced.courseCode)
            else -> listOf("album.webp", "album.png")
        }
        _queueSnapshot.value = queue.snapshot()
        recordPlayStat(advanced.key)
        advanced.courseCode?.let { recordRecentCourse(it) }
        if (winIdx == windows.lastIndex) {
            schedulePreloadNext(interactiveRequestGen.get())
        }
    }

    private fun openLinearEntry(
        entry: LinearQueue.Entry,
        initialSeekFrames: Long = 0L,
        allowChaining: Boolean = true,
        flushOutput: Boolean = true,
    ) {
        val dir = _activePackDir.value ?: return
        cancelActiveSeek()
        gapJob?.cancel()
        gapJob = null
        clearInteractiveState()
        clearAbLoop()
        activeChainWindows = emptyList()
        activeChainIndex = 0
        val reqId = interactiveRequestGen.incrementAndGet()

        val preloadedHit = consumePreparedIfMatching(entry, initialSeekFrames, allowChaining)
        if (preloadedHit != null) {
            activeBaseFrames = preloadedHit.baseFrames
            activeHasLoopPoints = preloadedHit.hasLoopPoints
            activeLoopStart = preloadedHit.loopStart
            activeLoopEnd = preloadedHit.loopEnd
            activeChainWindows = preloadedHit.chainWindows
            activeChainIndex = 0
            activeTrackKey = entry.key
            activeTrackSha = entry.assetSha256
            activeCourseCode = entry.courseCode
            activeSubtitle = entry.subtitle
            activeArtworkCandidates = when {
                !entry.artworkName.isNullOrBlank() -> listOf(entry.artworkName!!, "album.webp")
                !entry.courseCode.isNullOrBlank() -> DesktopArtworkCache.courseCoverCandidates(entry.courseCode)
                else -> listOf("album.webp", "album.png")
            }
            session.commitPrepared(preloadedHit.prepared, flushOutput = flushOutput)
            _queueSnapshot.value = queue.snapshot()
            recordPlayStat(entry.key)
            entry.courseCode?.let { recordRecentCourse(it) }
            schedulePreloadNext(reqId)
            return
        }

        val singleLoop = queue.repeatMode == LinearQueue.RepeatMode.SINGLE
        val canChain = allowChaining &&
            !singleLoop &&
            entry.courseMedley != null &&
            PlaybackTimers.sleepState.value.mode != SleepTimerMode.AFTER_CURRENT_TRACK
        val chainEntries = if (canChain) {
            LinearHandoverPlanner.collectChainEntries(
                entry,
                queue.peekNextEntries(LinearHandoverPlanner.MAX_CHAIN_SEGMENTS - 1),
            )
        } else {
            emptyList()
        }

        scope.launch(Dispatchers.IO) {
            var compiledChainWindows: List<CourseMedleyChainCompiler.SegmentWindow> = emptyList()
            var preparedBaseFrames = 0L
            var preparedHasLoop = false
            var preparedLoopStart = -1L
            var preparedLoopEnd = -1L
            val prep = when {
                entry.courseMedley != null && chainEntries.size >= 2 -> {
                    val (filesByStem, fallbackBytes) = resolveMedleyStemsOnDisk(
                        chainEntries.flatMap { item ->
                            item.courseMedley?.stemDigests?.entries?.map { it.key to it.value }.orEmpty()
                        },
                        dir,
                    )
                    val pairs = chainEntries.map { item -> item.key to item.courseMedley!! }
                    val chain = runCatching {
                        CourseMedleyChainCompiler.compileChainFromFiles(pairs, filesByStem, fallbackBytes)
                    }.getOrElse {
                        _statusBanner.value = "${_strings.value.get("player_err_prepare_flow")}: ${it.message}"
                        return@launch
                    }
                    compiledChainWindows = chain.windows
                    val maxChainSeek = chain.windows.firstOrNull()?.handoverExitFrame?.minus(1L)?.coerceAtLeast(0L)
                        ?: (chain.firstTotalFrames - 1L).coerceAtLeast(0L)
                    val clampedSeek = initialSeekFrames.coerceIn(0L, maxChainSeek)
                    val chainSeekLimit = chain.windows.lastOrNull()
                        ?.let { it.originTransportFrame + it.displayTotalFrames }
                        ?: chain.firstTotalFrames
                    session.prepareFlowFromFiles(
                        title = entry.title,
                        packet = chain.packet,
                        assets = chain.assets,
                        frames = chain.firstTotalFrames,
                        startSegment = 100,
                        streamed = true,
                        autoAdvance = chain.autoAdvance,
                        prequeueInitial = clampedSeek == 0L,
                        linear = true,
                        initialSeekFrames = clampedSeek,
                        seekLimitFrames = chainSeekLimit,
                    )
                }
                entry.courseMedley != null -> {
                    val resolved = entry.courseMedley!!
                    val (files, fallbackBytes) = resolveMedleyStemsOnDisk(
                        resolved.stemDigests.entries.map { it.key to it.value },
                        dir,
                    )
                    val compiled = runCatching {
                        CourseMedleyCompiler.compileGraphFromFiles(
                            medley = resolved.medley,
                            sampleRate = resolved.sampleRate,
                            filesByStem = files,
                            knownDigestsHex = resolved.stemDigests,
                            fallbackBytesByStem = fallbackBytes,
                        )
                    }.getOrElse {
                        _statusBanner.value = "${_strings.value.get("player_err_prepare_flow")}: ${it.message}"
                        return@launch
                    }
                    session.prepareFlowFromFiles(
                        title = entry.title,
                        packet = compiled.packet,
                        assets = compiled.assets,
                        frames = compiled.totalFrames,
                        startSegment = 100,
                        streamed = true,
                        linear = true,
                        initialSeekFrames = initialSeekFrames.coerceIn(0L, (compiled.totalFrames - 1L).coerceAtLeast(0L)),
                    )
                }
                entry.overlaidOpening != null -> {
                    val op = entry.overlaidOpening!!
                    val opBytes = File(dir, "audio/${op.op.sha256}").readBytes()
                    val telopBytes = File(dir, "audio/${op.telop.sha256}").readBytes()
                    val compiled = ExtraInteractiveCompilers.compileOverlaidOpeningGraph(op, opBytes, telopBytes)
                    session.prepareFlow(
                        title = entry.title,
                        packet = compiled.packet,
                        assets = compiled.assets,
                        frames = compiled.totalFrames,
                        startSegment = 100,
                        streamed = true,
                        linear = true,
                    )
                }
                entry.chainedSequence != null -> {
                    val ch = entry.chainedSequence!!
                    val bytesMap = ch.parts.associate { it.asset.stem to File(dir, "audio/${it.asset.sha256}").readBytes() }
                    val compiled = ExtraInteractiveCompilers.compileChainedSequenceGraph(ch, bytesMap)
                    session.prepareFlow(
                        title = entry.title,
                        packet = compiled.packet,
                        assets = compiled.assets,
                        frames = compiled.totalFrames,
                        startSegment = 100,
                        streamed = true,
                        linear = true,
                    )
                }
                else -> {
                    val sha = entry.assetSha256 ?: return@launch
                    val file = File(dir, "audio/$sha")
                    if (!file.isFile) {
                        _statusBanner.value = _strings.value.get("player_err_no_pack_track")
                        return@launch
                    }
                    val header = (BwavHeader.readFile(file) as? BwavHeader.Result.Ok)?.info
                    val baseFrames = header?.frames?.toLong() ?: ((entry.durationMs * 48L).coerceAtLeast(48_000L))
                    val sr = header?.sampleRate ?: 48_000
                    val loopStart = entry.loopStart ?: header?.loopStart?.toLong()
                    val loopEnd = entry.loopEnd ?: header?.loopEnd?.toLong()
                    val hasLoopPoints = NonInteractiveLoopPolicy.hasValidLoopPoints(
                        baseFrames = baseFrames,
                        loopStart = loopStart,
                        loopEnd = loopEnd,
                        hasLoop = entry.loop || (loopStart != null && loopEnd != null),
                    )
                    val singleLoop = queue.repeatMode == LinearQueue.RepeatMode.SINGLE
                    val timing = if (hasLoopPoints && !singleLoop) {
                        NonInteractiveLoopPolicy.computeEffectiveFrames(
                            baseFrames = baseFrames,
                            loopStart = loopStart,
                            loopEnd = loopEnd,
                            hasLoop = true,
                            sampleRate = sr,
                            config = _settings.value.loopPolicy,
                        )
                    } else null
                    val total = timing?.totalFrames ?: baseFrames
                    preparedBaseFrames = baseFrames
                    preparedHasLoop = hasLoopPoints
                    preparedLoopStart = loopStart ?: -1L
                    preparedLoopEnd = loopEnd ?: -1L
                    val clampedSeek = initialSeekFrames.coerceIn(0L, (total - 1L).coerceAtLeast(0L))
                    session.prepareLinearFile(
                        title = entry.title,
                        file = file,
                        assetId = sha,
                        frames = baseFrames,
                        loop = singleLoop || hasLoopPoints,
                        streamed = true,
                        loopStart = loopStart,
                        loopEnd = loopEnd,
                        initialSeekFrames = clampedSeek,
                        fadeEndFrames = timing?.totalFrames ?: -1L,
                        fadeOutFrames = timing?.fadeOutFrames ?: 0L,
                        displayTotalFrames = total,
                    )
                }
            }

            if (reqId != interactiveRequestGen.get()) {
                if (prep is PlaybackSession.PrepareResult.Ok) prep.prepared.discard()
                return@launch
            }
            if (prep is PlaybackSession.PrepareResult.Ok) {
                activeBaseFrames = preparedBaseFrames
                activeHasLoopPoints = preparedHasLoop
                activeLoopStart = preparedLoopStart
                activeLoopEnd = preparedLoopEnd
                activeChainWindows = compiledChainWindows
                activeChainIndex = 0
                activeTrackKey = entry.key
                activeTrackSha = entry.assetSha256
                activeCourseCode = entry.courseCode
                activeSubtitle = entry.subtitle
                activeArtworkCandidates = when {
                    !entry.artworkName.isNullOrBlank() -> listOf(entry.artworkName!!, "album.webp")
                    !entry.courseCode.isNullOrBlank() -> DesktopArtworkCache.courseCoverCandidates(entry.courseCode)
                    else -> listOf("album.webp", "album.png")
                }
                session.commitPrepared(prep.prepared, flushOutput = flushOutput)
                _queueSnapshot.value = queue.snapshot()
                recordPlayStat(entry.key)
                entry.courseCode?.let { recordRecentCourse(it) }
                schedulePreloadNext(reqId)
            } else if (prep is PlaybackSession.PrepareResult.Failed) {
                _statusBanner.value = prep.reason
            }
        }
    }

    private fun clearInteractiveState() {
        interactiveRequestGen.incrementAndGet()
        activeDriver = null
        activeInteractivePlan = null
        activeInteractiveBytes = emptyMap()
        activeInteractiveTargetId = null
        activeInteractiveCourseCode = null
        activeInteractiveTitle = ""
        activeInteractiveIsBattle = false
        activeInteractiveIsRainbowMelody = false
        _interactiveLoading.value = false
        _interactiveUi.value = null
    }

    // ---- Transport Controls, A-B Loop & Timers ----

    fun togglePlayPause(forcePause: Boolean = false, forceResume: Boolean = false) {
        val st = session.state.value
        if (!st.active) {
            if (activeInteractivePlan != null) {
                startInteractivePerformance()
            }
            return
        }
        if (session.uninterruptible) return
        when {
            forcePause -> session.pause()
            forceResume -> session.resume()
            st.paused -> session.resume()
            else -> session.pause()
        }
    }

    fun stopPlayback() {
        if (session.uninterruptible) return
        if (activeInteractivePlan != null && !_nowPlaying.value.active.not()) {
            stopInteractivePerformance()
            return
        }
        clearInteractiveState()
        clearAbLoop()
        cancelActiveSeek()
        gapJob?.cancel()
        gapJob = null
        pureFreeRoamDurationJob?.cancel()
        pureFreeRoamDurationJob = null
        dynamicNextSupplier = null
        isFreeRoamRadioSession = false
        linearInterTrackGapMs = 0L
        invalidatePreload()
        activeChainWindows = emptyList()
        activeChainIndex = 0
        activeBaseFrames = 0L
        activeHasLoopPoints = false
        activeLoopStart = -1L
        activeLoopEnd = -1L
        activeTrackKey = null
        activeTrackSha = null
        activeCourseCode = null
        activeSubtitle = ""
        activeArtworkCandidates = emptyList()
        session.uninterruptible = false
        session.stop()
    }

    private fun seekLinearLocalFrame(localFrame: Long) {
        val activeWindow = activeChainWindows.getOrNull(activeChainIndex)
        val handoverExit = activeWindow?.handoverExitFrame
        val clamped = localFrame.coerceAtLeast(0L)
        val localTarget = when {
            handoverExit != null -> clamped.coerceAtMost((handoverExit - 1L).coerceAtLeast(0L))
            activeWindow != null && activeWindow.displayTotalFrames > 0L -> clamped.coerceAtMost(activeWindow.displayTotalFrames)
            else -> clamped
        }
        val effectiveTarget = (activeWindow?.originTransportFrame ?: 0L) + localTarget
        pendingSeekLocalFrame = localTarget
        _nowPlaying.value = _nowPlaying.value.copy(positionFrames = localTarget)
        if (seekJob?.isActive == true) {
            session.updatePendingSeek(effectiveTarget)
            return
        }
        val epoch = seekEpoch.incrementAndGet()
        seekJob = scope.launch {
            try {
                val sought = session.seekAsync(effectiveTarget, ioDispatcher = Dispatchers.IO)
                if (epoch == seekEpoch.get() && sought.active) {
                    _nowPlaying.value = _nowPlaying.value.copy(
                        positionFrames = sought.positionFrames,
                        totalFrames = sought.totalFrames,
                    )
                }
            } finally {
                if (epoch == seekEpoch.get()) {
                    pendingSeekLocalFrame = null
                }
            }
        }
    }

    fun seekToFraction(fraction: Float) {
        val st = session.state.value
        if (!st.active || st.totalFrames <= 0L || session.uninterruptible || !st.linear) return
        val target = (st.totalFrames * fraction.coerceIn(0f, 1f)).toLong()
        seekLinearLocalFrame(target)
    }

    fun seekRelativeSeconds(deltaSec: Int) {
        val st = session.state.value
        if (!st.active || st.totalFrames <= 0L || session.uninterruptible || !st.linear) return
        val sr = st.sampleRate.takeIf { it > 0 } ?: 48_000
        val target = (st.positionFrames + deltaSec.toLong() * sr).coerceIn(0L, st.totalFrames)
        seekLinearLocalFrame(target)
    }

    fun skipNext() {
        if (session.uninterruptible) return
        topUpDynamicQueueIfNeeded()
        when (val step = queue.next()) {
            is LinearQueue.StepResult.Play -> {
                topUpDynamicQueueIfNeeded()
                openLinearEntry(step.entry)
            }
            is LinearQueue.StepResult.RestartCurrent -> queue.snapshot().current?.let { openLinearEntry(it) }
            is LinearQueue.StepResult.Ended -> Unit
        }
    }

    fun skipPrevious() {
        if (session.uninterruptible) return
        val st = session.state.value
        val sr = st.sampleRate.takeIf { it > 0 } ?: 48_000
        if (st.linear && st.positionFrames > sr * 3L) {
            seekToFraction(0f)
            return
        }
        when (val step = queue.previous()) {
            is LinearQueue.StepResult.Play -> openLinearEntry(step.entry)
            is LinearQueue.StepResult.RestartCurrent -> seekToFraction(0f)
            is LinearQueue.StepResult.Ended -> seekToFraction(0f)
        }
    }

    fun setAbLoopA() {
        val st = session.state.value
        if (!st.active || !st.linear || st.totalFrames <= 0L || session.uninterruptible) return
        val pos = st.positionFrames.coerceIn(0L, (st.totalFrames - 1L).coerceAtLeast(0L))
        _abLoopStartFrame.value = pos
        val curB = _abLoopEndFrame.value
        if (curB != null) {
            if (curB <= pos) _abLoopEndFrame.value = null
            applyNativeRepeatForCurrentState()
        }
    }

    fun setAbLoopB() {
        val st = session.state.value
        if (!st.active || !st.linear || st.totalFrames <= 0L || session.uninterruptible) return
        val sr = st.sampleRate.takeIf { it > 0 } ?: 48_000
        val aFrame = (_abLoopStartFrame.value ?: 0L).coerceIn(0L, (st.totalFrames - 2L).coerceAtLeast(0L))
        val minEnd = (aFrame + (sr / 4L).coerceAtLeast(1L)).coerceAtMost(st.totalFrames.coerceAtLeast(1L))
        val pos = st.positionFrames.coerceIn(minEnd, st.totalFrames.coerceAtLeast(minEnd))
        if (pos <= aFrame) return
        _abLoopStartFrame.value = aFrame
        _abLoopEndFrame.value = pos
        val current = queue.snapshot().current
        if (supportsNativeAbLoop(current)) {
            if (activeHasLoopPoints) {
                session.setLinearFadeWindow(-1L, 0L, st.totalFrames)
            }
            session.setLinearRepeat(true, aFrame, pos)
        }
        if (st.positionFrames >= pos) {
            seekLinearLocalFrame(aFrame)
        }
    }

    fun clearAbLoop() {
        if (_abLoopStartFrame.value == null && _abLoopEndFrame.value == null) return
        _abLoopStartFrame.value = null
        _abLoopEndFrame.value = null
        applyNativeRepeatForCurrentState()
    }

    fun startSleepTimerMinutes(minutes: Int) {
        PlaybackTimers.engine.startSleepCountdown(minutes.coerceIn(1, 480) * 60_000L)
    }

    fun startSleepTimerAfterCurrentTrack() {
        PlaybackTimers.engine.startSleepAfterCurrentTrack()
    }

    fun extendSleepTimerMinutes(minutes: Int = 5) {
        PlaybackTimers.engine.extendSleep(minutes.coerceIn(1, 120) * 60_000L)
    }

    fun cancelSleepTimer() {
        PlaybackTimers.engine.cancelSleep()
    }

    fun startInteractiveTimerSeconds(seconds: Long, action: InteractiveTimedAction) {
        if (session.uninterruptible || activeDriver == null) return
        PlaybackTimers.engine.startInteractiveTimer(
            durationMs = seconds.coerceIn(1L, 10_800L) * 1_000L,
            action = action,
            courseKey = activeInteractiveTargetId,
            currentlyPlaying = session.state.value.playing,
        )
    }

    fun cancelInteractiveTimer() {
        PlaybackTimers.engine.cancelInteractiveTimer()
    }

    // ---- Volume & Audio Device Switching ----

    fun setMasterVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        if (v > 0.01f) preMuteVolume = v
        if (DesktopNativeBridge.isLoaded) DesktopNativeBridge.setMasterVolume(v)
        updateSettings { it.copy(masterVolume = v) }
    }

    fun adjustVolume(delta: Float) {
        setMasterVolume(_settings.value.masterVolume + delta)
    }

    fun toggleMute() {
        val cur = _settings.value.masterVolume
        if (cur > 0.005f) {
            preMuteVolume = cur
            setMasterVolume(0f)
        } else {
            setMasterVolume(preMuteVolume.coerceAtLeast(0.5f))
        }
    }

    fun refreshOutputDevices() {
        if (!DesktopNativeBridge.isLoaded) return
        _outputDevices.value = DesktopNativeBridge.queryOutputDevices()
    }

    fun selectOutputDevice(deviceId: String) {
        updateSettings { it.copy(preferredOutputDeviceId = deviceId) }
        if (DesktopNativeBridge.isLoaded) {
            DesktopNativeBridge.setPreferredOutputDevice(deviceId.ifBlank { null })
            scope.launch(Dispatchers.IO) {
                session.onAudioRouteChanged()
            }
        }
    }

    // ---- Flow Editor, Seam Preview, BWAV Waveform & Offline WAV Export ----

    fun inspectCourseInventory(courseCode: String): CourseFlowRecipeBuilder.CourseInventory? {
        val dir = _activePackDir.value ?: return null
        val minf = minfCatalog ?: return null
        val medleys = courseMedleyCatalog ?: return null
        val idents = audioIdentities ?: return null
        val resolver = CourseFlowRecipeBuilder.packSourceResolver(
            manifest = _activeManifest.value,
            identities = idents,
            packDir = dir,
            extraCatalog = extraMusicCatalog,
        )
        return CourseFlowRecipeBuilder.inspectCourse(courseCode, minf, medleys, resolver)
    }

    fun extractWaveformPeaks(digest: String): BwavWaveformExtractor.WaveformPeaks? {
        val dir = _activePackDir.value ?: return null
        val file = File(dir, "audio/$digest")
        if (!file.isFile) return null
        return BwavWaveformExtractor.extract(file, digest, bucketCount = 480)
    }

    fun previewCustomFlow(preset: CoursePreset) {
        val dir = _activePackDir.value ?: return
        val minf = minfCatalog ?: return
        val medleys = courseMedleyCatalog ?: return
        val idents = audioIdentities ?: return
        val resolver = CourseFlowRecipeBuilder.packSourceResolver(_activeManifest.value, idents, dir, extraMusicCatalog)
        val inventory = CourseFlowRecipeBuilder.inspectCourse(preset.courseCode, minf, medleys, resolver)
        val resolved = CourseFlowRecipeBuilder.compileUserPreset(
            preset = preset,
            inventory = inventory,
            minf = minf,
            resolver = resolver,
            segmentSwitchFadeOutMs = _settings.value.segmentSwitchFadeOutMs,
        ) ?: run {
            _statusBanner.value = _strings.value.get("flow_editor_export_failed")
            return
        }
        val entry = LinearQueue.Entry(
            key = "preset:${preset.id}",
            title = "${_strings.value.localizedName(preset.courseCode)} · ${preset.name}",
            subtitle = _strings.value.get("preset_user_title"),
            durationMs = resolved.medley.durationMs,
            courseCode = preset.courseCode,
            presetId = preset.id,
            courseMedley = resolved,
            sourceType = LinearSessionStore.SourceType.MEDLEY,
        )
        startLinearQueue(listOf(entry), 0)
    }

    /** Auditions a single seam transition inside the Flow Editor (`compileSeamPreview`). */
    fun previewFlowSeam(preset: CoursePreset, seamIndex: Int) {
        val dir = _activePackDir.value ?: return
        val minf = minfCatalog ?: return
        val medleys = courseMedleyCatalog ?: return
        val idents = audioIdentities ?: return
        val resolver = CourseFlowRecipeBuilder.packSourceResolver(_activeManifest.value, idents, dir, extraMusicCatalog)
        val inventory = CourseFlowRecipeBuilder.inspectCourse(preset.courseCode, minf, medleys, resolver)
        val resolved = CourseFlowRecipeBuilder.compileSeamPreview(
            preset = preset,
            seamIndex = seamIndex,
            inventory = inventory,
            minf = minf,
            resolver = resolver,
            segmentSwitchFadeOutMs = _settings.value.segmentSwitchFadeOutMs,
        ) ?: run {
            _statusBanner.value = _strings.value.get("flow_editor_export_failed")
            return
        }
        val entry = LinearQueue.Entry(
            key = "seam:${preset.id}:$seamIndex",
            title = "${_strings.value.localizedName(preset.courseCode)} · ${_strings.value.get("flow_editor_preview_seam")}",
            subtitle = _strings.value.desktop("status_seam_preview_ready"),
            durationMs = resolved.medley.durationMs,
            courseCode = preset.courseCode,
            courseMedley = resolved,
            sourceType = LinearSessionStore.SourceType.MEDLEY,
        )
        startLinearQueue(listOf(entry), 0)
    }

    fun exportPresetConfigJson(preset: CoursePreset): String? {
        val dir = _activePackDir.value ?: return null
        val minf = minfCatalog ?: return null
        val medleys = courseMedleyCatalog ?: return null
        val idents = audioIdentities ?: return null
        val resolver = CourseFlowRecipeBuilder.packSourceResolver(_activeManifest.value, idents, dir, extraMusicCatalog)
        val inventory = CourseFlowRecipeBuilder.inspectCourse(preset.courseCode, minf, medleys, resolver)
        val resolved = CourseFlowRecipeBuilder.compileUserPreset(
            preset = preset,
            inventory = inventory,
            minf = minf,
            resolver = resolver,
            segmentSwitchFadeOutMs = _settings.value.segmentSwitchFadeOutMs,
        ) ?: return null
        return CourseFlowRecipeBuilder.exportPresetConfigJson(preset = preset, resolved = resolved)
    }

    fun saveCoursePreset(preset: CoursePreset) {
        scope.launch(Dispatchers.IO) {
            val current = _coursePresets.value.filterNot { it.id == preset.id } + preset
            storage.coursePresetStore.replaceAll(current)
            _coursePresets.value = current
        }
    }

    fun deleteCoursePreset(presetId: String) {
        scope.launch(Dispatchers.IO) {
            val current = _coursePresets.value.filterNot { it.id == presetId }
            storage.coursePresetStore.replaceAll(current)
            _coursePresets.value = current
        }
    }

    fun duplicateCoursePreset(preset: CoursePreset) {
        val copy = preset.copy(
            id = "user:${UUID.randomUUID()}",
            name = _strings.value.get("preset_copy_name_fmt", preset.name),
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        saveCoursePreset(copy)
    }

    fun exportPresetToWav(preset: CoursePreset, targetFile: File) {
        val dir = _activePackDir.value ?: return
        val minf = minfCatalog ?: return
        val medleys = courseMedleyCatalog ?: return
        val idents = audioIdentities ?: return
        _exportUi.value = DesktopExportUi(busy = true, fraction = 0f)
        scope.launch(Dispatchers.IO) {
            val resolver = CourseFlowRecipeBuilder.packSourceResolver(_activeManifest.value, idents, dir, extraMusicCatalog)
            val inventory = CourseFlowRecipeBuilder.inspectCourse(preset.courseCode, minf, medleys, resolver)
            val resolved = CourseFlowRecipeBuilder.compileUserPreset(
                preset = preset,
                inventory = inventory,
                minf = minf,
                resolver = resolver,
                segmentSwitchFadeOutMs = _settings.value.segmentSwitchFadeOutMs,
            )
            if (resolved == null) {
                _exportUi.value = DesktopExportUi(error = _strings.value.get("flow_editor_export_failed"))
                return@launch
            }
            val files = resolved.stemDigests.mapValues { (_, sha) -> File(dir, "audio/$sha") }
            val compiled = CourseMedleyCompiler.compileGraphFromFiles(
                medley = resolved.medley,
                sampleRate = resolved.sampleRate,
                filesByStem = files,
                knownDigestsHex = resolved.stemDigests,
            )
            val spec = FlowAudioRenderer.CompiledFlowSpec.from(compiled, resolved.sampleRate)
            val trim = OutputTrim(_settings.value.outputTrimGainDb, _settings.value.outputTrimCeilingDb)
            val result = flowRenderer.renderFlowToFile(spec, targetFile, trim) { p ->
                _exportUi.value = DesktopExportUi(busy = true, fraction = p)
            }
            _exportUi.value = when (result) {
                is FlowAudioRenderer.RenderResult.Success -> DesktopExportUi(busy = false, fraction = 1f, outputFile = targetFile)
                is FlowAudioRenderer.RenderResult.Failed -> DesktopExportUi(busy = false, error = result.reason)
                is FlowAudioRenderer.RenderResult.Cancelled -> DesktopExportUi(busy = false, error = _strings.value.get("flow_render_cancel"))
            }
        }
    }

    // ---- Favorites, Playlists CRUD, Markers & Custom Routes ----

    fun toggleFavorite(trackKey: String) {
        scope.launch(Dispatchers.IO) {
            val next = if (trackKey in _favorites.value) _favorites.value - trackKey else _favorites.value + trackKey
            storage.favoriteStore.replaceAll(next)
            _favorites.value = next
        }
    }

    fun createPlaylist(name: String, initialEntries: List<String> = emptyList()) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val pl = UserPlaylist(
            id = "pl_${UUID.randomUUID()}",
            name = clean,
            courseIds = initialEntries.distinct(),
        )
        scope.launch(Dispatchers.IO) {
            val next = _playlists.value + pl
            storage.playlistStore.replaceAll(next)
            _playlists.value = next
        }
    }

    fun renamePlaylist(playlistId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        scope.launch(Dispatchers.IO) {
            val next = _playlists.value.map { if (it.id == playlistId) it.copy(name = clean) else it }
            storage.playlistStore.replaceAll(next)
            _playlists.value = next
        }
    }

    fun deletePlaylist(playlistId: String) {
        scope.launch(Dispatchers.IO) {
            val next = _playlists.value.filterNot { it.id == playlistId }
            storage.playlistStore.replaceAll(next)
            _playlists.value = next
        }
    }

    fun addTrackToPlaylist(playlistId: String, itemRef: String) {
        scope.launch(Dispatchers.IO) {
            val target = _playlists.value.firstOrNull { it.id == playlistId } ?: return@launch
            val updated = _playlists.value.map { pl ->
                if (pl.id == playlistId) pl.copy(courseIds = (pl.courseIds + itemRef).distinct()) else pl
            }
            storage.playlistStore.replaceAll(updated)
            _playlists.value = updated
            _statusBanner.value = _strings.value.get("track_action_added_to_playlist", 1, target.name)
        }
    }

    fun removeTrackFromPlaylist(playlistId: String, itemRef: String) {
        scope.launch(Dispatchers.IO) {
            val updated = _playlists.value.map { pl ->
                if (pl.id == playlistId) pl.copy(courseIds = pl.courseIds.filterNot { it == itemRef }) else pl
            }
            storage.playlistStore.replaceAll(updated)
            _playlists.value = updated
        }
    }

    fun removePlaylistEntryAt(playlistId: String, index: Int) {
        scope.launch(Dispatchers.IO) {
            storage.playlistStore.removeCourse(playlistId, index).onSuccess { _playlists.value = it }
        }
    }

    fun movePlaylistEntry(playlistId: String, fromIndex: Int, toIndex: Int) {
        scope.launch(Dispatchers.IO) {
            storage.playlistStore.moveCourse(playlistId, fromIndex, toIndex).onSuccess { _playlists.value = it }
        }
    }

    fun setPlaylistNativeTransitionDefault(playlistId: String, enabled: Boolean) {
        scope.launch(Dispatchers.IO) {
            val updated = _playlists.value.map { pl ->
                if (pl.id == playlistId) pl.copy(nativeTransitionDefault = enabled) else pl
            }
            storage.playlistStore.replaceAll(updated)
            _playlists.value = updated
        }
    }

    fun setPlaylistEntryConfig(
        playlistId: String,
        index: Int,
        presetId: String?,
        nativeOverride: Boolean?,
    ) {
        scope.launch(Dispatchers.IO) {
            val updated = _playlists.value.map { pl ->
                if (pl.id != playlistId || index !in pl.courseIds.indices) pl
                else {
                    val padded = (0 until pl.courseIds.size).map { i -> pl.configAt(i) }.toMutableList()
                    padded[index] = PlaylistEntryConfig(presetId = presetId, nativeTransitionEnabled = nativeOverride)
                    pl.copy(entryConfigs = padded)
                }
            }
            storage.playlistStore.replaceAll(updated)
            _playlists.value = updated
        }
    }

    fun playPlaylistFrom(playlist: UserPlaylist, startIndex: Int = 0, shuffle: Boolean = false) {
        val presetsById = _coursePresets.value.associateBy { it.id }
        val jukeByKey = _jukeboxCatalog.value.allItems.associate { (t, g) -> t.track.key to (t to g) }
        val lang = _strings.value.languageTag
        val handoverLabel = _strings.value.get("route_handover_outro_next_pre")
        val entries = playlist.courseIds.mapIndexedNotNull { idx, ref ->
            val cfg = playlist.configAt(idx)
            val nativeEnabled = cfg.nativeTransitionEnabled ?: playlist.nativeTransitionDefault
            val cleanCourse = ref.removePrefix("course:").removeSuffix("_00")
            val explicitPreset = cfg.presetId?.let { presetsById[it] }
            if (explicitPreset != null) {
                buildPresetEntry(
                    preset = explicitPreset,
                    subtitleOverride = playlist.name,
                    keyOverride = "pl:${playlist.id}:$idx:${explicitPreset.id}",
                    enableOutgoingHandover = nativeEnabled,
                    enableIncomingHandover = nativeEnabled,
                    nativeTransitionOverride = cfg.nativeTransitionEnabled,
                    handoverSourceLabel = handoverLabel,
                )
            } else {
                when {
                    ref.startsWith(PlaylistItemRef.PREFIX_JUKEBOX) -> {
                        val key = ref.removePrefix(PlaylistItemRef.PREFIX_JUKEBOX)
                        val (item, game) = jukeByKey[key] ?: return@mapIndexedNotNull null
                        LinearQueue.Entry(
                            key = item.track.key,
                            title = item.displayTitle(lang),
                            subtitle = game.localizedName(lang),
                            gameId = game.id,
                            durationMs = item.durationMs,
                            artworkName = item.ostIndex?.let { "t_%03d.webp".format(java.util.Locale.ROOT, it) }
                                ?: extraMusicCatalog.jukeboxGameArtwork[game.id],
                            assetSha256 = item.track.primary.sha256,
                            sourceType = LinearSessionStore.SourceType.JUKEBOX,
                            sourceTrackKey = item.track.key,
                        )
                    }
                    ref.startsWith("extra:") -> {
                        val id = ref.removePrefix("extra:")
                        if (!isExtraTrackVisible(id)) return@mapIndexedNotNull null
                        buildExtraLinearEntry(id, playlist.name)
                    }
                    else -> {
                        if (cleanCourse.equals("Rainbow", ignoreCase = true) && !isSpecialCupEffectivelyUnlocked) {
                            return@mapIndexedNotNull null
                        }
                        jukeByKey[ref]?.let { (item, game) ->
                            LinearQueue.Entry(
                                key = item.track.key,
                                title = item.displayTitle(lang),
                                subtitle = game.localizedName(lang),
                                gameId = game.id,
                                durationMs = item.durationMs,
                                artworkName = item.ostIndex?.let { "t_%03d.webp".format(java.util.Locale.ROOT, it) }
                                    ?: extraMusicCatalog.jukeboxGameArtwork[game.id],
                                assetSha256 = item.track.primary.sha256,
                                sourceType = LinearSessionStore.SourceType.JUKEBOX,
                                sourceTrackKey = item.track.key,
                            )
                        } ?: courseMedleyCatalog?.forCourse(cleanCourse)?.firstOrNull()
                            ?.let {
                                buildMedleyEntry(
                                    medley = it,
                                    subtitleOverride = playlist.name,
                                    keyOverride = "pl:${playlist.id}:$idx:${it.id}",
                                    enableOutgoingHandover = nativeEnabled,
                                    enableIncomingHandover = nativeEnabled,
                                    nativeTransitionOverride = cfg.nativeTransitionEnabled,
                                    handoverSourceLabel = handoverLabel,
                                )
                            }
                    }
                }
            }
        }
        if (entries.isEmpty()) {
            _statusBanner.value = _strings.value.get("player_err_nothing_playable")
            return
        }
        queue.setShuffle(shuffle)
        startLinearQueue(entries, startIndex.coerceIn(0, entries.lastIndex))
    }

    // ---- Continue Listening Cold-Restart Persistence (LinearSessionStore) ----

    private fun persistContinueListeningSnapshot(st: PlaybackSession.State) {
        val nowMs = System.currentTimeMillis()
        if (nowMs - lastLinearSessionSaveMs < 4_000L) return
        val cur = queue.snapshot().current ?: return
        if (cur.key.contains("ceremony", ignoreCase = true)) return
        lastLinearSessionSaveMs = nowMs
        val savedCur = toSavedEntry(cur)
        val snap = LinearSessionStore.Snapshot(
            frozenBase = listOf(savedCur) + queue.snapshot().upNext.take(40).map(::toSavedEntry),
            current = savedCur,
            currentBaseIndex = 0,
            repeatMode = queue.repeatMode,
            shuffle = queue.shuffle,
            positionFrames = st.positionFrames.coerceAtLeast(0L),
            totalFrames = st.totalFrames.coerceAtLeast(0L),
            sampleRate = st.sampleRate.takeIf { it > 0 } ?: 48_000,
            savedAtEpochMs = nowMs,
        )
        _continueListening.value = snap
        scope.launch(Dispatchers.IO) { storage.linearSessionStore.write(snap) }
    }

    private fun toSavedEntry(e: LinearQueue.Entry): LinearSessionStore.SavedEntry = LinearSessionStore.SavedEntry(
        key = e.key,
        title = e.title,
        subtitle = e.subtitle,
        sourceType = e.sourceType,
        courseCode = e.courseCode,
        presetId = e.presetId,
        medleyId = e.medleyId,
        gameId = e.gameId,
        gameTitle = e.gameTitle,
        arrangement = e.arrangement,
        ostIndex = e.ostIndex,
        durationMs = e.durationMs,
        artworkName = e.artworkName,
        assetSha256 = e.assetSha256,
        sourceTrackKey = e.sourceTrackKey,
        loop = e.loop,
        loopStart = e.loopStart,
        loopEnd = e.loopEnd,
    )

    fun resumeContinueListening() {
        val snap = _continueListening.value ?: return
        val cur = snap.current
        if (cur.courseCode?.removeSuffix("_00").equals("Rainbow", ignoreCase = true) && !isSpecialCupEffectivelyUnlocked) {
            dismissContinueListening()
            return
        }
        val extraId = ExtraMusicCatalog.extraIdFromEntryKey(cur.key)
        if (extraId != null && !isExtraTrackVisible(extraId)) {
            dismissContinueListening()
            return
        }
        val restored = when (cur.sourceType) {
            LinearSessionStore.SourceType.MEDLEY -> {
                val m = cur.medleyId?.let { id ->
                    courseMedleyCatalog?.forCourse(cur.courseCode.orEmpty())?.firstOrNull { it.id == id }
                } ?: cur.courseCode?.let { courseMedleyCatalog?.forCourse(it)?.firstOrNull() }
                m?.let { buildMedleyEntry(it, subtitleOverride = cur.subtitle.takeIf { s -> s.isNotBlank() }) }
            }
            LinearSessionStore.SourceType.PRESET -> {
                cur.presetId?.let { pid -> _coursePresets.value.firstOrNull { it.id == pid } }
                    ?.let { buildPresetEntry(it, subtitleOverride = cur.subtitle.takeIf { s -> s.isNotBlank() }) }
            }
            LinearSessionStore.SourceType.EXTRA -> {
                extraId?.let { buildExtraLinearEntry(it, cur.subtitle.takeIf { s -> s.isNotBlank() }) }
            }
            LinearSessionStore.SourceType.JUKEBOX -> {
                LinearQueue.Entry(
                    key = cur.key,
                    title = cur.title,
                    subtitle = cur.subtitle,
                    gameId = cur.gameId,
                    gameTitle = cur.gameTitle,
                    arrangement = cur.arrangement,
                    ostIndex = cur.ostIndex,
                    durationMs = cur.durationMs,
                    artworkName = cur.artworkName,
                    assetSha256 = cur.assetSha256,
                    sourceType = LinearSessionStore.SourceType.JUKEBOX,
                    sourceTrackKey = cur.sourceTrackKey,
                    loop = cur.loop,
                    loopStart = cur.loopStart,
                    loopEnd = cur.loopEnd,
                )
            }
        }
        if (restored == null) {
            dismissContinueListening()
            return
        }
        startLinearQueue(listOf(restored), 0)
        if (snap.positionFrames > 0L && snap.totalFrames > 0L) {
            val targetFrac = (snap.positionFrames.toFloat() / snap.totalFrames.toFloat()).coerceIn(0f, 0.98f)
            scope.launch {
                delay(280L)
                seekToFraction(targetFrac)
            }
        }
    }

    fun dismissContinueListening() {
        _continueListening.value = null
        scope.launch(Dispatchers.IO) { storage.linearSessionStore.clear() }
    }

    fun playItemRefs(refs: List<String>, contextSubtitle: String) {
        val jukeByKey = _jukeboxCatalog.value.allItems.associate { (t, g) -> t.track.key to (t to g) }
        val lang = _strings.value.languageTag
        val entries = refs.mapNotNull { ref ->
            when {
                ref.startsWith(PlaylistItemRef.PREFIX_JUKEBOX) -> {
                    val key = ref.removePrefix(PlaylistItemRef.PREFIX_JUKEBOX)
                    val (item, game) = jukeByKey[key] ?: return@mapNotNull null
                    LinearQueue.Entry(
                        key = item.track.key,
                        title = item.localizedTitle(lang),
                        subtitle = game.localizedName(lang),
                        gameId = game.id,
                        durationMs = item.durationMs,
                        artworkName = extraMusicCatalog.jukeboxGameArtwork[game.id],
                        assetSha256 = item.track.primary.sha256,
                        sourceType = LinearSessionStore.SourceType.JUKEBOX,
                        sourceTrackKey = item.track.key,
                    )
                }
                ref.startsWith("course:") -> {
                    val code = ref.removePrefix("course:")
                    if (code.equals("Rainbow", ignoreCase = true) && !isSpecialCupEffectivelyUnlocked) return@mapNotNull null
                    val medley = courseMedleyCatalog?.forCourse(code)?.firstOrNull() ?: return@mapNotNull null
                    buildMedleyEntry(medley, subtitleOverride = contextSubtitle)
                }
                ref.startsWith("extra:") -> {
                    val id = ref.removePrefix("extra:")
                    if (!isExtraTrackVisible(id)) return@mapNotNull null
                    buildExtraLinearEntry(id, contextSubtitle)
                }
                else -> {
                    // Could be bare course code or raw jukebox track key
                    jukeByKey[ref]?.let { (item, game) ->
                        LinearQueue.Entry(
                            key = item.track.key,
                            title = item.displayTitle(lang),
                            subtitle = game.localizedName(lang),
                            gameId = game.id,
                            durationMs = item.durationMs,
                            artworkName = item.ostIndex?.let { "t_%03d.webp".format(java.util.Locale.ROOT, it) }
                                ?: extraMusicCatalog.jukeboxGameArtwork[game.id],
                            assetSha256 = item.track.primary.sha256,
                            sourceType = LinearSessionStore.SourceType.JUKEBOX,
                            sourceTrackKey = item.track.key,
                        )
                    } ?: run {
                        val clean = ref.removeSuffix("_00")
                        if (clean.equals("Rainbow", ignoreCase = true) && !isSpecialCupEffectivelyUnlocked) return@mapNotNull null
                        courseMedleyCatalog?.forCourse(clean)?.firstOrNull()
                            ?.let { buildMedleyEntry(it, subtitleOverride = contextSubtitle) }
                    }
                }
            }
        }
        if (entries.isEmpty()) {
            _statusBanner.value = _strings.value.get("player_err_nothing_playable")
            return
        }
        startLinearQueue(entries, 0)
    }

    fun playPlaylist(playlist: UserPlaylist) = playItemRefs(playlist.courseIds, playlist.name)

    fun playFavorites() = playItemRefs(_favorites.value.toList(), _strings.value.get("pinned_favorites_title"))

    fun resolveRefTitle(ref: String): String {
        val strings = _strings.value
        val lang = strings.languageTag
        val jukeByKey = _jukeboxCatalog.value.allItems.associate { (t, _) -> t.track.key to t }
        return when {
            ref.startsWith(PlaylistItemRef.PREFIX_JUKEBOX) -> {
                val key = ref.removePrefix(PlaylistItemRef.PREFIX_JUKEBOX)
                jukeByKey[key]?.localizedTitle(lang) ?: key
            }
            ref.startsWith("course:") -> strings.localizedName(ref.removePrefix("course:"), ref)
            ref.startsWith("extra:") -> {
                val id = ref.removePrefix("extra:")
                extraMusicCatalog.otherMusic.firstOrNull { it.id == id }?.localizedName(lang)
                    ?: extraMusicCatalog.shortSounds.firstOrNull { it.id == id }?.localizedName(lang)
                    ?: extraMusicCatalog.nintendoMusicSpecial.firstOrNull { it.id == id }?.localizedName(lang)
                    ?: id
            }
            else -> jukeByKey[ref]?.localizedTitle(lang) ?: strings.localizedName(ref, ref)
        }
    }

    fun addMarkerAtCurrentPosition(label: String? = null, colorArgb: Long = TrackMarkerColors.CRIMSON) {
        val np = _nowPlaying.value
        val key = np.trackKey ?: return
        val posMs = np.positionMs
        val existingCount = _markers.value.count { it.trackId == key }
        val marker = TrackMarker(
            id = UUID.randomUUID().toString(),
            trackId = key,
            positionMs = posMs,
            label = label?.takeIf { it.isNotBlank() } ?: "${_strings.value.get("marker_default_name_fmt", existingCount + 1)} (${formatMillisMmSs(posMs)})",
            colorArgb = colorArgb,
        )
        scope.launch(Dispatchers.IO) {
            val updated = _markers.value + marker
            storage.markerStore.replaceAll(updated)
            _markers.value = updated
        }
    }

    fun deleteMarker(markerId: String) {
        scope.launch(Dispatchers.IO) {
            val updated = _markers.value.filterNot { it.id == markerId }
            storage.markerStore.replaceAll(updated)
            _markers.value = updated
        }
    }

    fun jumpToMarker(marker: TrackMarker) {
        val np = _nowPlaying.value
        if (np.trackKey == marker.trackId && np.durationMs > 0L) {
            seekToFraction((marker.positionMs.toFloat() / np.durationMs.toFloat()).coerceIn(0f, 1f))
        }
    }

    fun saveCustomRoute(
        name: String,
        stops: List<String>,
        edgeConfigs: List<CustomRouteEdgeConfig> = emptyList(),
        loopWholeRoute: Boolean = false,
        roadRuleMode: RoadJukeboxCatalog.RoadMusicRuleMode = RoadJukeboxCatalog.RoadMusicRuleMode.AUTO,
        routeSuiteMode: RoadJukeboxCatalog.RouteSuiteMode = RoadJukeboxCatalog.RouteSuiteMode.GAME_SUITE,
        pureFreeRoam: Boolean = false,
    ) {
        if (stops.size < 2) return
        val resolvedEdges = (0 until stops.lastIndex).map { i ->
            edgeConfigs.getOrNull(i) ?: CustomRouteEdgeConfig(
                from = stops[i].removeSuffix("_00"),
                to = stops[i + 1].removeSuffix("_00"),
            )
        }
        val route = CustomRoute(
            id = "route_${System.currentTimeMillis()}",
            name = name.ifBlank { _strings.value.get("route_default_name") },
            stops = stops.map { code -> CustomRouteStop(stageCode = code.removeSuffix("_00")) },
            edges = resolvedEdges,
            loopWholeRoute = loopWholeRoute,
            roadRuleMode = roadRuleMode,
            routeSuiteMode = routeSuiteMode,
            pureFreeRoamConfig = RoadJukeboxCatalog.PureFreeRoamConfig(enabled = pureFreeRoam),
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        scope.launch(Dispatchers.IO) {
            val next = _customRoutes.value + route
            storage.customRouteStore.replaceAll(next)
            _customRoutes.value = next
        }
    }

    fun deleteCustomRoute(routeId: String) {
        scope.launch(Dispatchers.IO) {
            val next = _customRoutes.value.filterNot { it.id == routeId }
            storage.customRouteStore.replaceAll(next)
            _customRoutes.value = next
        }
    }

    private fun recordRecentCourse(courseCode: String) {
        scope.launch(Dispatchers.IO) {
            val updated = (listOf(courseCode) + _recentCourses.value.filterNot { it == courseCode }).take(16)
            storage.recentCourseStore.replaceAll(updated)
            _recentCourses.value = updated
        }
    }

    private fun recordPlayStat(trackId: String) {
        scope.launch(Dispatchers.IO) {
            val existing = _playStats.value[trackId]
            val nextStat = TrackPlayStat(
                trackId = trackId,
                playCount = (existing?.playCount ?: 0) + 1,
                lastPlayedEpochMs = System.currentTimeMillis(),
            )
            val nextMap = _playStats.value + (trackId to nextStat)
            storage.playStatsStore.replaceAll(nextMap)
            _playStats.value = nextMap
        }
    }

    // ---- Unlock, Staff Credits, Developer Test Mode & Ceremony (1:1 Android Beta 0.1.6) ----

    private fun buildExtraLinearEntry(id: String, subtitleOverride: String? = null): LinearQueue.Entry? {
        val lang = _strings.value.languageTag
        val other = extraMusicCatalog.otherMusic.firstOrNull { it.id == id }
        if (other != null) {
            val sub = subtitleOverride ?: _strings.value.get("discovery_other")
            return when (other) {
                is ExtraMusicCatalog.OtherMusicItem.LinearAsset -> LinearQueue.Entry(
                    key = "extra:${other.id}",
                    title = other.localizedName(lang),
                    subtitle = sub,
                    durationMs = other.durationMs,
                    artworkName = other.artwork,
                    assetSha256 = other.asset.sha256,
                    loop = other.asset.loop,
                    loopStart = other.asset.loopStart,
                    loopEnd = other.asset.loopEnd,
                    sourceType = LinearSessionStore.SourceType.EXTRA,
                )
                is ExtraMusicCatalog.OtherMusicItem.OverlaidOpening -> LinearQueue.Entry(
                    key = "extra:${other.id}",
                    title = other.localizedName(lang),
                    subtitle = subtitleOverride ?: _strings.value.get("route_opening_badge"),
                    durationMs = other.durationMs,
                    artworkName = other.artwork,
                    overlaidOpening = other,
                    sourceType = LinearSessionStore.SourceType.EXTRA,
                )
                is ExtraMusicCatalog.OtherMusicItem.ChainedSequence -> LinearQueue.Entry(
                    key = "extra:${other.id}",
                    title = other.localizedName(lang),
                    subtitle = sub,
                    durationMs = other.durationMs,
                    artworkName = other.artwork,
                    chainedSequence = other,
                    sourceType = LinearSessionStore.SourceType.EXTRA,
                )
                is ExtraMusicCatalog.OtherMusicItem.InteractiveTitle -> null
            }
        }
        val simple = extraMusicCatalog.shortSounds.firstOrNull { it.id == id }
            ?: extraMusicCatalog.nintendoMusicSpecial.firstOrNull { it.id == id }
            ?: return null
        return LinearQueue.Entry(
            key = "extra:${simple.id}",
            title = simple.localizedName(lang),
            subtitle = subtitleOverride ?: _strings.value.get("discovery_other"),
            durationMs = simple.durationMs,
            artworkName = simple.artwork,
            assetSha256 = simple.asset.sha256,
            loop = simple.asset.loop,
            loopStart = simple.asset.loopStart,
            loopEnd = simple.asset.loopEnd,
            sourceType = LinearSessionStore.SourceType.EXTRA,
        )
    }

    private fun playStaffCreditsTrack() {
        val entry = buildExtraLinearEntry(StaffCreditsUnlock.STAFF_CREDITS_TRACK_ID) ?: return
        startLinearQueue(listOf(entry), 0)
    }

    private fun syncUnlockUi() {
        val state = _unlockState.value
        val eligible = eligibleUnlockCourses()
        val rate = state.currentSampleRate.takeIf { it > 0 } ?: 48_000
        val completed = state.completedStages
        val remaining = eligible.filter { it !in completed }
        val secondsMap = remaining.associateWith { stage ->
            val frames = state.listenedFrames[stage] ?: 0L
            (frames / rate.toLong()).toInt().coerceIn(0, SpecialCupUnlock.REQUIRED_SECONDS)
        }
        val eng = unlockEngine?.withState(state)
        _unlockUi.value = DesktopUnlockUi(
            completedCount = completed.count { it in eligible },
            eligibleCount = eligible.size,
            remainingStages = remaining,
            stageSeconds = secondsMap,
            ceremonyReady = state.ceremonyReady,
            shouldShowPersistentBanner = state.shouldShowPersistentCeremonyBanner &&
                _unlockTestMode.value == UnlockTestMode.NORMAL,
            congratulationOwed = eng?.owesCongratulations == true,
            ceremonyPlaying = state.ceremony == SpecialCupUnlock.CeremonyPhase.PLAYING,
            specialUnlocked = isSpecialCupEffectivelyUnlocked,
        )
    }

    fun onVersionTapped() {
        val result = devTapTracker.tap(System.currentTimeMillis())
        when (result) {
            is DevOptionsTapTracker.Result.AlreadyUnlocked -> {
                _statusBanner.value = _strings.value.get("settings_dev_already_unlocked")
            }
            is DevOptionsTapTracker.Result.UnlockedNow -> {
                _devOptionsUnlocked.value = true
                _statusBanner.value = _strings.value.get("settings_dev_unlocked")
            }
            is DevOptionsTapTracker.Result.Progress -> {
                _statusBanner.value = _strings.value.get("settings_dev_taps_remaining", result.remaining)
            }
            is DevOptionsTapTracker.Result.Ignored -> Unit
        }
    }

    fun setUnlockTestMode(mode: UnlockTestMode) {
        _unlockTestMode.value = mode
        if (mode != UnlockTestMode.NORMAL) {
            _devOptionsUnlocked.value = true
            devTapTracker.seedUnlocked(true)
        }
        scope.launch(Dispatchers.IO) { storage.unlockTestStore.write(mode) }
        syncUnlockUi()
        rebuildCourseAndJukeboxLists(_activePackDir.value, _activeManifest.value)
    }

    fun triggerUnlockNotificationForTesting() {
        _debugUnlockBannerVisible.value = true
        _statusBanner.value = _strings.value.get("unlock_mystery_notif_body")
    }

    fun dismissDebugUnlockBanner() {
        _debugUnlockBannerVisible.value = false
    }

    fun resetUnlockProgress() {
        val fresh = SpecialCupUnlock.UnlockState.initial()
        val eligible = eligibleUnlockCourses()
        val rules = SpecialCupUnlock(eligible, fresh)
        unlockEngine = rules
        listeningBridge = ListeningProgress(rules)
        lastUnlockSeekSeq = -1L
        lastUnlockWallMs = 0L
        lastUnlockSaveMs = 0L

        staffCreditsUnlock.reset()
        extraCourseListener = ListeningProgress(SpecialCupUnlock(EXTRA_MAIN_COURSES))
        extraLastSeekSeq = -1L
        extraLastWallMs = 0L
        _staffCreditsUnlocked.value = false
        _staffCreditsCount.value = 0

        _unlockState.value = fresh
        _unlockTestMode.value = UnlockTestMode.NORMAL
        _debugUnlockBannerVisible.value = false
        scope.launch(Dispatchers.IO) {
            storage.unlockStore.reset()
            storage.staffCreditsStore.reset()
            storage.unlockTestStore.write(UnlockTestMode.NORMAL)
        }
        syncUnlockUi()
        rebuildCourseAndJukeboxLists(_activePackDir.value, _activeManifest.value)
        _statusBanner.value = _strings.value.get("settings_unlock_reset_done")
    }

    private fun recordStaffCreditsCompletion(stageCode: String, isInteractiveMode: Boolean) {
        val prevCount = staffCreditsUnlock.snapshot.completedCount
        val prevUnlocked = staffCreditsUnlock.isUnlocked
        val trigger = staffCreditsUnlock.onCourseCompleted(stageCode, isInteractiveMode = isInteractiveMode)
        val snap = staffCreditsUnlock.snapshot
        if (snap.completedCount != prevCount || staffCreditsUnlock.isUnlocked != prevUnlocked || trigger != StaffCreditsTrigger.NONE) {
            _staffCreditsUnlocked.value = staffCreditsUnlock.isUnlocked
            _staffCreditsCount.value = snap.completedCount
            scope.launch(Dispatchers.IO) { storage.staffCreditsStore.save(snap) }
            if (trigger == StaffCreditsTrigger.QUEUE_NEXT_LINEAR) {
                buildExtraLinearEntry(StaffCreditsUnlock.STAFF_CREDITS_TRACK_ID)?.let { entry ->
                    enqueuePlayNext(entry)
                }
                _statusBanner.value = _strings.value.get("staff_credits_unlocked_toast")
            }
            if (staffCreditsUnlock.isUnlocked != prevUnlocked) {
                rebuildCourseAndJukeboxLists(_activePackDir.value, _activeManifest.value)
            }
        }
    }

    private fun creditUnlockListening(st: PlaybackSession.State, rawCourseCode: String) {
        val normalized = SpecialCupRules.normalizeStageCode(rawCourseCode)
        if (normalized.isBlank()) return
        val isInteractiveMode = !st.linear
        val seekSeq = session.seekSequence
        val speed = session.currentPlaybackSpeed.toDouble().coerceIn(1.0, 2.5)
        val nowMs = System.currentTimeMillis()

        // 1. Track the 3 courses excluded from SpecialCupRules (Rainbow, BigTree, SFCMarioCircuit)
        //    toward the 30-course Staff Credits unlock.
        val canonicalMain = StaffCreditsUnlock.resolveMainCourseCode(normalized)
        if (canonicalMain != null && canonicalMain in EXTRA_MAIN_COURSES && canonicalMain !in staffCreditsUnlock.snapshot.completedCourses) {
            if (extraLastSeekSeq != seekSeq) {
                if (extraLastSeekSeq >= 0L) extraCourseListener.stopped()
                extraLastSeekSeq = seekSeq
            }
            if (extraCourseListener.snapshot.currentStage != canonicalMain) {
                val sr = st.sampleRate.takeIf { it > 0 } ?: 48_000
                extraCourseListener.begin(canonicalMain, st.totalFrames.coerceAtLeast(0L), sr)
                extraLastWallMs = nowMs
            }
            if (!st.playing && !st.paused) {
                extraCourseListener.stopped()
            }
            val wallDelta = if (extraLastWallMs > 0L) (nowMs - extraLastWallMs).coerceAtLeast(1L) else 1_000L
            extraLastWallMs = nowMs
            val extraOutcome = extraCourseListener.sampleContinuous(
                frames = st.positionFrames.coerceAtLeast(0L),
                playing = st.playing && !st.paused,
                wallDeltaMs = wallDelta,
                maxPlaybackSpeed = speed,
            )
            if (extraOutcome.ignoredReason == null && canonicalMain in extraOutcome.state.completedStages) {
                recordStaffCreditsCompletion(canonicalMain, isInteractiveMode = isInteractiveMode)
            }
        }

        // 2. Track the 27 eligible courses toward Special Cup unlock & mirror completions into Staff Credits.
        val rules = unlockEngine ?: return
        val bridge = listeningBridge ?: return
        if (SpecialCupRules.isExcludedFromUnlock(normalized)) return
        val stage = rules.resolveEligibleStage(normalized) ?: return

        val before = bridge.snapshot
        if (lastUnlockSeekSeq != seekSeq) {
            if (lastUnlockSeekSeq >= 0L) bridge.stopped()
            lastUnlockSeekSeq = seekSeq
        }
        if (bridge.snapshot.currentStage != stage) {
            val sr = st.sampleRate.takeIf { it > 0 } ?: 48_000
            bridge.begin(stage, st.totalFrames.coerceAtLeast(0L), sr)
            lastUnlockWallMs = nowMs
        }
        if (!st.playing && !st.paused) {
            bridge.stopped()
        }
        val wallDelta = if (lastUnlockWallMs > 0L) (nowMs - lastUnlockWallMs).coerceAtLeast(1L) else 1_000L
        lastUnlockWallMs = nowMs

        val outcome = bridge.sampleContinuous(
            frames = st.positionFrames.coerceAtLeast(0L),
            playing = st.playing && !st.paused,
            wallDeltaMs = wallDelta,
            maxPlaybackSpeed = speed,
        )
        if (outcome.ignoredReason != null) return

        val after = outcome.state
        if (stage in after.completedStages && (stage !in before.completedStages || stage !in staffCreditsUnlock.snapshot.completedCourses)) {
            recordStaffCreditsCompletion(stage, isInteractiveMode = isInteractiveMode)
        }

        val milestone = after.completedStages.size != before.completedStages.size ||
            after.entitled != before.entitled ||
            after.ceremony != before.ceremony ||
            outcome.offeredNow
        if (milestone || after != _unlockState.value) {
            unlockEngine = rules.withState(after)
            _unlockState.value = after
            syncUnlockUi()
        }
        val stageInProgress = stage !in after.completedStages
        if (milestone || (stageInProgress && nowMs - lastUnlockSaveMs >= 5_000L)) {
            lastUnlockSaveMs = nowMs
            scope.launch(Dispatchers.IO) { storage.unlockStore.save(after) }
        }
        if (outcome.newlyEntitled) {
            _statusBanner.value = _strings.value.get("unlock_mystery_notif_body")
        }
    }

    fun markQuizPassed() {
        val bridge = listeningBridge ?: return
        val next = bridge.passQuiz()
        unlockEngine = unlockEngine?.withState(next)
        _unlockState.value = next
        syncUnlockUi()
        scope.launch(Dispatchers.IO) { storage.unlockStore.save(next) }
    }

    fun passUnlockQuizAndStartCeremony() {
        markQuizPassed()
        launchSpecialCupCeremony(previewOnly = false)
    }

    fun launchSpecialCupCeremony(previewOnly: Boolean = false) {
        _debugUnlockBannerVisible.value = false
        _ceremonyPreviewOnly.value = previewOnly
        _ceremonyVisible.value = true
        if (!previewOnly) {
            val eng = unlockEngine
            val bridge = listeningBridge
            if (eng != null && bridge != null && (bridge.snapshot.ceremonyReady || bridge.snapshot.specialUnlocked)) {
                val started = eng.withState(bridge.snapshot).beginCeremony()
                bridge.seed(started)
                unlockEngine = eng.withState(started)
                _unlockState.value = started
                syncUnlockUi()
                scope.launch(Dispatchers.IO) { storage.unlockStore.save(started) }
            }
            val ceremonyItem = extraMusicCatalog.otherMusic.firstOrNull {
                it.id == "special_cup_appears" ||
                    it.id.contains("rainbow_appears", ignoreCase = true) ||
                    it.id.contains("ceremony", ignoreCase = true)
            } ?: extraMusicCatalog.shortSounds.firstOrNull { it.asset.stem.contains("RainbowAppears", ignoreCase = true) }
                ?.let { ExtraMusicCatalog.OtherMusicItem.LinearAsset(it.id, it.ostIndex, it.artwork, it.names, it.searchAliases, it.durationMs, it.asset) }

            if (ceremonyItem != null) {
                session.uninterruptible = true
                playExtraMusicItem(ceremonyItem, bypassVisibility = true)
            }
        }
    }

    fun exitCeremony() {
        val wasPreview = _ceremonyPreviewOnly.value
        _ceremonyVisible.value = false
        _ceremonyPreviewOnly.value = false
        if (!wasPreview) {
            session.uninterruptible = false
            session.stop()
            val eng = unlockEngine
            val bridge = listeningBridge
            if (eng != null && bridge != null && bridge.snapshot.ceremony == SpecialCupUnlock.CeremonyPhase.PLAYING) {
                val left = eng.withState(bridge.snapshot).leaveCeremonyEarly()
                bridge.seed(left)
                unlockEngine = eng.withState(left)
                _unlockState.value = left
                syncUnlockUi()
                scope.launch(Dispatchers.IO) { storage.unlockStore.save(left) }
            }
        }
    }

    private fun completeSpecialCupCeremony() {
        session.uninterruptible = false
        _ceremonyVisible.value = false
        _ceremonyPreviewOnly.value = false
        val eng = unlockEngine ?: return
        val bridge = listeningBridge ?: return
        if (bridge.snapshot.ceremony == SpecialCupUnlock.CeremonyPhase.PLAYING) {
            val next = eng.withState(bridge.snapshot).finishCeremony(reachedEnd = true)
            bridge.seed(next)
            unlockEngine = eng.withState(next)
            _unlockState.value = next
            syncUnlockUi()
            scope.launch(Dispatchers.IO) { storage.unlockStore.save(next) }
            rebuildCourseAndJukeboxLists(_activePackDir.value, _activeManifest.value)
        }
    }

    fun dismissCongratulations() {
        val eng = unlockEngine ?: return
        val bridge = listeningBridge ?: return
        val current = eng.withState(bridge.snapshot)
        if (current.owesCongratulations) {
            val next = current.markCongratulated()
            bridge.seed(next)
            unlockEngine = eng.withState(next)
            _unlockState.value = next
            syncUnlockUi()
            scope.launch(Dispatchers.IO) { storage.unlockStore.save(next) }
        }
    }

    companion object {
        val EXTRA_MAIN_COURSES: Set<String> = setOf("Rainbow", "BigTree", "SFCMarioCircuit")
    }

    // ---- Settings, Backup/Restore, M3U Export & Update Checker ----

    fun updateSettings(transform: (DesktopSettings) -> DesktopSettings) {
        val prev = _settings.value
        val next = transform(prev)
        _settings.value = next
        if (next.languageTag != prev.languageTag) {
            _strings.value = DesktopStrings.load(next.languageTag)
            rebuildDailyRecommendations(_courses.value, _jukeboxCatalog.value)
        }
        applyAudioSettingsToSession(next)
        if (next.loopPolicy != prev.loopPolicy) {
            applyLiveNonInteractiveLoopConfig(next.loopPolicy)
        }
        scope.launch(Dispatchers.IO) { storage.saveSettings(next) }
    }

    private fun applyAudioSettingsToSession(s: DesktopSettings) {
        session.setOutputTrim(OutputTrim(s.outputTrimGainDb, s.outputTrimCeilingDb))
        session.setMasterDsp(s.dspConfig)
        session.setPlaybackRate(s.rateConfig)
        session.setVisualizerEnabled(s.liveVisualizerEnabled)
    }

    fun exportBackupToFile(file: File): Result<Unit> = runCatching {
        val json = UserBackupManager.exportAllFromDir(
            dir = storage.rootDir,
            appVersion = DesktopStorage.APP_VERSION,
            preferences = _settings.value.toBackupPreferences(),
        ).getOrThrow()
        file.writeText(json, Charsets.UTF_8)
    }

    fun importBackupFromFile(file: File, mode: BackupRestoreMode): Result<BackupRestoreSummary> = runCatching {
        val payload = UserBackupManager.parseBackupJson(file.readText(Charsets.UTF_8)).getOrThrow()
        val summary = UserBackupManager.applyBackupToDir(
            dir = storage.rootDir,
            payload = payload,
            mode = mode,
            onReplacePreferences = { prefs -> updateSettings { it.applyingBackupPreferences(prefs) } },
        ).getOrThrow()
        reloadUserStores()
        summary
    }

    fun exportPlaylistsM3uToFile(file: File): Result<Unit> = runCatching {
        val m3u = UserBackupManager.exportPlaylistsToM3u(
            playlists = _playlists.value,
            catalog = _jukeboxCatalog.value,
        ) { entryId ->
            resolveRefTitle(entryId) to -1
        }
        file.writeText(m3u, Charsets.UTF_8)
    }

    fun checkForUpdates() {
        if (_checkingUpdate.value) return
        _checkingUpdate.value = true
        scope.launch {
            _updateResult.value = UpdateChecker.checkForUpdates(DesktopStorage.APP_VERSION)
            _checkingUpdate.value = false
        }
    }

    fun dismissStatusBanner() {
        _statusBanner.value = null
    }

    fun shutdown() {
        pollJob?.cancel()
        cancelActiveSeek()
        gapJob?.cancel()
        pureFreeRoamDurationJob?.cancel()
        invalidatePreload()
        session.release()
        DesktopOsBridge.shutdownSmtc()
        scope.cancel()
    }

    private fun readAssetText(path: String): String? = runCatching {
        DesktopPlayerController::class.java.classLoader
            .getResourceAsStream(path)
            ?.bufferedReader(Charsets.UTF_8)
            ?.use { it.readText() }
    }.getOrNull()
}
