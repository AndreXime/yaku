package com.everyday.app.data

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File
import java.util.Properties

actual class DriverFactory {
    actual fun createDriver(): SqlDriver {
        val databaseDir = File(System.getProperty("user.home"), ".everyday")
        if (!databaseDir.exists()) {
            databaseDir.mkdirs()
        }
        val databaseFile = File(databaseDir, "everyday.db")
        val driver = JdbcSqliteDriver(
            url = "jdbc:sqlite:${databaseFile.absolutePath}",
            properties = Properties(),
        )
        migrateOrCreate(driver)
        return driver
    }
}

private fun migrateOrCreate(driver: SqlDriver) {
    val schema = EverydayDatabase.Schema
    val currentVersion = readUserVersion(driver)
    when {
        currentVersion == 0L && !tableExists(driver, "catalogItem") -> {
            schema.create(driver)
        }
        currentVersion == 0L -> {
            // Banco legado criado sem user_version: marca como v1 e aplica migrations.
            writeUserVersion(driver, 1L)
            if (schema.version > 1) {
                schema.migrate(driver, oldVersion = 1, newVersion = schema.version)
            }
        }
        currentVersion < schema.version -> {
            schema.migrate(driver, oldVersion = currentVersion, newVersion = schema.version)
        }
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
