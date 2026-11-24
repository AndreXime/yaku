package com.everyday.app.data

import app.cash.sqldelight.db.SqlDriver

expect class DriverFactory {
    fun createDriver(): SqlDriver
}

fun createDatabase(driverFactory: DriverFactory): EverydayDatabase =
    EverydayDatabase(driverFactory.createDriver())
