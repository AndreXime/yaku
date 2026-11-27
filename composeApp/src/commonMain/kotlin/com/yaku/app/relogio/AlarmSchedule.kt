package com.yaku.app.relogio

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalTime::class)
fun nextAlarmTriggerEpochMillis(
    hour: Int,
    minute: Int,
    repeatMode: AlarmRepeatMode,
    fromEpochMillis: Long = Clock.System.now().toEpochMilliseconds(),
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): Long {
    val from = Instant.fromEpochMilliseconds(fromEpochMillis)
        .toLocalDateTime(timeZone)
    var date = from.date
    var candidate = LocalDateTime(date, LocalTime(hour, minute))
    if (candidate <= from) {
        date = date.plus(1, DateTimeUnit.DAY)
        candidate = LocalDateTime(date, LocalTime(hour, minute))
    }
    if (repeatMode == AlarmRepeatMode.Weekdays) {
        while (
            candidate.dayOfWeek == DayOfWeek.SATURDAY ||
            candidate.dayOfWeek == DayOfWeek.SUNDAY
        ) {
            date = date.plus(1, DateTimeUnit.DAY)
            candidate = LocalDateTime(date, LocalTime(hour, minute))
        }
    }
    return candidate.toInstant(timeZone).toEpochMilliseconds()
}
