package com.otimizadordroid.data.repository

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.otimizadordroid.shizuku.DebugLog
import com.otimizadordroid.shizuku.ShizukuManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.performanceDataStore by preferencesDataStore(name = "otimizador_performance_settings")

/**
 * "Motor de Renderização" - which graphics backend HWUI draws the UI with. Maps to
 * the real, long-documented `debug.hwui.renderer` system property (readable/writable
 * via plain adb shell, no root): empty string lets Android pick automatically,
 * "skiagl" forces the OpenGL/Skia backend, "skiavk" forces the Vulkan/Skia backend.
 */
enum class HwuiRenderer(val propValue: String) {
    AUTO(""),
    OPEN_GL("skiagl"),
    VULKAN("skiavk")
}

/**
 * A min/max refresh rate pair in Hz, written to the same `min_refresh_rate` /
 * `peak_refresh_rate` system settings Android's own Developer Options screen uses.
 * `null` on either side means "leave that side to the system" (the setting is deleted).
 */
data class RefreshRange(val min: Int? = null, val max: Int? = null) {
    val isAuto: Boolean get() = min == null && max == null

    /** Picks a new minimum, raising the maximum along with it if it would end up below. */
    fun withMin(v: Int?): RefreshRange = copy(min = v, max = if (v != null && max != null && max < v) v else max)

    /** Picks a new maximum, lowering the minimum along with it if it would end up above. */
    fun withMax(v: Int?): RefreshRange = copy(max = v, min = if (v != null && min != null && min > v) v else min)

    fun encode(): String = "${min ?: ""},${max ?: ""}"

    companion object {
        fun decode(raw: String): RefreshRange? {
            if (!raw.contains(',')) return raw.toIntOrNull()?.let { RefreshRange(it, it) }
            val parts = raw.split(',')
            if (parts.size != 2) return null
            return RefreshRange(parts[0].toIntOrNull(), parts[1].toIntOrNull())
        }
    }
}

/**
 * "Substituir API Gráfica" per app - real values Android's own `angle_gl_driver_selection_values`
 * setting accepts (same mechanism behind Developer Options > "Graphics Driver Preferences"):
 * an app with no entry at all behaves exactly like DEFAULT, so only the other modes ever need
 * to be persisted. That setting only knows default/native/angle; ANGLE is the layer that runs
 * OpenGL ES on top of Vulkan, so VULKAN is written as "angle" too.
 */
enum class GraphicsApiMode(val settingValue: String?) {
    DEFAULT(null),
    NATIVE("native"),
    ANGLE("angle"),
    VULKAN("angle")
}

data class PerformanceSettings(
    val hwuiRenderer: HwuiRenderer = HwuiRenderer.AUTO,
    // Phone-wide min/max refresh rate.
    val refreshRateGlobal: RefreshRange = RefreshRange(),
    // Per-app driver override - only apps the user explicitly set away from DEFAULT appear here.
    val graphicsApiOverrides: Map<String, GraphicsApiMode> = emptyMap(),
    // Per-app min/max refresh rate, applied only while that app is in the foreground
    // (see the foreground watcher below) and reverted to refreshRateGlobal the moment it
    // isn't anymore - there's no "set this app's refresh rate forever" setting in Android,
    // so watching the foreground app is the real mechanism behind a true per-app rate.
    val refreshRateOverrides: Map<String, RefreshRange> = emptyMap(),
    // Densidade (dpi) do celular todo; null = padrão do aparelho.
    val dpiGlobal: Int? = null,
    // Densidade por app, aplicada só enquanto o app está em primeiro plano (mesmo vigia da taxa).
    val dpiOverrides: Map<String, Int> = emptyMap(),
    // Modo de emergência: ao reiniciar o celular, renderizador e modo de API gráfica voltam ao normal.
    val emergencyReset: Boolean = true
)

/**
 * Backs "Modo Desempenho". Everything here is a real, documented Android system
 * tweak reachable from an ordinary adb shell - none of it needs root, all of it goes
 * through Shizuku's privileged shell exactly like `pm compile` already does. Settings
 * are persisted in DataStore and re-applied automatically whenever Shizuku reaches
 * AUTHORIZED (see OtimizadorDroidApp) - the underlying system properties/settings
 * this writes don't reliably survive a reboot, so this is what keeps them in effect
 * across restarts without needing root or a boot-time service of our own.
 */
class PerformanceRepository(context: Context) {

    private val appContext = context.applicationContext

