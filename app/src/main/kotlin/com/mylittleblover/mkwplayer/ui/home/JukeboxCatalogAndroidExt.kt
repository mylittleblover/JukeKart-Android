package com.mylittleblover.mkwplayer.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Nightlife
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

internal val JukeboxGenreIcon.imageVector: ImageVector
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

internal fun JukeboxGenreIcon.Companion.resolveImageVector(key: String): ImageVector =
    (fromKey(key) ?: JukeboxGenreIcon.DEFAULT).imageVector

internal val JukeboxCatalog.GenreInfo.color: Color
    get() = Color(colorArgb)

internal val JukeboxCatalog.GenreInfo.tint: Color
    get() = Color(tintArgb)
