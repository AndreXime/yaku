package com.yaku.app.treino

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.yaku.app.data.YakuDatabase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WorkoutRepositoryTest {
    private fun repository(): WorkoutRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        YakuDatabase.Schema.create(driver)
        return WorkoutRepository(YakuDatabase(driver))
    }

    private val performed = listOf(
        PerformedSet("Supino", 1, 10, 40.0),
        PerformedSet("Supino", 2, 8, 42.5),
    )

    @Test
    fun sessionKeepsTheRepsAndLoadActuallyDone() {
        val repository = repository()
        val planId = repository.createPlan("Treino A")

        repository.recordSession(planId, finishedAtEpochMillis = 1_000L, sets = performed)

        val session = repository.recentSessions(planId).single()
        assertEquals(1_000L, session.finishedAtEpochMillis)
        assertEquals(performed, session.sets)
    }

    @Test
    fun sessionsKeepTheirOwnSets() {
        val repository = repository()
        val planId = repository.createPlan("Treino A")
        repository.recordSession(planId, 1_000L, performed)
        repository.recordSession(planId, 2_000L, listOf(PerformedSet("Remada", 1, 12, 30.0)))
        repository.recordSession(planId, 3_000L)

        val sessions = repository.recentSessions(planId)

        assertEquals(listOf(3_000L, 2_000L, 1_000L), sessions.map { it.finishedAtEpochMillis })
        assertEquals(listOf(0, 1, 2), sessions.map { it.sets.size })
    }

    @Test
    fun deletingAPlanRemovesItsSessionSets() {
        val repository = repository()
        val planId = repository.createPlan("Treino A")
        repository.recordSession(planId, 1_000L, performed)

        repository.deletePlan(planId)

        assertTrue(repository.listPlans().isEmpty())
        assertTrue(repository.recentSessions(planId).isEmpty())
    }

    @Test
    fun describeSessionSummarizesVolume() {
        val session = WorkoutSession(1, 1_000L, performed)
        assertEquals("2 série(s) · volume 740kg", describeSession(session))
        assertEquals("sem detalhes das séries", describeSession(WorkoutSession(2, 1_000L)))
    }
}
