package com.yaku.app.pdf

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PdfModelsTest {
    @Test
    fun coercePageKeepsBounds() {
        assertEquals(0, coercePdfPage(-1, 3))
        assertEquals(1, coercePdfPage(1, 3))
        assertEquals(2, coercePdfPage(99, 3))
        assertEquals(0, coercePdfPage(0, 0))
    }

    @Test
    fun zoomStepsMoveAlongScale() {
        assertEquals(1.25f, nextPdfZoom(1f))
        assertTrue(nextPdfZoom(PdfMaxZoom) <= PdfMaxZoom + 0.001f)
        assertEquals(1f, previousPdfZoom(1.25f), 0.001f)
        assertTrue(previousPdfZoom(PdfMinZoom) >= PdfMinZoom - 0.001f)
    }

    @Test
    fun coerceZoomClampsRange() {
        assertEquals(PdfMinZoom, coercePdfZoom(0.2f))
        assertEquals(PdfMaxZoom, coercePdfZoom(9f))
        assertEquals(2f, coercePdfZoom(2f))
    }

    @Test
    fun zoomLabelIsPercent() {
        assertEquals("100%", formatPdfZoomLabel(1f))
        assertEquals("150%", formatPdfZoomLabel(1.5f))
        assertEquals("200%", formatPdfZoomLabel(2f))
    }
}
