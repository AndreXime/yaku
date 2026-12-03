package com.yaku.app.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlin.test.Test
import kotlin.test.assertEquals

class DriverFactoryMigrationTest {
    private fun legacyDriver(): SqlDriver {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        driver.execute(
            null,
            """
            CREATE TABLE catalogItem (
              id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
              title TEXT NOT NULL,
              media_type TEXT NOT NULL,
              status TEXT NOT NULL,
              rating INTEGER
            )
            """.trimIndent(),
            0,
        )
        return driver
    }

    @Test
    fun convertsLegacyExpenseAmountToCents() {
        val driver = legacyDriver()
        driver.execute(
            null,
            """
            CREATE TABLE expenseEntry (
              id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
              amount REAL NOT NULL,
              entry_date TEXT NOT NULL,
              category TEXT NOT NULL,
              entry_type TEXT NOT NULL
            )
            """.trimIndent(),
            0,
        )
        driver.execute(
            null,
            """
            INSERT INTO expenseEntry(amount, entry_date, category, entry_type)
            VALUES (12.34, '2026-11-01', 'Mercado', 'Expense'),
                   (19.99, '2026-11-02', 'Lanche', 'Expense'),
                   (1500.0, '2026-11-03', 'Salário', 'Income')
            """.trimIndent(),
            0,
        )

        migrateOrCreate(driver)
        migrateOrCreate(driver)

        val database = YakuDatabase(driver)
        val rows = database.yakuQueries.selectAllExpenses().executeAsList()
        assertEquals(listOf(150_000L, 1_999L, 1_234L), rows.map { it.amount_cents })
        assertEquals(listOf("Salário", "Lanche", "Mercado"), rows.map { it.category })

        database.yakuQueries.insertExpense(
            amount_cents = 500L,
            entry_date = "2026-11-04",
            category = "Café",
            entry_type = "Expense",
        )
        assertEquals(4, database.yakuQueries.selectAllExpenses().executeAsList().size)
    }

    @Test
    fun resumesWhenRenameWasInterrupted() {
        val driver = legacyDriver()
        driver.execute(
            null,
            """
            CREATE TABLE expenseEntry_new (
              id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
              amount_cents INTEGER NOT NULL,
              entry_date TEXT NOT NULL,
              category TEXT NOT NULL,
              entry_type TEXT NOT NULL
            )
            """.trimIndent(),
            0,
        )
        driver.execute(
            null,
            "INSERT INTO expenseEntry_new(amount_cents, entry_date, category, entry_type) " +
                "VALUES (2500, '2026-11-01', 'Mercado', 'Expense')",
            0,
        )

        migrateOrCreate(driver)

        val rows = YakuDatabase(driver).yakuQueries.selectAllExpenses().executeAsList()
        assertEquals(listOf(2_500L), rows.map { it.amount_cents })
    }
}
