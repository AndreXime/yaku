package com.yaku.app.relogio

enum class AlarmRepeatMode(val storage: String, val label: String) {
    Once("once", "Uma vez"),
    Daily("daily", "Diariamente"),
    Weekdays("weekdays", "Seg–sex"),
    ;

    companion object {
        fun fromStorage(value: String): AlarmRepeatMode =
            entries.firstOrNull { it.storage == value } ?: Once
    }
}

data class AlarmItem(
    val id: Long = 0L,
    val name: String,
    val hour: Int,
    val minute: Int,
    val repeatMode: AlarmRepeatMode,
    val vibrate: Boolean,
    val enabled: Boolean,
) {
    fun timeLabel(): String =
        "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
}

const val AlarmSnoozeMinutes = 9
