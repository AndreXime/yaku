package com.yaku.app.relogio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiTextButton
import kotlin.time.TimeSource
import kotlinx.coroutines.delay

@Composable
internal fun StopwatchPanel() {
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
