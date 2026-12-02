package com.yaku.app.platform

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.TimeZone

class DateBrTest {
    private val saoPaulo = TimeZone.of("America/Sao_Paulo")

    @Test
    fun localIsoDateUsesTheGivenZone() {
        // 2026-12-03T00:30:00Z ainda é 02/12 às 21:30 em São Paulo
        val epochMillis = 1_796_257_800_000L
        assertEquals("2026-12-03", localIsoDate(epochMillis, TimeZone.UTC))
        assertEquals("2026-12-02", localIsoDate(epochMillis, saoPaulo))
    }

    @Test
    fun formatLocalDateBrUsesDayMonthYear() {
        assertEquals("02/12/2026", formatLocalDateBr(1_796_257_800_000L, saoPaulo))
    }

    @Test
    fun parseDateBrToIsoAcceptsBrazilianAndIsoFormats() {
        assertEquals("2026-12-02", parseDateBrToIso("02/12/2026"))
        assertEquals("2026-12-02", parseDateBrToIso(" 2/12/2026 "))
        assertEquals("2026-12-02", parseDateBrToIso("2026-12-02"))
    }

    @Test
    fun parseDateBrToIsoRejectsInvalidDates() {
        assertNull(parseDateBrToIso(""))
        assertNull(parseDateBrToIso("abc"))
        assertNull(parseDateBrToIso("31/02/2026"))
        assertNull(parseDateBrToIso("00/12/2026"))
        assertNull(parseDateBrToIso("02/13/2026"))
        assertNull(parseDateBrToIso("2026-13-40"))
    }

    @Test
    fun isIsoDateChecksCalendarValidity() {
        assertTrue(isIsoDate("2028-02-29"))
        assertFalse(isIsoDate("2027-02-29"))
        assertFalse(isIsoDate("hoje"))
    }
}
