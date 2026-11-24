package com.everyday.app.data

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
        return JdbcSqliteDriver(
            url = "jdbc:sqlite:${databaseFile.absolutePath}",
            properties = Properties(),
            schema = EverydayDatabase.Schema,
        )
    }
}
