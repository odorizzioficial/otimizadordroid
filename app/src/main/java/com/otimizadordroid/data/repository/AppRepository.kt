package com.otimizadordroid.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.otimizadordroid.data.db.AppDao
import com.otimizadordroid.data.db.AppDatabase
import com.otimizadordroid.data.db.AppEntity
import com.otimizadordroid.data.db.OptimizationStatus
import com.otimizadordroid.shizuku.ShizukuManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Optimization mode chosen on the Início screen. Maps 1:1 to the `-m` flag
 * accepted by `pm compile`. Display title/description are looked up from
 * [com.otimizadordroid.ui.i18n.Strings] so they respect the chosen language.
 */
enum class CompileMode(val flag: String) {
    SPEED_PROFILE("speed-profile"),
    SPEED("speed"),
    // ART's most aggressive compiler filter - forces AOT compilation of literally
    // every method, including ones "speed" itself normally skips (e.g. very large
    // methods). Slower to compile than "speed" and rarely needed, but squeezes out
    // the last bit of runtime performance for people who want to push it as far as
    // it goes.
    EVERYTHING("everything")
}

class AppRepository(context: Context) {

    private val appContext = context.applicationContext
    private val dao: AppDao = AppDatabase.getInstance(appContext).appDao()
    private val pm: PackageManager = appContext.packageManager

    fun observeApps(includeSystemApps: Boolean): Flow<List<AppEntity>> =
        if (includeSystemApps) dao.observeAll() else dao.observeUserApps()

    /** Apps in the exception list - excluded from the main list entirely now (see
     *  observeAll/observeUserApps), this is the only place they still show up. */
    fun observeExcludedApps(): Flow<List<AppEntity>> = dao.observeExcluded()

    /** Unfiltered - backs the "+" picker's search so it can find (and let the user
     *  re-add) literally any installed app, including ones currently hidden or
     *  excluded from the main list. */
    fun observeEverything(): Flow<List<AppEntity>> = dao.observeEverything()

    /**
     * Refreshes the local SQLite cache from PackageManager. Carries over each app's
     * existing status, optimization history and exception-list membership from the
     * previous scan - a plain overwrite would silently reset all of that (including
     * the exception list) every time the app restarts.
     */
    suspend fun refreshInstalledApps() = withContext(Dispatchers.IO) {
        val installed = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        val existingByPackage = dao.getAllOnce().associateBy { it.packageName }
        val entities = installed.map { info ->
            val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val previous = existingByPackage[info.packageName]
            AppEntity(
                packageName = info.packageName,
                appName = pm.getApplicationLabel(info).toString(),
                isSystemApp = isSystem,
                status = previous?.status ?: OptimizationStatus.PENDING,
                lastCompileMode = previous?.lastCompileMode,
                lastOptimizedAt = previous?.lastOptimizedAt,
                lastResultLog = previous?.lastResultLog,
                isExcluded = previous?.isExcluded ?: false,
                isPinned = previous?.isPinned ?: false,
                needsOptimization = previous?.needsOptimization ?: false,
                isHidden = previous?.isHidden ?: false
            )
        }
        dao.upsertAll(entities)
    }

    /** Resets everything back to PENDING so a fresh run starts clean. Includes
     *  OPTIMIZING and WAITING - without these, an app that got stuck mid-compile (e.g.
     *  from the app crashing/closing partway through a batch) would stay stuck showing
     *  "Compilando..." forever, even after "Nova Otimização". */
    suspend fun resetAllToPending() = withContext(Dispatchers.IO) {
        dao.resetStatus(OptimizationStatus.OPTIMIZED, OptimizationStatus.PENDING)
        dao.resetStatus(OptimizationStatus.ERROR, OptimizationStatus.PENDING)
        dao.resetStatus(OptimizationStatus.SKIPPED, OptimizationStatus.PENDING)
        dao.resetStatus(OptimizationStatus.OPTIMIZING, OptimizationStatus.PENDING)
        dao.resetStatus(OptimizationStatus.WAITING, OptimizationStatus.PENDING)
    }

    /** Safety net run once at startup: OPTIMIZING/WAITING should never survive an app
     *  restart on their own (they only make sense mid-batch, in memory) - if the app
     *  crashed or was killed while an app was mid-compile, this stops it from being
     *  stuck showing "Compilando..." indefinitely even without the user pressing
     *  "Nova Otimização". */
    suspend fun resetStuckStatuses() = withContext(Dispatchers.IO) {
        dao.resetStatus(OptimizationStatus.OPTIMIZING, OptimizationStatus.PENDING)
        dao.resetStatus(OptimizationStatus.WAITING, OptimizationStatus.PENDING)
    }

    suspend fun markWaiting(pkg: String) = withContext(Dispatchers.IO) {
        dao.updateStatus(pkg, OptimizationStatus.WAITING)
    }

    suspend fun markOptimizing(pkg: String) = withContext(Dispatchers.IO) {
        dao.updateStatus(pkg, OptimizationStatus.OPTIMIZING)
    }

