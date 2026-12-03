package com.yaku.app.platform

import com.yaku.app.limpeza.stripAccents

private fun normalizeForSearch(text: String): String = stripAccents(text.lowercase())

fun matchesSearch(query: String, vararg fields: String): Boolean {
    val needle = normalizeForSearch(query.trim())
    if (needle.isEmpty()) return true
    return fields.any { normalizeForSearch(it).contains(needle) }
}
