package com.yaku.app.cores

const val DEFAULT_COLOR_HEX = "#B8422A"

expect fun loadColorHex(): String

expect fun saveColorHex(hex: String)
