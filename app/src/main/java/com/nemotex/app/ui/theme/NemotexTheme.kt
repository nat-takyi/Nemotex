package com.nemotex.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NemotexDarkColorScheme = darkColorScheme(
    primary = BrandColors.Coral,
    onPrimary = BrandColors.Navy,
    secondary = BrandColors.Turquoise,
    onSecondary = BrandColors.Navy,
    background = BrandColors.Navy,
    onBackground = BrandColors.Foreground,
    surface = BrandColors.Surface,
    onSurface = BrandColors.Foreground,
    surfaceVariant = BrandColors.Surface,
    onSurfaceVariant = BrandColors.Foreground,
)

@Composable
fun NemotexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NemotexDarkColorScheme,
        content = content,
    )
}
