package com.everyday.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.everyday.app.data.DriverFactory
import com.everyday.app.data.createDatabase

fun main() = application {
    val database = createDatabase(DriverFactory())
    Window(
        onCloseRequest = ::exitApplication,
        title = "Everyday",
    ) {
        App(database = database)
    }
}
