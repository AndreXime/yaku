package com.everyday.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.everyday.app.data.DriverFactory
import com.everyday.app.data.createDatabase

fun main() = application {
    val database = createDatabase(DriverFactory())
    val windowState = rememberWindowState(placement = WindowPlacement.Fullscreen)
    Window(
        onCloseRequest = ::exitApplication,
        title = "Everyday",
        state = windowState,
    ) {
        App(database = database)
    }
}
