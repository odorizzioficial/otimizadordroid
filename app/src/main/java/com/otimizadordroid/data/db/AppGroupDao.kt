package com.otimizadordroid.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppGroupDao {
    @Query("SELECT * FROM app_groups ORDER BY name COLLATE NOCASE ASC")
    fun observeGroups(): Flow<List<AppGroupEntity>>

    @Query("SELECT * FROM app_groups WHERE scheduleEnabled = 1")
    suspend fun getGroupsWithEnabledSchedule(): List<AppGroupEntity>

    @Query("SELECT * FROM app_groups WHERE id = :groupId")
    suspend fun getGroupById(groupId: Long): AppGroupEntity?

    @Insert
    suspend fun insertGroup(group: AppGroupEntity): Long

    @Query("DELETE FROM app_groups WHERE id = :groupId")
    suspend fun deleteGroup(groupId: Long)

    @Query(
        "UPDATE app_groups SET scheduleHour = :hour, scheduleMinute = :minute, scheduleSecond = :second, " +
            "daysOfWeekMask = :daysMask, mode = :mode, scheduleEnabled = :enabled, " +
            "requireChargingOrMinBattery = :requireChargingOrMinBattery, minBatteryPercent = :minBatteryPercent " +
            "WHERE id = :groupId"
    )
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
    )

    @Query("UPDATE app_groups SET scheduleEnabled = :enabled WHERE id = :groupId")
    suspend fun setScheduleEnabled(groupId: Long, enabled: Boolean)

    @Query("UPDATE app_groups SET lastRunEpochDay = :epochDay WHERE id = :groupId")
    suspend fun markRan(groupId: Long, epochDay: Long)

    @Query("SELECT * FROM group_memberships WHERE groupId = :groupId")
    fun observeMembers(groupId: Long): Flow<List<GroupMembershipEntity>>

    @Query("SELECT * FROM group_memberships")
    fun observeAllMemberships(): Flow<List<GroupMembershipEntity>>

    @Insert
    suspend fun addMember(membership: GroupMembershipEntity)

    @Query("DELETE FROM group_memberships WHERE groupId = :groupId AND packageName = :packageName")
    suspend fun removeMember(groupId: Long, packageName: String)

    @Query("SELECT packageName FROM group_memberships WHERE groupId = :groupId")
    suspend fun memberPackages(groupId: Long): List<String>
}
