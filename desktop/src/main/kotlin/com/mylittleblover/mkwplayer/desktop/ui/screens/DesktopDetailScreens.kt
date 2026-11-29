package com.mylittleblover.mkwplayer.desktop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mylittleblover.mkwplayer.audio.EqualizerPreset
import com.mylittleblover.mkwplayer.audio.MasterDspStateConfig
import com.mylittleblover.mkwplayer.desktop.art.DesktopArtworkCache
import com.mylittleblover.mkwplayer.desktop.art.PackOrVectorArtwork
import com.mylittleblover.mkwplayer.desktop.art.rememberPackArtwork
import com.mylittleblover.mkwplayer.desktop.i18n.LocalDesktopStrings
import com.mylittleblover.mkwplayer.desktop.i18n.dstr
import com.mylittleblover.mkwplayer.desktop.i18n.str
import com.mylittleblover.mkwplayer.desktop.player.DesktopPlayerController
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadge
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadgeTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwButtonSize
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwCard
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDialog
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDivider
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwFilterPill
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwGhostButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButtonTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwInsetBox
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwOptionRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwPrimaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwRoseButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSecondaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSectionHeader
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSegmentedBar
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSlider
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSurfaceTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSwitch
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwTextField
import com.mylittleblover.mkwplayer.desktop.ui.kit.equalizerPresetLabel
import com.mylittleblover.mkwplayer.desktop.ui.kit.formatMillisMmSs
import com.mylittleblover.mkwplayer.desktop.ui.kit.freeRoamModeLabel
import com.mylittleblover.mkwplayer.desktop.ui.kit.roadRuleModeLabel
import com.mylittleblover.mkwplayer.desktop.ui.kit.suiteVariantLabel
import com.mylittleblover.mkwplayer.jukebox.FreeRoamJukeboxCatalog
import com.mylittleblover.mkwplayer.library.PlaylistItemRef
import com.mylittleblover.mkwplayer.routes.CustomRouteEdgeConfig
import com.mylittleblover.mkwplayer.routes.OfficialRouteKind
import com.mylittleblover.mkwplayer.routes.RoadJukeboxCatalog
import java.io.File

/**
 * Exact 1:1 Desktop counterpart of Android `CoursePage` & `ExtraInteractiveDetailPage`:
 * - Hero banner (`cover_*.webp` + naked `stage_*.png` diorama + Favorite + Open Interactive + Arrange Flow)
 * - Complete Official Suites (Suite A / A Alt / B / C / D / Knockout Tour Suite)
 * - Custom Flow Presets (Play, Edit in Flow Editor, Duplicate, Delete)
 */
