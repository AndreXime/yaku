package com.everyday.app.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import com.everyday.app.data.EverydayDatabase
import com.everyday.app.ui.QuietCard
import com.everyday.app.ui.VerticalLazyContainer
import kotlin.math.round

@Composable
fun ExpensesScreen(
    database: EverydayDatabase,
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
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            QuietCard {
                Text(
                    text = "Saldo atual",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "R$ ${balance.formatMoney()}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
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
            Button(
                onClick = {
                    val amount = amountInput.toDoubleOrNull()
                    val category = categoryInput.trim()
                    val date = dateInput.trim()
                    if (amount == null || amount <= 0.0 || category.isEmpty() || date.isEmpty()) {
                        return@Button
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text("Salvar lançamento")
            }
        }

        if (entries.isEmpty()) {
            item {
                QuietCard {
                    Text(
                        text = "Nenhum lançamento",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Registre uma entrada ou saída para ver o saldo evoluir.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(entries, key = { it.id }) { entry ->
                QuietCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.category,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${entry.dateIso} · ${entry.type.label()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "${if (entry.type == EntryType.Income) "+" else "-"}R$ ${entry.amount.formatMoney()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (entry.type == EntryType.Income) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                        )
                    }
                }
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
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = MaterialTheme.colorScheme.primary,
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
