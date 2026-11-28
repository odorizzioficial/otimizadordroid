package com.otimizadordroid.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "cyanide_flux_settings")

data class AppSettings(
    val darkMode: Boolean = true,
    val language: String = "pt-BR",
    val defaultMode: String = CompileMode.SPEED_PROFILE.flag,
    val includeSystemApps: Boolean = false,
    // Animated gradient background + stronger glass glow on cards. Defaults on (it's
    // the app's whole visual identity) but can be turned off for lighter weight on
    // older/weaker devices - see SettingsScreen's Aparência section.
    val liquidGlassEffects: Boolean = true,
    // How translucent the glass cards/surfaces look - 0f (almost solid) to 1f (very
    // see-through). Purely cosmetic, independent of liquidGlassEffects (which controls
    // animation, not transparency level).
    val glassOpacity: Float = 0.35f,
    // Shown once, right after install, on the very first launch - gates the rest of
    // the app until the user taps OK acknowledging the responsibility/risk terms.
    val hasAcceptedTerms: Boolean = false,
    val whatsNewSeen: String = "",
    // null = export logs to the default Downloads location. Non-null = a persisted
    // SAF tree URI (as a string) the user picked instead - see LogExporter.
    val exportFolderUri: String? = null,
    val exportFolderName: String? = null,
    // Off by default - most phones handle background optimization fine with the
    // screen off. Recommended specifically for phones that fail/stall an
    // optimization batch when the screen locks (see Configurações).
    val keepScreenOnDuringOptimization: Boolean = false,
    // How many seconds to wait, once an optimization starts, before manually dimming
    // the screen to black (see MainActivity) - the device stays fully awake the whole
    // time (no lock, no deep sleep), this only fakes the visual "screen off" look to
    // save battery instead of leaving it lit and bright the entire batch.
    val screenDimDelaySeconds: Int = 3,
    // Off by default - "Desinstalar Apps do Sistema" gates its Arriscado (red) tier
    // behind a one-time warning dialog the user must explicitly accept before this
    // flips true. Once true, risky removals still ask for a quick per-app
    // confirmation, but skip the full warning text every time - a remembered "I
    // understand the risk" rather than a one-shot gate.
    val riskyDebloatUnlocked: Boolean = false,
    // Shown once, before the terms: the screen listing every permission the app can use.
    val hasSeenPermissionsGate: Boolean = false,
    // "Modo cão": serviço em primeiro plano que religa o Shizuku sozinho quando a conexão cai.
    val shizukuDogMode: Boolean = true,
    // Atualiza sozinho quando há versão nova no GitHub (ver update/UpdateManager).
    val autoUpdate: Boolean = true,
    // False only for the very first emission, before DataStore has been read - lets the
    // UI hold off on onboarding screens instead of flashing them for a frame.
    val loaded: Boolean = false
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val DEFAULT_MODE = stringPreferencesKey("default_mode")
        val INCLUDE_SYSTEM_APPS = booleanPreferencesKey("include_system_apps")
        val LIQUID_GLASS_EFFECTS = booleanPreferencesKey("liquid_glass_effects")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val HAS_ACCEPTED_TERMS = booleanPreferencesKey("has_accepted_terms")
        val WHATS_NEW_SEEN = stringPreferencesKey("whats_new_seen")
        val EXPORT_FOLDER_URI = stringPreferencesKey("export_folder_uri")
        val EXPORT_FOLDER_NAME = stringPreferencesKey("export_folder_name")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on_during_optimization")
        val SCREEN_DIM_DELAY_SECONDS = androidx.datastore.preferences.core.intPreferencesKey("screen_dim_delay_seconds")
        val RISKY_DEBLOAT_UNLOCKED = booleanPreferencesKey("risky_debloat_unlocked")
        val HAS_SEEN_PERMISSIONS_GATE = booleanPreferencesKey("has_seen_permissions_gate")
        val SHIZUKU_DOG_MODE = booleanPreferencesKey("shizuku_dog_mode")
        val AUTO_UPDATE = booleanPreferencesKey("auto_update")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            language = prefs[Keys.LANGUAGE] ?: "pt-BR",
            defaultMode = prefs[Keys.DEFAULT_MODE] ?: CompileMode.SPEED_PROFILE.flag,
            includeSystemApps = prefs[Keys.INCLUDE_SYSTEM_APPS] ?: false,
            liquidGlassEffects = prefs[Keys.LIQUID_GLASS_EFFECTS] ?: true,
            glassOpacity = prefs[Keys.GLASS_OPACITY] ?: 0.35f,
            hasAcceptedTerms = prefs[Keys.HAS_ACCEPTED_TERMS] ?: false,
            whatsNewSeen = prefs[Keys.WHATS_NEW_SEEN] ?: "",
            exportFolderUri = prefs[Keys.EXPORT_FOLDER_URI],
            exportFolderName = prefs[Keys.EXPORT_FOLDER_NAME],
            keepScreenOnDuringOptimization = prefs[Keys.KEEP_SCREEN_ON] ?: false,
            screenDimDelaySeconds = prefs[Keys.SCREEN_DIM_DELAY_SECONDS] ?: 3,
            riskyDebloatUnlocked = prefs[Keys.RISKY_DEBLOAT_UNLOCKED] ?: false,
            hasSeenPermissionsGate = prefs[Keys.HAS_SEEN_PERMISSIONS_GATE] ?: false,
            shizukuDogMode = prefs[Keys.SHIZUKU_DOG_MODE] ?: true,
            autoUpdate = prefs[Keys.AUTO_UPDATE] ?: true,
            loaded = true
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setLanguage(language: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setDefaultMode(mode: String) {
        context.dataStore.edit { it[Keys.DEFAULT_MODE] = mode }
    }

    suspend fun setIncludeSystemApps(enabled: Boolean) {
        context.dataStore.edit { it[Keys.INCLUDE_SYSTEM_APPS] = enabled }
    }

    suspend fun setLiquidGlassEffects(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LIQUID_GLASS_EFFECTS] = enabled }
    }

    suspend fun setGlassOpacity(opacity: Float) {
        context.dataStore.edit { it[Keys.GLASS_OPACITY] = opacity.coerceIn(0.1f, 0.9f) }
    }

    suspend fun setHasAcceptedTerms(accepted: Boolean) {
        context.dataStore.edit { it[Keys.HAS_ACCEPTED_TERMS] = accepted }
    }

    suspend fun setWhatsNewSeen(version: String) {
        context.dataStore.edit { it[Keys.WHATS_NEW_SEEN] = version }
    }

    suspend fun setAutoUpdate(on: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_UPDATE] = on }
    }

    suspend fun setShizukuDogMode(on: Boolean) {
        context.dataStore.edit { it[Keys.SHIZUKU_DOG_MODE] = on }
    }

    suspend fun setHasSeenPermissionsGate(seen: Boolean) {
        context.dataStore.edit { it[Keys.HAS_SEEN_PERMISSIONS_GATE] = seen }
    }

    suspend fun setExportFolder(uri: String?, displayName: String?) {
        context.dataStore.edit {
            if (uri == null) {
                it.remove(Keys.EXPORT_FOLDER_URI)
                it.remove(Keys.EXPORT_FOLDER_NAME)
            } else {
                it[Keys.EXPORT_FOLDER_URI] = uri
                it[Keys.EXPORT_FOLDER_NAME] = displayName ?: uri
            }
        }
    }

    suspend fun setKeepScreenOnDuringOptimization(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setScreenDimDelaySeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.SCREEN_DIM_DELAY_SECONDS] = seconds.coerceIn(1, 30) }
    }

    suspend fun setRiskyDebloatUnlocked(unlocked: Boolean) {
        context.dataStore.edit { it[Keys.RISKY_DEBLOAT_UNLOCKED] = unlocked }
    }
}
