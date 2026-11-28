package com.otimizadordroid

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.otimizadordroid.data.repository.AppRepository
import com.otimizadordroid.data.repository.DebloatRepository
import com.otimizadordroid.data.repository.PerformanceRepository
import com.otimizadordroid.data.repository.ScheduleRepository
import com.otimizadordroid.data.repository.SettingsRepository
import com.otimizadordroid.shizuku.CrashLogger
import com.otimizadordroid.shizuku.DebugLog
import com.otimizadordroid.shizuku.ShizukuManager
import com.otimizadordroid.shizuku.ShizukuState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.otimizadordroid.update.UpdateCheckWorker
import java.util.concurrent.TimeUnit

class OtimizadorDroidApp : Application() {

    lateinit var appRepository: AppRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var scheduleRepository: ScheduleRepository
        private set
    lateinit var performanceRepository: PerformanceRepository
        private set
    lateinit var debloatRepository: DebloatRepository
        private set

    override fun onCreate() {
        super.onCreate()
        // First, before anything else has a chance to crash - captures the full stack
        // trace of any uncaught exception to disk so it survives the crash itself.
        CrashLogger.init(this)
        DebugLog.init(this)
        appRepository = AppRepository(this)
        settingsRepository = SettingsRepository(this)
        scheduleRepository = ScheduleRepository(this)
        performanceRepository = PerformanceRepository(this)
        debloatRepository = DebloatRepository(this)
        ShizukuManager.init()

        runCatching {
            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "update_check",
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<UpdateCheckWorker>(12, TimeUnit.HOURS)
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .build()
            )
        }

        // None of Modo Desempenho's tweaks (setprop, Settings.Global/.System writes)
        // are guaranteed to survive a reboot without root - re-sending them every
        // time the Shizuku connection reaches AUTHORIZED (fresh launch, reconnect
        // after a drop, or right after the user grants permission) is what keeps them
        // actually in effect across restarts.
        CoroutineScope(Dispatchers.IO).launch {
            // Modo de emergência: se o celular reiniciou, renderizador/API gráfica voltam ao normal
            // ANTES de qualquer reapply, para um ajuste ruim nunca "grudar" depois de religar.
            runCatching { performanceRepository.resetIfRebooted() }
            // No distinctUntilChanged() here - StateFlow already only emits a new value
            // when it actually changes, so the extra operator would be a no-op (and
            // newer kotlinx.coroutines versions make calling it directly on a StateFlow
            // a compile error for exactly that reason).
            ShizukuManager.state
                .filter { it == ShizukuState.AUTHORIZED }
                .collect { performanceRepository.reapplyAll() }
        }

        // Long-running, but cheap: it only polls the foreground app (and only every
        // 5s instead of every ~1.2s) while no app actually has a per-app "Taxa de
        // Atualização" configured - see PerformanceRepository.watchForegroundAppForRefreshRate.
        CoroutineScope(Dispatchers.IO).launch {
            performanceRepository.watchForegroundAppForRefreshRate()
        }

        // Android is free to tear down our bound Shizuku UserService connection while
        // the whole app is backgrounded (it's not a daemon, and nothing protects it
        // once we're not actively running a batch) - Shizuku itself stays perfectly
        // fine the whole time, only OUR connection to it drops. ProcessLifecycleOwner
        // tracks the entire app process's foreground/background state (not just one
        // Activity's window focus, which can be flaky across multi-window/overlays),
        // so onStart firing here reliably means "the user just came back to the app" -
        // exactly when we want to silently reconnect before they notice anything's off.
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                ShizukuManager.refreshState()
            }
        })

        // Registers the recurring "check for due schedules" job (see
        // ScheduleCheckWorker) once, at app startup - now a safety net, not the
        // primary trigger (see ScheduleAlarmScheduler for that). 15 minutes is the
        // shortest interval WorkManager allows for periodic work - KEEP means
        // re-registering on every app launch doesn't reset or duplicate the job.
        ScheduleWorkScheduler.registerPeriodicCheck(this)
        ScheduleWorkScheduler.triggerImmediateScheduleCheck(this)

        // Re-arms every enabled group's exact alarm - a second safety net alongside
        // ScheduleBootReceiver, covering cases like the app being force-stopped and
        // reopened, or the process being restored after being killed for memory.
        CoroutineScope(Dispatchers.IO).launch {
            ScheduleAlarmScheduler.rescheduleAll(this@OtimizadorDroidApp)
        }
    }

    override fun onTerminate() {
        ShizukuManager.dispose()
        super.onTerminate()
    }
}
