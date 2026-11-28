package com.otimizadordroid.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DebloatDao {
    @Query("SELECT * FROM debloat_removed ORDER BY removedAt DESC")
    fun observeRemoved(): Flow<List<DebloatRemovedEntity>>

    @Upsert
    suspend fun upsert(entity: DebloatRemovedEntity)

    @Query("DELETE FROM debloat_removed WHERE packageName = :packageName")
    suspend fun deleteByPackage(packageName: String)

    @Query("SELECT packageName FROM debloat_removed")
    suspend fun getAllRemovedPackages(): List<String>
}
