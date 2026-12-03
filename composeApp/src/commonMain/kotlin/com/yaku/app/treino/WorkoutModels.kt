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

data class PerformedSet(
    val exerciseName: String,
    val setNumber: Int,
    val reps: Int,
    val loadKg: Double,
)

data class WorkoutSession(
    val id: Long,
    val finishedAtEpochMillis: Long,
    val sets: List<PerformedSet> = emptyList(),
)

fun totalVolumeKg(sets: List<PerformedSet>): Double =
    sets.sumOf { it.reps * it.loadKg }

fun formatVolumeKg(volumeKg: Double): String {
    val rounded = kotlin.math.round(volumeKg * 10) / 10
    val number = if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
    return "${number}kg"
}

fun describeSession(session: WorkoutSession): String {
    if (session.sets.isEmpty()) return "sem detalhes das séries"
    val volume = totalVolumeKg(session.sets)
    val sets = "${session.sets.size} série(s)"
    return if (volume > 0.0) "$sets · volume ${formatVolumeKg(volume)}" else sets
}

fun formatRestCountdown(remainingSeconds: Int): String {
    val safe = remainingSeconds.coerceAtLeast(0)
    return "${safe / 60}:${(safe % 60).toString().padStart(2, '0')}"
}

fun parseRepsInput(text: String): Int? =
    text.trim().toIntOrNull()?.takeIf { it in 0..999 }

fun parseLoadKg(text: String): Double =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0

fun formatLoadKg(loadKg: Double): String {
    if (loadKg == 0.0) return "sem carga"
    val number = if (loadKg % 1.0 == 0.0) loadKg.toLong().toString() else loadKg.toString()
    return "${number}kg"
}

fun formatLoadInput(loadKg: Double): String =
    if (loadKg == 0.0) "" else formatLoadKg(loadKg).removeSuffix("kg")

fun formatSetsReps(sets: Int, reps: Int): String = "${sets}x$reps"
