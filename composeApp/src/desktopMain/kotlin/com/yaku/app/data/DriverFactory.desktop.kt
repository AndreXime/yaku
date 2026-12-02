package com.yaku.app.data

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File
import java.util.Properties

actual class DriverFactory {
    actual fun createDriver(): SqlDriver {
        val databaseDir = File(System.getProperty("user.home"), ".yaku")
        if (!databaseDir.exists()) {
            databaseDir.mkdirs()
        }
        val databaseFile = File(databaseDir, "yaku.db")
        val driver = JdbcSqliteDriver(
            url = "jdbc:sqlite:${databaseFile.absolutePath}",
            properties = Properties(),
        )
        migrateOrCreate(driver)
        return driver
    }
}

private fun migrateOrCreate(driver: SqlDriver) {
    val schema = YakuDatabase.Schema
    val currentVersion = readUserVersion(driver)

    if (!tableExists(driver, "catalogItem")) {
        schema.create(driver)
        return
    }

    // Bancos legados podem ter tabelas sem user_version alinhado.
    // Garante o schema atual de forma idempotente.
    if (!tableExists(driver, "expenseEntry")) {
        driver.execute(
            null,
            """
            CREATE TABLE expenseEntry (
              id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
              amount REAL NOT NULL,
              entry_date TEXT NOT NULL,
              category TEXT NOT NULL,
              entry_type TEXT NOT NULL
            )
            """.trimIndent(),
            0,
        )
    }

    if (!tableExists(driver, "exchangeRateCache")) {
        driver.execute(
            null,
            """
            CREATE TABLE exchangeRateCache (
              base TEXT NOT NULL PRIMARY KEY,
              rates_json TEXT NOT NULL,
              fetched_at INTEGER NOT NULL
            )
            """.trimIndent(),
            0,
        )
    }

    if (!tableExists(driver, "checklistItem")) {
        driver.execute(
            null,
            """
            CREATE TABLE checklistItem (
              id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
              body TEXT NOT NULL,
              done INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent(),
            0,
        )
    }

    if (!tableExists(driver, "alarmItem")) {
        driver.execute(
            null,
            """
            CREATE TABLE alarmItem (
              id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
              name TEXT NOT NULL,
              hour INTEGER NOT NULL,
              minute INTEGER NOT NULL,
              repeat_mode TEXT NOT NULL,
              vibrate INTEGER NOT NULL DEFAULT 1,
              enabled INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent(),
            0,
        )
    }

    if (!tableExists(driver, "holidayYearCache")) {
        driver.execute(
            null,
            """
            CREATE TABLE holidayYearCache (
              year INTEGER NOT NULL PRIMARY KEY,
              holidays_json TEXT NOT NULL,
              fetched_at INTEGER NOT NULL
            )
            """.trimIndent(),
            0,
        )
    }

    if (!tableExists(driver, "calendarNote")) {
        driver.execute(
            null,
            """
            CREATE TABLE calendarNote (
              id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
              title TEXT NOT NULL,
              anchor_date TEXT NOT NULL,
              recurrence TEXT NOT NULL,
              all_day INTEGER NOT NULL DEFAULT 1,
              hour INTEGER NOT NULL DEFAULT 9,
              minute INTEGER NOT NULL DEFAULT 0,
              notify INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent(),
            0,
        )
    }

    if (!tableExists(driver, "quickNote")) {
        driver.execute(
            null,
            """
            CREATE TABLE quickNote (
              id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
              title TEXT NOT NULL,
              body TEXT NOT NULL,
              updated_at INTEGER NOT NULL
            )
            """.trimIndent(),
            0,
        )
    }

    if (!tableExists(driver, "workoutPlan")) {
        driver.execute(
            null,
            """
            CREATE TABLE workoutPlan (
              id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
              name TEXT NOT NULL
            )
            """.trimIndent(),
            0,
        )
    }

    if (!tableExists(driver, "workoutExercise")) {
        driver.execute(
            null,
            """
            CREATE TABLE workoutExercise (
              id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
              plan_id INTEGER NOT NULL,
              name TEXT NOT NULL,
              sets INTEGER NOT NULL,
              reps INTEGER NOT NULL,
              load_kg REAL NOT NULL DEFAULT 0,
              position INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent(),
            0,
        )
    }

    if (!tableExists(driver, "workoutSession")) {
        driver.execute(
            null,
            """
            CREATE TABLE workoutSession (
              id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
              plan_id INTEGER NOT NULL,
              finished_at INTEGER NOT NULL
            )
            """.trimIndent(),
            0,
        )
    }

    if (currentVersion < schema.version) {
        writeUserVersion(driver, schema.version.toLong())
    }
}

private fun readUserVersion(driver: SqlDriver): Long =
    driver.executeQuery(
        identifier = null,
        sql = "PRAGMA user_version",
        mapper = { cursor ->
            QueryResult.Value(
                if (cursor.next().value) cursor.getLong(0) ?: 0L else 0L,
            )
        },
        parameters = 0,
    ).value

private fun writeUserVersion(driver: SqlDriver, version: Long) {
    driver.execute(null, "PRAGMA user_version = $version", 0)
}

private fun tableExists(driver: SqlDriver, tableName: String): Boolean =
    driver.executeQuery(
        identifier = null,
        sql = "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?",
        mapper = { cursor -> QueryResult.Value(cursor.next().value) },
        parameters = 1,
    ) {
        bindString(0, tableName)
    }.value
