package com.mylittleblover.mkwplayer.desktop.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 7 WCAG-AA character-inspired light accent themes matching Android `AppThemeAccent` byte-for-byte.
 */
enum class DesktopThemeAccent(
    val id: String,
    val stringKey: String,
    val primary: Color,
    val primaryDeep: Color,
    val tint: Color,
    val tintHover: Color,
    val swatchPreview: Color,
) {
    MARIO_RED(
        id = "mario_red",
        stringKey = "theme_accent_mario_red",
        primary = Color(0xFFD91E2A),
        primaryDeep = Color(0xFFA8121D),
        tint = Color(0xFFFCE8EA),
        tintHover = Color(0xFFF8D4D8),
        swatchPreview = Color(0xFFE52521),
    ),
    LUIGI_GREEN(
        id = "luigi_green",
        stringKey = "theme_accent_luigi_green",
        primary = Color(0xFF16803C),
        primaryDeep = Color(0xFF0F5C2B),
        tint = Color(0xFFE6F6EC),
        tintHover = Color(0xFFD1EDD9),
        swatchPreview = Color(0xFF22A84A),
    ),
    PEACH_PINK(
        id = "peach_pink",
        stringKey = "theme_accent_peach_pink",
        primary = Color(0xFFC83276),
        primaryDeep = Color(0xFF961E54),
        tint = Color(0xFFFCE8F2),
        tintHover = Color(0xFFF7D2E5),
        swatchPreview = Color(0xFFF062A2),
    ),
    WARIO_YELLOW(
        id = "wario_yellow",
        stringKey = "theme_accent_wario_yellow",
        primary = Color(0xFF966600),
        primaryDeep = Color(0xFF7A5300),
        tint = Color(0xFFFDF5DF),
        tintHover = Color(0xFFF9E8BC),
        swatchPreview = Color(0xFFF2C200),
    ),
    WALUIGI_PURPLE(
        id = "waluigi_purple",
        stringKey = "theme_accent_waluigi_purple",
        primary = Color(0xFF6B2FA0),
        primaryDeep = Color(0xFF4C1E75),
        tint = Color(0xFFF1E8FA),
        tintHover = Color(0xFFE2D1F5),
        swatchPreview = Color(0xFF7E3BBF),
    ),
    DAISY_ORANGE(
        id = "daisy_orange",
        stringKey = "theme_accent_daisy_orange",
        primary = Color(0xFFBA4C00),
        primaryDeep = Color(0xFF963B00),
        tint = Color(0xFFFDEEE3),
        tintHover = Color(0xFFFADBC4),
        swatchPreview = Color(0xFFF27405),
    ),
    ROSALINA_BLUE(
        id = "rosalina_blue",
        stringKey = "theme_accent_rosalina_blue",
        primary = Color(0xFF0E788A),
        primaryDeep = Color(0xFF095664),
        tint = Color(0xFFE4F5F8),
        tintHover = Color(0xFFCAEAF0),
        swatchPreview = Color(0xFF29B6C9),
    );

    companion object {
        val Default: DesktopThemeAccent = MARIO_RED

        fun fromId(raw: String?): DesktopThemeAccent {
            val clean = raw?.trim().orEmpty()
            return entries.firstOrNull {
                it.id.equals(clean, ignoreCase = true) || it.name.equals(clean, ignoreCase = true)
            } ?: Default
        }
    }
}

/**
 * Porcelain & Hairline Craft design tokens for JukeKart Desktop (`desktop_design_spec.md`).
 *
 * - Pure white `#FFFFFF` primary canvas, `#F8F8FA` chrome/card, `#F5F5F8` inset/keycap,
 *   `#F0F1F5` hover/track, `#E8E9EF` pressed, `#E2E4EA` 1.dp hairline.
 * - Charcoal Ink `#20232B` primary transport & titles; zero murky elevation tint.
 * - Strict 5-radius scale (`thumb=10`, `control=14`, `card=18`, `sheet=24`, `pill=999`).
 */
