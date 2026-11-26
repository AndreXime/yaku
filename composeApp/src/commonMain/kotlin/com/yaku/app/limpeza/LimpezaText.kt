package com.yaku.app.limpeza

fun trimEdges(text: String): String = text.trim()

fun collapseSpaces(text: String): String =
    text
        .lineSequence()
        .joinToString("\n") { line ->
            line.replace(Regex("[ \\t]+"), " ")
        }

fun removeBlankLines(text: String): String =
    text
        .lineSequence()
        .filter { it.isNotBlank() }
        .joinToString("\n")

fun toUpper(text: String): String = text.uppercase()

fun toLower(text: String): String = text.lowercase()

fun toTitleCase(text: String): String =
    buildString(text.length) {
        var capitalizeNext = true
        for (ch in text) {
            when {
                ch.isWhitespace() -> {
                    append(ch)
                    capitalizeNext = true
                }
                capitalizeNext -> {
                    append(if (ch.isLowerCase()) ch.titlecaseChar() else ch)
                    capitalizeNext = false
                }
                else -> append(ch.lowercaseChar())
            }
        }
    }

fun stripAccents(text: String): String =
    buildString(text.length) {
        for (ch in text) {
            append(ACCENT_MAP[ch] ?: ch)
        }
    }

fun stripPunctuation(text: String): String =
    buildString(text.length) {
        for (ch in text) {
            if (ch.isLetterOrDigit() || ch.isWhitespace()) {
                append(ch)
            }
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
