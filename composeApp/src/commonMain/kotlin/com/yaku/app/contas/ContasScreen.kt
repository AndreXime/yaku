package com.yaku.app.contas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiSheetHeader
import kotlin.math.round

private enum class ContasSection {
    Percentage,
    Investment,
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
            subtitle = "Porcentagem e juros",
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ContasSection.entries.forEach { item ->
                WashiFilterChip(
                    selected = section == item,
                    onClick = { section = item },
                    label = item.label(),
                )
            }
        }

        WashiHairline()

        when (section) {
            ContasSection.Percentage -> PercentageSection()
            ContasSection.Investment -> InvestmentSection()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PercentageSection() {
    var percentOfPercent by remember { mutableStateOf("") }
    var percentOfValue by remember { mutableStateOf("") }

    var whatPart by remember { mutableStateOf("") }
    var whatWhole by remember { mutableStateOf("") }

    var increaseFrom by remember { mutableStateOf("") }
    var increaseTo by remember { mutableStateOf("") }

    var decreaseFrom by remember { mutableStateOf("") }
    var decreaseTo by remember { mutableStateOf("") }

    var growValue by remember { mutableStateOf("") }
    var growPercent by remember { mutableStateOf("") }

    var shrinkValue by remember { mutableStateOf("") }
    var shrinkPercent by remember { mutableStateOf("") }

    var reverseUpPercent by remember { mutableStateOf("") }
    var reverseUpFinal by remember { mutableStateOf("") }

    var reverseDownPercent by remember { mutableStateOf("") }
    var reverseDownFinal by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(
            text = "Porcentagem",
            style = MaterialTheme.typography.titleMedium,
        )

        PhraseBlock(
            result = twoNumberResult(percentOfPercent, percentOfValue) { percent, value ->
                formatNumber(percentOf(percent, value))
            },
        ) {
            PhraseText("Quanto é")
            InlineNumberField(
                value = percentOfPercent,
                onValueChange = { percentOfPercent = it },
                placeholder = "porcentagem",
            )
            PhraseText("%")
            PhraseText("de")
            InlineNumberField(
                value = percentOfValue,
                onValueChange = { percentOfValue = it },
                placeholder = "valor",
            )
            PhraseText("?")
        }

        WashiHairline()

        PhraseBlock(
            result = twoNumberResult(whatPart, whatWhole) { part, whole ->
                val value = whatPercent(part, whole) ?: return@twoNumberResult null
                "${formatNumber(value)}%"
            },
        ) {
            PhraseText("O valor")
            InlineNumberField(
                value = whatPart,
                onValueChange = { whatPart = it },
                placeholder = "valor",
            )
            PhraseText("é qual porcentagem de")
            InlineNumberField(
                value = whatWhole,
                onValueChange = { whatWhole = it },
                placeholder = "valor",
            )
            PhraseText("?")
        }

        WashiHairline()

        PhraseBlock(
            result = twoNumberResult(increaseFrom, increaseTo) { from, to ->
                val value = percentIncrease(from, to) ?: return@twoNumberResult null
                "${formatNumber(value)}%"
            },
        ) {
            PhraseText("Um valor de")
            InlineNumberField(
                value = increaseFrom,
                onValueChange = { increaseFrom = it },
                placeholder = "valor",
            )
            PhraseText("que AUMENTOU para")
            InlineNumberField(
                value = increaseTo,
                onValueChange = { increaseTo = it },
                placeholder = "valor",
            )
            PhraseText("Qual foi o aumento percentual?")
        }

        WashiHairline()

        PhraseBlock(
            result = twoNumberResult(decreaseFrom, decreaseTo) { from, to ->
                val value = percentDecrease(from, to) ?: return@twoNumberResult null
                "${formatNumber(value)}%"
            },
        ) {
            PhraseText("Um valor de")
            InlineNumberField(
                value = decreaseFrom,
                onValueChange = { decreaseFrom = it },
                placeholder = "valor",
            )
            PhraseText("que DIMINUIU para")
            InlineNumberField(
                value = decreaseTo,
                onValueChange = { decreaseTo = it },
                placeholder = "valor",
            )
            PhraseText("Qual foi a diminuição percentual?")
        }

        WashiHairline()

        PhraseBlock(
            result = twoNumberResult(growValue, growPercent) { value, percent ->
                formatNumber(applyPercentIncrease(value, percent))
            },
        ) {
            PhraseText("Tenho um valor de")
            InlineNumberField(
                value = growValue,
                onValueChange = { growValue = it },
                placeholder = "valor",
            )
            PhraseText("e quero AUMENTAR")
            InlineNumberField(
                value = growPercent,
                onValueChange = { growPercent = it },
                placeholder = "porcentagem",
            )
            PhraseText("%")
            PhraseText("Qual é o resultado?")
        }

        WashiHairline()

        PhraseBlock(
            result = twoNumberResult(shrinkValue, shrinkPercent) { value, percent ->
                formatNumber(applyPercentDecrease(value, percent))
            },
        ) {
            PhraseText("Tenho um valor de")
            InlineNumberField(
                value = shrinkValue,
                onValueChange = { shrinkValue = it },
                placeholder = "valor",
            )
            PhraseText("e quero DIMINUIR")
            InlineNumberField(
                value = shrinkPercent,
                onValueChange = { shrinkPercent = it },
                placeholder = "porcentagem",
            )
            PhraseText("%")
            PhraseText("Qual é o resultado?")
        }

        WashiHairline()

        PhraseBlock(
            result = twoNumberResult(reverseUpPercent, reverseUpFinal) { percent, finalValue ->
                val value = initialBeforeIncrease(finalValue, percent)
                    ?: return@twoNumberResult null
                formatNumber(value)
            },
        ) {
            PhraseText("Tenho um valor inicial que AUMENTOU em")
            InlineNumberField(
                value = reverseUpPercent,
                onValueChange = { reverseUpPercent = it },
                placeholder = "porcentagem",
            )
            PhraseText("%")
            PhraseText("e passou para")
            InlineNumberField(
                value = reverseUpFinal,
                onValueChange = { reverseUpFinal = it },
                placeholder = "valor",
            )
            PhraseText("Qual é o valor inicial?")
        }

        WashiHairline()

        PhraseBlock(
            result = twoNumberResult(reverseDownPercent, reverseDownFinal) { percent, finalValue ->
                val value = initialBeforeDecrease(finalValue, percent)
                    ?: return@twoNumberResult null
                formatNumber(value)
            },
        ) {
            PhraseText("Tenho um valor inicial que DIMINUIU em")
            InlineNumberField(
                value = reverseDownPercent,
                onValueChange = { reverseDownPercent = it },
                placeholder = "porcentagem",
            )
            PhraseText("%")
            PhraseText("e passou para")
            InlineNumberField(
                value = reverseDownFinal,
                onValueChange = { reverseDownFinal = it },
                placeholder = "valor",
            )
            PhraseText("Qual é o valor inicial?")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhraseBlock(
    result: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            content()
        }
        Text(
            text = result,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
            ),
            color = if (result == "Preencha os campos" || result == "Valores inválidos") {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

@Composable
private fun PhraseText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
private fun InlineNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        modifier = Modifier.width(120.dp),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = FontFamily.Monospace,
        ),
    )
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

private fun twoNumberResult(
    firstInput: String,
    secondInput: String,
    compute: (Double, Double) -> String?,
): String {
    if (firstInput.isBlank() || secondInput.isBlank()) {
        return "Preencha os campos"
    }
    val first = firstInput.toDoubleOrNull()
    val second = secondInput.toDoubleOrNull()
    if (first == null || second == null) {
        return "Valores inválidos"
    }
    return compute(first, second) ?: "Valores inválidos"
}

private fun ContasSection.label(): String = when (this) {
    ContasSection.Percentage -> "Porcentagem"
    ContasSection.Investment -> "Investimento"
}

private fun formatNumber(value: Double): String {
    val cents = round(value * 100.0).toLong()
    val whole = cents / 100
    val fraction = kotlin.math.abs(cents % 100).toString().padStart(2, '0')
    return "$whole,$fraction"
}

private fun Double.formatMoney(): String = formatNumber(this)
