package com.yaku.app.treino

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yaku.app.ui.VerticalScrollContainer
import com.yaku.app.ui.WashiFilterChip
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader

private val DoneSetsSaver = Saver<Set<String>, Any>(
    save = { it.toList() },
    restore = { saved -> (saved as List<*>).filterIsInstance<String>().toSet() },
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutSessionView(
    plan: WorkoutPlan,
    onFinish: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var doneSets by rememberSaveable(plan.id, stateSaver = DoneSetsSaver) {
        mutableStateOf(emptySet<String>())
    }
    val totalSets = plan.exercises.sumOf { it.sets }

    VerticalScrollContainer(
        modifier = modifier,
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WashiSheetHeader(
            title = "Treino em andamento",
            subtitle = plan.name,
            backLabel = "Voltar para o treino",
            onBack = onCancel,
        )
        Text(
            text = "${doneSets.size} de $totalSets séries",
            style = MaterialTheme.typography.titleMedium,
        )
        WashiHairline()

        plan.exercises.forEach { exercise ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(exercise.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "${formatSetsReps(exercise.sets, exercise.reps)} · ${formatLoadKg(exercise.loadKg)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    (1..exercise.sets).forEach { setNumber ->
                        val key = "${exercise.id}:$setNumber"
                        WashiFilterChip(
                            selected = key in doneSets,
                            label = "Série $setNumber",
                            onClick = {
                                doneSets = if (key in doneSets) doneSets - key else doneSets + key
                            },
                        )
                    }
                }
            }
        }

        WashiHairline()

        WashiPrimaryButton(
            text = "Concluir treino",
            onClick = onFinish,
            enabled = doneSets.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
