package com.yaku.app.contas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiSheetHeader
import kotlin.math.round

private enum class ContasSection {
    Percentage,
    Discount,
    Investment,
}

private enum class PercentageMode {
    Of,
    WhatPercent,
    Change,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContasScreen(modifier: Modifier = Modifier) {
    var section by remember { mutableStateOf(ContasSection.Percentage) }

    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        WashiSheetHeader(
            title = "Contas",
            subtitle = "Porcentagem, desconto e juros",
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ContasSection.entries.forEach { item ->
                FilterChip(
                    selected = section == item,
                    onClick = { section = item },
                    label = { Text(item.label()) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = YakuLacquer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }

        WashiHairline()

        when (section) {
            ContasSection.Percentage -> PercentageSection()
            ContasSection.Discount -> DiscountSection()
            ContasSection.Investment -> InvestmentSection()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PercentageSection() {
    var mode by remember { mutableStateOf(PercentageMode.Of) }
    var firstInput by remember { mutableStateOf("") }
    var secondInput by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Porcentagem",
            style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PercentageMode.entries.forEach { item ->
                FilterChip(
                    selected = mode == item,
                    onClick = {
                        mode = item
                        firstInput = ""
                        secondInput = ""
                    },
                    label = { Text(item.label()) },
                )
            }
        }
        OutlinedTextField(
            value = firstInput,
            onValueChange = { firstInput = it },
            label = { Text(mode.firstLabel()) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = secondInput,
            onValueChange = { secondInput = it },
            label = { Text(mode.secondLabel()) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Text(
            text = percentageResultText(mode, firstInput, secondInput),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = FontFamily.Monospace,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun DiscountSection() {
    var originalInput by remember { mutableStateOf("") }
    var percentInput by remember { mutableStateOf("") }

    val original = originalInput.toDoubleOrNull()
    val percent = percentInput.toDoubleOrNull()
    val result = if (original != null && percent != null) {
        applyDiscount(original, percent)
    } else {
        null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Desconto",
            style = MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
            value = originalInput,
            onValueChange = { originalInput = it },
            label = { Text("Preço original") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = percentInput,
            onValueChange = { percentInput = it },
            label = { Text("Desconto (%)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        when {
            originalInput.isBlank() || percentInput.isBlank() -> {
                MutedResult("Preencha os campos")
            }
            result == null -> {
                MutedResult("Valores inválidos")
            }
            else -> {
                Text(
                    text = "Desconto: R$ ${result.discountAmount.formatMoney()}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                    ),
                )
                Text(
                    text = "Preço final: R$ ${result.finalPrice.formatMoney()}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = FontFamily.Monospace,
                    ),
                )
            }
        }
    }
}

@Composable
private fun InvestmentSection() {
    var principalInput by remember { mutableStateOf("") }
    var rateInput by remember { mutableStateOf("") }
    var yearsInput by remember { mutableStateOf("") }
    var monthsInput by remember { mutableStateOf("") }

    val principal = principalInput.toDoubleOrNull()
    val rate = rateInput.toDoubleOrNull()
    val years = yearsInput.toIntOrNull()
    val months = monthsInput.toIntOrNull()
    val result = if (
        principal != null &&
        rate != null &&
        years != null &&
        months != null
    ) {
        compoundInvestment(principal, rate, years, months)
    } else {
        null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Investimento",
            style = MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
            value = principalInput,
            onValueChange = { principalInput = it },
            label = { Text("Investimento total") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = rateInput,
            onValueChange = { rateInput = it },
            label = { Text("Taxa de juros (% a.a.)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = yearsInput,
            onValueChange = { yearsInput = it },
            label = { Text("Anos") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = monthsInput,
            onValueChange = { monthsInput = it },
            label = { Text("Meses") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        when {
            principalInput.isBlank() ||
                rateInput.isBlank() ||
                yearsInput.isBlank() ||
                monthsInput.isBlank() -> {
                MutedResult("Preencha os campos")
            }
            result == null -> {
                MutedResult("Valores inválidos")
            }
            else -> {
                Text(
                    text = "Montante: R$ ${result.finalAmount.formatMoney()}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = FontFamily.Monospace,
                    ),
                )
                Text(
                    text = "Juros: R$ ${result.interestEarned.formatMoney()}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                    ),
                )
            }
        }
    }
}

@Composable
private fun MutedResult(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

private fun percentageResultText(
    mode: PercentageMode,
    firstInput: String,
    secondInput: String,
): String {
    if (firstInput.isBlank() || secondInput.isBlank()) {
        return "Preencha os campos"
    }
    val first = firstInput.toDoubleOrNull()
    val second = secondInput.toDoubleOrNull()
    if (first == null || second == null) {
        return "Valores inválidos"
    }
    return when (mode) {
        PercentageMode.Of -> {
            val value = percentOf(first, second)
            "Resultado: ${value.formatMoney()}"
        }
        PercentageMode.WhatPercent -> {
            val value = whatPercent(first, second) ?: return "Divisão por zero"
            "${value.formatPercent()}%"
        }
        PercentageMode.Change -> {
            val value = percentChange(first, second) ?: return "Valor inicial inválido"
            "Variação: ${value.formatPercent()}%"
        }
    }
}

private fun ContasSection.label(): String = when (this) {
    ContasSection.Percentage -> "Porcentagem"
    ContasSection.Discount -> "Desconto"
    ContasSection.Investment -> "Investimento"
}

private fun PercentageMode.label(): String = when (this) {
    PercentageMode.Of -> "X% de Y"
    PercentageMode.WhatPercent -> "Quanto %"
    PercentageMode.Change -> "Variação"
}

private fun PercentageMode.firstLabel(): String = when (this) {
    PercentageMode.Of -> "Porcentagem (%)"
    PercentageMode.WhatPercent -> "Parte"
    PercentageMode.Change -> "Valor inicial"
}

private fun PercentageMode.secondLabel(): String = when (this) {
    PercentageMode.Of -> "Valor"
    PercentageMode.WhatPercent -> "Total"
    PercentageMode.Change -> "Valor final"
}

private fun Double.formatMoney(): String {
    val cents = round(this * 100.0).toLong()
    val whole = cents / 100
    val fraction = (cents % 100).toString().padStart(2, '0')
    return "$whole,$fraction"
}

private fun Double.formatPercent(): String {
    val cents = round(this * 100.0).toLong()
    val whole = cents / 100
    val fraction = (cents % 100).toString().padStart(2, '0')
    return "$whole,$fraction"
}