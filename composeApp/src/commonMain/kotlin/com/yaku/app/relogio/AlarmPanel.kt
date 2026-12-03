package com.yaku.app.relogio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.theme.YakuSumi
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiTextButton
import com.yaku.app.ui.rememberQuery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AlarmPanel(database: YakuDatabase) {
    val repository = remember(database) { AlarmRepository(database) }
    val alarmsQuery = rememberQuery(emptyList()) { repository.list() }
    val alarms = alarmsQuery.value
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<AlarmItem?>(null) }
    var creating by remember { mutableStateOf(false) }
    var exactOk by remember { mutableStateOf(AlarmScheduler.canScheduleExactAlarms()) }

    fun refresh() {
        alarmsQuery.refresh()
        scope.launch {
            val enabled = withContext(Dispatchers.IO) { repository.listEnabled() }
            AlarmScheduler.rescheduleAll(enabled)
            exactOk = AlarmScheduler.canScheduleExactAlarms()
        }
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
            val current = editing
            if (current != null && current.id == alarm.id && !creating) {
                AlarmEditor(
                    draft = current,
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

        if (alarmsQuery.isLoaded && alarms.isEmpty() && !creating) {
            Text(
                text = "Nenhum alarme ainda.",
                style = MaterialTheme.typography.bodyLarge,
                color = YakuSumi,
            )
        }
    }
}
