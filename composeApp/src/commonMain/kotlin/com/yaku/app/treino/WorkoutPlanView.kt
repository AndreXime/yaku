package com.yaku.app.treino

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.platform.formatLocalDateBr
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiConfirmDialog
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader
import com.yaku.app.ui.WashiTextButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val BlankExercise = WorkoutExercise(name = "", sets = 3, reps = 10, loadKg = 0.0)

private val ExerciseDraftSaver = Saver<WorkoutExercise?, Any>(
    save = { exercise ->
        exercise?.let { listOf(it.id, it.name, it.sets, it.reps, it.loadKg) }
    },
    restore = { saved ->
        val fields = saved as List<*>
        WorkoutExercise(
            id = fields[0] as Long,
            name = fields[1] as String,
            sets = fields[2] as Int,
            reps = fields[3] as Int,
            loadKg = fields[4] as Double,
        )
    },
)

@Composable
fun WorkoutPlanView(
    plan: WorkoutPlan,
    repository: WorkoutRepository,
    onChanged: () -> Unit,
    onBack: () -> Unit,
    onStart: () -> Unit,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var nameInput by rememberSaveable(plan.id) { mutableStateOf(plan.name) }
    var draft by rememberSaveable(plan.id, stateSaver = ExerciseDraftSaver) {
        mutableStateOf<WorkoutExercise?>(null)
    }
    var exerciseToRemoveId by rememberSaveable(plan.id) { mutableStateOf<Long?>(null) }
    var confirmingDelete by rememberSaveable(plan.id) { mutableStateOf(false) }
    val sessions by produceState<List<WorkoutSession>?>(null, plan.id, plan.lastFinishedAtEpochMillis) {
        value = withContext(Dispatchers.IO) { repository.recentSessions(plan.id) }
    }

    VerticalScrollContainer(
        modifier = modifier,
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = plan.name,
            subtitle = "Exercícios, séries e cargas",
            backLabel = "Voltar para treinos",
            onBack = onBack,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it.take(40) },
                label = { Text("Nome do treino") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            WashiTextButton(
                text = "Renomear",
                onClick = {
                    val name = nameInput.trim()
                    if (name.isNotEmpty()) {
                        repository.renamePlan(plan.id, name)
                        onChanged()
                    }
                },
                lacquer = true,
            )
        }

        WashiHairline()

        Text("Exercícios", style = MaterialTheme.typography.titleMedium)
        if (plan.exercises.isEmpty()) {
            Text(
                text = "Nenhum exercício ainda.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        plan.exercises.forEach { exercise ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(exercise.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${formatSetsReps(exercise.sets, exercise.reps)} · ${formatLoadKg(exercise.loadKg)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                WashiTextButton(
                    text = "Editar",
                    onClick = { draft = exercise },
                    lacquer = false,
                )
                WashiTextButton(
                    text = "Remover",
                    onClick = { exerciseToRemoveId = exercise.id },
                    lacquer = true,
                )
            }
        }

        val current = draft
        if (current == null) {
            WashiPrimaryButton(
                text = "Adicionar exercício",
                onClick = { draft = BlankExercise },
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            ExerciseEditor(
                initial = current,
                onSave = { exercise ->
                    if (exercise.id == 0L) {
                        repository.addExercise(plan.id, exercise)
                    } else {
                        repository.updateExercise(exercise)
                    }
                    draft = null
                    onChanged()
                },
                onCancel = { draft = null },
            )
        }

        WashiHairline()

        WashiPrimaryButton(
            text = "Iniciar treino",
            onClick = onStart,
            enabled = plan.exercises.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        )

        Text("Últimos treinos", style = MaterialTheme.typography.titleMedium)
        val loadedSessions = sessions
        if (loadedSessions?.isEmpty() == true) {
            Text(
                text = "Nenhum treino concluído ainda.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            loadedSessions?.forEach { session ->
                Column {
                    Text(
                        text = formatLocalDateBr(session.finishedAtEpochMillis),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = describeSession(session),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        WashiHairline()

        WashiTextButton(
            text = "Excluir treino",
            onClick = { confirmingDelete = true },
            modifier = Modifier.fillMaxWidth(),
            lacquer = true,
        )
    }

    val exerciseToRemove = plan.exercises.firstOrNull { it.id == exerciseToRemoveId }
    if (exerciseToRemove != null) {
        WashiConfirmDialog(
            title = "Remover exercício?",
            message = "${exerciseToRemove.name} sai deste treino.",
            confirmLabel = "Remover",
            onConfirm = {
                repository.deleteExercise(exerciseToRemove.id)
                exerciseToRemoveId = null
                onChanged()
            },
            onDismiss = { exerciseToRemoveId = null },
        )
    }

    if (confirmingDelete) {
        WashiConfirmDialog(
            title = "Excluir treino?",
            message = "${plan.name}, com exercícios e histórico, será apagado. Essa ação não pode ser desfeita.",
            confirmLabel = "Excluir",
            onConfirm = {
                confirmingDelete = false
                onDeleted()
            },
            onDismiss = { confirmingDelete = false },
        )
    }
}

@Composable
private fun ExerciseEditor(
    initial: WorkoutExercise,
    onSave: (WorkoutExercise) -> Unit,
    onCancel: () -> Unit,
) {
    var name by rememberSaveable(initial) { mutableStateOf(initial.name) }
    var setsInput by rememberSaveable(initial) { mutableStateOf(initial.sets.toString()) }
    var repsInput by rememberSaveable(initial) { mutableStateOf(initial.reps.toString()) }
    var loadInput by rememberSaveable(initial) { mutableStateOf(formatLoadInput(initial.loadKg)) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(40) },
            label = { Text("Exercício (ex.: Supino reto)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = setsInput,
                onValueChange = { setsInput = it.filter(Char::isDigit).take(2) },
                label = { Text("Séries") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            OutlinedTextField(
                value = repsInput,
                onValueChange = { repsInput = it.filter(Char::isDigit).take(3) },
                label = { Text("Repetições") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            OutlinedTextField(
                value = loadInput,
                onValueChange = { loadInput = it.take(6) },
                label = { Text("Carga (kg)") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WashiPrimaryButton(
                text = "Salvar exercício",
                onClick = {
                    onSave(
                        initial.copy(
                            name = name.trim(),
                            sets = setsInput.toIntOrNull()?.coerceIn(1, 20) ?: 1,
                            reps = repsInput.toIntOrNull()?.coerceIn(1, 100) ?: 1,
                            loadKg = parseLoadKg(loadInput),
                        ),
                    )
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.weight(1f),
            )
            WashiTextButton(
                text = "Cancelar",
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                lacquer = false,
            )
        }
    }
}