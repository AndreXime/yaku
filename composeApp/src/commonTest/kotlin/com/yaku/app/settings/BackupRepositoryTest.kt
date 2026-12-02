package com.yaku.app.settings

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.yaku.app.data.YakuDatabase
import kotlin.test.Test
import kotlin.test.assertEquals

class BackupRepositoryTest {
    private fun repository(): BackupRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        YakuDatabase.Schema.create(driver)
        return BackupRepository(YakuDatabase(driver))
    }

    private fun sampleBackup() = YakuBackup(
        version = 1,
        exportedAt = "2026-11-26T12:00:00Z",
        expenses = listOf(
            ExpenseBackupDto(20.0, "2026-11-01", "Mercado", "Expense"),
            ExpenseBackupDto(100.0, "2026-11-02", "Salário", "Income"),
        ),
        catalog = listOf(
            CatalogBackupDto("Duna", "Filme", "WantTo", rating = null),
        ),
        checklist = listOf(
            ChecklistBackupDto("Ler capítulo", done = false),
            ChecklistBackupDto("Enviar prova", done = true),
        ),
    )

    @Test
    fun replaceClearsAndLoads() {
        val repository = repository()
        repository.mergeWith(sampleBackup())
        repository.replaceWith(
            sampleBackup().copy(
                expenses = listOf(
                    ExpenseBackupDto(5.0, "2026-11-26", "Bonde", "Expense"),
                ),
                catalog = emptyList(),
                checklist = emptyList(),
            ),
        )
        val exported = repository.exportBackup()
        assertEquals(1, exported.expenses.size)
        assertEquals(0, exported.catalog.size)
        assertEquals(0, exported.checklist.size)
        assertEquals(5.0, exported.expenses.single().amount)
    }

    @Test
    fun mergeAppends() {
        val repository = repository()
        repository.mergeWith(sampleBackup())
        repository.mergeWith(sampleBackup())
        val exported = repository.exportBackup()
        assertEquals(4, exported.expenses.size)
        assertEquals(2, exported.catalog.size)
        assertEquals(4, exported.checklist.size)
    }

    @Test
    fun workoutsAndNotesSurviveExportAndImport() {
        val source = repository()
        val backup = sampleBackup().copy(
            quickNotes = listOf(QuickNoteBackupDto("Lista", "Pão e leite", 1_000L)),
            workoutPlans = listOf(
                WorkoutPlanBackupDto(
                    name = "Treino A",
                    exercises = listOf(
                        WorkoutExerciseBackupDto("Supino", sets = 3, reps = 10, loadKg = 40.0),
                        WorkoutExerciseBackupDto("Remada", sets = 4, reps = 8, loadKg = 32.5),
                    ),
                    finishedAtEpochMillis = listOf(2_000L, 3_000L),
                ),
            ),
        )
        source.mergeWith(backup)
        val exported = source.exportBackup()

        assertEquals(backup.quickNotes, exported.quickNotes)
        assertEquals(backup.workoutPlans, exported.workoutPlans)

        val target = repository()
        target.replaceWith(exported)
        assertEquals(backup.workoutPlans, target.exportBackup().workoutPlans)
    }

    @Test
    fun replaceClearsWorkoutsAndNotes() {
        val repository = repository()
        repository.mergeWith(
            sampleBackup().copy(
                quickNotes = listOf(QuickNoteBackupDto("Nota", "Texto", 1_000L)),
                workoutPlans = listOf(WorkoutPlanBackupDto("Treino B")),
            ),
        )
        repository.replaceWith(sampleBackup())
        val exported = repository.exportBackup()
        assertEquals(0, exported.quickNotes.size)
        assertEquals(0, exported.workoutPlans.size)
    }
}
