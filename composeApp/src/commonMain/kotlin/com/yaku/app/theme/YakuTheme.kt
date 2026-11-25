package com.yaku.app.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val QuietPaperColorScheme = lightColorScheme(
    primary = YakuPrimary,
    onPrimary = YakuOnPrimary,
    secondary = YakuSecondary,
    onSecondary = YakuOnBackground,
    background = YakuBackground,
    onBackground = YakuOnBackground,
    surface = YakuSurface,
    onSurface = YakuOnBackground,
    surfaceVariant = YakuSurfaceVariant,
    onSurfaceVariant = YakuMuted,
    outline = YakuOutline,
    error = YakuError,
    onError = YakuOnPrimary,
)

private val QuietPaperShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(16.dp),
)

@Composable
fun YakuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QuietPaperColorScheme,
        typography = YakuTypography,
        shapes = QuietPaperShapes,
        content = content,
    )
}
