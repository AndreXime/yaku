package com.yaku.app.settings

import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import javax.swing.SwingUtilities
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

actual suspend fun saveBackupJson(content: String, suggestedName: String): BackupSaveResult {
    val destination = pickSaveFile(suggestedName) ?: return BackupSaveResult.Cancelled
    return withContext(Dispatchers.IO) {
        runCatching {
            destination.writeText(content)
            BackupSaveResult.Saved(pathLabel = destination.absolutePath)
        }.getOrElse { error ->
            BackupSaveResult.Failed(message = error.message ?: "Falha ao salvar")
        }
    }
}

actual suspend fun pickBackupJson(): BackupPickResult {
    val file = pickOpenFile() ?: return BackupPickResult.Cancelled
    return withContext(Dispatchers.IO) {
        runCatching {
            BackupPickResult.Picked(
                text = file.readText(),
                displayName = file.name,
            )
        }.getOrElse { error ->
            BackupPickResult.Failed(message = error.message ?: "Falha ao ler arquivo")
        }
    }
}

private suspend fun pickSaveFile(suggestedName: String): File? =
    suspendCancellableCoroutine { continuation ->
        SwingUtilities.invokeLater {
            val dialog = FileDialog(null as Frame?, "Exportar dados do Yaku", FileDialog.SAVE)
            dialog.file = suggestedName
            dialog.isVisible = true
            val dir = dialog.directory
            val name = dialog.file
            val file = if (dir.isNullOrBlank() || name.isNullOrBlank()) {
                null
            } else {
                val withExt = if (name.endsWith(".json", ignoreCase = true)) name else "$name.json"
                File(dir, withExt)
            }
            if (continuation.isActive) continuation.resume(file)
        }
    }

private suspend fun pickOpenFile(): File? =
    suspendCancellableCoroutine { continuation ->
        SwingUtilities.invokeLater {
            val dialog = FileDialog(null as Frame?, "Importar dados do Yaku", FileDialog.LOAD)
            dialog.isVisible = true
            val dir = dialog.directory
            val name = dialog.file
            val file = if (dir.isNullOrBlank() || name.isNullOrBlank()) null else File(dir, name)
            if (continuation.isActive) continuation.resume(file)
        }
    }
