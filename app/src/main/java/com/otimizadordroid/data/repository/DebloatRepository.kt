package com.otimizadordroid.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.otimizadordroid.data.db.AppDatabase
import com.otimizadordroid.data.db.DebloatDao
import com.otimizadordroid.data.db.DebloatRemovedEntity
import com.otimizadordroid.data.debloat.DebloatAppInfo
import com.otimizadordroid.data.debloat.DebloatCatalog
import com.otimizadordroid.data.debloat.DebloatCategory
import com.otimizadordroid.shizuku.DebugLog
import com.otimizadordroid.shizuku.ShizukuManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Backs "Desinstalar Apps do Sistema". Scans every system app via PackageManager
 * (same idea as AppRepository, but filtered to FLAG_SYSTEM/FLAG_UPDATED_SYSTEM_APP),
 * tags each one with a risk category from [DebloatCatalog], and removes/restores
 * them through Shizuku's privileged shell - never root, same mechanism the rest of
 * the app already uses for `pm compile`.
 *
 * The removal itself IS the backup mechanism: `pm uninstall -k --user 0 <pkg>` only
 * removes the app (keeping its data, "-k") for the CURRENT user profile - the
 * original system APK stays untouched on the read-only /system partition the whole
 * time. "Restaurar" is just `pm install-existing --user 0 <pkg>`, which re-links that
 * already-present APK back into the user's profile. We never need to copy or store
 * any APK file ourselves for this to work.
 */
class DebloatRepository(context: Context) {

    private val appContext = context.applicationContext
    private val dao: DebloatDao = AppDatabase.getInstance(appContext).debloatDao()
    private val pm: PackageManager = appContext.packageManager

    fun observeRemoved(): Flow<List<DebloatRemovedEntity>> = dao.observeRemoved()

    /**
     * Every system app currently installed for this user, tagged with its catalog
     * category. Apps already removed (tracked in [dao]) simply won't appear here
     * anymore, since PackageManager itself stops listing them the moment
     * `pm uninstall --user 0` runs - that's also why we don't need to separately
     * filter them out.
     */
    suspend fun scanSystemApps(): List<DebloatAppInfo> = withContext(Dispatchers.IO) {
        DebloatCatalog.load(appContext)
        val installed = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        installed
            .filter { it.packageName != appContext.packageName }
            .map { info ->
                val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                    (info.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                DebloatAppInfo(
                    packageName = info.packageName,
                    appName = pm.getApplicationLabel(info).toString(),
                    category = if (DebloatCatalog.isProtected(info.packageName)) DebloatCategory.RISKY else DebloatCatalog.categoryFor(info.packageName),
                    isProtected = DebloatCatalog.isProtected(info.packageName),
                    isSystem = isSystem
                )
            }
            .sortedBy { it.appName.lowercase() }
    }

    /**
     * Removes a system app for the current user only. "-k" keeps its data around
     * (so a later restore doesn't come back freshly reset), "--user 0" is what makes
     * this reversible instead of a real full uninstall - the latter would actually
     * delete the APK from /system and there'd be nothing left to restore.
     */
    suspend fun removeApp(packageName: String, appName: String, category: DebloatCategory): String =
        withContext(Dispatchers.IO) {
            // 1) Direct PackageManager binder call - the Canta way, works on Android 17 too.
            var output = ShizukuManager.uninstallPackage(packageName, 0, keepData = true)
            DebugLog.log("debloat removeApp binder keepData($packageName) -> $output")
            if (!output.contains("Success")) {
                val second = ShizukuManager.uninstallPackage(packageName, 0, keepData = false)
                DebugLog.log("debloat removeApp binder($packageName) -> $second")
                if (second.contains("Success")) output = second else output += " | " + second
            }
            // 2) Old shell front-end, for Android versions where the binder route is refused.
            if (!output.contains("Success")) {
                val shell = ShizukuManager.runCommand("pm uninstall -k --user 0 $packageName")
                DebugLog.log("debloat removeApp shell($packageName) -> $shell")
                output = if (shell.contains("Success")) shell else output + " | " + shell.trim()
            }
            if (output.contains("Success")) {
                dao.upsert(
                    DebloatRemovedEntity(
                        packageName = packageName,
                        appName = appName,
                        category = category.name,
                        removedAt = System.currentTimeMillis()
                    )
                )
            }
            output
        }

    /** Re-links the original system APK back into the current user's profile. */
    suspend fun restoreApp(packageName: String): String = withContext(Dispatchers.IO) {
        var output = ShizukuManager.runCommand("pm install-existing --user 0 $packageName")
        if (isFailure(output)) {
            // Some ROMs expose this only through the newer `cmd package` front-end.
            output = ShizukuManager.runCommand("cmd package install-existing $packageName")
        }
        DebugLog.log("debloat restoreApp($packageName) -> $output")
        if (!isFailure(output)) {
            dao.deleteByPackage(packageName)
        }
        output
    }

    private fun isSystemPackage(packageName: String): Boolean = runCatching {
        val flags = pm.getApplicationInfo(packageName, 0).flags
        (flags and ApplicationInfo.FLAG_SYSTEM) != 0 || (flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
    }.getOrDefault(false)

    private fun isFailure(output: String): Boolean =
        output.contains("ERROR", ignoreCase = false) || output.contains("Failure")
}
