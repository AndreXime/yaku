package com.yaku.app.catalog

import com.yaku.app.data.CatalogItem as CatalogItemEntity
import com.yaku.app.data.YakuDatabase

class CatalogRepository(private val db: YakuDatabase) {
    fun getAll(): List<CatalogItem> =
        db.yakuQueries.selectAllCatalog().executeAsList().map { it.toModel() }

    fun add(item: CatalogItem) {
        db.yakuQueries.insertCatalog(
            title = item.title,
            media_type = item.mediaType.name,
            status = item.status.name,
            rating = item.rating?.toLong(),
        )
    }

    fun update(item: CatalogItem) {
        db.yakuQueries.updateCatalog(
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
        db.yakuQueries.deleteCatalog(id)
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
