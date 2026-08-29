package com.otimizadordroid

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.otimizadordroid.data.repository.AppRepository
import com.otimizadordroid.data.repository.ScheduleRepository
import com.otimizadordroid.data.repository.SettingsRepository
import com.otimizadordroid.shizuku.CrashLogger
import com.otimizadordroid.shizuku.DebugLog
import com.otimizadordroid.shizuku.ShizukuManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OtimizadorDroidApp : Application() {

    lateinit var appRepository: AppRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var scheduleRepository: ScheduleRepository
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
        ShizukuManager.init()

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
