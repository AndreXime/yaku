package com.yaku.app.calendario

import com.yaku.app.data.YakuDatabase
import com.yaku.app.platform.epochNowMillis
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class HolidayRepository(
    private val db: YakuDatabase,
    private val client: HolidayClient,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ensureYear(year: Int, now: Long = epochNowMillis()): Result<Unit> {
        val cached = db.yakuQueries.selectHolidayYearCache(year.toLong()).executeAsOneOrNull()
        if (cached != null) return Result.success(Unit)
        return runCatching {
            val remote = client.fetchYear(year)
            db.yakuQueries.upsertHolidayYearCache(
                year = year.toLong(),
                holidays_json = json.encodeToString(remote),
                fetched_at = now,
            )
        }
    }

    fun eventsForYear(year: Int): List<CalendarDayEvent> {
        val cached = db.yakuQueries.selectHolidayYearCache(year.toLong()).executeAsOneOrNull()
        val national = if (cached != null) {
            json.decodeFromString<List<BrasilApiHoliday>>(cached.holidays_json).map { holiday ->
                CalendarDayEvent(
                    dateIso = holiday.date,
                    name = holiday.name,
                    type = when (holiday.type.lowercase()) {
                        "national" -> CalendarEventType.National
                        else -> CalendarEventType.fromStorage(holiday.type)
                    },
                )
            }
        } else {
            emptyList()
        }
        val carnival = national.firstOrNull { it.name.contains("carnaval", ignoreCase = true) }?.dateIso
        return (national + commemorativeEventsForYear(year, carnival)).sortedBy { it.dateIso }
    }

    fun hasCache(year: Int): Boolean =
        db.yakuQueries.selectHolidayYearCache(year.toLong()).executeAsOneOrNull() != null
}
