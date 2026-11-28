package com.otimizadordroid.shizuku

import android.content.ComponentName
import android.content.ServiceConnection
import android.os.IBinder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import rikka.shizuku.Shizuku
import rikka.shizuku.Shizuku.OnRequestPermissionResultListener
import kotlin.coroutines.resume

enum class ShizukuState {
    NOT_INSTALLED,   // Shizuku app/service isn't running at all
    UNAUTHORIZED,    // Running, but OtimizadorDroid hasn't been granted permission yet
    DISABLED,        // Permission was granted, but the user turned the integration off in-app
    CONNECTING,       // Permission granted, binder connection to our privileged service in
                      // progress but not confirmed yet - NOT safe to run pm compile calls
    AUTHORIZED        // Bound and confirmed ready - safe to run pm compile calls
}

/**
 * Thin wrapper around rikka.shizuku:api. Centralizes permission requests and the
 * binder connection to our privileged [UserService], so the rest of the app never
 * touches the Shizuku API directly.
 *
 * Note on "disabling" Shizuku: Android has no public API for an app to revoke a
 * Shizuku permission it was granted - only the Shizuku app itself can do that.
 * [setEnabled] (false) instead makes OtimizadorDroid stop using its connection locally
 * (unbinds the privileged service) until the user flips it back on with [setEnabled] (true).
 *
 * IMPORTANT: [state] only reports AUTHORIZED once the privileged service binder
 * connection is actually confirmed (onServiceConnected fired) - not just once
 * bindUserService() was CALLED. That distinction used to be missing: the app would
 * report "ready" as soon as binding started, and if a batch began compiling right
 * then (e.g. right after resuming from a locked screen, when the binder can take a
 * moment to reconnect), every call failed instantly with "Shizuku service not bound"
 * even though Shizuku itself was working fine - just not finished connecting yet.
 */
object ShizukuManager {

    private const val REQUEST_CODE = 8113

    private val _state = MutableStateFlow(ShizukuState.NOT_INSTALLED)
    val state: StateFlow<ShizukuState> = _state

    private var userService: IUserService? = null
    private var bound = false
    private var enabledByUser = true

    private val permissionListener = OnRequestPermissionResultListener { requestCode, _ ->
        if (requestCode == REQUEST_CODE) {
            refreshState()
        }
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            userService = IUserService.Stub.asInterface(binder)
            bound = true
            DebugLog.log("Shizuku UserService connected")
            // Only NOW is it actually safe to run pm compile calls.
            if (enabledByUser) {
                _state.value = ShizukuState.AUTHORIZED
            }
        }

