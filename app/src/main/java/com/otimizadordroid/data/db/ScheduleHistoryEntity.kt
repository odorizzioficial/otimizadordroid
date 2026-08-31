package com.otimizadordroid.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One row per scheduled batch that actually ran - powers the "Histórico" list on the
 *  Agendar tab, so the user can see at a glance which scheduled runs succeeded and
 *  which had errors, without needing to dig through the debug log. groupName is
 *  copied in directly (not a foreign key) so the history entry still reads fine even
 *  if the group itself gets renamed or deleted afterward. */
@Entity(tableName = "schedule_history")
data class ScheduleHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupName: String,
    val timestamp: Long,
    val successCount: Int,
    val errorCount: Int,
    val mode: String = "speed-profile" // CompileMode.flag used for this run - shown as
                                        // a small badge next to each history entry
)
