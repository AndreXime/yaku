package com.yaku.app.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorTest {
    @Test
    fun quietPaperTokensMatchSpec() {
        assertEquals(Color(0xFF0B5C55), YakuPrimary)
        assertEquals(Color(0xFFF7F6F3), YakuOnPrimary)
        assertEquals(Color(0xFF8B6B4A), YakuSecondary)
        assertEquals(Color(0xFFF7F6F3), YakuBackground)
        assertEquals(Color(0xFFFFFFFF), YakuSurface)
        assertEquals(Color(0xFF1A1C1B), YakuOnBackground)
        assertEquals(Color(0xFFE4E1DB), YakuOutline)
        assertEquals(Color(0xFF6B716E), YakuMuted)
        assertEquals(Color(0xFFB42318), YakuError)
        assertEquals(Color(0xFF0B5C55), TileExpenses)
        assertEquals(Color(0xFF3D4F5F), TileCatalog)
        assertEquals(Color(0xFF5C6B4A), TilePasswords)
        assertEquals(Color(0xFF6B5A3E), TileConverter)
        assertEquals(Color(0xFF4A5C6B), TileContas)
        assertEquals(Color(0xFF7A4E3A), TileCores)
        assertEquals(Color(0xFF4E5C6B), TileImagens)
        assertEquals(Color(0xFF5A5E5C), TileProfile)
    }
}
