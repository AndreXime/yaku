package com.everyday.app.hub

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.everyday.app.navigation.EverydayScreen
import com.everyday.app.theme.TileCatalog
import com.everyday.app.theme.TileContas
import com.everyday.app.theme.TileConverter
import com.everyday.app.theme.TileCores
import com.everyday.app.theme.TileExpenses
import com.everyday.app.theme.TileImagens
import com.everyday.app.theme.TilePasswords
import com.everyday.app.theme.TileProfile

data class HubCard(
    val title: String,
    val description: String,
    val destination: EverydayScreen,
    val tileColor: Color,
    val icon: ImageVector,
)

val hubCards = listOf(
    HubCard(
        title = "Controle de gastos",
        description = "Entradas, saídas e saldo atualizado.",
        destination = EverydayScreen.Expenses,
        tileColor = TileExpenses,
        icon = Icons.Filled.AccountBalanceWallet,
    ),
    HubCard(
        title = "Catálogo",
        description = "Livros e filmes para ver, ler e avaliar.",
        destination = EverydayScreen.Catalog,
        tileColor = TileCatalog,
        icon = Icons.Filled.MenuBook,
    ),
    HubCard(
        title = "Gerador de senhas",
        description = "Crie senhas com tamanho e opções.",
        destination = EverydayScreen.Passwords,
        tileColor = TilePasswords,
        icon = Icons.Filled.VpnKey,
    ),
    HubCard(
        title = "Conversor",
        description = "Unidades, moedas e bases numéricas.",
        destination = EverydayScreen.Converter,
        tileColor = TileConverter,
        icon = Icons.Filled.SwapHoriz,
    ),
    HubCard(
        title = "Contas",
        description = "Porcentagem, desconto e juros.",
        destination = EverydayScreen.Contas,
        tileColor = TileContas,
        icon = Icons.Filled.Calculate,
    ),
    HubCard(
        title = "Cores",
        description = "Seletor, roda, cartelas e nomes HTML.",
        destination = EverydayScreen.Cores,
        tileColor = TileCores,
        icon = Icons.Filled.ColorLens,
    ),
    HubCard(
        title = "Imagens",
        description = "Comprimir, redimensionar e converter formatos.",
        destination = EverydayScreen.Imagens,
        tileColor = TileImagens,
        icon = Icons.Filled.Image,
    ),
    HubCard(
        title = "Perfil",
        description = "Sobre o Everyday.",
        destination = EverydayScreen.Profile,
        tileColor = TileProfile,
        icon = Icons.Filled.Person,
    ),
)
