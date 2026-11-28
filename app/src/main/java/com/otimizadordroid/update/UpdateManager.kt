package com.otimizadordroid.update

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import com.otimizadordroid.shizuku.DebugLog
import com.otimizadordroid.shizuku.ShizukuManager
import com.otimizadordroid.shizuku.ShizukuState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean

/** Uma versão nova encontrada no GitHub. */
data class UpdateInfo(
    val version: String,
    val notes: String,
    val downloadUrl: String,
    val pageUrl: String,
    val sizeBytes: Long
) {
    val canInstallInApp: Boolean get() = downloadUrl.endsWith(".apk", ignoreCase = true)
}

enum class UpdateError { NETWORK, RATE_LIMIT, NO_RELEASE, INVALID }
enum class InstallFailure { NETWORK, STORAGE, SIGNATURE, BLOCKED, NO_APK, OTHER }

sealed interface UpdateUi {
    data object Idle : UpdateUi
    data object Checking : UpdateUi
    data object UpToDate : UpdateUi
    data class Available(val info: UpdateInfo) : UpdateUi
    data class CheckFailed(val error: UpdateError) : UpdateUi
    data class Downloading(val info: UpdateInfo, val downloaded: Long, val total: Long) : UpdateUi
    data class Installing(val info: UpdateInfo) : UpdateUi
    data class AwaitingConfirmation(val info: UpdateInfo, val shown: Boolean) : UpdateUi
    data class InstallFailed(val info: UpdateInfo, val kind: InstallFailure, val detail: String) : UpdateUi
}

/**
 * Atualização pelo GitHub (mesmo estilo do TecladoIA): consulta o release "Latest" do
 * repositório, baixa o APK e instala. Com o Shizuku ativo a instalação é silenciosa
 * (`pm install -r`, sem janela de confirmação); sem ele, o APK vai ao instalador do
 * Android, que pede uma confirmação. Em ambos os casos o Android só aceita o APK se ele
 * for assinado com a mesma chave do app instalado e tiver versão maior.
 */
object UpdateManager {

    private const val OWNER = "odorizzioficial"
    private const val REPO = "otimizadordroid"
    private const val LATEST_URL = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"
    const val RELEASES_URL = "https://github.com/$OWNER/$REPO/releases"
    private const val TAG = "UpdateManager"

    private val _state = MutableStateFlow<UpdateUi>(UpdateUi.Idle)
    val state: StateFlow<UpdateUi> = _state

    private val autoDone = AtomicBoolean(false)
    @Volatile private var pendingConfirm: Intent? = null

    fun installedVersion(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull().orEmpty()

    fun canInstallPackages(context: Context): Boolean =
        runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(false)

    fun reset() { pendingConfirm = null; _state.value = UpdateUi.Idle }

    /** Verifica ao abrir o app (uma vez por processo) e, se permitido, já instala. */
    suspend fun autoCheck(context: Context, autoInstall: Boolean) {
        if (!autoDone.compareAndSet(false, true)) return
        val result = check(context)
        if (autoInstall && result is UpdateUi.Available && result.info.canInstallInApp) {
            val silent = ShizukuManager.state.value == ShizukuState.AUTHORIZED
            if (silent || canInstallPackages(context)) install(context, result.info)
        }
    }

    suspend fun check(context: Context): UpdateUi {
        val busy = _state.value
        if (busy is UpdateUi.Downloading || busy is UpdateUi.Installing || busy is UpdateUi.AwaitingConfirmation) return busy
        _state.value = UpdateUi.Checking
        val result = withContext(Dispatchers.IO) { fetchLatest(context) }
        _state.value = result
        if (result is UpdateUi.Available) notifyOnce(context.applicationContext, result.info)
        return result
    }

    /** Avisa por notificação uma única vez por versão nova (sem a permissão de notificações, não mostra nada). */
    private fun notifyOnce(app: Context, info: UpdateInfo) {
        runCatching {
            val prefs = app.getSharedPreferences("update_prefs", Context.MODE_PRIVATE)
            if (prefs.getString("notified_version", null) == info.version) return
            if (!androidx.core.app.NotificationManagerCompat.from(app).areNotificationsEnabled()) return
            val nm = app.getSystemService(android.app.NotificationManager::class.java)
            nm.createNotificationChannel(
                android.app.NotificationChannel("app_updates", "Novas versões", android.app.NotificationManager.IMPORTANCE_DEFAULT)
            )
            val open = app.packageManager.getLaunchIntentForPackage(app.packageName)
            val pi = PendingIntent.getActivity(app, 2, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            nm.notify(
                NOTIFICATION_ID,
                androidx.core.app.NotificationCompat.Builder(app, "app_updates")
                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setContentTitle("Nova versão do OtimizadorDroid")
                    .setContentText("A versão ${info.version} está disponível. Toque para abrir e atualizar.")
                    .setContentIntent(pi)
                    .setAutoCancel(true)
                    .build()
            )
            prefs.edit().putString("notified_version", info.version).apply()
        }
    }

    const val NOTIFICATION_ID = 4204

    private fun fetchLatest(context: Context): UpdateUi {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(LATEST_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "OtimizadorDroid/${installedVersion(context)}")
            }
            when (conn.responseCode) {
                404 -> UpdateUi.CheckFailed(UpdateError.NO_RELEASE)
                403, 429 -> UpdateUi.CheckFailed(UpdateError.RATE_LIMIT)
                200 -> parse(conn.inputStream.bufferedReader().use { it.readText() }, context)
                else -> UpdateUi.CheckFailed(UpdateError.NETWORK)
            }
        } catch (e: IOException) {
            UpdateUi.CheckFailed(UpdateError.NETWORK)
        } catch (e: Exception) {
            UpdateUi.CheckFailed(UpdateError.INVALID)
        } finally {
            conn?.disconnect()
        }
    }

