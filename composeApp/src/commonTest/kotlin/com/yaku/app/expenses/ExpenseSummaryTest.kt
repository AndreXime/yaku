package com.yaku.app.expenses

import kotlin.test.Test
import kotlin.test.assertEquals

class ExpenseSummaryTest {
    private val entries = listOf(
        ExpenseEntry(1, 10_000, "2026-11-05", "Salário", EntryType.Income),
        ExpenseEntry(2, 4_000, "2026-11-10", "Mercado", EntryType.Expense),
        ExpenseEntry(3, 2_500, "2026-12-01", "mercado ", EntryType.Expense),
        ExpenseEntry(4, 900, "2026-12-02", "Café", EntryType.Expense),
        ExpenseEntry(5, 500, "2026-12-03", "Café", EntryType.Expense),
    )

    @Test
    fun availableMonthsAreUniqueAndNewestFirst() {
        assertEquals(listOf("2026-12", "2026-11"), availableMonths(entries))
    }

    @Test
    fun filterByMonthKeepsOnlyThatMonth() {
        assertEquals(listOf(3L, 4L, 5L), filterByMonth(entries, "2026-12").map { it.id })
        assertEquals(entries, filterByMonth(entries, null))
    }

    @Test
    fun totalsByCategoryMergeCaseAndSpacingAndSortByValue() {
        val totals = totalsByCategory(entries, EntryType.Expense)
        assertEquals(listOf("Mercado", "Café"), totals.map { it.category })
        assertEquals(listOf(6_500L, 1_400L), totals.map { it.cents })
    }

    @Test
    fun totalsByCategoryIgnoreTheOtherType() {
        assertEquals(listOf(CategoryTotal("Salário", 10_000)), totalsByCategory(entries, EntryType.Income))
    }

    @Test
    fun formatMonthBrUsesMonthSlashYear() {
        assertEquals("12/2026", formatMonthBr("2026-12"))
    }
}
