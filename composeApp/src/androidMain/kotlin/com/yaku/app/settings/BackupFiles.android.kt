package com.yaku.app.settings

import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.yaku.app.platform.AndroidAppContext
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

actual suspend fun saveBackupJson(content: String, suggestedName: String): BackupSaveResult {
    val activity = AndroidAppContext.requireActivity()
    val destination = createDocumentUri(activity, "application/json", suggestedName)
        ?: return BackupSaveResult.Cancelled
    return withContext(Dispatchers.IO) {
        runCatching {
            activity.contentResolver.openOutputStream(destination)?.use { stream ->
                stream.write(content.encodeToByteArray())
            } ?: error("Não foi possível gravar o arquivo")
            BackupSaveResult.Saved(pathLabel = suggestedName)
        }.getOrElse { error ->
            BackupSaveResult.Failed(message = error.message ?: "Falha ao salvar")
        }
    }
}

actual suspend fun pickBackupJson(): BackupPickResult {
    val activity = AndroidAppContext.requireActivity()
    val uri = openDocumentUri(activity) ?: return BackupPickResult.Cancelled
    return withContext(Dispatchers.IO) {
        runCatching {
            val bytes = activity.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Não foi possível ler o arquivo")
            BackupPickResult.Picked(
                text = bytes.decodeToString(),
                displayName = uri.lastPathSegment ?: "backup.json",
            )
        }.getOrElse { error ->
            BackupPickResult.Failed(message = error.message ?: "Falha ao ler arquivo")
        }
    }
}

private suspend fun createDocumentUri(
    activity: ComponentActivity,
    mimeType: String,
    suggestedName: String,
): Uri? = suspendCancellableCoroutine { continuation ->
    val key = "yaku_backup_save_${System.nanoTime()}"
    var launcher: ActivityResultLauncher<String>? = null
    launcher = activity.activityResultRegistry.register(
        key,
        ActivityResultContracts.CreateDocument(mimeType),
    ) { uri ->
        launcher?.unregister()
        if (continuation.isActive) continuation.resume(uri)
    }
    continuation.invokeOnCancellation {
        runCatching { launcher?.unregister() }
    }
    launcher.launch(suggestedName)
}

private suspend fun openDocumentUri(activity: ComponentActivity): Uri? =
    suspendCancellableCoroutine { continuation ->
        val key = "yaku_backup_open_${System.nanoTime()}"
        var launcher: ActivityResultLauncher<Array<String>>? = null
        launcher = activity.activityResultRegistry.register(
            key,
            ActivityResultContracts.OpenDocument(),
        ) { uri ->
            launcher?.unregister()
            if (continuation.isActive) continuation.resume(uri)
        }
        continuation.invokeOnCancellation {
            runCatching { launcher?.unregister() }
        }
        launcher.launch(arrayOf("application/json", "text/*", "*/*"))
    }
