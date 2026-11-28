package com.yaku.app.calendario

expect object NoteScheduler {
    fun schedule(note: CalendarNote)

    fun cancel(noteId: Long)

    fun rescheduleAll(notes: List<CalendarNote>)

    fun requestNotificationPermissionIfNeeded()
}
