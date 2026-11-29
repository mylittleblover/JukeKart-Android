package com.mylittleblover.mkwplayer.desktop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Shuffle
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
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
import com.mylittleblover.mkwplayer.desktop.player.DesktopPlayerController
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadge
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadgeTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwButtonSize
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwCard
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDialog
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwGhostButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButtonTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwInsetBox
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwPrimaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwRoseButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSecondaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSectionHeader
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSurfaceTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwTextField
import com.mylittleblover.mkwplayer.library.TrackPlayStat
import com.mylittleblover.mkwplayer.routes.OfficialRoute
import com.mylittleblover.mkwplayer.routes.OfficialRouteKind
import java.io.File

/**
 * Exact 1:1 Desktop counterpart of Android `DiscoveryPlaylists` (`Tab.PLAYLISTS` / 播放列表):
 * - Smart Playlists (Most Played, Favorites Mix)
 * - Pinned Favorites & User Playlists (Create / Play / Delete)
 * - Saved Custom Routes ("在地图上规划" jumps directly to World Map)
 * - Grand Prix Cups (real Pack-First `cup_*.png` emblems, Special Cup gated!)
 * - Knockout Tour Rallies (real Pack-First `sv_00..sv_13.png` crests!)
 * - Official OST Source Games (real Pack-First `p_*.webp` game covers!)
 */
