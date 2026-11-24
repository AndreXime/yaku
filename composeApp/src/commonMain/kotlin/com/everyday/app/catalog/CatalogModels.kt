package com.everyday.app.catalog

enum class MediaType {
    Book,
    Movie,
}

enum class CatalogStatus {
    WantTo,
    InProgress,
    Done,
}

data class CatalogItem(
    val id: Long = 0,
    val title: String,
    val mediaType: MediaType,
    val status: CatalogStatus,
    val rating: Int? = null,
)
