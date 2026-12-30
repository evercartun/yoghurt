package com.yoghurt.player.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Berry = Color(0xFF8E2F5F)
private val Cream = Color(0xFFFFF8F1)
private val Plum = Color(0xFF1C1418)

private val Light = lightColorScheme(primary = Berry, onPrimary = Color.White, background = Cream, surface = Cream)
private val Dark = darkColorScheme(primary = Color(0xFFFFB0CF), onPrimary = Color(0xFF560034), background = Plum, surface = Plum)

private val Base = Typography()
private val AppType = Base.copy(
    headlineMedium = Base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.SemiBold)
)

object Spacing {
    val small = 8.dp
    val medium = 16.dp
    val large = 24.dp
}

@Composable
fun YoghurtTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) Dark else Light,
        typography = AppType,
        content = content
    )
}
