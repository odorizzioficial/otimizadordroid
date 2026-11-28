package com.otimizadordroid.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.provider.Settings
import com.otimizadordroid.shizuku.ShizukuManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Lista os apps abertos em segundo plano ou nos Recentes e os encerra via Shizuku:
 * force-stop + remoção do card da tela de Recentes.
 */
object MemoryCleaner {
    data class BgApp(val packageName: String, val name: String)

    /** Apps de sistema que nunca devem ser encerrados mesmo aparecendo nos Recentes. */
    private val NEVER = setOf(
        "android", "com.android.systemui", "com.android.phone", "com.android.incallui",
        "com.samsung.android.incallui", "com.google.android.dialer", "com.android.server.telecom",
        "com.sec.android.app.launcher", "com.samsung.android.app.launcher"
    )

    suspend fun listBackground(context: Context): List<BgApp> = withContext(Dispatchers.IO) {
        val out = ShizukuManager.runCommand("ps -A -o NAME")
        if (out.startsWith("ERROR")) return@withContext emptyList()
        val running = out.lineSequence()
            .map { it.trim().substringBefore(':') }
            .filter { it.contains('.') }
            .toSet()
        val recent = mutableSetOf<String>()
        val recents = ShizukuManager.runCommand("dumpsys activity recents")
        if (!recents.startsWith("ERROR")) {
            Regex("""realActivity=\{?([A-Za-z][A-Za-z0-9_]*(?:\.[A-Za-z0-9_]+)+)/""").findAll(recents).forEach { recent.add(it.groupValues[1]) }
            Regex("""\bA=\d+:([A-Za-z][A-Za-z0-9_]*(?:\.[A-Za-z0-9_]+)+)""").findAll(recents).forEach { recent.add(it.groupValues[1]) }
        }
        val pm = context.packageManager
        val launcher = runCatching {
            pm.resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)?.activityInfo?.packageName
        }.getOrNull()
        val ime = runCatching {
            Settings.Secure.getString(context.contentResolver, "default_input_method")?.substringBefore('/')
        }.getOrNull()
        pm.getInstalledApplications(0)
            .filter {
                val pkg = it.packageName
                val isSystem = (it.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                pkg != context.packageName && pkg != launcher && pkg != ime && pkg !in NEVER &&
                    if (isSystem) {
                        // Apps de sistema só entram se estiverem nos Recentes e forem apps "de abrir" (ex.: Meus Arquivos).
                        pkg in recent && pm.getLaunchIntentForPackage(pkg) != null
                    } else {
                        pkg in running || pkg in recent
                    }
            }
            .map { BgApp(it.packageName, runCatching { it.loadLabel(pm).toString() }.getOrDefault(it.packageName)) }
            .sortedBy { it.name.lowercase() }
    }

    /** Fecha, força a parada e tira dos Recentes todos os pacotes informados. */
    suspend fun clean(packages: List<String>): Int = withContext(Dispatchers.IO) {
        if (packages.isEmpty()) return@withContext 0
        // Primeiro tira os cards dos Recentes (o app ainda existe), depois mata os processos.
        ShizukuManager.removeRecentTasks(packages)
        ShizukuManager.runCommand(packages.joinToString("; ") { "am force-stop $it" })
        // Alguns apps (WhatsApp, Instagram) se reabrem sozinhos; uma segunda passada garante.
        ShizukuManager.removeRecentTasks(packages)
        ShizukuManager.runCommand(packages.joinToString("; ") { "am force-stop $it" } + "; am kill-all")
        packages.size
    }

    suspend fun cleanAll(context: Context): Int = clean(listBackground(context).map { it.packageName })
}
