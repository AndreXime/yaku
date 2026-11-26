package com.yaku.app.datas

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class DatasMathTest {
    @Test
    fun parseAndFormat_roundTrip() {
        val date = assertNotNull(parseIsoDate("2026-11-25"))
        assertEquals(2026, date.year)
        assertEquals(11, date.month)
        assertEquals(25, date.day)
        assertEquals("2026-11-25", formatIsoDate(date))
        assertNull(parseIsoDate("2026-02-30"))
        assertNull(parseIsoDate("25/11/2026"))
    }

    @Test
    fun daysBetween_and_addDays() {
        val a = assertNotNull(parseIsoDate("2026-01-01"))
        val b = assertNotNull(parseIsoDate("2026-01-11"))
        assertEquals(10, daysBetween(a, b))
        assertEquals(-10, daysBetween(b, a))
        assertEquals("2026-01-11", formatIsoDate(addDays(a, 10)))
        assertEquals("2025-12-22", formatIsoDate(addDays(a, -10)))
    }

    @Test
    fun leapDay() {
        val leap = assertNotNull(parseIsoDate("2024-02-29"))
        assertEquals("2024-03-01", formatIsoDate(addDays(leap, 1)))
        assertNull(parseIsoDate("2025-02-29"))
    }
}
