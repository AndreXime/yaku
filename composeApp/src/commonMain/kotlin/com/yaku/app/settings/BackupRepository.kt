package com.yaku.app.settings

import com.yaku.app.data.YakuDatabase
import com.yaku.app.platform.epochNowMillis
import com.yaku.app.platform.formatUtcDateTime
import com.yaku.app.platform.todayIsoDateUtc

class BackupRepository(private val db: YakuDatabase) {
    fun exportBackup(): YakuBackup {
        val expenses = db.yakuQueries.selectAllExpenses().executeAsList().map { row ->
            ExpenseBackupDto(
                amount = row.amount,
                dateIso = row.entry_date,
                category = row.category,
                type = row.entry_type,
            )
        }
        val catalog = db.yakuQueries.selectAllCatalog().executeAsList().map { row ->
            CatalogBackupDto(
                title = row.title,
                category = row.media_type,
                status = row.status,
                rating = row.rating?.toInt(),
            )
        }
        val checklist = db.yakuQueries.selectAllChecklist().executeAsList().map { row ->
            ChecklistBackupDto(
                body = row.body,
                done = row.done != 0L,
            )
        }
        return YakuBackup(
            version = 1,
            exportedAt = formatUtcDateTime(epochNowMillis()),
            expenses = expenses,
            catalog = catalog,
            checklist = checklist,
        )
    }

    fun replaceWith(backup: YakuBackup) {
        validateBackup(backup)?.let { error(it) }
        db.yakuQueries.transaction {
            db.yakuQueries.deleteAllExpenses()
            db.yakuQueries.deleteAllCatalog()
            db.yakuQueries.deleteAllChecklist()
            insertAll(backup)
        }
    }

    fun mergeWith(backup: YakuBackup) {
        validateBackup(backup)?.let { error(it) }
        db.yakuQueries.transaction {
            insertAll(backup)
        }
    }

    private fun insertAll(backup: YakuBackup) {
        backup.expenses.forEach { item ->
            db.yakuQueries.insertExpense(
                amount = item.amount,
                entry_date = item.dateIso,
                category = item.category,
                entry_type = item.type,
            )
        }
        backup.catalog.forEach { item ->
            db.yakuQueries.insertCatalog(
                title = item.title,
                media_type = item.category,
                status = item.status,
                rating = item.rating?.toLong(),
            )
        }
        backup.checklist.forEach { item ->
            db.yakuQueries.insertChecklistFull(
                body = item.body,
                done = if (item.done) 1 else 0,
            )
        }
    }
}

fun suggestedBackupFileName(epochMillis: Long = epochNowMillis()): String =
    "yaku-backup-${todayIsoDateUtc(epochMillis)}.json"
