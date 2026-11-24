package com.everyday.app.catalog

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

@Composable
fun CatalogScreen(
    database: EverydayDatabase,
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = filter == null,
                onClick = { filter = null },
                label = { Text("Todos") },
            )
            CatalogStatus.entries.forEach { value ->
                FilterChip(
                    selected = filter == value,
                    onClick = { filter = value },
                    label = { Text(value.label()) },
                )
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MediaType.entries.forEach { value ->
                FilterChip(
                    selected = mediaType == value,
                    onClick = { mediaType = value },
                    label = { Text(value.label()) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CatalogStatus.entries.filter { it != CatalogStatus.Done }.forEach { value ->
                FilterChip(
                    selected = status == value,
                    onClick = { status = value },
                    label = { Text(value.label()) },
                )
            }
        }
        Button(
            onClick = {
                val trimmed = title.trim()
                if (trimmed.isEmpty()) return@Button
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
        ) {
            Text("Adicionar")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(visibleItems, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "${item.mediaType.label()} · ${item.status.label()}" +
                            (item.rating?.let { " · nota $it" } ?: ""),
                        style = MaterialTheme.typography.bodyMedium,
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
                            Button(
                                onClick = {
                                    val rating = ratingDraft.toIntOrNull()
                                    if (rating == null || rating !in 1..5) return@Button
                                    repository.markDone(item.id, rating)
                                    completingId = null
                                    ratingDraft = ""
                                    refresh()
                                },
                            ) {
                                Text("Confirmar conclusão")
                            }
                        } else {
                            Button(onClick = { completingId = item.id }) {
                                Text("Concluir")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun MediaType.label(): String = when (this) {
    MediaType.Book -> "Livro"
    MediaType.Movie -> "Filme"
}

private fun CatalogStatus.label(): String = when (this) {
    CatalogStatus.WantTo -> "Quero"
    CatalogStatus.InProgress -> "Em andamento"
    CatalogStatus.Done -> "Concluído"
}
