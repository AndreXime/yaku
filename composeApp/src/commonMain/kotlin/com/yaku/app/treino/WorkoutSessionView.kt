package com.yaku.app.treino

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yaku.app.platform.epochNowMillis
import com.yaku.app.platform.signalRestFinished
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiConfirmDialog
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton
import com.yaku.app.ui.YakuBackHandler
import kotlinx.coroutines.delay

private val RestOptionsSeconds = listOf(30, 60, 90, 120)
private const val StaleRestAlertWindowMillis = 5_000L

private val DoneSetsSaver = Saver<Set<String>, Any>(
    save = { it.toList() },
    restore = { saved -> (saved as List<*>).filterIsInstance<String>().toSet() },
)

private val SetInputsSaver = Saver<Map<String, String>, Any>(
    save = { inputs -> inputs.flatMap { (key, value) -> listOf(key, value) } },
    restore = { saved ->
        (saved as List<*>).filterIsInstance<String>().chunked(2).associate { it[0] to it[1] }
    },
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutSessionView(
    plan: WorkoutPlan,
    onFinish: (List<PerformedSet>) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var doneSets by rememberSaveable(plan.id, stateSaver = DoneSetsSaver) {
        mutableStateOf(emptySet<String>())
    }
    var setInputs by rememberSaveable(plan.id, stateSaver = SetInputsSaver) {
        mutableStateOf(emptyMap<String, String>())
    }
    var restSeconds by rememberSaveable { mutableStateOf(60) }
    var restEndsAt by rememberSaveable { mutableStateOf<Long?>(null) }
    var confirmingExit by rememberSaveable { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(epochNowMillis()) }

    LaunchedEffect(restEndsAt) {
        val endsAt = restEndsAt ?: return@LaunchedEffect
        while (true) {
            nowMillis = epochNowMillis()
            if (nowMillis >= endsAt) break
            delay(250)
        }
        if (nowMillis - endsAt < StaleRestAlertWindowMillis) signalRestFinished()
        restEndsAt = null
    }

    val totalSets = plan.exercises.sumOf { it.sets }
    val restRemainingSeconds = restEndsAt?.let { ((it - nowMillis + 999) / 1000).toInt() }

    fun requestExit() {
        if (doneSets.isEmpty()) onCancel() else confirmingExit = true
    }

    fun performedSets(): List<PerformedSet> =
        plan.exercises.flatMap { exercise ->
            (1..exercise.sets).mapNotNull { setNumber ->
                val key = setKey(exercise, setNumber)
                if (key !in doneSets) return@mapNotNull null
                PerformedSet(
                    exerciseName = exercise.name,
                    setNumber = setNumber,
                    reps = parseRepsInput(setInputs["$key:reps"] ?: exercise.reps.toString())
                        ?: exercise.reps,
                    loadKg = parseLoadKg(setInputs["$key:load"] ?: formatLoadInput(exercise.loadKg)),
                )
            }
        }

    YakuBackHandler(enabled = doneSets.isNotEmpty()) { confirmingExit = true }

    Column(modifier = modifier) {
        VerticalScrollContainer(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            WashiSheetHeader(
                title = "Treino em andamento",
                subtitle = plan.name,
                backLabel = "Voltar para o treino",
                onBack = ::requestExit,
            )
            Text(
                text = "${doneSets.size} de $totalSets séries",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Descanso entre séries",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RestOptionsSeconds.forEach { seconds ->
                    WashiFilterChip(
                        selected = restSeconds == seconds,
                        label = "${seconds}s",
                        onClick = { restSeconds = seconds },
                    )
                }
            }
            WashiHairline()

            plan.exercises.forEach { exercise ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(exercise.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Meta: ${formatSetsReps(exercise.sets, exercise.reps)} · ${formatLoadKg(exercise.loadKg)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    (1..exercise.sets).forEach { setNumber ->
                        val key = setKey(exercise, setNumber)
                        val done = key in doneSets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            WashiFilterChip(
                                selected = done,
                                label = "Série $setNumber",
                                onClick = {
                                    if (done) {
                                        doneSets = doneSets - key
                                    } else {
                                        doneSets = doneSets + key
                                        restEndsAt = epochNowMillis() + restSeconds * 1000L
                                    }
                                },
                            )
                            OutlinedTextField(
                                value = setInputs["$key:reps"] ?: exercise.reps.toString(),
                                onValueChange = { text ->
                                    setInputs = setInputs + ("$key:reps" to text.filter(Char::isDigit).take(3))
                                },
                                label = { Text("Reps") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            )
                            OutlinedTextField(
                                value = setInputs["$key:load"] ?: formatLoadInput(exercise.loadKg),
                                onValueChange = { text ->
                                    setInputs = setInputs + ("$key:load" to text.take(6))
                                },
                                label = { Text("kg") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            )
                        }
                    }
                }
            }

            WashiHairline()

            WashiPrimaryButton(
                text = "Concluir treino",
                onClick = { onFinish(performedSets()) },
                enabled = doneSets.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (restRemainingSeconds != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Descanso ${formatRestCountdown(restRemainingSeconds)}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                WashiTextButton(
                    text = "Pular",
                    onClick = { restEndsAt = null },
                    lacquer = false,
                )
            }
        }
    }

    if (confirmingExit) {
        WashiConfirmDialog(
            title = "Sair do treino?",
            message = "As séries marcadas serão descartadas.",
            confirmLabel = "Sair",
            dismissLabel = "Continuar treinando",
            onConfirm = {
                confirmingExit = false
                onCancel()
            },
            onDismiss = { confirmingExit = false },
        )
    }
}

private fun setKey(exercise: WorkoutExercise, setNumber: Int): String = "${exercise.id}:$setNumber"
