package com.yaku.app.settings

import kotlinx.serialization.Serializable

@Serializable
data class YakuBackup(
    val version: Int = 1,
    val exportedAt: String,
    val expenses: List<ExpenseBackupDto> = emptyList(),
    val catalog: List<CatalogBackupDto> = emptyList(),
    val checklist: List<ChecklistBackupDto> = emptyList(),
)

@Serializable
data class ExpenseBackupDto(
    val amount: Double,
    val dateIso: String,
    val category: String,
    val type: String,
)

@Serializable
data class CatalogBackupDto(
    val title: String,
    val category: String,
    val status: String,
    val rating: Int? = null,
)

@Serializable
data class ChecklistBackupDto(
    val body: String,
    val done: Boolean = false,
)

data class BackupSummary(
    val expenses: Int,
    val catalog: Int,
    val checklist: Int,
)

fun YakuBackup.summary(): BackupSummary =
    BackupSummary(
        expenses = expenses.size,
        catalog = catalog.size,
        checklist = checklist.size,
    )
