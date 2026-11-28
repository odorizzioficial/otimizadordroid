package com.otimizadordroid.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row per system app the user removed via "Desinstalar Apps do Sistema". This IS
 * the backup: removal uses `pm uninstall -k --user 0` (see DebloatRepository), which
 * only hides the app for the current user and keeps its original system APK on the
 * /system partition - Android itself never needed us to copy the APK anywhere.
 * Restoring is just `pm install-existing --user 0`, so this row only needs to
 * remember WHICH apps to offer a "Restaurar" button for, not any file content.
 */
@Entity(tableName = "debloat_removed")
data class DebloatRemovedEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val category: String,   // DebloatCategory.name at the time of removal
    val removedAt: Long
)
