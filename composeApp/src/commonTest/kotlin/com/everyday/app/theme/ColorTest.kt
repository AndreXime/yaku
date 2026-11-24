package com.everyday.app.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorTest {
    @Test
    fun deepInkTealTokensMatchSpec() {
        assertEquals(Color(0xFF0F5C54), EverydayPrimary)
        assertEquals(Color(0xFFF4F6F5), EverydayOnPrimary)
        assertEquals(Color(0xFFB8896A), EverydaySecondary)
        assertEquals(Color(0xFFF4F6F5), EverydayBackground)
        assertEquals(Color(0xFFFFFFFF), EverydaySurface)
        assertEquals(Color(0xFF14241F), EverydayOnBackground)
        assertEquals(Color(0xFFDEE8E4), EverydaySurfaceVariant)
    }
}
