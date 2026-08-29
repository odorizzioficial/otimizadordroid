package com.otimizadordroid

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.otimizadordroid.data.db.AppDatabase
import com.otimizadordroid.data.db.AppGroupEntity
import java.util.Calendar

/**
 * Arms/disarms an exact alarm (via [AlarmManager]) for each group's schedule - this is
 * the PRIMARY trigger mechanism, replacing the earlier WorkManager-only approach that
 * could only check every ~15 minutes. AlarmManager's exact alarms can fire at a precise
 * time even while the device is in Doze, which is exactly what's needed for "run at
 * 03:30:00", not "run sometime in the next 15 minutes after 03:30".
 *
 * One important limitation: exact alarms do NOT survive a device reboot on their own -
 * [ScheduleBootReceiver] re-arms every enabled group's alarm after BOOT_COMPLETED, and
 * [ScheduleAlarmReceiver] re-arms the NEXT occurrence every time an alarm fires, so in
 * normal operation each schedule always has its next trigger already queued up.
 */
object ScheduleAlarmScheduler {
    private const val EXTRA_GROUP_ID = "groupId"

    private fun pendingIntentFor(context: Context, groupId: Long): PendingIntent {
        val intent = Intent(context, ScheduleAlarmReceiver::class.java).apply {
            putExtra(EXTRA_GROUP_ID, groupId)
        }
        return PendingIntent.getBroadcast(
            context,
            groupId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Whether the OS will actually let this app schedule EXACT alarms right now.
     *  Android 12+ requires the user to grant this explicitly (see
     *  [requestExactAlarmPermission]) unless the app qualifies for an auto-grant
     *  exemption, which a general-purpose optimizer app like this doesn't. */
    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    /** Sends the user to the system screen where they grant the exact-alarm
     *  permission - there's no in-app runtime prompt for this one, only a settings
     *  deep link. */
    fun requestExactAlarmPermission(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        runCatching {
            val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = android.net.Uri.parse("package:${context.packageName}")
            }
            context.startActivity(intent)
        }
    }

    fun scheduleGroup(context: Context, group: AppGroupEntity) {
        val hour = group.scheduleHour
        val minute = group.scheduleMinute
        if (!group.scheduleEnabled || hour == null || minute == null) {
            cancelGroup(context, group.id)
            return
        }
        val triggerAt = computeNextTriggerMillis(hour, minute, group.scheduleSecond, group.daysOfWeekMask)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = pendingIntentFor(context, group.id)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                // No exact-alarm permission granted yet - falls back to an inexact
                // alarm, which the OS still fires close to on time (just without the
                // Doze-defeating guarantee). The periodic WorkManager check remains
                // as an additional safety net regardless of which path is used.
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            }
        }
    }

    fun cancelGroup(context: Context, groupId: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        runCatching { am.cancel(pendingIntentFor(context, groupId)) }
    }

    /** Re-arms every enabled group's alarm - called on app startup and right after
     *  boot, since exact alarms are cleared by the OS on reboot and have to be
     *  explicitly re-armed. */
    suspend fun rescheduleAll(context: Context) {
        val groupDao = AppDatabase.getInstance(context).appGroupDao()
        groupDao.getGroupsWithEnabledSchedule().forEach { group -> scheduleGroup(context, group) }
    }

    private fun computeNextTriggerMillis(hour: Int, minute: Int, second: Int, daysOfWeekMask: Int): Long {
        val now = Calendar.getInstance()
        val candidate = Calendar.getInstance()
        candidate.set(Calendar.HOUR_OF_DAY, hour)
        candidate.set(Calendar.MINUTE, minute)
        candidate.set(Calendar.SECOND, second)
        candidate.set(Calendar.MILLISECOND, 0)

        if (daysOfWeekMask == 0) {
            if (candidate.timeInMillis <= now.timeInMillis) {
                candidate.add(Calendar.DAY_OF_YEAR, 1)
            }
        } else {
            var guard = 0
            while (guard < 8) {
                val dayBit = 1 shl (candidate.get(Calendar.DAY_OF_WEEK) - 1)
                val matches = (daysOfWeekMask and dayBit) != 0
                if (matches && candidate.timeInMillis > now.timeInMillis) break
                candidate.add(Calendar.DAY_OF_YEAR, 1)
                candidate.set(Calendar.HOUR_OF_DAY, hour)
                candidate.set(Calendar.MINUTE, minute)
                candidate.set(Calendar.SECOND, second)
                candidate.set(Calendar.MILLISECOND, 0)
                guard++
            }
        }
        return candidate.timeInMillis
    }
}
