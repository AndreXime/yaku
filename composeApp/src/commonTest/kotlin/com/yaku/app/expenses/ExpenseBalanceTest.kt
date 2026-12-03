package com.yaku.app.expenses

import kotlin.test.Test
import kotlin.test.assertEquals

class ExpenseBalanceTest {
    @Test
    fun balanceIsIncomeMinusExpense() {
        val entries = listOf(
            ExpenseEntry(1, 10_000, "2026-11-01", "Salário", EntryType.Income),
            ExpenseEntry(2, 4_000, "2026-11-02", "Mercado", EntryType.Expense),
            ExpenseEntry(3, 1_000, "2026-11-03", "Café", EntryType.Expense),
        )
        assertEquals(5_000L, calculateBalanceCents(entries))
    }

    @Test
    fun centsAvoidFloatingPointDrift() {
        val entries = List(10) { ExpenseEntry(it.toLong(), 10, "2026-11-01", "Bala", EntryType.Income) }
        assertEquals(100L, calculateBalanceCents(entries))
    }
}
