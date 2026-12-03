package com.yaku.app.expenses

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.yaku.app.ui.rememberQuery
import com.yaku.app.ui.VerticalLazyContainer
import com.yaku.app.ui.WashiConfirmDialog
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiListRow
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton

@Composable
fun ExpensesScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    val repository = remember(database) { ExpenseRepository(database) }
    val entriesQuery = rememberQuery(emptyList()) { repository.getAll() }
    val entries = entriesQuery.value
    var monthFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var amountInput by rememberSaveable { mutableStateOf("") }
    var dateInput by rememberSaveable { mutableStateOf(formatIsoDateBr(localIsoDate())) }
    var categoryInput by rememberSaveable { mutableStateOf("") }
    var entryType by rememberSaveable { mutableStateOf(EntryType.Expense) }
    var confirmingDelete by remember { mutableStateOf(false) }

    fun refresh() = entriesQuery.refresh()

    fun resetForm() {
        editingId = null
        amountInput = ""
        categoryInput = ""
        dateInput = formatIsoDateBr(localIsoDate())
    }

    fun startEditing(entry: ExpenseEntry) {
        editingId = entry.id
        amountInput = formatCents(entry.amountCents, thousandsSeparator = false)
        dateInput = formatIsoDateBr(entry.dateIso)
        categoryInput = entry.category
        entryType = entry.type
    }

    val months = availableMonths(entries)
    val activeMonth = monthFilter?.takeIf { it in months }
    val visibleEntries = filterByMonth(entries, activeMonth)
    val balanceCents = calculateBalanceCents(visibleEntries)
    val expenseTotals = totalsByCategory(visibleEntries, EntryType.Expense)
    val incomeTotals = totalsByCategory(visibleEntries, EntryType.Income)

    val amountCents = parseMoneyCents(amountInput)
    val dateIso = parseDateBrToIso(dateInput)
    val amountInvalid = amountInput.isNotBlank() && amountCents == null
    val editing = entries.firstOrNull { it.id == editingId }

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
                    text = activeMonth?.let { "Saldo de ${formatMonthBr(it)}" } ?: "Saldo atual",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatBrl(balanceCents),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Monospace,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
        if (months.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WashiFilterChip(
                        selected = activeMonth == null,
                        onClick = { monthFilter = null },
                        label = "Todos",
                    )
                    months.forEach { month ->
                        WashiFilterChip(
                            selected = activeMonth == month,
                            onClick = { monthFilter = month },
                            label = formatMonthBr(month),
                        )
                    }
                }
            }
        }
        if (expenseTotals.isNotEmpty()) {
            item { CategoryTotalsSection(title = "Saídas por categoria", totals = expenseTotals) }
        }
        if (incomeTotals.isNotEmpty()) {
            item { CategoryTotalsSection(title = "Entradas por categoria", totals = incomeTotals) }
        }
        item { WashiHairline() }
        item {
            Text(
                text = if (editing == null) "Novo lançamento" else "Editar lançamento",
                style = MaterialTheme.typography.titleMedium,
            )
        }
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
                text = if (editing == null) "Salvar lançamento" else "Salvar alterações",
                onClick = {
                    if (amountCents != null && dateIso != null) {
                        val entry = ExpenseEntry(
                            id = editing?.id ?: 0L,
                            amountCents = amountCents,
                            dateIso = dateIso,
                            category = categoryInput.trim(),
                            type = entryType,
                        )
                        if (editing == null) repository.add(entry) else repository.update(entry)
                        resetForm()
                        refresh()
                    }
                },
                enabled = amountCents != null && dateIso != null && categoryInput.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (editing != null) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WashiTextButton(
                        text = "Cancelar edição",
                        onClick = ::resetForm,
                        modifier = Modifier.weight(1f),
                        lacquer = false,
                    )
                    WashiTextButton(
                        text = "Excluir lançamento",
                        onClick = { confirmingDelete = true },
                        modifier = Modifier.weight(1f),
                        lacquer = true,
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Lançamentos",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        if (visibleEntries.isEmpty()) {
            if (entriesQuery.isLoaded) item {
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
            item {
                Text(
                    text = "Toque em um lançamento para editar ou excluir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(visibleEntries, key = { it.id }) { entry ->
                val sign = if (entry.type == EntryType.Income) "+" else "-"
                WashiListRow(
                    title = entry.category,
                    subtitle = "${formatIsoDateBr(entry.dateIso)} · ${entry.type.label()}",
                    trailing = "$sign${formatBrl(entry.amountCents)}",
                    onClick = { startEditing(entry) },
                )
            }
        }
    }

    val entryToDelete = editing
    if (confirmingDelete && entryToDelete != null) {
        WashiConfirmDialog(
            title = "Excluir lançamento?",
            message = "${entryToDelete.category}, ${formatBrl(entryToDelete.amountCents)}. " +
                "Essa ação não pode ser desfeita.",
            confirmLabel = "Excluir",
            onConfirm = {
                repository.delete(entryToDelete.id)
                confirmingDelete = false
                resetForm()
                refresh()
            },
            onDismiss = { confirmingDelete = false },
        )
    }
}

@Composable
private fun CategoryTotalsSection(title: String, totals: List<CategoryTotal>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        totals.forEach { total ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = total.category,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatBrl(total.cents),
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                )
            }
        }
    }
}

private fun EntryType.label(): String = when (this) {
    EntryType.Income -> "Entrada"
    EntryType.Expense -> "Saída"
}
