package com.yaku.app.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProfileScreen(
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
        Text(
            text = "役",
            style = MaterialTheme.typography.displayLarge,
            color = YakuLacquer,
        )
        Spacer(modifier = Modifier.height(4.dp))
        WashiSheetHeader(
            title = "Yaku",
            subtitle = "Versão 0.1.0",
        )
        Text(
            text = "Hub de mini apps para o dia a dia.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )

        WashiHairline()

        Text(
            text = "Dados",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "Exporta e importa gastos, catálogo e checklist em JSON.",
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
                                    val summary = backup.summary()
                                    status =
                                        "Exportado: ${summary.expenses} gastos, " +
                                            "${summary.catalog} catálogo, " +
                                            "${summary.checklist} checklist.\n${save.pathLabel}"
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
                                        val summary = backup.summary()
                                        status =
                                            "Arquivo ${pick.displayName}: " +
                                                "${summary.expenses} gastos, " +
                                                "${summary.catalog} catálogo, " +
                                                "${summary.checklist} checklist. " +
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
                                    runCatching { repository.replaceWith(backup) }
                                }
                                outcome.fold(
                                    onSuccess = {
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
                                    runCatching { repository.mergeWith(backup) }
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
