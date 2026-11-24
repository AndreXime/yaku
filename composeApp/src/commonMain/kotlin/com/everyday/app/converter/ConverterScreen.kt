package com.everyday.app.converter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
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
    var selected by remember { mutableStateOf<ConverterCategory?>(null) }
    val exchangeClient = remember { ExchangeRateClient() }
    val repository = remember(database, exchangeClient) {
        ExchangeRateRepository(database, exchangeClient)
    }
    DisposableEffect(Unit) {
        onDispose { exchangeClient.close() }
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
        if (useGrid) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(ConverterCategory.entries) { category ->
                    ConverterCategoryCard(category = category, onOpen = onOpen)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(ConverterCategory.entries) { category ->
                    ConverterCategoryCard(category = category, onOpen = onOpen)
                }
            }
        }
    }
}

@Composable
private fun ConverterCategoryCard(
    category: ConverterCategory,
    onOpen: (ConverterCategory) -> Unit,
) {
    QuietCard(onClick = { onOpen(category) }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = category.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
            )
            Text(text = "Categorias")
        }
        Text(
            text = category.title,
            style = MaterialTheme.typography.headlineSmall,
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

    QuietCard {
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

    QuietCard {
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

    QuietCard {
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

    QuietCard {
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
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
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
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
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

private fun Double.formatResult(): String {
    val scaled = (this * 1_000_000.0).toLong() / 1_000_000.0
    return if (scaled == scaled.toLong().toDouble()) {
        scaled.toLong().toString()
    } else {
        scaled.toString()
    }
}