@Composable
fun DesktopCourseDetailScreen(
    controller: DesktopPlayerController,
    courseCode: String,
    onOpenInteractive: (String) -> Unit,
    onOpenFlowEditor: (courseCode: String, presetId: String?) -> Unit,
) {
    val strings = LocalDesktopStrings.current
    val packDir by controller.activePackDir.collectAsState()
    val courses by controller.courses.collectAsState()
    val favorites by controller.favorites.collectAsState()
    val allPresets by controller.coursePresets.collectAsState()

    val cleanCode = courseCode.removeSuffix("_00")
    val courseItem = remember(courses, cleanCode) { courses.firstOrNull { it.code.equals(cleanCode, ignoreCase = true) } }
    val medleys = remember(courseItem, cleanCode) {
        courseItem?.medleys ?: controller.courseMedleyCatalog?.forCourse(cleanCode).orEmpty()
    }
    val userPresets = remember(allPresets, cleanCode) {
        allPresets.filter { it.courseCode.equals(cleanCode, ignoreCase = true) }
    }
    val title = strings.localizedName(cleanCode, cleanCode)
    val favKey = "course:$cleanCode"
    val isFav = favKey in favorites || cleanCode in favorites
    val cover = rememberPackArtwork(packDir, DesktopArtworkCache.courseCoverCandidates(cleanCode))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // 1. Course Hero Header Card
        item(key = "course-hero") {
            Surface(
                shape = MkwKitTokens.Shape.card,
                color = MkwKitTokens.Palette.ink,
                border = BorderStroke(1.dp, MkwKitTokens.Palette.hairline),
                modifier = Modifier.fillMaxWidth().height(216.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (cover != null) {
                        Image(
                            bitmap = cover.bitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            filterQuality = FilterQuality.High,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color(0x33000000), Color(0xD8000000)))),
                    )
                    PackOrVectorArtwork(
                        packDir = packDir,
                        packCandidates = DesktopArtworkCache.mapStagePinCandidates(cleanCode),
                        vectorName = DesktopArtworkCache.stageVectorName(cleanCode),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(18.dp)
                            .size(92.dp),
                    )
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        MkwBadge(text = str("discovery_course_music"), tone = MkwBadgeTone.Scrim, tabular = false)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = str("discovery_interactive_note"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                            }
                            MkwIconButton(
                                icon = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = str(if (isFav) "discovery_favorite_remove" else "discovery_favorite_add"),
                                tone = MkwIconButtonTone.Scrim,
                                tintOverride = if (isFav) MkwKitTokens.Palette.crimson else Color.White,
                                onClick = { controller.toggleFavorite(favKey) },
                            )
                            MkwPrimaryButton(
                                text = str("discovery_open_player"),
                                leadingIcon = Icons.Rounded.GraphicEq,
                                enabled = courseItem?.hasPackAudio != false,
                                onClick = { onOpenInteractive(cleanCode) },
                            )
                            MkwSecondaryButton(
                                text = str("discovery_open_flow_editor"),
                                leadingIcon = Icons.Rounded.Tune,
                                enabled = courseItem?.hasPackAudio != false,
                                onClick = { onOpenFlowEditor(cleanCode, null) },
                            )
                        }
                    }
                }
            }
        }

        // 2. Official Course Suites (Suite A / A Alt / B / C / D / Knockout Tour Suite)
        item(key = "hdr-suites") {
            MkwSectionHeader(
                title = str("console_medleys_section"),
                subtitle = dstr("medleys_count", medleys.size),
            )
        }
        if (medleys.isEmpty()) {
            item(key = "suites-empty") {
                MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = str("discovery_suite_note"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MkwKitTokens.Palette.inkSecondary,
                    )
                }
            }
        } else {
            items(medleys, key = { it.id }) { medley ->
                MkwCard(
                    onClick = { controller.playCourseMedley(medley) },
                    tone = MkwSurfaceTone.Porcelain,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(MkwKitTokens.Shape.thumb)
                                .background(MkwKitTokens.Palette.rose),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.MusicNote, null, tint = MkwKitTokens.Palette.crimson, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = suiteVariantLabel(strings, medley.normalizedSuiteVariant),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MkwKitTokens.Palette.ink,
                            )
                            Text(
                                text = formatMillisMmSs(medley.durationMs),
                                style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                                color = MkwKitTokens.Palette.inkSecondary,
                            )
                        }
                        MkwRoseButton(
                            text = str("discovery_start"),
                            leadingIcon = Icons.Rounded.PlayArrow,
                            size = MkwButtonSize.Compact,
                            onClick = { controller.playCourseMedley(medley) },
                        )
                    }
                }
            }
        }

        // 3. User Custom Flow Presets
        item(key = "hdr-user-presets") {
            MkwSectionHeader(
                title = str("preset_user_title"),
                action = {
                    MkwPrimaryButton(
                        text = str("preset_new"),
                        leadingIcon = Icons.Rounded.Add,
                        size = MkwButtonSize.Compact,
                        onClick = { onOpenFlowEditor(cleanCode, null) },
                    )
                },
            )
        }
        if (userPresets.isEmpty()) {
            item(key = "presets-empty") {
                MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = dstr("flow_no_saved_presets"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MkwKitTokens.Palette.inkSecondary,
                    )
                }
            }
        } else {
            items(userPresets, key = { it.id }) { preset ->
                MkwCard(
                    onClick = { controller.previewCustomFlow(preset) },
                    tone = MkwSurfaceTone.Porcelain,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MkwKitTokens.Palette.ink,
                            )
                            Text(
                                text = "${preset.steps.size} ${str("flow_editor_steps_title")}",
                                style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                                color = MkwKitTokens.Palette.inkSecondary,
                            )
                        }
                        MkwRoseButton(
                            text = str("discovery_start"),
                            leadingIcon = Icons.Rounded.PlayArrow,
                            size = MkwButtonSize.Compact,
                            onClick = { controller.previewCustomFlow(preset) },
                        )
                        MkwIconButton(
                            icon = Icons.Rounded.Edit,
                            contentDescription = str("preset_edit"),
                            visualSize = 34.dp,
                            onClick = { onOpenFlowEditor(cleanCode, preset.id) },
                        )
                        MkwIconButton(
                            icon = Icons.Rounded.ContentCopy,
                            contentDescription = str("preset_duplicate"),
                            visualSize = 34.dp,
                            onClick = { controller.duplicateCoursePreset(preset) },
                        )
                        MkwIconButton(
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = str("preset_delete"),
                            visualSize = 34.dp,
                            onClick = { controller.deleteCoursePreset(preset.id) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Exact 1:1 Desktop counterpart of Android `DiscoveryCup` & `DiscoveryCustomRouteDetail`:
 * - Official Cup/Rally emblem (`cup_*.png` / `sv_*.png`) or Custom Route header
 * - Road Music Rule mode pills, Route Suite Mode (Game Suite vs Complete Suite), Loop Whole Route
 * - Per-Route Pure Free Roam Config (`enabled`, `trackPool`, `controlMode`, `defaultTracksPerLeg`, `freeRoamMode`)
 * - Stop timeline with per-edge road music mute/custom track picker
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesktopRouteDetailScreen(
    controller: DesktopPlayerController,
    officialRouteId: String? = null,
    customRouteId: String? = null,
    onOpenCourse: (String) -> Unit,
    onOpenWorldMap: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalDesktopStrings.current
    val lang = strings.languageTag
    val packDir by controller.activePackDir.collectAsState()
    val customRoutes by controller.customRoutes.collectAsState()
    val catalog by controller.jukeboxCatalog.collectAsState()
    val unlockUi by controller.unlockUi.collectAsState()

    val officialRoute = remember(officialRouteId, unlockUi.specialUnlocked) {
        officialRouteId?.let { id ->
            controller.officialRoutes?.visible(unlockUi.specialUnlocked)?.firstOrNull { it.id == id }
        }
    }
    val customRoute = remember(customRouteId, customRoutes) {
        customRouteId?.let { id -> customRoutes.firstOrNull { it.id == id } }
    }

    if (officialRoute == null && customRoute == null) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(str("discovery_empty"), color = MkwKitTokens.Palette.inkSecondary)
        }
        return
    }

    var loopWholeRoute by remember(officialRoute?.id, customRoute?.id, customRoute?.loopWholeRoute) {
        mutableStateOf(customRoute?.loopWholeRoute ?: false)
    }
    var roadRuleMode by remember(officialRoute?.id, customRoute?.id, customRoute?.roadRuleMode) {
        mutableStateOf(
            customRoute?.roadRuleMode ?: if (officialRoute?.kind == OfficialRouteKind.RALLY) {
                RoadJukeboxCatalog.RoadMusicRuleMode.KNOCKOUT_DIRECT
            } else {
                RoadJukeboxCatalog.RoadMusicRuleMode.AUTO
            },
        )
    }
    var routeSuiteMode by remember(officialRoute?.id, customRoute?.id, customRoute?.routeSuiteMode) {
        mutableStateOf(customRoute?.routeSuiteMode ?: RoadJukeboxCatalog.RouteSuiteMode.GAME_SUITE)
    }
    var pureFreeRoam by remember(officialRoute?.id, customRoute?.id, customRoute?.pureFreeRoamConfig) {
        mutableStateOf(customRoute?.pureFreeRoamConfig ?: RoadJukeboxCatalog.PureFreeRoamConfig())
    }
    val stops = remember(officialRoute, customRoute) {
        officialRoute?.stops?.map { it.stageCode.removeSuffix("_00") }
            ?: customRoute?.stops?.map { it.stageCode.removeSuffix("_00") }.orEmpty()
    }
    var edges by remember(officialRoute?.id, customRoute?.id, customRoute?.edges) {
        mutableStateOf(
            customRoute?.edges ?: (0 until (stops.size - 1).coerceAtLeast(0)).map { idx ->
                CustomRouteEdgeConfig(from = stops[idx], to = stops[idx + 1])
            },
        )
    }
    var pickingEdgeIndex by remember { mutableStateOf<Int?>(null) }

    fun persistIfCustom(
        nextLoop: Boolean = loopWholeRoute,
        nextRule: RoadJukeboxCatalog.RoadMusicRuleMode = roadRuleMode,
        nextSuite: RoadJukeboxCatalog.RouteSuiteMode = routeSuiteMode,
        nextPfr: RoadJukeboxCatalog.PureFreeRoamConfig = pureFreeRoam,
        nextEdges: List<CustomRouteEdgeConfig> = edges,
    ) {
        val target = customRoute ?: return
        controller.updateCustomRoute(
            target.copy(
                loopWholeRoute = nextLoop,
                roadRuleMode = nextRule,
                routeSuiteMode = nextSuite,
                pureFreeRoamConfig = nextPfr.normalized(),
                edges = nextEdges,
            ),
        )
    }

    val routeTitle = officialRoute?.displayName(lang) ?: customRoute!!.name
    val jukeboxByKey = remember(catalog) { catalog.allItems.associate { (t, g) -> t.track.key to (t to g) } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Header Card
        item(key = "route-header") {
            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (officialRoute != null) {
                        PackOrVectorArtwork(
                            packDir = packDir,
                            packCandidates = DesktopArtworkCache.routeEmblemCandidates(officialRoute.id),
                            vectorName = DesktopArtworkCache.routeVectorName(officialRoute.id),
                            modifier = Modifier.size(64.dp),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(MkwKitTokens.Shape.card)
                                .background(MkwKitTokens.Palette.rose),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Route, null, tint = MkwKitTokens.Palette.crimson, modifier = Modifier.size(28.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = routeTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MkwKitTokens.Palette.ink,
                        )
                        Text(
                            text = "${strings.plural("route_stops_plurals", stops.size, stops.size)} · ${strings.plural("route_legs_plurals", edges.size, edges.size)}",
                            style = MkwKitTokens.tabular(MaterialTheme.typography.bodySmall),
                            color = MkwKitTokens.Palette.inkSecondary,
                        )
                    }
                    MkwPrimaryButton(
                        text = str("route_play"),
                        leadingIcon = Icons.Rounded.PlayArrow,
                        onClick = {
                            if (officialRoute != null) {
                                controller.playOfficialRoute(
                                    route = officialRoute,
                                    loopWholeRoute = loopWholeRoute,
                                    roadRuleMode = roadRuleMode,
                                    routeSuiteMode = routeSuiteMode,
                                    pureFreeRoamConfig = pureFreeRoam,
                                    edgeConfigs = edges,
                                )
                            } else {
                                controller.playCustomRoute(
                                    customRoute!!.copy(
                                        loopWholeRoute = loopWholeRoute,
                                        roadRuleMode = roadRuleMode,
                                        routeSuiteMode = routeSuiteMode,
                                        pureFreeRoamConfig = pureFreeRoam,
                                        edges = edges,
                                    ),
                                )
                            }
                        },
                    )
                    MkwSecondaryButton(
                        text = str("discovery_view_map"),
                        leadingIcon = Icons.Rounded.Map,
                        onClick = onOpenWorldMap,
                    )
                    if (customRoute != null) {
                        MkwIconButton(
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = str("route_delete"),
                            tintOverride = MkwKitTokens.Palette.danger,
                            onClick = {
                                controller.deleteCustomRoute(customRoute.id)
                                onBack()
                            },
                        )
                    }
                }
            }
        }

        // 2. Route Rules, Suite Mode & Per-Route Pure Free Roam Config
        item(key = "route-config") {
            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                Text(
                    text = str("route_rule_mode_label"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MkwKitTokens.Palette.ink,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    RoadJukeboxCatalog.RoadMusicRuleMode.entries.forEach { mode ->
                        MkwFilterPill(
                            label = roadRuleModeLabel(strings, mode),
                            selected = roadRuleMode == mode,
                            onClick = {
                                roadRuleMode = mode
                                persistIfCustom(nextRule = mode)
                            },
                        )
                    }
                }

                MkwDivider()

                Text(
                    text = str("route_suite_mode_label"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MkwKitTokens.Palette.ink,
                )
                MkwSegmentedBar(
                    items = RoadJukeboxCatalog.RouteSuiteMode.entries,
                    selected = routeSuiteMode,
                    labelOf = { m ->
                        when (m) {
                            RoadJukeboxCatalog.RouteSuiteMode.GAME_SUITE -> strings.get("route_suite_mode_game")
                            RoadJukeboxCatalog.RouteSuiteMode.COMPLETE_SUITE -> strings.get("route_suite_mode_complete")
                        }
                    },
                    onSelect = {
                        routeSuiteMode = it
                        persistIfCustom(nextSuite = it)
                    },
                )

                MkwDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(str("route_loop_whole"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(str("route_loop_whole_desc"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.inkSecondary)
                    }
                    MkwSwitch(
                        checked = loopWholeRoute,
                        onCheckedChange = {
                            loopWholeRoute = it
                            persistIfCustom(nextLoop = it)
                        },
                    )
                }

                MkwDivider()

                // Per-Route Pure Free Roam (1:1 Android PureFreeRoamConfig!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(str("route_pure_freeroam_title"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(str("route_pure_freeroam_desc"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.inkSecondary)
                    }
                    MkwSwitch(
                        checked = pureFreeRoam.enabled,
                        onCheckedChange = { enabled ->
                            val next = pureFreeRoam.copy(enabled = enabled).normalized()
                            pureFreeRoam = next
                            persistIfCustom(nextPfr = next)
                        },
                    )
                }

                if (pureFreeRoam.enabled) {
                    Spacer(Modifier.height(4.dp))
                    MkwSegmentedBar(
                        items = RoadJukeboxCatalog.PureFreeRoamTrackPool.entries,
                        selected = pureFreeRoam.trackPool,
                        labelOf = { pool ->
                            when (pool) {
                                RoadJukeboxCatalog.PureFreeRoamTrackPool.ROUTE_RULES -> strings.get("route_pure_freeroam_pool_route")
                                RoadJukeboxCatalog.PureFreeRoamTrackPool.GAME_FREE_ROAM -> strings.get("route_pure_freeroam_pool_game")
                            }
                        },
                        onSelect = { pool ->
                            val next = pureFreeRoam.copy(trackPool = pool).normalized()
                            pureFreeRoam = next
                            persistIfCustom(nextPfr = next)
                        },
                    )
                    if (pureFreeRoam.trackPool == RoadJukeboxCatalog.PureFreeRoamTrackPool.GAME_FREE_ROAM) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(
                                FreeRoamJukeboxCatalog.FreeRoamMode.AUTO_CLOCK,
                                FreeRoamJukeboxCatalog.FreeRoamMode.SOLO_DAY,
                                FreeRoamJukeboxCatalog.FreeRoamMode.SOLO_NIGHT,
                                FreeRoamJukeboxCatalog.FreeRoamMode.SOLO_ALL,
                                FreeRoamJukeboxCatalog.FreeRoamMode.FREEROAM_ONLY,
                            ).forEach { m ->
                                MkwFilterPill(
                                    label = freeRoamModeLabel(strings, m),
                                    selected = pureFreeRoam.freeRoamMode == m,
                                    onClick = {
                                        val next = pureFreeRoam.copy(freeRoamMode = m).normalized()
                                        pureFreeRoam = next
                                        persistIfCustom(nextPfr = next)
                                    },
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val countText = if (pureFreeRoam.defaultTracksPerLeg == 1) {
                            str("route_pure_freeroam_tracks_one")
                        } else {
                            str("route_pure_freeroam_tracks_fmt", pureFreeRoam.defaultTracksPerLeg)
                        }
                        Text(
                            text = "${str("route_pure_freeroam_tracks_per_leg_label")} · $countText",
                            style = MkwKitTokens.tabular(MaterialTheme.typography.labelLarge),
                            color = MkwKitTokens.Palette.ink,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MkwIconButton(
                                icon = Icons.Rounded.Remove,
                                contentDescription = "-",
                                visualSize = 32.dp,
                                enabled = pureFreeRoam.defaultTracksPerLeg > 1,
                                onClick = {
                                    val next = pureFreeRoam.copy(defaultTracksPerLeg = pureFreeRoam.defaultTracksPerLeg - 1).normalized()
                                    pureFreeRoam = next
                                    persistIfCustom(nextPfr = next)
                                },
                            )
                            MkwIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "+",
                                visualSize = 32.dp,
                                enabled = pureFreeRoam.defaultTracksPerLeg < 10,
                                onClick = {
                                    val next = pureFreeRoam.copy(defaultTracksPerLeg = pureFreeRoam.defaultTracksPerLeg + 1).normalized()
                                    pureFreeRoam = next
                                    persistIfCustom(nextPfr = next)
                                },
                            )
                        }
                    }
                }
            }
        }

        // 3. Stops & Per-Edge Road Music Timeline
        item(key = "route-stops-hdr") {
            MkwSectionHeader(title = str("discovery_course_order"))
        }
        itemsIndexed(stops, key = { idx, code -> "stop-$idx-$code" }) { idx, code ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val variant = RoadJukeboxCatalog.resolveSuiteVariantForStop(
                    officialKind = officialRoute?.kind,
                    suiteMode = routeSuiteMode,
                    stopIndex = idx,
                    stopCount = stops.size,
                    stageCode = code,
                    roadRuleMode = roadRuleMode,
                )
                MkwCard(
                    onClick = { onOpenCourse(code) },
                    tone = MkwSurfaceTone.Porcelain,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MkwBadge(text = "${idx + 1}", tone = MkwBadgeTone.Crimson)
                        PackOrVectorArtwork(
                            packDir = packDir,
                            packCandidates = DesktopArtworkCache.mapStagePinCandidates(code),
                            vectorName = DesktopArtworkCache.stageVectorName(code),
                            modifier = Modifier.size(36.dp),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.localizedName(code, code),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MkwKitTokens.Palette.ink,
                            )
                            Text(
                                text = if (pureFreeRoam.enabled) str("route_pure_freeroam_title")
                                else suiteVariantLabel(strings, variant),
                                style = MaterialTheme.typography.labelSmall,
                                color = MkwKitTokens.Palette.inkSecondary,
                            )
                        }
                    }
                }

                // Connecting Road Edge between Stop idx -> idx + 1
                val edge = edges.getOrNull(idx)
                if (edge != null) {
                    val overrideTitle = edge.selectedJukeboxKey?.let { key ->
                        val clean = key.removePrefix(PlaylistItemRef.PREFIX_JUKEBOX)
                        jukeboxByKey[clean]?.first?.displayTitle(lang)
                    }
                    MkwInsetBox(modifier = Modifier.fillMaxWidth().padding(start = 24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (edge.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                contentDescription = null,
                                tint = if (edge.musicEnabled) MkwKitTokens.Palette.crimson else MkwKitTokens.Palette.outlineInk,
                                modifier = Modifier.size(18.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${str("route_road_prefix")} ${strings.localizedName(edge.from)} → ${strings.localizedName(edge.to)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MkwKitTokens.Palette.ink,
                                )
                                Text(
                                    text = when {
                                        !edge.musicEnabled -> str("route_edge_music_muted")
                                        overrideTitle != null -> str("route_edge_music_override", overrideTitle)
                                        roadRuleMode == RoadJukeboxCatalog.RoadMusicRuleMode.KNOCKOUT_DIRECT && !pureFreeRoam.enabled ->
                                            "${str("route_edge_music_knockout_direct")} · ${str("route_handover_outro_next_pre")}"
                                        else -> str("route_edge_music_auto")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (roadRuleMode == RoadJukeboxCatalog.RoadMusicRuleMode.KNOCKOUT_DIRECT && !pureFreeRoam.enabled && overrideTitle == null && edge.musicEnabled) {
                                        MkwKitTokens.Palette.crimson
                                    } else {
                                        MkwKitTokens.Palette.inkSecondary
                                    },
                                )
                            }
                            MkwGhostButton(
                                text = str("route_pick_edge_track"),
                                size = MkwButtonSize.Compact,
                                onClick = { pickingEdgeIndex = idx },
                            )
                            MkwSwitch(
                                checked = edge.musicEnabled,
                                onCheckedChange = { enabled ->
                                    val updated = edges.toMutableList().apply {
                                        this[idx] = edge.copy(musicEnabled = enabled)
                                    }
                                    edges = updated
                                    persistIfCustom(nextEdges = updated)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    // Per-Edge Road Music Picker Dialog
    val activeEdgeIdx = pickingEdgeIndex
    if (activeEdgeIdx != null && activeEdgeIdx in edges.indices) {
        val edge = edges[activeEdgeIdx]
        var filter by remember(activeEdgeIdx) { mutableStateOf("") }
        val poolCodes = remember(edge) {
            controller.roadPool?.candidatesFor(edge.from, edge.to).orEmpty().toSet()
        }
        val candidates = remember(catalog, poolCodes, filter, lang) {
            val all = catalog.allItems
            val prioritized = if (poolCodes.isNotEmpty() && filter.isBlank()) {
                all.filter { (t, _) -> t.jukeboxCode in poolCodes } + all.filterNot { (t, _) -> t.jukeboxCode in poolCodes }.take(40)
            } else {
                all.filter { (t, g) -> filter.isBlank() || t.matches(filter, listOf(g.localizedName(lang))) }.take(60)
            }
            prioritized
        }
        MkwDialog(
            onDismissRequest = { pickingEdgeIndex = null },
            title = str("route_pick_edge_track"),
            dismissButton = {
                MkwGhostButton(
                    text = str("route_clear_override"),
                    onClick = {
                        val updated = edges.toMutableList().apply {
                            this[activeEdgeIdx] = edge.copy(musicEnabled = true, selectedJukeboxKey = null)
                        }
                        edges = updated
                        persistIfCustom(nextEdges = updated)
                        pickingEdgeIndex = null
                    },
                )
            },
            confirmButton = {
                MkwSecondaryButton(
                    text = str("discovery_cancel"),
                    size = MkwButtonSize.Compact,
                    onClick = { pickingEdgeIndex = null },
                )
            },
        ) {
            MkwTextField(
                value = filter,
                onValueChange = { filter = it },
                placeholder = str("discovery_search_jukebox"),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(candidates, key = { it.first.track.key }) { (item, game) ->
                    val selected = edge.selectedJukeboxKey?.removePrefix(PlaylistItemRef.PREFIX_JUKEBOX) == item.track.key
                    MkwOptionRow(
                        headline = item.displayTitle(lang),
                        supporting = game.localizedName(lang),
                        selected = selected,
                        onClick = {
                            val updated = edges.toMutableList().apply {
                                this[activeEdgeIdx] = edge.copy(
                                    musicEnabled = true,
                                    selectedJukeboxKey = "${PlaylistItemRef.PREFIX_JUKEBOX}${item.track.key}",
                                )
                            }
                            edges = updated
                            persistIfCustom(nextEdges = updated)
                            pickingEdgeIndex = null
                        },
                    )
                }
            }
        }
    }
}

/**
 * Exact 1:1 Desktop counterpart of Android `DiscoveryPlaylist` & `DiscoveryFavoritesPlaylist`:
 * - Native cross-track handover toggle
 * - Play All / Shuffle / Play from Index
 * - Move Up / Move Down reorder, per-entry preset & native handover config dialog, Remove
 */
@Composable
fun DesktopPlaylistDetailScreen(
    controller: DesktopPlayerController,
    playlistId: String?,
    isFavorites: Boolean,
    onOpenCourse: (String) -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalDesktopStrings.current
    val playlists by controller.playlists.collectAsState()
    val favorites by controller.favorites.collectAsState()
    val presets by controller.coursePresets.collectAsState()
    val unlockUi by controller.unlockUi.collectAsState()
    val staffUnlocked by controller.staffCreditsUnlocked.collectAsState()

    val specialUnlocked = unlockUi.specialUnlocked
    val playlist = remember(playlists, playlistId) { playlists.firstOrNull { it.id == playlistId } }
    if (!isFavorites && playlist == null) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(str("discovery_empty"), color = MkwKitTokens.Palette.inkSecondary)
        }
        return
    }

    val title = if (isFavorites) str("pinned_favorites_title") else playlist!!.name
    val refs = remember(isFavorites, favorites, playlist, specialUnlocked, staffUnlocked) {
        val raw = if (isFavorites) favorites.toList() else playlist!!.courseIds
        raw.filter { isRefVisible(it, specialUnlocked, controller) }
    }
    var configEntryIndex by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "pl-detail-hdr") {
            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MkwKitTokens.Palette.ink)
                        Text(
                            text = strings.plural("tracks_count_plurals", refs.size, refs.size),
                            style = MkwKitTokens.tabular(MaterialTheme.typography.bodySmall),
                            color = MkwKitTokens.Palette.inkSecondary,
                        )
                    }
                    MkwPrimaryButton(
                        text = str("discovery_playlist_play_all"),
                        leadingIcon = Icons.Rounded.PlayArrow,
                        enabled = refs.isNotEmpty(),
                        onClick = {
                            if (isFavorites) controller.playItemRefs(refs, title)
                            else controller.playPlaylistFrom(playlist!!, 0, shuffle = false)
                        },
                    )
                    MkwRoseButton(
                        text = str("jukebox_shuffle"),
                        leadingIcon = Icons.Rounded.Shuffle,
                        enabled = refs.isNotEmpty(),
                        onClick = {
                            if (isFavorites) controller.playItemRefs(refs.shuffled(), title)
                            else controller.playPlaylistFrom(playlist!!, 0, shuffle = true)
                        },
                    )
                    if (!isFavorites && playlist != null) {
                        MkwIconButton(
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = str("discovery_delete_playlist"),
                            tintOverride = MkwKitTokens.Palette.danger,
                            onClick = {
                                controller.deletePlaylist(playlist.id)
                                onBack()
                            },
                        )
                    }
                }

                if (!isFavorites && playlist != null) {
                    Spacer(Modifier.height(6.dp))
                    MkwDivider()
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(str("discovery_playlist_native_transition"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(str("discovery_playlist_native_transition_desc"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.inkSecondary)
                        }
                        MkwSwitch(
                            checked = playlist.nativeTransitionDefault,
                            onCheckedChange = { controller.setPlaylistNativeTransitionDefault(playlist.id, it) },
                        )
                    }
                }
            }
        }

        if (refs.isEmpty()) {
            item(key = "pl-detail-empty") {
                MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = str(if (isFavorites) "pinned_favorites_empty" else "discovery_playlist_tracks_empty"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MkwKitTokens.Palette.inkSecondary,
                    )
                }
            }
        } else {
            itemsIndexed(refs, key = { idx, ref -> "pl-item-$idx-$ref" }) { idx, ref ->
                val cfg = playlist?.configAt(idx)
                val presetName = cfg?.presetId?.let { pid -> presets.firstOrNull { it.id == pid }?.name }
                MkwCard(
                    onClick = {
                        if (isFavorites) controller.playItemRefs(refs.drop(idx) + refs.take(idx), title)
                        else controller.playPlaylistFrom(playlist!!, idx, shuffle = false)
                    },
                    tone = MkwSurfaceTone.Porcelain,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MkwKitTokens.tabular(MaterialTheme.typography.labelMedium),
                            color = MkwKitTokens.Palette.outlineInk,
                            modifier = Modifier.width(26.dp),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = controller.resolveRefTitle(ref),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MkwKitTokens.Palette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (presetName != null) {
                                Text(
                                    text = "${str("discovery_playlist_entry_preset")}: $presetName",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MkwKitTokens.Palette.crimson,
                                )
                            }
                        }
                        if (!isFavorites && playlist != null) {
                            MkwIconButton(
                                icon = Icons.Rounded.Tune,
                                contentDescription = str("discovery_playlist_entry_config"),
                                visualSize = 32.dp,
                                iconSize = 17.dp,
                                onClick = { configEntryIndex = idx },
                            )
                            MkwIconButton(
                                icon = Icons.Rounded.ArrowUpward,
                                contentDescription = str("discovery_move_up"),
                                visualSize = 30.dp,
                                iconSize = 16.dp,
                                enabled = idx > 0,
                                onClick = { controller.movePlaylistEntry(playlist.id, idx, idx - 1) },
                            )
                            MkwIconButton(
                                icon = Icons.Rounded.ArrowDownward,
                                contentDescription = str("discovery_move_down"),
                                visualSize = 30.dp,
                                iconSize = 16.dp,
                                enabled = idx < refs.lastIndex,
                                onClick = { controller.movePlaylistEntry(playlist.id, idx, idx + 1) },
                            )
                        }
                        MkwIconButton(
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = str("discovery_remove"),
                            visualSize = 32.dp,
                            iconSize = 17.dp,
                            onClick = {
                                if (isFavorites) controller.toggleFavorite(ref)
                                else controller.removePlaylistEntryAt(playlist!!.id, idx)
                            },
                        )
                    }
                }
            }
        }
    }

    // Per-Entry Arrangement Preset & Native Handover Dialog
    val cfgIdx = configEntryIndex
    if (!isFavorites && playlist != null && cfgIdx != null && cfgIdx in playlist.courseIds.indices) {
        val rawRef = playlist.courseIds[cfgIdx]
        val courseCode = rawRef.removePrefix("course:").removeSuffix("_00")
        val matchingPresets = presets.filter { it.courseCode.equals(courseCode, ignoreCase = true) }
        val existing = playlist.configAt(cfgIdx)
        MkwDialog(
            onDismissRequest = { configEntryIndex = null },
            title = str("discovery_playlist_entry_config"),
            confirmButton = {
                MkwSecondaryButton(text = str("interactive_close"), size = MkwButtonSize.Compact, onClick = { configEntryIndex = null })
            },
        ) {
            Text(str("discovery_playlist_entry_preset"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            MkwOptionRow(
                headline = str("preset_system_default"),
                selected = existing.presetId == null,
                onClick = {
                    controller.setPlaylistEntryConfig(playlist.id, cfgIdx, null, existing.nativeTransitionEnabled)
                },
            )
            matchingPresets.forEach { p ->
                MkwOptionRow(
                    headline = p.name,
                    selected = existing.presetId == p.id,
                    onClick = {
                        controller.setPlaylistEntryConfig(playlist.id, cfgIdx, p.id, existing.nativeTransitionEnabled)
                    },
                )
            }
            MkwDivider()
            Text(str("discovery_playlist_native_transition"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            listOf(
                null to str("discovery_playlist_entry_native_inherit"),
                true to str("discovery_playlist_entry_native_on"),
                false to str("discovery_playlist_entry_native_off"),
            ).forEach { (v, label) ->
                MkwOptionRow(
                    headline = label,
                    selected = existing.nativeTransitionEnabled == v,
                    onClick = {
                        controller.setPlaylistEntryConfig(playlist.id, cfgIdx, existing.presetId, v)
                    },
                )
            }
        }
    }
}

/**
 * Exact 1:1 Desktop counterpart of Android `EqualizerScreen` (`NavState.Detail.Equalizer`),
 * reachable from both Settings and Transport Dock.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesktopEqualizerDetailScreen(
    controller: DesktopPlayerController,
) {
    val strings = LocalDesktopStrings.current
    val settings by controller.settings.collectAsState()
    val dsp = settings.dspConfig

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(20.dp)) {
            MkwSectionHeader(
                title = str("eq_title"),
                subtitle = if (dsp.eqEnabled) {
                    str("settings_eq_summary_on", equalizerPresetLabel(strings, dsp.preset))
                } else {
                    str("settings_eq_summary_off")
                },
                action = {
                    MkwGhostButton(
                        text = str("eq_reset"),
                        onClick = { controller.updateSettings { it.copy(dspConfig = MasterDspStateConfig()) } },
                    )
                    MkwSwitch(
                        checked = dsp.eqEnabled,
                        onCheckedChange = { checked ->
                            controller.updateSettings { it.copy(dspConfig = it.dspConfig.copy(eqEnabled = checked)) }
                        },
                    )
                },
            )
            Spacer(Modifier.height(10.dp))
            DesktopEqualizerCurveCanvas(
                bandsDb = dsp.bandsDb,
                enabled = dsp.eqEnabled,
                modifier = Modifier.fillMaxWidth().height(112.dp),
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                EqualizerPreset.entries.filterNot { it == EqualizerPreset.CUSTOM }.forEach { preset ->
                    MkwFilterPill(
                        label = equalizerPresetLabel(strings, preset),
                        selected = dsp.preset == preset && dsp.eqEnabled,
                        onClick = {
                            controller.updateSettings {
                                it.copy(dspConfig = it.dspConfig.copy(eqEnabled = true, preset = preset, bandsDb = preset.bandsDb))
                            }
                        },
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "12kHz").forEachIndexed { idx, freq ->
                val db = dsp.bandsDb.getOrElse(idx) { 0f }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(freq, style = MkwKitTokens.tabular(MaterialTheme.typography.labelMedium), modifier = Modifier.width(54.dp))
                    MkwSlider(
                        value = db,
                        valueRange = -12f..12f,
                        centerZero = true,
                        enabled = dsp.eqEnabled,
                        modifier = Modifier.weight(1f),
                        onValueChange = { nv ->
                            controller.updateSettings { s ->
                                val next = s.dspConfig.bandsDb.toMutableList().apply { this[idx] = nv }
                                s.copy(dspConfig = s.dspConfig.copy(bandsDb = next, preset = EqualizerPreset.matchingOrCustom(next)))
                            }
                        },
                    )
                    Text(
                        str("eq_db_fmt", db),
                        style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                        modifier = Modifier.width(56.dp),
                    )
                }
            }
            MkwDivider()
            Text(str("eq_bass_boost", dsp.bassBoostPercent), style = MaterialTheme.typography.labelLarge)
            MkwSlider(
                value = dsp.bassBoostPercent.toFloat(),
                valueRange = 0f..100f,
                onValueChange = { v ->
                    controller.updateSettings { it.copy(dspConfig = it.dspConfig.copy(bassBoostPercent = v.toInt().coerceIn(0, 100))) }
                },
            )
            Text(str("eq_loudness_gain", dsp.loudnessDb), style = MaterialTheme.typography.labelLarge)
            MkwSlider(
                value = dsp.loudnessDb,
                valueRange = 0f..9f,
                onValueChange = { v ->
                    controller.updateSettings { it.copy(dspConfig = it.dspConfig.copy(loudnessDb = v.coerceIn(0f, 9f))) }
                },
            )
        }
    }
}

@Composable
internal fun DesktopEqualizerCurveCanvas(
    bandsDb: List<Float>,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val lineColor = if (enabled) MkwKitTokens.Palette.crimson else MkwKitTokens.Palette.outlineInk
    val fillColor = lineColor.copy(alpha = if (enabled) 0.14f else 0.06f)
    val gridColor = MkwKitTokens.Palette.hairline

    Canvas(
        modifier = modifier
            .clip(MkwKitTokens.Shape.control)
            .background(MkwKitTokens.Palette.ground)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        val w = size.width
        val h = size.height
        val midY = h * 0.5f
        drawLine(gridColor, Offset(0f, midY), Offset(w, midY), strokeWidth = 1f)
        drawLine(gridColor.copy(alpha = 0.5f), Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 1f)
        drawLine(gridColor.copy(alpha = 0.5f), Offset(0f, h * 0.75f), Offset(w, h * 0.75f), strokeWidth = 1f)

        val pts = (0 until 5).map { i ->
            val db = bandsDb.getOrElse(i) { 0f }.coerceIn(-12f, 12f)
            val x = if (i == 0) 0f else w * (i / 4f)
            val y = midY - (db / 12f) * (h * 0.42f)
            Offset(x, y)
        }
        val strokePath = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            for (i in 0 until pts.lastIndex) {
                val p0 = pts[i]
                val p1 = pts[i + 1]
                val cx = (p0.x + p1.x) * 0.5f
                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
            }
        }
        val areaPath = Path().apply {
            addPath(strokePath)
            lineTo(w, midY)
            lineTo(0f, midY)
            close()
        }
        drawPath(areaPath, fillColor)
        drawPath(strokePath, lineColor, style = Stroke(width = 2.6f, cap = StrokeCap.Round))
        pts.forEach { pt ->
            drawCircle(MkwKitTokens.Palette.ground, radius = 5f, center = pt)
            drawCircle(lineColor, radius = 3.5f, center = pt)
        }
    }
}
