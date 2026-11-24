package com.everyday.app.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val QuietPaperColorScheme = lightColorScheme(
    primary = EverydayPrimary,
    onPrimary = EverydayOnPrimary,
    secondary = EverydaySecondary,
    onSecondary = EverydayOnBackground,
    background = EverydayBackground,
    onBackground = EverydayOnBackground,
    surface = EverydaySurface,
    onSurface = EverydayOnBackground,
    surfaceVariant = EverydaySurfaceVariant,
    onSurfaceVariant = EverydayMuted,
    outline = EverydayOutline,
    error = EverydayError,
    onError = EverydayOnPrimary,
)

private val QuietPaperShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(16.dp),
)

@Composable
fun EverydayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QuietPaperColorScheme,
        typography = EverydayTypography,
        shapes = QuietPaperShapes,
        content = content,
    )
}
