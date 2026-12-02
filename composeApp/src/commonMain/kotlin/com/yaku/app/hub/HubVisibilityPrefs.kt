package com.yaku.app.hub

import com.yaku.app.navigation.YakuScreen

expect fun isHubCardVisible(key: String): Boolean

expect fun setHubCardVisible(key: String, visible: Boolean)

fun hubVisibilityKey(screen: YakuScreen): String? =
    when (screen) {
        YakuScreen.Home, YakuScreen.Settings -> null
        YakuScreen.Expenses -> "expenses"
        YakuScreen.Catalog -> "catalog"
        YakuScreen.Passwords -> "passwords"
        YakuScreen.Converter -> "converter"
        YakuScreen.Contas -> "contas"
        YakuScreen.Calculator -> "calculator"
        YakuScreen.Limpeza -> "limpeza"
        YakuScreen.Relogio -> "timer"
        YakuScreen.Datas -> "datas"
        YakuScreen.Calendario -> "calendario"
        YakuScreen.QuickNotes -> "notas"
        YakuScreen.Treino -> "treino"
        YakuScreen.Sorteio -> "sorteio"
        YakuScreen.Checklist -> "checklist"
        YakuScreen.QrCode -> "qrcode"
        YakuScreen.Cores -> "cores"
        YakuScreen.Imagens -> "imagens"
        YakuScreen.Pdf -> "pdf"
    }

fun isHubDestinationVisible(screen: YakuScreen): Boolean {
    val key = hubVisibilityKey(screen) ?: return true
    return isHubCardVisible(key)
}

fun visibleHubCards(): List<HubCard> =
    hubCards.filter { isHubDestinationVisible(it.destination) }

val toggleableHubCards: List<HubCard> =
    hubCards.filter { it.destination !is YakuScreen.Settings }
