package com.yaku.app.notas

import com.yaku.app.data.QuickNote as QuickNoteEntity
import com.yaku.app.data.YakuDatabase

class QuickNoteRepository(private val db: YakuDatabase) {
    fun list(): List<QuickNote> =
        db.yakuQueries.selectAllQuickNotes().executeAsList().map { it.toModel() }

    fun save(note: QuickNote, nowMillis: Long): Long {
        val title = note.title.trim()
        if (note.id == 0L) {
            db.yakuQueries.insertQuickNote(title = title, body = note.body, updated_at = nowMillis)
            return db.yakuQueries.selectLastInsertRowId().executeAsOne()
        } else {
            db.yakuQueries.updateQuickNote(
                title = title,
                body = note.body,
                updated_at = nowMillis,
                id = note.id,
            )
            return note.id
        }
    }

    fun delete(id: Long) {
        db.yakuQueries.deleteQuickNote(id)
    }
}

private fun QuickNoteEntity.toModel(): QuickNote =
    QuickNote(
        id = id,
        title = title,
        body = body,
        updatedAtEpochMillis = updated_at,
    )
