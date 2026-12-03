package com.yaku.app.treino

import com.yaku.app.data.WorkoutExercise as WorkoutExerciseEntity
import com.yaku.app.data.WorkoutSessionSet as WorkoutSessionSetEntity
import com.yaku.app.data.YakuDatabase

class WorkoutRepository(private val db: YakuDatabase) {
    fun listPlans(): List<WorkoutPlan> {
        val exercisesByPlan = db.yakuQueries.selectAllWorkoutExercises().executeAsList()
            .groupBy({ it.plan_id }, { it.toModel() })
        val lastFinishedByPlan = db.yakuQueries.selectLastSessionPerPlan().executeAsList()
            .associate { it.plan_id to it.last_finished_at }
        return db.yakuQueries.selectAllWorkoutPlans().executeAsList().map { plan ->
            WorkoutPlan(
                id = plan.id,
                name = plan.name,
                exercises = exercisesByPlan[plan.id].orEmpty(),
                lastFinishedAtEpochMillis = lastFinishedByPlan[plan.id],
            )
        }
    }

    fun createPlan(name: String): Long =
        db.yakuQueries.transactionWithResult {
            db.yakuQueries.insertWorkoutPlan(name = name.trim())
            db.yakuQueries.selectLastInsertRowId().executeAsOne()
        }

    fun renamePlan(id: Long, name: String) {
        db.yakuQueries.updateWorkoutPlanName(name = name.trim(), id = id)
    }

    fun deletePlan(id: Long) {
        db.yakuQueries.transaction {
            db.yakuQueries.deleteSessionSetsByPlan(id)
            db.yakuQueries.deleteExercisesByPlan(id)
            db.yakuQueries.deleteSessionsByPlan(id)
            db.yakuQueries.deleteWorkoutPlan(id)
        }
    }

    fun addExercise(planId: Long, exercise: WorkoutExercise) {
        db.yakuQueries.insertWorkoutExercise(
            plan_id = planId,
            name = exercise.name.trim(),
            sets = exercise.sets.toLong(),
            reps = exercise.reps.toLong(),
            load_kg = exercise.loadKg,
            position = exercisesOf(planId).size.toLong(),
        )
    }

    fun updateExercise(exercise: WorkoutExercise) {
        db.yakuQueries.updateWorkoutExercise(
            name = exercise.name.trim(),
            sets = exercise.sets.toLong(),
            reps = exercise.reps.toLong(),
            load_kg = exercise.loadKg,
            id = exercise.id,
        )
    }

    fun deleteExercise(id: Long) {
        db.yakuQueries.deleteWorkoutExercise(id)
    }

    fun recordSession(
        planId: Long,
        finishedAtEpochMillis: Long,
        sets: List<PerformedSet> = emptyList(),
    ) {
        db.yakuQueries.transaction {
            db.yakuQueries.insertWorkoutSession(plan_id = planId, finished_at = finishedAtEpochMillis)
            val sessionId = db.yakuQueries.selectLastInsertRowId().executeAsOne()
            sets.forEach { set ->
                db.yakuQueries.insertWorkoutSessionSet(
                    session_id = sessionId,
                    exercise_name = set.exerciseName,
                    set_number = set.setNumber.toLong(),
                    reps = set.reps.toLong(),
                    load_kg = set.loadKg,
                )
            }
        }
    }

    fun recentSessions(planId: Long, limit: Int = 5): List<WorkoutSession> {
        val setsBySession = db.yakuQueries.selectSessionSetsByPlan(planId).executeAsList()
            .groupBy({ it.session_id }, { it.toModel() })
        return db.yakuQueries.selectRecentWorkoutSessions(planId = planId, sessionLimit = limit.toLong())
            .executeAsList()
            .map { row ->
                WorkoutSession(
                    id = row.id,
                    finishedAtEpochMillis = row.finished_at,
                    sets = setsBySession[row.id].orEmpty(),
                )
            }
    }

    private fun exercisesOf(planId: Long): List<WorkoutExercise> =
        db.yakuQueries.selectExercisesByPlan(planId).executeAsList().map { it.toModel() }
}

private fun WorkoutExerciseEntity.toModel(): WorkoutExercise =
    WorkoutExercise(
        id = id,
        name = name,
        sets = sets.toInt(),
        reps = reps.toInt(),
        loadKg = load_kg,
    )

private fun WorkoutSessionSetEntity.toModel(): PerformedSet =
    PerformedSet(
        exerciseName = exercise_name,
        setNumber = set_number.toInt(),
        reps = reps.toInt(),
        loadKg = load_kg,
    )
