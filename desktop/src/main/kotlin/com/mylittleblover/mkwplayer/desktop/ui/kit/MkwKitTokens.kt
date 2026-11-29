package com.mylittleblover.mkwplayer.desktop.ui.kit

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.mylittleblover.mkwplayer.desktop.ui.theme.DesktopThemeAccent

/**
 * Single source of truth for the authentic MKW Player custom UI component library (`ui.kit`),
 * ported 1:1 from Android `MkwKitTokens` ("Porcelain & Hairline Craft").
 *
 * - Pure white `#FFFFFF` / `#F8F8FA` / `#F5F5F8` surfaces with zero murky elevation tint.
 * - Consistent `1.dp` hairline borders (`#E2E4EA`), reserving elevation shadows strictly for
 *   floating docks, overlays, and menus.
 * - Live dynamic character accent theme (7 WCAG-AA accents, default Mario Red `#D91E2A`).
 * - Strict 5-radius scale (`thumb`, `control`, `card`, `sheet`, `pill`).
 */
object MkwKitTokens {

    @Volatile
    private var lastAppliedAccent: DesktopThemeAccent = DesktopThemeAccent.Default

    private var _currentAccent by mutableStateOf(DesktopThemeAccent.Default)

    /** Live Compose-observable active character theme accent. */
    val currentAccent: DesktopThemeAccent
        get() = _currentAccent

    /** Updates the dynamic accent palette across every screen immediately with zero restart. */
    fun applyAccent(accent: DesktopThemeAccent) {
        if (lastAppliedAccent == accent) return
        lastAppliedAccent = accent
        _currentAccent = accent
        Palette.apply(accent)
    }

    object Palette {
        val ground = Color(0xFFFFFFFF)
        val card = Color(0xFFF8F8FA)
        val inset = Color(0xFFF5F5F8)
        val track = Color(0xFFF0F1F5)
        val trackStrong = Color(0xFFE8E9EF)
        val hairline = Color(0xFFE2E4EA)

        val ink = Color(0xFF20232B)
        val inkSecondary = Color(0xFF565A66)
        val outlineInk = Color(0xFF747884)

        private var _crimson by mutableStateOf(DesktopThemeAccent.Default.primary)
        private var _crimsonDeep by mutableStateOf(DesktopThemeAccent.Default.primaryDeep)
        private var _rose by mutableStateOf(DesktopThemeAccent.Default.tint)
        private var _roseHover by mutableStateOf(DesktopThemeAccent.Default.tintHover)

        val crimson: Color get() = _crimson
        val crimsonDeep: Color get() = _crimsonDeep
        val rose: Color get() = _rose
        val roseHover: Color get() = _roseHover

        internal fun apply(accent: DesktopThemeAccent) {
            _crimson = accent.primary
            _crimsonDeep = accent.primaryDeep
            _rose = accent.tint
            _roseHover = accent.tintHover
        }

        val danger = Color(0xFFB3261E)
        val dangerTint = Color(0xFFFDECEC)
        val healthy = Color(0xFF16803C)
        val healthyTint = Color(0xFFE6F6EC)
        val warn = Color(0xFF966600)
        val warnTint = Color(0xFFFDF5DF)
        val photoScrim = Color(0x66000000)
    }

    object Radius {
        val thumb = 10.dp
        val control = 14.dp
        val card = 18.dp
        val sheet = 24.dp
        val pill = 999.dp
    }

    object Shape {
        val thumb = RoundedCornerShape(Radius.thumb)
        val control = RoundedCornerShape(Radius.control)
        val card = RoundedCornerShape(Radius.card)
        val dialog = RoundedCornerShape(Radius.card + 4.dp)
        val sheetTop = RoundedCornerShape(topStart = Radius.sheet, topEnd = Radius.sheet)
        val pill = CircleShape
        val keycap = RoundedCornerShape(6.dp)
    }

    object Spacing {
        val xxs = 4.dp
        val xs = 8.dp
        val sm = 12.dp
        val md = 16.dp
        val lg = 20.dp
        val xl = 24.dp
    }

    object Stroke {
        val hairline = 0.75.dp
        val border = 1.dp
        val focused = 1.5.dp
    }

    object Size {
        val touchMin = 40.dp
        val buttonCompact = 34.dp
        val buttonRegular = 40.dp
        val buttonHero = 46.dp
        val pillHeight = 34.dp
        val switchWidth = 48.dp
        val switchHeight = 28.dp
        val switchThumb = 22.dp
        val indicator = 20.dp
        val optionRowMin = 48.dp
        val iconCircleVisual = 36.dp
    }

    /** Enforces fixed-width tabular numerals for timers, play counts, frequencies, and ratios. */
    fun tabular(style: TextStyle): TextStyle = style.copy(fontFeatureSettings = "tnum")
}
