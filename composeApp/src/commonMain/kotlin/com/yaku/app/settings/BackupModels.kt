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
    val alarms: List<AlarmBackupDto> = emptyList(),
    val calendarNotes: List<CalendarNoteBackupDto> = emptyList(),
    val hiddenHubKeys: List<String>? = null,
)

@Serializable
data class AlarmBackupDto(
    val name: String,
    val hour: Int,
    val minute: Int,
    val repeatMode: String,
    val vibrate: Boolean = true,
    val enabled: Boolean = true,
)

@Serializable
data class CalendarNoteBackupDto(
    val title: String,
    val anchorDateIso: String,
    val recurrence: String,
    val allDay: Boolean = true,
    val hour: Int = 9,
    val minute: Int = 0,
    val notify: Boolean = true,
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
    val detailedSessions: List<WorkoutSessionBackupDto> = emptyList(),
)

@Serializable
data class WorkoutSessionBackupDto(
    val finishedAtEpochMillis: Long,
    val sets: List<PerformedSetBackupDto> = emptyList(),
)

@Serializable
data class PerformedSetBackupDto(
    val exerciseName: String,
    val setNumber: Int,
    val reps: Int,
    val loadKg: Double,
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
    val alarms: Int,
    val calendarNotes: Int,
)

fun YakuBackup.summary(): BackupSummary =
    BackupSummary(
        expenses = expenses.size,
        catalog = catalog.size,
        checklist = checklist.size,
        quickNotes = quickNotes.size,
        workoutPlans = workoutPlans.size,
        alarms = alarms.size,
        calendarNotes = calendarNotes.size,
    )

fun BackupSummary.describe(): String =
    "$expenses gastos, $catalog catálogo, $checklist checklist, $quickNotes notas, " +
        "$workoutPlans treinos, $alarms alarmes e $calendarNotes anotações do calendário"
