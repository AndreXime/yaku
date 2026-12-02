package com.yaku.app.platform

fun formatUtcDateBr(epochMillis: Long): String =
    formatUtcDateTime(epochMillis).take(10).split("-").reversed().joinToString("/")
