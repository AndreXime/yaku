package com.yaku.app.relogio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import com.yaku.app.theme.YakuSumi
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiTextButton

@Composable
internal fun AlarmRow(
    alarm: AlarmItem,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .then(
                    Modifier.fillMaxWidth(),
                ),
        ) {
            Text(
                text = alarm.timeLabel(),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "${alarm.name} · ${alarm.repeatMode.label}",
                style = MaterialTheme.typography.bodyMedium,
                color = YakuSumi,
            )
            WashiTextButton(
                text = "Editar",
                onClick = onClick,
                lacquer = false,
            )
        }
        Switch(
            checked = alarm.enabled,
            onCheckedChange = onToggle,
        )
    }
    WashiHairline()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AlarmEditor(
    draft: AlarmItem,
    onDraftChange: (AlarmItem) -> Unit,
    onSave: (AlarmItem) -> Unit,
    onCancel: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var hourInput by remember(draft.id) { mutableStateOf(draft.hour.toString()) }
    var minuteInput by remember(draft.id) { mutableStateOf(draft.minute.toString().padStart(2, '0')) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = draft.name,
            onValueChange = { onDraftChange(draft.copy(name = it.take(40))) },
            label = { Text("Nome") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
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
                label = { Text("Minuto") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
        }
        Text("Repetir", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AlarmRepeatMode.entries.forEach { mode ->
                WashiFilterChip(
                    selected = draft.repeatMode == mode,
                    label = mode.label,
                    onClick = { onDraftChange(draft.copy(repeatMode = mode)) },
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Vibrar", style = MaterialTheme.typography.bodyLarge)
            Switch(
                checked = draft.vibrate,
                onCheckedChange = { onDraftChange(draft.copy(vibrate = it)) },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WashiPrimaryButton(
                text = "Salvar",
                onClick = {
                    val hour = hourInput.toIntOrNull()?.coerceIn(0, 23) ?: draft.hour
                    val minute = minuteInput.toIntOrNull()?.coerceIn(0, 59) ?: draft.minute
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
