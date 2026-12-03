package com.yaku.app.platform

import java.awt.Toolkit

actual fun signalRestFinished() {
    runCatching { Toolkit.getDefaultToolkit().beep() }
}
