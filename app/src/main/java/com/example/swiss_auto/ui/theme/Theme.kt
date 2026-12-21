package com.example.swiss_auto.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SwissColorScheme = lightColorScheme(
    primary = SwissRed,
    onPrimary = Color.White,
    primaryContainer = IconBackground,
    onPrimaryContainer = Burgundy,
    background = AppBackground,
    onBackground = Ink,
    surface = CardSurface,
    onSurface = Ink,
    onSurfaceVariant = Muted,
    outline = Muted,
    outlineVariant = Border,
    surfaceContainer = AppBackground,
    surfaceContainerHigh = AppBackground,
)

@Composable
fun Swiss_autoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SwissColorScheme,
        typography = Typography,
        content = content
    )
}
