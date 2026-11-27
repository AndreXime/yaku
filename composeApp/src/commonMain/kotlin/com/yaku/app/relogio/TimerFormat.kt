package com.yaku.app.relogio

fun formatDuration(totalMillis: Long): String {
    val safe = totalMillis.coerceAtLeast(0L)
    val hours = safe / 3_600_000
    val minutes = (safe % 3_600_000) / 60_000
    val seconds = (safe % 60_000) / 1_000
    val millis = safe % 1_000
    val ms = millis.toString().padStart(3, '0')
    return if (hours > 0) {
        "${hours.toString().padStart(2, '0')}:" +
            "${minutes.toString().padStart(2, '0')}:" +
            "${seconds.toString().padStart(2, '0')}." +
            ms
    } else {
        "${minutes.toString().padStart(2, '0')}:" +
            "${seconds.toString().padStart(2, '0')}." +
            ms
    }
}
