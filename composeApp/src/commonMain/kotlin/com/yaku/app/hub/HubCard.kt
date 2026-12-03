package com.yaku.app.hub

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.AccessAlarm
import androidx.compose.material.icons.filled.Event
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
        title = "Gastos",
        description = "Entradas, saídas e saldo atualizado.",
        destination = YakuScreen.Expenses,
        icon = Icons.Filled.AccountBalanceWallet,
    ),
    HubCard(
        title = "Catálogo",
        description = "Itens para acompanhar e avaliar.",
        destination = YakuScreen.Catalog,
        icon = Icons.AutoMirrored.Filled.MenuBook,
    ),
    HubCard(
        title = "Senhas",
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
        description = "Porcentagem e juros.",
        destination = YakuScreen.Contas,
        icon = Icons.Filled.Calculate,
    ),
    HubCard(
        title = "Calculadora",
        description = "Básica e científica.",
        destination = YakuScreen.Calculator,
        icon = Icons.Filled.Dialpad,
    ),
    HubCard(
        title = "Limpeza de texto",
        description = "Espaços, acentos, maiúsculas.",
        destination = YakuScreen.Limpeza,
        icon = Icons.AutoMirrored.Filled.Notes,
    ),
    HubCard(
        title = "Relógio",
        description = "Alarme, cronômetro e timer.",
        destination = YakuScreen.Relogio,
        icon = Icons.Filled.AccessAlarm,
    ),
    HubCard(
        title = "Datas",
        description = "Diferença e soma de dias.",
        destination = YakuScreen.Datas,
        icon = Icons.Filled.CalendarMonth,
    ),
    HubCard(
        title = "Calendário",
        description = "Feriados, datas e anotações.",
        destination = YakuScreen.Calendario,
        icon = Icons.Filled.Event,
    ),
    HubCard(
        title = "Notas rápidas",
        description = "Textos curtos salvos no aparelho.",
        destination = YakuScreen.QuickNotes,
        icon = Icons.Filled.EditNote,
    ),
    HubCard(
        title = "Treino",
        description = "Treinos de academia, séries e cargas.",
        destination = YakuScreen.Treino,
        icon = Icons.Filled.FitnessCenter,
    ),
    HubCard(
        title = "Sorteio",
        description = "Sorteia nomes da sua lista.",
        destination = YakuScreen.Sorteio,
        icon = Icons.Filled.Casino,
    ),
    HubCard(
        title = "Checklist rápida",
        description = "Lista local simples.",
        destination = YakuScreen.Checklist,
        icon = Icons.Filled.Checklist,
    ),
    HubCard(
        title = "QR Code",
        description = "Gerar e salvar como PNG.",
        destination = YakuScreen.QrCode,
        icon = Icons.Filled.QrCode2,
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
        title = "PDF",
        description = "Abrir e visualizar páginas.",
        destination = YakuScreen.Pdf,
        icon = Icons.Filled.PictureAsPdf,
    ),
    HubCard(
        title = "Configurações",
        description = "Miniapps, dados e sobre o Yaku.",
        destination = YakuScreen.Settings,
        icon = Icons.Filled.Settings,
    ),
)

private val legacyScreenTitles = mapOf(
    "Controle de gastos" to YakuScreen.Expenses,
    "Gerador de senhas" to YakuScreen.Passwords,
)

fun yakuScreenFromTitle(title: String): YakuScreen =
    hubCards.firstOrNull { it.destination.title == title }?.destination
        ?: legacyScreenTitles[title]
        ?: YakuScreen.Home
