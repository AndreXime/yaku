package com.yaku.app.platform

import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalTime::class)
fun localIsoDate(
    epochMillis: Long = epochNowMillis(),
    zone: TimeZone = TimeZone.currentSystemDefault(),
): String = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(zone).date.toString()

fun formatIsoDateBr(isoDate: String): String =
    isoDate.split("-").reversed().joinToString("/")

fun formatLocalDateBr(
    epochMillis: Long,
    zone: TimeZone = TimeZone.currentSystemDefault(),
): String = formatIsoDateBr(localIsoDate(epochMillis, zone))

fun isIsoDate(text: String): Boolean =
    runCatching { LocalDate.parse(text) }.isSuccess

private val brDatePattern = Regex("""^(\d{1,2})/(\d{1,2})/(\d{4})$""")

fun parseDateBrToIso(text: String): String? {
    val input = text.trim()
    val match = brDatePattern.matchEntire(input)
        ?: return input.takeIf { it.length == 10 && isIsoDate(it) }
    val (day, month, year) = match.destructured
    return runCatching { LocalDate(year.toInt(), month.toInt(), day.toInt()).toString() }.getOrNull()
}
