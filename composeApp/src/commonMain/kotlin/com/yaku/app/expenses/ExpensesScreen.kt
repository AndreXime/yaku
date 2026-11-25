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
import com.yaku.app.data.YakuDatabase
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.ui.VerticalLazyContainer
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
    var amountInput by remember { mutableStateOf("") }
    var dateInput by remember { mutableStateOf("2026-11-24") }
    var categoryInput by remember { mutableStateOf("") }
    var entryType by remember { mutableStateOf(EntryType.Expense) }

    fun refresh() {
        entries = repository.getAll()
    }

    val balance = calculateBalance(entries)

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
                label = { Text("Valor") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        item {
            OutlinedTextField(
                value = dateInput,
                onValueChange = { dateInput = it },
                label = { Text("Data (AAAA-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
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
                QuietFilterChip(
                    selected = entryType == EntryType.Income,
                    onClick = { entryType = EntryType.Income },
                    label = "Entrada",
                )
                QuietFilterChip(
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
                    val amount = amountInput.toDoubleOrNull()
                    val category = categoryInput.trim()
                    val date = dateInput.trim()
                    if (amount == null || amount <= 0.0 || category.isEmpty() || date.isEmpty()) {
                        return@WashiPrimaryButton
                    }
                    repository.add(
                        ExpenseEntry(
                            amount = amount,
                            dateIso = date,
                            category = category,
                            type = entryType,
                        ),
                    )
                    amountInput = ""
                    categoryInput = ""
                    refresh()
                },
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
                    subtitle = "${entry.dateIso} · ${entry.type.label()}",
                    trailing = trailing,
                )
            }
        }
    }
}

@Composable
private fun QuietFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = YakuLacquer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = YakuLacquer,
        ),
    )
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