package com.otimizadordroid.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class OptimizationStatus {
    PENDING, WAITING, OPTIMIZING, OPTIMIZED, SKIPPED, ERROR
}

/**
 * One row per installed app. Stored locally in SQLite (via Room) so the app list,
 * last known compile mode and optimization history survive process death and don't
 * require re-querying PackageManager (which is comparatively slow) on every screen.
 */
@Entity(tableName = "apps")
data class AppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val isSystemApp: Boolean,
    val status: OptimizationStatus = OptimizationStatus.PENDING,
    val lastCompileMode: String? = null,       // "speed" or "speed-profile"
    val lastOptimizedAt: Long? = null,          // epoch millis
    val lastResultLog: String? = null,          // raw output from `pm compile`, truncated
    val isExcluded: Boolean = false,            // in the exception list - never auto-optimized
    val isPinned: Boolean = false,              // manually added via the "+" picker - always
                                                 // shows in the main list even if it's a system
                                                 // app and "Incluir apps do sistema" is off
    val needsOptimization: Boolean = false,     // just updated (Play Store or any other store)
                                                 // since last optimized - sorted first in the
                                                 // list with a blinking indicator until either
                                                 // re-optimized or the user dismisses it by
                                                 // opening its detail
    val isHidden: Boolean = false               // manually removed from the main list via
                                                 // long-press selection -> "remove from list".
                                                 // Unlike isPinned (which only ever ADDS
                                                 // visibility for system apps), this can hide
                                                 // ANY app - including regular user apps, which
                                                 // isPinned alone had no power over since they're
                                                 // always shown by default. Re-adding the app via
                                                 // the "+" picker clears this back to false.
)
