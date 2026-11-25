package com.everyday.app.navigation

sealed class EverydayScreen(val title: String) {
    data object Home : EverydayScreen("Início")
    data object Expenses : EverydayScreen("Controle de gastos")
    data object Catalog : EverydayScreen("Catálogo")
    data object Passwords : EverydayScreen("Gerador de senhas")
    data object Converter : EverydayScreen("Conversor")
    data object Contas : EverydayScreen("Contas")
    data object Cores : EverydayScreen("Cores")
    data object Imagens : EverydayScreen("Imagens")
    data object Profile : EverydayScreen("Perfil")
}
