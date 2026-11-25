package com.yaku.app.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val YakuTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = YakuDisplayFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 56.sp,
        lineHeight = 60.sp,
        letterSpacing = (-1).sp,
        color = YakuInk,
    ),
    headlineMedium = TextStyle(
        fontFamily = YakuDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp,
        color = YakuInk,
    ),
    titleLarge = TextStyle(
        fontFamily = YakuDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = YakuInk,
    ),
    titleMedium = TextStyle(
        fontFamily = YakuBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        color = YakuInk,
    ),
    bodyLarge = TextStyle(
        fontFamily = YakuBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 26.sp,
        color = YakuInk,
    ),
    bodyMedium = TextStyle(
        fontFamily = YakuBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        color = YakuSumi,
    ),
    labelLarge = TextStyle(
        fontFamily = YakuBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp,
        color = YakuSumi,
    ),
)
