package com.otimizadordroid

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.DocumentsContract
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.otimizadordroid.shizuku.ShizukuManager
import com.otimizadordroid.ui.components.BatteryOptimizationDialog
import com.otimizadordroid.ui.components.BottomNavBar
import com.otimizadordroid.ui.components.FluxDestination
import com.otimizadordroid.ui.components.LiquidGlassBackground
import com.otimizadordroid.ui.components.NotificationPermissionDialog
import com.otimizadordroid.ui.components.RecordingIndicator
import com.otimizadordroid.ui.i18n.LocalStrings
import com.otimizadordroid.ui.i18n.stringsFor
import com.otimizadordroid.ui.screens.DebloatScreen
import com.otimizadordroid.ui.screens.HomeScreen
import com.otimizadordroid.ui.screens.PerformanceScreen
import com.otimizadordroid.ui.screens.PermissionsGateScreen
import com.otimizadordroid.ui.screens.ProgressScreen
import com.otimizadordroid.ui.screens.ScheduleScreen
import com.otimizadordroid.ui.screens.SettingsScreen
import com.otimizadordroid.ui.screens.TermsGateScreen
import com.otimizadordroid.ui.theme.OtimizadorDroidTheme
import com.otimizadordroid.viewmodel.OptimizerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // Bumped by onUserInteraction() below, on every touch/key event the Activity
    // receives - regardless of what actually consumes it. Used as a LaunchedEffect key
    // so the screen-dim feature can "wake up" (restore brightness) the moment the user
    // touches the screen during an optimization, then restart its dim countdown.
    val userInteractionTrigger = kotlinx.coroutines.flow.MutableStateFlow(0)

    override fun onUserInteraction() {
        super.onUserInteraction()
        userInteractionTrigger.value++
    }

    private var pendingNotificationCallback: (() -> Unit)? = null
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            // Granted or denied, either way we move on to the next onboarding step -
            // the foreground service still runs and protects the batch either way,
            // the user just won't see the progress notification if they said no.
            pendingNotificationCallback?.invoke()
            pendingNotificationCallback = null
        }

    /** Shows the system notification-permission prompt (Android 13+ only; a no-op that
     *  just calls back immediately on older versions, since no runtime grant exists
     *  there). Used both by the first-run onboarding chain and could be reused
     *  anywhere else that needs it later. */
    fun requestNotificationPermission(onDone: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingNotificationCallback = onDone
            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onDone()
        }
    }

    // Bumped every time the window regains focus - Compose reads this to know when to
    // re-check battery-optimization/Shizuku status, since those can change from outside
    // our app (system settings, the Shizuku app) while we're in the background.
    private val focusTrigger = mutableIntStateOf(0)

    private var pendingFolderPickCallback: ((uri: String?, displayName: String?) -> Unit)? = null
    private val folderPickerLauncher = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            val name = com.otimizadordroid.shizuku.LogExporter.displayNameFor(uri.toString())
            pendingFolderPickCallback?.invoke(uri.toString(), name)
        }
        pendingFolderPickCallback = null
    }

    fun pickExportFolder(onPicked: (uri: String?, displayName: String?) -> Unit) {
        pendingFolderPickCallback = onPicked
        folderPickerLauncher.launch(null)
    }

    /** Picks the highest-refresh-rate display mode this device has (90Hz, 120Hz, etc.)
     *  and tells the window to prefer it. Without this, some phones only give an app
     *  the display's default mode (often 60Hz) even on hardware that supports more. */
    private fun requestHighestRefreshRate() {
        runCatching {
            val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            } ?: return
            val bestMode = display.supportedModes.maxByOrNull { it.refreshRate } ?: return
            window.attributes = window.attributes.apply {
                preferredDisplayModeId = bestMode.modeId
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Hide the system navigation bar as soon as the app opens so it never overlaps
        // our own bottom nav bar. BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE lets the user
        // still reveal it temporarily with a swipe from the edge if they need to.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.navigationBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        // On some phones (Samsung especially) an app renders capped at 60Hz unless it
        // explicitly asks for the display's highest available refresh rate mode - this
        // does that, so on a 90Hz/120Hz panel the UI actually gets to use it instead of
        // silently defaulting to 60.
        requestHighestRefreshRate()

        val app = application as OtimizadorDroidApp
        val factory = OptimizerViewModel.Factory(
            app, app.appRepository, app.settingsRepository, app.scheduleRepository,
            app.performanceRepository, app.debloatRepository
        )

        setContent {
            val viewModel: OptimizerViewModel = viewModel(factory = factory)
            val settings by viewModel.settings.collectAsState()

            OtimizadorDroidTheme(darkTheme = settings.darkMode) {
                CompositionLocalProvider(
                    LocalStrings provides stringsFor(settings.language),
                    com.otimizadordroid.ui.components.LocalGlassOpacity provides settings.glassOpacity,
                    com.otimizadordroid.ui.components.LocalGlassEffectsEnabled provides settings.liquidGlassEffects
                ) {
                    OtimizadorDroidAppRoot(viewModel = viewModel, activity = this, focusTrigger = focusTrigger.intValue)
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            // Re-hide the nav bar if the user swiped it back up and then returned to the app.
            WindowInsetsControllerCompat(window, window.decorView)
                .hide(WindowInsetsCompat.Type.navigationBars())
            // Also re-check the live Shizuku permission state - it can change from outside
            // our app (e.g. the user granted/revoked it directly in the Shizuku app), and
            // this keeps the Configurações status dot and switch accurate when they return.
            ShizukuManager.refreshState()
            focusTrigger.intValue++
        }
    }
}

private enum class OnboardingStep { NOTIFICATION, BATTERY }

/**
 * Opens the system dialog asking the user to exempt this app from battery optimization
 * (Doze/App Standby). This is the official, documented Android mechanism for apps that
 * legitimately need to keep working with the screen off - our own foreground service +
 * wake lock (see OptimizationService) already do everything an app CAN do on its own,
 * but many phone brands run an additional, more aggressive battery manager on top of
 * stock Android that ignores those signals unless the user explicitly whitelists the
 * app here. Falls back to the general battery-optimization settings screen if the
 * direct request intent isn't available on this device/ROM.
 */
private fun requestIgnoreBatteryOptimizations(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    if (powerManager.isIgnoringBatteryOptimizations(context.packageName)) return
    try {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
        context.startActivity(intent)
    } catch (t: Throwable) {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
    }
}

/**
 * A normal app can only request battery-optimization exemption for ITSELF, never for
 * another app - that's an Android security restriction with no workaround. So instead
 * of (impossibly) trying to grant Shizuku that exemption directly, this opens
 * Shizuku's own App Info page, where the user can go to Battery and set it to
 * "Unrestricted" themselves in a couple of taps. Doing this for Shizuku specifically
 * (not just OtimizadorDroid) helps with exactly the "Shizuku disconnects when the
 * screen sleeps" issue that wireless-debugging users can run into.
 */
private fun openShizukuBatterySettings(context: Context) {
    val pkg = findInstalledShizukuPackage(context) ?: SHIZUKU_PACKAGE_CANDIDATES.first()
    runCatching {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$pkg")
        }
        context.startActivity(intent)
    }
}

/**
 * The actual Shizuku connection (see ShizukuManager, built on rikka.shizuku:api)
 * already works with ANY compatible fork regardless of which app provides it - the
 * binder/permission mechanism isn't tied to a specific package name. But a couple of
 * UI actions (opening the manager app itself, opening its battery settings) DO need a
 * real package name to point an Intent at, and different forks ship under different
 * ones:
 * - moe.shizuku.privileged.api: the original Shizuku, and Shizuku+'s "Drop-In" build
 *   (which deliberately reuses this same name so it's a transparent swap)
 * - af.shizuku.plus.api: Shizuku+'s own default (non-drop-in) package
 * - com.hamondev.shevery: Shevery, a separate Compose-based fork
 * Listed in this order because it's the most-to-least likely to be the one actually
 * installed for a typical user.
 */
private val SHIZUKU_PACKAGE_CANDIDATES = listOf(
    "moe.shizuku.privileged.api",
    "af.shizuku.plus.api",
    "com.hamondev.shevery"
)

/** Returns whichever of [SHIZUKU_PACKAGE_CANDIDATES] is actually installed on this
 *  device, or null if none of them are (the user may still have a connection through
 *  some other fork we don't know the package name of - this only affects the two UI
 *  shortcuts above, never the actual pm compile functionality). */
private fun findInstalledShizukuPackage(context: Context): String? =
    SHIZUKU_PACKAGE_CANDIDATES.firstOrNull { pkg ->
        runCatching { context.packageManager.getPackageInfo(pkg, 0) }.isSuccess
    }

private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    return powerManager.isIgnoringBatteryOptimizations(context.packageName)
}

