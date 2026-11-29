package com.kodora.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val KodoraColorScheme = darkColorScheme(
    primary = KodoraCoral,
    onPrimary = KodoraTextPrimary,
    secondary = KodoraPurple,
    onSecondary = KodoraTextPrimary,
    tertiary = KodoraGold,
    background = KodoraBg,
    onBackground = KodoraTextPrimary,
    surface = KodoraSurface,
    onSurface = KodoraTextPrimary,
    surfaceVariant = KodoraSurfaceMuted,
    onSurfaceVariant = KodoraTextSecondary,
    outline = KodoraBorder,
    error = KodoraCoral,
    onError = KodoraTextPrimary,
)

@Composable
fun KodoraTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = KodoraColorScheme,
        typography = KodoraTypography,
        content = content,
    )
}
