package com.fm27.manager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object FMColors {
    val BgDark = Color(0xFF0A141E)
    val BgTop = Color(0xFF0E1D28)
    val BgDeep = Color(0xFF071018)
    val CardBg = Color(0xFF11202B)
    val CardBgGlass = Color(0xE6132533)
    val CardElevated = Color(0xFF193040)
    val Border = Color(0xFF284354)
    val BorderHighlight = Color(0xFF3A6078)

    val PitchGreen = Color(0xFF18E28D)
    val PitchGreenSoft = Color(0xFF0EB06D)
    val PitchDark = Color(0xFF1E6A2C)
    val PitchStripe = Color(0xFF237733)
    val Cyan = Color(0xFF2BC4F3)
    val Teal = Color(0xFF1F9A8A)
    val Gold = Color(0xFFE5BD55)
    val Amber = Color(0xFFF5A623)
    val Orange = Color(0xFFE67E22)
    val Red = Color(0xFFE5484D)
    val Purple = Color(0xFF7B57C2)

    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFFA0B4C5)
    val TextMuted = Color(0xFF6B8296)
}

private val DarkScheme = darkColorScheme(
    primary = FMColors.PitchGreen,
    onPrimary = Color(0xFF051A10),
    secondary = FMColors.Cyan,
    onSecondary = Color(0xFF051A24),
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
