package com.yaku.app.relogio

import kotlin.test.Test
import kotlin.test.assertEquals

class TimerFormatTest {
    @Test
    fun underOneHour_usesMmSsMmm() {
        assertEquals("00:00.000", formatDuration(0))
        assertEquals("01:05.001", formatDuration(65_001))
        assertEquals("59:59.999", formatDuration(3_599_999))
    }

    @Test
    fun oneHourOrMore_usesHhMmSsMmm() {
        assertEquals("01:00:00.000", formatDuration(3_600_000))
        assertEquals("01:02:03.456", formatDuration(3_723_456))
    }

    @Test
    fun negative_clampedToZero() {
        assertEquals("00:00.000", formatDuration(-10))
    }
}
