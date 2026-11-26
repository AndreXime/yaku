package com.yaku.app.catalog

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.yaku.app.data.YakuDatabase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CatalogRepositoryTest {
    private fun repository(): CatalogRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        YakuDatabase.Schema.create(driver)
        return CatalogRepository(YakuDatabase(driver))
    }

    @Test
    fun addAndMarkDonePersistsRating() {
        val repository = repository()
        repository.add(
            CatalogItem(
                title = "Duna",
                category = "Filme",
                status = CatalogStatus.WantTo,
            ),
        )
        val created = repository.getAll().single()
        repository.markDone(created.id, rating = 5)
        val done = repository.getAll().single()
        assertEquals(CatalogStatus.Done, done.status)
        assertEquals(5, done.rating)
        assertEquals("Filme", done.category)
        assertTrue(done.title == "Duna")
    }

    @Test
    fun acceptsAnyCategory() {
        val repository = repository()
        repository.add(
            CatalogItem(
                title = "Celeste",
                category = "Jogo",
                status = CatalogStatus.InProgress,
            ),
        )
        assertEquals("Jogo", repository.getAll().single().category)
    }
}
