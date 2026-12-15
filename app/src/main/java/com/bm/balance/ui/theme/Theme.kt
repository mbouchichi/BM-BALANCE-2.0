package com.bm.balance.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// LG ThinQ Midnight Blue / OLED palette
val OledBlack = Color(0xFF000000)
val SurfaceCard = Color(0xFF1E2126)
val SurfaceCardElevated = Color(0xFF181C24)
val SurfaceInput = Color(0xFF121418)
val SurfaceDialog = Color(0xFF1C1F24)
val SurfaceInset = Color(0xFF0B0C0E)
val SurfaceButtonMuted = Color(0xFF262A31)
val DividerHairline = Color(0x14FFFFFF)

val TextPrimary = Color(0xFFF5F7FA)
val TextSecondary = Color(0xFFC9D0DC)
val TextMuted = Color(0xFF939AA6)

val AccentIndigo = Color(0xFF6B8AFF)
val AccentIndigoSolid = Color(0xFF4F6EF7)
val AccentPeriwinkle = Color(0xFF8FA2FF)
val AccentFocusBorder = Color(0xFF788BFF)

val StatusCoral = Color(0xFFF87171)
val StatusDestructive = Color(0xFFE58565)
val StatusAmber = Color(0xFFFBBF24)

// Distinct muted palette for Category breakdown chart
val CategoryChartPalette = listOf(
    Color(0xFF6B8AFF), // Indigo
    Color(0xFF2DD4BF), // Turquoise doux
    Color(0xFFF5B951), // Ambre doux
    Color(0xFFC084FC), // Lavande
    Color(0xFFF48C72), // Corail terracotta
    Color(0xFF94A3B8)  // Ardoise
)

private val BmBalanceColorScheme = darkColorScheme(
    primary = AccentIndigoSolid,
    onPrimary = Color.White,
    secondary = AccentPeriwinkle,
    background = OledBlack,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceInput,
    onSurfaceVariant = TextMuted,
    error = StatusCoral
)

@Composable
fun BmBalanceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BmBalanceColorScheme,
        content = content
    )
}
