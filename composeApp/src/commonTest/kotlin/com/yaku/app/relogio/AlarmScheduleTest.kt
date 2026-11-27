package com.yaku.app.relogio

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.ExperimentalTime
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

@OptIn(ExperimentalTime::class)
class AlarmScheduleTest {
    private val zone = TimeZone.of("America/Sao_Paulo")

    private fun epoch(date: LocalDate, hour: Int, minute: Int): Long =
        LocalDateTime(date, LocalTime(hour, minute)).toInstant(zone).toEpochMilliseconds()

    @Test
    fun once_sameDayWhenLater() {
        val monday = LocalDate(2024, 6, 3)
        val from = epoch(monday, 10, 0)
        val next = nextAlarmTriggerEpochMillis(
            hour = 11,
            minute = 30,
            repeatMode = AlarmRepeatMode.Once,
            fromEpochMillis = from,
            timeZone = zone,
        )
        assertEquals(epoch(monday, 11, 30), next)
    }

    @Test
    fun once_rollsToNextDayWhenPast() {
        val monday = LocalDate(2024, 6, 3)
        val from = epoch(monday, 10, 0)
        val next = nextAlarmTriggerEpochMillis(
            hour = 9,
            minute = 0,
            repeatMode = AlarmRepeatMode.Once,
            fromEpochMillis = from,
            timeZone = zone,
        )
        assertEquals(epoch(LocalDate(2024, 6, 4), 9, 0), next)
    }

    @Test
    fun weekdays_skipsWeekend() {
        val friday = LocalDate(2024, 6, 7)
        val from = epoch(friday, 10, 0)
        val next = nextAlarmTriggerEpochMillis(
            hour = 9,
            minute = 0,
            repeatMode = AlarmRepeatMode.Weekdays,
            fromEpochMillis = from,
            timeZone = zone,
        )
        assertEquals(epoch(LocalDate(2024, 6, 10), 9, 0), next)
    }
}
