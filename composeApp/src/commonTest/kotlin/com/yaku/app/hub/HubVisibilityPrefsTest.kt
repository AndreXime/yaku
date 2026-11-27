package com.yaku.app.hub

import com.yaku.app.navigation.YakuScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HubVisibilityPrefsTest {
    @Test
    fun settingsAndHomeHaveNoVisibilityKey() {
        assertNull(hubVisibilityKey(YakuScreen.Home))
        assertNull(hubVisibilityKey(YakuScreen.Settings))
    }

    @Test
    fun everyToggleableCardHasStableKey() {
        toggleableHubCards.forEach { card ->
            val key = hubVisibilityKey(card.destination)
            assertTrue(key != null && key.isNotBlank(), "falta chave para ${card.title}")
        }
    }

    @Test
    fun toggleableListExcludesSettings() {
        assertTrue(toggleableHubCards.none { it.destination is YakuScreen.Settings })
        assertEquals(hubCards.size - 1, toggleableHubCards.size)
    }
}
