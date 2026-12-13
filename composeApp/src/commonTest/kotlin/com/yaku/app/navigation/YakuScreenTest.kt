package com.yaku.app.navigation

import com.yaku.app.hub.hubCards
import com.yaku.app.hub.yakuScreenFromTitle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class YakuScreenTest {
    @Test
    fun titlesMatchSpec() {
        assertEquals("Início", YakuScreen.Home.title)
        assertEquals("Gastos", YakuScreen.Expenses.title)
        assertEquals("Catálogo", YakuScreen.Catalog.title)
        assertEquals("Senhas", YakuScreen.Passwords.title)
        assertEquals("Conversor", YakuScreen.Converter.title)
        assertEquals("Calculadora", YakuScreen.Calculator.title)
        assertEquals("Relógio", YakuScreen.Relogio.title)
        assertEquals("Calendário", YakuScreen.Calendario.title)
        assertEquals("Notas rápidas", YakuScreen.QuickNotes.title)
        assertEquals("Treino", YakuScreen.Treino.title)
        assertEquals("QR Code", YakuScreen.QrCode.title)
        assertEquals("Imagens", YakuScreen.Imagens.title)
        assertEquals("PDF", YakuScreen.Pdf.title)
        assertEquals("Configurações", YakuScreen.Settings.title)
    }

    @Test
    fun hubDoesNotListMergedMiniAppsAsSeparateCards() {
        val titles = hubCards.map { it.title }
        assertTrue("Calculadora" in titles)
        assertTrue("Calendário" in titles)
        assertTrue("Notas rápidas" in titles)
        assertTrue("Contas" !in titles)
        assertTrue("Datas" !in titles)
        assertTrue("Checklist rápida" !in titles)
    }

    @Test
    fun savedLegacyTitlesStillOpenTheRenamedScreens() {
        assertEquals(YakuScreen.Expenses, yakuScreenFromTitle("Controle de gastos"))
        assertEquals(YakuScreen.Passwords, yakuScreenFromTitle("Gerador de senhas"))
        assertEquals(YakuScreen.Expenses, yakuScreenFromTitle("Gastos"))
        assertEquals(YakuScreen.Calculator, yakuScreenFromTitle("Contas"))
        assertEquals(YakuScreen.Calendario, yakuScreenFromTitle("Datas"))
        assertEquals(YakuScreen.QuickNotes, yakuScreenFromTitle("Checklist rápida"))
        assertEquals(YakuScreen.Home, yakuScreenFromTitle("não existe"))
        assertEquals(YakuScreen.Home, yakuScreenFromTitle("Limpeza de texto"))
        assertEquals(YakuScreen.Home, yakuScreenFromTitle("Sorteio"))
        assertEquals(YakuScreen.Home, yakuScreenFromTitle("Cores"))
    }
}
