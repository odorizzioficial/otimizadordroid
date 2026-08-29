package com.otimizadordroid.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * A user-named collection of apps (any name the user picks) that can have its own
 * schedule attached directly (see the schedule fields below) - one schedule per group,
 * set via the clock icon on the group's own row, rather than a separate list of named
 * presets the user has to match up to a group manually.
 */
@Entity(tableName = "app_groups")
data class AppGroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    // null hour/minute = no schedule set yet for this group.
    val scheduleHour: Int? = null,
    val scheduleMinute: Int? = null,
    val scheduleSecond: Int = 0,            // optional precision, defaults to :00
    /** Bitmask, bit 0 = Sunday ... bit 6 = Saturday. 0 = every day. */
    val daysOfWeekMask: Int = 0,
    val mode: String = "speed-profile",     // CompileMode.flag
    val scheduleEnabled: Boolean = false,
    val requireChargingOrMinBattery: Boolean = false,
    val minBatteryPercent: Int = 30,
    val lastRunEpochDay: Long = -1L         // which day this group's schedule last ran
                                             // on - stops it firing more than once per
                                             // occurrence within the ~15-min polling window
)

/** Junction row: which packages belong to which group. A package can belong to more
 *  than one group. */
@Entity(
    tableName = "group_memberships",
    primaryKeys = ["groupId", "packageName"],
    foreignKeys = [
        ForeignKey(
            entity = AppGroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class GroupMembershipEntity(
    val groupId: Long,
    val packageName: String
)
