package com.yaku.app.pdf

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.FileDialog
import java.awt.Frame
import java.awt.image.BufferedImage
import java.io.File
import javax.swing.SwingUtilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.pdfbox.Loader
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException
import org.apache.pdfbox.rendering.PDFRenderer

actual object PdfToolkit {
    actual suspend fun pickPdf(): PdfSource? = onEdt {
        val dialog = FileDialog(null as Frame?, "Abrir PDF", FileDialog.LOAD)
        dialog.setFilenameFilter { _, name -> name.lowercase().endsWith(".pdf") }
        dialog.isVisible = true
        val file = dialog.files?.firstOrNull()
        if (file == null) {
            null
        } else {
            PdfSource(
                id = file.absolutePath,
                displayName = file.name,
            )
        }
    }

    actual suspend fun open(source: PdfSource, password: String?): PdfOpenResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val file = File(source.id)
                if (!file.isFile) {
                    return@withContext PdfOpenResult.Failed("Arquivo PDF não encontrado.")
                }
                val document = openDocument(file, password)
                PdfOpenResult.Ready(
                    DesktopPdfSession(
                        document = document,
                        displayName = source.displayName,
                    ),
                )
            }.getOrElse { error ->
                when (error) {
                    is InvalidPasswordException -> {
                        if (password.isNullOrEmpty()) {
                            PdfOpenResult.NeedsPassword(source)
                        } else {
                            PdfOpenResult.Failed("Senha incorreta.")
                        }
                    }
                    else -> PdfOpenResult.Failed(
                        error.message?.takeIf { it.isNotBlank() }
                            ?: "Não foi possível abrir o PDF.",
                    )
                }
            }
        }
}

private fun openDocument(file: File, password: String?): PDDocument {
    return if (password.isNullOrEmpty()) {
        Loader.loadPDF(file)
    } else {
        Loader.loadPDF(file, password)
    }
}

private class DesktopPdfSession(
    private val document: PDDocument,
    override val displayName: String,
) : PdfSession {
    override val pageCount: Int = document.numberOfPages

    override suspend fun renderPage(pageIndex: Int, scale: Float): ImageBitmap =
        withContext(Dispatchers.IO) {
            val renderer = PDFRenderer(document)
            val dpi = 72f * scale.coerceIn(0.5f, 8f)
            val image: BufferedImage = renderer.renderImageWithDPI(
                coercePdfPage(pageIndex, pageCount),
                dpi,
            )
            image.toComposeImageBitmap()
        }

    override fun close() {
        runCatching { document.close() }
    }
}

private suspend fun <T> onEdt(block: () -> T): T = withContext(Dispatchers.IO) {
    val holder = arrayOfNulls<Any?>(1)
    SwingUtilities.invokeAndWait {
        holder[0] = block()
    }
    @Suppress("UNCHECKED_CAST")
    holder[0] as T
}
