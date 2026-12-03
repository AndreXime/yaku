package com.yaku.app.relogio

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.yaku.app.data.YakuDatabase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class AlarmRepositoryTest {
    private fun repository(): AlarmRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        YakuDatabase.Schema.create(driver)
        return AlarmRepository(YakuDatabase(driver))
    }

    private fun alarm(name: String, hour: Int) = AlarmItem(
        name = name,
        hour = hour,
        minute = 30,
        repeatMode = AlarmRepeatMode.Daily,
        vibrate = true,
        enabled = true,
    )

    @Test
    fun insertReturnsTheIdOfTheInsertedAlarm() {
        val repository = repository()

        val first = repository.insert(alarm("Acordar", 6))
        val second = repository.insert(alarm("Remédio", 21))

        assertNotEquals(first, second)
        assertEquals("Remédio", repository.get(second)?.name)
        assertEquals("Acordar", repository.get(first)?.name)
    }

    @Test
    fun listEnabledSkipsDisabledAlarms() {
        val repository = repository()
        val id = repository.insert(alarm("Acordar", 6))
        repository.insert(alarm("Remédio", 21))

        repository.setEnabled(id, false)

        assertEquals(listOf("Remédio"), repository.listEnabled().map { it.name })
    }
}
