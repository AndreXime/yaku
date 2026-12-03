package com.yaku.app.checklist

import com.yaku.app.data.ChecklistItem as ChecklistItemEntity
import com.yaku.app.data.YakuDatabase

class ChecklistRepository(private val db: YakuDatabase) {
    fun getAll(): List<ChecklistItem> =
        db.yakuQueries.selectAllChecklist().executeAsList().map { it.toModel() }

    fun add(body: String) {
        val trimmed = body.trim()
        require(trimmed.isNotEmpty()) { "body must not be blank" }
        db.yakuQueries.insertChecklist(body = trimmed)
    }

    fun setDone(id: Long, done: Boolean) {
        db.yakuQueries.setChecklistDone(done = if (done) 1 else 0, id = id)
    }

    fun rename(id: Long, body: String) {
        val trimmed = body.trim()
        require(trimmed.isNotEmpty()) { "body must not be blank" }
        db.yakuQueries.updateChecklistBody(body = trimmed, id = id)
    }

    fun delete(id: Long) {
        db.yakuQueries.deleteChecklist(id)
    }

    fun clearDone() {
        db.yakuQueries.deleteDoneChecklist()
    }
}

private fun ChecklistItemEntity.toModel(): ChecklistItem =
    ChecklistItem(
        id = id,
        body = body,
        done = done != 0L,
    )
