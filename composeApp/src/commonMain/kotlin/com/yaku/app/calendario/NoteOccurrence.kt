package com.yaku.app.calendario

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalTime::class)
fun nextNoteTriggerEpochMillis(
    note: CalendarNote,
    fromEpochMillis: Long = Clock.System.now().toEpochMilliseconds(),
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): Long? {
    val from = Instant.fromEpochMilliseconds(fromEpochMillis).toLocalDateTime(timeZone)
    val hour = note.triggerHour()
    val minute = note.triggerMinute()
    val anchor = LocalDate.parse(note.anchorDateIso)

    return when (note.recurrence) {
        NoteRecurrence.Once -> {
            val candidate = LocalDateTime(anchor, LocalTime(hour, minute))
            if (candidate <= from) null else candidate.toInstant(timeZone).toEpochMilliseconds()
        }
        NoteRecurrence.Weekly -> {
            var date = from.date
            var candidate = LocalDateTime(date, LocalTime(hour, minute))
            if (candidate <= from || date.dayOfWeek != anchor.dayOfWeek) {
                val daysAhead = (anchor.dayOfWeek.ordinal - date.dayOfWeek.ordinal + 7) % 7
                date = if (daysAhead == 0 && candidate <= from) {
                    date.plus(7, DateTimeUnit.DAY)
                } else if (daysAhead == 0) {
                    date
                } else {
                    date.plus(daysAhead, DateTimeUnit.DAY)
                }
                candidate = LocalDateTime(date, LocalTime(hour, minute))
                if (candidate <= from) {
                    date = date.plus(7, DateTimeUnit.DAY)
                    candidate = LocalDateTime(date, LocalTime(hour, minute))
                }
            }
            candidate.toInstant(timeZone).toEpochMilliseconds()
        }
        NoteRecurrence.Monthly -> {
            var year = from.year
            var month = from.month.number
            var day = clampDayOfMonth(year, month, anchor.day)
            var candidate = LocalDateTime(LocalDate(year, month, day), LocalTime(hour, minute))
            if (candidate <= from) {
                if (month == 12) {
                    year += 1
                    month = 1
                } else {
                    month += 1
                }
                day = clampDayOfMonth(year, month, anchor.day)
                candidate = LocalDateTime(LocalDate(year, month, day), LocalTime(hour, minute))
            }
            candidate.toInstant(timeZone).toEpochMilliseconds()
        }
        NoteRecurrence.Yearly -> {
            var year = from.year
            var day = clampDayOfMonth(year, anchor.month.number, anchor.day)
            var candidate = LocalDateTime(
                LocalDate(year, anchor.month.number, day),
                LocalTime(hour, minute),
            )
            if (candidate <= from) {
                year += 1
                day = clampDayOfMonth(year, anchor.month.number, anchor.day)
                candidate = LocalDateTime(
                    LocalDate(year, anchor.month.number, day),
                    LocalTime(hour, minute),
                )
            }
            candidate.toInstant(timeZone).toEpochMilliseconds()
        }
    }
}

fun notesOccurringOn(
    notes: List<CalendarNote>,
    date: LocalDate,
): List<CalendarNote> =
    notes.filter { note ->
        val anchor = LocalDate.parse(note.anchorDateIso)
        when (note.recurrence) {
            NoteRecurrence.Once -> anchor == date
            NoteRecurrence.Weekly -> anchor.dayOfWeek == date.dayOfWeek && !date.isBefore(anchor)
            NoteRecurrence.Monthly ->
                clampDayOfMonth(date.year, date.month.number, anchor.day) == date.day &&
                    !date.isBefore(LocalDate(anchor.year, anchor.month, 1))
            NoteRecurrence.Yearly ->
                date.month == anchor.month &&
                    clampDayOfMonth(date.year, anchor.month.number, anchor.day) == date.day &&
                    date.year >= anchor.year
        }
    }

private fun LocalDate.isBefore(other: LocalDate): Boolean = this < other

private fun clampDayOfMonth(year: Int, month: Int, desiredDay: Int): Int {
    val last = LocalDate(year, month, 1)
        .plus(1, DateTimeUnit.MONTH)
        .plus(-1, DateTimeUnit.DAY)
        .day
    return desiredDay.coerceAtMost(last)
}
