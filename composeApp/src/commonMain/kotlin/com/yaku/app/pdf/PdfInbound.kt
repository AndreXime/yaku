package com.yaku.app.pdf

expect fun hasInboundPdf(): Boolean

expect fun consumeInboundPdf(): PdfSource?

expect fun observeInboundPdf(onInbound: () -> Unit): () -> Unit
