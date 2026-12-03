package com.yaku.app.expenses

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.yaku.app.data.YakuDatabase
import kotlin.test.Test
import kotlin.test.assertEquals

class ExpenseRepositoryTest {
    private fun repository(): ExpenseRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        YakuDatabase.Schema.create(driver)
        return ExpenseRepository(YakuDatabase(driver))
    }

    @Test
    fun addAndBalanceReflectEntries() {
        val repository = repository()

        repository.add(
            ExpenseEntry(
                amountCents = 20_000,
                dateIso = "2026-11-10",
                category = "Freela",
                type = EntryType.Income,
            ),
        )
        repository.add(
            ExpenseEntry(
                amountCents = 5_000,
                dateIso = "2026-11-11",
                category = "Transporte",
                type = EntryType.Expense,
            ),
        )

        val entries = repository.getAll()
        assertEquals(2, entries.size)
        assertEquals(15_000L, calculateBalanceCents(entries))
    }

    @Test
    fun updateChangesEveryField() {
        val repository = repository()
        repository.add(ExpenseEntry(amountCents = 1_234, dateIso = "2026-11-10", category = "Mercado", type = EntryType.Expense))
        val created = repository.getAll().single()

        repository.update(
            created.copy(
                amountCents = 9_990,
                dateIso = "2026-12-01",
                category = "Salário",
                type = EntryType.Income,
            ),
        )

        val updated = repository.getAll().single()
        assertEquals(created.id, updated.id)
        assertEquals(9_990L, updated.amountCents)
        assertEquals("2026-12-01", updated.dateIso)
        assertEquals("Salário", updated.category)
        assertEquals(EntryType.Income, updated.type)
    }

    @Test
    fun deleteRemovesOnlyTheChosenEntry() {
        val repository = repository()
        repository.add(ExpenseEntry(amountCents = 100, dateIso = "2026-11-10", category = "A", type = EntryType.Expense))
        repository.add(ExpenseEntry(amountCents = 200, dateIso = "2026-11-11", category = "B", type = EntryType.Expense))
        val first = repository.getAll().last()

        repository.delete(first.id)

        assertEquals(listOf("B"), repository.getAll().map { it.category })
    }
}