/**
 * Opens the folder where exported logs land - the default Downloads folder, or the
 * custom folder the user picked (see SettingsScreen's "Mudar a pasta de Download").
 * For a custom SAF folder, tries to open it directly in whatever file manager the
 * device has (most support viewing a document-tree URI); for the default Downloads
 * folder, opens the system's own Downloads UI, which every Android version ships with
 * regardless of which file manager (if any) is installed.
 */
private fun openLogFolder(context: Context, folderUri: String?) {
    if (folderUri != null) {
        val opened = runCatching {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(folderUri), DocumentsContract.Document.MIME_TYPE_DIR)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        }.isSuccess
        if (opened) return
    }
    runCatching {
        context.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OtimizadorDroidAppRoot(viewModel: OptimizerViewModel, activity: MainActivity, focusTrigger: Int) {
    val strings = LocalStrings.current
    val context = LocalContext.current

    val uiState by viewModel.uiState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    LaunchedEffect(settings.loaded, settings.shizukuDogMode) {
        if (settings.loaded) com.otimizadordroid.shizuku.ShizukuDogService.apply(context, settings.shizukuDogMode)
    }
    LaunchedEffect(settings.loaded) {
        if (settings.loaded) {
            // Dá um tempo para o Shizuku conectar (instalação silenciosa) antes de checar.
            kotlinx.coroutines.delay(2500)
            com.otimizadordroid.update.UpdateManager.autoCheck(context, settings.autoUpdate)
        }
    }
    val shizukuState by viewModel.shizukuState.collectAsState()
    val allApps by viewModel.allApps.collectAsState()
    val excludedApps by viewModel.excludedApps.collectAsState()
    val groups by viewModel.groups.collectAsState()
    val groupMemberships by viewModel.groupMemberships.collectAsState()
    val scheduleHistory by viewModel.scheduleHistory.collectAsState()
    val performanceSettings by viewModel.performanceSettings.collectAsState()
    val debloatApps by viewModel.debloatApps.collectAsState()
    val debloatRemoved by viewModel.debloatRemoved.collectAsState()
    val debloatResult by viewModel.debloatResult.collectAsState()

    // Applies/removes FLAG_KEEP_SCREEN_ON based on the user's preference (Configurações)
    // combined with whether an optimization batch is actually running right now - the
    // flag only makes sense while something's actually happening, and must be cleared
    // the moment it's not (otherwise the screen would just stay on forever afterward).
    // This is an opt-in workaround for phones that stall/kill an optimization batch as
    // soon as the screen locks even with battery optimization already exempted - most
    // phones don't need it, since the foreground service + wake lock already keep the
    // batch alive with the screen off.
    // Fakes a "screen off" look during optimization without ever actually locking or
    // sleeping the device - a real screen-off/lock would risk exactly the "batch stalls
    // with the screen off" problem this whole feature exists to work around on some
    // phones. FLAG_KEEP_SCREEN_ON stops Android from ever locking on its own; after the
    // user's chosen delay, screenBrightness is dropped to 0f so it LOOKS fully off,
    // while the device (and Shizuku's connection) stays awake the entire time. The
    // touchscreen digitizer keeps working even at 0 brightness, so a tap still reaches
    // onUserInteraction() (see MainActivity) and bumps userInteractionTrigger - that's
    // a LaunchedEffect key here, so any tap restores full brightness immediately and
    // restarts the dim countdown, exactly like a real screen would when woken up.
    // LaunchedEffect's cancel-and-restart behavior on a key change means all of this
    // cleanly reverses the moment isRunning flips false - a batch finishing during the
    // delay window cancels the dimming outright, so it can never end up stuck dim/black
    // after the optimization already ended.
    val userInteractionTrigger by activity.userInteractionTrigger.collectAsState()
    LaunchedEffect(settings.keepScreenOnDuringOptimization, uiState.isRunning, settings.screenDimDelaySeconds, userInteractionTrigger) {
        if (settings.keepScreenOnDuringOptimization && uiState.isRunning) {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity.window.attributes = activity.window.attributes.apply {
                screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
            delay(settings.screenDimDelaySeconds * 1000L)
            activity.window.attributes = activity.window.attributes.apply {
                screenBrightness = 0f
            }
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity.window.attributes = activity.window.attributes.apply {
                screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
        }
    }
    val debugLogEnabled by viewModel.debugLogEnabled.collectAsState()
    val isRefreshingApps by viewModel.isRefreshingApps.collectAsState()
    val lastAddedPackages by viewModel.lastAddedPackages.collectAsState()

    // Re-derived every time focusTrigger changes (window regained focus) - battery
    // exemption is a system setting the user can change outside our app (or via our
    // own request dialog), so we can't just read it once.
    // permRefresh is bumped after a permission prompt/Shizuku grant finishes, since those
    // don't always move window focus (so focusTrigger alone wouldn't re-check them).
    var permRefresh by remember { mutableIntStateOf(0) }
    var isGrantingViaShizuku by remember { mutableStateOf(false) }
    val isIgnoringBattery = remember(focusTrigger, permRefresh) { isIgnoringBatteryOptimizations(context) }
    val hasExactAlarmPermission = remember(focusTrigger, permRefresh) { ScheduleAlarmScheduler.canScheduleExactAlarms(context) }
    val hasNotificationPermission = remember(focusTrigger, permRefresh) {
        androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    // Drives the short explanation-dialog chain shown once, right after accepting the
    // terms: notification permission first (why the progress notification appears),
    // then battery-optimization exemption (why it's needed for reliable background
    // compilation) - each with a plain-language reason before the system prompt, so
    // neither feels like a random surprise popup during first launch.
    var onboardingStep by remember { mutableStateOf<OnboardingStep?>(null) }

    // A single HorizontalPager backs all 3 screens: tapping the bottom nav animates
    // to that page, and dragging/swiping the content left-right moves between pages
    // too - both drive the same pagerState, so they always stay in sync.
    val pagerState = rememberPagerState(pageCount = { FluxDestination.entries.size })
    val coroutineScope = rememberCoroutineScope()
    val currentDestination = FluxDestination.entries[pagerState.currentPage]

    fun goTo(dest: FluxDestination) {
        coroutineScope.launch { pagerState.animateScrollToPage(dest.ordinal) }
    }

    // Set to true when the blinking recording indicator is tapped - tells
    // SettingsScreen to jump straight to the Log de Depuração sub-page instead of
    // landing on the main Configurações menu, then gets reset once consumed.
    var openDebugLogRequested by remember { mutableStateOf(false) }

    fun goToDebugLog() {
        openDebugLogRequested = true
        goTo(FluxDestination.SETTINGS)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackground(enabled = settings.liquidGlassEffects, modifier = Modifier.fillMaxSize())

        if (!settings.loaded) {
            // DataStore hasn't been read yet - show only the background for that instant.
            return@Box
        }

        if (!settings.hasSeenPermissionsGate) {
            // First thing on a fresh launch: every permission in one place, Shizuku first.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                PermissionsGateScreen(
                    strings = strings,
                    shizukuState = shizukuState,
                    hasNotifications = hasNotificationPermission,
                    hasBattery = isIgnoringBattery,
                    hasExactAlarm = hasExactAlarmPermission,
                    isGranting = isGrantingViaShizuku,
                    onRequestShizuku = viewModel::requestShizukuPermission,
                    onRequestNotifications = { activity.requestNotificationPermission { permRefresh++ } },
                    onRequestBattery = { requestIgnoreBatteryOptimizations(context) },
                    onRequestExactAlarm = { ScheduleAlarmScheduler.requestExactAlarmPermission(context) },
                    onGrantAllViaShizuku = {
                        isGrantingViaShizuku = true
                        viewModel.grantAllPermissionsViaShizuku(context.packageName) {
                            isGrantingViaShizuku = false
                            permRefresh++
                        }
                    },
                    onContinue = viewModel::markPermissionsGateSeen
                )
            }
            return@Box
        }

        if (!settings.hasAcceptedTerms) {
            // Blocks the rest of the app until the user acknowledges the responsibility/
            // risk terms - only ever shown once, right after a fresh install (persisted
            // in DataStore via acceptTerms(), never reset afterward). Right after
            // accepting, the onboardingStep chain below walks them through notification
            // permission then battery-optimization exemption - the two one-time setup
            // steps that matter for the optimization to actually keep running with the
            // app backgrounded/screen off.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                TermsGateScreen(
                    strings = strings,
                    onAccept = { viewModel.acceptTerms() }
                )
            }
            // IMPORTANT: the onboardingStep dialogs themselves are rendered OUTSIDE this
            // `if` block (further down), not in here - acceptTerms() writes to DataStore,
            // and settings.hasAcceptedTerms can flip to true almost immediately after
            // (often within the same or next frame). If the dialogs lived inside this
            // block, that flip would make the whole block - dialogs included - stop
            // rendering the instant the write finished, often before the user had any
            // chance to see or interact with the notification/battery prompts at all.
            // Keeping onboardingStep's own dialogs outside means they keep showing
            // regardless of hasAcceptedTerms, until the user actually finishes the chain.
            return@Box
        }

        Scaffold(
            containerColor = Color.Transparent,
            // We handle status/navigation bar insets ourselves below (statusBars on the
            // content, navigationBars on the bottom nav) instead of Scaffold's automatic
            // insets, so the two never fight each other and overlap the content.
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                BottomNavBar(
                    current = currentDestination,
                    onSelect = ::goTo,
                    labelFor = { dest ->
                        when (dest) {
                            FluxDestination.HOME -> strings.navHome
                            FluxDestination.OPTIMIZE -> strings.navOptimize
                            FluxDestination.PERFORMANCE -> strings.navPerformance
                            FluxDestination.DEBLOAT -> strings.navDebloat
                            FluxDestination.SCHEDULE -> strings.navSchedule
                            FluxDestination.SETTINGS -> strings.navSettings
                        }
                    },
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (FluxDestination.entries[page]) {
                        FluxDestination.HOME -> HomeScreen(
                            appCount = uiState.apps.size,
                            selectedMode = uiState.selectedMode,
                            shizukuState = shizukuState,
                            settings = settings,
                            onSelectMode = viewModel::selectMode,
                            onRequestShizuku = viewModel::requestShizukuPermission,
                            onLanguageChange = viewModel::setLanguage
                        )

                        FluxDestination.OPTIMIZE -> ProgressScreen(
                            state = uiState,
                            allApps = allApps,
                            excludedApps = excludedApps,
                            isRefreshingApps = isRefreshingApps,
                            includeSystemApps = settings.includeSystemApps,
                            lastAddedPackages = lastAddedPackages,
                            isActive = page == pagerState.currentPage,
                            animationsEnabled = settings.liquidGlassEffects,
                            onStart = viewModel::startOptimization,
                            onPause = viewModel::pauseOptimization,
                            onNewOptimization = viewModel::newOptimization,
                            onToggleSelect = viewModel::toggleAppSelection,
                            onClearSelection = viewModel::clearSelection,
                            onToggleExcluded = viewModel::toggleExcluded,
                            onAddSelectionToExceptions = viewModel::addSelectionToExceptions,
                            onRemoveSelectionFromList = viewModel::removeSelectionFromList,
                            onHideFromList = viewModel::hideFromList,
                            onToggleExceptionSelection = viewModel::toggleExceptionSelection,
                            onClearExceptionSelection = viewModel::clearExceptionSelection,
                            onSelectAllExceptions = viewModel::selectAllExceptions,
                            onRemoveExceptionSelection = viewModel::removeExceptionSelection,
                            onAddAppsToList = viewModel::addAppsToOptimizeList,
                            onRefreshApps = viewModel::refreshApps,
                            onToggleSystemApps = { viewModel.setIncludeSystemApps(!settings.includeSystemApps) },
                            onDismissNeedsOptimization = viewModel::dismissNeedsOptimization
                        )

                        FluxDestination.PERFORMANCE -> PerformanceScreen(
                            strings = strings,
                            settings = performanceSettings,
                            shizukuState = shizukuState,
                            allApps = allApps,
                            onRendererChange = viewModel::setHwuiRenderer,
                            onResetRenderer = viewModel::resetHwuiRenderer,
                            onRestartSystemUi = viewModel::restartSystemUi,
                            onReadRenderer = viewModel::readHwuiRenderer,
                            onReadSupportedRates = viewModel::readSupportedRefreshRates,
                            onReadCurrentRate = viewModel::readCurrentRefreshRate,
                            onEmergencyResetChange = viewModel::setEmergencyReset,
                            onReadDensity = viewModel::readDensity,
                            onDpiGlobalChange = viewModel::setDpiGlobal,
                            onDpiOverrideChange = viewModel::setDpiOverride,
                            onRefreshRateGlobalChange = viewModel::setRefreshRateGlobal,
                            onGraphicsApiChange = viewModel::setGraphicsApiMode,
                            onRefreshRateOverrideChange = viewModel::setRefreshRateOverride
                        )

                        FluxDestination.DEBLOAT -> DebloatScreen(
                            strings = strings,
                            shizukuState = shizukuState,
                            apps = debloatApps,
                            removed = debloatRemoved,
                            riskyUnlocked = settings.riskyDebloatUnlocked,
                            onRemove = viewModel::removeDebloatApp,
                            onRemoveMany = viewModel::removeDebloatApps,
                            result = debloatResult,
                            onDismissResult = viewModel::dismissDebloatResult,
                            onRestore = viewModel::restoreDebloatApp,
                            onUnlockRisky = viewModel::unlockRiskyDebloat
                        )

                        FluxDestination.SCHEDULE -> ScheduleScreen(
                            allApps = allApps,
                            groups = groups,
                            memberships = groupMemberships,
                            history = scheduleHistory,
                            onCreateGroupWithApps = viewModel::createGroupWithApps,
                            onDeleteGroup = viewModel::deleteGroup,
                            onAddToGroup = viewModel::addToGroup,
                            onRemoveFromGroup = viewModel::removeFromGroup,
                            onSetSchedule = viewModel::setGroupSchedule,
                            onSetScheduleEnabled = viewModel::setGroupScheduleEnabled,
                            onClearHistory = viewModel::clearScheduleHistory,
                            hasExactAlarmPermission = hasExactAlarmPermission,
                            onRequestExactAlarmPermission = { ScheduleAlarmScheduler.requestExactAlarmPermission(context) }
                        )

                        FluxDestination.SETTINGS -> SettingsScreen(
                            settings = settings,
                            shizukuState = shizukuState,
                            isIgnoringBatteryOptimizations = isIgnoringBattery,
                            isActive = page == pagerState.currentPage,
                            onRequestShizuku = viewModel::requestShizukuPermission,
                            onShizukuEnabledChange = viewModel::setShizukuEnabled,
                            onOpenShizukuApp = {
                                val pkg = findInstalledShizukuPackage(context) ?: "moe.shizuku.privileged.api"
                                val intent = context.packageManager.getLaunchIntentForPackage(pkg)
                                if (intent != null) context.startActivity(intent)
                            },
                            onOpenShizukuBattery = { openShizukuBatterySettings(context) },
                            onShizukuDogModeChange = viewModel::setShizukuDogMode,
                            onAutoUpdateChange = viewModel::setAutoUpdate,
                            onDarkModeChange = viewModel::setDarkMode,
                            onLanguageChange = viewModel::setLanguage,
                            onLiquidGlassEffectsChange = viewModel::setLiquidGlassEffects,
                            onGlassOpacityChange = viewModel::setGlassOpacity,
                            debugLogEnabled = debugLogEnabled,
                            onDebugLogEnabledChange = viewModel::setDebugLogEnabled,
                            onRequestIgnoreBatteryOptimizations = {
                                requestIgnoreBatteryOptimizations(context)
                            },
                            onExportLogs = {
                                viewModel.exportLogs { filename ->
                                    val message = if (filename != null) {
                                        strings.logsSavedMessage(filename)
                                    } else {
                                        strings.logsSaveFailed
                                    }
                                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                }
                            },
                            onOpenLogFolder = { openLogFolder(context, settings.exportFolderUri) },
                            onPickExportFolder = {
                                activity.pickExportFolder { uri, name ->
                                    if (uri != null) viewModel.setExportFolder(uri, name)
                                }
                            },
                            onClearExportFolder = { viewModel.setExportFolder(null, null) },
                            onKeepScreenOnChange = viewModel::setKeepScreenOnDuringOptimization,
                            onScreenDimDelayChange = viewModel::setScreenDimDelaySeconds,
                            openDebugLogRequested = openDebugLogRequested,
                            onDebugLogRequestConsumed = { openDebugLogRequested = false }
                        )
                    }
                }
            }
        }

        // Persistent floating indicator, visible on every tab, whenever debug logging
        // is on - a blinking light is the clearest possible signal that something is
        // actively being recorded, since it's easy to forget the toggle was left on
        // after leaving Configurações. Tapping it jumps straight to the Log de
        // Depuração sub-page to turn it off and export/share the result.
        if (debugLogEnabled) {
            RecordingIndicator(
                label = strings.debugLogRecordingIndicator,
                onClick = ::goToDebugLog,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 8.dp, end = 16.dp)
            )
        }

        // Onboarding dialogs live here, as a sibling to everything else in the root Box,
        // gated purely by onboardingStep rather than by settings.hasAcceptedTerms - see
        // the long comment above where onboardingStep first gets set, for exactly why
        // that distinction matters (it's the fix for a real bug: these used to disappear
        // the instant Terms got persisted, before the user could act on them).
        if (onboardingStep == OnboardingStep.NOTIFICATION) {
            NotificationPermissionDialog(
                strings = strings,
                onConfirm = {
                    activity.requestNotificationPermission {
                        onboardingStep = OnboardingStep.BATTERY
                    }
                },
                onDismiss = { onboardingStep = OnboardingStep.BATTERY }
            )
        }
        if (onboardingStep == OnboardingStep.BATTERY) {
            BatteryOptimizationDialog(
                strings = strings,
                onConfirm = {
                    requestIgnoreBatteryOptimizations(context)
                    onboardingStep = null
                },
                onDismiss = { onboardingStep = null }
            )
        }
        // Novidades: aparece uma unica vez por versao, depois dos termos e das permissoes iniciais.
        if (settings.loaded && settings.hasAcceptedTerms && onboardingStep == null &&
            settings.whatsNewSeen != com.otimizadordroid.AppInfo.VERSION
        ) {
            com.otimizadordroid.ui.screens.WhatsNewDialog(strings = strings, onDismiss = { viewModel.markWhatsNewSeen() })
        }
    }
}
