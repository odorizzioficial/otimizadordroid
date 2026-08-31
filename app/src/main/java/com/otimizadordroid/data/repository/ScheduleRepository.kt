package com.otimizadordroid.data.repository

import android.content.Context
import com.otimizadordroid.data.db.AppDatabase
import com.otimizadordroid.data.db.AppGroupDao
import com.otimizadordroid.data.db.AppGroupEntity
import com.otimizadordroid.data.db.GroupMembershipEntity
import com.otimizadordroid.data.db.ScheduleHistoryDao
import com.otimizadordroid.data.db.ScheduleHistoryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/** Groups the user names and fills with whichever apps they want, each with its own
 *  optional schedule (set via the clock icon on the group) - see AppGroupEntity for
 *  how the actual background triggering works. */
class ScheduleRepository(context: Context) {
    private val appContext = context.applicationContext
    private val groupDao: AppGroupDao = AppDatabase.getInstance(appContext).appGroupDao()
    private val historyDao: ScheduleHistoryDao = AppDatabase.getInstance(appContext).scheduleHistoryDao()

    fun observeGroups(): Flow<List<AppGroupEntity>> = groupDao.observeGroups()
    fun observeAllMemberships(): Flow<List<GroupMembershipEntity>> = groupDao.observeAllMemberships()
    fun observeHistory(): Flow<List<ScheduleHistoryEntity>> = historyDao.observeHistory()

    /** Creates a group and adds the given apps to it in one step. */
    suspend fun createGroupWithApps(name: String, packageNames: Set<String>): Long = withContext(Dispatchers.IO) {
        val groupId = groupDao.insertGroup(AppGroupEntity(name = name))
        packageNames.forEach { pkg ->
            runCatching { groupDao.addMember(GroupMembershipEntity(groupId, pkg)) }
        }
        groupId
    }

    suspend fun deleteGroup(groupId: Long) = withContext(Dispatchers.IO) {
        groupDao.deleteGroup(groupId)
    }

    suspend fun addToGroup(groupId: Long, packageNames: Set<String>) = withContext(Dispatchers.IO) {
        packageNames.forEach { pkg ->
            runCatching { groupDao.addMember(GroupMembershipEntity(groupId, pkg)) }
        }
    }

    suspend fun removeFromGroup(groupId: Long, packageName: String) = withContext(Dispatchers.IO) {
        groupDao.removeMember(groupId, packageName)
    }

    suspend fun groupMembers(groupId: Long): List<String> = withContext(Dispatchers.IO) {
        groupDao.memberPackages(groupId)
    }

    suspend fun getGroupById(groupId: Long): AppGroupEntity? = withContext(Dispatchers.IO) {
        groupDao.getGroupById(groupId)
    }

    suspend fun setSchedule(
        groupId: Long,
        hour: Int,
        minute: Int,
        second: Int,
        daysMask: Int,
        mode: String,
        enabled: Boolean,
        requireChargingOrMinBattery: Boolean,
        minBatteryPercent: Int
    ) = withContext(Dispatchers.IO) {
        groupDao.setSchedule(groupId, hour, minute, second, daysMask, mode, enabled, requireChargingOrMinBattery, minBatteryPercent)
    }

    suspend fun setScheduleEnabled(groupId: Long, enabled: Boolean) = withContext(Dispatchers.IO) {
        groupDao.setScheduleEnabled(groupId, enabled)
    }

    /** Records the outcome of one scheduled batch run - called by ScheduleRunner right
     *  after it finishes compiling a group's apps. */
    suspend fun recordHistory(groupName: String, successCount: Int, errorCount: Int, mode: String) = withContext(Dispatchers.IO) {
        historyDao.insert(
            ScheduleHistoryEntity(
                groupName = groupName,
                timestamp = System.currentTimeMillis(),
                successCount = successCount,
                errorCount = errorCount,
                mode = mode
            )
        )
        historyDao.trimOldEntries()
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        historyDao.clearAll()
    }
}
