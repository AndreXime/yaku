package com.yaku.app.calendario

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.yaku.app.data.YakuDatabase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class NoteRepositoryTest {
    private fun repository(): NoteRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        YakuDatabase.Schema.create(driver)
        return NoteRepository(YakuDatabase(driver))
    }

    private fun note(title: String) = CalendarNote(
        title = title,
        anchorDateIso = "2026-12-10",
        recurrence = NoteRecurrence.Once,
        allDay = true,
        hour = AllDayNotifyHour,
        minute = AllDayNotifyMinute,
        notify = true,
    )

    @Test
    fun insertReturnsTheIdOfTheInsertedNote() {
        val repository = repository()

        val first = repository.insert(note("Dentista"))
        val second = repository.insert(note("Aniversário"))

        assertNotEquals(first, second)
        assertEquals("Aniversário", repository.get(second)?.title)
        assertEquals("Dentista", repository.get(first)?.title)
    }
}
