package com.yaku.app.profile

import com.yaku.app.data.YakuDatabase
import com.yaku.app.platform.epochNowMillis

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
            exportedAt = formatExportedAt(epochNowMillis()),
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

fun formatExportedAt(epochMillis: Long): String {
    val totalSeconds = epochMillis / 1000
    val days = floorDiv(totalSeconds, 86_400L)
    val sod = floorMod(totalSeconds, 86_400L).toInt()
    val (year, month, day) = civilFromDays(days)
    val hour = sod / 3600
    val minute = (sod % 3600) / 60
    val second = sod % 60
    return "${pad(year, 4)}-${pad(month, 2)}-${pad(day, 2)}T" +
        "${pad(hour, 2)}:${pad(minute, 2)}:${pad(second, 2)}Z"
}

fun suggestedBackupFileName(epochMillis: Long = epochNowMillis()): String {
    val stamp = formatExportedAt(epochMillis).take(10)
    return "yaku-backup-$stamp.json"
}

private fun pad(value: Int, width: Int): String = value.toString().padStart(width, '0')

private fun floorDiv(a: Long, b: Long): Long {
    var q = a / b
    val r = a % b
    if ((r != 0L) && ((r < 0) != (b < 0))) q -= 1
    return q
}

private fun floorMod(a: Long, b: Long): Long = a - floorDiv(a, b) * b

private fun civilFromDays(zIn: Long): Triple<Int, Int, Int> {
    val z = zIn + 719_468
    val era = floorDiv(z, 146_097)
    val doe = z - era * 146_097
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146_096) / 365
    val y = yoe + era * 400
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val d = doy - (153 * mp + 2) / 5 + 1
    val m = mp + (if (mp < 10) 3 else -9)
    val year = y + (if (m <= 2) 1 else 0)
    return Triple(year.toInt(), m.toInt(), d.toInt())
}
