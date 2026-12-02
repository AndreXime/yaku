package com.yaku.app.notas

data class QuickNote(
    val id: Long = 0L,
    val title: String,
    val body: String,
    val updatedAtEpochMillis: Long,
) {
    fun isBlank(): Boolean = title.isBlank() && body.isBlank()
}
