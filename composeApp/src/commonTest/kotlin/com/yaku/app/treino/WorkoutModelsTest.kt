package com.yaku.app.treino

import kotlin.test.Test
import kotlin.test.assertEquals

class WorkoutModelsTest {
    @Test
    fun parseLoadKgAcceptsDecimalComma() {
        assertEquals(12.5, parseLoadKg("12,5"))
        assertEquals(20.0, parseLoadKg(" 20 "))
    }

    @Test
    fun parseLoadKgFallsBackToZeroForInvalidOrNegative() {
        assertEquals(0.0, parseLoadKg(""))
        assertEquals(0.0, parseLoadKg("abc"))
        assertEquals(0.0, parseLoadKg("-5"))
        assertEquals(0.0, parseLoadKg("Infinity"))
    }

    @Test
    fun formatLoadKgShowsWholeAndDecimalValues() {
        assertEquals("sem carga", formatLoadKg(0.0))
        assertEquals("12kg", formatLoadKg(12.0))
        assertEquals("12.5kg", formatLoadKg(12.5))
    }

    @Test
    fun formatRestCountdownShowsMinutesAndSeconds() {
        assertEquals("1:30", formatRestCountdown(90))
        assertEquals("0:05", formatRestCountdown(5))
        assertEquals("0:00", formatRestCountdown(-3))
    }

    @Test
    fun parseRepsInputAcceptsOnlyWholeNumbers() {
        assertEquals(12, parseRepsInput(" 12 "))
        assertEquals(null, parseRepsInput(""))
        assertEquals(null, parseRepsInput("1,5"))
        assertEquals(null, parseRepsInput("1000"))
    }

    @Test
    fun formatSetsRepsUsesTimesSign() {
        assertEquals("3x10", formatSetsReps(3, 10))
    }
}
