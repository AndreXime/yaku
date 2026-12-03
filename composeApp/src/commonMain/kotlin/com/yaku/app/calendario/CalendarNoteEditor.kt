package com.yaku.app.calendario

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuHairline
import com.yaku.app.theme.YakuSumi
import com.yaku.app.theme.YakuSurface
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiTextButton

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CalendarNoteEditor(
    draft: CalendarNote,
    onDraftChange: (CalendarNote) -> Unit,
    onSave: (CalendarNote) -> Unit,
    onCancel: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    var hourInput by remember(draft.id) { mutableStateOf(draft.hour.toString()) }
    var minuteInput by remember(draft.id) {
        mutableStateOf(draft.minute.toString().padStart(2, '0'))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(YakuSurface)
            .border(1.dp, YakuHairline, RoundedCornerShape(8.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Anotação", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = draft.title,
            onValueChange = { onDraftChange(draft.copy(title = it.take(80))) },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Text("Recorrência", style = MaterialTheme.typography.titleSmall)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NoteRecurrence.entries.forEach { mode ->
                WashiFilterChip(
                    selected = draft.recurrence == mode,
                    label = mode.label,
                    onClick = { onDraftChange(draft.copy(recurrence = mode)) },
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Dia todo")
            Switch(
                checked = draft.allDay,
                onCheckedChange = { onDraftChange(draft.copy(allDay = it)) },
            )
        }
        if (!draft.allDay) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = hourInput,
                    onValueChange = {
                        hourInput = it.filter(Char::isDigit).take(2)
                        val hour = hourInput.toIntOrNull()?.coerceIn(0, 23) ?: draft.hour
                        onDraftChange(draft.copy(hour = hour))
                    },
                    label = { Text("Hora") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = minuteInput,
                    onValueChange = {
                        minuteInput = it.filter(Char::isDigit).take(2)
                        val minute = minuteInput.toIntOrNull()?.coerceIn(0, 59) ?: draft.minute
                        onDraftChange(draft.copy(minute = minute))
                    },
                    label = { Text("Min") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
            }
        } else {
            Text(
                text = "Notificação às ${AllDayNotifyHour.toString().padStart(2, '0')}:" +
                    AllDayNotifyMinute.toString().padStart(2, '0'),
                style = MaterialTheme.typography.bodySmall,
                color = YakuSumi,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Notificar")
            Switch(
                checked = draft.notify,
                onCheckedChange = { onDraftChange(draft.copy(notify = it)) },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WashiPrimaryButton(
                text = "Salvar",
                onClick = {
                    val hour = if (draft.allDay) {
                        AllDayNotifyHour
                    } else {
                        hourInput.toIntOrNull()?.coerceIn(0, 23) ?: draft.hour
                    }
                    val minute = if (draft.allDay) {
                        AllDayNotifyMinute
                    } else {
                        minuteInput.toIntOrNull()?.coerceIn(0, 59) ?: draft.minute
                    }
                    onSave(draft.copy(hour = hour, minute = minute))
                },
                modifier = Modifier.weight(1f),
            )
            WashiTextButton(
                text = "Cancelar",
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                lacquer = false,
            )
        }
        if (onDelete != null) {
            WashiTextButton(
                text = "Excluir",
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
                lacquer = true,
            )
        }
    }
}
