package com.mylittleblover.mkwplayer.desktop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Nightlife
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mylittleblover.mkwplayer.desktop.art.DesktopArtworkCache
import com.mylittleblover.mkwplayer.desktop.art.PackOrVectorArtwork
import com.mylittleblover.mkwplayer.desktop.art.rememberPackArtwork
import com.mylittleblover.mkwplayer.desktop.i18n.LocalDesktopStrings
import com.mylittleblover.mkwplayer.desktop.i18n.dstr
import com.mylittleblover.mkwplayer.desktop.i18n.str
import com.mylittleblover.mkwplayer.desktop.player.DesktopCourseItem
import com.mylittleblover.mkwplayer.desktop.player.DesktopPlayerController
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadge
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadgeTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwButtonSize
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwCard
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDesktopLazyRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDialog
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDropdownItem
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDropdownMenu
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwFilterPill
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwGhostButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwInsetBox
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwOptionRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwPrimaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwRoseButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSecondaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSectionHeader
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSegmentedBar
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSurfaceTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.formatMillisMmSs
import com.mylittleblover.mkwplayer.desktop.ui.kit.freeRoamModeLabel
import com.mylittleblover.mkwplayer.jukebox.FreeRoamJukeboxCatalog
import com.mylittleblover.mkwplayer.library.PlaylistItemRef
import com.mylittleblover.mkwplayer.ui.home.ExtraMusicCatalog
import com.mylittleblover.mkwplayer.ui.home.JukeboxCatalog
import com.mylittleblover.mkwplayer.ui.home.JukeboxGenreIcon
import java.io.File
import java.util.Locale

private enum class MediaJukeboxBrowseMode {
    BY_GAME,
    BY_GENRE,
}

/** Exact 1:1 Desktop port of Android `JukeboxCatalogAndroidExt.kt`. */
internal val JukeboxGenreIcon.desktopImageVector: ImageVector
    get() = when (this) {
        JukeboxGenreIcon.JAZZ_FUSION -> Icons.Rounded.AutoAwesome
        JukeboxGenreIcon.JAZZ -> Icons.Rounded.Piano
        JukeboxGenreIcon.SWING -> Icons.Rounded.Nightlife
        JukeboxGenreIcon.FUNK -> Icons.Rounded.GraphicEq
        JukeboxGenreIcon.SOUL -> Icons.Rounded.Favorite
        JukeboxGenreIcon.ROCK -> Icons.Rounded.Bolt
        JukeboxGenreIcon.METAL -> Icons.Rounded.LocalFireDepartment
        JukeboxGenreIcon.BLUES -> Icons.Rounded.NightsStay
        JukeboxGenreIcon.LATIN -> Icons.Rounded.Celebration
        JukeboxGenreIcon.BOSSA_NOVA -> Icons.Rounded.BeachAccess
        JukeboxGenreIcon.SKA_REGGAE -> Icons.Rounded.WbSunny
        JukeboxGenreIcon.COUNTRY -> Icons.Rounded.Landscape
        JukeboxGenreIcon.FOLK -> Icons.Rounded.Park
        JukeboxGenreIcon.ELECTRONIC -> Icons.Rounded.Memory
        JukeboxGenreIcon.LOFI -> Icons.Rounded.Headphones
        JukeboxGenreIcon.POP_LOUNGE -> Icons.Rounded.LocalCafe
        JukeboxGenreIcon.DISCO -> Icons.Rounded.Album
        JukeboxGenreIcon.DEFAULT -> Icons.Rounded.MusicNote
    }

private val JukeboxCatalog.GenreInfo.accentColor: Color get() = Color(colorArgb)
private val JukeboxCatalog.GenreInfo.tintColor: Color get() = Color(tintArgb)

/**
 * Exact 1:1 Desktop counterpart of Android `DiscoveryMedia` (`Tab.MEDIA` / 媒体):
 * - All 6 official category tiles (`mode_vs`, `mode_balloon`, `media_free_roam`, `media_other_music`, `media_short_sfx`, `media_nintendo_music`)
 * - Cat 0: 29 visible courses (+ locked `???` Mystery Course card when locked -> opens 2-column `DesktopLockedMysteryCourseDialog`!), or 30 when unlocked + SFC Courses
 * - Cat 1: Battle tracks (2-state Interactive)
 * - Cat 2: Official Free Roam Radio + Jukebox (By Game with Era/Decade strip + By Genre with 4-column color-coded Genre Grid, Genre Hero, icon pills, `DesktopJukeboxGenrePill`, `t_%03d.webp` thumbnails!)
 * - Cat 3: Other Music + Extra Medleys (strictly gated by `ExtraMusicCatalog.isVisible`)
 * - Cat 4: Short SFX (strictly gated by `ExtraMusicCatalog.isVisible`)
 * - Cat 5: Nintendo Music Special (strictly gated by `ExtraMusicCatalog.isVisible`)
 */
