package com.yaku.app.data

import app.cash.sqldelight.db.SqlDriver

expect class DriverFactory {
    fun createDriver(): SqlDriver
}

fun createDatabase(driverFactory: DriverFactory): YakuDatabase =
    YakuDatabase(driverFactory.createDriver())
