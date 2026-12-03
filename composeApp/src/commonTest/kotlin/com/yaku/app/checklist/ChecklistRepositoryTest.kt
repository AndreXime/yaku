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
    fun renameChangesTheTextAndKeepsDoneState() {
        val repository = repository()
        repository.add("Comprar tina")
        val item = repository.getAll().single()
        repository.setDone(item.id, done = true)

        repository.rename(item.id, "  Comprar tinta  ")

        val renamed = repository.getAll().single()
        assertEquals("Comprar tinta", renamed.body)
        assertTrue(renamed.done)
        assertFailsWith<IllegalArgumentException> { repository.rename(item.id, " ") }
    }

    @Test
    fun addRejectsBlank() {
        val repository = repository()
        assertFailsWith<IllegalArgumentException> {
            repository.add("   ")
        }
    }
}
