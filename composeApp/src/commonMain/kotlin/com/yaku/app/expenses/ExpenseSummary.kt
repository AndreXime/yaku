package com.yaku.app.expenses

data class CategoryTotal(
    val category: String,
    val cents: Long,
)

fun monthOf(dateIso: String): String = dateIso.take(7)

fun availableMonths(entries: List<ExpenseEntry>): List<String> =
    entries.map { monthOf(it.dateIso) }.distinct().sortedDescending()

fun filterByMonth(entries: List<ExpenseEntry>, month: String?): List<ExpenseEntry> =
    if (month == null) entries else entries.filter { monthOf(it.dateIso) == month }

fun totalsByCategory(entries: List<ExpenseEntry>, type: EntryType): List<CategoryTotal> =
    entries
        .filter { it.type == type }
        .groupBy { it.category.trim().lowercase() }
        .map { (_, group) ->
            CategoryTotal(
                category = group.first().category.trim(),
                cents = group.sumOf { it.amountCents },
            )
        }
        .sortedWith(compareByDescending<CategoryTotal> { it.cents }.thenBy { it.category.lowercase() })

fun formatMonthBr(month: String): String =
    month.split("-").reversed().joinToString("/")
