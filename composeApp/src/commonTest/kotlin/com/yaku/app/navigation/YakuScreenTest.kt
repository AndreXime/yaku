package com.yaku.app.navigation

import com.yaku.app.hub.yakuScreenFromTitle
import kotlin.test.Test
import kotlin.test.assertEquals

class YakuScreenTest {
    @Test
    fun titlesMatchSpec() {
        assertEquals("Início", YakuScreen.Home.title)
        assertEquals("Gastos", YakuScreen.Expenses.title)
        assertEquals("Catálogo", YakuScreen.Catalog.title)
        assertEquals("Senhas", YakuScreen.Passwords.title)
        assertEquals("Conversor", YakuScreen.Converter.title)
        assertEquals("Contas", YakuScreen.Contas.title)
        assertEquals("Calculadora", YakuScreen.Calculator.title)
        assertEquals("Relógio", YakuScreen.Relogio.title)
        assertEquals("Datas", YakuScreen.Datas.title)
        assertEquals("Calendário", YakuScreen.Calendario.title)
        assertEquals("Notas rápidas", YakuScreen.QuickNotes.title)
        assertEquals("Treino", YakuScreen.Treino.title)
        assertEquals("Checklist rápida", YakuScreen.Checklist.title)
        assertEquals("QR Code", YakuScreen.QrCode.title)
        assertEquals("Imagens", YakuScreen.Imagens.title)
        assertEquals("PDF", YakuScreen.Pdf.title)
        assertEquals("Configurações", YakuScreen.Settings.title)
    }

    @Test
    fun savedLegacyTitlesStillOpenTheRenamedScreens() {
        assertEquals(YakuScreen.Expenses, yakuScreenFromTitle("Controle de gastos"))
        assertEquals(YakuScreen.Passwords, yakuScreenFromTitle("Gerador de senhas"))
        assertEquals(YakuScreen.Expenses, yakuScreenFromTitle("Gastos"))
        assertEquals(YakuScreen.Home, yakuScreenFromTitle("não existe"))
        assertEquals(YakuScreen.Home, yakuScreenFromTitle("Limpeza de texto"))
        assertEquals(YakuScreen.Home, yakuScreenFromTitle("Sorteio"))
        assertEquals(YakuScreen.Home, yakuScreenFromTitle("Cores"))
    }
}
