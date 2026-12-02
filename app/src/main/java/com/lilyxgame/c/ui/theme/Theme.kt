package com.lilyxgame.c.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VaultColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = VelvetNight,
    secondary = Ember,
    onSecondary = TextCream,
    tertiary = CrimsonBright,
    background = VelvetNight,
    onBackground = TextCream,
    surface = VelvetDeep,
    onSurface = TextCream,
    surfaceVariant = VelvetPanel,
    onSurfaceVariant = TextRose,
    error = DangerRed
)

@Composable
fun ClassicJewelsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VaultColorScheme,
        typography = Typography,
        content = content
    )
}
