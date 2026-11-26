package com.yaku.app.checklist

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.yaku.app.data.YakuDatabase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ChecklistRepositoryTest {
    private fun repository(): ChecklistRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        YakuDatabase.Schema.create(driver)
        return ChecklistRepository(YakuDatabase(driver))
    }

    @Test
    fun addToggleDeleteAndClearDone() {
        val repository = repository()
        repository.add("Comprar tinta")
        repository.add("Enviar prova")
        val items = repository.getAll()
        assertEquals(2, items.size)
        assertEquals("Comprar tinta", items[0].body)
        assertTrue(!items[0].done)

        repository.setDone(items[0].id, done = true)
        assertTrue(repository.getAll().first { it.id == items[0].id }.done)

        repository.clearDone()
        assertEquals(1, repository.getAll().size)
        assertEquals("Enviar prova", repository.getAll().single().body)

        repository.delete(repository.getAll().single().id)
        assertTrue(repository.getAll().isEmpty())
    }

    @Test
    fun addRejectsBlank() {
        val repository = repository()
        assertFailsWith<IllegalArgumentException> {
            repository.add("   ")
        }
    }
}
