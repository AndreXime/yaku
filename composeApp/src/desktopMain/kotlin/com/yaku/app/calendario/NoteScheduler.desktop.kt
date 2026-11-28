package com.yaku.app.calendario

import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.image.BufferedImage
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import javax.swing.SwingUtilities

actual object NoteScheduler {
    private val executor = Executors.newSingleThreadScheduledExecutor { runnable ->
        Thread(runnable, "yaku-calendar-notes").apply { isDaemon = true }
    }
    private val jobs = ConcurrentHashMap<Long, ScheduledFuture<*>>()
    private var trayIcon: TrayIcon? = null

    actual fun schedule(note: CalendarNote) {
        cancel(note.id)
        if (!note.notify) return
        val triggerAt = nextNoteTriggerEpochMillis(note) ?: return
        val delay = (triggerAt - System.currentTimeMillis()).coerceAtLeast(0L)
        val future = executor.schedule({
            showNotification(note.title)
            if (note.recurrence != NoteRecurrence.Once) {
                schedule(note)
            }
        }, delay, TimeUnit.MILLISECONDS)
        jobs[note.id] = future
    }

    actual fun cancel(noteId: Long) {
        jobs.remove(noteId)?.cancel(false)
    }

    actual fun rescheduleAll(notes: List<CalendarNote>) {
        notes.filter { it.notify }.forEach { schedule(it) }
    }

    actual fun requestNotificationPermissionIfNeeded() = Unit

    private fun showNotification(title: String) {
        if (!SystemTray.isSupported()) return
        SwingUtilities.invokeLater {
            val tray = SystemTray.getSystemTray()
            val icon = trayIcon ?: TrayIcon(dummyImage(), "Yaku").also {
                it.isImageAutoSize = true
                runCatching { tray.add(it) }
                trayIcon = it
            }
            icon.displayMessage("Yaku", title, TrayIcon.MessageType.INFO)
        }
    }

    private fun dummyImage(): BufferedImage =
        BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB).apply {
            val g = createGraphics()
            g.color = java.awt.Color(0xB8, 0x42, 0x2A)
            g.fillRect(0, 0, 16, 16)
            g.dispose()
        }
}