@Composable
fun DesktopMediaScreen(
    controller: DesktopPlayerController,
    searchQuery: String,
    onOpenCourseDetail: (String) -> Unit,
    onOpenCourseConsole: (String) -> Unit,
    onOpenInteractiveExtra: () -> Unit,
    onOpenFlowEditor: (String) -> Unit,
    onLockedMysteryCourseClick: () -> Unit,
) {
    val strings = LocalDesktopStrings.current
    val lang = strings.languageTag
    val courses by controller.courses.collectAsState()
    val catalog by controller.jukeboxCatalog.collectAsState()
    val freeRoamMode by controller.freeRoamMode.collectAsState()
    val favorites by controller.favorites.collectAsState()
    val playlists by controller.playlists.collectAsState()
    val nowPlaying by controller.nowPlaying.collectAsState()
    val packDir by controller.activePackDir.collectAsState()
    val unlockUi by controller.unlockUi.collectAsState()
    val staffUnlocked by controller.staffCreditsUnlocked.collectAsState()

    val initialCategory = remember {
        System.getProperty("jukekart.mediaCategory")?.trim()?.toIntOrNull()?.coerceIn(-1, 5) ?: -1
    }
    var selectedCategory by remember { mutableIntStateOf(initialCategory) }

    var browseMode by remember {
        val prop = System.getProperty("jukekart.radioBrowseMode")?.trim().orEmpty()
        mutableStateOf(
            if (prop.equals("GENRE", ignoreCase = true) || prop.equals("BY_GENRE", ignoreCase = true)) {
                MediaJukeboxBrowseMode.BY_GENRE
            } else {
                MediaJukeboxBrowseMode.BY_GAME
            },
        )
    }
    var selectedDecade by remember { mutableStateOf<Int?>(null) }
    var selectedGameId by remember { mutableStateOf<String?>(null) }
    var selectedGenreId by remember {
        mutableStateOf<String?>(System.getProperty("jukekart.radioGenreId")?.trim()?.takeIf { it.isNotEmpty() })
    }
    var addToPlaylistRef by remember { mutableStateOf<String?>(null) }

    val specialUnlocked = unlockUi.specialUnlocked
    val query = searchQuery.trim()
    val isSearching = query.isNotEmpty()

    val categoryDefs = remember {
        listOf(
            Triple(0, "discovery_courses", "mode_vs"),
            Triple(1, "discovery_battle", "mode_balloon"),
            Triple(2, "discovery_free", "media_free_roam"),
            Triple(3, "discovery_other", "media_other_music"),
            Triple(4, "discovery_sounds", "media_short_sfx"),
            Triple(5, "discovery_nintendo_music", "media_nintendo_music"),
        )
    }

    val filteredCourses = remember(courses, query, lang) {
        if (query.isEmpty()) courses
        else courses.filter { c ->
            c.code.contains(query, ignoreCase = true) ||
                strings.localizedName(c.code, c.code).contains(query, ignoreCase = true)
        }
    }
    val showLockedMysteryCard = !specialUnlocked &&
        (selectedCategory == 0 || (selectedCategory < 0 && isSearching)) &&
        (query.isEmpty() || "?" in query || "？" in query)

    val filteredSfc = remember(controller.extraMusicCatalog, query, specialUnlocked, staffUnlocked) {
        controller.extraMusicCatalog.sfcCourses.filter {
            controller.isExtraTrackVisible(it.id) && it.matches(query)
        }
    }
    val filteredBattle = remember(controller.extraMusicCatalog, query, specialUnlocked, staffUnlocked) {
        controller.extraMusicCatalog.battleTracks.filter {
            controller.isExtraTrackVisible(it.id) && it.matches(query)
        }
    }
    val filteredOther = remember(controller.extraMusicCatalog, query, specialUnlocked, staffUnlocked) {
        controller.extraMusicCatalog.otherMusic.filter {
            controller.isExtraTrackVisible(it.id) && it.matches(query)
        }
    }
    val filteredExtraMedleys = remember(controller.extraMedleyCatalog, query, specialUnlocked, staffUnlocked) {
        controller.extraMedleyCatalog?.entries.orEmpty().filter { e ->
            controller.isExtraTrackVisible(e.targetId) &&
                (query.isEmpty() || e.localizedLabel(lang, e.targetId).contains(query, ignoreCase = true))
        }
    }
    val filteredShortSounds = remember(controller.extraMusicCatalog, query, specialUnlocked, staffUnlocked) {
        controller.extraMusicCatalog.shortSounds.filter {
            controller.isExtraTrackVisible(it.id) && it.matches(query)
        }
    }
    val filteredNintendoMusic = remember(controller.extraMusicCatalog, query, specialUnlocked, staffUnlocked) {
        controller.extraMusicCatalog.nintendoMusicSpecial.filter {
            controller.isExtraTrackVisible(it.id) && it.matches(query)
        }
    }

    // Jukebox calculations
    val gamesById = remember(catalog) { catalog.games.associateBy { it.id } }
    val allGenres = remember(catalog) { catalog.allGenres }
    val decades = remember(catalog) {
        catalog.games.mapNotNull { g -> g.year.takeIf { it > 0 }?.let { (it / 10) * 10 } }.distinct().sorted()
    }
    val activeDecade = selectedDecade?.takeIf { it in decades }
    val gamesInEra = remember(catalog, activeDecade) {
        if (activeDecade == null) catalog.games
        else catalog.games.filter { g -> g.year > 0 && (g.year / 10) * 10 == activeDecade }
    }
    val activeGenre = selectedGenreId?.let { catalog.genre(it) }
    val activeGenreTracks = remember(catalog, activeGenre) {
        if (activeGenre == null) emptyList() else catalog.itemsWithGamesByGenre(activeGenre.id)
    }
    val filteredByGameOrSearch = remember(catalog, activeDecade, selectedGameId, query, lang) {
        val allowedGameIds = if (activeDecade == null) null else {
            catalog.games.filter { g -> g.year > 0 && (g.year / 10) * 10 == activeDecade }.mapTo(hashSetOf()) { it.id }
        }
        catalog.allItems.filter { (item, game) ->
            if (isSearching) {
                val gameTerms = listOf(game.id, game.yearLabel, game.localizedName(lang)) + game.searchAliases
                item.matches(query, gameTerms)
            } else {
                val eraOk = allowedGameIds == null || item.gameId in allowedGameIds
                val gameOk = selectedGameId == null || item.gameId == selectedGameId
                eraOk && gameOk
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Quick Category Bar (All Categories + 6 official Android categories)
        MkwDesktopLazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), showScrollbar = false) {
            item(key = "cat-pill-root") {
                MkwFilterPill(
                    label = dstr("filter_all"),
                    selected = selectedCategory < 0,
                    onClick = { selectedCategory = -1 },
                )
            }
            items(categoryDefs, key = { "cat-pill-${it.first}" }) { (idx, strKey, _) ->
                MkwFilterPill(
                    label = str(strKey),
                    selected = selectedCategory == idx,
                    onClick = { selectedCategory = idx },
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            // Root Category Tiles Grid (when no category selected & not searching)
            if (selectedCategory < 0 && !isSearching) {
                val rows = categoryDefs.chunked(3)
                items(rows, key = { r -> "tile-row:${r.first().first}" }) { rowTiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(134.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        rowTiles.forEach { (idx, strKey, artName) ->
                            MkwCard(
                                onClick = { selectedCategory = idx },
                                tone = MkwSurfaceTone.Porcelain,
                                contentPadding = PaddingValues(16.dp),
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (idx == 2) {
                                        // Exact Android crimson badge for media_free_roam
                                        Surface(
                                            shape = MkwKitTokens.Shape.thumb,
                                            color = MkwKitTokens.Palette.crimson,
                                            modifier = Modifier.align(Alignment.TopEnd).size(44.dp),
                                        ) {
                                            PackOrVectorArtwork(
                                                packDir = packDir,
                                                packCandidates = DesktopArtworkCache.mediaIconCandidates(artName),
                                                vectorName = artName,
                                                modifier = Modifier.fillMaxSize().padding(6.dp),
                                            )
                                        }
                                    } else {
                                        PackOrVectorArtwork(
                                            packDir = packDir,
                                            packCandidates = DesktopArtworkCache.mediaIconCandidates(artName),
                                            vectorName = artName,
                                            modifier = Modifier.align(Alignment.TopEnd).size(44.dp),
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.align(Alignment.BottomStart),
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Text(
                                            text = str(strKey),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MkwKitTokens.Palette.ink,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        val countLabel = when (idx) {
                                            0 -> "${courses.size + if (!specialUnlocked) 1 else 0} + ${filteredSfc.size} SFC"
                                            1 -> strings.plural("tracks_count_plurals", filteredBattle.size, filteredBattle.size)
                                            2 -> str("jukebox_games_summary", catalog.games.size, catalog.allItems.size)
                                            3 -> strings.plural("tracks_count_plurals", filteredOther.size, filteredOther.size)
                                            4 -> strings.plural("tracks_count_plurals", filteredShortSounds.size, filteredShortSounds.size)
                                            else -> strings.plural("tracks_count_plurals", filteredNintendoMusic.size, filteredNintendoMusic.size)
                                        }
                                        Text(
                                            text = countLabel,
                                            style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                                            color = MkwKitTokens.Palette.inkSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // CATEGORY 0: Courses (29 + Locked ??? Card when locked, 30 when unlocked) + SFC Retro Courses
            if (selectedCategory == 0 || (selectedCategory < 0 && isSearching && (filteredCourses.isNotEmpty() || showLockedMysteryCard || filteredSfc.isNotEmpty()))) {
                item(key = "hdr-courses-std") {
                    MkwSectionHeader(
                        title = str("discovery_vs_standard"),
                        subtitle = dstr("discover_courses_count_fmt", filteredCourses.size, filteredCourses.count { it.hasPackAudio }),
                    )
                }

                // Combine standard courses + optional locked ??? Mystery Course slot cleanly in a 3-column grid
                val gridCells: List<DesktopCourseItem?> = buildList {
                    addAll(filteredCourses)
                    if (showLockedMysteryCard) add(null)
                }
                val courseRows = gridCells.chunked(3)
                itemsIndexed(courseRows, key = { idx, _ -> "course-row-$idx" }) { _, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowItems.forEach { course ->
                            if (course == null) {
                                LockedMysteryCourseCard(
                                    completed = unlockUi.completedCount,
                                    total = unlockUi.eligibleCount,
                                    ceremonyReady = unlockUi.ceremonyReady,
                                    onClick = onLockedMysteryCourseClick,
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                val favKey = "course:${course.code}"
                                MediaCourseCard(
                                    course = course,
                                    title = strings.localizedName(course.code, course.code),
                                    packDir = packDir,
                                    favorite = favKey in favorites || course.code in favorites,
                                    onOpenDetail = { onOpenCourseDetail(course.code) },
                                    onOpenInteractive = { onOpenCourseConsole(course.code) },
                                    onPlayMedley = { course.medleys.firstOrNull()?.let { controller.playCourseMedley(it) } },
                                    onOpenFlowEditor = { onOpenFlowEditor(course.code) },
                                    onToggleFavorite = { controller.toggleFavorite(favKey) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }

                if (filteredSfc.isNotEmpty()) {
                    item(key = "hdr-courses-sfc") {
                        Spacer(Modifier.height(4.dp))
                        MkwSectionHeader(title = str("discovery_vs_sfc"))
                    }
                    items(filteredSfc, key = { "sfc:${it.id}" }) { track ->
                        MediaTrackRowCard(
                            title = track.localizedName(lang),
                            subtitle = "${str("discovery_interactive")} · ${formatMillisMmSs(track.durationMs)}",
                            artworkCandidates = listOfNotNull(track.artwork, "album.webp"),
                            packDir = packDir,
                            badgeText = "SFC",
                            onPlay = {
                                controller.openInteractiveTwoState(track, isBattle = false, autoStart = true)
                                onOpenInteractiveExtra()
                            },
                        )
                    }
                }
            }

            // CATEGORY 1: Battle
            if (selectedCategory == 1 || (selectedCategory < 0 && isSearching && filteredBattle.isNotEmpty())) {
                item(key = "hdr-battle") {
                    MkwSectionHeader(
                        title = str("discovery_battle"),
                        subtitle = str("discovery_battle_summary", filteredBattle.size),
                    )
                }
                items(filteredBattle, key = { "battle:${it.id}" }) { track ->
                    MediaTrackRowCard(
                        title = track.localizedName(lang),
                        subtitle = "${str("discovery_interactive")} · ${formatMillisMmSs(track.durationMs)}",
                        artworkCandidates = listOfNotNull(track.artwork, "album.webp"),
                        packDir = packDir,
                        badgeText = str("discovery_battle"),
                        onPlay = {
                            controller.openInteractiveTwoState(track, isBattle = true, autoStart = true)
                            onOpenInteractiveExtra()
                        },
                    )
                }
            }

            // CATEGORY 2: Free Roam Radio + Jukebox (Exact 1:1 Android Era/Game & Color-Coded Genre Grid!)
            if (selectedCategory == 2 || (selectedCategory < 0 && isSearching && filteredByGameOrSearch.isNotEmpty())) {
                if (selectedCategory == 2 && !isSearching) {
                    item(key = "freeroam-radio-card") {
                        val isNight = remember { controller.freeRoamEngine?.isNightNow() == true }
                        MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(14.dp)) {
                            MkwSectionHeader(
                                title = dstr("radio_freeroam_stations"),
                                action = {
                                    MkwBadge(
                                        text = if (isNight) dstr("radio_clock_night") else dstr("radio_clock_day"),
                                        tone = if (isNight) MkwBadgeTone.Ink else MkwBadgeTone.Rose,
                                        leadingIcon = if (isNight) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    )
                                    MkwPrimaryButton(
                                        text = str("jukebox_freeroam_play"),
                                        size = MkwButtonSize.Compact,
                                        leadingIcon = Icons.Rounded.Radio,
                                        onClick = { controller.playFreeRoamMode(freeRoamMode) },
                                    )
                                },
                            )
                            Spacer(Modifier.height(6.dp))
                            MkwDesktopLazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), showScrollbar = false) {
                                items(FreeRoamJukeboxCatalog.FreeRoamMode.entries, key = { it.name }) { mode ->
                                    MkwFilterPill(
                                        label = freeRoamModeLabel(strings, mode),
                                        selected = freeRoamMode == mode,
                                        onClick = { controller.playFreeRoamMode(mode) },
                                    )
                                }
                            }
                            val stations = controller.freeRoamData?.playlists.orEmpty()
                            if (stations.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                MkwDesktopLazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(stations, key = { it.id }) { st ->
                                        MkwCard(
                                            onClick = { controller.playFreeRoamStation(st.id) },
                                            tone = MkwSurfaceTone.White,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier.width(188.dp),
                                        ) {
                                            val stationLabel = when (st.id) {
                                                FreeRoamJukeboxCatalog.PLAYLIST_DEFAULT -> strings.get("jukebox_freeroam_mode_solo_day_chip")
                                                FreeRoamJukeboxCatalog.PLAYLIST_NIGHT -> strings.get("jukebox_freeroam_mode_solo_night_chip")
                                                FreeRoamJukeboxCatalog.PLAYLIST_SOLO_ALL -> strings.get("jukebox_freeroam_mode_solo_all")
                                                FreeRoamJukeboxCatalog.PLAYLIST_FREEROAM_ONLY -> strings.get("jukebox_freeroam_mode_freeroam_only")
                                                FreeRoamJukeboxCatalog.PLAYLIST_RACE -> strings.get("jukebox_freeroam_mode_online_day_chip")
                                                FreeRoamJukeboxCatalog.PLAYLIST_RACE_NIGHT -> strings.get("jukebox_freeroam_mode_online_night_chip")
                                                else -> strings.localizedName(st.id, st.internalNameJp)
                                            }
                                            Text(
                                                text = stationLabel,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MkwKitTokens.Palette.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = dstr("radio_station_slots_fmt", st.uniqueCodes.size, st.slots.size),
                                                style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                                                color = MkwKitTokens.Palette.inkSecondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Browse Mode Bar (By Game / By Genre + Summary + Play All / Shuffle)
                    item(key = "jukebox-mode-bar") {
                        val playable = when {
                            browseMode == MediaJukeboxBrowseMode.BY_GENRE && activeGenre != null -> activeGenreTracks.map { it.first }
                            browseMode == MediaJukeboxBrowseMode.BY_GENRE -> catalog.allItems.map { it.first }
                            else -> filteredByGameOrSearch.map { it.first }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (allGenres.isNotEmpty()) {
                                Box(modifier = Modifier.width(240.dp)) {
                                    MkwSegmentedBar(
                                        items = MediaJukeboxBrowseMode.entries,
                                        selected = browseMode,
                                        labelOf = { m ->
                                            when (m) {
                                                MediaJukeboxBrowseMode.BY_GAME -> strings.get("jukebox_browse_by_game")
                                                MediaJukeboxBrowseMode.BY_GENRE -> strings.get("jukebox_browse_by_genre")
                                            }
                                        },
                                        onSelect = {
                                            browseMode = it
                                            if (it == MediaJukeboxBrowseMode.BY_GAME) selectedGenreId = null
                                        },
                                    )
                                }
                            }
                            MkwBadge(
                                text = str("jukebox_games_summary", catalog.games.size, playable.size),
                                tone = MkwBadgeTone.Neutral,
                            )
                            Spacer(Modifier.weight(1f))
                            MkwSecondaryButton(
                                text = str("jukebox_play_all"),
                                size = MkwButtonSize.Compact,
                                leadingIcon = Icons.Rounded.PlayArrow,
                                enabled = playable.isNotEmpty(),
                                onClick = { controller.playJukeboxTracks(playable, 0, shuffle = false) },
                            )
                            MkwRoseButton(
                                text = str("jukebox_shuffle_play"),
                                size = MkwButtonSize.Compact,
                                leadingIcon = Icons.Rounded.Shuffle,
                                enabled = playable.isNotEmpty(),
                                onClick = { controller.playJukeboxTracks(playable, 0, shuffle = true) },
                            )
                        }
                    }
                } else if (isSearching) {
                    item(key = "hdr-jukebox-search") {
                        MkwSectionHeader(title = str("discovery_free"))
                    }
                }

                if (selectedCategory == 2 && !isSearching && browseMode == MediaJukeboxBrowseMode.BY_GENRE && allGenres.isNotEmpty()) {
                    if (activeGenre == null) {
                        val genreRows = allGenres.chunked(4)
                        items(genreRows, key = { r -> "genre-row:${r.first().id}" }) { rowGenres ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                rowGenres.forEach { genre ->
                                    val count = remember(catalog, genre.id) { catalog.trackCountByGenre(genre.id) }
                                    MkwCard(
                                        onClick = { selectedGenreId = genre.id },
                                        tone = MkwSurfaceTone.Porcelain,
                                        contentPadding = PaddingValues(14.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(genre.tintColor),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = genre.icon.desktopImageVector,
                                                contentDescription = null,
                                                tint = genre.accentColor,
                                                modifier = Modifier.size(21.dp),
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = genre.displayName(lang),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MkwKitTokens.Palette.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = strings.plural("jukebox_tracks_count", count, count),
                                            style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                                            color = genre.accentColor,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                                repeat(4 - rowGenres.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    } else {
                        item(key = "genre-pill-strip") {
                            MkwDesktopLazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item(key = "genre-all") {
                                    MkwFilterPill(
                                        label = str("jukebox_all_genres"),
                                        selected = false,
                                        onClick = { selectedGenreId = null },
                                    )
                                }
                                items(allGenres, key = { "gp:${it.id}" }) { genre ->
                                    MkwFilterPill(
                                        label = genre.displayName(lang),
                                        selected = genre.id == activeGenre.id,
                                        leadingIcon = genre.icon.desktopImageVector,
                                        onClick = { selectedGenreId = genre.id },
                                    )
                                }
                            }
                        }
                        item(key = "genre-hero:${activeGenre.id}") {
                            MkwCard(
                                tone = MkwSurfaceTone.Porcelain,
                                contentPadding = PaddingValues(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(activeGenre.accentColor),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = activeGenre.icon.desktopImageVector,
                                            contentDescription = null,
                                            tint = MkwKitTokens.Palette.ground,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = activeGenre.displayName(lang),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MkwKitTokens.Palette.ink,
                                        )
                                        Text(
                                            text = strings.plural("jukebox_tracks_count", activeGenreTracks.size, activeGenreTracks.size),
                                            style = MkwKitTokens.tabular(MaterialTheme.typography.labelMedium),
                                            color = activeGenre.accentColor,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    MkwRoseButton(
                                        text = str("jukebox_play_all"),
                                        leadingIcon = Icons.Rounded.PlayArrow,
                                        size = MkwButtonSize.Compact,
                                        enabled = activeGenreTracks.isNotEmpty(),
                                        onClick = { controller.playJukeboxTracks(activeGenreTracks.map { it.first }, 0, shuffle = false) },
                                    )
                                    MkwSecondaryButton(
                                        text = str("jukebox_shuffle"),
                                        leadingIcon = Icons.Rounded.Shuffle,
                                        size = MkwButtonSize.Compact,
                                        enabled = activeGenreTracks.isNotEmpty(),
                                        onClick = { controller.playJukeboxTracks(activeGenreTracks.map { it.first }, 0, shuffle = true) },
                                    )
                                }
                            }
                        }
                        item(key = "genre-tbl-hdr") { MediaJukeboxTableHeader() }
                        itemsIndexed(activeGenreTracks, key = { _, p -> "gt:${activeGenre.id}:${p.first.track.key}" }) { idx, (item, game) ->
                            val artCandidates = remember(item.ostIndex, item.gameId) {
                                listOfNotNull(
                                    item.ostIndex?.let { "t_%03d.webp".format(Locale.ROOT, it) },
                                    controller.extraMusicCatalog.jukeboxGameArtwork[item.gameId],
                                )
                            }
                            MediaJukeboxTableRow(
                                ostLabel = item.ostIndex?.toString() ?: "${idx + 1}",
                                title = item.displayTitle(lang),
                                gameName = game.localizedName(lang),
                                genre = item.genre,
                                fallbackArrangement = item.localizedArrangement(lang),
                                language = lang,
                                duration = formatMillisMmSs(item.durationMs),
                                packDir = packDir,
                                artworkCandidates = artCandidates,
                                playing = nowPlaying.trackKey == item.track.key,
                                favorite = item.track.key in favorites,
                                onPlay = { controller.playJukeboxTracks(activeGenreTracks.map { it.first }, idx) },
                                onPlayNext = { controller.enqueueJukeboxTrackNext(item) },
                                onToggleFavorite = { controller.toggleFavorite(item.track.key) },
                                onAddToPlaylist = { addToPlaylistRef = "${PlaylistItemRef.PREFIX_JUKEBOX}${item.track.key}" },
                            )
                        }
                    }
                } else {
                    // By Game (Era/Decade chronology strip + Game chips) or Global Search Hits
                    if (selectedCategory == 2 && !isSearching) {
                        if (decades.size > 1) {
                            item(key = "era-strip") {
                                MkwDesktopLazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), showScrollbar = false) {
                                    item(key = "era-all") {
                                        MkwFilterPill(
                                            label = str("jukebox_all_eras"),
                                            selected = activeDecade == null,
                                            onClick = { selectedDecade = null; selectedGameId = null },
                                        )
                                    }
                                    items(decades, key = { "era:$it" }) { decade ->
                                        MkwFilterPill(
                                            label = str("jukebox_decade_label", decade),
                                            selected = activeDecade == decade,
                                            onClick = {
                                                selectedDecade = if (activeDecade == decade) null else decade
                                                selectedGameId = null
                                            },
                                        )
                                    }
                                }
                            }
                        }
                        item(key = "game-strip") {
                            MkwDesktopLazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item(key = "game-all") {
                                    MkwFilterPill(
                                        label = dstr("filter_all"),
                                        selected = selectedGameId == null,
                                        onClick = { selectedGameId = null },
                                    )
                                }
                                items(gamesInEra, key = { it.id }) { game ->
                                    MkwFilterPill(
                                        label = "${game.localizedName(lang)} (${game.tracks.size})",
                                        selected = selectedGameId == game.id,
                                        onClick = { selectedGameId = if (selectedGameId == game.id) null else game.id },
                                    )
                                }
                            }
                        }
                    }
                    item(key = "jb-tbl-hdr") { MediaJukeboxTableHeader() }
                    val shownList = if (selectedCategory < 0 && isSearching) filteredByGameOrSearch.take(25) else filteredByGameOrSearch
                    if (shownList.isEmpty()) {
                        item(key = "jb-empty") {
                            MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = if (packDir == null) dstr("status_need_pack") else str("jukebox_search_empty"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MkwKitTokens.Palette.inkSecondary,
                                )
                            }
                        }
                    } else {
                        val tracksOnly = shownList.map { it.first }
                        itemsIndexed(shownList, key = { _, p -> "jb:${p.first.track.key}" }) { idx, (item, game) ->
                            val artCandidates = remember(item.ostIndex, item.gameId) {
                                listOfNotNull(
                                    item.ostIndex?.let { "t_%03d.webp".format(Locale.ROOT, it) },
                                    controller.extraMusicCatalog.jukeboxGameArtwork[item.gameId],
                                )
                            }
                            MediaJukeboxTableRow(
                                ostLabel = item.ostIndex?.toString() ?: "${idx + 1}",
                                title = item.displayTitle(lang),
                                gameName = gamesById[item.gameId]?.localizedName(lang) ?: game.localizedName(lang),
                                genre = item.genre,
                                fallbackArrangement = item.localizedArrangement(lang),
                                language = lang,
                                duration = formatMillisMmSs(item.durationMs),
                                packDir = packDir,
                                artworkCandidates = artCandidates,
                                playing = nowPlaying.trackKey == item.track.key,
                                favorite = item.track.key in favorites,
                                onPlay = { controller.playJukeboxTracks(tracksOnly, idx) },
                                onPlayNext = { controller.enqueueJukeboxTrackNext(item) },
                                onToggleFavorite = { controller.toggleFavorite(item.track.key) },
                                onAddToPlaylist = { addToPlaylistRef = "${PlaylistItemRef.PREFIX_JUKEBOX}${item.track.key}" },
                            )
                        }
                    }
                }
            }

            // CATEGORY 3: Other Music + Extra Medleys (strictly gated by ExtraMusicCatalog.isVisible!)
            if (selectedCategory == 3 || (selectedCategory < 0 && isSearching && (filteredOther.isNotEmpty() || filteredExtraMedleys.isNotEmpty()))) {
                if (filteredExtraMedleys.isNotEmpty()) {
                    item(key = "hdr-extra-medleys") {
                        MkwSectionHeader(title = str("extra_medley_section_title"))
                    }
                    items(filteredExtraMedleys, key = { "em:${it.medley.id}" }) { entry ->
                        MediaTrackRowCard(
                            title = entry.localizedLabel(lang, entry.targetId),
                            subtitle = formatMillisMmSs(entry.medley.durationMs),
                            artworkCandidates = listOfNotNull(entry.artwork, "album.webp"),
                            packDir = packDir,
                            badgeText = str("discovery_suite"),
                            onPlay = { controller.playExtraMedley(entry) },
                        )
                    }
                }
                item(key = "hdr-other") {
                    MkwSectionHeader(title = str("discovery_other"))
                }
                items(filteredOther, key = { "other:${it.id}" }) { item ->
                    val isInteractiveTitle = item is ExtraMusicCatalog.OtherMusicItem.InteractiveTitle
                    MediaTrackRowCard(
                        title = item.localizedName(lang),
                        subtitle = formatMillisMmSs(item.durationMs),
                        artworkCandidates = listOfNotNull(item.artwork, "album.webp"),
                        packDir = packDir,
                        badgeText = if (isInteractiveTitle) str("discovery_interactive") else null,
                        onPlay = {
                            if (isInteractiveTitle) {
                                controller.openInteractiveTitle(autoStart = true)
                                onOpenInteractiveExtra()
                            } else {
                                controller.playExtraMusicItem(item)
                            }
                        },
                    )
                }
            }

            // CATEGORY 4: Short SFX (strictly gated by ExtraMusicCatalog.isVisible!)
            if (selectedCategory == 4 || (selectedCategory < 0 && isSearching && filteredShortSounds.isNotEmpty())) {
                item(key = "hdr-short-sfx") {
                    MkwSectionHeader(title = str("discovery_sounds"))
                }
                items(filteredShortSounds, key = { "sfx:${it.id}" }) { item ->
                    MediaTrackRowCard(
                        title = item.localizedName(lang),
                        subtitle = formatMillisMmSs(item.durationMs),
                        artworkCandidates = listOfNotNull(item.artwork, "album.webp"),
                        packDir = packDir,
                        badgeText = item.ostIndex?.let { "#$it" },
                        onPlay = { controller.playSimpleExtraTrack(item, strings.get("discovery_sounds")) },
                    )
                }
            }

            // CATEGORY 5: Nintendo Music Special (strictly gated by ExtraMusicCatalog.isVisible!)
            if (selectedCategory == 5 || (selectedCategory < 0 && isSearching && filteredNintendoMusic.isNotEmpty())) {
                item(key = "hdr-nm") {
                    MkwSectionHeader(title = str("discovery_nintendo_music"))
                }
                items(filteredNintendoMusic, key = { "nm:${it.id}" }) { item ->
                    MediaTrackRowCard(
                        title = item.localizedName(lang),
                        subtitle = formatMillisMmSs(item.durationMs),
                        artworkCandidates = listOfNotNull(item.artwork, "album.webp"),
                        packDir = packDir,
                        badgeText = item.ostIndex?.let { "#$it" },
                        onPlay = { controller.playSimpleExtraTrack(item, strings.get("discovery_nintendo_music")) },
                    )
                }
            }
        }
    }

    if (addToPlaylistRef != null) {
        val ref = addToPlaylistRef!!
        MkwDialog(
            onDismissRequest = { addToPlaylistRef = null },
            title = dstr("playlist_add_track_title"),
            confirmButton = {
                MkwGhostButton(text = str("discovery_cancel"), onClick = { addToPlaylistRef = null })
            },
        ) {
            if (playlists.isEmpty()) {
                Text(
                    text = str("track_playlist_pick_empty"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MkwKitTokens.Palette.inkSecondary,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    playlists.forEach { pl ->
                        MkwOptionRow(
                            headline = pl.name,
                            supporting = strings.plural("tracks_count_plurals", pl.courseIds.size, pl.courseIds.size),
                            onClick = {
                                controller.addTrackToPlaylist(pl.id, ref)
                                addToPlaylistRef = null
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaCourseCard(
    course: DesktopCourseItem,
    title: String,
    packDir: File?,
    favorite: Boolean,
    onOpenDetail: () -> Unit,
    onOpenInteractive: () -> Unit,
    onPlayMedley: () -> Unit,
    onOpenFlowEditor: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cover = rememberPackArtwork(packDir, DesktopArtworkCache.courseCoverCandidates(course.code))
    MkwCard(
        onClick = onOpenDetail,
        tone = MkwSurfaceTone.Porcelain,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(114.dp)
                .background(MkwKitTokens.Palette.inset),
        ) {
            if (cover != null) {
                Image(
                    bitmap = cover.bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xAA000000)))),
                )
            }
            PackOrVectorArtwork(
                packDir = packDir,
                packCandidates = DesktopArtworkCache.mapStagePinCandidates(course.code),
                vectorName = DesktopArtworkCache.stageVectorName(course.code),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .size(48.dp),
            )
            MkwIconButton(
                icon = if (favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = str(if (favorite) "discovery_favorite_remove" else "discovery_favorite_add"),
                tintOverride = if (favorite) MkwKitTokens.Palette.crimson else Color.White,
                visualSize = 32.dp,
                iconSize = 17.dp,
                onClick = onToggleFavorite,
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
            )
        }
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MkwKitTokens.Palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (course.hasPackAudio) {
                        dstr("medleys_count", course.medleys.size)
                    } else {
                        dstr("import_pack_to_play")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MkwKitTokens.Palette.inkSecondary,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MkwRoseButton(
                    text = dstr("discover_interactive_cta"),
                    leadingIcon = Icons.Rounded.GraphicEq,
                    size = MkwButtonSize.Compact,
                    enabled = course.hasPackAudio,
                    onClick = onOpenInteractive,
                    modifier = Modifier.weight(1f),
                )
                if (course.medleys.isNotEmpty()) {
                    MkwIconButton(
                        icon = Icons.Rounded.PlayArrow,
                        contentDescription = dstr("discover_medley_cta"),
                        visualSize = 32.dp,
                        iconSize = 18.dp,
                        enabled = course.hasPackAudio,
                        onClick = onPlayMedley,
                    )
                }
                MkwIconButton(
                    icon = Icons.Rounded.Tune,
                    contentDescription = dstr("discover_flow_cta"),
                    visualSize = 32.dp,
                    iconSize = 16.dp,
                    enabled = course.hasPackAudio,
                    onClick = onOpenFlowEditor,
                )
            }
        }
    }
}

/**
 * Exact 1:1 Desktop counterpart of Android's locked `???` Mystery Course card in Media -> Courses.
 * Clicking opens `DesktopLockedMysteryCourseDialog` (2-column Remaining Courses + 10-question Quiz).
 */
@Composable
private fun LockedMysteryCourseCard(
    completed: Int,
    total: Int,
    ceremonyReady: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MkwCard(
        onClick = onClick,
        tone = if (ceremonyReady) MkwSurfaceTone.RoseTint else MkwSurfaceTone.Porcelain,
        selected = ceremonyReady,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(114.dp)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MkwKitTokens.Palette.crimsonDeep.copy(alpha = 0.14f),
                            MkwKitTokens.Palette.rose,
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MkwKitTokens.Palette.ground),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (ceremonyReady) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MkwKitTokens.Palette.crimson,
                    modifier = Modifier.size(26.dp),
                )
            }
            MkwBadge(
                text = str("media_course_locked_badge"),
                tone = MkwBadgeTone.Rose,
                tabular = false,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            )
        }
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = str("media_course_locked_name"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MkwKitTokens.Palette.ink,
                    maxLines = 1,
                )
                Text(
                    text = str("media_course_locked_progress", completed, total.coerceAtLeast(1)),
                    style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                    color = MkwKitTokens.Palette.crimson,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            MkwPrimaryButton(
                text = if (ceremonyReady) str("unlock_mystery_banner_action") else str("quiz_title"),
                leadingIcon = if (ceremonyReady) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                size = MkwButtonSize.Compact,
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
internal fun DesktopJukeboxGenrePill(
    genre: JukeboxCatalog.GenreInfo,
    language: String,
    modifier: Modifier = Modifier,
) {
    val accent = genre.accentColor
    val bg = genre.tintColor
    Row(
        modifier = modifier
            .clip(MkwKitTokens.Shape.pill)
            .background(bg)
            .border(MkwKitTokens.Stroke.hairline, accent.copy(alpha = 0.25f), MkwKitTokens.Shape.pill)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = genre.icon.desktopImageVector,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = genre.displayName(language),
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MediaJukeboxTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MkwKitTokens.Shape.control)
            .background(MkwKitTokens.Palette.card)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(dstr("radio_col_ost"), style = MaterialTheme.typography.labelSmall, color = MkwKitTokens.Palette.outlineInk, modifier = Modifier.width(38.dp))
        Spacer(Modifier.width(38.dp))
        Text(dstr("radio_col_title"), style = MaterialTheme.typography.labelSmall, color = MkwKitTokens.Palette.outlineInk, modifier = Modifier.weight(1.3f))
        Text(dstr("radio_col_game"), style = MaterialTheme.typography.labelSmall, color = MkwKitTokens.Palette.outlineInk, modifier = Modifier.weight(0.95f))
        Text(dstr("radio_col_genre"), style = MaterialTheme.typography.labelSmall, color = MkwKitTokens.Palette.outlineInk, modifier = Modifier.width(126.dp))
        Text(dstr("radio_col_duration"), style = MaterialTheme.typography.labelSmall, color = MkwKitTokens.Palette.outlineInk, modifier = Modifier.width(50.dp))
        Spacer(Modifier.width(64.dp))
    }
}

@Composable
private fun MediaJukeboxTableRow(
    ostLabel: String,
    title: String,
    gameName: String,
    genre: JukeboxCatalog.GenreInfo?,
    fallbackArrangement: String?,
    language: String,
    duration: String,
    packDir: File?,
    artworkCandidates: List<String>,
    playing: Boolean,
    favorite: Boolean,
    onPlay: () -> Unit,
    onPlayNext: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    var menuExpanded by remember { mutableStateOf(false) }
    val thumb = rememberPackArtwork(packDir, artworkCandidates)
    val bg = when {
        playing -> MkwKitTokens.Palette.rose
        hovered -> MkwKitTokens.Palette.card
        else -> Color.Transparent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MkwKitTokens.Shape.control)
            .background(bg)
            .hoverable(src)
            .clickable(interactionSource = src, indication = null, onClick = onPlay)
            .pointerHoverIcon(PointerIcon.Hand)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = ostLabel,
            style = MkwKitTokens.tabular(MaterialTheme.typography.labelMedium),
            color = if (playing) MkwKitTokens.Palette.crimson else MkwKitTokens.Palette.outlineInk,
            fontWeight = if (playing) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.width(38.dp),
        )
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(MkwKitTokens.Shape.thumb)
                .background(MkwKitTokens.Palette.rose.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center,
        ) {
            if (thumb != null) {
                Image(
                    bitmap = thumb.bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = MkwKitTokens.Palette.crimsonDeep,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (playing) FontWeight.SemiBold else FontWeight.Normal,
            color = if (playing) MkwKitTokens.Palette.crimsonDeep else MkwKitTokens.Palette.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.3f),
        )
        Text(
            text = gameName,
            style = MaterialTheme.typography.bodySmall,
            color = MkwKitTokens.Palette.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.95f),
        )
        Box(modifier = Modifier.width(126.dp), contentAlignment = Alignment.CenterStart) {
            if (genre != null) {
                DesktopJukeboxGenrePill(genre = genre, language = language)
            } else if (!fallbackArrangement.isNullOrBlank()) {
                Text(
                    text = fallbackArrangement,
                    style = MaterialTheme.typography.labelSmall,
                    color = MkwKitTokens.Palette.outlineInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = duration,
            style = MkwKitTokens.tabular(MaterialTheme.typography.labelMedium),
            color = MkwKitTokens.Palette.inkSecondary,
            modifier = Modifier.width(50.dp),
        )
        Row(
            modifier = Modifier.width(64.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MkwIconButton(
                icon = if (favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = str(if (favorite) "discovery_favorite_remove" else "discovery_favorite_add"),
                tintOverride = if (favorite) MkwKitTokens.Palette.crimson else MkwKitTokens.Palette.outlineInk,
                visualSize = 30.dp,
                iconSize = 16.dp,
                onClick = onToggleFavorite,
            )
            Box {
                MkwIconButton(
                    icon = Icons.Rounded.MoreVert,
                    contentDescription = str("jukebox_more_actions"),
                    visualSize = 30.dp,
                    iconSize = 16.dp,
                    onClick = { menuExpanded = true },
                )
                MkwDropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    MkwDropdownItem(
                        text = str("jukebox_play_next"),
                        leadingIcon = Icons.AutoMirrored.Rounded.QueueMusic,
                        onClick = { menuExpanded = false; onPlayNext() },
                    )
                    MkwDropdownItem(
                        text = str("track_action_add_to_playlist"),
                        leadingIcon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                        onClick = { menuExpanded = false; onAddToPlaylist() },
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaTrackRowCard(
    title: String,
    subtitle: String,
    artworkCandidates: List<String>,
    packDir: File?,
    badgeText: String?,
    onPlay: () -> Unit,
) {
    val thumb = rememberPackArtwork(packDir, artworkCandidates)
    MkwCard(
        onClick = onPlay,
        tone = MkwSurfaceTone.Porcelain,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = MkwKitTokens.Shape.thumb,
                color = MkwKitTokens.Palette.inset,
                border = BorderStroke(1.dp, MkwKitTokens.Palette.hairline),
                modifier = Modifier.size(46.dp),
            ) {
                if (thumb != null) {
                    Image(
                        bitmap = thumb.bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        filterQuality = FilterQuality.High,
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MusicNote, null, tint = MkwKitTokens.Palette.outlineInk, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MkwKitTokens.Palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                    color = MkwKitTokens.Palette.inkSecondary,
                )
            }
            if (!badgeText.isNullOrBlank()) {
                MkwBadge(text = badgeText, tone = MkwBadgeTone.Rose, tabular = false)
            }
            MkwIconButton(
                icon = Icons.Rounded.PlayArrow,
                contentDescription = str("discovery_start"),
                tintOverride = MkwKitTokens.Palette.crimson,
                visualSize = 34.dp,
                onClick = onPlay,
            )
        }
    }
}