    private object Keys {
        val HWUI_RENDERER = stringPreferencesKey("hwui_renderer")
        val REFRESH_RATE_GLOBAL = stringPreferencesKey("refresh_rate_global")
        // Each entry is "packageName|ENUM_NAME" - DataStore has no native Map type.
        val GRAPHICS_API_OVERRIDES = stringSetPreferencesKey("graphics_api_overrides")
        val REFRESH_RATE_RANGES = stringSetPreferencesKey("refresh_rate_ranges")
        val DPI_GLOBAL = androidx.datastore.preferences.core.intPreferencesKey("dpi_global")
        val DPI_OVERRIDES = stringSetPreferencesKey("dpi_overrides")
        val EMERGENCY_RESET = androidx.datastore.preferences.core.booleanPreferencesKey("emergency_reset")
        val LAST_BOOT_COUNT = androidx.datastore.preferences.core.intPreferencesKey("last_boot_count")
    }

    val settings: Flow<PerformanceSettings> = appContext.performanceDataStore.data.map { prefs ->
        PerformanceSettings(
            hwuiRenderer = prefs[Keys.HWUI_RENDERER]?.let { runCatching { HwuiRenderer.valueOf(it) }.getOrNull() } ?: HwuiRenderer.AUTO,
            refreshRateGlobal = prefs[Keys.REFRESH_RATE_GLOBAL]?.let { RefreshRange.decode(it) } ?: RefreshRange(),
            graphicsApiOverrides = decodeEnumMap(prefs[Keys.GRAPHICS_API_OVERRIDES], GraphicsApiMode::valueOf),
            refreshRateOverrides = decodeRangeMap(prefs[Keys.REFRESH_RATE_RANGES]),
            dpiGlobal = prefs[Keys.DPI_GLOBAL],
            dpiOverrides = decodeEnumMap(prefs[Keys.DPI_OVERRIDES]) { it.toInt() },
            emergencyReset = prefs[Keys.EMERGENCY_RESET] ?: true
        )
    }

    private fun <T> decodeEnumMap(raw: Set<String>?, parse: (String) -> T): Map<String, T> =
        raw.orEmpty().mapNotNull { token ->
            val sep = token.indexOf('|')
            if (sep <= 0) return@mapNotNull null
            val pkg = token.substring(0, sep)
            runCatching { parse(token.substring(sep + 1)) }.getOrNull()?.let { pkg to it }
        }.toMap()

    private fun decodeRangeMap(raw: Set<String>?): Map<String, RefreshRange> =
        raw.orEmpty().mapNotNull { token ->
            val sep = token.indexOf('|')
            if (sep <= 0) return@mapNotNull null
            val pkg = token.substring(0, sep)
            RefreshRange.decode(token.substring(sep + 1))?.let { pkg to it }
        }.toMap()

    private fun <T> encodeMap(map: Map<String, T>): Set<String> = map.map { (pkg, v) -> "$pkg|$v" }.toSet()

    private fun encodeRangeMap(map: Map<String, RefreshRange>): Set<String> = map.map { (pkg, v) -> "$pkg|${v.encode()}" }.toSet()

    suspend fun setHwuiRenderer(mode: HwuiRenderer) {
        appContext.performanceDataStore.edit { it[Keys.HWUI_RENDERER] = mode.name }
        applyHwuiRenderer(mode)
    }

    suspend fun setRefreshRateGlobal(range: RefreshRange) {
        appContext.performanceDataStore.edit { it[Keys.REFRESH_RATE_GLOBAL] = range.encode() }
        applyRefreshRange(range)
    }

    /** Resets the renderer back to AUTO - the "Redefinir" button on Ajustes de HWUI. */
    suspend fun resetHwuiRenderer() = setHwuiRenderer(HwuiRenderer.AUTO)

    /** Restarts System UI (real, documented via `am force-stop` - it's a regular
     *  system process that Android relaunches on its own right after) so a renderer
     *  change also takes effect there, not just in newly-started apps. */
    suspend fun restartSystemUi(): String = withContext(Dispatchers.IO) {
        ShizukuManager.runCommand("am force-stop com.android.systemui")
    }

    /** Valor atual de `getprop debug.hwui.renderer` (vazio = padrão do sistema). */
    suspend fun readHwuiRenderer(): String = withContext(Dispatchers.IO) {
        ShizukuManager.runCommand("getprop debug.hwui.renderer").trim()
    }

    suspend fun setGraphicsApiMode(packageName: String, mode: GraphicsApiMode, current: Map<String, GraphicsApiMode>) {
        val updated = if (mode == GraphicsApiMode.DEFAULT) current - packageName else current + (packageName to mode)
        appContext.performanceDataStore.edit { it[Keys.GRAPHICS_API_OVERRIDES] = encodeMap(updated) }
        applyGraphicsApiOverrides(updated)
    }

    /** `range == null` (or an all-auto range) clears the override. */
    suspend fun setRefreshRateOverride(packageName: String, range: RefreshRange?, current: Map<String, RefreshRange>) {
        val updated = if (range == null || range.isAuto) current - packageName else current + (packageName to range)
        appContext.performanceDataStore.edit { it[Keys.REFRESH_RATE_RANGES] = encodeRangeMap(updated) }
        // No immediate apply here - refresh-rate overrides only take effect while that
        // app is actually in the foreground (see the watcher this repository exposes).
    }

