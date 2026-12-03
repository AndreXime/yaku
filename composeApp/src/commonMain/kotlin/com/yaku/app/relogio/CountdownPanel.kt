package com.yaku.app.relogio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.yaku.app.theme.YakuLacquer
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiTextButton
import kotlin.time.TimeSource
import kotlinx.coroutines.delay

@Composable
internal fun CountdownPanel() {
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
