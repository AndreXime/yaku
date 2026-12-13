package com.yaku.app.platform

private fun normalizeForSearch(text: String): String = stripAccents(text.lowercase())

private fun stripAccents(text: String): String =
    buildString(text.length) {
        for (ch in text) {
            append(ACCENT_MAP[ch] ?: ch)
        }
    }

private val ACCENT_MAP: Map<Char, Char> = mapOf(
    'À' to 'A', 'Á' to 'A', 'Â' to 'A', 'Ã' to 'A', 'Ä' to 'A', 'Å' to 'A',
    'à' to 'a', 'á' to 'a', 'â' to 'a', 'ã' to 'a', 'ä' to 'a', 'å' to 'a',
    'È' to 'E', 'É' to 'E', 'Ê' to 'E', 'Ë' to 'E',
    'è' to 'e', 'é' to 'e', 'ê' to 'e', 'ë' to 'e',
    'Ì' to 'I', 'Í' to 'I', 'Î' to 'I', 'Ï' to 'I',
    'ì' to 'i', 'í' to 'i', 'î' to 'i', 'ï' to 'i',
    'Ò' to 'O', 'Ó' to 'O', 'Ô' to 'O', 'Õ' to 'O', 'Ö' to 'O',
    'ò' to 'o', 'ó' to 'o', 'ô' to 'o', 'õ' to 'o', 'ö' to 'o',
    'Ù' to 'U', 'Ú' to 'U', 'Û' to 'U', 'Ü' to 'U',
    'ù' to 'u', 'ú' to 'u', 'û' to 'u', 'ü' to 'u',
    'Ç' to 'C', 'ç' to 'c',
    'Ñ' to 'N', 'ñ' to 'n',
    'Ý' to 'Y', 'ý' to 'y', 'ÿ' to 'y',
)

fun matchesSearch(query: String, vararg fields: String): Boolean {
    val needle = normalizeForSearch(query.trim())
    if (needle.isEmpty()) return true
    return fields.any { normalizeForSearch(it).contains(needle) }
}