    /** Re-sends every saved tweak to Shizuku - called whenever the connection becomes
     *  AUTHORIZED (fresh app start, Shizuku reconnect, or right after the user grants
     *  permission), since none of these system properties/settings are guaranteed to
     *  survive a device reboot the way a root-level persist.* property would. */
    suspend fun reapplyAll() = withContext(Dispatchers.IO) {
        val current = runCatching { settingsSnapshot() }.getOrNull() ?: return@withContext
        DebugLog.log("PerformanceRepository.reapplyAll: $current")
        applyHwuiRenderer(current.hwuiRenderer)
        applyRefreshRange(current.refreshRateGlobal)
        if (current.dpiGlobal != null) applyDensity(current.dpiGlobal)
        applyGraphicsApiOverrides(current.graphicsApiOverrides)
    }

    private suspend fun settingsSnapshot(): PerformanceSettings = settings.first()

    private suspend fun applyHwuiRenderer(mode: HwuiRenderer) = withContext(Dispatchers.IO) {
        val value = mode.propValue
        ShizukuManager.runCommand("setprop debug.hwui.renderer $value")
    }

    suspend fun setEmergencyReset(on: Boolean) {
        appContext.performanceDataStore.edit { it[Keys.EMERGENCY_RESET] = on }
    }

    /**
     * Modo de emergência: se o celular foi reiniciado desde a última vez (contador de boots do
     * Android mudou) e a opção está ligada, apaga o renderizador e os modos de API gráfica
     * salvos - assim o reapply automático do Shizuku não os recoloca e tudo volta ao normal.
     */
    suspend fun resetIfRebooted() {
        val current = runCatching {
            android.provider.Settings.Global.getInt(appContext.contentResolver, android.provider.Settings.Global.BOOT_COUNT, -1)
        }.getOrDefault(-1)
        if (current < 0) return
        val prefs = appContext.performanceDataStore.data.first()
        val last = prefs[Keys.LAST_BOOT_COUNT]
        val enabled = prefs[Keys.EMERGENCY_RESET] ?: true
        appContext.performanceDataStore.edit { it[Keys.LAST_BOOT_COUNT] = current }
        if (last != null && last != current && enabled) {
            DebugLog.log("Modo de emergência: reinício detectado, voltando renderizador e API gráfica ao normal")
            appContext.performanceDataStore.edit {
                it[Keys.HWUI_RENDERER] = HwuiRenderer.AUTO.name
                it.remove(Keys.GRAPHICS_API_OVERRIDES)
            }
        }
    }

    /** Taxa real da tela agora, lida do SurfaceFlinger. */
    suspend fun readCurrentRefreshRate(): Int? = withContext(Dispatchers.IO) {
        val out = ShizukuManager.runCommand("dumpsys SurfaceFlinger | grep -m1 -i 'refresh-rate'")
        Regex("""(\d+(?:\.\d+)?)\s*Hz""", RegexOption.IGNORE_CASE).find(out)?.groupValues?.get(1)?.toFloatOrNull()?.let { Math.round(it) }
    }

    private suspend fun applyRefreshRange(range: RefreshRange) = withContext(Dispatchers.IO) {
        // Só a taxa "máxima" apenas LIMITA a tela (ela continua em 60Hz se o conteúdo não pedir mais).
        // Para a taxa mínima valer, o teto (peak) precisa estar no mesmo valor ou acima dele; se
        // estiver automático, sobe o teto para não ficar preso no padrão do aparelho (60Hz).
        val peak = range.max ?: range.min?.let { 240 }
        val cmd = buildString {
            append(if (range.min == null) "settings delete system min_refresh_rate" else "settings put system min_refresh_rate ${range.min}")
            append("; ")
            append(if (peak == null) "settings delete system peak_refresh_rate" else "settings put system peak_refresh_rate $peak")
            // Xiaomi/HyperOS guarda a escolha do usuário em outra chave; inofensivo nos demais aparelhos.
            append("; ")
            append(if (range.min == null) "settings delete system user_refresh_rate" else "settings put system user_refresh_rate ${range.min}")
        }
        ShizukuManager.runCommand(cmd)
    }

    /** Taxas (Hz) que as telas do aparelho realmente suportam, lidas de `dumpsys display`. */
    suspend fun readSupportedRefreshRates(): List<Int> = withContext(Dispatchers.IO) {
        val out = ShizukuManager.runCommand("dumpsys display")
        Regex("""fps=(\d+(?:\.\d+)?)""").findAll(out)
            .mapNotNull { it.groupValues[1].toFloatOrNull()?.let { f -> Math.round(f) } }
            .filter { it in 20..360 }
            .toSortedSet().toList()
    }

