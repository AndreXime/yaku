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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.yaku.app.navigation.YakuScreen
import com.yaku.app.theme.TileCatalog
import com.yaku.app.theme.TileContas
import com.yaku.app.theme.TileConverter
import com.yaku.app.theme.TileCores
import com.yaku.app.theme.TileExpenses
import com.yaku.app.theme.TileImagens
import com.yaku.app.theme.TilePasswords
import com.yaku.app.theme.TileProfile

data class HubCard(
    val title: String,
    val description: String,
    val destination: YakuScreen,
    val tileColor: Color,
    val icon: ImageVector,
)

val hubCards = listOf(
    HubCard(
        title = "Controle de gastos",
        description = "Entradas, saídas e saldo atualizado.",
        destination = YakuScreen.Expenses,
        tileColor = TileExpenses,
        icon = Icons.Filled.AccountBalanceWallet,
    ),
    HubCard(
        title = "Catálogo",
        description = "Livros e filmes para ver, ler e avaliar.",
        destination = YakuScreen.Catalog,
        tileColor = TileCatalog,
        icon = Icons.Filled.MenuBook,
    ),
    HubCard(
        title = "Gerador de senhas",
        description = "Crie senhas com tamanho e opções.",
        destination = YakuScreen.Passwords,
        tileColor = TilePasswords,
        icon = Icons.Filled.VpnKey,
    ),
    HubCard(
        title = "Conversor",
        description = "Unidades, moedas e bases numéricas.",
        destination = YakuScreen.Converter,
        tileColor = TileConverter,
        icon = Icons.Filled.SwapHoriz,
    ),
    HubCard(
        title = "Contas",
        description = "Porcentagem, desconto e juros.",
        destination = YakuScreen.Contas,
        tileColor = TileContas,
        icon = Icons.Filled.Calculate,
    ),
    HubCard(
        title = "Cores",
        description = "Seletor, roda, cartelas e nomes HTML.",
        destination = YakuScreen.Cores,
        tileColor = TileCores,
        icon = Icons.Filled.ColorLens,
    ),
    HubCard(
        title = "Imagens",
        description = "Comprimir, redimensionar e converter formatos.",
        destination = YakuScreen.Imagens,
        tileColor = TileImagens,
        icon = Icons.Filled.Image,
    ),
    HubCard(
        title = "Perfil",
        description = "Sobre o Yaku.",
        destination = YakuScreen.Profile,
        tileColor = TileProfile,
        icon = Icons.Filled.Person,
    ),
)
