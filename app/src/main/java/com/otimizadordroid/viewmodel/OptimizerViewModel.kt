package com.otimizadordroid.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.otimizadordroid.OptimizationService
import com.otimizadordroid.ScheduleAlarmScheduler
import com.otimizadordroid.ScheduleWorkScheduler
import com.otimizadordroid.data.db.AppEntity
import com.otimizadordroid.data.db.AppGroupEntity
import com.otimizadordroid.data.db.GroupMembershipEntity
import com.otimizadordroid.data.db.OptimizationStatus
import com.otimizadordroid.data.db.DebloatRemovedEntity
import com.otimizadordroid.data.debloat.DebloatAppInfo
import com.otimizadordroid.data.debloat.DebloatResult
import com.otimizadordroid.data.repository.AppRepository
import com.otimizadordroid.data.repository.AppSettings
import com.otimizadordroid.data.repository.CompileMode
import com.otimizadordroid.data.repository.DebloatRepository
import com.otimizadordroid.data.repository.GraphicsApiMode
import com.otimizadordroid.data.repository.HwuiRenderer
import com.otimizadordroid.data.repository.PerformanceRepository
import com.otimizadordroid.data.repository.PerformanceSettings
import com.otimizadordroid.data.repository.RefreshRange
import com.otimizadordroid.data.repository.ScheduleRepository
import com.otimizadordroid.data.repository.SettingsRepository
import com.otimizadordroid.shizuku.DebugLog
import com.otimizadordroid.shizuku.ShizukuManager
import com.otimizadordroid.shizuku.ShizukuState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OptimizeUiState(
    val apps: List<AppEntity> = emptyList(),
    val selectedMode: CompileMode = CompileMode.SPEED_PROFILE,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val currentIndex: Int = 0,
    val globalProgress: Float = 0f,
    val selectedPackages: Set<String> = emptySet(),
    val exceptionSelection: Set<String> = emptySet()
)

