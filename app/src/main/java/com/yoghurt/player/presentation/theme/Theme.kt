package com.yoghurt.player.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yoghurt.player.R

// Colours taken from the Figma file. The dark set is derived from it (Figma only has light screens).
data class Palette(
    val background: Color, val ink: Color, val muted: Color, val chip: Color,
    val selected: Color, val divider: Color, val miniPlayer: Color
)

private val LightPalette = Palette(Color(0xFFF9F6ED), Color(0xFF192D24), Color(0xFF536459),
    Color(0xFFE5EBDE), Color(0xFFDCE7D9), Color(0xFFDDDCD0), Color(0xFF192D24))
private val DarkPalette = Palette(Color(0xFF111E18), Color(0xFFFFF7E8), Color(0xFFC1D0C2),
    Color(0xFF253E33), Color(0xFF2F4C3F), Color(0xFF2A4136), Color(0xFF253E33))

val Peach = Color(0xFFFFAD77)
val OnPeach = Color(0xFF192D24)
val Cream = Color(0xFFFFF7E8)
val Sage = Color(0xFFC1D0C2)
val Forest = Color(0xFF172D25)
val ForestChip = Color(0xFF253E33)
val WaveIdle = Color(0xFF567467)
val FeaturedGreen = Color(0xFF304737)

val LocalPalette = staticCompositionLocalOf { LightPalette }

val Display = FontFamily(Font(R.font.fraunces_semibold, FontWeight.SemiBold))
val Body = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal), Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold), Font(R.font.inter_bold, FontWeight.Bold)
)

fun display(size: Int, line: Int, spacing: Float = -0.7f) = TextStyle(
    fontFamily = Display, fontWeight = FontWeight.SemiBold,
    fontSize = size.sp, lineHeight = line.sp, letterSpacing = spacing.sp
)

fun body(size: Int, line: Int, weight: FontWeight = FontWeight.Normal, spacing: Float = 0f) = TextStyle(
    fontFamily = Body, fontWeight = weight,
    fontSize = size.sp, lineHeight = line.sp, letterSpacing = spacing.sp
)

private val Base = Typography()
private val AppType = Base.copy(
    headlineSmall = display(28, 36), titleLarge = display(24, 30),
    titleMedium = body(15, 19, FontWeight.SemiBold),
    bodyLarge = body(15, 20), bodyMedium = body(13, 20), bodySmall = body(12, 16),
    labelLarge = body(13, 18, FontWeight.SemiBold)
)

object Spacing {
    val small = 8.dp
    val medium = 16.dp
    val large = 24.dp
}

@Composable
fun YoghurtTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val p = if (dark) DarkPalette else LightPalette
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val scheme = base.copy(
        primary = p.ink, onPrimary = p.background, secondaryContainer = p.selected, onSecondaryContainer = p.ink,
        background = p.background, onBackground = p.ink, surface = p.background, onSurface = p.ink,
        onSurfaceVariant = p.muted, surfaceVariant = p.chip, outline = p.muted, outlineVariant = p.divider,
        surfaceContainerLowest = p.background, surfaceContainerLow = p.background, surfaceContainer = p.chip,
        surfaceContainerHigh = p.chip, surfaceContainerHighest = p.chip
    )
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme, typography = AppType, content = content)
    }
}
