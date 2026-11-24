package com.everyday.app.converter

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

enum class ConverterCategory(
    val title: String,
    val description: String,
    val icon: ImageVector,
) {
    Temperature(
        title = "Temperatura",
        description = "Celsius, Fahrenheit e Kelvin.",
        icon = Icons.Filled.DeviceThermostat,
    ),
    Distance(
        title = "Distância",
        description = "Metros, quilômetros, milhas e pés.",
        icon = Icons.Filled.Straighten,
    ),
    Currency(
        title = "Moeda",
        description = "Câmbio com cotação em cache.",
        icon = Icons.Filled.AttachMoney,
    ),
    Mass(
        title = "Massa",
        description = "Gramas, quilos, libras e onças.",
        icon = Icons.Filled.Scale,
    ),
    Area(
        title = "Área",
        description = "m², km², hectares e pés².",
        icon = Icons.Filled.SquareFoot,
    ),
    Time(
        title = "Tempo",
        description = "Segundos, minutos, horas e dias.",
        icon = Icons.Filled.Schedule,
    ),
    Data(
        title = "Dados",
        description = "Bytes até terabytes (base 1024).",
        icon = Icons.Filled.DataUsage,
    ),
    Volume(
        title = "Volume",
        description = "mL, litros, xícaras e galões.",
        icon = Icons.Filled.WaterDrop,
    ),
    NumberSystem(
        title = "Sistema numérico",
        description = "Binário, octal, decimal e hexadecimal.",
        icon = Icons.Filled.Pin,
    ),
    Speed(
        title = "Velocidade",
        description = "km/h, m/s, mph e nós.",
        icon = Icons.Filled.Speed,
    ),
}
