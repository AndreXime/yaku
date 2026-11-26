package com.yaku.app.pdf

import android.net.Uri
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicReference

internal object AndroidPdfInbound {
    private val pending = AtomicReference<PdfSource?>(null)
    private val listeners = CopyOnWriteArrayList<() -> Unit>()

    fun offer(uri: Uri, displayName: String) {
        pending.set(
            PdfSource(
                id = uri.toString(),
                displayName = displayName.ifBlank { uri.lastPathSegment ?: "documento.pdf" },
            ),
        )
        listeners.forEach { listener -> listener() }
    }

    fun hasPending(): Boolean = pending.get() != null

    fun consume(): PdfSource? = pending.getAndSet(null)

    fun addListener(listener: () -> Unit) {
        listeners.add(listener)
    }

    fun removeListener(listener: () -> Unit) {
        listeners.remove(listener)
    }
}

actual fun hasInboundPdf(): Boolean = AndroidPdfInbound.hasPending()

actual fun consumeInboundPdf(): PdfSource? = AndroidPdfInbound.consume()

actual fun observeInboundPdf(onInbound: () -> Unit): () -> Unit {
    AndroidPdfInbound.addListener(onInbound)
    return { AndroidPdfInbound.removeListener(onInbound) }
}
