package com.yaku.app.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WashiColorScheme = lightColorScheme(
    primary = YakuLacquer,
    onPrimary = YakuOnLacquer,
    secondary = YakuSumi,
    onSecondary = YakuInk,
    background = YakuBackground,
    onBackground = YakuInk,
    surface = YakuSurface,
    onSurface = YakuInk,
    surfaceVariant = YakuSurface,
    onSurfaceVariant = YakuSumi,
    outline = YakuHairline,
    error = YakuLacquer,
    onError = YakuOnLacquer,
)

private val WashiShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(8.dp),
)

@Composable
fun YakuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WashiColorScheme,
        typography = YakuTypography,
        shapes = WashiShapes,
        content = content,
    )
}
