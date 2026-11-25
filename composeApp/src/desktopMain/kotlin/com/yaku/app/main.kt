package com.yaku.app

import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.res.useResource
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.yaku.app.data.DriverFactory
import com.yaku.app.data.createDatabase
import com.yaku.app.ui.YakuWindowTitleBar

fun main() = application {
    val database = createDatabase(DriverFactory())
    val windowState = rememberWindowState(placement = WindowPlacement.Maximized)
    val appIcon = remember {
        BitmapPainter(useResource("app_icon.png", ::loadImageBitmap))
    }
    Window(
        onCloseRequest = ::exitApplication,
        title = "Yaku",
        icon = appIcon,
        state = windowState,
        undecorated = true,
    ) {
        App(
            database = database,
            titleBar = { screenTitle, showBack, onBack ->
                YakuWindowTitleBar(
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
