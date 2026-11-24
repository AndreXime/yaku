package com.everyday.app.expenses

import com.everyday.app.data.EverydayDatabase
import com.everyday.app.data.ExpenseEntry as ExpenseEntryEntity

class ExpenseRepository(private val db: EverydayDatabase) {
    fun getAll(): List<ExpenseEntry> =
        db.everydayQueries.selectAllExpenses().executeAsList().map { it.toModel() }

    fun add(entry: ExpenseEntry) {
        db.everydayQueries.insertExpense(
            amount = entry.amount,
            entry_date = entry.dateIso,
            category = entry.category,
            entry_type = entry.type.name,
        )
    }

    fun delete(id: Long) {
        db.everydayQueries.deleteExpense(id)
    }
}

private fun ExpenseEntryEntity.toModel(): ExpenseEntry =
    ExpenseEntry(
        id = id,
        amount = amount,
        dateIso = entry_date,
        category = category,
        type = EntryType.valueOf(entry_type),
    )
