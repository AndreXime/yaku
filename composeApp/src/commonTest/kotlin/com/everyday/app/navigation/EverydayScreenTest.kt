package com.everyday.app.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class EverydayScreenTest {
    @Test
    fun titlesMatchSpec() {
        assertEquals("Início", EverydayScreen.Home.title)
        assertEquals("Controle de gastos", EverydayScreen.Expenses.title)
        assertEquals("Catálogo", EverydayScreen.Catalog.title)
        assertEquals("Gerador de senhas", EverydayScreen.Passwords.title)
        assertEquals("Conversor", EverydayScreen.Converter.title)
        assertEquals("Contas", EverydayScreen.Contas.title)
        assertEquals("Cores", EverydayScreen.Cores.title)
        assertEquals("Imagens", EverydayScreen.Imagens.title)
        assertEquals("Perfil", EverydayScreen.Profile.title)
    }
}