    // ------------------------------------------------------------------ DPI

    /** Densidade física (padrão) e atual, lidas de `wm density`. */
    suspend fun readDensity(): Pair<Int, Int>? = withContext(Dispatchers.IO) {
        val out = ShizukuManager.runCommand("wm density")
        val physical = Regex("""Physical density:\s*(\d+)""").find(out)?.groupValues?.get(1)?.toIntOrNull() ?: return@withContext null
        val override = Regex("""Override density:\s*(\d+)""").find(out)?.groupValues?.get(1)?.toIntOrNull()
        physical to (override ?: physical)
    }

    private suspend fun applyDensity(dpi: Int?) = withContext(Dispatchers.IO) {
        ShizukuManager.runCommand(if (dpi == null) "wm density reset" else "wm density $dpi")
    }

    suspend fun setDpiGlobal(dpi: Int?) {
        appContext.performanceDataStore.edit { prefs ->
            if (dpi == null) {
                prefs.remove(Keys.DPI_GLOBAL)
            } else {
                prefs[Keys.DPI_GLOBAL] = dpi
            }
        }
        applyDensity(dpi)
    }

    suspend fun setDpiOverride(packageName: String, dpi: Int?, current: Map<String, Int>) {
        val updated = if (dpi == null) current - packageName else current + (packageName to dpi)
        appContext.performanceDataStore.edit { it[Keys.DPI_OVERRIDES] = encodeMap(updated) }
    }

    /** Settings.Global's angle_gl_driver_selection_pkgs/_values must always be written
     *  as a full pair of comma-lists reflecting every app with a non-default driver -
     *  Android doesn't offer a way to toggle a single entry in place. */
    private suspend fun applyGraphicsApiOverrides(overrides: Map<String, GraphicsApiMode>) = withContext(Dispatchers.IO) {
        if (overrides.isEmpty()) {
            ShizukuManager.runCommand("settings delete global angle_gl_driver_selection_pkgs")
            ShizukuManager.runCommand("settings delete global angle_gl_driver_selection_values")
            return@withContext
        }
        val pkgs = overrides.keys.joinToString(",")
        val values = overrides.values.joinToString(",") { it.settingValue ?: "default" }
        ShizukuManager.runCommand("settings put global angle_gl_driver_selection_pkgs $pkgs")
        ShizukuManager.runCommand("settings put global angle_gl_driver_selection_values $values")
    }

    /**
     * Polls the real foreground app (`dumpsys activity activities`, same data Android's
     * own Recents/Usage Access screens read) roughly twice a second and, whenever it
     * changes, applies that app's configured min/max Hz or reverts to the phone-wide range. Only
     * does any work at all while at least one app has a refresh-rate override set, so it
     * costs nothing for everyone who never touches that screen. Meant to be launched
     * once as a long-running coroutine (see OtimizadorDroidApp) and left running.
     */
    suspend fun watchForegroundAppForRefreshRate() = withContext(Dispatchers.IO) {
        var lastAppliedPackage: String? = null
        // Primeiro pacote no formato "pacote/Atividade" nas linhas de foco (Android 8 até 17).
        val focusRegex = Regex("""\s([a-zA-Z][a-zA-Z0-9_]*(?:\.[a-zA-Z0-9_]+)+)/[A-Za-z0-9_.$]+""")
        while (true) {
            val snap = runCatching { settingsSnapshot() }.getOrNull()
            val rateOverrides = snap?.refreshRateOverrides.orEmpty()
            val dpiOverrides = snap?.dpiOverrides.orEmpty()
            if (snap == null || (rateOverrides.isEmpty() && dpiOverrides.isEmpty())) {
                lastAppliedPackage = null
                kotlinx.coroutines.delay(5000)
                continue
            }
            val dump = runCatching {
                ShizukuManager.runCommand(
                    "dumpsys activity activities | grep -E 'topResumedActivity|ResumedActivity'; " +
                        "dumpsys window | grep -E 'mCurrentFocus|mFocusedApp'"
                )
            }.getOrNull().orEmpty()
            val foregroundPkg = focusRegex.find(dump)?.groupValues?.getOrNull(1)
            if (foregroundPkg != null && foregroundPkg != lastAppliedPackage) {
                val range = rateOverrides[foregroundPkg]
                if (range != null) applyRefreshRange(range)
                else if (rateOverrides.containsKey(lastAppliedPackage)) applyRefreshRange(snap.refreshRateGlobal)
                val dpi = dpiOverrides[foregroundPkg]
                if (dpi != null) applyDensity(dpi)
                else if (dpiOverrides.containsKey(lastAppliedPackage)) applyDensity(snap.dpiGlobal)
                lastAppliedPackage = foregroundPkg
            }
            kotlinx.coroutines.delay(1000)
        }
    }
}