    private fun parse(body: String, context: Context): UpdateUi {
        val json = JSONObject(body)
        val tag = json.optString("tag_name")
        if (json.optBoolean("draft") || json.optBoolean("prerelease") || tag.isBlank()) {
            return UpdateUi.CheckFailed(UpdateError.NO_RELEASE)
        }
        if (!isNewer(tag, installedVersion(context))) return UpdateUi.UpToDate
        var apkUrl = ""
        var apkSize = 0L
        val assets = json.optJSONArray("assets")
        if (assets != null) {
            val apks = (0 until assets.length()).map { assets.getJSONObject(it) }
                .filter { it.optString("name").endsWith(".apk", ignoreCase = true) }
            val pick = apks.firstOrNull { it.optString("name").contains("release", ignoreCase = true) } ?: apks.firstOrNull()
            if (pick != null) {
                apkUrl = pick.optString("browser_download_url")
                apkSize = pick.optLong("size")
            }
        }
        val page = json.optString("html_url").takeIf { isTrusted(it) } ?: RELEASES_URL
        val download = apkUrl.takeIf { isTrusted(it) } ?: page
        return UpdateUi.Available(
            UpdateInfo(
                version = tag.removePrefix("v").removePrefix("V"),
                notes = json.optString("body").trim(),
                downloadUrl = download,
                pageUrl = page,
                sizeBytes = apkSize
            )
        )
    }

    private fun isTrusted(url: String): Boolean {
        if (!url.startsWith("https://")) return false
        val host = url.removePrefix("https://").substringBefore('/').lowercase()
        return host == "github.com" || host.endsWith(".github.com") || host.endsWith(".githubusercontent.com")
    }

