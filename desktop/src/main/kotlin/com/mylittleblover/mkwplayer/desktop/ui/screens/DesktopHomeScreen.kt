package com.mylittleblover.mkwplayer.desktop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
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
import com.mylittleblover.mkwplayer.desktop.os.DesktopOsBridge
import com.mylittleblover.mkwplayer.desktop.player.DesktopDailyRecItem
import com.mylittleblover.mkwplayer.desktop.player.DesktopPlayerController
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadge
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadgeTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwButtonSize
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwCard
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDesktopLazyRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButtonTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwPrimaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwRoseButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSecondaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSectionHeader
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSurfaceTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.SmoothProgressIndicator
import com.mylittleblover.mkwplayer.desktop.ui.kit.stageText
import com.mylittleblover.mkwplayer.library.PlaylistItemRef
import com.mylittleblover.mkwplayer.library.TrackPlayStat
import java.io.File

/**
 * Exact 1:1 Desktop counterpart of Android's `DiscoveryHome` (`Tab.HOME` / 首页):
 * - Headline & subtitle
 * - Today's Picks hero cards (`cover_*.webp` + transparent `stage_*.png` diorama badge)
 * - Continue Listening active session card
 * - Recently Played horizontal artwork strip
 * - Smart Playlists (Most Played + Favorites Mix), strictly honoring Special Cup & Staff Credits visibility
 */
