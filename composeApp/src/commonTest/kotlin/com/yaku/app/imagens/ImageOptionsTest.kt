package com.yaku.app.imagens

import kotlin.test.Test
import kotlin.test.assertEquals

class ImageOptionsTest {
    @Test
    fun defaultsMatchSpec() {
        assertEquals(100, ImageOptionDefaults.qualityPercent)
        assertEquals(MaxWidth.Original, ImageOptionDefaults.maxWidth)
        assertEquals(OutputFormat.Original, ImageOptionDefaults.format)
    }

    @Test
    fun targetWidth_onlyShrinks() {
        assertEquals(800, targetWidth(800, MaxWidth.W1280))
        assertEquals(1280, targetWidth(4000, MaxWidth.W1280))
        assertEquals(4000, targetWidth(4000, MaxWidth.Original))
    }

    @Test
    fun coerceQuality_clamps() {
        assertEquals(0, coerceQuality(-5))
        assertEquals(100, coerceQuality(140))
        assertEquals(80, coerceQuality(80))
    }

    @Test
    fun fileExtension_byFormat() {
        assertEquals("png", OutputFormat.Png.fileExtension("jpg"))
        assertEquals("jpg", OutputFormat.Jpeg.fileExtension("png"))
        assertEquals("webp", OutputFormat.Webp.fileExtension("png"))
        assertEquals("jpg", OutputFormat.Original.fileExtension("jpg"))
        assertEquals("png", OutputFormat.Original.fileExtension(""))
    }

    @Test
    fun suggestedFileName_addsSuffix() {
        assertEquals("foto_yaku.webp", suggestedFileName("foto.PNG", OutputFormat.Webp))
        assertEquals("foto_yaku.jpg", suggestedFileName("foto", OutputFormat.Jpeg))
    }

    @Test
    fun uniqueFileName_addsNumericSuffix() {
        val existing = setOf("a_yaku.jpg", "a_yaku_2.jpg")
        assertEquals("a_yaku_3.jpg", uniqueFileName("a_yaku.jpg", existing))
        assertEquals("b_yaku.png", uniqueFileName("b_yaku.png", existing))
    }
}
