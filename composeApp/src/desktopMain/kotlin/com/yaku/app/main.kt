package com.yaku.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.yaku.app.data.DriverFactory
import com.yaku.app.data.createDatabase
import com.yaku.app.ui.YakuWindowTitleBar
import org.jetbrains.compose.resources.painterResource
import yaku.composeapp.generated.resources.Res
import yaku.composeapp.generated.resources.app_icon

fun main() = application {
    val database = createDatabase(DriverFactory())
    val windowState = rememberWindowState(placement = WindowPlacement.Maximized)
    Window(
        onCloseRequest = ::exitApplication,
        title = "Yaku",
        icon = painterResource(Res.drawable.app_icon),
        state = windowState,
        undecorated = true,
    ) {
        App(
            database = database,
            titleBar = { screenTitle ->
                YakuWindowTitleBar(
                    screenTitle = screenTitle,
                    windowState = windowState,
                    onClose = ::exitApplication,
                )
            },
        )
    }
}
