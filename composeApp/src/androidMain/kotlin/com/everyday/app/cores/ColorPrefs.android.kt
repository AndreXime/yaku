package com.everyday.app.cores

import android.content.Context
import com.everyday.app.platform.AndroidAppContext

actual fun loadColorHex(): String {
    val prefs = AndroidAppContext.context.getSharedPreferences("everyday_cores", Context.MODE_PRIVATE)
    return prefs.getString("color_hex", DEFAULT_COLOR_HEX) ?: DEFAULT_COLOR_HEX
}

actual fun saveColorHex(hex: String) {
    val prefs = AndroidAppContext.context.getSharedPreferences("everyday_cores", Context.MODE_PRIVATE)
    prefs.edit().putString("color_hex", hex).apply()
}
