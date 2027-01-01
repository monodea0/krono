package com.example.krono.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object KronoColors {
    val Bg = Color(0xFF0C0C0A)
    val Surface900 = Color(0xFF121210)
    val Card = Color(0xFF181714)
    val CardElevated = Color(0xFF201E1A)
    val Border = Color(0xFF2D2A24)
    val BorderSoft = Color(0xFF24221D)
    val Gold = Color(0xFFD6AE62)
    val GoldLight = Color(0xFFE2C07A)
    val GoldPale = Color(0xFFF0D599)
    val GoldSoft = Color(0x26D6AE62)
    val TextPrimary = Color(0xFFF2EFE7)
    val TextSecondary = Color(0xFF8E897E)
    val Sage = Color(0xFF5FB878)
    val Terra = Color(0xFFD96B5C)
}

private val KronoColorScheme = darkColorScheme(
    primary = KronoColors.Gold,
    onPrimary = KronoColors.Bg,
    background = KronoColors.Bg,
    onBackground = KronoColors.TextPrimary,
    surface = KronoColors.Card,
    onSurface = KronoColors.TextPrimary,
    surfaceVariant = KronoColors.CardElevated,
    onSurfaceVariant = KronoColors.TextSecondary,
    error = KronoColors.Terra
)

@Composable
fun KronoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KronoColorScheme,
        content = content
    )
}
