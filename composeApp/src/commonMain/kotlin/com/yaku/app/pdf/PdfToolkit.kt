package com.yaku.app.pdf

expect object PdfToolkit {
    suspend fun pickPdf(): PdfSource?

    suspend fun open(source: PdfSource, password: String? = null): PdfOpenResult
}
