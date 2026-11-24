package com.everyday.app.expenses

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.everyday.app.data.EverydayDatabase
import kotlin.test.Test
import kotlin.test.assertEquals

class ExpenseRepositoryTest {
    @Test
    fun addAndBalanceReflectEntries() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        EverydayDatabase.Schema.create(driver)
        val repository = ExpenseRepository(EverydayDatabase(driver))

        repository.add(
            ExpenseEntry(
                amount = 200.0,
                dateIso = "2026-11-10",
                category = "Freela",
                type = EntryType.Income,
            ),
        )
        repository.add(
            ExpenseEntry(
                amount = 50.0,
                dateIso = "2026-11-11",
                category = "Transporte",
                type = EntryType.Expense,
            ),
        )

        val entries = repository.getAll()
        assertEquals(2, entries.size)
        assertEquals(150.0, calculateBalance(entries), absoluteTolerance = 0.001)
    }
}
