package com.yaku.app.relogio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.theme.YakuSumi
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton
import kotlinx.coroutines.delay
import kotlin.time.TimeSource

private enum class RelogioMode {
    Alarm,
    Stopwatch,
    Countdown,
}

expect fun relogioSupportsAlarms(): Boolean

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RelogioScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    val supportsAlarms = relogioSupportsAlarms()
    var mode by remember {
        mutableStateOf(if (supportsAlarms) RelogioMode.Alarm else RelogioMode.Stopwatch)
    }

    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = "Relógio",
            subtitle = if (supportsAlarms) {
                "Alarme, cronômetro e timer"
            } else {
                "Cronômetro e timer"
            },
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (supportsAlarms) {
                WashiFilterChip(
                    selected = mode == RelogioMode.Alarm,
                    label = "Alarme",
                    onClick = { mode = RelogioMode.Alarm },
                )
            }
            WashiFilterChip(
                selected = mode == RelogioMode.Stopwatch,
                label = "Cronômetro",
                onClick = { mode = RelogioMode.Stopwatch },
            )
            WashiFilterChip(
                selected = mode == RelogioMode.Countdown,
                label = "Timer",
                onClick = { mode = RelogioMode.Countdown },
            )
        }

        WashiHairline()

        when (mode) {
            RelogioMode.Alarm -> AlarmPanel(database = database)
            RelogioMode.Stopwatch -> StopwatchPanel()
            RelogioMode.Countdown -> CountdownPanel()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AlarmPanel(database: YakuDatabase) {
    val repository = remember(database) { AlarmRepository(database) }
    var alarms by remember { mutableStateOf(repository.list()) }
    var editing by remember { mutableStateOf<AlarmItem?>(null) }
    var creating by remember { mutableStateOf(false) }
    var exactOk by remember { mutableStateOf(AlarmScheduler.canScheduleExactAlarms()) }

    fun refresh() {
        alarms = repository.list()
        AlarmScheduler.rescheduleAll(repository.listEnabled())
        exactOk = AlarmScheduler.canScheduleExactAlarms()
    }

    LaunchedEffect(Unit) {
        AlarmScheduler.requestNotificationPermissionIfNeeded()
        refresh()
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!exactOk) {
            Text(
                text = "Autorize alarmes exatos para o despertador funcionar com o app fechado.",
                style = MaterialTheme.typography.bodyMedium,
                color = YakuSumi,
            )
            WashiTextButton(
                text = "Abrir configurações",
                onClick = {
                    AlarmScheduler.openExactAlarmSettings()
                    exactOk = AlarmScheduler.canScheduleExactAlarms()
                },
                lacquer = true,
            )
        }

        WashiPrimaryButton(
            text = "Novo alarme",
            onClick = {
                creating = true
                editing = AlarmItem(
                    name = "Alarme",
                    hour = 7,
                    minute = 0,
                    repeatMode = AlarmRepeatMode.Once,
                    vibrate = true,
                    enabled = true,
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )

        val form = editing
        if (form != null && creating) {
            AlarmEditor(
                draft = form,
                onDraftChange = { editing = it },
                onSave = {
                    val id = repository.insert(it.copy(enabled = true))
                    val saved = it.copy(id = id, enabled = true)
                    AlarmScheduler.schedule(saved)
                    creating = false
                    editing = null
                    refresh()
                },
                onCancel = {
                    creating = false
                    editing = null
                },
            )
        }

        alarms.forEach { alarm ->
            if (editing?.id == alarm.id && !creating) {
                AlarmEditor(
                    draft = editing!!,
                    onDraftChange = { editing = it },
                    onSave = {
                        repository.update(it)
                        if (it.enabled) AlarmScheduler.schedule(it) else AlarmScheduler.cancel(it.id)
                        editing = null
                        refresh()
                    },
                    onCancel = { editing = null },
                    onDelete = {
                        AlarmScheduler.cancel(alarm.id)
                        repository.delete(alarm.id)
                        editing = null
                        refresh()
                    },
                )
            } else {
                AlarmRow(
                    alarm = alarm,
                    onToggle = { enabled ->
                        repository.setEnabled(alarm.id, enabled)
                        val updated = alarm.copy(enabled = enabled)
                        if (enabled) AlarmScheduler.schedule(updated) else AlarmScheduler.cancel(alarm.id)
                        refresh()
                    },
                    onClick = {
                        creating = false
                        editing = alarm
                    },
                )
            }
        }

        if (alarms.isEmpty() && !creating) {
            Text(
                text = "Nenhum alarme ainda.",
                style = MaterialTheme.typography.bodyLarge,
                color = YakuSumi,
            )
        }
    }
}

@Composable
private fun AlarmRow(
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
private fun AlarmEditor(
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

@Composable
private fun StopwatchPanel() {
    var running by remember { mutableStateOf(false) }
    var elapsedMillis by remember { mutableLongStateOf(0L) }
    var baseElapsedMillis by remember { mutableLongStateOf(0L) }
    var laps by remember { mutableStateOf<List<Long>>(emptyList()) }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        val mark = TimeSource.Monotonic.markNow()
        while (running) {
            elapsedMillis = baseElapsedMillis + mark.elapsedNow().inWholeMilliseconds
            delay(16)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = formatDuration(elapsedMillis),
            style = MaterialTheme.typography.displaySmall,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WashiPrimaryButton(
                text = if (running) "Pausar" else "Iniciar",
                onClick = {
                    if (running) {
                        running = false
                        baseElapsedMillis = elapsedMillis
                    } else {
                        baseElapsedMillis = elapsedMillis
                        running = true
                    }
                },
                modifier = Modifier.weight(1f),
            )
            WashiTextButton(
                text = "Zerar",
                onClick = {
                    running = false
                    elapsedMillis = 0
                    baseElapsedMillis = 0
                    laps = emptyList()
                },
                modifier = Modifier.weight(1f),
                lacquer = false,
            )
        }
        WashiTextButton(
            text = "Volta",
            onClick = {
                if (elapsedMillis > 0) {
                    laps = laps + elapsedMillis
                }
            },
            modifier = Modifier.fillMaxWidth(),
            lacquer = false,
        )
        if (laps.isNotEmpty()) {
            Text("Voltas", style = MaterialTheme.typography.titleMedium)
            laps.forEachIndexed { index, lap ->
                Text(
                    text = "${index + 1}. ${formatDuration(lap)}",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun CountdownPanel() {
    var minutesInput by remember { mutableStateOf("5") }
    var secondsInput by remember { mutableStateOf("0") }
    var remainingMillis by remember { mutableLongStateOf(5 * 60_000L) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        val mark = TimeSource.Monotonic.markNow()
        val startRemaining = remainingMillis
        while (running) {
            val left = (startRemaining - mark.elapsedNow().inWholeMilliseconds).coerceAtLeast(0L)
            remainingMillis = left
            if (left == 0L) {
                running = false
                finished = true
                break
            }
            delay(16)
        }
    }

    fun durationFromInputs(): Long {
        val minutes = minutesInput.toLongOrNull() ?: 0L
        val seconds = (secondsInput.toLongOrNull() ?: 0L).coerceIn(0, 59)
        return minutes * 60_000L + seconds * 1_000L
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = formatDuration(remainingMillis),
            style = MaterialTheme.typography.displaySmall,
            color = if (finished) YakuLacquer else MaterialTheme.colorScheme.onSurface,
        )
        if (finished) {
            Text(
                text = "Tempo esgotado",
                style = MaterialTheme.typography.titleMedium,
                color = YakuLacquer,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = minutesInput,
                onValueChange = { minutesInput = it.filter(Char::isDigit).take(3) },
                label = { Text("Min") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                enabled = !running,
            )
            OutlinedTextField(
                value = secondsInput,
                onValueChange = { secondsInput = it.filter(Char::isDigit).take(2) },
                label = { Text("Seg") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                enabled = !running,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WashiPrimaryButton(
                text = if (running) "Pausar" else "Iniciar",
                onClick = {
                    if (!running) {
                        if (remainingMillis == 0L || finished) {
                            remainingMillis = durationFromInputs()
                            finished = false
                        }
                        if (remainingMillis > 0) {
                            running = true
                            finished = false
                        }
                    } else {
                        running = false
                    }
                },
                modifier = Modifier.weight(1f),
            )
            WashiTextButton(
                text = "Zerar",
                onClick = {
                    running = false
                    finished = false
                    remainingMillis = durationFromInputs()
                },
                modifier = Modifier.weight(1f),
                lacquer = false,
            )
        }
    }
}
