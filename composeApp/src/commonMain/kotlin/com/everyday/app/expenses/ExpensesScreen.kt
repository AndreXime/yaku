package com.everyday.app.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Saldo: R$ ${balance.formatMoney()}",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )

        OutlinedTextField(
            value = amountInput,
            onValueChange = { amountInput = it },
            label = { Text("Valor") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = dateInput,
            onValueChange = { dateInput = it },
            label = { Text("Data (AAAA-MM-DD)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = categoryInput,
            onValueChange = { categoryInput = it },
            label = { Text("Categoria") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = entryType == EntryType.Income,
                onClick = { entryType = EntryType.Income },
                label = { Text("Entrada") },
            )
            FilterChip(
                selected = entryType == EntryType.Expense,
                onClick = { entryType = EntryType.Expense },
                label = { Text("Saída") },
            )
        }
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
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Salvar lançamento")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(entries, key = { it.id }) { entry ->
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
