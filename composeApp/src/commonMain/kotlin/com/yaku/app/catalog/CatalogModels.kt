package com.yaku.app.catalog

enum class CatalogStatus {
    WantTo,
    InProgress,
    Done,
}

data class CatalogItem(
    val id: Long = 0,
    val title: String,
    val category: String,
    val status: CatalogStatus,
    val rating: Int? = null,
)

fun displayCatalogCategory(raw: String): String =
    when (raw) {
        "Book" -> "Livro"
        "Movie" -> "Filme"
        else -> raw
    }
