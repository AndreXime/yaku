package com.yaku.app.expenses

import com.yaku.app.data.YakuDatabase
import com.yaku.app.data.ExpenseEntry as ExpenseEntryEntity

class ExpenseRepository(private val db: YakuDatabase) {
    fun getAll(): List<ExpenseEntry> =
        db.yakuQueries.selectAllExpenses().executeAsList().map { it.toModel() }

    fun add(entry: ExpenseEntry) {
        db.yakuQueries.insertExpense(
            amount_cents = entry.amountCents,
            entry_date = entry.dateIso,
            category = entry.category,
            entry_type = entry.type.name,
        )
    }

    fun update(entry: ExpenseEntry) {
        db.yakuQueries.updateExpense(
            amount_cents = entry.amountCents,
            entry_date = entry.dateIso,
            category = entry.category,
            entry_type = entry.type.name,
            id = entry.id,
        )
    }

    fun delete(id: Long) {
        db.yakuQueries.deleteExpense(id)
    }
}

private fun ExpenseEntryEntity.toModel(): ExpenseEntry =
    ExpenseEntry(
        id = id,
        amountCents = amount_cents,
        dateIso = entry_date,
        category = category,
        type = EntryType.valueOf(entry_type),
    )
