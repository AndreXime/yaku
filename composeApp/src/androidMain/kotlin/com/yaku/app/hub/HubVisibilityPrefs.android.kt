package com.yaku.app.hub

import android.content.Context
import com.yaku.app.platform.AndroidAppContext

private fun prefs() =
    AndroidAppContext.context.getSharedPreferences("yaku_hub", Context.MODE_PRIVATE)

actual fun isHubCardVisible(key: String): Boolean =
    prefs().getBoolean(key, true)

actual fun setHubCardVisible(key: String, visible: Boolean) {
    prefs().edit().putBoolean(key, visible).apply()
}