@OptIn(ExperimentalCoroutinesApi::class)
class OptimizerViewModel(
    application: Application,
    private val appRepository: AppRepository,
    private val settingsRepository: SettingsRepository,
    private val scheduleRepository: ScheduleRepository,
    private val performanceRepository: PerformanceRepository,
    private val debloatRepository: DebloatRepository
) : AndroidViewModel(application) {
    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val shizukuState: StateFlow<ShizukuState> = ShizukuManager.state
    val debugLogEnabled: StateFlow<Boolean> = DebugLog.enabled

    // ---- Modo Desempenho ----
    val performanceSettings: StateFlow<PerformanceSettings> = performanceRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PerformanceSettings())

    // ---- Desinstalar Apps do Sistema ----
    private val _debloatApps = MutableStateFlow<List<DebloatAppInfo>>(emptyList())
    val debloatApps: StateFlow<List<DebloatAppInfo>> = _debloatApps

    val debloatRemoved: StateFlow<List<DebloatRemovedEntity>> = debloatRepository.observeRemoved()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Truly unfiltered - backs the "+" picker so a user can find and re-add ANY app,
    // including ones hidden from the main list by "Incluir apps do sistema", the
    // exception list, or a previous "remove from list" action.
    val allApps: StateFlow<List<AppEntity>> = appRepository.observeEverything()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Apps in the exception list - excluded from the main list's own query entirely
    // now, so this is the only place they still show up.
    val excludedApps: StateFlow<List<AppEntity>> = appRepository.observeExcludedApps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val groups: StateFlow<List<AppGroupEntity>> = scheduleRepository.observeGroups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val groupMemberships: StateFlow<List<GroupMembershipEntity>> = scheduleRepository.observeAllMemberships()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val scheduleHistory: StateFlow<List<com.otimizadordroid.data.db.ScheduleHistoryEntity>> = scheduleRepository.observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _apps = MutableStateFlow<List<AppEntity>>(emptyList())
    private val _selectedMode = MutableStateFlow(CompileMode.SPEED_PROFILE)
    private val _isRunning = MutableStateFlow(false)
    private val _isPaused = MutableStateFlow(false)
    private val _currentIndex = MutableStateFlow(0)
    private val _selectedPackages = MutableStateFlow<Set<String>>(emptySet())
    private val _exceptionSelection = MutableStateFlow<Set<String>>(emptySet())

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<OptimizeUiState> = combine(
        _apps, _selectedMode, _isRunning, _isPaused, _currentIndex, _selectedPackages, _exceptionSelection
    ) { values ->
        val apps = values[0] as List<AppEntity>
        val mode = values[1] as CompileMode
        val running = values[2] as Boolean
        val paused = values[3] as Boolean
        val index = values[4] as Int
        val selected = values[5] as Set<String>
        val exceptionSel = values[6] as Set<String>
        // Apps in the exception list don't count toward progress - otherwise 100%
        // would be unreachable while any app stays excluded.
        val relevant = apps.filterNot { it.isExcluded }
        val optimizedCount = relevant.count { it.status == OptimizationStatus.OPTIMIZED || it.status == OptimizationStatus.SKIPPED }
        val progress = if (relevant.isEmpty()) 0f else optimizedCount / relevant.size.toFloat()
        OptimizeUiState(apps, mode, running, paused, index, progress, selected, exceptionSel)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OptimizeUiState())

    init {
        viewModelScope.launch {
            // Safety net first, before anything else observes app status - clears any
            // "Compilando..." stuck from a batch that got interrupted (crash, kill)
            // last time, so the list doesn't show a permanently-stuck app on open.
            appRepository.resetStuckStatuses()
            appRepository.refreshInstalledApps()
        }
        // flatMapLatest cancels the previous DB observation and starts a new one
        // every time includeSystemApps changes - a plain nested `collect` would get
        // stuck forever on the first flow and never react to later toggles.
        viewModelScope.launch {
            settings.map { it.includeSystemApps }
                .distinctUntilChanged()
                .flatMapLatest { includeSystem -> appRepository.observeApps(includeSystem) }
                .collect { list -> _apps.value = list }
        }
        refreshDebloatApps()
    }

    /** Re-scans installed system apps for "Desinstalar Apps do Sistema" - called at
     *  startup and again right after a remove/restore, since PackageManager itself
     *  is the source of truth for which system apps are currently installed (see
     *  DebloatRepository's comment on why that's also how the backup works). */
    fun refreshDebloatApps() {
        viewModelScope.launch {
            _debloatApps.value = debloatRepository.scanSystemApps()
        }
    }

    fun setHwuiRenderer(mode: HwuiRenderer) = viewModelScope.launch {
        DebugLog.log("setHwuiRenderer: $mode")
        performanceRepository.setHwuiRenderer(mode)
    }

    fun setRefreshRateGlobal(range: RefreshRange) = viewModelScope.launch {
        DebugLog.log("setRefreshRateGlobal: $range")
        performanceRepository.setRefreshRateGlobal(range)
    }

    fun resetHwuiRenderer() = viewModelScope.launch {
        DebugLog.log("resetHwuiRenderer")
        performanceRepository.resetHwuiRenderer()
    }

    suspend fun readCurrentRefreshRate(): Int? = performanceRepository.readCurrentRefreshRate()
    fun setEmergencyReset(on: Boolean) = viewModelScope.launch { performanceRepository.setEmergencyReset(on) }
    suspend fun readSupportedRefreshRates(): List<Int> = performanceRepository.readSupportedRefreshRates()
    suspend fun readDensity(): Pair<Int, Int>? = performanceRepository.readDensity()

    fun setDpiGlobal(dpi: Int?) = viewModelScope.launch {
        DebugLog.log("setDpiGlobal: $dpi")
        performanceRepository.setDpiGlobal(dpi)
    }

    fun setDpiOverride(packageName: String, dpi: Int?) = viewModelScope.launch {
        DebugLog.log("setDpiOverride($packageName): $dpi")
        performanceRepository.setDpiOverride(packageName, dpi, performanceSettings.value.dpiOverrides)
    }

    suspend fun readHwuiRenderer(): String = performanceRepository.readHwuiRenderer()

    fun restartSystemUi() = viewModelScope.launch {
        DebugLog.log("restartSystemUi")
        performanceRepository.restartSystemUi()
    }

    fun setGraphicsApiMode(packageName: String, mode: GraphicsApiMode) = viewModelScope.launch {
        DebugLog.log("setGraphicsApiMode($packageName): $mode")
        performanceRepository.setGraphicsApiMode(packageName, mode, performanceSettings.value.graphicsApiOverrides)
    }

    fun setRefreshRateOverride(packageName: String, range: RefreshRange?) = viewModelScope.launch {
        DebugLog.log("setRefreshRateOverride($packageName): $range")
        performanceRepository.setRefreshRateOverride(packageName, range, performanceSettings.value.refreshRateOverrides)
    }

    private val _debloatResult = MutableStateFlow<DebloatResult?>(null)
    val debloatResult: StateFlow<DebloatResult?> = _debloatResult

    fun dismissDebloatResult() { _debloatResult.value = null }

    fun removeDebloatApp(app: DebloatAppInfo) = removeDebloatApps(listOf(app))

    /** Removes each app through Shizuku and reports what really happened - a removal only
     *  counts when the shell answers "Success", otherwise the raw answer is shown to the
     *  user instead of silently pretending it worked. One list refresh at the end. */
    fun removeDebloatApps(apps: List<DebloatAppInfo>) = viewModelScope.launch {
        DebugLog.log("removeDebloatApps: ${apps.map { it.packageName }}")
        var ok = 0
        val failed = mutableListOf<Pair<String, String>>()
        apps.forEach { app ->
            val out = debloatRepository.removeApp(app.packageName, app.appName, app.category)
            if (out.contains("Success")) ok++ else failed += app.appName to out.trim().take(300)
        }
        refreshDebloatApps()
        _debloatResult.value = DebloatResult(ok, failed)
    }

    fun restoreDebloatApp(entity: DebloatRemovedEntity) = viewModelScope.launch {
        DebugLog.log("restoreDebloatApp: ${entity.packageName}")
        debloatRepository.restoreApp(entity.packageName)
        refreshDebloatApps()
    }

    fun unlockRiskyDebloat() = viewModelScope.launch {
        settingsRepository.setRiskyDebloatUnlocked(true)
    }

    fun selectMode(mode: CompileMode) {
        DebugLog.log("selectMode: ${mode.flag}")
        _selectedMode.value = mode
    }

    fun requestShizukuPermission() = ShizukuManager.requestPermission()

    /** Toggle used by the Configurações screen's Shizuku on/off switch. */
    fun setShizukuEnabled(enabled: Boolean) = ShizukuManager.setEnabled(enabled)

    /** Toggle used by the Configurações screen's debug-log switch. Just turns the
     *  in-app logging on/off (see DebugLog, written to disk as it goes) - exporting is
     *  now a separate, explicit action (see [exportLogs]) so the switch itself
     *  never shows an unexpected "couldn't save" message (e.g. when nothing had been
     *  logged yet at the moment it's turned off). */
    fun setDebugLogEnabled(enabled: Boolean) = DebugLog.setEnabled(enabled)

    /**
     * Exports the debug log AND the last crash log (if any) together into a single
     * .txt file, so a bug report is one file instead of two. Saved to the user's
     * chosen folder (see [setExportFolder]) or the default Downloads location.
     */
    fun exportLogs(onExported: (filename: String?) -> Unit) {
        val lines = DebugLog.snapshot()
        val crash = com.otimizadordroid.shizuku.CrashLogger.readCrashLog()
        viewModelScope.launch {
            val folderUri = settings.value.exportFolderUri
            val filename = com.otimizadordroid.shizuku.LogExporter.exportCombined(getApplication(), lines, crash, folderUri)
            onExported(filename)
        }
    }

    /** Persists the SAF folder the user picked for log exports (or clears it, back to
     *  the default Downloads location, when uri is null). */
    fun setExportFolder(uri: String?, displayName: String?) {
        viewModelScope.launch { settingsRepository.setExportFolder(uri, displayName) }
    }

    /** Long-press on an app row calls this to add/remove it from the selection (Gmail-style
     *  multi-select). While the selection is non-empty, [startOptimization] targets only it. */
    fun toggleAppSelection(packageName: String) {
        DebugLog.log("toggleAppSelection: $packageName")
        _selectedPackages.update { current ->
            if (packageName in current) current - packageName else current + packageName
        }
    }

    fun clearSelection() {
        _selectedPackages.value = emptySet()
    }

    /**
     * Called when the user picks apps from the "+" search picker (multi-select there
     * now, confirmed via an explicit "Adicionar à lista" button). That picker searches
     * the full unfiltered [allApps] list, so a chosen app might be a system app
     * currently hidden from the main list by the "Incluir apps do sistema" filter -
     * pinning it (persisted in SQLite) makes it always show in the main list from now
     * on. [lastAddedPackages] briefly holds the just-added set so the UI can flash
     * those rows to confirm they landed, then clears itself a few seconds later.
     */
    private val _lastAddedPackages = MutableStateFlow<Set<String>>(emptySet())
    val lastAddedPackages: StateFlow<Set<String>> = _lastAddedPackages

    fun addAppsToOptimizeList(packages: Set<String>) {
        if (packages.isEmpty()) return
        viewModelScope.launch {
            DebugLog.log("addAppsToOptimizeList: ${packages.joinToString()}")
            appRepository.setPinnedBulk(packages, true)
            appRepository.setHiddenBulk(packages, false) // undo any earlier "remove from list"
            _lastAddedPackages.value = packages
            delay(3500)
            _lastAddedPackages.value = emptySet()
        }
    }

    /** Removes the current selection from the main list - the counterpart to
     *  [addAppsToOptimizeList]. Actually hides the app (works for any app, system or
     *  regular) rather than just un-pinning, since un-pinning alone only ever affected
     *  system apps - regular user apps show by default regardless of pin status, so
     *  "remove from list" previously did nothing visible for them. Clears the
     *  selection afterward. */
    fun removeSelectionFromList() {
        val selection = _selectedPackages.value
        if (selection.isEmpty()) return
        viewModelScope.launch {
            DebugLog.log("removeSelectionFromList: ${selection.joinToString()}")
            appRepository.setHiddenBulk(selection, true)
            _selectedPackages.value = emptySet()
        }
    }

    /** Single-app version of [removeSelectionFromList] - used by the swipe-right
     *  gesture on a row in the main list, independent of any multi-select state. */
    fun hideFromList(packageName: String) {
        viewModelScope.launch {
            DebugLog.log("hideFromList: $packageName")
            appRepository.setHiddenBulk(setOf(packageName), true)
        }
    }

    private val _isRefreshingApps = MutableStateFlow(false)
    val isRefreshingApps: StateFlow<Boolean> = _isRefreshingApps

    /** Re-scans installed apps from PackageManager - picks up anything installed since
     *  the app was last opened, without needing to fully restart the app. Also brings
     *  back any app removed from the list (swipe-right / "Remover da lista") - but
     *  never touches Apps Restritos, which stay excluded until the user explicitly
     *  un-restricts them; a refresh isn't meant to undo that deliberate choice.
     *  [isRefreshingApps] drives a spinner on the refresh icon so the user can
     *  actually see it happening. */
    fun refreshApps() {
        if (_isRefreshingApps.value) return
        viewModelScope.launch {
            DebugLog.log("refreshApps: rescanning installed apps + restoring hidden ones")
            _isRefreshingApps.value = true
            try {
                appRepository.clearAllHidden()
                appRepository.refreshInstalledApps()
            } finally {
                _isRefreshingApps.value = false
            }
        }
    }

    /** Adds/removes a single app from the exception list. Excluded apps are always
     *  skipped by [startOptimization], no matter which mode or selection is used.
     *  Fetches the app directly from the repository rather than looking it up in
     *  [_apps] - an excluded app is, by definition, no longer IN _apps (the main
     *  list's query filters excluded apps out entirely), so looking it up there
     *  always failed silently for exactly the apps this function needs to handle -
     *  which is what made the individual "X" button on the Apps Restritos screen
     *  appear to do nothing. */
    fun toggleExcluded(packageName: String) {
        viewModelScope.launch {
            val app = appRepository.getByPackage(packageName) ?: return@launch
            DebugLog.log("toggleExcluded($packageName): ${app.isExcluded} -> ${!app.isExcluded}")
            appRepository.setExcluded(packageName, !app.isExcluded)
        }
    }

    /** Called when the user opens an app's detail after seeing the "precisa otimizar"
     *  blink (see AppUpdateReceiver) - dismisses the indicator without necessarily
     *  optimizing it, since just viewing it counts as acknowledged. */
    fun dismissNeedsOptimization(packageName: String) {
        viewModelScope.launch { appRepository.clearNeedsOptimization(packageName) }
    }

    /** Adds the current optimize-list selection to the exception list in one batch,
     *  then clears the selection - used by the "bulk add to exceptions" action. */
    fun addSelectionToExceptions() {
        val selection = _selectedPackages.value
        if (selection.isEmpty()) return
        viewModelScope.launch {
            DebugLog.log("addSelectionToExceptions: ${selection.joinToString()}")
            appRepository.setExcludedBulk(selection, true)
            _selectedPackages.value = emptySet()
        }
    }

    /** Long-press on a row in the exception-list screen to select multiple excluded
     *  apps at once, for bulk removal via [removeExceptionSelection]. */
    fun toggleExceptionSelection(packageName: String) {
        _exceptionSelection.update { current ->
            if (packageName in current) current - packageName else current + packageName
        }
    }

    fun clearExceptionSelection() {
        _exceptionSelection.value = emptySet()
    }

    /** "Selecionar tudo" - marks every currently-excluded app as selected, so the user
     *  can bulk-remove all of them from the exception list in one tap without having
     *  to long-press each one individually. */
    fun selectAllExceptions(packages: List<String>) {
        _exceptionSelection.value = packages.toSet()
    }

    fun removeExceptionSelection() {
        val selection = _exceptionSelection.value
        if (selection.isEmpty()) return
        viewModelScope.launch {
            DebugLog.log("removeExceptionSelection: ${selection.joinToString()}")
            appRepository.setExcludedBulk(selection, false)
            _exceptionSelection.value = emptySet()
        }
    }

    /**
     * Starts (or resumes) compiling apps with the chosen mode.
     * - Runs a foreground service + wake lock for the whole batch (see
     *   OptimizationService) so Android doesn't kill the process partway through a
     *   long run once the app backgrounds or the screen turns off - which is what
     *   used to cause random "ERROR: null" failures and stalled batches that needed a
     *   manual second tap on "Iniciar Otimização" to resume. On phones with an
     *   aggressive OEM battery manager (MIUI/One UI/etc.) this alone may not be enough -
     *   see the "ignorar otimização de bateria" button in Configurações for those cases.
     * - Apps in the exception list are always skipped, regardless of selection.
     * - If the user has selected specific apps (long-press), only those are compiled -
     *   and forcibly re-compiled even if already marked OPTIMIZED, since picking them
     *   explicitly is a request to redo just that one/those.
     * - Otherwise, falls back to every app that isn't already optimized or skipped.
     * - A single app failing (even after AppRepository's internal retry) never stops
     *   the run - the loop always continues to the next app. But if Shizuku itself
     *   drops out entirely mid-batch (not just one flaky call), we pause cleanly
     *   instead of burning through every remaining app as a guaranteed failure -
     *   whatever's left stays PENDING so a later "Iniciar Otimização" picks up where
     *   it left off once Shizuku's back.
     */
    fun startOptimization() {
        if (_isRunning.value) return
        _isRunning.value = true
        _isPaused.value = false
        DebugLog.log("startOptimization: begin batch")
        OptimizationService.start(getApplication())
        viewModelScope.launch {
            val selection = _selectedPackages.value
            val targets = if (selection.isNotEmpty()) {
                _apps.value.filter { it.packageName in selection && !it.isExcluded }
            } else {
                _apps.value.filter {
                    !it.isExcluded && it.status != OptimizationStatus.OPTIMIZED && it.status != OptimizationStatus.SKIPPED
                }
            }
            var consecutiveShizukuFailures = 0
            targets.forEachIndexed { index, app ->
                if (_isPaused.value || !_isRunning.value) return@launch

                // Give Shizuku a moment to finish connecting instead of immediately
                // treating "still connecting" as a failure - this is exactly the race
                // that used to cause instant "Shizuku service not bound" errors right
                // after resuming from a locked screen, when the binder just needs a
                // moment to reconnect (see ShizukuManager's CONNECTING state).
                var waitedMs = 0
                while (ShizukuManager.state.value == ShizukuState.CONNECTING && waitedMs < 5000) {
                    delay(250)
                    waitedMs += 250
                }

                if (ShizukuManager.state.value != ShizukuState.AUTHORIZED) {
                    consecutiveShizukuFailures++
                    // A couple of isolated blips can resolve themselves (auto-reconnect
                    // in ShizukuManager); a run of them means Shizuku is genuinely gone
                    // for now, so stop cleanly instead of marking every remaining app
                    // as ERROR one by one.
                    if (consecutiveShizukuFailures >= 3) {
                        DebugLog.log("startOptimization: Shizuku unavailable, pausing batch at $index/${targets.size}")
                        _isPaused.value = true
                        _isRunning.value = false
                        OptimizationService.stop(getApplication())
                        return@launch
                    }
                    _currentIndex.value = index
                    return@forEachIndexed
                }
                consecutiveShizukuFailures = 0
                _currentIndex.value = index
                OptimizationService.updateProgress(getApplication(), index + 1, targets.size)
                appRepository.optimizePackage(app.packageName, _selectedMode.value)
            }
            DebugLog.log("startOptimization: batch finished")
            _isRunning.value = false
            _selectedPackages.value = emptySet()
            OptimizationService.showCompleted(getApplication(), targets.size)
            OptimizationService.stop(getApplication())
        }
    }

    fun pauseOptimization() {
        _isPaused.value = true
        _isRunning.value = false
        DebugLog.log("pauseOptimization: user paused")
        OptimizationService.stop(getApplication())
    }

    fun newOptimization() {
        viewModelScope.launch {
            DebugLog.log("newOptimization: reset all to pending")
            appRepository.resetAllToPending()
            _currentIndex.value = 0
            _selectedPackages.value = emptySet()
        }
    }

    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { settingsRepository.setDarkMode(enabled) }
    fun setLanguage(lang: String) = viewModelScope.launch {
        DebugLog.log("setLanguage: $lang")
        settingsRepository.setLanguage(lang)
    }
    fun setIncludeSystemApps(enabled: Boolean) = viewModelScope.launch {
        DebugLog.log("setIncludeSystemApps: $enabled")
        settingsRepository.setIncludeSystemApps(enabled)
    }
    fun setLiquidGlassEffects(enabled: Boolean) = viewModelScope.launch { settingsRepository.setLiquidGlassEffects(enabled) }
    fun setGlassOpacity(opacity: Float) = viewModelScope.launch { settingsRepository.setGlassOpacity(opacity) }
    fun setKeepScreenOnDuringOptimization(enabled: Boolean) = viewModelScope.launch { settingsRepository.setKeepScreenOnDuringOptimization(enabled) }
    fun setScreenDimDelaySeconds(seconds: Int) = viewModelScope.launch { settingsRepository.setScreenDimDelaySeconds(seconds) }
    fun acceptTerms() = viewModelScope.launch { settingsRepository.setHasAcceptedTerms(true) }
    fun markWhatsNewSeen() = viewModelScope.launch { settingsRepository.setWhatsNewSeen(com.otimizadordroid.AppInfo.VERSION) }
    fun setAutoUpdate(on: Boolean) = viewModelScope.launch { settingsRepository.setAutoUpdate(on) }
    fun setShizukuDogMode(on: Boolean) = viewModelScope.launch { settingsRepository.setShizukuDogMode(on) }
    fun markPermissionsGateSeen() = viewModelScope.launch { settingsRepository.setHasSeenPermissionsGate(true) }

    /** Grants every permission the app can use in one go through Shizuku's shell - the
     *  same real commands an `adb shell` would run. Each one is independent, so a
     *  command that doesn't apply on this Android version (e.g. notification grant
     *  below Android 13) just fails quietly without blocking the others. */
    fun grantAllPermissionsViaShizuku(packageName: String, onDone: () -> Unit) = viewModelScope.launch {
        DebugLog.log("grantAllPermissionsViaShizuku($packageName)")
        ShizukuManager.runCommand("pm grant $packageName android.permission.POST_NOTIFICATIONS")
        ShizukuManager.runCommand("appops set $packageName SCHEDULE_EXACT_ALARM allow")
        ShizukuManager.runCommand("dumpsys deviceidle whitelist +$packageName")
        onDone()
    }

    // ---- Groups & Schedules ("Agendar" tab) ----

    /** Creates a group and adds the picked apps in the same step - the whole "name it,
     *  then search and add apps" flow happens in one dialog before this is called. */
    fun createGroupWithApps(name: String, packages: Set<String>) = viewModelScope.launch {
        DebugLog.log("createGroupWithApps: $name (${packages.size} apps)")
        scheduleRepository.createGroupWithApps(name, packages)
    }

    fun deleteGroup(groupId: Long) = viewModelScope.launch {
        DebugLog.log("deleteGroup: $groupId")
        ScheduleAlarmScheduler.cancelGroup(getApplication(), groupId)
        scheduleRepository.deleteGroup(groupId)
    }

    fun addToGroup(groupId: Long, packages: Set<String>) = viewModelScope.launch {
        DebugLog.log("addToGroup($groupId): ${packages.joinToString()}")
        scheduleRepository.addToGroup(groupId, packages)
    }

    fun removeFromGroup(groupId: Long, packageName: String) = viewModelScope.launch {
        scheduleRepository.removeFromGroup(groupId, packageName)
    }

    /** Sets (or replaces) the single schedule attached to a group, via the clock icon
     *  on that group's own row - there's no separate named-preset list anymore, each
     *  group just has its own schedule directly.
     *
     *  Fires at the EXACT time set (see ScheduleAlarmScheduler), not just within a
     *  ~15-minute polling window - that's the whole point of switching from
     *  WorkManager-only to an AlarmManager-based exact alarm as the primary trigger. */
    fun setGroupSchedule(
        groupId: Long,
        hour: Int,
        minute: Int,
        second: Int,
        daysMask: Int,
        mode: String,
        enabled: Boolean,
        requireChargingOrMinBattery: Boolean,
        minBatteryPercent: Int
    ) = viewModelScope.launch {
        DebugLog.log("setGroupSchedule($groupId): $hour:$minute:$second mask=$daysMask mode=$mode enabled=$enabled")
        scheduleRepository.setSchedule(groupId, hour, minute, second, daysMask, mode, enabled, requireChargingOrMinBattery, minBatteryPercent)
        val group = scheduleRepository.getGroupById(groupId)
        if (group != null) ScheduleAlarmScheduler.scheduleGroup(getApplication(), group)
        // Also nudge the periodic safety-net worker right away - harmless extra check,
        // useful in the rare case the exact alarm itself doesn't fire as expected.
        ScheduleWorkScheduler.triggerImmediateScheduleCheck(getApplication())
    }

    fun setGroupScheduleEnabled(groupId: Long, enabled: Boolean) = viewModelScope.launch {
        scheduleRepository.setScheduleEnabled(groupId, enabled)
        val group = scheduleRepository.getGroupById(groupId)
        if (group != null) ScheduleAlarmScheduler.scheduleGroup(getApplication(), group)
        if (enabled) ScheduleWorkScheduler.triggerImmediateScheduleCheck(getApplication())
    }

    fun clearScheduleHistory() = viewModelScope.launch {
        DebugLog.log("clearScheduleHistory")
        scheduleRepository.clearHistory()
    }

    class Factory(
        private val application: Application,
        private val appRepository: AppRepository,
        private val settingsRepository: SettingsRepository,
        private val scheduleRepository: ScheduleRepository,
        private val performanceRepository: PerformanceRepository,
        private val debloatRepository: DebloatRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OptimizerViewModel(application, appRepository, settingsRepository, scheduleRepository, performanceRepository, debloatRepository) as T
        }
    }
}
