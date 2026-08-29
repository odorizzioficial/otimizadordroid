package com.otimizadordroid.shizuku

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Hooks into [Thread.setDefaultUncaughtExceptionHandler] to write the full stack trace
 * of any crash to a file BEFORE the process dies - without this, a crash's exact cause
 * is only visible in `adb logcat` at the moment it happens, which isn't something most
 * users can capture. Afterward, the user can export this file the same way as the
 * regular debug log (see LogExporter), turning "the app just closed" into an actual,
 * readable reason.
 */
object CrashLogger {
    private var crashFile: File? = null

    fun init(context: Context) {
        if (crashFile != null) return
        crashFile = File(context.applicationContext.filesDir, "last_crash.txt")

        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                val timestamp = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
                crashFile?.writeText("Crash em $timestamp (thread: ${thread.name})\n\n$sw")
            }
            // Always hand off to the previous handler afterward so normal Android
            // crash behavior (the system dialog, process restart, etc.) still happens.
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    fun hasCrashLog(): Boolean = crashFile?.exists() == true

    fun readCrashLog(): String? {
        val file = crashFile ?: return null
        if (!file.exists()) return null
        return runCatching { file.readText() }.getOrNull()
    }

    fun clear() {
        crashFile?.delete()
    }
}
