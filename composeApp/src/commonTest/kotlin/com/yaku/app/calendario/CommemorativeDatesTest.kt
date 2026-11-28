package com.yaku.app.calendario

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

class CommemorativeDatesTest {
    @Test
    fun nthWeekday_mothersDay2026() {
        val date = getNthWeekday(2026, 5, DayOfWeek.SUNDAY, 2)
        assertEquals(LocalDate(2026, 5, 10), date)
    }

    @Test
    fun lastWeekday_blackFriday2026() {
        val date = getLastWeekday(2026, 11, DayOfWeek.FRIDAY)
        assertEquals(LocalDate(2026, 11, 27), date)
    }

    @Test
    fun ashes_dayAfterCarnival() {
        val events = commemorativeEventsForYear(2026, carnivalDateIso = "2026-02-17")
        val ashes = events.first { it.name == "Quarta-feira de Cinzas" }
        assertEquals("2026-02-18", ashes.dateIso)
        assertEquals(CalendarEventType.Optional, ashes.type)
    }

    @Test
    fun fixedCommemoratives_present() {
        val events = commemorativeEventsForYear(2026)
        assertTrue(events.any { it.dateIso == "2026-03-08" && it.name.contains("Mulher") })
        assertTrue(events.any { it.dateIso == "2026-12-24" })
    }
}