    fun isNewer(latest: String, installed: String): Boolean {
        val a = numbers(latest)
        val b = numbers(installed)
        if (a.isEmpty()) return false
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    private fun numbers(v: String): List<Int> =
        Regex("\\d+").findAll(v.substringBefore('-')).mapNotNull { it.value.toIntOrNull() }.toList()

    // ---------------------------------------------------------------- instalação

    suspend fun install(context: Context, info: UpdateInfo) {
        val app = context.applicationContext
        val cur = _state.value
        if (cur is UpdateUi.Downloading || cur is UpdateUi.Installing || cur is UpdateUi.AwaitingConfirmation) return
        if (!info.canInstallInApp) {
            _state.value = UpdateUi.InstallFailed(info, InstallFailure.NO_APK, "")
            return
        }
        pendingConfirm = null
        _state.value = UpdateUi.Downloading(info, 0L, info.sizeBytes)
        try {
            val file = withContext(Dispatchers.IO) { download(app, info) }
            val externalFile = file.absolutePath.startsWith("/storage/") || file.absolutePath.startsWith("/sdcard/")
            if (externalFile && ShizukuManager.state.value == ShizukuState.AUTHORIZED) {
                _state.value = UpdateUi.Installing(info)
                val out = ShizukuManager.runCommand("pm install -r -d \"${file.absolutePath}\"")
                DebugLog.log("Atualização via Shizuku: $out")
                if (out.contains("Success")) return // o Android reinicia o app com a versão nova
                // Falhou (assinatura, versão, acesso ao arquivo...): tenta o instalador do Android.
            }
            _state.value = UpdateUi.Installing(info)
            withContext(Dispatchers.IO) { commitSession(app, file) }
            // O resultado do Android pode chegar antes deste ponto: só troca se nada mudou.
            if (_state.value is UpdateUi.Installing) _state.value = UpdateUi.AwaitingConfirmation(info, shown = true)
        } catch (e: CancellationException) {
            _state.value = UpdateUi.Available(info)
            throw e
        } catch (e: IOException) {
            val noSpace = e.message.orEmpty().contains("ENOSPC") || e.message.orEmpty().contains("No space", true)
            _state.value = UpdateUi.InstallFailed(info, if (noSpace) InstallFailure.STORAGE else InstallFailure.NETWORK, e.message.orEmpty())
        } catch (t: Throwable) {
            _state.value = UpdateUi.InstallFailed(info, InstallFailure.OTHER, (t.message ?: t.javaClass.simpleName).take(120))
        }
    }

    private suspend fun download(app: Context, info: UpdateInfo): File {
        // A pasta externa do app é legível pelo shell do Shizuku; a interna não é.
        val dir = app.externalCacheDir ?: app.cacheDir
        val file = File(dir, "OtimizadorDroid-update.apk")
        if (file.exists()) file.delete()
        val conn = (URL(info.downloadUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "OtimizadorDroid")
        }
        try {
            if (conn.responseCode != 200) throw IOException("HTTP ${conn.responseCode}")
            val total = conn.contentLengthLong.takeIf { it > 0 } ?: info.sizeBytes
            conn.inputStream.use { input ->
                file.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    var copied = 0L
                    var last = 0L
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        copied += n
                        val now = System.currentTimeMillis()
                        if (now - last >= 200) {
                            last = now
                            _state.value = UpdateUi.Downloading(info, copied, total)
                        }
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
        return file
    }

    private fun commitSession(app: Context, file: File) {
        val installer = app.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(app.packageName)
            setSize(file.length())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
            }
        }
        val id = installer.createSession(params)
        val session = installer.openSession(id)
        try {
            session.openWrite("update.apk", 0, file.length()).use { out ->
                file.inputStream().use { it.copyTo(out) }
                session.fsync(out)
            }
            val cb = Intent(app, UpdateInstallReceiver::class.java).setAction(UpdateInstallReceiver.ACTION).setPackage(app.packageName)
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            session.commit(PendingIntent.getBroadcast(app, id, cb, flags).intentSender)
        } catch (t: Throwable) {
            runCatching { session.abandon() }
            throw t
        } finally {
            runCatching { session.close() }
        }
    }

    fun resumeConfirmation(context: Context): Boolean {
        val intent = pendingConfirm ?: return false
        return try {
            context.startActivity(Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (t: Throwable) { false }
    }

    fun onInstallResult(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()
        val info = when (val s = _state.value) {
            is UpdateUi.Installing -> s.info
            is UpdateUi.AwaitingConfirmation -> s.info
            is UpdateUi.InstallFailed -> s.info
            else -> null
        }
        fun fail(kind: InstallFailure) {
            if (info != null) _state.value = UpdateUi.InstallFailed(info, kind, message)
        }
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirm: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION") intent.getParcelableExtra(Intent.EXTRA_INTENT)
                }
                if (confirm != null && info != null) {
                    pendingConfirm = confirm
                    val front = ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
                    val launched = runCatching {
                        context.startActivity(Intent(confirm).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }.isSuccess
                    _state.value = UpdateUi.AwaitingConfirmation(info, shown = front && launched)
                }
            }
            PackageInstaller.STATUS_SUCCESS, PackageInstaller.STATUS_FAILURE_ABORTED -> reset()
            PackageInstaller.STATUS_FAILURE_STORAGE -> fail(InstallFailure.STORAGE)
            PackageInstaller.STATUS_FAILURE_INVALID, PackageInstaller.STATUS_FAILURE_CONFLICT,
            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> fail(InstallFailure.SIGNATURE)
            PackageInstaller.STATUS_FAILURE_BLOCKED -> fail(InstallFailure.BLOCKED)
            else -> fail(InstallFailure.OTHER)
        }
    }
}
