package com.yaku.app.datas

data class IsoDate(val year: Int, val month: Int, val day: Int)

fun parseIsoDate(text: String): IsoDate? {
    val parts = text.trim().split("-")
    if (parts.size != 3) return null
    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val day = parts[2].toIntOrNull() ?: return null
    if (month !in 1..12 || day !in 1..31) return null
    if (day > daysInMonth(year, month)) return null
    return IsoDate(year, month, day)
}

fun formatIsoDate(date: IsoDate): String =
    "${date.year.toString().padStart(4, '0')}-" +
        "${date.month.toString().padStart(2, '0')}-" +
        date.day.toString().padStart(2, '0')

fun daysBetween(a: IsoDate, b: IsoDate): Long =
    daysFromCivil(b.year, b.month, b.day) - daysFromCivil(a.year, a.month, a.day)

fun addDays(date: IsoDate, days: Long): IsoDate {
    val civil = civilFromDays(daysFromCivil(date.year, date.month, date.day) + days)
    return IsoDate(civil.first, civil.second, civil.third)
}

/** Days since 1970-01-01 (Howard Hinnant). */
private fun daysFromCivil(year: Int, month: Int, day: Int): Long {
    var y = year.toLong()
    val m = month.toLong()
    val d = day.toLong()
    y -= if (m <= 2) 1 else 0
    val era = floorDiv(y, 400)
    val yoe = y - era * 400
    val doy = (153 * (m + (if (m > 2) -3 else 9)) + 2) / 5 + d - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146_097 + doe - 719_468
}

private fun civilFromDays(zIn: Long): Triple<Int, Int, Int> {
    val z = zIn + 719_468
    val era = floorDiv(z, 146_097)
    val doe = z - era * 146_097
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146_096) / 365
    val y = yoe + era * 400
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val d = doy - (153 * mp + 2) / 5 + 1
    val m = mp + (if (mp < 10) 3 else -9)
    val year = y + (if (m <= 2) 1 else 0)
    return Triple(year.toInt(), m.toInt(), d.toInt())
}

private fun daysInMonth(year: Int, month: Int): Int =
    when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 0
    }

private fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

private fun floorDiv(a: Long, b: Long): Long {
    var q = a / b
    val r = a % b
    if ((r != 0L) && ((r < 0) != (b < 0))) q -= 1
    return q
}
