package com.everyday.app.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class AppTabTest {
    @Test
    fun labelsMatchSpec() {
        assertEquals("Início", AppTab.Home.label)
        assertEquals("Explorar", AppTab.Explore.label)
        assertEquals("Perfil", AppTab.Profile.label)
        assertEquals(3, AppTab.entries.size)
    }
}
