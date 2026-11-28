package com.yaku.app.calendario

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

@OptIn(ExperimentalTime::class)
class NoteOccurrenceTest {
    private val zone = TimeZone.of("America/Sao_Paulo")

    private fun epoch(date: LocalDate, hour: Int, minute: Int): Long =
        LocalDateTime(date, LocalTime(hour, minute)).toInstant(zone).toEpochMilliseconds()

    @Test
    fun once_pastReturnsNull() {
        val note = CalendarNote(
            title = "Exame",
            anchorDateIso = "2026-01-10",
            recurrence = NoteRecurrence.Once,
            allDay = true,
            hour = 9,
            minute = 0,
            notify = true,
        )
        val from = epoch(LocalDate(2026, 1, 10), 10, 0)
        assertNull(nextNoteTriggerEpochMillis(note, from, zone))
    }

    @Test
    fun once_futureSameDay() {
        val note = CalendarNote(
            title = "Exame",
            anchorDateIso = "2026-01-10",
            recurrence = NoteRecurrence.Once,
            allDay = false,
            hour = 14,
            minute = 30,
            notify = true,
        )
        val from = epoch(LocalDate(2026, 1, 10), 10, 0)
        assertEquals(epoch(LocalDate(2026, 1, 10), 14, 30), nextNoteTriggerEpochMillis(note, from, zone))
    }

    @Test
    fun yearly_rollsNextYear() {
        val note = CalendarNote(
            title = "Aniversário",
            anchorDateIso = "2020-03-15",
            recurrence = NoteRecurrence.Yearly,
            allDay = true,
            hour = 9,
            minute = 0,
            notify = true,
        )
        val from = epoch(LocalDate(2026, 3, 15), 10, 0)
        assertEquals(epoch(LocalDate(2027, 3, 15), 9, 0), nextNoteTriggerEpochMillis(note, from, zone))
    }

    @Test
    fun notesOccurringOn_weekly() {
        val monday = LocalDate(2026, 1, 5)
        val note = CalendarNote(
            title = "Standup",
            anchorDateIso = "2026-01-05",
            recurrence = NoteRecurrence.Weekly,
            allDay = true,
            hour = 9,
            minute = 0,
            notify = true,
        )
        assertTrue(notesOccurringOn(listOf(note), monday).isNotEmpty())
        assertTrue(notesOccurringOn(listOf(note), LocalDate(2026, 1, 12)).isNotEmpty())
        assertTrue(notesOccurringOn(listOf(note), LocalDate(2026, 1, 6)).isEmpty())
    }
}
