package com.everyday.app.cores

const val DEFAULT_COLOR_HEX = "#0B5C55"

expect fun loadColorHex(): String

expect fun saveColorHex(hex: String)
