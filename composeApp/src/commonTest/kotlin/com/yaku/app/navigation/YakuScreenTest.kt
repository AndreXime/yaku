package com.yaku.app.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class YakuScreenTest {
    @Test
    fun titlesMatchSpec() {
        assertEquals("Início", YakuScreen.Home.title)
        assertEquals("Controle de gastos", YakuScreen.Expenses.title)
        assertEquals("Catálogo", YakuScreen.Catalog.title)
        assertEquals("Gerador de senhas", YakuScreen.Passwords.title)
        assertEquals("Conversor", YakuScreen.Converter.title)
        assertEquals("Contas", YakuScreen.Contas.title)
        assertEquals("Calculadora", YakuScreen.Calculator.title)
        assertEquals("Limpeza de texto", YakuScreen.Limpeza.title)
        assertEquals("Relógio", YakuScreen.Relogio.title)
        assertEquals("Datas", YakuScreen.Datas.title)
        assertEquals("Calendário", YakuScreen.Calendario.title)
        assertEquals("Notas rápidas", YakuScreen.QuickNotes.title)
        assertEquals("Treino", YakuScreen.Treino.title)
        assertEquals("Sorteio", YakuScreen.Sorteio.title)
        assertEquals("Checklist rápida", YakuScreen.Checklist.title)
        assertEquals("QR Code", YakuScreen.QrCode.title)
        assertEquals("Cores", YakuScreen.Cores.title)
        assertEquals("Imagens", YakuScreen.Imagens.title)
        assertEquals("PDF", YakuScreen.Pdf.title)
        assertEquals("Configurações", YakuScreen.Settings.title)
    }
}
