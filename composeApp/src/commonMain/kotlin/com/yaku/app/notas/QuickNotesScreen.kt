package com.yaku.app.notas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yaku.app.checklist.ChecklistScreen
import com.yaku.app.data.YakuDatabase
import com.yaku.app.platform.epochNowMillis
import com.yaku.app.platform.formatLocalDateBr
import com.yaku.app.platform.matchesSearch
import com.yaku.app.ui.rememberQuery
import com.yaku.app.ui.VerticalLazyContainer
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiConfirmDialog
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton
import com.yaku.app.ui.YakuBackHandler
import kotlinx.coroutines.delay

private const val AutosaveDelayMillis = 600L

private enum class NotesTool {
    Notes,
    Checklist,
}

private val QuickNoteDraftSaver = Saver<QuickNote?, Any>(
    save = { note -> note?.let { listOf(it.id, it.title, it.body, it.updatedAtEpochMillis) } },
    restore = { saved ->
        val fields = saved as List<*>
        QuickNote(
            id = fields[0] as Long,
            title = fields[1] as String,
            body = fields[2] as String,
            updatedAtEpochMillis = fields[3] as Long,
        )
    },
)

@Composable
fun QuickNotesScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    val repository = remember(database) { QuickNoteRepository(database) }
    val notesQuery = rememberQuery(emptyList()) { repository.list() }
    val notes = notesQuery.value
    var lastSaved by remember { mutableStateOf<Pair<String, String>?>(null) }
    var draft by rememberSaveable(stateSaver = QuickNoteDraftSaver) { mutableStateOf<QuickNote?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var confirmingDelete by remember { mutableStateOf(false) }
    var tool by remember { mutableStateOf(NotesTool.Notes) }

    fun refresh() = notesQuery.refresh()

    fun persist(note: QuickNote): Long? {
        if (note.isBlank()) return null
        val snapshot = note.title.trim() to note.body
        if (snapshot == lastSaved) return note.id
        val id = repository.save(note, epochNowMillis())
        lastSaved = snapshot
        refresh()
        return id
    }

    fun closeEditor() {
        draft?.let(::persist)
        draft = null
    }

    YakuBackHandler(enabled = draft != null) { closeEditor() }

    val editing = draft
    LaunchedEffect(editing?.title, editing?.body) {
        val note = draft ?: return@LaunchedEffect
        delay(AutosaveDelayMillis)
        val id = persist(note)
        if (id != null && note.id == 0L) draft = draft?.copy(id = id)
    }

    val current = draft
    if (current != null) {
        QuickNoteEditor(
            draft = current,
            onDraftChange = { draft = it },
            onDone = ::closeEditor,
            onDelete = if (current.id != 0L) {
                { confirmingDelete = true }
            } else {
                null
            },
            modifier = modifier,
        )
        if (confirmingDelete) {
            WashiConfirmDialog(
                title = "Excluir nota?",
                message = "Essa ação não pode ser desfeita.",
                confirmLabel = "Excluir",
                onConfirm = {
                    repository.delete(current.id)
                    confirmingDelete = false
                    draft = null
                    refresh()
                },
                onDismiss = { confirmingDelete = false },
            )
        }
        return
    }

    if (tool == NotesTool.Checklist) {
        ChecklistScreen(
            database = database,
            modifier = modifier,
            header = { NotesHubHeader(tool = tool, onToolChange = { tool = it }) },
        )
        return
    }

    val visibleNotes = notes.filter { matchesSearch(query, it.title, it.body) }

    VerticalLazyContainer(
        modifier = modifier,
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            NotesHubHeader(tool = tool, onToolChange = { tool = it })
        }
        item {
            WashiPrimaryButton(
                text = "Nova nota",
                onClick = {
                    lastSaved = null
                    draft = QuickNote(title = "", body = "", updatedAtEpochMillis = 0L)
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (notes.isNotEmpty()) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Buscar nas notas") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }
        }
        item { WashiHairline() }
        if (visibleNotes.isEmpty()) {
            if (notesQuery.isLoaded) item {
                Text(
                    text = if (notes.isEmpty()) "Nenhuma nota ainda." else "Nenhuma nota encontrada.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(visibleNotes, key = { it.id }) { note ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            lastSaved = note.title.trim() to note.body
                            draft = note
                        },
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
                        text = formatLocalDateBr(note.updatedAtEpochMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                WashiHairline()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotesHubHeader(
    tool: NotesTool,
    onToolChange: (NotesTool) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        WashiSheetHeader(
            title = "Notas rápidas",
            subtitle = "Textos e checklist no aparelho",
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WashiFilterChip(
                selected = tool == NotesTool.Notes,
                onClick = { onToolChange(NotesTool.Notes) },
                label = "Notas",
            )
            WashiFilterChip(
                selected = tool == NotesTool.Checklist,
                onClick = { onToolChange(NotesTool.Checklist) },
                label = "Checklist",
            )
        }
    }
}

@Composable
private fun QuickNoteEditor(
    draft: QuickNote,
    onDraftChange: (QuickNote) -> Unit,
    onDone: () -> Unit,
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
            subtitle = "Salva automaticamente enquanto você escreve",
            backLabel = "Voltar para notas rápidas",
            onBack = onDone,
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
            text = "Concluir",
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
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