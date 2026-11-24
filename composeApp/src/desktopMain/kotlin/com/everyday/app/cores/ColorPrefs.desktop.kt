package com.everyday.app.cores

import java.util.prefs.Preferences

private val prefs: Preferences =
    Preferences.userRoot().node("com.everyday.app.cores")

actual fun loadColorHex(): String =
    prefs.get("color_hex", DEFAULT_COLOR_HEX)

actual fun saveColorHex(hex: String) {
    prefs.put("color_hex", hex)
    prefs.flush()
}
