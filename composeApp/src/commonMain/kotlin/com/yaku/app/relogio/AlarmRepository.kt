package com.yaku.app.relogio

import com.yaku.app.data.AlarmItem as AlarmItemEntity
import com.yaku.app.data.YakuDatabase

class AlarmRepository(private val db: YakuDatabase) {
    fun list(): List<AlarmItem> =
        db.yakuQueries.selectAllAlarms().executeAsList().map { it.toModel() }

    fun listEnabled(): List<AlarmItem> =
        db.yakuQueries.selectEnabledAlarms().executeAsList().map { it.toModel() }

    fun get(id: Long): AlarmItem? =
        db.yakuQueries.selectAlarmById(id).executeAsOneOrNull()?.toModel()

    fun insert(item: AlarmItem): Long {
        db.yakuQueries.insertAlarm(
            name = item.name.trim().ifBlank { "Alarme" },
            hour = item.hour.toLong(),
            minute = item.minute.toLong(),
            repeat_mode = item.repeatMode.storage,
            vibrate = if (item.vibrate) 1L else 0L,
            enabled = if (item.enabled) 1L else 0L,
        )
        return db.yakuQueries.selectAllAlarms().executeAsList().maxOf { it.id }
    }

    fun update(item: AlarmItem) {
        db.yakuQueries.updateAlarm(
            name = item.name.trim().ifBlank { "Alarme" },
            hour = item.hour.toLong(),
            minute = item.minute.toLong(),
            repeat_mode = item.repeatMode.storage,
            vibrate = if (item.vibrate) 1L else 0L,
            enabled = if (item.enabled) 1L else 0L,
            id = item.id,
        )
    }

    fun setEnabled(id: Long, enabled: Boolean) {
        db.yakuQueries.setAlarmEnabled(
            enabled = if (enabled) 1L else 0L,
            id = id,
        )
    }

    fun delete(id: Long) {
        db.yakuQueries.deleteAlarm(id)
    }
}

private fun AlarmItemEntity.toModel(): AlarmItem =
    AlarmItem(
        id = id,
        name = name,
        hour = hour.toInt(),
        minute = minute.toInt(),
        repeatMode = AlarmRepeatMode.fromStorage(repeat_mode),
        vibrate = vibrate != 0L,
        enabled = enabled != 0L,
    )
