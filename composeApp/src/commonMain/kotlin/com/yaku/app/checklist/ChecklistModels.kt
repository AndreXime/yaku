package com.yaku.app.checklist

data class ChecklistItem(
    val id: Long = 0,
    val body: String,
    val done: Boolean = false,
)
