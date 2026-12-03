package com.yaku.app.catalog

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.platform.matchesSearch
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
fun CatalogScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    val repository = remember(database) { CatalogRepository(database) }
    val itemsQuery = rememberQuery(emptyList()) { repository.getAll() }
    val items = itemsQuery.value
    var filter by rememberSaveable { mutableStateOf<CatalogStatus?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(CatalogStatus.WantTo) }
    var ratingDraft by rememberSaveable { mutableStateOf("") }
    var completingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editRating by rememberSaveable { mutableStateOf("") }
    var confirmingDelete by remember { mutableStateOf(false) }

    fun refresh() = itemsQuery.refresh()

    fun resetForm() {
        editingId = null
        title = ""
        category = ""
        status = CatalogStatus.WantTo
        editRating = ""
    }

    fun startEditing(item: CatalogItem) {
        editingId = item.id
        title = item.title
        category = item.category
        status = item.status
        editRating = item.rating?.toString().orEmpty()
    }

    val visibleItems = items.filter { item ->
        (filter == null || item.status == filter) &&
            matchesSearch(query, item.title, displayCatalogCategory(item.category))
    }
    val editing = items.firstOrNull { it.id == editingId }
    val editRatingValue = editRating.toIntOrNull()?.takeIf { it in 1..5 }
    val editRatingInvalid = status == CatalogStatus.Done && editRating.isNotEmpty() && editRatingValue == null

    VerticalLazyContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            WashiSheetHeader(
                title = "Catálogo",
                subtitle = "Qualquer coisa para acompanhar",
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WashiFilterChip(
                    selected = filter == null,
                    onClick = { filter = null },
                    label = "Todos",
                )
                CatalogStatus.entries.forEach { value ->
                    WashiFilterChip(
                        selected = filter == value,
                        onClick = { filter = value },
                        label = value.label(),
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Buscar por título ou tipo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        item { WashiHairline() }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (editing == null) "Novo item" else "Editar item",
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Tipo") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Livro, série, jogo, curso...") },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CatalogStatus.entries.forEach { value ->
                        WashiFilterChip(
                            selected = status == value,
                            onClick = { status = value },
                            label = value.label(),
                        )
                    }
                }
                if (editing != null && status == CatalogStatus.Done) {
                    OutlinedTextField(
                        value = editRating,
                        onValueChange = { editRating = it.filter(Char::isDigit).take(1) },
                        label = { Text("Nota de 1 a 5 (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = editRatingInvalid,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                WashiPrimaryButton(
                    text = if (editing == null) "Adicionar" else "Salvar alterações",
                    onClick = {
                        val base = CatalogItem(
                            id = editing?.id ?: 0L,
                            title = title.trim(),
                            category = category.trim().ifEmpty { "Geral" },
                            status = status,
                            rating = if (status == CatalogStatus.Done) editRatingValue else null,
                        )
                        if (editing == null) repository.add(base) else repository.update(base)
                        resetForm()
                        refresh()
                    },
                    enabled = title.isNotBlank() && !editRatingInvalid,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (editing != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WashiTextButton(
                            text = "Cancelar edição",
                            onClick = ::resetForm,
                            modifier = Modifier.weight(1f),
                            lacquer = false,
                        )
                        WashiTextButton(
                            text = "Excluir item",
                            onClick = { confirmingDelete = true },
                            modifier = Modifier.weight(1f),
                            lacquer = true,
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Itens",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        if (visibleItems.isEmpty()) {
            if (itemsQuery.isLoaded) item {
                Text(
                    text = if (items.isEmpty()) "Catálogo vazio" else "Nada encontrado",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = if (items.isEmpty()) "Adicione um item para começar." else "Ajuste a busca ou o filtro.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(visibleItems, key = { it.id }) { item ->
                val subtitle = "${displayCatalogCategory(item.category)} · ${item.status.label()}" +
                    (item.rating?.let { " · nota $it" } ?: "")
                Column {
                    WashiListRow(
                        title = item.title,
                        subtitle = subtitle,
                        onClick = { startEditing(item) },
                    )
                    if (item.status != CatalogStatus.Done) {
                        if (completingId == item.id) {
                            val rating = ratingDraft.toIntOrNull()?.takeIf { it in 1..5 }
                            OutlinedTextField(
                                value = ratingDraft,
                                onValueChange = { ratingDraft = it.filter(Char::isDigit).take(1) },
                                label = { Text("Nota de 1 a 5") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                isError = ratingDraft.isNotEmpty() && rating == null,
                                supportingText = { Text("Informe um número de 1 a 5.") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            )
                            WashiPrimaryButton(
                                text = "Confirmar finalização",
                                onClick = {
                                    if (rating != null) {
                                        repository.markDone(item.id, rating)
                                        completingId = null
                                        ratingDraft = ""
                                        refresh()
                                    }
                                },
                                enabled = rating != null,
                            )
                        } else {
                            WashiTextButton(
                                text = "Finalizar",
                                onClick = { completingId = item.id },
                                lacquer = false,
                            )
                        }
                    }
                }
            }
        }
    }

    val itemToDelete = editing
    if (confirmingDelete && itemToDelete != null) {
        WashiConfirmDialog(
            title = "Excluir item?",
            message = "\"${itemToDelete.title}\" será removido do catálogo.",
            confirmLabel = "Excluir",
            onConfirm = {
                repository.delete(itemToDelete.id)
                confirmingDelete = false
                resetForm()
                refresh()
            },
            onDismiss = { confirmingDelete = false },
        )
    }
}

private fun CatalogStatus.label(): String = when (this) {
    CatalogStatus.WantTo -> "Quero"
    CatalogStatus.InProgress -> "Em andamento"
    CatalogStatus.Done -> "Finalizado"
}
