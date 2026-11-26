package com.yaku.app.platform

fun formatUtcDateTime(epochMillis: Long): String {
    val totalSeconds = epochMillis / 1000
    val days = floorDiv(totalSeconds, 86_400L)
    val sod = floorMod(totalSeconds, 86_400L).toInt()
    val (year, month, day) = civilFromDays(days)
    val hour = sod / 3600
    val minute = (sod % 3600) / 60
    val second = sod % 60
    return "${pad(year, 4)}-${pad(month, 2)}-${pad(day, 2)}T" +
        "${pad(hour, 2)}:${pad(minute, 2)}:${pad(second, 2)}Z"
}

fun todayIsoDateUtc(nowMillis: Long = epochNowMillis()): String =
    formatUtcDateTime(nowMillis).take(10)

private fun pad(value: Int, width: Int): String = value.toString().padStart(width, '0')

private fun floorDiv(a: Long, b: Long): Long {
    var q = a / b
    val r = a % b
    if ((r != 0L) && ((r < 0) != (b < 0))) q -= 1
    return q
}

private fun floorMod(a: Long, b: Long): Long = a - floorDiv(a, b) * b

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
