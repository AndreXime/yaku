package com.yaku.app.settings

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val backupJson = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
    encodeDefaults = true
}

fun encodeBackup(backup: YakuBackup): String =
    backupJson.encodeToString(backup)

fun decodeBackup(text: String): YakuBackup =
    backupJson.decodeFromString(YakuBackup.serializer(), text)

fun validateBackup(backup: YakuBackup): String? {
    if (backup.version < 1) return "Versão de backup inválida"
    backup.expenses.forEachIndexed { index, item ->
        if (item.amount <= 0.0) return "Gasto #$index com valor inválido"
        if (item.dateIso.isBlank()) return "Gasto #$index sem data"
        if (item.category.isBlank()) return "Gasto #$index sem categoria"
        if (item.type !in setOf("Income", "Expense")) return "Gasto #$index com tipo inválido"
    }
    backup.catalog.forEachIndexed { index, item ->
        if (item.title.isBlank()) return "Catálogo #$index sem título"
        if (item.category.isBlank()) return "Catálogo #$index sem tipo"
        if (item.status !in setOf("WantTo", "InProgress", "Done")) {
            return "Catálogo #$index com status inválido"
        }
        val rating = item.rating
        if (rating != null && rating !in 1..5) return "Catálogo #$index com nota inválida"
    }
    backup.checklist.forEachIndexed { index, item ->
        if (item.body.isBlank()) return "Checklist #$index sem texto"
    }
    return null
}
