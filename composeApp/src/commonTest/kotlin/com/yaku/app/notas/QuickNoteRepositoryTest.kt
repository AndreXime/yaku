package com.yaku.app.notas

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.yaku.app.data.YakuDatabase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QuickNoteRepositoryTest {
    private fun repository(): QuickNoteRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        YakuDatabase.Schema.create(driver)
        return QuickNoteRepository(YakuDatabase(driver))
    }

    @Test
    fun saveInsertsAndReturnsTheNewId() {
        val repository = repository()

        val first = repository.save(QuickNote(title = " Lista ", body = "Pão", updatedAtEpochMillis = 0), 1_000L)
        val second = repository.save(QuickNote(title = "Ideia", body = "App", updatedAtEpochMillis = 0), 2_000L)

        assertTrue(second > first)
        val notes = repository.list()
        assertEquals(2, notes.size)
        assertEquals("Lista", notes.first { it.id == first }.title)
    }

    @Test
    fun saveUpdatesAnExistingNoteAndKeepsItsId() {
        val repository = repository()
        val id = repository.save(QuickNote(title = "A", body = "um", updatedAtEpochMillis = 0), 1_000L)

        val returned = repository.save(QuickNote(id = id, title = "A", body = "dois", updatedAtEpochMillis = 0), 5_000L)

        assertEquals(id, returned)
        val note = repository.list().single()
        assertEquals("dois", note.body)
        assertEquals(5_000L, note.updatedAtEpochMillis)
    }

    @Test
    fun deleteRemovesTheNote() {
        val repository = repository()
        val id = repository.save(QuickNote(title = "A", body = "", updatedAtEpochMillis = 0), 1_000L)

        repository.delete(id)

        assertTrue(repository.list().isEmpty())
    }

    @Test
    fun isBlankIgnoresWhitespaceOnlyNotes() {
        assertTrue(QuickNote(title = " ", body = "\n", updatedAtEpochMillis = 0).isBlank())
    }
}
