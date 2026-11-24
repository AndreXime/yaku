package com.everyday.app.converter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.everyday.app.data.EverydayDatabase
import com.everyday.app.ui.QuietCard

private enum class CurrencyRateState {
    Loading,
    Ready,
    Error,
}

@Composable
fun ConverterScreen(
    database: EverydayDatabase,
    modifier: Modifier = Modifier,
) {
    val exchangeClient = remember { ExchangeRateClient() }
    val repository = remember(database, exchangeClient) {
        ExchangeRateRepository(database, exchangeClient)
    }
    DisposableEffect(Unit) {
        onDispose { exchangeClient.close() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TemperatureSection()
        DistanceSection()
        CurrencySection(repository = repository)
    }
}

@Composable
private fun TemperatureSection() {
    var celsiusInput by remember { mutableStateOf("0") }
    var fahrenheitInput by remember { mutableStateOf("32") }

    QuietCard {
        Text(
            text = "Temperatura",
            style = MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
            value = celsiusInput,
            onValueChange = { value ->
                celsiusInput = value
                value.toDoubleOrNull()?.let { celsius ->
                    fahrenheitInput = celsiusToFahrenheit(celsius).formatResult()
                }
            },
            label = { Text("Celsius") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = fahrenheitInput,
            onValueChange = { value ->
                fahrenheitInput = value
                value.toDoubleOrNull()?.let { fahrenheit ->
                    celsiusInput = fahrenheitToCelsius(fahrenheit).formatResult()
                }
            },
            label = { Text("Fahrenheit") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
    }
}

@Composable
private fun DistanceSection() {
    var kmInput by remember { mutableStateOf("1") }
    var milesInput by remember { mutableStateOf(kilometersToMiles(1.0).formatResult()) }

    QuietCard {
        Text(
            text = "Distância",
            style = MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
            value = kmInput,
            onValueChange = { value ->
                kmInput = value
                value.toDoubleOrNull()?.let { km ->
                    milesInput = kilometersToMiles(km).formatResult()
                }
            },
            label = { Text("Quilômetros") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = milesInput,
            onValueChange = { value ->
                milesInput = value
                value.toDoubleOrNull()?.let { miles ->
                    kmInput = milesToKilometers(miles).formatResult()
                }
            },
            label = { Text("Milhas") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencySection(repository: ExchangeRateRepository) {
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
            repository.ensureRatesFresh()
            state = CurrencyRateState.Ready
            statusText = "Cotação em cache (válida por até 12h)."
            cacheRevision += 1
        } catch (_: Exception) {
            val hasCache = repository.cachedAtOrNull() != null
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
        val converted = repository.convert(amount, fromCurrency, toCurrency)
        resultText = if (converted == null) {
            "Cotação indisponível para este par."
        } else {
            "${amount.formatResult()} $fromCurrency = ${converted.formatResult()} $toCurrency"
        }
    }

    QuietCard {
        Text(
            text = "Moeda",
            style = MaterialTheme.typography.titleMedium,
        )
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
            Text(
                text = resultText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencyDropdown(
    label: String,
    selected: String,
    expanded: Boolean,
    currencies: List<String>,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            currencies.forEach { currency ->
                DropdownMenuItem(
                    text = { Text(currency) },
                    onClick = { onSelect(currency) },
                )
            }
        }
    }
}

private fun Double.formatResult(): String =
    ((this * 10000).toLong() / 10000.0).toString()
