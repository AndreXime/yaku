package com.yaku.app.settings

import kotlinx.serialization.Serializable

@Serializable
data class YakuBackup(
    val version: Int = 1,
    val exportedAt: String,
    val expenses: List<ExpenseBackupDto> = emptyList(),
    val catalog: List<CatalogBackupDto> = emptyList(),
    val checklist: List<ChecklistBackupDto> = emptyList(),
    val quickNotes: List<QuickNoteBackupDto> = emptyList(),
    val workoutPlans: List<WorkoutPlanBackupDto> = emptyList(),
)

@Serializable
data class ExpenseBackupDto(
    val amount: Double,
    val dateIso: String,
    val category: String,
    val type: String,
)

@Serializable
data class CatalogBackupDto(
    val title: String,
    val category: String,
    val status: String,
    val rating: Int? = null,
)

@Serializable
data class ChecklistBackupDto(
    val body: String,
    val done: Boolean = false,
)

@Serializable
data class QuickNoteBackupDto(
    val title: String,
    val body: String,
    val updatedAtEpochMillis: Long,
)

@Serializable
data class WorkoutPlanBackupDto(
    val name: String,
    val exercises: List<WorkoutExerciseBackupDto> = emptyList(),
    val finishedAtEpochMillis: List<Long> = emptyList(),
)

@Serializable
data class WorkoutExerciseBackupDto(
    val name: String,
    val sets: Int,
    val reps: Int,
    val loadKg: Double,
)

data class BackupSummary(
    val expenses: Int,
    val catalog: Int,
    val checklist: Int,
    val quickNotes: Int,
    val workoutPlans: Int,
)

fun YakuBackup.summary(): BackupSummary =
    BackupSummary(
        expenses = expenses.size,
        catalog = catalog.size,
        checklist = checklist.size,
        quickNotes = quickNotes.size,
        workoutPlans = workoutPlans.size,
    )

fun BackupSummary.describe(): String =
    "$expenses gastos, $catalog catálogo, $checklist checklist, $quickNotes notas e $workoutPlans treinos"
