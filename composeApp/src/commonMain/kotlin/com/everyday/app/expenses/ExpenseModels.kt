package com.everyday.app.expenses

enum class EntryType {
    Income,
    Expense,
}

data class ExpenseEntry(
    val id: Long = 0,
    val amount: Double,
    val dateIso: String,
    val category: String,
    val type: EntryType,
)

fun calculateBalance(entries: List<ExpenseEntry>): Double =
    entries.sumOf { entry ->
        if (entry.type == EntryType.Income) entry.amount else -entry.amount
    }
