package com.yaku.app.checklist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.ui.rememberQuery
import com.yaku.app.ui.VerticalLazyContainer
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton

@Composable
fun ChecklistScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    val repository = remember(database) { ChecklistRepository(database) }
    val itemsQuery = rememberQuery(emptyList()) { repository.getAll() }
    val items = itemsQuery.value
    var draft by rememberSaveable { mutableStateOf("") }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editText by rememberSaveable { mutableStateOf("") }

    fun refresh() = itemsQuery.refresh()

    VerticalLazyContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            WashiSheetHeader(
                title = "Checklist rápida",
                subtitle = "Toque no texto de um item para editar",
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Novo item") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                WashiPrimaryButton(
                    text = "Adicionar",
                    onClick = {
                        val text = draft.trim()
                        if (text.isNotEmpty()) {
                            repository.add(text)
                            draft = ""
                            refresh()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (items.any { it.done }) {
                    WashiTextButton(
                        text = "Limpar concluídos",
                        onClick = {
                            repository.clearDone()
                            refresh()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        lacquer = false,
                    )
                }
            }
        }
        item { WashiHairline() }
        if (items.isEmpty()) {
            if (itemsQuery.isLoaded) {
                item {
                    Text(
                        text = "Nenhum item ainda.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(items, key = { it.id }) { item ->
                if (editingId == item.id) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editText,
                            onValueChange = { editText = it },
                            label = { Text("Editar item") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WashiTextButton(
                                text = "Salvar",
                                onClick = {
                                    repository.rename(item.id, editText)
                                    editingId = null
                                    refresh()
                                },
                                enabled = editText.isNotBlank(),
                                lacquer = true,
                            )
                            WashiTextButton(
                                text = "Cancelar",
                                onClick = { editingId = null },
                                lacquer = false,
                            )
                        }
                    }
                    return@items
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Checkbox(
                        checked = item.done,
                        onCheckedChange = { checked ->
                            repository.setDone(item.id, checked)
                            refresh()
                        },
                    )
                    Text(
                        text = item.body,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            textDecoration = if (item.done) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            },
                        ),
                        color = if (item.done) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                editingId = item.id
                                editText = item.body
                            },
                    )
                    WashiTextButton(
                        text = "Apagar",
                        onClick = {
                            repository.delete(item.id)
                            refresh()
                        },
                        lacquer = false,
                    )
                }
            }
        }
    }
}
