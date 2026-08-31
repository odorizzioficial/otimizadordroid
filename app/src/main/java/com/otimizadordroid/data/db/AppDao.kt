package com.otimizadordroid.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// Only the queries actually used by AppRepository are kept here - Room generates real
// implementation code for every @Dao method at compile time (via KSP), so unused
// queries were pure dead weight in the compiled app for no benefit.
@Dao
interface AppDao {

    @Query("SELECT * FROM apps WHERE isExcluded = 0 AND isHidden = 0 ORDER BY needsOptimization DESC, appName COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<AppEntity>>

    @Query("SELECT * FROM apps WHERE (isSystemApp = 0 OR isPinned = 1) AND isExcluded = 0 AND isHidden = 0 ORDER BY needsOptimization DESC, appName COLLATE NOCASE ASC")
    fun observeUserApps(): Flow<List<AppEntity>>

    @Query("SELECT * FROM apps WHERE isExcluded = 1 ORDER BY appName COLLATE NOCASE ASC")
    fun observeExcluded(): Flow<List<AppEntity>>

    // No filters at all - backs the "+" picker's search, which needs to find literally
    // any installed app (including ones currently hidden/excluded) so the user can
    // re-add them. observeAll()/observeUserApps() can't be reused here since those
    // intentionally filter out hidden/excluded apps for the main list's own display.
    @Query("SELECT * FROM apps ORDER BY appName COLLATE NOCASE ASC")
    fun observeEverything(): Flow<List<AppEntity>>

    // One-shot (non-Flow) read used by refreshInstalledApps() to carry over each app's
    // existing status/exclusion/history before overwriting the table with a fresh
    // PackageManager scan - without this, re-syncing would silently reset every app's
    // optimization history and exception-list membership back to defaults.
    @Query("SELECT * FROM apps")
    suspend fun getAllOnce(): List<AppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(apps: List<AppEntity>)

    @Query("UPDATE apps SET status = :status WHERE packageName = :pkg")
    suspend fun updateStatus(pkg: String, status: OptimizationStatus)

    @Query(
        "UPDATE apps SET status = :status, lastCompileMode = :mode, " +
            "lastOptimizedAt = :timestamp, lastResultLog = :log WHERE packageName = :pkg"
    )
    suspend fun updateResult(
        pkg: String,
        status: OptimizationStatus,
        mode: String,
        timestamp: Long,
        log: String
    )

    @Query("UPDATE apps SET status = :status WHERE status = :from")
    suspend fun resetStatus(from: OptimizationStatus, status: OptimizationStatus)

    @Query("UPDATE apps SET isExcluded = :excluded WHERE packageName = :pkg")
    suspend fun setExcluded(pkg: String, excluded: Boolean)

    @Query("UPDATE apps SET isExcluded = :excluded WHERE packageName IN (:pkgs)")
    suspend fun setExcludedBulk(pkgs: List<String>, excluded: Boolean)

    @Query("UPDATE apps SET isPinned = :pinned WHERE packageName = :pkg")
    suspend fun setPinned(pkg: String, pinned: Boolean)

    @Query("UPDATE apps SET isPinned = :pinned WHERE packageName IN (:pkgs)")
    suspend fun setPinnedBulk(pkgs: List<String>, pinned: Boolean)

    @Query("UPDATE apps SET isHidden = :hidden WHERE packageName IN (:pkgs)")
    suspend fun setHiddenBulk(pkgs: List<String>, hidden: Boolean)

    // Un-hides apps that were previously removed from the list (via swipe-right or the
    // "Remover da lista" action) - used by the refresh button. Only for regular USER
    // apps: a system app the user deliberately removed should stay removed even after
    // refreshing (otherwise there'd be no way to actually get rid of a system app for
    // good, since refreshing re-scans installed apps anyway). Deliberately doesn't
    // touch isExcluded (Apps Restritos) either - that's a separate, intentional
    // decision that refreshing shouldn't undo.
    @Query("UPDATE apps SET isHidden = 0 WHERE isHidden = 1 AND isSystemApp = 0")
    suspend fun clearAllHidden()

    @Query("UPDATE apps SET needsOptimization = :value, status = :status WHERE packageName = :pkg")
    suspend fun setNeedsOptimization(pkg: String, value: Boolean, status: OptimizationStatus)

    @Query("UPDATE apps SET needsOptimization = 0 WHERE packageName = :pkg")
    suspend fun clearNeedsOptimization(pkg: String)

    @Query("DELETE FROM apps WHERE packageName = :pkg")
    suspend fun deleteByPackage(pkg: String)

    @Query("SELECT * FROM apps WHERE packageName = :pkg LIMIT 1")
    suspend fun getByPackage(pkg: String): AppEntity?
}
