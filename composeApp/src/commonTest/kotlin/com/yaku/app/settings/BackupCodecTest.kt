package com.yaku.app.settings

import com.yaku.app.platform.formatUtcDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class BackupCodecTest {
    @Test
    fun encodeDecode_roundTrip() {
        val backup = YakuBackup(
            version = 1,
            exportedAt = "2026-11-26T12:00:00Z",
            expenses = listOf(
                ExpenseBackupDto(40.0, "2026-11-26", "Café", "Expense"),
            ),
            catalog = listOf(
                CatalogBackupDto("Celeste", "Jogo", "Done", rating = 5),
            ),
            checklist = listOf(
                ChecklistBackupDto("Comprar tinta", done = true),
            ),
        )
        val decoded = decodeBackup(encodeBackup(backup))
        assertEquals(backup, decoded)
        assertNull(validateBackup(decoded))
    }

    @Test
    fun decodeOldBackupWithoutNotesAndWorkouts() {
        val legacyJson = """{"version":1,"exportedAt":"2026-11-26T12:00:00Z","expenses":[],"catalog":[],"checklist":[]}"""
        val decoded = decodeBackup(legacyJson)
        assertEquals(emptyList(), decoded.quickNotes)
        assertEquals(emptyList(), decoded.workoutPlans)
        assertNull(validateBackup(decoded))
    }

    @Test
    fun validateRejectsWorkoutExerciseWithoutSets() {
        val backup = YakuBackup(
            version = 1,
            exportedAt = "2026-11-26T12:00:00Z",
            workoutPlans = listOf(
                WorkoutPlanBackupDto(
                    name = "Treino A",
                    exercises = listOf(WorkoutExerciseBackupDto("Agachamento", sets = 0, reps = 10, loadKg = 0.0)),
                ),
            ),
        )
        assertNotNull(validateBackup(backup))
    }

    @Test
    fun validateRejectsBadExpenseType() {
        val backup = YakuBackup(
            version = 1,
            exportedAt = "2026-11-26T12:00:00Z",
            expenses = listOf(
                ExpenseBackupDto(10.0, "2026-11-26", "X", "Nope"),
            ),
        )
        assertNotNull(validateBackup(backup))
    }

    @Test
    fun suggestedFileName_usesDate() {
        assertEquals("1970-01-01T00:00:00Z", formatUtcDateTime(0))
        assertEquals("yaku-backup-1970-01-01.json", suggestedBackupFileName(0))
    }
}
