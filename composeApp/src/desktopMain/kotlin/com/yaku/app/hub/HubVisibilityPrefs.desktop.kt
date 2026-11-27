package com.yaku.app.hub

import java.util.prefs.Preferences

private val prefs: Preferences =
    Preferences.userRoot().node("com.yaku.app.hub")

actual fun isHubCardVisible(key: String): Boolean =
    prefs.getBoolean(key, true)

actual fun setHubCardVisible(key: String, visible: Boolean) {
    prefs.putBoolean(key, visible)
    prefs.flush()
}
