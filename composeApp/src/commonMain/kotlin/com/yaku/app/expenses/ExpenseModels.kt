package com.yaku.app.expenses

enum class EntryType {
    Income,
    Expense,
}

data class ExpenseEntry(
    val id: Long = 0,
    val amountCents: Long,
    val dateIso: String,
    val category: String,
    val type: EntryType,
)

fun calculateBalanceCents(entries: List<ExpenseEntry>): Long =
    entries.sumOf { entry ->
        if (entry.type == EntryType.Income) entry.amountCents else -entry.amountCents
    }
