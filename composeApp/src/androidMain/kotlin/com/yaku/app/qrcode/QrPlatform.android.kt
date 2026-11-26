package com.yaku.app.qrcode

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.yaku.app.platform.AndroidAppContext
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

actual fun pngBytesToImageBitmap(bytes: ByteArray): ImageBitmap? =
    runCatching {
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()

actual suspend fun saveQrPng(bytes: ByteArray, suggestedName: String): QrSaveResult {
    val activity = AndroidAppContext.requireActivity()
    val destination = createDocumentUri(activity, "image/png", suggestedName)
        ?: return QrSaveResult.Cancelled
    return withContext(Dispatchers.IO) {
        runCatching {
            activity.contentResolver.openOutputStream(destination)?.use { stream ->
                stream.write(bytes)
            } ?: error("Não foi possível gravar o arquivo")
            QrSaveResult.Saved(pathLabel = suggestedName)
        }.getOrElse { error ->
            QrSaveResult.Failed(message = error.message ?: "Falha ao salvar")
        }
    }
}

private suspend fun createDocumentUri(
    activity: ComponentActivity,
    mimeType: String,
    suggestedName: String,
): Uri? = suspendCancellableCoroutine { continuation ->
    val key = "yaku_qr_${System.nanoTime()}"
    var launcher: ActivityResultLauncher<String>? = null
    launcher = activity.activityResultRegistry.register(
        key,
        ActivityResultContracts.CreateDocument(mimeType),
    ) { uri ->
        launcher?.unregister()
        if (continuation.isActive) {
            continuation.resume(uri)
        }
    }
    continuation.invokeOnCancellation {
        runCatching { launcher?.unregister() }
    }
    launcher.launch(suggestedName)
}
