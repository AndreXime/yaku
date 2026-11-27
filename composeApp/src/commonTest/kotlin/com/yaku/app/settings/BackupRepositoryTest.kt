package com.yaku.app.settings

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.yaku.app.data.YakuDatabase
import kotlin.test.Test
import kotlin.test.assertEquals

class BackupRepositoryTest {
    private fun repository(): BackupRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        YakuDatabase.Schema.create(driver)
        return BackupRepository(YakuDatabase(driver))
    }

    private fun sampleBackup() = YakuBackup(
        version = 1,
        exportedAt = "2026-11-26T12:00:00Z",
        expenses = listOf(
            ExpenseBackupDto(20.0, "2026-11-01", "Mercado", "Expense"),
            ExpenseBackupDto(100.0, "2026-11-02", "Salário", "Income"),
        ),
        catalog = listOf(
            CatalogBackupDto("Duna", "Filme", "WantTo", rating = null),
        ),
        checklist = listOf(
            ChecklistBackupDto("Ler capítulo", done = false),
            ChecklistBackupDto("Enviar prova", done = true),
        ),
    )

    @Test
    fun replaceClearsAndLoads() {
        val repository = repository()
        repository.mergeWith(sampleBackup())
        repository.replaceWith(
            sampleBackup().copy(
                expenses = listOf(
                    ExpenseBackupDto(5.0, "2026-11-26", "Bonde", "Expense"),
                ),
                catalog = emptyList(),
                checklist = emptyList(),
            ),
        )
        val exported = repository.exportBackup()
        assertEquals(1, exported.expenses.size)
        assertEquals(0, exported.catalog.size)
        assertEquals(0, exported.checklist.size)
        assertEquals(5.0, exported.expenses.single().amount)
    }

    @Test
    fun mergeAppends() {
        val repository = repository()
        repository.mergeWith(sampleBackup())
        repository.mergeWith(sampleBackup())
        val exported = repository.exportBackup()
        assertEquals(4, exported.expenses.size)
        assertEquals(2, exported.catalog.size)
        assertEquals(4, exported.checklist.size)
    }
}
