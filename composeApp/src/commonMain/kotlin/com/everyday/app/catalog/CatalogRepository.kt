package com.everyday.app.catalog

import com.everyday.app.data.CatalogItem as CatalogItemEntity
import com.everyday.app.data.EverydayDatabase

class CatalogRepository(private val db: EverydayDatabase) {
    fun getAll(): List<CatalogItem> =
        db.everydayQueries.selectAllCatalog().executeAsList().map { it.toModel() }

    fun add(item: CatalogItem) {
        db.everydayQueries.insertCatalog(
            title = item.title,
            media_type = item.mediaType.name,
            status = item.status.name,
            rating = item.rating?.toLong(),
        )
    }

    fun update(item: CatalogItem) {
        db.everydayQueries.updateCatalog(
            title = item.title,
            media_type = item.mediaType.name,
            status = item.status.name,
            rating = item.rating?.toLong(),
            id = item.id,
        )
    }

    fun markDone(id: Long, rating: Int) {
        require(rating in 1..5) { "rating must be 1..5" }
        val current = getAll().first { it.id == id }
        update(current.copy(status = CatalogStatus.Done, rating = rating))
    }

    fun delete(id: Long) {
        db.everydayQueries.deleteCatalog(id)
    }
}

private fun CatalogItemEntity.toModel(): CatalogItem =
    CatalogItem(
        id = id,
        title = title,
        mediaType = MediaType.valueOf(media_type),
        status = CatalogStatus.valueOf(status),
        rating = rating?.toInt(),
    )
