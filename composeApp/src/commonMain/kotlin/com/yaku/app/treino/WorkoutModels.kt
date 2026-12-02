package com.yaku.app.treino

data class WorkoutExercise(
    val id: Long = 0L,
    val name: String,
    val sets: Int,
    val reps: Int,
    val loadKg: Double,
)

data class WorkoutPlan(
    val id: Long = 0L,
    val name: String,
    val exercises: List<WorkoutExercise>,
    val lastFinishedAtEpochMillis: Long?,
)

data class WorkoutSession(
    val id: Long,
    val finishedAtEpochMillis: Long,
)

fun parseLoadKg(text: String): Double =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0

fun formatLoadKg(loadKg: Double): String {
    if (loadKg == 0.0) return "sem carga"
    val number = if (loadKg % 1.0 == 0.0) loadKg.toLong().toString() else loadKg.toString()
    return "${number}kg"
}

fun formatSetsReps(sets: Int, reps: Int): String = "${sets}x$reps"