        override fun onServiceDisconnected(name: ComponentName) {
            userService = null
            bound = false
            DebugLog.log("Shizuku UserService disconnected")
            // The connection can drop transiently (e.g. the OS throttling the process
            // while the screen is off) without the user having done anything. We try to
            // reconnect automatically - but Shizuku's own binder can be briefly
            // unavailable at this exact moment (this is called FROM a callback telling
            // us the connection just died), and calling bindUserService() then throws
            // IllegalStateException("binder haven't been received") - uncaught, that
            // used to crash the whole app on every screen lock/unlock. runCatching makes
            // a failed reconnect attempt harmless instead: refreshState() (triggered
            // elsewhere, e.g. onWindowFocusChanged) will pick it back up once Shizuku's
            // binder is actually available again.
            if (enabledByUser) {
                _state.value = ShizukuState.CONNECTING
                runCatching { bindUserService() }
                    .onFailure { DebugLog.log("Auto-reconnect failed: ${it.javaClass.simpleName}: ${it.message}") }
            }
        }
    }

    private val userServiceArgs by lazy {
        Shizuku.UserServiceArgs(ComponentName("com.otimizadordroid", UserService::class.java.name))
            .daemon(false)
            .processNameSuffix("optimizer_service")
            .debuggable(false)
            .version(1)
    }

    fun init() {
        Shizuku.addRequestPermissionResultListener(permissionListener)
        // Reconexão o mais rápida possível: assim que o servidor do Shizuku volta (ou morre),
        // o estado é refeito na hora, sem esperar o vigia periódico.
        runCatching {
            Shizuku.addBinderReceivedListenerSticky {
                DebugLog.log("Shizuku: binder recebido, reconectando")
                refreshState()
            }
            Shizuku.addBinderDeadListener {
                DebugLog.log("Shizuku: binder morreu")
                userService = null
                bound = false
                refreshState()
            }
        }
        refreshState()
    }

    fun dispose() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        unbindUserService()
    }

    private var connectingSince = 0L

    /**
     * "Modo cão": chamado a cada poucos segundos pelo ShizukuDogService. Detecta binder morto,
     * religa o serviço privilegiado e refaz a conexão se ficar presa em "Conectando".
     * NÃO consegue iniciar o servidor do Shizuku se ele foi encerrado (isso exige ADB/root).
     */
    fun dogTick(): ShizukuState {
        if (!enabledByUser) return _state.value
        val svc = userService
        if (bound && svc != null && !runCatching { svc.asBinder().pingBinder() }.getOrDefault(false)) {
            DebugLog.log("Modo cão: binder do UserService morreu, religando")
            userService = null
            bound = false
        }
        refreshState()
        if (_state.value == ShizukuState.CONNECTING) {
            val now = System.currentTimeMillis()
            if (connectingSince == 0L) connectingSince = now
            else if (now - connectingSince > 6_000L) {
                DebugLog.log("Modo cão: conexão presa há 6s, refazendo")
                connectingSince = 0L
                runCatching { unbindUserService() }
                refreshState()
            }
        } else {
            connectingSince = 0L
        }
        return _state.value
    }

    fun refreshState() {
        _state.value = when {
            !isShizukuAvailable() -> ShizukuState.NOT_INSTALLED
            Shizuku.checkSelfPermission() != android.content.pm.PackageManager.PERMISSION_GRANTED -> ShizukuState.UNAUTHORIZED
            !enabledByUser -> ShizukuState.DISABLED
            bound && userService != null -> ShizukuState.AUTHORIZED
            else -> {
                bindUserService()
                ShizukuState.CONNECTING
            }
        }
    }

    private fun isShizukuAvailable(): Boolean = try {
        Shizuku.pingBinder()
    } catch (t: Throwable) {
        false
    }

    fun requestPermission() {
        if (!isShizukuAvailable()) return
        if (Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            enabledByUser = true
            refreshState()
            return
        }
        Shizuku.requestPermission(REQUEST_CODE)
    }

    /**
     * Turns OtimizadorDroid's own use of the Shizuku connection on/off - used by both
     * the Início "Conceder acesso" button and the Configurações switch, so they always
     * behave identically.
     *
     * Always re-checks the LIVE permission via [Shizuku.checkSelfPermission] instead of
     * our cached [state] - the cached value can go stale if permission was granted or
     * revoked from inside the Shizuku app itself while this activity wasn't watching,
     * and trusting a stale value was why re-enabling from Configurações could silently
     * do nothing instead of showing Shizuku's permission dialog.
     */
    fun setEnabled(enabled: Boolean) {
        enabledByUser = enabled
        if (!enabled) {
            unbindUserService()
            refreshState()
            return
        }
        if (!isShizukuAvailable()) {
            refreshState()
            return
        }
        if (Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            refreshState()
        } else {
            // Not currently granted (first time, or revoked from inside the Shizuku app) -
            // this is what actually pops Shizuku's "Allow" dialog; refreshState() alone
            // only checks the existing grant, it never requests a new one.
            Shizuku.requestPermission(REQUEST_CODE)
        }
    }

    private fun bindUserService() {
        if (bound) return
        // Shizuku's own binder can be transiently unavailable right when the screen
        // locks/unlocks (this is what crashed the app - see onServiceDisconnected's
        // comment). Every call site that can trigger this now goes through this single
        // guarded entry point instead of each needing its own try-catch.
        runCatching { Shizuku.bindUserService(userServiceArgs, serviceConnection) }
            .onFailure { DebugLog.log("bindUserService failed: ${it.javaClass.simpleName}: ${it.message}") }
    }

    private fun unbindUserService() {
        if (bound) {
            runCatching { Shizuku.unbindUserService(userServiceArgs, serviceConnection, true) }
            bound = false
            userService = null
        }
    }

    /** Runs `pm compile -m <mode> -f <packageName>` inside the privileged Shizuku process. */
    suspend fun compilePackage(packageName: String, mode: String): String = suspendCancellableCoroutine { cont ->
        val svc = userService
        if (svc == null) {
            val msg = "ERROR: Shizuku service not bound"
            DebugLog.log("compilePackage($packageName, $mode) -> $msg")
            cont.resume(msg)
            return@suspendCancellableCoroutine
        }
        try {
            val result = svc.compilePackage(packageName, mode)
            DebugLog.log("compilePackage($packageName, $mode) -> $result")
            cont.resume(result)
        } catch (t: Throwable) {
            // Include the exception's class name so a failure is never just a bare,
            // undiagnosable "ERROR: null" when t.message happens to be empty (common
            // for RemoteException/DeadObjectException when the remote process was
            // killed mid-call, e.g. by Doze while the screen was off).
            val msg = "ERROR: ${t.javaClass.simpleName}: ${t.message ?: "sem detalhes"}"
            DebugLog.log("compilePackage($packageName, $mode) -> $msg")
            cont.resume(msg)
        }
    }

    /** Removes [packageName] for [userId] via the PackageManager binder (see
     *  UserService.uninstallPackage) - the path that still works on Android 17, where the
     *  `pm uninstall` shell command refuses system apps for non-root callers. */
    suspend fun uninstallPackage(packageName: String, userId: Int, keepData: Boolean): String = suspendCancellableCoroutine { cont ->
        val svc = userService
        if (svc == null) {
            cont.resume("ERROR: Shizuku service not bound")
            return@suspendCancellableCoroutine
        }
        try {
            val result = svc.uninstallPackage(packageName, userId, keepData)
            DebugLog.log("uninstallPackage($packageName, user=$userId, keepData=$keepData) -> $result")
            cont.resume(result)
        } catch (t: Throwable) {
            val msg = "ERROR: ${t.javaClass.simpleName}: ${t.message ?: "sem detalhes"}"
            DebugLog.log("uninstallPackage($packageName) -> $msg")
            cont.resume(msg)
        }
    }

    /** Remove os cards dos pacotes da tela de Recentes (ver UserService.removeRecentTasks). */
    suspend fun removeRecentTasks(packages: Collection<String>): String = suspendCancellableCoroutine { cont ->
        val svc = userService
        if (svc == null) {
            cont.resume("ERROR: Shizuku service not bound")
            return@suspendCancellableCoroutine
        }
        try {
            val result = svc.removeRecentTasks(packages.joinToString(","))
            DebugLog.log("removeRecentTasks(${packages.size} pkgs) -> $result")
            cont.resume(result)
        } catch (t: Throwable) {
            cont.resume("ERROR: ${t.javaClass.simpleName}: ${t.message ?: "sem detalhes"}")
        }
    }

    fun isReady(): Boolean = bound && userService != null

    /**
     * Runs an arbitrary shell command inside the privileged Shizuku process (e.g.
     * `setprop`, `settings put`, `pm uninstall`, `cmd deviceidle whitelist`). Used by
     * the Modo Desempenho and Desinstalar Apps do Sistema features, which need more
     * shell commands than the dedicated [compilePackage] helper covers. Mirrors
     * compilePackage's own error handling exactly, so every caller gets the same
     * "ERROR: ..." convention to check for failure.
     */
    suspend fun runCommand(command: String): String = suspendCancellableCoroutine { cont ->
        val svc = userService
        if (svc == null) {
            val msg = "ERROR: Shizuku service not bound"
            DebugLog.log("runCommand($command) -> $msg")
            cont.resume(msg)
            return@suspendCancellableCoroutine
        }
        try {
            val result = svc.execCommand(command)
            DebugLog.log("runCommand($command) -> $result")
            cont.resume(result)
        } catch (t: Throwable) {
            val msg = "ERROR: ${t.javaClass.simpleName}: ${t.message ?: "sem detalhes"}"
            DebugLog.log("runCommand($command) -> $msg")
            cont.resume(msg)
        }
    }
}