    /**
     * Runs `pm compile -m <mode> -f <pkg>` through Shizuku's privileged UserService
     * and persists the outcome in SQLite. Retries once on failure - most failures at
     * this point are a transient IPC hiccup (the Shizuku connection reconnects almost
     * immediately, see ShizukuManager's onServiceDisconnected), so a short pause and
     * one retry recovers cleanly rather than marking a perfectly compilable app as
     * failed. If it fails again, this app is recorded as ERROR and the batch loop
     * (see OptimizerViewModel.startOptimization) simply moves on to the next app -
     * a single app's failure never stops the whole run.
     */
    suspend fun optimizePackage(pkg: String, mode: CompileMode): Boolean = withContext(Dispatchers.IO) {
        markOptimizing(pkg)
        var output = ShizukuManager.compilePackage(pkg, mode.flag)
        if (isFailure(output)) {
            delay(800)
            output = ShizukuManager.compilePackage(pkg, mode.flag)
        }
        val success = !isFailure(output)
        // A stale entry (the app was uninstalled after we last scanned, but our local
        // cache didn't know yet) fails with "Package not found" - remove it instead of
        // leaving a permanently-broken row that errors every time someone taps it.
        if (!success && output.contains("Package not found", ignoreCase = true)) {
            dao.deleteByPackage(pkg)
            return@withContext false
        }
        dao.updateResult(
            pkg = pkg,
            status = if (success) OptimizationStatus.OPTIMIZED else OptimizationStatus.ERROR,
            mode = mode.flag,
            timestamp = System.currentTimeMillis(),
            log = output.take(500)
        )
        if (success) dao.clearNeedsOptimization(pkg)
        success
    }

    private fun isFailure(output: String): Boolean =
        output.contains("ERROR", ignoreCase = false) || output.contains("Failure")

    suspend fun markSkipped(pkg: String) = withContext(Dispatchers.IO) {
        dao.updateStatus(pkg, OptimizationStatus.SKIPPED)
    }

    /** Adds/removes an app from the exception list - excluded apps are always
     *  skipped by [optimizePackage] regardless of the mode or selection used. */
    suspend fun setExcluded(pkg: String, excluded: Boolean) = withContext(Dispatchers.IO) {
        dao.setExcluded(pkg, excluded)
    }

    /** Single-app lookup that goes straight to the DB rather than relying on any
     *  in-memory list - needed for apps that may be filtered out of every observed
     *  list (e.g. an excluded app isn't in the main list's own query anymore). */
    suspend fun getByPackage(pkg: String): AppEntity? = withContext(Dispatchers.IO) {
        dao.getByPackage(pkg)
    }

    /** Bulk version used when the user multi-selects apps to add/remove from the
     *  exception list at once, instead of one DB write per app. */
    suspend fun setExcludedBulk(pkgs: Set<String>, excluded: Boolean) = withContext(Dispatchers.IO) {
        dao.setExcludedBulk(pkgs.toList(), excluded)
    }

    /** Marks an app as pinned - always visible in the main (filtered) list even if
     *  it's a system app and "Incluir apps do sistema" is off. Used when the user
     *  picks an app via the "+" search that would otherwise be hidden by that filter. */
    suspend fun setPinned(pkg: String, pinned: Boolean) = withContext(Dispatchers.IO) {
        dao.setPinned(pkg, pinned)
    }

    suspend fun setPinnedBulk(pkgs: Set<String>, pinned: Boolean) = withContext(Dispatchers.IO) {
        dao.setPinnedBulk(pkgs.toList(), pinned)
    }

    /** Hides/un-hides apps from the main list - unlike [setPinnedBulk], this works for
     *  ANY app (system or regular), since regular apps show by default regardless of
     *  pin status and previously had no way to be individually removed from view. */
    suspend fun setHiddenBulk(pkgs: Set<String>, hidden: Boolean) = withContext(Dispatchers.IO) {
        dao.setHiddenBulk(pkgs.toList(), hidden)
    }

    /** Brings back every app that was removed from the list - called by "Atualizar",
     *  deliberately leaves Apps Restritos alone (see AppDao.clearAllHidden). */
    suspend fun clearAllHidden() = withContext(Dispatchers.IO) {
        dao.clearAllHidden()
    }

    /** Called by AppUpdateReceiver whenever any app on the device gets updated (Play
     *  Store or any other source) - marks it so it sorts first in the list with a
     *  blinking indicator, and resets its status since the update invalidated whatever
     *  was compiled before. If the app isn't in our cache yet (e.g. installed after
     *  our last refresh), fetches its name from PackageManager first. */
    suspend fun markNeedsOptimization(pkg: String) = withContext(Dispatchers.IO) {
        val existing = dao.getByPackage(pkg)
        if (existing == null) {
            val info = runCatching { pm.getApplicationInfo(pkg, 0) }.getOrNull() ?: return@withContext
            val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            dao.upsertAll(listOf(
                AppEntity(
                    packageName = pkg,
                    appName = pm.getApplicationLabel(info).toString(),
                    isSystemApp = isSystem,
                    status = OptimizationStatus.PENDING,
                    needsOptimization = true
                )
            ))
        } else {
            dao.setNeedsOptimization(pkg, true, OptimizationStatus.PENDING)
        }
    }

    /** Dismisses the "needs optimization" blink without necessarily optimizing it -
     *  called when the user taps the app to view/acknowledge it, or once it's actually
     *  been (re)compiled. */
    suspend fun clearNeedsOptimization(pkg: String) = withContext(Dispatchers.IO) {
        dao.clearNeedsOptimization(pkg)
    }
}