@Composable
fun DesktopHomeScreen(
    controller: DesktopPlayerController,
    onOpenCourseDetail: (String) -> Unit,
    onOpenActiveConsole: () -> Unit,
    onOpenMedia: () -> Unit,
) {
    val strings = LocalDesktopStrings.current
    val packDir by controller.activePackDir.collectAsState()
    val dailyRecs by controller.dailyRecommendations.collectAsState()
    val recentCourses by controller.recentCourses.collectAsState()
    val favorites by controller.favorites.collectAsState()
    val playStats by controller.playStats.collectAsState()
    val nowPlaying by controller.nowPlaying.collectAsState()
    val interactiveUi by controller.interactiveUi.collectAsState()
    val continueSaved by controller.continueListening.collectAsState()
    val unlockUi by controller.unlockUi.collectAsState()
    val staffUnlocked by controller.staffCreditsUnlocked.collectAsState()

    val specialUnlocked = unlockUi.specialUnlocked

    val visibleRecent = remember(recentCourses, specialUnlocked) {
        recentCourses.filter { code ->
            specialUnlocked || !code.removeSuffix("_00").equals("Rainbow", ignoreCase = true)
        }.take(12)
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

    val visibleFavorites = remember(favorites, specialUnlocked, staffUnlocked) {
        favorites.filter { isRefVisible(it, specialUnlocked, controller) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // 1. Android Home Editorial Headline
        item(key = "home-headline") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = str("discovery_home_headline"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MkwKitTokens.Palette.ink,
                )
                Text(
                    text = str("discovery_home_subtitle"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MkwKitTokens.Palette.inkSecondary,
                )
            }
        }

        // 2. Welcome Pack Import Banner when no pack is loaded
        if (packDir == null) {
            item(key = "home-welcome-pack") {
                MkwCard(
                    tone = MkwSurfaceTone.RoseTint,
                    selected = true,
                    contentPadding = PaddingValues(20.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = dstr("no_pack_welcome_title"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MkwKitTokens.Palette.crimsonDeep,
                            )
                            Text(
                                text = dstr("no_pack_welcome_body"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MkwKitTokens.Palette.ink,
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MkwPrimaryButton(
                                text = dstr("import_pack_btn"),
                                leadingIcon = Icons.Rounded.Download,
                                onClick = {
                                    DesktopOsBridge.choosePackFile(strings.desktop("import_pack_btn"))
                                        ?.let { controller.importPackFile(it) }
                                },
                            )
                            MkwSecondaryButton(
                                text = dstr("mount_pack_btn"),
                                leadingIcon = Icons.Rounded.FolderOpen,
                                onClick = {
                                    DesktopOsBridge.chooseDirectory(strings.desktop("mount_pack_btn"))
                                        ?.let { controller.mountExternalPackDirectory(it) }
                                },
                            )
                        }
                    }
                }
            }
        }

        // 3. Today's Picks Hero Carousel
        if (dailyRecs.isNotEmpty()) {
            item(key = "home-daily-header") {
                MkwSectionHeader(
                    title = str("discovery_home_today"),
                    subtitle = str("discovery_home_daily_hint"),
                    action = {
                        MkwSecondaryButton(
                            text = str("discovery_media"),
                            size = MkwButtonSize.Compact,
                            onClick = onOpenMedia,
                        )
                    },
                )
            }
            item(key = "home-daily-row") {
                MkwDesktopLazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(dailyRecs.take(6), key = { it.id }) { rec ->
                        val idx = dailyRecs.indexOf(rec)
                        HomeDailyHeroCard(
                            rec = rec,
                            indexLabel = "${idx + 1} / ${dailyRecs.size.coerceAtMost(6)}",
                            packDir = packDir,
                            onPlay = {
                                if (rec.courseCode != null) {
                                    onOpenCourseDetail(rec.courseCode)
                                } else if (rec.jukeboxTrack != null) {
                                    controller.playJukeboxTracks(listOf(rec.jukeboxTrack), 0)
                                }
                            },
                        )
                    }
                }
            }
        }

        // 4. Continue Listening (Saved Cold-Restart Session OR Live Active Session)
        if (!nowPlaying.active && continueSaved != null) {
            val saved = continueSaved!!
            val savedArt = listOfNotNull(
                saved.current.artworkName,
                saved.current.courseCode?.let { "cover_${it.removeSuffix("_00").lowercase()}.webp" },
                "album.webp",
            )
            val frac = if (saved.totalFrames > 0L) (saved.positionFrames.toFloat() / saved.totalFrames.toFloat()).coerceIn(0f, 1f) else 0f
            item(key = "home-continue-saved-hdr") {
                MkwSectionHeader(title = str("discovery_continue_listening"))
            }
            item(key = "home-continue-saved-card") {
                val savedCover = rememberPackArtwork(packDir, savedArt)
                MkwCard(
                    onClick = { controller.resumeContinueListening() },
                    tone = MkwSurfaceTone.Porcelain,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(MkwKitTokens.Shape.card)
                                .background(MkwKitTokens.Palette.rose),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (savedCover != null) {
                                Image(savedCover.bitmap, null, contentScale = ContentScale.Crop, filterQuality = FilterQuality.High, modifier = Modifier.fillMaxSize())
                            } else {
                                Icon(Icons.Rounded.MusicNote, null, tint = MkwKitTokens.Palette.crimsonDeep, modifier = Modifier.size(28.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(saved.current.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MkwKitTokens.Palette.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = listOfNotNull(
                                    saved.current.subtitle.takeIf { it.isNotBlank() },
                                    str("discovery_continue_paused"),
                                ).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MkwKitTokens.Palette.inkSecondary,
                                maxLines = 1,
                            )
                            SmoothProgressIndicator(progress = frac, modifier = Modifier.fillMaxWidth())
                        }
                        MkwPrimaryButton(
                            text = str("discovery_continue_resume"),
                            leadingIcon = Icons.Rounded.PlayArrow,
                            size = MkwButtonSize.Compact,
                            onClick = { controller.resumeContinueListening() },
                        )
                        MkwSecondaryButton(
                            text = str("discovery_continue_dismiss"),
                            size = MkwButtonSize.Compact,
                            onClick = { controller.dismissContinueListening() },
                        )
                    }
                }
            }
        } else if (nowPlaying.active) {
            item(key = "home-continue-header") {
                MkwSectionHeader(title = str("discovery_continue"))
            }
            item(key = "home-continue-card") {
                val cover = rememberPackArtwork(packDir, nowPlaying.artworkCandidates)
                MkwCard(
                    onClick = { if (nowPlaying.isInteractive) onOpenActiveConsole() },
                    tone = MkwSurfaceTone.Porcelain,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(MkwKitTokens.Shape.card)
                                .background(MkwKitTokens.Palette.rose),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (cover != null) {
                                Image(
                                    bitmap = cover.bitmap,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                PackOrVectorArtwork(
                                    packDir = packDir,
                                    packCandidates = nowPlaying.courseCode?.let { DesktopArtworkCache.mapStagePinCandidates(it) }.orEmpty(),
                                    vectorName = DesktopArtworkCache.stageVectorName(nowPlaying.courseCode),
                                    fallbackIcon = Icons.Rounded.MusicNote,
                                    fallbackTint = MkwKitTokens.Palette.crimsonDeep,
                                    modifier = Modifier.size(44.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = nowPlaying.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MkwKitTokens.Palette.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (nowPlaying.isInteractive && interactiveUi != null) {
                                    MkwBadge(
                                        text = stageText(interactiveUi!!.stageKey, interactiveUi!!.courseCode),
                                        tone = MkwBadgeTone.Rose,
                                        tabular = false,
                                    )
                                }
                            }
                            Text(
                                text = nowPlaying.subtitle.ifBlank {
                                    str(if (nowPlaying.paused) "discovery_paused" else "discovery_playing")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MkwKitTokens.Palette.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val frac = if (nowPlaying.isInteractive && interactiveUi != null) {
                                val len = interactiveUi!!.sourceFrames ?: 0L
                                val pos = interactiveUi!!.sourceFrame ?: 0L
                                if (len > 0L) (pos.toFloat() / len.toFloat()).coerceIn(0f, 1f) else 0f
                            } else {
                                nowPlaying.fraction
                            }
                            SmoothProgressIndicator(progress = frac, modifier = Modifier.fillMaxWidth())
                        }
                        if (nowPlaying.isInteractive) {
                            MkwRoseButton(
                                text = dstr("discover_interactive_cta"),
                                leadingIcon = Icons.Rounded.GraphicEq,
                                size = MkwButtonSize.Compact,
                                onClick = onOpenActiveConsole,
                            )
                        }
                        MkwIconButton(
                            icon = if (nowPlaying.playing && !nowPlaying.paused) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = str(if (nowPlaying.playing && !nowPlaying.paused) "interactive_pause" else "interactive_resume"),
                            tone = MkwIconButtonTone.Ink,
                            visualSize = 44.dp,
                            iconSize = 22.dp,
                            onClick = { controller.togglePlayPause() },
                        )
                    }
                }
            }
        }

        // 5. Recently Played Strip
        if (visibleRecent.isNotEmpty()) {
            item(key = "home-recent-header") {
                MkwSectionHeader(title = str("discovery_recent"))
            }
            item(key = "home-recent-row") {
                MkwDesktopLazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(visibleRecent, key = { "recent:$it" }) { code ->
                        val favKey = "course:$code"
                        val isFav = favKey in favorites || code in favorites
                        HomeRecentCourseTile(
                            courseCode = code,
                            title = strings.localizedName(code, code),
                            subtitle = str("discovery_course_music"),
                            packDir = packDir,
                            favorite = isFav,
                            onOpen = { onOpenCourseDetail(code) },
                            onToggleFavorite = { controller.toggleFavorite(favKey) },
                        )
                    }
                }
            }
        }

        // 6. Smart Playlists (Most Played & Favorites Mix)
        item(key = "home-smart-header") {
            MkwSectionHeader(title = str("smart_playlists_title"))
        }
        item(key = "home-smart-row") {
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
}

@Composable
private fun HomeDailyHeroCard(
    rec: DesktopDailyRecItem,
    indexLabel: String,
    packDir: File?,
    onPlay: () -> Unit,
) {
    val cover = rememberPackArtwork(packDir, rec.artworkCandidates)
    Surface(
        onClick = onPlay,
        shape = MkwKitTokens.Shape.card,
        color = MkwKitTokens.Palette.ink,
        border = BorderStroke(1.dp, MkwKitTokens.Palette.hairline),
        modifier = Modifier
            .width(340.dp)
            .height(206.dp)
            .pointerHoverIcon(PointerIcon.Hand),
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
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(MkwKitTokens.Palette.crimsonDeep, MkwKitTokens.Palette.crimson),
                            ),
                        ),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0x28000000), Color(0xCC000000)))),
            )
            // Naked transparent stage diorama badge (no white frame!)
            if (rec.courseCode != null) {
                PackOrVectorArtwork(
                    packDir = packDir,
                    packCandidates = DesktopArtworkCache.mapStagePinCandidates(rec.courseCode),
                    vectorName = DesktopArtworkCache.stageVectorName(rec.courseCode),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 14.dp, end = 14.dp)
                        .size(72.dp),
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                MkwBadge(
                    text = "${str("discovery_home_today")} · $indexLabel",
                    tone = MkwBadgeTone.Scrim,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = rec.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = rec.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    MkwIconButton(
                        icon = Icons.Rounded.PlayArrow,
                        contentDescription = str("discovery_start"),
                        tone = MkwIconButtonTone.Scrim,
                        visualSize = 42.dp,
                        iconSize = 22.dp,
                        onClick = onPlay,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeRecentCourseTile(
    courseCode: String,
    title: String,
    subtitle: String,
    packDir: File?,
    favorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val cover = rememberPackArtwork(packDir, DesktopArtworkCache.courseCoverCandidates(courseCode))
    Column(
        modifier = Modifier.width(164.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(MkwKitTokens.Shape.card)
                .background(MkwKitTokens.Palette.card)
                .clickable(onClick = onOpen)
                .pointerHoverIcon(PointerIcon.Hand),
        ) {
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
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x66000000)))),
            )
            PackOrVectorArtwork(
                packDir = packDir,
                packCandidates = DesktopArtworkCache.mapStagePinCandidates(courseCode),
                vectorName = DesktopArtworkCache.stageVectorName(courseCode),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .size(46.dp),
            )
            MkwIconButton(
                icon = if (favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = str(if (favorite) "discovery_favorite_remove" else "discovery_favorite_add"),
                tone = MkwIconButtonTone.Bordered,
                tintOverride = if (favorite) MkwKitTokens.Palette.crimson else MkwKitTokens.Palette.inkSecondary,
                visualSize = 32.dp,
                iconSize = 17.dp,
                onClick = onToggleFavorite,
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MkwKitTokens.Palette.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clickable(onClick = onOpen).pointerHoverIcon(PointerIcon.Hand),
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MkwKitTokens.Palette.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun HomeSmartMixCard(
    title: String,
    subtitle: String,
    emptyText: String,
    count: Int,
    previewTitles: List<String>,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalDesktopStrings.current
    MkwCard(
        onClick = if (count > 0) onPlay else null,
        tone = MkwSurfaceTone.Porcelain,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(MkwKitTokens.Shape.thumb)
                    .background(MkwKitTokens.Palette.rose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MkwKitTokens.Palette.crimson,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MkwKitTokens.Palette.ink,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MkwKitTokens.Palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (count > 0) {
                MkwRoseButton(
                    text = str("jukebox_play_all"),
                    leadingIcon = Icons.Rounded.PlayArrow,
                    size = MkwButtonSize.Compact,
                    onClick = onPlay,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        if (count == 0) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodySmall,
                color = MkwKitTokens.Palette.outlineInk,
            )
        } else {
            Text(
                text = "${strings.plural("tracks_count_plurals", count, count)} · ${previewTitles.joinToString(" / ")}",
                style = MaterialTheme.typography.labelSmall,
                color = MkwKitTokens.Palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

internal fun isRefVisible(
    rawRef: String,
    specialUnlocked: Boolean,
    controller: DesktopPlayerController,
): Boolean {
    return when {
        rawRef.startsWith("course:") -> {
            val code = rawRef.removePrefix("course:").removeSuffix("_00")
            specialUnlocked || !code.equals("Rainbow", ignoreCase = true)
        }
        rawRef.startsWith(PlaylistItemRef.PREFIX_EXTRA) -> {
            controller.isExtraTrackVisible(rawRef.removePrefix(PlaylistItemRef.PREFIX_EXTRA))
        }
        rawRef.startsWith(PlaylistItemRef.PREFIX_SFC) -> {
            controller.isExtraTrackVisible(rawRef.removePrefix(PlaylistItemRef.PREFIX_SFC))
        }
        rawRef.startsWith(PlaylistItemRef.PREFIX_BATTLE) -> {
            controller.isExtraTrackVisible(rawRef.removePrefix(PlaylistItemRef.PREFIX_BATTLE))
        }
        rawRef.startsWith(PlaylistItemRef.PREFIX_JUKEBOX) -> true
        else -> {
            val clean = rawRef.removeSuffix("_00")
            specialUnlocked || !clean.equals("Rainbow", ignoreCase = true)
        }
    }
}
