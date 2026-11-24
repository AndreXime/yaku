package com.everyday.app.hub

import com.everyday.app.navigation.EverydayScreen

data class HubCard(
    val title: String,
    val description: String,
    val destination: EverydayScreen,
)

val hubCards = listOf(
    HubCard(
        title = "Controle de gastos",
        description = "Entradas, saídas e saldo atualizado.",
        destination = EverydayScreen.Expenses,
    ),
    HubCard(
        title = "Catálogo",
        description = "Livros e filmes para ver, ler e avaliar.",
        destination = EverydayScreen.Catalog,
    ),
    HubCard(
        title = "Gerador de senhas",
        description = "Crie senhas com tamanho e opções.",
        destination = EverydayScreen.Passwords,
    ),
    HubCard(
        title = "Conversor",
        description = "Temperatura, distância e moedas.",
        destination = EverydayScreen.Converter,
    ),
    HubCard(
        title = "Perfil",
        description = "Sobre o Everyday.",
        destination = EverydayScreen.Profile,
    ),
)
