package com.otimizadordroid.shizuku

import android.content.Context
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * A debug log the user can turn on right before reproducing a bug, then turn back off
 * to export it (see LogExporter).
 *
 * IMPORTANT: this writes to a file on disk (the app's private storage), not just an
 * in-memory list. The original in-memory version was useless for exactly the case it
 * was meant to help with - if the app crashes or gets killed while reproducing a bug,
 * an in-memory log dies with the process and there's nothing left to export. Writing
 * each line to disk immediately means whatever was logged up to the moment of a crash
 * is still there afterward.
 */
object DebugLog {
    private var logFile: File? = null
    private val _enabled = MutableStateFlow(false)
    val enabled: StateFlow<Boolean> = _enabled

    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())

    /** Call once, e.g. from the Application class, before anything might call log(). */
    fun init(context: Context) {
        if (logFile != null) return
        logFile = File(context.applicationContext.filesDir, "debug_log.txt")
    }

    fun setEnabled(value: Boolean) {
        _enabled.value = value
        if (value) {
            runCatching { logFile?.writeText("") }
            // Device info first thing in every session - the same bug can behave very
            // differently across brands (see the whole battery-optimization saga with
            // Xiaomi/Samsung earlier), so knowing exactly which device produced a given
            // log is often the difference between reproducing an issue and not.
            log(
                "Dispositivo: ${Build.MANUFACTURER} ${Build.MODEL} " +
                    "(${Build.DEVICE}) - Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
            )
        }
    }

    fun log(message: String) {
        if (!_enabled.value) return
        val line = "[${timeFormat.format(Date())}] $message\n"
        runCatching { logFile?.appendText(line) }
    }

    fun snapshot(): List<String> {
        val file = logFile ?: return emptyList()
        if (!file.exists()) return emptyList()
        return runCatching { file.readLines() }.getOrDefault(emptyList())
    }
}
