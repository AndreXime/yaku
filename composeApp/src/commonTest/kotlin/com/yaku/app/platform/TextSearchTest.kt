package com.yaku.app.platform

import kotlin.test.Test
import kotlin.test.assertEquals

class TextSearchTest {
    @Test
    fun ignoresCaseAndAccents() {
        assertEquals(true, matchesSearch("cafe", "Café da manhã"))
        assertEquals(true, matchesSearch("AÇÃO", "acao"))
    }

    @Test
    fun matchesAnyFieldAndBlankQueryMatchesEverything() {
        assertEquals(true, matchesSearch("livro", "Duna", "Livro"))
        assertEquals(true, matchesSearch("  ", "qualquer"))
        assertEquals(false, matchesSearch("filme", "Duna", "Livro"))
    }
}
