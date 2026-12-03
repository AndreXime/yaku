package com.yaku.app.converter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class CurrencyRateState {
    Loading,
    Ready,
    Error,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CurrencySection(repository: ExchangeRateRepository) {
    val currencies = ExchangeRateRepository.SupportedCurrencies
    var amountInput by remember { mutableStateOf("1") }
    var fromCurrency by remember { mutableStateOf("USD") }
    var toCurrency by remember { mutableStateOf("BRL") }
    var fromExpanded by remember { mutableStateOf(false) }
    var toExpanded by remember { mutableStateOf(false) }
    var state by remember { mutableStateOf(CurrencyRateState.Loading) }
    var statusText by remember { mutableStateOf("Atualizando cotações…") }
    var resultText by remember { mutableStateOf("") }
    var cacheRevision by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        state = CurrencyRateState.Loading
        statusText = "Atualizando cotações…"
        try {
            withContext(Dispatchers.IO) { repository.ensureRatesFresh() }
            state = CurrencyRateState.Ready
            statusText = "Cotação em cache (válida por até 12h)."
            cacheRevision += 1
        } catch (_: Exception) {
            val hasCache = withContext(Dispatchers.IO) { repository.cachedAtOrNull() } != null
            if (hasCache) {
                state = CurrencyRateState.Ready
                statusText = "Sem rede. Usando última cotação salva."
                cacheRevision += 1
            } else {
                state = CurrencyRateState.Error
                statusText = "Não foi possível obter a cotação. Verifique a conexão."
            }
        }
    }

    LaunchedEffect(amountInput, fromCurrency, toCurrency, cacheRevision, state) {
        if (state == CurrencyRateState.Loading) {
            resultText = ""
            return@LaunchedEffect
        }
        val amount = amountInput.toDoubleOrNull()
        if (amount == null) {
            resultText = "Informe um valor numérico válido."
            return@LaunchedEffect
        }
        val converted = withContext(Dispatchers.IO) { repository.convert(amount, fromCurrency, toCurrency) }
        resultText = if (converted == null) {
            "Cotação indisponível para este par."
        } else {
            "${amount.formatResult()} $fromCurrency = ${converted.formatResult()} $toCurrency"
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = statusText,
            style = MaterialTheme.typography.bodyMedium,
            color = when (state) {
                CurrencyRateState.Error -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        OutlinedTextField(
            value = amountInput,
            onValueChange = { amountInput = it },
            label = { Text("Valor") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CurrencyDropdown(
                label = "De",
                selected = fromCurrency,
                expanded = fromExpanded,
                currencies = currencies,
                onExpandedChange = { fromExpanded = it },
                onSelect = {
                    fromCurrency = it
                    fromExpanded = false
                },
                modifier = Modifier.weight(1f),
            )
            CurrencyDropdown(
                label = "Para",
                selected = toCurrency,
                expanded = toExpanded,
                currencies = currencies,
                onExpandedChange = { toExpanded = it },
                onSelect = {
                    toCurrency = it
                    toExpanded = false
                },
                modifier = Modifier.weight(1f),
            )
        }
        if (resultText.isNotEmpty()) {
            ResultLine(text = resultText, muted = false)
        }
    }
}