object DesktopTokens {
    private var _accent by mutableStateOf(DesktopThemeAccent.Default)
    val accent: DesktopThemeAccent get() = _accent

    fun applyAccent(next: DesktopThemeAccent) {
        if (_accent == next) return
        _accent = next
        Palette.apply(next)
    }

    object Palette {
        val ground = Color(0xFFFFFFFF)
        val chrome = Color(0xFFF8F8FA)
        val card = Color(0xFFF8F8FA)
        val inset = Color(0xFFF5F5F8)
        val hover = Color(0xFFF0F1F5)
        val track = Color(0xFFF0F1F5)
        val pressed = Color(0xFFE8E9EF)
        val trackStrong = Color(0xFFE8E9EF)
        val hairline = Color(0xFFE2E4EA)

        val ink = Color(0xFF20232B)
        val inkSecondary = Color(0xFF565A66)
        val outlineInk = Color(0xFF747884)

        private var _primary by mutableStateOf(DesktopThemeAccent.Default.primary)
        private var _primaryDeep by mutableStateOf(DesktopThemeAccent.Default.primaryDeep)
        private var _tint by mutableStateOf(DesktopThemeAccent.Default.tint)
        private var _tintHover by mutableStateOf(DesktopThemeAccent.Default.tintHover)

        val accent: Color get() = _primary
        val accentDeep: Color get() = _primaryDeep
        val accentTint: Color get() = _tint
        val accentTintHover: Color get() = _tintHover

        internal fun apply(a: DesktopThemeAccent) {
            _primary = a.primary
            _primaryDeep = a.primaryDeep
            _tint = a.tint
            _tintHover = a.tintHover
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
        val dialog = RoundedCornerShape(20.dp)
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

    object Motion {
        val easeOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
        val pressSpring = spring<Float>(dampingRatio = 0.85f, stiffness = 700f)
        val snapSpring = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 460f)

        const val INSPECTOR_ENTER_MS = 180
        const val INSPECTOR_EXIT_MS = 140
        const val POPOVER_ENTER_MS = 150
        const val POPOVER_EXIT_MS = 110
        const val SCREEN_ENTER_MS = 140
        const val SCREEN_EXIT_MS = 100
        const val TOOLTIP_INITIAL_DELAY_MS = 400L
        const val TOOLTIP_WARM_WINDOW_MS = 650L
    }

    fun tabular(style: TextStyle): TextStyle = style.copy(fontFeatureSettings = "tnum")
}

val LocalReducedMotion = compositionLocalOf { false }
val LocalDesktopAccent = compositionLocalOf { DesktopThemeAccent.Default }

fun desktopColorScheme(accent: DesktopThemeAccent): ColorScheme = lightColorScheme(
    primary = accent.primary,
    onPrimary = Color.White,
    primaryContainer = accent.tint,
    onPrimaryContainer = accent.primaryDeep,
    secondary = Color(0xFF5E626E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0F1F5),
    onSecondaryContainer = Color(0xFF30343E),
    background = Color.White,
    onBackground = Color(0xFF20232B),
    surface = Color.White,
    onSurface = Color(0xFF20232B),
    surfaceVariant = Color(0xFFF0F1F5),
    onSurfaceVariant = Color(0xFF626672),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8F8FA),
    surfaceContainer = Color(0xFFF5F5F8),
    surfaceContainerHigh = Color(0xFFF0F1F5),
    surfaceContainerHighest = Color(0xFFE8E9EF),
    outline = Color(0xFF747884),
    outlineVariant = Color(0xFFE2E4EA),
)

private val DesktopTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.48).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.16).sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.12.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.12.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.15.sp,
    ),
)

@Composable
fun JukeKartDesktopTheme(
    accent: DesktopThemeAccent,
    reducedMotion: Boolean,
    content: @Composable () -> Unit,
) {
    DesktopTokens.applyAccent(accent)
    com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens.applyAccent(accent)
    CompositionLocalProvider(
        LocalDesktopAccent provides accent,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = desktopColorScheme(accent),
            typography = DesktopTypography,
            content = content,
        )
    }
}
