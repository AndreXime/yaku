package com.yaku.app.calendario

import com.yaku.app.data.CalendarNote as CalendarNoteEntity
import com.yaku.app.data.YakuDatabase

class NoteRepository(private val db: YakuDatabase) {
    fun list(): List<CalendarNote> =
        db.yakuQueries.selectAllCalendarNotes().executeAsList().map { it.toModel() }

    fun listNotifying(): List<CalendarNote> =
        db.yakuQueries.selectNotifyingCalendarNotes().executeAsList().map { it.toModel() }

    fun get(id: Long): CalendarNote? =
        db.yakuQueries.selectCalendarNoteById(id).executeAsOneOrNull()?.toModel()

    fun insert(note: CalendarNote): Long {
        db.yakuQueries.insertCalendarNote(
            title = note.title.trim().ifBlank { "Anotação" },
            anchor_date = note.anchorDateIso,
            recurrence = note.recurrence.storage,
            all_day = if (note.allDay) 1L else 0L,
            hour = note.triggerHour().toLong(),
            minute = note.triggerMinute().toLong(),
            notify = if (note.notify) 1L else 0L,
        )
        return db.yakuQueries.selectAllCalendarNotes().executeAsList().maxOf { it.id }
    }

    fun update(note: CalendarNote) {
        db.yakuQueries.updateCalendarNote(
            title = note.title.trim().ifBlank { "Anotação" },
            anchor_date = note.anchorDateIso,
            recurrence = note.recurrence.storage,
            all_day = if (note.allDay) 1L else 0L,
            hour = note.triggerHour().toLong(),
            minute = note.triggerMinute().toLong(),
            notify = if (note.notify) 1L else 0L,
            id = note.id,
        )
    }

    fun delete(id: Long) {
        db.yakuQueries.deleteCalendarNote(id)
    }
}

private fun CalendarNoteEntity.toModel(): CalendarNote =
    CalendarNote(
        id = id,
        title = title,
        anchorDateIso = anchor_date,
        recurrence = NoteRecurrence.fromStorage(recurrence),
        allDay = all_day != 0L,
        hour = hour.toInt(),
        minute = minute.toInt(),
        notify = notify != 0L,
    )
