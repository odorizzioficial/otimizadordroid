package com.otimizadordroid.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
    @TypeConverter
    fun fromStatus(status: OptimizationStatus): String = status.name

    @TypeConverter
    fun toStatus(value: String): OptimizationStatus = OptimizationStatus.valueOf(value)
}

@Database(
    entities = [AppEntity::class, AppGroupEntity::class, GroupMembershipEntity::class, ScheduleHistoryEntity::class, DebloatRemovedEntity::class],
    version = 10,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appDao(): AppDao
    abstract fun appGroupDao(): AppGroupDao
    abstract fun scheduleHistoryDao(): ScheduleHistoryDao
    abstract fun debloatDao(): DebloatDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cyanide_flux.db"
                )
                    // Optimization is a cache of PackageManager state; safe to rebuild on schema bumps.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
