package com.everyday.app.cores

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ColorMathTest {
    @Test
    fun parseHex_acceptsHashAndShort() {
        assertEquals(RgbColor(11, 92, 85), parseHex("#0B5C55"))
        assertEquals(RgbColor(255, 0, 0), parseHex("#f00"))
        assertNull(parseHex("zzzzzz"))
        assertNull(parseHex("#12"))
    }

    @Test
    fun rgbHexRoundTrip() {
        val rgb = RgbColor(11, 92, 85)
        assertEquals("#0B5C55", rgbToHex(rgb))
        assertEquals(rgb, parseHex(rgbToHex(rgb)))
    }

    @Test
    fun rgbHslRoundTripApprox() {
        val original = RgbColor(11, 92, 85)
        val back = hslToRgb(rgbToHsl(original))
        assertTrue(abs(original.r - back.r) <= 1)
        assertTrue(abs(original.g - back.g) <= 1)
        assertTrue(abs(original.b - back.b) <= 1)
    }

    @Test
    fun complementaryHueDiffersBy180() {
        val base = HslColor(40f, 0.7f, 0.45f)
        val colors = harmonyColors(base, ColorHarmony.Complementary)
        assertEquals(2, colors.size)
        assertEquals(220f, colors[1].h, absoluteTolerance = 0.01f)
    }

    @Test
    fun tintsIncreaseLightness() {
        val base = HslColor(200f, 0.5f, 0.4f)
        val series = tints(base, steps = 3)
        assertTrue(series.zipWithNext().all { (a, b) -> a.l < b.l })
        assertTrue(series.last().l > base.l)
    }

    @Test
    fun cssBlockContainsHex() {
        val block = cssBlock("#ABCDEF")
        assertTrue(block.contains("#ABCDEF"))
        assertTrue(block.contains("\$color"))
        assertNotNull(block)
    }

    @Test
    fun hsvRoundTripApprox() {
        val original = RgbColor(245, 73, 39)
        val back = hsvToRgb(rgbToHsv(original))
        assertTrue(abs(original.r - back.r) <= 1)
        assertTrue(abs(original.g - back.g) <= 1)
        assertTrue(abs(original.b - back.b) <= 1)
    }
}
