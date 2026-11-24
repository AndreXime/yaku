package com.everyday.app.cores

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.graphics.vector.ImageVector

enum class CoresCategory(
    val title: String,
    val description: String,
    val icon: ImageVector,
) {
    Picker(
        title = "Seletor",
        description = "Hex, RGB, HSL, harmonia e estilos CSS.",
        icon = Icons.Filled.ColorLens,
    ),
    Wheel(
        title = "Roda",
        description = "Ajuste matiz e luminosidade.",
        icon = Icons.Filled.Tune,
    ),
    Chart(
        title = "Cartela",
        description = "Tailwind, Flat, Material e Web Safe.",
        icon = Icons.Filled.GridView,
    ),
    Names(
        title = "Nomes",
        description = "Nomes HTML agrupados com busca.",
        icon = Icons.Filled.Palette,
    ),
}
