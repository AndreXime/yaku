package com.yaku.app.settings

import com.yaku.app.data.YakuDatabase
import com.yaku.app.platform.epochNowMillis
import com.yaku.app.platform.formatUtcDateTime
import com.yaku.app.platform.todayIsoDateUtc

class BackupRepository(private val db: YakuDatabase) {
    fun exportBackup(): YakuBackup {
        val expenses = db.yakuQueries.selectAllExpenses().executeAsList().map { row ->
            ExpenseBackupDto(
                amount = row.amount,
                dateIso = row.entry_date,
                category = row.category,
                type = row.entry_type,
            )
        }
        val catalog = db.yakuQueries.selectAllCatalog().executeAsList().map { row ->
            CatalogBackupDto(
                title = row.title,
                category = row.media_type,
                status = row.status,
                rating = row.rating?.toInt(),
            )
        }
        val checklist = db.yakuQueries.selectAllChecklist().executeAsList().map { row ->
            ChecklistBackupDto(
                body = row.body,
                done = row.done != 0L,
            )
        }
        val quickNotes = db.yakuQueries.selectAllQuickNotes().executeAsList().map { row ->
            QuickNoteBackupDto(
                title = row.title,
                body = row.body,
                updatedAtEpochMillis = row.updated_at,
            )
        }
        val sessionsByPlan = db.yakuQueries.selectAllWorkoutSessions().executeAsList()
            .groupBy({ it.plan_id }, { it.finished_at })
        val workoutPlans = db.yakuQueries.selectAllWorkoutPlans().executeAsList().map { plan ->
            WorkoutPlanBackupDto(
                name = plan.name,
                exercises = db.yakuQueries.selectExercisesByPlan(plan.id).executeAsList().map { exercise ->
                    WorkoutExerciseBackupDto(
                        name = exercise.name,
                        sets = exercise.sets.toInt(),
                        reps = exercise.reps.toInt(),
                        loadKg = exercise.load_kg,
                    )
                },
                finishedAtEpochMillis = sessionsByPlan[plan.id].orEmpty(),
            )
        }
        return YakuBackup(
            version = 1,
            exportedAt = formatUtcDateTime(epochNowMillis()),
            expenses = expenses,
            catalog = catalog,
            checklist = checklist,
            quickNotes = quickNotes,
            workoutPlans = workoutPlans,
        )
    }

    fun replaceWith(backup: YakuBackup) {
        validateBackup(backup)?.let { error(it) }
        db.yakuQueries.transaction {
            db.yakuQueries.deleteAllExpenses()
            db.yakuQueries.deleteAllCatalog()
            db.yakuQueries.deleteAllChecklist()
            db.yakuQueries.deleteAllQuickNotes()
            db.yakuQueries.deleteAllWorkoutSessions()
            db.yakuQueries.deleteAllWorkoutExercises()
            db.yakuQueries.deleteAllWorkoutPlans()
            insertAll(backup)
        }
    }

    fun mergeWith(backup: YakuBackup) {
        validateBackup(backup)?.let { error(it) }
        db.yakuQueries.transaction {
            insertAll(backup)
        }
    }

    private fun insertAll(backup: YakuBackup) {
        backup.expenses.forEach { item ->
            db.yakuQueries.insertExpense(
                amount = item.amount,
                entry_date = item.dateIso,
                category = item.category,
                entry_type = item.type,
            )
        }
        backup.catalog.forEach { item ->
            db.yakuQueries.insertCatalog(
                title = item.title,
                media_type = item.category,
                status = item.status,
                rating = item.rating?.toLong(),
            )
        }
        backup.checklist.forEach { item ->
            db.yakuQueries.insertChecklistFull(
                body = item.body,
                done = if (item.done) 1 else 0,
            )
        }
        backup.quickNotes.forEach { item ->
            db.yakuQueries.insertQuickNote(
                title = item.title,
                body = item.body,
                updated_at = item.updatedAtEpochMillis,
            )
        }
        backup.workoutPlans.forEach { plan ->
            db.yakuQueries.insertWorkoutPlan(name = plan.name)
            val planId = db.yakuQueries.selectLastInsertRowId().executeAsOne()
            plan.exercises.forEachIndexed { position, exercise ->
                db.yakuQueries.insertWorkoutExercise(
                    plan_id = planId,
                    name = exercise.name,
                    sets = exercise.sets.toLong(),
                    reps = exercise.reps.toLong(),
                    load_kg = exercise.loadKg,
                    position = position.toLong(),
                )
            }
            plan.finishedAtEpochMillis.forEach { finishedAt ->
                db.yakuQueries.insertWorkoutSession(plan_id = planId, finished_at = finishedAt)
            }
        }
    }
}

fun suggestedBackupFileName(epochMillis: Long = epochNowMillis()): String =
    "yaku-backup-${todayIsoDateUtc(epochMillis)}.json"
