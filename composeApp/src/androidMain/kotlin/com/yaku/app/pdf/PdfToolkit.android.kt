package com.yaku.app.pdf

import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import com.tom_roush.pdfbox.rendering.PDFRenderer
import com.yaku.app.platform.AndroidAppContext
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

private var pdfBoxReady = false

private fun ensurePdfBox() {
    if (!pdfBoxReady) {
        PDFBoxResourceLoader.init(AndroidAppContext.context)
        pdfBoxReady = true
    }
}

actual object PdfToolkit {
    actual suspend fun pickPdf(): PdfSource? {
        val activity = AndroidAppContext.requireActivity()
        return suspendCancellableCoroutine { continuation ->
            val key = "yaku_pick_pdf_${System.nanoTime()}"
            var launcher: ActivityResultLauncher<Array<String>>? = null
            launcher = activity.activityResultRegistry.register(
                key,
                ActivityResultContracts.OpenDocument(),
            ) { uri ->
                launcher?.unregister()
                if (!continuation.isActive) return@register
                if (uri == null) {
                    continuation.resume(null)
                    return@register
                }
                runCatching {
                    activity.contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                }
                continuation.resume(
                    PdfSource(
                        id = uri.toString(),
                        displayName = queryDisplayName(activity, uri),
                    ),
                )
            }
            continuation.invokeOnCancellation {
                runCatching { launcher?.unregister() }
            }
            launcher.launch(arrayOf("application/pdf"))
        }
    }

    actual suspend fun open(source: PdfSource, password: String?): PdfOpenResult =
        withContext(Dispatchers.IO) {
            ensurePdfBox()
            runCatching {
                val file = resolveLocalFile(source)
                val document = openDocument(file, password)
                PdfOpenResult.Ready(
                    AndroidPdfSession(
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
        PDDocument.load(file)
    } else {
        PDDocument.load(file, password)
    }
}

private fun resolveLocalFile(source: PdfSource): File {
    val asFile = File(source.id)
    if (asFile.isFile) return asFile

    val uri = Uri.parse(source.id)
    val context = AndroidAppContext.context
    val cacheFile = File(context.cacheDir, "yaku-pdf-${source.id.hashCode()}.pdf")
    context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(cacheFile).use { output ->
            input.copyTo(output)
        }
    } ?: error("Não foi possível ler o arquivo PDF.")
    return cacheFile
}

private fun queryDisplayName(activity: ComponentActivity, uri: Uri): String {
    val resolver = activity.contentResolver
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) {
                val name = cursor.getString(index)
                if (!name.isNullOrBlank()) return name
            }
        }
    }
    return uri.lastPathSegment ?: "documento.pdf"
}

private class AndroidPdfSession(
    private val document: PDDocument,
    override val displayName: String,
) : PdfSession {
    override val pageCount: Int = document.numberOfPages

    override suspend fun renderPage(pageIndex: Int, scale: Float): ImageBitmap =
        withContext(Dispatchers.IO) {
            val renderer = PDFRenderer(document)
            val bitmap: Bitmap = renderer.renderImage(
                coercePdfPage(pageIndex, pageCount),
                scale.coerceIn(0.5f, 8f),
            )
            bitmap.asImageBitmap()
        }

    override fun close() {
        runCatching { document.close() }
    }
}
