package com.yaku.app.settings

sealed class BackupSaveResult {
    data class Saved(val pathLabel: String) : BackupSaveResult()
    data object Cancelled : BackupSaveResult()
    data class Failed(val message: String) : BackupSaveResult()
}

sealed class BackupPickResult {
    data class Picked(val text: String, val displayName: String) : BackupPickResult()
    data object Cancelled : BackupPickResult()
    data class Failed(val message: String) : BackupPickResult()
}

expect suspend fun saveBackupJson(content: String, suggestedName: String): BackupSaveResult

expect suspend fun pickBackupJson(): BackupPickResult
