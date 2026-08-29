package com.otimizadordroid

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.otimizadordroid.data.db.AppDatabase
import com.otimizadordroid.shizuku.DebugLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * Fires at the EXACT time set for a group's schedule (see [ScheduleAlarmScheduler]) -
 * this is the primary trigger for the whole "Agendar" feature. BroadcastReceivers get
 * a very short window to finish their work, so [goAsync] plus a coroutine is used to
 * safely do the (network-free but potentially slow) compile work without the OS
 * killing the receiver mid-way.
 */
class ScheduleAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val groupId = intent.getLongExtra("groupId", -1L)
        if (groupId == -1L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val groupDao = AppDatabase.getInstance(context).appGroupDao()
                val group = groupDao.getGroupsWithEnabledSchedule().find { it.id == groupId }
                if (group != null) {
                    val todayEpochDay = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
                    if (group.lastRunEpochDay != todayEpochDay) {
                        DebugLog.log("ScheduleAlarmReceiver: firing for '${group.name}'")
                        ScheduleRunner.runGroup(context, group)
                    }
                    // Arm the NEXT occurrence regardless of whether this run succeeded -
                    // a schedule should keep firing on future days even if today's run
                    // had an issue (e.g. Shizuku briefly unavailable).
                    val refreshed = groupDao.getGroupsWithEnabledSchedule().find { it.id == groupId }
                    if (refreshed != null) ScheduleAlarmScheduler.scheduleGroup(context, refreshed)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
