package com.lilyxgame.c.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VaultColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = VaultNight,
    secondary = NeonMagenta,
    onSecondary = TextCream,
    tertiary = NeonViolet,
    background = VaultNight,
    onBackground = TextCream,
    surface = VaultDeep,
    onSurface = TextCream,
    surfaceVariant = VaultPanel,
    onSurfaceVariant = TextLavender,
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
