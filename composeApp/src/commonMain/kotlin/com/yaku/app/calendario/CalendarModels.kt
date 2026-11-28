package com.yaku.app.calendario

enum class CalendarEventType(val storage: String) {
    National("national"),
    Optional("optional"),
    Commemorative("commemorative"),
    Note("note"),
    ;

    companion object {
        fun fromStorage(value: String): CalendarEventType =
            entries.firstOrNull { it.storage == value } ?: Commemorative
    }
}

enum class NoteRecurrence(val storage: String, val label: String) {
    Once("once", "Única"),
    Weekly("weekly", "Semanal"),
    Monthly("monthly", "Mensal"),
    Yearly("yearly", "Anual"),
    ;

    companion object {
        fun fromStorage(value: String): NoteRecurrence =
            entries.firstOrNull { it.storage == value } ?: Once
    }
}

data class CalendarDayEvent(
    val dateIso: String,
    val name: String,
    val type: CalendarEventType,
    val noteId: Long? = null,
)

data class CalendarNote(
    val id: Long = 0L,
    val title: String,
    val anchorDateIso: String,
    val recurrence: NoteRecurrence,
    val allDay: Boolean,
    val hour: Int,
    val minute: Int,
    val notify: Boolean,
) {
    fun triggerHour(): Int = if (allDay) AllDayNotifyHour else hour.coerceIn(0, 23)

    fun triggerMinute(): Int = if (allDay) AllDayNotifyMinute else minute.coerceIn(0, 59)
}

const val AllDayNotifyHour = 9
const val AllDayNotifyMinute = 0
