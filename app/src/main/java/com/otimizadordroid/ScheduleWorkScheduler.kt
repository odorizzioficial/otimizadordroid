package com.otimizadordroid

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * WorkManager's PERIODIC work (see [ScheduleCheckWorker]) has a hard 15-minute
 * minimum interval - there's no way to make it tick more often. Relying on that
 * alone for scheduling meant a group's target time had to happen to land inside
 * whichever ~15-minute window the periodic tick was currently on, which - even with
 * the screen fully on the whole time - could still miss an occurrence if the periodic
 * tick's own timing (which WorkManager doesn't guarantee is exactly every 15 minutes;
 * it can drift) didn't line up with the target.
 *
 * ONE-TIME work requests don't have that 15-minute floor - [setInitialDelay] can be
 * set to fire close to any exact moment. So [scheduleExactCheck] is now the primary
 * mechanism: every time a schedule is created/edited/enabled, and every time
 * [ScheduleCheckWorker] finishes handling a group, it computes exactly when that
 * group's NEXT occurrence is due and enqueues a one-time check timed for that moment.
 * The periodic 15-minute job stays registered purely as a safety net (e.g. in case a
 * one-time request gets lost across a reboot before WorkManager's own persistence
 * catches up), not as the primary trigger anymore.
 */
object ScheduleWorkScheduler {

    fun registerPeriodicCheck(context: Context) {
        val scheduleWork = PeriodicWorkRequestBuilder<ScheduleCheckWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "schedule_check",
            ExistingPeriodicWorkPolicy.KEEP,
            scheduleWork
        )
    }

    /** Runs a check right away - used on app startup and right after saving a
     *  schedule, so an already-due (or very-soon-due) occurrence doesn't have to wait
     *  for anything else. */
    fun triggerImmediateScheduleCheck(context: Context) {
        val oneOff = OneTimeWorkRequestBuilder<ScheduleCheckWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "schedule_check_immediate",
            ExistingWorkPolicy.REPLACE,
            oneOff
        )
    }

    /** Schedules a one-time check timed for exactly [delayMillis] from now - this is
     *  what actually gives a group's schedule real precision, rather than hoping a
     *  15-minute periodic tick happens to land in the right window. Keyed per group,
     *  so re-calling this for the same group (e.g. after editing its schedule, or
     *  after it just ran and this is being set up for its NEXT occurrence) replaces
     *  the previous pending check instead of stacking duplicates. */
    fun scheduleExactCheck(context: Context, groupId: Long, delayMillis: Long) {
        val work = OneTimeWorkRequestBuilder<ScheduleCheckWorker>()
            .setInitialDelay(delayMillis.coerceAtLeast(0), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "schedule_exact_$groupId",
            ExistingWorkPolicy.REPLACE,
            work
        )
    }

    /** How many milliseconds from now until this schedule's next matching occurrence -
     *  today if the time hasn't passed yet and today's day-of-week matches, otherwise
     *  the next day (within the coming week) that does. daysMask 0 means every day. */
    fun millisUntilNextOccurrence(hour: Int, minute: Int, second: Int, daysMask: Int): Long {
        val now = Calendar.getInstance()
        val base = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }

        for (daysAhead in 0..7) {
            val candidate = base.clone() as Calendar
            candidate.add(Calendar.DAY_OF_YEAR, daysAhead)
            if (candidate.timeInMillis <= now.timeInMillis) continue
            val dayBit = 1 shl (candidate.get(Calendar.DAY_OF_WEEK) - 1)
            val dayMatches = daysMask == 0 || (daysMask and dayBit) != 0
            if (dayMatches) return candidate.timeInMillis - now.timeInMillis
        }
        // Shouldn't happen (the 8-day window always covers a full week), but fall back
        // to the periodic safety net's own cadence rather than crashing on a bad mask.
        return TimeUnit.MINUTES.toMillis(15)
    }
}
