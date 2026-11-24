package com.everyday.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EverydayLightColorScheme = lightColorScheme(
    primary = EverydayPrimary,
    onPrimary = EverydayOnPrimary,
    secondary = EverydaySecondary,
    onSecondary = EverydayOnBackground,
    background = EverydayBackground,
    onBackground = EverydayOnBackground,
    surface = EverydaySurface,
    onSurface = EverydayOnBackground,
    surfaceVariant = EverydaySurfaceVariant,
    onSurfaceVariant = EverydayOnBackground,
)

@Composable
fun EverydayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EverydayLightColorScheme,
        content = content,
    )
}
