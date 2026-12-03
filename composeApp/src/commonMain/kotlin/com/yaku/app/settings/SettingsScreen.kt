package com.yaku.app.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.APP_VERSION_NAME
import com.yaku.app.data.YakuDatabase
import com.yaku.app.hub.hubVisibilityKey
import com.yaku.app.hub.isHubCardVisible
import com.yaku.app.hub.setHubCardVisible
import com.yaku.app.hub.toggleableHubCards
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiBackLink
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun readHubVisibility(): Map<String, Boolean> =
    toggleableHubCards.associate { card ->
        val key = checkNotNull(hubVisibilityKey(card.destination))
        key to isHubCardVisible(key)
    }

@Composable
fun SettingsScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    val repository = remember(database) { BackupRepository(database) }
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    var pendingBackup by remember { mutableStateOf<YakuBackup?>(null) }
    var pendingName by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    VerticalScrollContainer(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        WashiBackLink()
        Text(
            text = "役",
            style = MaterialTheme.typography.displayLarge,
            color = YakuLacquer,
        )
        Spacer(modifier = Modifier.height(4.dp))
        WashiSheetHeader(
            title = "Yaku",
            subtitle = "Versão $APP_VERSION_NAME",
            backLabel = null,
        )
        Text(
            text = "Hub de mini apps para o dia a dia.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )

        WashiHairline()

        Text(
            text = "Miniapps",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "Escolha o que aparece no hub. Configurações fica sempre no hub.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        var hubVisibility by remember { mutableStateOf(readHubVisibility()) }
        toggleableHubCards.forEach { card ->
            val key = checkNotNull(hubVisibilityKey(card.destination))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = hubVisibility[key] != false,
                    onCheckedChange = { visible ->
                        setHubCardVisible(key, visible)
                        hubVisibility = hubVisibility + (key to visible)
                    },
                )
            }
        }

        WashiHairline()

        Text(
            text = "Dados",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "Exporta e importa gastos, catálogo, checklist, notas, treinos, alarmes, calendário e miniapps visíveis em JSON.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        WashiPrimaryButton(
            text = "Exportar dados",
            onClick = {
                if (busy) return@WashiPrimaryButton
                scope.launch {
                    busy = true
                    status = null
                    pendingBackup = null
                    val result = withContext(Dispatchers.Default) {
                        runCatching {
                            val backup = repository.exportBackup()
                            val json = encodeBackup(backup)
                            backup to json
                        }
                    }
                    result.fold(
                        onSuccess = { (backup, json) ->
                            when (
                                val save = saveBackupJson(json, suggestedBackupFileName())
                            ) {
                                is BackupSaveResult.Saved -> {
                                    status = "Exportado: ${backup.summary().describe()}.\n${save.pathLabel}"
                                }
                                BackupSaveResult.Cancelled -> status = "Exportação cancelada"
                                is BackupSaveResult.Failed -> status = save.message
                            }
                        },
                        onFailure = { error ->
                            status = error.message ?: "Falha ao exportar"
                        },
                    )
                    busy = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy,
        )

        WashiTextButton(
            text = "Importar dados",
            onClick = {
                if (busy) return@WashiTextButton
                scope.launch {
                    busy = true
                    status = null
                    pendingBackup = null
                    when (val pick = pickBackupJson()) {
                        is BackupPickResult.Picked -> {
                            val parsed = runCatching { decodeBackup(pick.text) }
                            parsed.fold(
                                onSuccess = { backup ->
                                    val validation = validateBackup(backup)
                                    if (validation != null) {
                                        status = validation
                                    } else {
                                        pendingBackup = backup
                                        pendingName = pick.displayName
                                        status =
                                            "Arquivo ${pick.displayName}: ${backup.summary().describe()}. " +
                                                "Escolha Substituir ou Mesclar."
                                    }
                                },
                                onFailure = { error ->
                                    status = error.message ?: "JSON inválido"
                                },
                            )
                        }
                        BackupPickResult.Cancelled -> status = "Importação cancelada"
                        is BackupPickResult.Failed -> status = pick.message
                    }
                    busy = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            lacquer = false,
        )

        val backup = pendingBackup
        if (backup != null) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Como aplicar ${pendingName ?: "o backup"}?",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WashiPrimaryButton(
                        text = "Substituir",
                        onClick = {
                            if (busy) return@WashiPrimaryButton
                            scope.launch {
                                busy = true
                                val outcome = withContext(Dispatchers.Default) {
                                    runCatching {
                                        val previous = scheduledReminderIds(database)
                                        repository.replaceWith(backup)
                                        resyncReminders(database, previous)
                                    }
                                }
                                outcome.fold(
                                    onSuccess = {
                                        hubVisibility = readHubVisibility()
                                        pendingBackup = null
                                        status = "Dados substituídos pelo backup."
                                    },
                                    onFailure = { error ->
                                        status = error.message ?: "Falha ao substituir"
                                    },
                                )
                                busy = false
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !busy,
                    )
                    WashiTextButton(
                        text = "Mesclar",
                        onClick = {
                            if (busy) return@WashiTextButton
                            scope.launch {
                                busy = true
                                val outcome = withContext(Dispatchers.Default) {
                                    runCatching {
                                        val previous = scheduledReminderIds(database)
                                        repository.mergeWith(backup)
                                        resyncReminders(database, previous)
                                    }
                                }
                                outcome.fold(
                                    onSuccess = {
                                        pendingBackup = null
                                        status = "Dados mesclados com o backup."
                                    },
                                    onFailure = { error ->
                                        status = error.message ?: "Falha ao mesclar"
                                    },
                                )
                                busy = false
                            }
                        },
                        modifier = Modifier.weight(1f),
                        lacquer = false,
                    )
                }
            }
        }

        status?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
