package com.otimizadordroid

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.BatteryManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.otimizadordroid.data.db.AppDatabase
import com.otimizadordroid.data.db.AppGroupDao
import com.otimizadordroid.data.db.AppGroupEntity
import com.otimizadordroid.data.repository.AppRepository
import com.otimizadordroid.data.repository.CompileMode
import com.otimizadordroid.data.repository.ScheduleRepository
import com.otimizadordroid.shizuku.DebugLog
import com.otimizadordroid.shizuku.ShizukuManager
import com.otimizadordroid.shizuku.ShizukuState
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

/**
 * Does the actual work of a scheduled group run: connects Shizuku, compiles every app
 * in the group, and records the result to history - shared between
 * [ScheduleAlarmReceiver] (the primary, exact-time trigger) and [ScheduleCheckWorker]
 * (a periodic safety net for cases an exact alarm might get lost, e.g. right after a
 * reboot before it's re-armed). Both call this the same way; only how/when they decide
 * "it's time" differs.
 */
object ScheduleRunner {

    suspend fun runGroup(context: Context, group: AppGroupEntity) {
        val appRepository = AppRepository(context)
        val scheduleRepository = ScheduleRepository(context)
        val groupDao: AppGroupDao = AppDatabase.getInstance(context).appGroupDao()
        val dao = AppDatabase.getInstance(context).appDao()
        val todayEpochDay = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())

        if (group.requireChargingOrMinBattery && !batteryOkFor(context, group)) {
            DebugLog.log("ScheduleRunner: skipping '${group.name}' - battery condition not met")
            return
        }

        val packages = groupDao.memberPackages(group.id)
        if (packages.isEmpty()) {
            groupDao.markRan(group.id, todayEpochDay)
            return
        }

        // Make sure Shizuku is actually connected before trying to compile anything -
        // give it a few seconds since the process may have just been woken up fresh.
        ShizukuManager.refreshState()
        var waited = 0
        while (ShizukuManager.state.value == ShizukuState.CONNECTING && waited < 5000) {
            delay(500)
            waited += 500
        }
        if (ShizukuManager.state.value != ShizukuState.AUTHORIZED) {
            DebugLog.log("ScheduleRunner: Shizuku not available, skipping '${group.name}'")
            notifyShizukuUnavailable(context)
            return
        }

        OptimizationService.start(context)
        var successCount = 0
        var errorCount = 0
        for (pkg in packages) {
            val entity = dao.getByPackage(pkg) ?: continue
            if (entity.isExcluded) continue
            val success = appRepository.optimizePackage(pkg, CompileMode.entries.first { it.flag == group.mode })
            if (success) successCount++ else errorCount++
        }
        OptimizationService.stop(context)

        groupDao.markRan(group.id, todayEpochDay)
        scheduleRepository.recordHistory(group.name, successCount, errorCount, group.mode)
        DebugLog.log("ScheduleRunner: finished '${group.name}' - $successCount ok, $errorCount erro(s)")
    }

    private fun batteryOkFor(context: Context, group: AppGroupEntity): Boolean {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager ?: return true
        if (batteryManager.isCharging) return true
        val level = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        return level >= group.minBatteryPercent
    }

    /** Throttled to at most once an hour so a Shizuku outage lasting all night doesn't
     *  spam a notification every time - the same underlying notification just updates. */
    private fun notifyShizukuUnavailable(context: Context) {
        val prefs = context.getSharedPreferences("schedule_worker_prefs", Context.MODE_PRIVATE)
        val lastNotified = prefs.getLong("last_shizuku_unavailable_notice", 0L)
        val now = System.currentTimeMillis()
        if (now - lastNotified < 60 * 60 * 1000L) return
        prefs.edit().putLong("last_shizuku_unavailable_notice", now).apply()

        val channelId = "schedule_shizuku_warning"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(
                NotificationChannel(channelId, "Agendamento - avisos", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val openAppIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentIntent = openAppIntent?.let {
            PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle("Otimização agendada não rodou")
            .setContentText("O Shizuku está desconectado. Abra o app Shizuku para reconectar - o agendamento tentará de novo automaticamente.")
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "O Shizuku está desconectado (comum quando o celular dorme profundamente com depuração sem fio ativa). " +
                    "Abra o app Shizuku para reconectar - o agendamento tentará de novo automaticamente na próxima verificação."
            ))
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()
        NotificationManagerCompat.from(context).notify(4202, notification)
    }
}
