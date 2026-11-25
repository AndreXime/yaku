package com.yaku.app.navigation

sealed class YakuScreen(val title: String) {
    data object Home : YakuScreen("Início")
    data object Expenses : YakuScreen("Controle de gastos")
    data object Catalog : YakuScreen("Catálogo")
    data object Passwords : YakuScreen("Gerador de senhas")
    data object Converter : YakuScreen("Conversor")
    data object Contas : YakuScreen("Contas")
    data object Cores : YakuScreen("Cores")
    data object Imagens : YakuScreen("Imagens")
    data object Profile : YakuScreen("Perfil")
}
