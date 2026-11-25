package com.everyday.app

import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.res.useResource
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.everyday.app.data.DriverFactory
import com.everyday.app.data.createDatabase
import com.everyday.app.ui.EverydayWindowTitleBar

fun main() = application {
    val database = createDatabase(DriverFactory())
    val windowState = rememberWindowState(placement = WindowPlacement.Maximized)
    val appIcon = remember {
        BitmapPainter(useResource("app_icon.png", ::loadImageBitmap))
    }
    Window(
        onCloseRequest = ::exitApplication,
        title = "Everyday",
        icon = appIcon,
        state = windowState,
        undecorated = true,
    ) {
        App(
            database = database,
            titleBar = { screenTitle, showBack, onBack ->
                EverydayWindowTitleBar(
                    screenTitle = screenTitle,
                    showBack = showBack,
                    onBack = onBack,
                    windowState = windowState,
                    onClose = ::exitApplication,
                )
            },
        )
    }
}
