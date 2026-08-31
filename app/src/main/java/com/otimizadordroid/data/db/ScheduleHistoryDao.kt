package com.otimizadordroid.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleHistoryDao {
    @Query("SELECT * FROM schedule_history ORDER BY timestamp DESC LIMIT 50")
    fun observeHistory(): Flow<List<ScheduleHistoryEntity>>

    @Insert
    suspend fun insert(entry: ScheduleHistoryEntity)

    // Keeps the table from growing forever - only the 50 most recent runs are useful
    // as a quick-glance log; older ones are still in the regular debug log if needed.
    @Query("DELETE FROM schedule_history WHERE id NOT IN (SELECT id FROM schedule_history ORDER BY timestamp DESC LIMIT 50)")
    suspend fun trimOldEntries()

    @Query("DELETE FROM schedule_history")
    suspend fun clearAll()
}