@Composable
fun DesktopPlaylistsScreen(
    controller: DesktopPlayerController,
    searchQuery: String,
    onOpenWorldMap: () -> Unit,
    onOpenOfficialRouteDetail: (String) -> Unit,
    onOpenCustomRouteDetail: (String) -> Unit,
    onOpenPlaylistDetail: (playlistId: String?, isFavorites: Boolean) -> Unit,
) {
    val strings = LocalDesktopStrings.current
    val lang = strings.languageTag
    val packDir by controller.activePackDir.collectAsState()
    val favorites by controller.favorites.collectAsState()
    val playlists by controller.playlists.collectAsState()
    val customRoutes by controller.customRoutes.collectAsState()
    val playStats by controller.playStats.collectAsState()
    val catalog by controller.jukeboxCatalog.collectAsState()
    val unlockUi by controller.unlockUi.collectAsState()
    val staffUnlocked by controller.staffCreditsUnlocked.collectAsState()

    val specialUnlocked = unlockUi.specialUnlocked
    val query = searchQuery.trim()
    var showCreateDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    val visibleFavorites = remember(favorites, specialUnlocked, staffUnlocked) {
        favorites.filter { isRefVisible(it, specialUnlocked, controller) }
    }
    val mostPlayedRefs = remember(playStats, specialUnlocked, staffUnlocked) {
        playStats.values
            .asSequence()
            .filter { it.playCount > 0 && isRefVisible(it.trackId, specialUnlocked, controller) }
            .sortedWith(compareByDescending<TrackPlayStat> { it.playCount }.thenByDescending { it.lastPlayedEpochMs })
            .map { it.trackId }
            .take(30)
            .toList()
    }

    val gpCups = remember(controller.officialRoutes, specialUnlocked, query, lang) {
        controller.officialRoutes?.visible(specialUnlocked).orEmpty()
            .filter { it.kind == OfficialRouteKind.GRAND_PRIX }
            .filter { query.isEmpty() || it.displayName(lang).contains(query, ignoreCase = true) }
    }
    val rallies = remember(controller.officialRoutes, specialUnlocked, query, lang) {
        controller.officialRoutes?.visible(specialUnlocked).orEmpty()
            .filter { it.kind == OfficialRouteKind.RALLY }
            .filter { query.isEmpty() || it.displayName(lang).contains(query, ignoreCase = true) }
    }
    val filteredPlaylists = remember(playlists, query) {
        if (query.isEmpty()) playlists else playlists.filter { it.name.contains(query, ignoreCase = true) }
    }
    val filteredRoutes = remember(customRoutes, query) {
        if (query.isEmpty()) customRoutes else customRoutes.filter { it.name.contains(query, ignoreCase = true) }
    }
    val filteredGames = remember(catalog, query, lang) {
        if (query.isEmpty()) catalog.games
        else catalog.games.filter { it.localizedName(lang).contains(query, ignoreCase = true) || it.yearLabel.contains(query, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Smart Playlists
        if (query.isEmpty()) {
            item(key = "pl-smart-hdr") {
                MkwSectionHeader(title = str("smart_playlists_title"))
            }
            item(key = "pl-smart-row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    HomeSmartMixCard(
                        title = str("smart_most_played"),
                        subtitle = str("smart_most_played_subtitle"),
                        emptyText = str("smart_most_played_empty"),
                        count = mostPlayedRefs.size,
                        previewTitles = mostPlayedRefs.take(3).map { controller.resolveRefTitle(it) },
                        onPlay = { controller.playItemRefs(mostPlayedRefs, strings.get("smart_most_played")) },
                        modifier = Modifier.weight(1f),
                    )
                    HomeSmartMixCard(
                        title = str("smart_favorites_mix"),
                        subtitle = str("smart_favorites_mix_subtitle"),
                        emptyText = str("smart_favorites_mix_empty"),
                        count = visibleFavorites.size,
                        previewTitles = visibleFavorites.take(3).map { controller.resolveRefTitle(it) },
                        onPlay = { controller.playItemRefs(visibleFavorites, strings.get("smart_favorites_mix")) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 2. Pinned Favorites & User Playlists
        item(key = "pl-user-hdr") {
            MkwSectionHeader(
                title = str("discovery_playlists_group_user"),
                action = {
                    MkwPrimaryButton(
                        text = str("discovery_create_playlist"),
                        leadingIcon = Icons.Rounded.Add,
                        size = MkwButtonSize.Compact,
                        onClick = { showCreateDialog = true },
                    )
                },
            )
        }
        item(key = "pl-pinned-favs") {
            MkwCard(
                onClick = { onOpenPlaylistDetail(null, true) },
                tone = MkwSurfaceTone.RoseTint,
                selected = visibleFavorites.isNotEmpty(),
                contentPadding = PaddingValues(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(MkwKitTokens.Shape.thumb)
                            .background(MkwKitTokens.Palette.crimson),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Favorite, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = str("pinned_favorites_title"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MkwKitTokens.Palette.crimsonDeep,
                            )
                            MkwBadge(text = str("pinned_favorites_badge"), tone = MkwBadgeTone.Crimson, tabular = false)
                        }
                        Text(
                            text = if (visibleFavorites.isEmpty()) str("pinned_favorites_empty")
                            else "${strings.plural("tracks_count_plurals", visibleFavorites.size, visibleFavorites.size)} · ${str("pinned_favorites_subtitle")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MkwKitTokens.Palette.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (visibleFavorites.isNotEmpty()) {
                        MkwPrimaryButton(
                            text = str("jukebox_play_all"),
                            leadingIcon = Icons.Rounded.PlayArrow,
                            size = MkwButtonSize.Compact,
                            onClick = { controller.playItemRefs(visibleFavorites, strings.get("pinned_favorites_title")) },
                        )
                    }
                }
            }
        }

        if (filteredPlaylists.isEmpty()) {
            item(key = "pl-user-empty") {
                MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = dstr("playlist_empty_create_hint"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MkwKitTokens.Palette.inkSecondary,
                    )
                }
            }
        } else {
            items(filteredPlaylists, key = { it.id }) { pl ->
                val playableRefs = pl.courseIds.filter { isRefVisible(it, specialUnlocked, controller) }
                MkwCard(
                    onClick = { onOpenPlaylistDetail(pl.id, false) },
                    tone = MkwSurfaceTone.Porcelain,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = pl.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MkwKitTokens.Palette.ink,
                            )
                            Text(
                                text = strings.plural("tracks_count_plurals", playableRefs.size, playableRefs.size),
                                style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                                color = MkwKitTokens.Palette.inkSecondary,
                            )
                        }
                        if (playableRefs.isNotEmpty()) {
                            MkwRoseButton(
                                text = str("jukebox_play_all"),
                                leadingIcon = Icons.Rounded.PlayArrow,
                                size = MkwButtonSize.Compact,
                                onClick = { controller.playItemRefs(playableRefs, pl.name) },
                            )
                        }
                        MkwIconButton(
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = str("discovery_delete_playlist"),
                            tintOverride = MkwKitTokens.Palette.inkSecondary,
                            visualSize = 34.dp,
                            onClick = { controller.deletePlaylist(pl.id) },
                        )
                    }
                }
            }
        }

        // 3. Saved Custom Routes
        item(key = "pl-routes-hdr") {
            MkwSectionHeader(
                title = str("discovery_playlists_group_routes"),
                action = {
                    MkwSecondaryButton(
                        text = str("route_plan_on_map"),
                        leadingIcon = Icons.Rounded.Map,
                        size = MkwButtonSize.Compact,
                        onClick = onOpenWorldMap,
                    )
                },
            )
        }
        if (filteredRoutes.isEmpty()) {
            item(key = "pl-routes-empty") {
                MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = dstr("map_no_saved_routes"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MkwKitTokens.Palette.inkSecondary,
                    )
                }
            }
        } else {
            items(filteredRoutes, key = { it.id }) { route ->
                MkwCard(
                    onClick = { onOpenCustomRouteDetail(route.id) },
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
                            Icon(Icons.Rounded.Route, null, tint = MkwKitTokens.Palette.crimson, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = route.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MkwKitTokens.Palette.ink,
                            )
                            Text(
                                text = route.stops.joinToString(" → ") { strings.localizedName(it.stageCode, it.stageCode) },
                                style = MaterialTheme.typography.bodySmall,
                                color = MkwKitTokens.Palette.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        MkwRoseButton(
                            text = str("route_play"),
                            leadingIcon = Icons.Rounded.PlayArrow,
                            size = MkwButtonSize.Compact,
                            onClick = { controller.playCustomRoute(route) },
                        )
                        MkwIconButton(
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = str("route_delete"),
                            visualSize = 34.dp,
                            onClick = { controller.deleteCustomRoute(route.id) },
                        )
                    }
                }
            }
        }

        // 4. Grand Prix Cups (Pack-First cup_*.png emblems!)
        if (gpCups.isNotEmpty()) {
            item(key = "pl-gp-hdr") {
                MkwSectionHeader(title = str("discovery_gp"))
            }
            val gpRows = gpCups.chunked(2)
            items(gpRows, key = { r -> "gp-row:${r.first().id}" }) { rowCups ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowCups.forEach { cup ->
                        OfficialRouteEmblemCard(
                            route = cup,
                            language = lang,
                            packDir = packDir,
                            onOpenDetail = { onOpenOfficialRouteDetail(cup.id) },
                            onPlay = { controller.playOfficialRoute(cup) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(2 - rowCups.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        // 5. Knockout Tour Rallies (Pack-First sv_00..sv_13.png crests!)
        if (rallies.isNotEmpty()) {
            item(key = "pl-rally-hdr") {
                MkwSectionHeader(title = str("discovery_rally"))
            }
            val rallyRows = rallies.chunked(2)
            items(rallyRows, key = { r -> "rally-row:${r.first().id}" }) { rowRallies ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowRallies.forEach { rally ->
                        OfficialRouteEmblemCard(
                            route = rally,
                            language = lang,
                            packDir = packDir,
                            onOpenDetail = { onOpenOfficialRouteDetail(rally.id) },
                            onPlay = { controller.playOfficialRoute(rally) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(2 - rowRallies.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        // 6. Official OST Source Game Collections (Pack-First p_*.webp covers!)
        if (filteredGames.isNotEmpty()) {
            item(key = "pl-games-hdr") {
                MkwSectionHeader(title = str("discovery_playlists_group_jukebox"))
            }
            val gameRows = filteredGames.chunked(3)
            items(gameRows, key = { r -> "ost-row:${r.first().id}" }) { rowGames ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowGames.forEach { game ->
                        val coverCandidates = listOfNotNull(
                            controller.extraMusicCatalog.jukeboxGameArtwork[game.id],
                            "album.webp",
                        )
                        val cover = rememberPackArtwork(packDir, coverCandidates)
                        MkwCard(
                            onClick = { controller.playJukeboxTracks(game.items, 0, shuffle = false) },
                            tone = MkwSurfaceTone.Porcelain,
                            contentPadding = PaddingValues(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = MkwKitTokens.Shape.thumb,
                                    color = MkwKitTokens.Palette.inset,
                                    border = BorderStroke(1.dp, MkwKitTokens.Palette.hairline),
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    if (cover != null) {
                                        Image(
                                            bitmap = cover.bitmap,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            filterQuality = FilterQuality.High,
                                        )
                                    } else {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.MusicNote, null, tint = MkwKitTokens.Palette.outlineInk)
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = game.localizedName(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MkwKitTokens.Palette.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = listOfNotNull(
                                            game.yearLabel.takeIf { it.isNotBlank() },
                                            strings.plural("jukebox_tracks_count", game.tracks.size, game.tracks.size),
                                        ).joinToString(" · "),
                                        style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                                        color = MkwKitTokens.Palette.inkSecondary,
                                        maxLines = 1,
                                    )
                                }
                                MkwIconButton(
                                    icon = Icons.Rounded.Shuffle,
                                    contentDescription = str("jukebox_shuffle"),
                                    visualSize = 32.dp,
                                    iconSize = 17.dp,
                                    onClick = { controller.playJukeboxTracks(game.items, 0, shuffle = true) },
                                )
                            }
                        }
                    }
                    repeat(3 - rowGames.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }

    if (showCreateDialog) {
        MkwDialog(
            onDismissRequest = { showCreateDialog = false },
            title = str("discovery_create_playlist"),
            confirmButton = {
                MkwPrimaryButton(
                    text = str("discovery_create"),
                    size = MkwButtonSize.Compact,
                    enabled = newPlaylistName.isNotBlank(),
                    onClick = {
                        controller.createPlaylist(newPlaylistName)
                        newPlaylistName = ""
                        showCreateDialog = false
                    },
                )
            },
            dismissButton = {
                MkwGhostButton(text = str("discovery_cancel"), onClick = { showCreateDialog = false })
            },
        ) {
            MkwTextField(
                value = newPlaylistName,
                onValueChange = { newPlaylistName = it },
                placeholder = str("discovery_playlist_name"),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun OfficialRouteEmblemCard(
    route: OfficialRoute,
    language: String,
    packDir: File?,
    onOpenDetail: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalDesktopStrings.current
    MkwCard(
        onClick = onOpenDetail,
        tone = MkwSurfaceTone.Porcelain,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Pack-first official game cup_*.png / sv_*.png emblem with zero white box!
            PackOrVectorArtwork(
                packDir = packDir,
                packCandidates = DesktopArtworkCache.routeEmblemCandidates(route.id),
                vectorName = DesktopArtworkCache.routeVectorName(route.id),
                modifier = Modifier.size(48.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = route.displayName(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MkwKitTokens.Palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = strings.plural("route_stops_plurals", route.stops.size, route.stops.size),
                    style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                    color = MkwKitTokens.Palette.inkSecondary,
                )
            }
            MkwIconButton(
                icon = Icons.Rounded.PlayArrow,
                contentDescription = str("route_play"),
                tone = MkwIconButtonTone.Rose,
                visualSize = 36.dp,
                onClick = onPlay,
            )
        }
    }
}
