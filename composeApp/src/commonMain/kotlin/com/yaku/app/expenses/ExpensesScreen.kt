package com.yaku.app.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.platform.formatIsoDateBr
import com.yaku.app.platform.localIsoDate
import com.yaku.app.platform.parseDateBrToIso
import com.yaku.app.ui.VerticalLazyContainer
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiListRow
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import kotlin.math.round

@Composable
fun ExpensesScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    val repository = remember(database) { ExpenseRepository(database) }
    var entries by remember { mutableStateOf(repository.getAll()) }
    var amountInput by rememberSaveable { mutableStateOf("") }
    var dateInput by rememberSaveable { mutableStateOf(formatIsoDateBr(localIsoDate())) }
    var categoryInput by rememberSaveable { mutableStateOf("") }
    var entryType by rememberSaveable { mutableStateOf(EntryType.Expense) }

    fun refresh() {
        entries = repository.getAll()
    }

    val balance = calculateBalance(entries)
    val amount = parseMoneyInput(amountInput)
    val dateIso = parseDateBrToIso(dateInput)
    val amountInvalid = amountInput.isNotBlank() && amount == null

    VerticalLazyContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            WashiSheetHeader(
                title = "Gastos",
                subtitle = "Entradas e saídas do dia a dia",
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Saldo atual",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "R$ ${balance.formatMoney()}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Monospace,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
        item { WashiHairline() }
        item {
            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it },
                label = { Text("Valor (ex.: 12,50)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = amountInvalid,
                supportingText = if (amountInvalid) {
                    { Text("Valor inválido. Use números, como 12,50.") }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        }
        item {
            OutlinedTextField(
                value = dateInput,
                onValueChange = { dateInput = it.take(10) },
                label = { Text("Data (dd/mm/aaaa)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = dateIso == null,
                supportingText = if (dateIso == null) {
                    { Text("Data inválida. Use dd/mm/aaaa.") }
                } else {
                    null
                },
            )
        }
        item {
            OutlinedTextField(
                value = categoryInput,
                onValueChange = { categoryInput = it },
                label = { Text("Categoria") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WashiFilterChip(
                    selected = entryType == EntryType.Income,
                    onClick = { entryType = EntryType.Income },
                    label = "Entrada",
                )
                WashiFilterChip(
                    selected = entryType == EntryType.Expense,
                    onClick = { entryType = EntryType.Expense },
                    label = "Saída",
                )
            }
        }
        item {
            WashiPrimaryButton(
                text = "Salvar lançamento",
                onClick = {
                    if (amount != null && dateIso != null) {
                        repository.add(
                            ExpenseEntry(
                                amount = amount,
                                dateIso = dateIso,
                                category = categoryInput.trim(),
                                type = entryType,
                            ),
                        )
                        amountInput = ""
                        categoryInput = ""
                        refresh()
                    }
                },
                enabled = amount != null && dateIso != null && categoryInput.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Lançamentos",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        if (entries.isEmpty()) {
            item {
                Text(
                    text = "Nenhum lançamento",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "Registre uma entrada ou saída para ver o saldo evoluir.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(entries, key = { it.id }) { entry ->
                val trailing = "${if (entry.type == EntryType.Income) "+" else "-"}R$ ${entry.amount.formatMoney()}"
                WashiListRow(
                    title = entry.category,
                    subtitle = "${formatIsoDateBr(entry.dateIso)} · ${entry.type.label()}",
                    trailing = trailing,
                )
            }
        }
    }
}

private fun EntryType.label(): String = when (this) {
    EntryType.Income -> "Entrada"
    EntryType.Expense -> "Saída"
}

private fun Double.formatMoney(): String {
    val cents = round(this * 100.0).toLong()
    val whole = cents / 100
    val fraction = (cents % 100).toString().padStart(2, '0')
    return "$whole,$fraction"
}