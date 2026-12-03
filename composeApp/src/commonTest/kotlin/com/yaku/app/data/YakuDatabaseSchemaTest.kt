package com.yaku.app.data

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class YakuDatabaseSchemaTest {
    private val expectedTables = setOf(
        "expenseEntry",
        "catalogItem",
        "checklistItem",
        "quickNote",
        "workoutPlan",
        "workoutExercise",
        "workoutSession",
        "workoutSessionSet",
        "alarmItem",
        "calendarNote",
    )

    @Test
    fun createSchemaBuildsEveryTable() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        YakuDatabase.Schema.create(driver)

        val tables = driver.executeQuery(
            identifier = null,
            sql = "SELECT name FROM sqlite_master WHERE type = 'table'",
            mapper = { cursor ->
                val names = mutableSetOf<String>()
                while (cursor.next().value) cursor.getString(0)?.let(names::add)
                QueryResult.Value(names)
            },
            parameters = 0,
        ).value

        assertTrue(tables.containsAll(expectedTables), "faltam tabelas: ${expectedTables - tables}")
    }

    @Test
    fun lastInsertRowIdFollowsTheLatestInsert() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        YakuDatabase.Schema.create(driver)
        val queries = YakuDatabase(driver).yakuQueries

        queries.insertWorkoutPlan(name = "A")
        val first = queries.selectLastInsertRowId().executeAsOne()
        queries.insertWorkoutPlan(name = "B")
        val second = queries.selectLastInsertRowId().executeAsOne()

        assertEquals(first + 1, second)
    }
}
