package com.yaku.app.calendario

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

data class CalendarCell(
    val date: LocalDate?,
    val inMonth: Boolean,
)

fun monthCells(year: Int, month: Int): List<CalendarCell> {
    val first = LocalDate(year, month, 1)
    // kotlinx.datetime DayOfWeek: MONDAY=0 ... SUNDAY=6. Grade começa no domingo.
    val sundayBasedLeading = (first.dayOfWeek.ordinal + 1) % 7
    val daysInMonth = first.plus(1, DateTimeUnit.MONTH).plus(-1, DateTimeUnit.DAY).day
    val cells = mutableListOf<CalendarCell>()
    repeat(sundayBasedLeading) {
        cells += CalendarCell(date = null, inMonth = false)
    }
    for (day in 1..daysInMonth) {
        cells += CalendarCell(date = LocalDate(year, month, day), inMonth = true)
    }
    while (cells.size % 7 != 0) {
        cells += CalendarCell(date = null, inMonth = false)
    }
    return cells
}

fun weekdayLabelsPt(): List<String> =
    listOf("D", "S", "T", "Q", "Q", "S", "S")

fun monthTitlePt(year: Int, month: Int): String {
    val name = when (month) {
        1 -> "Janeiro"
        2 -> "Fevereiro"
        3 -> "Março"
        4 -> "Abril"
        5 -> "Maio"
        6 -> "Junho"
        7 -> "Julho"
        8 -> "Agosto"
        9 -> "Setembro"
        10 -> "Outubro"
        11 -> "Novembro"
        12 -> "Dezembro"
        else -> month.toString()
    }
    return "$name $year"
}

fun eventColorTypePriority(types: Set<CalendarEventType>): CalendarEventType? =
    when {
        CalendarEventType.National in types -> CalendarEventType.National
        CalendarEventType.Optional in types -> CalendarEventType.Optional
        CalendarEventType.Note in types -> CalendarEventType.Note
        CalendarEventType.Commemorative in types -> CalendarEventType.Commemorative
        else -> null
    }
