package com.yaku.app.pdf

actual fun hasInboundPdf(): Boolean = false

actual fun consumeInboundPdf(): PdfSource? = null

actual fun observeInboundPdf(onInbound: () -> Unit): () -> Unit = {}
