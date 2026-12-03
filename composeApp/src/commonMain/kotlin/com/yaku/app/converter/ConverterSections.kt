package com.yaku.app.converter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun MeasureSection(category: ConverterCategory) {
    val units = remember(category) { unitsFor(category) }
    var amountInput by remember(category) { mutableStateOf("1") }
    var fromUnit by remember(category) { mutableStateOf(units.first()) }
    var toUnit by remember(category) { mutableStateOf(units.getOrElse(1) { units.first() }) }
    var fromExpanded by remember { mutableStateOf(false) }
    var toExpanded by remember { mutableStateOf(false) }

    val amount = amountInput.toDoubleOrNull()
    val result = if (amount != null) {
        convertMeasure(amount, fromUnit, toUnit).formatResult()
    } else {
        null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = amountInput,
            onValueChange = { amountInput = it },
            label = { Text("Valor") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            UnitDropdown(
                label = "De",
                selected = fromUnit,
                units = units,
                expanded = fromExpanded,
                onExpandedChange = { fromExpanded = it },
                onSelect = {
                    fromUnit = it
                    fromExpanded = false
                },
                modifier = Modifier.weight(1f),
            )
            UnitDropdown(
                label = "Para",
                selected = toUnit,
                units = units,
                expanded = toExpanded,
                onExpandedChange = { toExpanded = it },
                onSelect = {
                    toUnit = it
                    toExpanded = false
                },
                modifier = Modifier.weight(1f),
            )
        }
        ResultLine(
            text = when {
                amountInput.isBlank() -> "Preencha o valor"
                amount == null || result == null -> "Valor inválido"
                else -> "${amount.formatResult()} ${fromUnit.label} = $result ${toUnit.label}"
            },
            muted = result == null,
        )
    }
}

@Composable
internal fun TemperatureSection() {
    val units = remember { unitsFor(ConverterCategory.Temperature) }
    var amountInput by remember { mutableStateOf("0") }
    var fromUnit by remember { mutableStateOf(units[0]) }
    var toUnit by remember { mutableStateOf(units[1]) }
    var fromExpanded by remember { mutableStateOf(false) }
    var toExpanded by remember { mutableStateOf(false) }

    val amount = amountInput.toDoubleOrNull()
    val converted = if (amount != null) {
        convertTemperature(amount, fromUnit.id, toUnit.id)
    } else {
        null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = amountInput,
            onValueChange = { amountInput = it },
            label = { Text("Valor") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            UnitDropdown(
                label = "De",
                selected = fromUnit,
                units = units,
                expanded = fromExpanded,
                onExpandedChange = { fromExpanded = it },
                onSelect = {
                    fromUnit = it
                    fromExpanded = false
                },
                modifier = Modifier.weight(1f),
            )
            UnitDropdown(
                label = "Para",
                selected = toUnit,
                units = units,
                expanded = toExpanded,
                onExpandedChange = { toExpanded = it },
                onSelect = {
                    toUnit = it
                    toExpanded = false
                },
                modifier = Modifier.weight(1f),
            )
        }
        ResultLine(
            text = when {
                amountInput.isBlank() -> "Preencha o valor"
                amount == null || converted == null -> "Valor inválido"
                else -> {
                    "${amount.formatResult()} ${fromUnit.label} = ${converted.formatResult()} ${toUnit.label}"
                }
            },
            muted = converted == null,
        )
    }
}

@Composable
internal fun NumberSystemSection() {
    var amountInput by remember { mutableStateOf("10") }
    var fromBase by remember { mutableStateOf(numberSystemBases[2]) }
    var toBase by remember { mutableStateOf(numberSystemBases[3]) }
    var fromExpanded by remember { mutableStateOf(false) }
    var toExpanded by remember { mutableStateOf(false) }

    val converted = convertNumber(amountInput, fromBase.second, toBase.second)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = amountInput,
            onValueChange = { amountInput = it },
            label = { Text("Valor") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BaseDropdown(
                label = "De",
                selected = fromBase,
                expanded = fromExpanded,
                onExpandedChange = { fromExpanded = it },
                onSelect = {
                    fromBase = it
                    fromExpanded = false
                },
                modifier = Modifier.weight(1f),
            )
            BaseDropdown(
                label = "Para",
                selected = toBase,
                expanded = toExpanded,
                onExpandedChange = { toExpanded = it },
                onSelect = {
                    toBase = it
                    toExpanded = false
                },
                modifier = Modifier.weight(1f),
            )
        }
        ResultLine(
            text = when {
                amountInput.isBlank() -> "Preencha o valor"
                converted == null -> "Valor inválido para a base escolhida"
                else -> "${amountInput.trim()} (${fromBase.first}) = $converted (${toBase.first})"
            },
            muted = converted == null,
        )
    }
}
