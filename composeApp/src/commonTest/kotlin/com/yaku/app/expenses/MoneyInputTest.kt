package com.yaku.app.expenses

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MoneyInputTest {
    @Test
    fun acceptsDecimalCommaAndDot() {
        assertEquals(1_250L, parseMoneyCents("12,50"))
        assertEquals(1_250L, parseMoneyCents("12.50"))
        assertEquals(1_200L, parseMoneyCents("12"))
        assertEquals(50L, parseMoneyCents(",5"))
    }

    @Test
    fun acceptsThousandsSeparator() {
        assertEquals(123_456L, parseMoneyCents("1.234,56"))
        assertEquals(123_400L, parseMoneyCents("1.234"))
        assertEquals(123_456_700L, parseMoneyCents("1.234.567"))
    }

    @Test
    fun ignoresCurrencySymbolAndSpaces() {
        assertEquals(4_590L, parseMoneyCents("R$ 45,90"))
    }

    @Test
    fun roundsHalfUpToCents() {
        assertEquals(1_012L, parseMoneyCents("10,123"))
        assertEquals(1_013L, parseMoneyCents("10,125"))
    }

    @Test
    fun rejectsInvalidOrNonPositiveValues() {
        assertNull(parseMoneyCents(""))
        assertNull(parseMoneyCents("abc"))
        assertNull(parseMoneyCents("0"))
        assertNull(parseMoneyCents("0,00"))
        assertNull(parseMoneyCents("-5"))
        assertNull(parseMoneyCents("12d"))
        assertNull(parseMoneyCents("1e5"))
        assertNull(parseMoneyCents("NaN"))
        assertNull(parseMoneyCents("1,2,3"))
        assertNull(parseMoneyCents("9999999999999"))
    }

    @Test
    fun formatCentsGroupsThousandsAndPadsFraction() {
        assertEquals("0,05", formatCents(5))
        assertEquals("12,50", formatCents(1_250))
        assertEquals("1.234,56", formatCents(123_456))
        assertEquals("1.234.567,00", formatCents(123_456_700))
        assertEquals("1234,56", formatCents(123_456, thousandsSeparator = false))
    }

    @Test
    fun formatBrlKeepsTheSignBeforeTheCurrency() {
        assertEquals("R$ 12,50", formatBrl(1_250))
        assertEquals("-R$ 10,50", formatBrl(-1_050))
        assertEquals("-R$ 0,05", formatBrl(-5))
    }
}
