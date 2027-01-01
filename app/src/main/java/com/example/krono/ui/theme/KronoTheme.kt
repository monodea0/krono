package com.example.krono.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

object KronoColors {
    val Bg = Color(0xFF0C0C0A)
    val Surface900 = Color(0xFF13120F)
    val Card = Color(0xFF1A1915)
    val CardElevated = Color(0xFF24221C)
    val Border = Color(0xFF332F27)
    val BorderSoft = Color(0xFF28251F)
    val Gold = Color(0xFFD6AE62)
    val GoldLight = Color(0xFFE5C480)
    val GoldPale = Color(0xFFF3DAA2)
    val GoldSoft = Color(0x2BD6AE62)
    val TextPrimary = Color(0xFFF5F2EA)
    val TextSecondary = Color(0xFFA09A8E)
    val Sage = Color(0xFF63C27D)
    val Terra = Color(0xFFE07162)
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
        colorScheme = KronoColorScheme
    ) {
        CompositionLocalProvider(LocalContentColor provides KronoColors.TextPrimary) {
            Surface(
                color = KronoColors.Bg,
                contentColor = KronoColors.TextPrimary,
                content = content
            )
        }
    }
}
