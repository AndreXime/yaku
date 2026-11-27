package com.yaku.app.converter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiBackLink
import com.yaku.app.ui.WashiIndexRow
import com.yaku.app.ui.WashiSheetHeader

private enum class CurrencyRateState {
    Loading,
    Ready,
    Error,
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ConverterScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    var selected by remember { mutableStateOf<ConverterCategory?>(null) }
    val exchangeClient = remember { ExchangeRateClient() }
    val repository = remember(database, exchangeClient) {
        ExchangeRateRepository(database, exchangeClient)
    }
    DisposableEffect(Unit) {
        onDispose { exchangeClient.close() }
    }
    BackHandler(enabled = selected != null) {
        selected = null
    }

    when (val category = selected) {
        null -> ConverterHub(
            onOpen = { selected = it },
            modifier = modifier,
        )
        else -> ConverterDetail(
            category = category,
            repository = repository,
            onBack = { selected = null },
            modifier = modifier,
        )
    }
}

@Composable
private fun ConverterHub(
    onOpen: (ConverterCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useGrid = maxWidth >= 840.dp
        val categories = ConverterCategory.entries
        VerticalScrollContainer(
            modifier = Modifier.fillMaxSize(),
            contentPadding = if (useGrid) {
                PaddingValues(horizontal = 28.dp, vertical = 24.dp)
            } else {
                PaddingValues(24.dp)
            },
            verticalArrangement = Arrangement.Top,
        ) {
            if (useGrid) {
                WashiBackLink()
            } else {
                WashiSheetHeader(
                    title = "Conversor",
                    subtitle = "Unidades, moeda e bases",
                )
            }
            if (useGrid) {
                categories.chunked(2).forEach { rowCategories ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(40.dp),
                    ) {
                        rowCategories.forEach { category ->
                            WashiIndexRow(
                                title = category.title,
                                subtitle = category.description,
                                icon = category.icon,
                                onClick = { onOpen(category) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowCategories.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                categories.forEach { category ->
                    WashiIndexRow(
                        title = category.title,
                        subtitle = category.description,
                        icon = category.icon,
                        onClick = { onOpen(category) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ConverterDetail(
    category: ConverterCategory,
    repository: ExchangeRateRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = category.title,
            subtitle = category.description,
            backLabel = "Voltar para conversor",
            onBack = onBack,
        )
        when (category) {
            ConverterCategory.Currency -> CurrencySection(repository = repository)
            ConverterCategory.NumberSystem -> NumberSystemSection()
            ConverterCategory.Temperature -> TemperatureSection()
            else -> MeasureSection(category = category)
        }
    }
}

@Composable
private fun MeasureSection(category: ConverterCategory) {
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
                result == null -> "Valor inválido"
                else -> "${amount!!.formatResult()} ${fromUnit.label} = $result ${toUnit.label}"
            },
            muted = result == null,
        )
    }
}

@Composable
private fun TemperatureSection() {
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
                converted == null -> "Valor inválido"
                else -> {
                    "${amount!!.formatResult()} ${fromUnit.label} = ${converted.formatResult()} ${toUnit.label}"
                }
            },
            muted = converted == null,
        )
    }
}

@Composable
private fun NumberSystemSection() {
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

@Composable
private fun ResultLine(text: String, muted: Boolean) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = if (muted) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurface
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitDropdown(
    label: String,
    selected: MeasureUnit,
    units: List<MeasureUnit>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (MeasureUnit) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selected.label,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            units.forEach { unit ->
                DropdownMenuItem(
                    text = { Text(unit.label) },
                    onClick = { onSelect(unit) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BaseDropdown(
    label: String,
    selected: Pair<String, Int>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (Pair<String, Int>) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selected.first,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            numberSystemBases.forEach { base ->
                DropdownMenuItem(
                    text = { Text(base.first) },
                    onClick = { onSelect(base) },
                )
            }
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
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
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

private fun Double.formatResult(): String {
    val scaled = (this * 1_000_000.0).toLong() / 1_000_000.0
    return if (scaled == scaled.toLong().toDouble()) {
        scaled.toLong().toString()
    } else {
        scaled.toString()
    }
}
