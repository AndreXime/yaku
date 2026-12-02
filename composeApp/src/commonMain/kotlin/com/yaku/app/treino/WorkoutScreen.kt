package com.yaku.app.treino

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yaku.app.data.YakuDatabase
import com.yaku.app.platform.epochNowMillis
import com.yaku.app.platform.formatUtcDateBr
import com.yaku.app.ui.VerticalLazyContainer
import com.yaku.app.ui.WashiHairline
import com.yaku.app.ui.WashiPrimaryButton
import com.yaku.app.ui.WashiSheetHeader

private sealed interface WorkoutRoute {
    data object List : WorkoutRoute

    data class Plan(val planId: Long) : WorkoutRoute

    data class Session(val planId: Long) : WorkoutRoute
}

@Composable
fun WorkoutScreen(
    database: YakuDatabase,
    modifier: Modifier = Modifier,
) {
    val repository = remember(database) { WorkoutRepository(database) }
    var plans by remember { mutableStateOf(repository.listPlans()) }
    var route by remember { mutableStateOf<WorkoutRoute>(WorkoutRoute.List) }
    var newPlanName by remember { mutableStateOf("") }

    fun refresh() {
        plans = repository.listPlans()
    }

    when (val current = route) {
        WorkoutRoute.List -> VerticalLazyContainer(
            modifier = modifier,
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                WashiSheetHeader(
                    title = "Treino",
                    subtitle = "Seus treinos de academia",
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newPlanName,
                        onValueChange = { newPlanName = it.take(40) },
                        label = { Text("Nome do treino (ex.: Treino A)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    WashiPrimaryButton(
                        text = "Criar treino",
                        onClick = {
                            val name = newPlanName.trim()
                            if (name.isNotEmpty()) {
                                val id = repository.createPlan(name)
                                newPlanName = ""
                                refresh()
                                route = WorkoutRoute.Plan(id)
                            }
                        },
                        enabled = newPlanName.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            item { WashiHairline() }
            if (plans.isEmpty()) {
                item {
                    Text(
                        text = "Nenhum treino ainda.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(plans) { plan ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { route = WorkoutRoute.Plan(plan.id) },
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = plan.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = planSummary(plan),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    WashiHairline()
                }
            }
        }

        is WorkoutRoute.Plan -> plans.firstOrNull { it.id == current.planId }?.let { plan ->
            WorkoutPlanView(
                plan = plan,
                repository = repository,
                onChanged = { refresh() },
                onBack = { route = WorkoutRoute.List },
                onStart = { route = WorkoutRoute.Session(plan.id) },
                onDeleted = {
                    repository.deletePlan(plan.id)
                    refresh()
                    route = WorkoutRoute.List
                },
                modifier = modifier,
            )
        }

        is WorkoutRoute.Session -> plans.firstOrNull { it.id == current.planId }?.let { plan ->
            WorkoutSessionView(
                plan = plan,
                onFinish = {
                    repository.recordSession(plan.id, epochNowMillis())
                    refresh()
                    route = WorkoutRoute.Plan(plan.id)
                },
                onCancel = { route = WorkoutRoute.Plan(plan.id) },
                modifier = modifier,
            )
        }
    }
}

private fun planSummary(plan: WorkoutPlan): String {
    val count = "${plan.exercises.size} exercício(s)"
    val last = plan.lastFinishedAtEpochMillis
        ?.let { "último treino em ${formatUtcDateBr(it)}" }
        ?: "ainda não treinou"
    return "$count · $last"
}
