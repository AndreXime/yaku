package com.yaku.app.hub

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.ui.graphics.vector.ImageVector
import com.yaku.app.navigation.YakuScreen

data class HubCard(
    val title: String,
    val description: String,
    val destination: YakuScreen,
    val icon: ImageVector,
)

val hubCards = listOf(
    HubCard(
        title = "Controle de gastos",
        description = "Entradas, saídas e saldo atualizado.",
        destination = YakuScreen.Expenses,
        icon = Icons.Filled.AccountBalanceWallet,
    ),
    HubCard(
        title = "Catálogo",
        description = "Livros e filmes para ver, ler e avaliar.",
        destination = YakuScreen.Catalog,
        icon = Icons.Filled.MenuBook,
    ),
    HubCard(
        title = "Gerador de senhas",
        description = "Crie senhas com tamanho e opções.",
        destination = YakuScreen.Passwords,
        icon = Icons.Filled.VpnKey,
    ),
    HubCard(
        title = "Conversor",
        description = "Unidades, moedas e bases numéricas.",
        destination = YakuScreen.Converter,
        icon = Icons.Filled.SwapHoriz,
    ),
    HubCard(
        title = "Contas",
        description = "Porcentagem, desconto e juros.",
        destination = YakuScreen.Contas,
        icon = Icons.Filled.Calculate,
    ),
    HubCard(
        title = "Cores",
        description = "Seletor, roda, cartelas e nomes HTML.",
        destination = YakuScreen.Cores,
        icon = Icons.Filled.ColorLens,
    ),
    HubCard(
        title = "Imagens",
        description = "Comprimir, redimensionar e converter formatos.",
        destination = YakuScreen.Imagens,
        icon = Icons.Filled.Image,
    ),
    HubCard(
        title = "Perfil",
        description = "Sobre o Yaku.",
        destination = YakuScreen.Profile,
        icon = Icons.Filled.Person,
    ),
)
