package com.yaku.app.navigation

sealed class YakuScreen(val title: String) {
    data object Home : YakuScreen("Início")
    data object Expenses : YakuScreen("Controle de gastos")
    data object Catalog : YakuScreen("Catálogo")
    data object Passwords : YakuScreen("Gerador de senhas")
    data object Converter : YakuScreen("Conversor")
    data object Contas : YakuScreen("Contas")
    data object Calculator : YakuScreen("Calculadora")
    data object Limpeza : YakuScreen("Limpeza de texto")
    data object Relogio : YakuScreen("Relógio")
    data object Datas : YakuScreen("Datas")
    data object Calendario : YakuScreen("Calendário")
    data object QuickNotes : YakuScreen("Notas rápidas")
    data object Treino : YakuScreen("Treino")
    data object Sorteio : YakuScreen("Sorteio")
    data object Checklist : YakuScreen("Checklist rápida")
    data object QrCode : YakuScreen("QR Code")
    data object Cores : YakuScreen("Cores")
    data object Imagens : YakuScreen("Imagens")
    data object Pdf : YakuScreen("PDF")
    data object Settings : YakuScreen("Configurações")
}
