package com.yaku.app.qrcode

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import javax.swing.SwingUtilities
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image

actual fun pngBytesToImageBitmap(bytes: ByteArray): ImageBitmap? =
    runCatching {
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    }.getOrNull()

actual suspend fun saveQrPng(bytes: ByteArray, suggestedName: String): QrSaveResult {
    val destination = pickSaveFile(suggestedName) ?: return QrSaveResult.Cancelled
    return withContext(Dispatchers.IO) {
        runCatching {
            destination.writeBytes(bytes)
            QrSaveResult.Saved(pathLabel = destination.absolutePath)
        }.getOrElse { error ->
            QrSaveResult.Failed(message = error.message ?: "Falha ao salvar")
        }
    }
}

private suspend fun pickSaveFile(suggestedName: String): File? =
    suspendCancellableCoroutine { continuation ->
        SwingUtilities.invokeLater {
            val dialog = FileDialog(null as Frame?, "Salvar QR Code", FileDialog.SAVE)
            dialog.file = suggestedName
            dialog.isVisible = true
            val dir = dialog.directory
            val name = dialog.file
            val file = if (dir.isNullOrBlank() || name.isNullOrBlank()) {
                null
            } else {
                val withExt = if (name.endsWith(".png", ignoreCase = true)) name else "$name.png"
                File(dir, withExt)
            }
            if (continuation.isActive) {
                continuation.resume(file)
            }
        }
    }
