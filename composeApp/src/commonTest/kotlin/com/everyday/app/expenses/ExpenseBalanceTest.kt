package com.everyday.app.expenses

import kotlin.test.Test
import kotlin.test.assertEquals

class ExpenseBalanceTest {
    @Test
    fun balanceIsIncomeMinusExpense() {
        val entries = listOf(
            ExpenseEntry(1, 100.0, "2026-11-01", "Salário", EntryType.Income),
            ExpenseEntry(2, 40.0, "2026-11-02", "Mercado", EntryType.Expense),
            ExpenseEntry(3, 10.0, "2026-11-03", "Café", EntryType.Expense),
        )
        assertEquals(50.0, calculateBalance(entries), absoluteTolerance = 0.001)
    }
}
