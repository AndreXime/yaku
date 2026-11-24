package com.everyday.app.catalog

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.everyday.app.data.EverydayDatabase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CatalogRepositoryTest {
    private fun repository(): CatalogRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        EverydayDatabase.Schema.create(driver)
        return CatalogRepository(EverydayDatabase(driver))
    }

    @Test
    fun addAndMarkDonePersistsRating() {
        val repository = repository()
        repository.add(
            CatalogItem(
                title = "Duna",
                mediaType = MediaType.Movie,
                status = CatalogStatus.WantTo,
            ),
        )
        val created = repository.getAll().single()
        repository.markDone(created.id, rating = 5)
        val done = repository.getAll().single()
        assertEquals(CatalogStatus.Done, done.status)
        assertEquals(5, done.rating)
        assertTrue(done.title == "Duna")
    }
}
