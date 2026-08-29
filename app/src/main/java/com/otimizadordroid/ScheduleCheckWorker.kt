package com.otimizadordroid

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.otimizadordroid.data.db.AppDatabase
import com.otimizadordroid.data.db.AppGroupDao
import com.otimizadordroid.shizuku.DebugLog
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Periodic safety net, checked roughly every 15 minutes (WorkManager's shortest
 * allowed interval). The PRIMARY way schedules fire is [ScheduleAlarmReceiver], an
 * exact alarm that triggers right at the target time - this worker exists only to
 * catch schedules whose alarm might have gotten lost (e.g. a reboot happening in the
 * narrow window before ScheduleBootReceiver gets to re-arm it), so a schedule doesn't
 * silently stay dead until the user happens to reopen the app.
 */
class ScheduleCheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val groupDao: AppGroupDao = AppDatabase.getInstance(applicationContext).appGroupDao()

        val now = Calendar.getInstance()
        val currentMinutesOfDay = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val currentDayBit = 1 shl (now.get(Calendar.DAY_OF_WEEK) - 1) // Calendar.SUNDAY=1 -> bit 0
        val todayEpochDay = TimeUnit.MILLISECONDS.toDays(now.timeInMillis)

        val candidates = groupDao.getGroupsWithEnabledSchedule()
        val toRun = candidates.filter { group ->
            if (group.lastRunEpochDay == todayEpochDay) return@filter false // already ran today
            val hour = group.scheduleHour ?: return@filter false
            val minute = group.scheduleMinute ?: return@filter false
            val dayMatches = group.daysOfWeekMask == 0 || (group.daysOfWeekMask and currentDayBit) != 0
            if (!dayMatches) return@filter false
            val scheduledMinutes = hour * 60 + minute
            val diff = currentMinutesOfDay - scheduledMinutes
            diff in 0..14
        }

        if (toRun.isEmpty()) return Result.success()

        DebugLog.log("ScheduleCheckWorker (safety net): ${toRun.size} group schedule(s) caught")

        for (group in toRun) {
            ScheduleRunner.runGroup(applicationContext, group)
            // Make sure this group's exact alarm is armed for its NEXT occurrence too -
            // if the alarm was what got lost, this re-establishes it going forward.
            ScheduleAlarmScheduler.scheduleGroup(applicationContext, group)
        }

        return Result.success()
    }
}
