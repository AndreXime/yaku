package com.yaku.app.platform

import kotlin.test.Test
import kotlin.test.assertTrue

class EpochClockTest {
    @Test
    fun clockReturnsATimeAfter2025AndNeverGoesBackwardsBetweenCalls() {
        val first = epochNowMillis()
        val second = epochNowMillis()

        assertTrue(first > 1_735_689_600_000L)
        assertTrue(second >= first)
    }
}
