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
import com.yaku.app.ui.VerticalLazyContainer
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
    var items by remember { mutableStateOf(repository.getAll()) }
    var filter by rememberSaveable { mutableStateOf<CatalogStatus?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(CatalogStatus.WantTo) }
    var ratingDraft by rememberSaveable { mutableStateOf("") }
    var completingId by rememberSaveable { mutableStateOf<Long?>(null) }

    fun refresh() {
        items = repository.getAll()
    }

    val visibleItems = items.filter { filter == null || it.status == filter }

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
        item { WashiHairline() }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Novo item",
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
                WashiPrimaryButton(
                    text = "Adicionar",
                    onClick = {
                        repository.add(
                            CatalogItem(
                                title = title.trim(),
                                category = category.trim().ifEmpty { "Geral" },
                                status = status,
                            ),
                        )
                        title = ""
                        category = ""
                        refresh()
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                )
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
            item {
                Text(
                    text = "Catálogo vazio",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "Adicione um item para começar.",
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
}

private fun CatalogStatus.label(): String = when (this) {
    CatalogStatus.WantTo -> "Quero"
    CatalogStatus.InProgress -> "Em andamento"
    CatalogStatus.Done -> "Finalizado"
}
