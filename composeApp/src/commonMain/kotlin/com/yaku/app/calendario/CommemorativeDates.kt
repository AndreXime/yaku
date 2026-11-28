package com.yaku.app.calendario

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.number
import kotlinx.datetime.plus

fun getNthWeekday(year: Int, month: Int, weekday: DayOfWeek, n: Int): LocalDate {
    require(n >= 1)
    val first = LocalDate(year, month, 1)
    val offset = (weekday.ordinal - first.dayOfWeek.ordinal + 7) % 7
    return first.plus(offset + (n - 1) * 7, DateTimeUnit.DAY)
}

fun getLastWeekday(year: Int, month: Int, weekday: DayOfWeek): LocalDate {
    val lastDay = LocalDate(year, month, 1)
        .plus(1, DateTimeUnit.MONTH)
        .plus(-1, DateTimeUnit.DAY)
    val offset = (lastDay.dayOfWeek.ordinal - weekday.ordinal + 7) % 7
    return lastDay.plus(-offset, DateTimeUnit.DAY)
}

fun formatLocalDate(date: LocalDate): String =
    "${date.year.toString().padStart(4, '0')}-" +
        "${date.month.number.toString().padStart(2, '0')}-" +
        date.day.toString().padStart(2, '0')

fun commemorativeEventsForYear(
    year: Int,
    carnivalDateIso: String? = null,
): List<CalendarDayEvent> {
    val events = mutableListOf<CalendarDayEvent>()
    if (carnivalDateIso != null) {
        val carnival = LocalDate.parse(carnivalDateIso)
        val ashes = carnival.plus(1, DateTimeUnit.DAY)
        events += CalendarDayEvent(
            dateIso = formatLocalDate(ashes),
            name = "Quarta-feira de Cinzas",
            type = CalendarEventType.Optional,
        )
    }
    events += CalendarDayEvent(
        dateIso = formatLocalDate(getNthWeekday(year, Month.MAY.number, DayOfWeek.SUNDAY, 2)),
        name = "Dia das Mães",
        type = CalendarEventType.Commemorative,
    )
    events += CalendarDayEvent(
        dateIso = formatLocalDate(getNthWeekday(year, Month.AUGUST.number, DayOfWeek.SUNDAY, 2)),
        name = "Dia dos Pais",
        type = CalendarEventType.Commemorative,
    )
    events += CalendarDayEvent(
        dateIso = formatLocalDate(getLastWeekday(year, Month.NOVEMBER.number, DayOfWeek.FRIDAY)),
        name = "Black Friday",
        type = CalendarEventType.Commemorative,
    )
    fixedCommemoratives.forEach { (month, day, name) ->
        events += CalendarDayEvent(
            dateIso = formatLocalDate(LocalDate(year, month, day)),
            name = name,
            type = CalendarEventType.Commemorative,
        )
    }
    return events
}

private val fixedCommemoratives = listOf(
    Triple(3, 8, "Dia Internacional da Mulher"),
    Triple(6, 12, "Dia dos Namorados"),
    Triple(10, 15, "Dia do Professor"),
    Triple(10, 31, "Halloween"),
    Triple(12, 24, "Véspera de Natal"),
    Triple(12, 31, "Véspera de Ano Novo"),
)
