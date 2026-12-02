package com.yaku.app.sorteio

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SorteioMathTest {
    @Test
    fun parseSorteioNamesTrimsSkipsBlanksAndRemovesDuplicates() {
        val names = parseSorteioNames("  Ana \n\nBruno\nAna\n   \nCarla  ")
        assertEquals(listOf("Ana", "Bruno", "Carla"), names)
    }

    @Test
    fun drawSorteioReturnsRequestedCountWithoutRepeats() {
        val names = listOf("Ana", "Bruno", "Carla", "Diego")
        val drawn = drawSorteio(names, 3, Random(42))
        assertEquals(3, drawn.size)
        assertEquals(3, drawn.toSet().size)
        assertTrue(drawn.all { it in names })
    }

    @Test
    fun drawSorteioClampsCountToAvailableNames() {
        val names = listOf("Ana", "Bruno")
        assertEquals(2, drawSorteio(names, 10, Random(1)).size)
    }

    @Test
    fun drawSorteioDrawsAtLeastOneName() {
        assertEquals(1, drawSorteio(listOf("Ana", "Bruno"), 0, Random(1)).size)
    }

    @Test
    fun drawSorteioReturnsEmptyWhenThereAreNoNames() {
        assertEquals(emptyList(), drawSorteio(emptyList(), 2))
    }
}
