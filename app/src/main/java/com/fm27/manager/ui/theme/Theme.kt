package com.fm27.manager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object FMColors {
    val BgDark = Color(0xFF0B0F19)
    val CardBg = Color(0xFF131A26)
    val CardElevated = Color(0xFF1B2436)
    val Border = Color(0xFF26324A)

    val PitchGreen = Color(0xFF00E676)
    val PitchDark = Color(0xFF103824)
    val PitchStripe = Color(0xFF14422B)
    val Cyan = Color(0xFF00B0FF)
    val Gold = Color(0xFFFFD54F)
    val Amber = Color(0xFFFFAB00)
    val Red = Color(0xFFFF5252)

    val TextPrimary = Color(0xFFF3F6FC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
}

private val DarkScheme = darkColorScheme(
    primary = FMColors.PitchGreen,
    onPrimary = Color(0xFF061A0E),
    secondary = FMColors.Cyan,
    onSecondary = Color(0xFF051824),
    tertiary = FMColors.Gold,
    background = FMColors.BgDark,
    onBackground = FMColors.TextPrimary,
    surface = FMColors.CardBg,
    onSurface = FMColors.TextPrimary,
    surfaceVariant = FMColors.CardElevated,
    onSurfaceVariant = FMColors.TextSecondary,
    error = FMColors.Red
)

@Composable
fun FM27Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        content = content
    )
}
