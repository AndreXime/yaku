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
import com.yaku.app.data.YakuDatabase
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.ui.VerticalLazyContainer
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
    var filter by remember { mutableStateOf<CatalogStatus?>(null) }
    var title by remember { mutableStateOf("") }
    var mediaType by remember { mutableStateOf(MediaType.Book) }
    var status by remember { mutableStateOf(CatalogStatus.WantTo) }
    var ratingDraft by remember { mutableStateOf("") }
    var completingId by remember { mutableStateOf<Long?>(null) }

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
                subtitle = "Livros e filmes",
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuietFilterChip(
                    selected = filter == null,
                    onClick = { filter = null },
                    label = "Todos",
                )
                CatalogStatus.entries.forEach { value ->
                    QuietFilterChip(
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MediaType.entries.forEach { value ->
                        QuietFilterChip(
                            selected = mediaType == value,
                            onClick = { mediaType = value },
                            label = value.label(),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CatalogStatus.entries.forEach { value ->
                        QuietFilterChip(
                            selected = status == value,
                            onClick = { status = value },
                            label = value.label(),
                        )
                    }
                }
                WashiPrimaryButton(
                    text = "Adicionar",
                    onClick = {
                        val trimmed = title.trim()
                        if (trimmed.isEmpty()) return@WashiPrimaryButton
                        repository.add(
                            CatalogItem(
                                title = trimmed,
                                mediaType = mediaType,
                                status = status,
                            ),
                        )
                        title = ""
                        refresh()
                    },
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
                    text = "Adicione um livro ou filme para começar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(visibleItems, key = { it.id }) { item ->
                val subtitle = "${item.mediaType.label()} · ${item.status.label()}" +
                    (item.rating?.let { " · nota $it" } ?: "")
                Column {
                    WashiListRow(
                        title = item.title,
                        subtitle = subtitle,
                    )
                    if (item.status != CatalogStatus.Done) {
                        if (completingId == item.id) {
                            OutlinedTextField(
                                value = ratingDraft,
                                onValueChange = { ratingDraft = it.filter(Char::isDigit).take(1) },
                                label = { Text("Nota 1-5") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                            )
                            WashiPrimaryButton(
                                text = "Confirmar finalização",
                                onClick = {
                                    val rating = ratingDraft.toIntOrNull()
                                    if (rating == null || rating !in 1..5) return@WashiPrimaryButton
                                    repository.markDone(item.id, rating)
                                    completingId = null
                                    ratingDraft = ""
                                    refresh()
                                },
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

private fun MediaType.label(): String = when (this) {
    MediaType.Book -> "Livro"
    MediaType.Movie -> "Filme"
}

private fun CatalogStatus.label(): String = when (this) {
    CatalogStatus.WantTo -> "Quero"
    CatalogStatus.InProgress -> "Em andamento"
    CatalogStatus.Done -> "Finalizado"
}