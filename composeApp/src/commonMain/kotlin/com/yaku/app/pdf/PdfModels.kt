package com.yaku.app.pdf

import androidx.compose.ui.graphics.ImageBitmap

data class PdfSource(
    val id: String,
    val displayName: String,
)

interface PdfSession {
    val pageCount: Int
    val displayName: String
    suspend fun renderPage(pageIndex: Int, scale: Float): ImageBitmap
    fun close()
}

sealed class PdfOpenResult {
    data class Ready(val session: PdfSession) : PdfOpenResult()
    data class NeedsPassword(val source: PdfSource) : PdfOpenResult()
    data class Failed(val message: String) : PdfOpenResult()
}

const val PdfMinZoom: Float = 1f
const val PdfMaxZoom: Float = 4f
const val PdfDefaultZoom: Float = 1f

fun coercePdfPage(index: Int, pageCount: Int): Int {
    if (pageCount <= 0) return 0
    return index.coerceIn(0, pageCount - 1)
}

fun coercePdfZoom(zoom: Float): Float = zoom.coerceIn(PdfMinZoom, PdfMaxZoom)

fun nextPdfZoom(current: Float): Float = coercePdfZoom(current * 1.25f)

fun previousPdfZoom(current: Float): Float = coercePdfZoom(current / 1.25f)

fun formatPdfZoomLabel(scale: Float): String =
    "${(scale * 100f).toInt()}%"
