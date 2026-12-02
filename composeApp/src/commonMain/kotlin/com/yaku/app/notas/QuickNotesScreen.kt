package com.yaku.app.notas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.platform.epochNowMillis
import com.yaku.app.platform.formatUtcDateBr
import com.yaku.app.ui.VerticalLazyContainer
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton

@Composable
fun QuickNotesScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    val repository = remember(database) { QuickNoteRepository(database) }
    var notes by remember { mutableStateOf(repository.list()) }
    var draft by remember { mutableStateOf<QuickNote?>(null) }

    fun refresh() {
        notes = repository.list()
    }

    val current = draft
    if (current != null) {
        QuickNoteEditor(
            draft = current,
            onDraftChange = { draft = it },
            onSave = {
                repository.save(it, epochNowMillis())
                draft = null
                refresh()
            },
            onDelete = if (current.id != 0L) {
                {
                    repository.delete(current.id)
                    draft = null
                    refresh()
                }
            } else {
                null
            },
            onCancel = { draft = null },
            modifier = modifier,
        )
        return
    }

    VerticalLazyContainer(
        modifier = modifier,
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            WashiSheetHeader(
                title = "Notas rápidas",
                subtitle = "Textos curtos salvos no aparelho",
            )
        }
        item {
            WashiPrimaryButton(
                text = "Nova nota",
                onClick = { draft = QuickNote(title = "", body = "", updatedAtEpochMillis = 0L) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item { WashiHairline() }
        if (notes.isEmpty()) {
            item {
                Text(
                    text = "Nenhuma nota ainda.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(notes) { note ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { draft = note },
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = note.title.ifBlank { "Sem título" },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (note.body.isNotBlank()) {
                        Text(
                            text = note.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = formatUtcDateBr(note.updatedAtEpochMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                WashiHairline()
            }
        }
    }
}

@Composable
private fun QuickNoteEditor(
    draft: QuickNote,
    onDraftChange: (QuickNote) -> Unit,
    onSave: (QuickNote) -> Unit,
    onCancel: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    VerticalScrollContainer(
        modifier = modifier,
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        WashiSheetHeader(
            title = if (draft.id == 0L) "Nova nota" else "Editar nota",
            subtitle = "Notas rápidas",
            backLabel = null,
        )
        WashiTextButton(
            text = "Voltar para a lista",
            onClick = onCancel,
            lacquer = false,
        )
        OutlinedTextField(
            value = draft.title,
            onValueChange = { onDraftChange(draft.copy(title = it.take(80))) },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = draft.body,
            onValueChange = { onDraftChange(draft.copy(body = it)) },
            label = { Text("Texto") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 8,
        )
        WashiPrimaryButton(
            text = "Salvar",
            onClick = { onSave(draft) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !draft.isBlank(),
        )
        if (onDelete != null) {
            WashiTextButton(
                text = "Excluir nota",
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
                lacquer = true,
            )
        }
    }
}