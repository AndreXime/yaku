package com.yaku.app.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorTest {
    @Test
    fun washiTokensMatchSpec() {
        assertEquals(Color(0xFFF3EFE6), YakuBackground)
        assertEquals(Color(0xFF1C1915), YakuInk)
        assertEquals(Color(0xFFB8422A), YakuLacquer)
        assertEquals(Color(0xFF6E675C), YakuSumi)
        assertEquals(Color(0xFFFAF7F0), YakuSurface)
        assertEquals(Color(0xFF1C1915).copy(alpha = 0.12f), YakuHairline)
        assertEquals(Color(0xFFFAF7F0), YakuOnLacquer)
    }
}
