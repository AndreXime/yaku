package com.yaku.app.limpeza

import kotlin.test.Test
import kotlin.test.assertEquals

class LimpezaTextTest {
    @Test
    fun trimEdges_removesBorderWhitespace() {
        assertEquals("oi", trimEdges("  oi  \n"))
    }

    @Test
    fun collapseSpaces_keepsNewlines() {
        assertEquals("a b\nc d", collapseSpaces("a   b\nc\t\td"))
    }

    @Test
    fun removeBlankLines_dropsEmpty() {
        assertEquals("a\nb", removeBlankLines("a\n\n  \nb\n"))
    }

    @Test
    fun caseTransforms() {
        assertEquals("ABC", toUpper("abc"))
        assertEquals("abc", toLower("ABC"))
        assertEquals("Ola Mundo", toTitleCase("ola mundo"))
    }

    @Test
    fun stripAccents_portuguese() {
        assertEquals("acao", stripAccents("ação"))
        assertEquals("Ano", stripAccents("Ano"))
    }

    @Test
    fun stripPunctuation_keepsLettersDigitsSpaces() {
        assertEquals("olá 123\nmundo", stripPunctuation("olá, 123!\nmundo."))
    }
}
