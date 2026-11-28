package com.otimizadordroid.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otimizadordroid.AppInfo
import com.otimizadordroid.data.repository.AppSettings
import com.otimizadordroid.shizuku.ShizukuState
import com.otimizadordroid.ui.components.BatteryOptimizationDialog
import com.otimizadordroid.ui.components.GlassCard
import com.otimizadordroid.ui.i18n.LocalStrings
import com.otimizadordroid.ui.i18n.Strings

private enum class SettingsSection { MAIN, LANGUAGE, APPEARANCE, ABOUT, DEBUG_LOG, SCREEN_ON, UPDATE }

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    shizukuState: ShizukuState,
    isIgnoringBatteryOptimizations: Boolean,
    isActive: Boolean,
    onRequestShizuku: () -> Unit,
    onShizukuEnabledChange: (Boolean) -> Unit,
    onOpenShizukuApp: () -> Unit,
    onOpenShizukuBattery: () -> Unit,
    onShizukuDogModeChange: (Boolean) -> Unit,
    onAutoUpdateChange: (Boolean) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onLanguageChange: (String) -> Unit,
    onLiquidGlassEffectsChange: (Boolean) -> Unit,
    onGlassOpacityChange: (Float) -> Unit,
    debugLogEnabled: Boolean,
    onDebugLogEnabledChange: (Boolean) -> Unit,
    onRequestIgnoreBatteryOptimizations: () -> Unit,
    onExportLogs: () -> Unit,
    onOpenLogFolder: () -> Unit,
    onPickExportFolder: () -> Unit,
    onClearExportFolder: () -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onScreenDimDelayChange: (Int) -> Unit,
    openDebugLogRequested: Boolean,
    onDebugLogRequestConsumed: () -> Unit
) {
    val strings = LocalStrings.current
    var section by remember { mutableStateOf(SettingsSection.MAIN) }
    var showDialog by remember { mutableStateOf<InfoDoc?>(null) }
    var showBatteryExplanationDialog by remember { mutableStateOf(false) }

    // Jumps straight to Log de Depuração when the user tapped the app-wide blinking
    // recording indicator (see RecordingIndicator/MainActivity) instead of landing on
    // this screen's main menu like a normal tab switch would.
    androidx.compose.runtime.LaunchedEffect(openDebugLogRequested) {
        if (openDebugLogRequested) {
            section = SettingsSection.DEBUG_LOG
            onDebugLogRequestConsumed()
        }
    }

    // Without this, a sub-page left open here (e.g. Idioma) could still be "enabled"
    // in Compose's back-handler stack even after swiping away to another tab (Início/
    // Otimizar keep this composable alive nearby for smooth paging), so the system
    // back button/gesture could end up popping the WRONG screen's sub-navigation
    // instead of returning to Configurações' own main menu as expected. Resetting to
    // MAIN as soon as this tab isn't the visible one keeps that from ever happening.
    androidx.compose.runtime.LaunchedEffect(isActive) {
        if (!isActive) section = SettingsSection.MAIN
    }

    // Lets the system/gesture back action return to the main menu from a sub-page
    // instead of leaving the Configurações tab entirely.
    BackHandler(enabled = section != SettingsSection.MAIN) { section = SettingsSection.MAIN }

    AnimatedContent(
        targetState = section,
        transitionSpec = {
            // Lightweight slide+fade (just a translation, no blur/heavy compositing) -
            // slides right-to-left going into a sub-page, left-to-right coming back.
            val goingIn = targetState != SettingsSection.MAIN
            if (goingIn) {
                (slideInHorizontally(initialOffsetX = { it }) + fadeIn())
                    .togetherWith(slideOutHorizontally(targetOffsetX = { -it }) + fadeOut())
            } else {
                (slideInHorizontally(initialOffsetX = { -it }) + fadeIn())
                    .togetherWith(slideOutHorizontally(targetOffsetX = { it }) + fadeOut())
            }
        },
        label = "settings-nav"
    ) { targetSection ->
        when (targetSection) {
            SettingsSection.MAIN -> MainSettingsMenu(
                strings = strings,
                shizukuState = shizukuState,
                isIgnoringBatteryOptimizations = isIgnoringBatteryOptimizations,
                onRequestShizuku = onRequestShizuku,
                onShizukuEnabledChange = onShizukuEnabledChange,
                onOpenShizukuApp = onOpenShizukuApp,
                onOpenShizukuBattery = onOpenShizukuBattery,
                dogMode = settings.shizukuDogMode,
                onDogModeChange = onShizukuDogModeChange,
                onRequestBattery = { showBatteryExplanationDialog = true },
                onOpenScreenOn = { section = SettingsSection.SCREEN_ON },
                onOpenLanguage = { section = SettingsSection.LANGUAGE },
                onOpenAppearance = { section = SettingsSection.APPEARANCE },
                onOpenAbout = { section = SettingsSection.ABOUT },
                onOpenDebugLog = { section = SettingsSection.DEBUG_LOG },
                onOpenUpdate = { section = SettingsSection.UPDATE }
            )

            SettingsSection.LANGUAGE -> SubScreenScaffold(title = strings.languageSection, strings = strings, onBack = { section = SettingsSection.MAIN }) {
                LanguageOption("🇧🇷 " + strings.langPortuguese, "pt-BR", settings.language, onLanguageChange)
                LanguageOption("🇵🇹 " + strings.langPortugal, "pt-PT", settings.language, onLanguageChange)
                LanguageOption("🇺🇸 " + strings.langEnglish, "en", settings.language, onLanguageChange)
                LanguageOption("🇪🇸 " + strings.langSpanish, "es", settings.language, onLanguageChange)
                LanguageOption("🇷🇴 " + strings.langRomanian, "ro", settings.language, onLanguageChange)
                LanguageOption("🇫🇷 " + strings.langFrench, "fr", settings.language, onLanguageChange)
                LanguageOption("🇨🇳 " + strings.langChinese, "zh", settings.language, onLanguageChange)
                LanguageOption("🇯🇵 " + strings.langJapanese, "ja", settings.language, onLanguageChange)
                LanguageOption("🇰🇷 " + strings.langKorean, "ko", settings.language, onLanguageChange)
                LanguageOption("🇮🇳 " + strings.langHindi, "hi", settings.language, onLanguageChange)
            }

            SettingsSection.APPEARANCE -> SubScreenScaffold(title = strings.appearance, strings = strings, onBack = { section = SettingsSection.MAIN }) {
                ToggleRow(
                    title = strings.darkMode,
                    checked = settings.darkMode,
                    onCheckedChange = { checked -> if (checked) onDarkModeChange(true) }
                )
                ToggleRow(
                    title = strings.lightMode,
                    checked = !settings.darkMode,
                    onCheckedChange = { checked -> if (checked) onDarkModeChange(false) }
                )
                Spacer(Modifier.height(8.dp))
                ToggleRow(
                    title = strings.liquidGlassToggle,
                    checked = settings.liquidGlassEffects,
                    onCheckedChange = onLiquidGlassEffectsChange
                )
                Text(
                    text = strings.liquidGlassDesc,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = strings.glassOpacityLabel((settings.glassOpacity * 100).toInt()),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (settings.liquidGlassEffects) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                androidx.compose.material3.Slider(
                    value = settings.glassOpacity,
                    onValueChange = onGlassOpacityChange,
                    valueRange = 0.1f..0.9f,
                    // Opacity only means something while the glass effect itself is
                    // on - locking it out (rather than just hiding it) makes that
                    // dependency obvious instead of the slider silently doing nothing.
                    enabled = settings.liquidGlassEffects,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                )
                Text(
                    text = strings.glassOpacityDesc,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SettingsSection.ABOUT -> SubScreenScaffold(title = strings.aboutSection, strings = strings, onBack = { section = SettingsSection.MAIN }) {
                AboutRow(icon = Icons.Filled.Bolt, iconColor = Color(0xFFFF9800), title = strings.modeSpeedNormalTitle, description = strings.aboutSpeedNormalDesc)
                AboutRow(icon = Icons.Filled.RocketLaunch, iconColor = Color(0xFFB57EDC), title = strings.modeSpeedCompleteTitle, description = strings.aboutSpeedCompleteDesc)
                AboutRow(icon = Icons.Filled.Whatshot, iconColor = Color(0xFFE74C3C), title = strings.modeExtremeTitle, description = strings.aboutExtremeDesc)
                AboutRow(icon = Icons.Filled.Speed, iconColor = Color(0xFF00E5FF), title = strings.performanceTitle, description = strings.aboutPerformanceDesc)
                AboutRow(icon = Icons.Filled.DeleteSweep, iconColor = Color(0xFFE74C3C), title = strings.debloatTitle, description = strings.aboutDebloatDesc)
                BorderedRow(text = strings.appVersionLabel, trailingText = AppInfo.VERSION)
                Spacer(Modifier.height(4.dp))
                InfoDocButton(text = strings.shizukuInfoSection, onClick = { showDialog = InfoDoc.SHIZUKU })
                Spacer(Modifier.height(4.dp))
                InfoDocButton(text = strings.termsSection, onClick = { showDialog = InfoDoc.TERMS })
                Spacer(Modifier.height(4.dp))
                InfoDocButton(text = strings.privacySection, onClick = { showDialog = InfoDoc.PRIVACY })
                Spacer(Modifier.height(4.dp))
                InfoDocButton(text = strings.dataSafetySection, onClick = { showDialog = InfoDoc.DATA_SAFETY })
            }

            SettingsSection.DEBUG_LOG -> SubScreenScaffold(title = strings.debugLogSection, strings = strings, onBack = { section = SettingsSection.MAIN }) {
                ToggleRow(
                    title = strings.debugLogToggle,
                    checked = debugLogEnabled,
                    onCheckedChange = onDebugLogEnabledChange
                )
                Text(
                    text = strings.debugLogDesc,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                BorderedClickableRow(
                    text = strings.exportLogsButton,
                    icon = Icons.Filled.BugReport,
                    onClick = onExportLogs
                )
                Spacer(Modifier.height(4.dp))
                BorderedClickableRow(
                    text = strings.openLogFolderButton,
                    icon = Icons.Filled.FolderOpen,
                    onClick = onOpenLogFolder
                )
                Spacer(Modifier.height(4.dp))
                BorderedClickableRow(
                    text = strings.changeDownloadFolderButton,
                    icon = Icons.Filled.Folder,
                    onClick = onPickExportFolder
                )
                Text(
                    text = if (settings.exportFolderName != null) {
                        strings.exportFolderCustom(settings.exportFolderName)
                    } else {
                        strings.exportFolderDefault
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (settings.exportFolderUri != null) {
                    Text(
                        text = strings.exportFolderReset,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onClearExportFolder)
                    )
                }
            }

            SettingsSection.UPDATE -> SubScreenScaffold(title = strings.updateMenuTitle, strings = strings, onBack = { section = SettingsSection.MAIN }) {
                UpdateSection(strings = strings, autoUpdate = settings.autoUpdate, onAutoUpdateChange = onAutoUpdateChange)
            }

            SettingsSection.SCREEN_ON -> SubScreenScaffold(title = strings.keepScreenOnToggle, strings = strings, onBack = { section = SettingsSection.MAIN }) {
                ToggleRow(
                    title = strings.keepScreenOnToggle,
                    checked = settings.keepScreenOnDuringOptimization,
                    onCheckedChange = onKeepScreenOnChange
                )
                Text(
                    text = strings.keepScreenOnDesc,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.screenDimDelayLabel(settings.screenDimDelaySeconds),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (settings.keepScreenOnDuringOptimization) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                androidx.compose.material3.Slider(
                    value = settings.screenDimDelaySeconds.toFloat(),
                    onValueChange = { onScreenDimDelayChange(it.toInt()) },
                    valueRange = 1f..30f,
                    steps = 28,
                    enabled = settings.keepScreenOnDuringOptimization,
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        thumbColor = Color(0xFFFFC107),
                        activeTrackColor = Color(0xFFFFC107)
                    )
                )
                Text(
                    text = strings.screenDimDelayDesc,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.screenDimOnlyWhileOptimizingWarning,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE74C3C),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    showDialog?.let { doc ->
        val (title, body) = when (doc) {
            InfoDoc.SHIZUKU -> strings.shizukuInfoSection to strings.shizukuInfoBody
            InfoDoc.TERMS -> strings.termsSection to (strings.termsBody + strings.termsPerformanceDebloatAddendum)
            InfoDoc.PRIVACY -> strings.privacySection to strings.privacyBody
            InfoDoc.DATA_SAFETY -> strings.dataSafetySection to strings.dataSafetyBody
        }
        InfoDocDialog(title = title, body = body, closeLabel = strings.appDetailClose, onDismiss = { showDialog = null })
    }
    if (showBatteryExplanationDialog) {
        BatteryOptimizationDialog(
            strings = strings,
            onConfirm = {
                showBatteryExplanationDialog = false
                onRequestIgnoreBatteryOptimizations()
            },
            onDismiss = { showBatteryExplanationDialog = false }
        )
    }
}

@Composable
private fun MainSettingsMenu(
    strings: Strings,
    shizukuState: ShizukuState,
    isIgnoringBatteryOptimizations: Boolean,
    onRequestShizuku: () -> Unit,
    onShizukuEnabledChange: (Boolean) -> Unit,
    onOpenShizukuApp: () -> Unit,
    onOpenShizukuBattery: () -> Unit,
    dogMode: Boolean,
    onDogModeChange: (Boolean) -> Unit,
    onRequestBattery: () -> Unit,
    onOpenScreenOn: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenDebugLog: () -> Unit,
    onOpenUpdate: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column {
            Text(text = strings.settingsTitle, style = MaterialTheme.typography.headlineLarge, color = scheme.onSurface, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.settingsSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant
            )
        }

        SectionCard(icon = Icons.Filled.Android, title = strings.systemIntegration) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(scheme.surfaceContainer.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(text = strings.shizukuStatus, style = MaterialTheme.typography.titleSmall, color = scheme.onSurface)
                            ShizukuStatusIndicator(state = shizukuState, strings = strings)
                        }
                        if (shizukuState == ShizukuState.AUTHORIZED || shizukuState == ShizukuState.DISABLED) {
                            Text(
                                text = strings.manageInShizukuApp,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.primary,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { onOpenShizukuApp() }.padding(top = 2.dp)
                            )
                            Text(
                                text = strings.shizukuBatteryButton,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { onOpenShizukuBattery() }.padding(top = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    ShizukuToggle(
                        state = shizukuState,
                        onEnabledChange = onShizukuEnabledChange,
                        onNeedsInstall = onRequestShizuku
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(scheme.surfaceContainer.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(text = strings.shizukuDogTitle, style = MaterialTheme.typography.titleSmall, color = scheme.onSurface)
                        Text(text = strings.shizukuDogDesc, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                    }
                    Switch(checked = dogMode, onCheckedChange = onDogModeChange)
                }
            }
        }

        SectionCard(icon = Icons.Filled.Android, title = strings.batteryOptimizationButton) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isIgnoringBatteryOptimizations) Color(0xFF2ECC71) else Color(0xFFE74C3C))
                    )
                    Text(
                        text = if (isIgnoringBatteryOptimizations) strings.batteryOptimizationActive else strings.batteryOptimizationInactive,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurface
                    )
                }
                if (!isIgnoringBatteryOptimizations) {
                    TextButton(onClick = onRequestBattery) {
                        Text(strings.batteryOptimizationActivate, color = scheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            MenuRow(icon = Icons.Filled.Lightbulb, title = strings.keepScreenOnToggle, subtitle = strings.keepScreenOnMenuDesc, iconColor = Color(0xFFFFC107), onClick = onOpenScreenOn)
            MenuRow(icon = Icons.Filled.Language, title = strings.languageSection, subtitle = strings.languageMenuDesc, iconColor = Color(0xFF4A90E2), onClick = onOpenLanguage)
            MenuRow(icon = Icons.Filled.Palette, title = strings.appearance, subtitle = strings.appearanceMenuDesc, iconColor = Color(0xFFB57EDC), onClick = onOpenAppearance)
            MenuRow(icon = Icons.Filled.BugReport, title = strings.debugLogSection, subtitle = strings.debugLogMenuDesc, iconColor = Color(0xFFFF9800), onClick = onOpenDebugLog)
            MenuRow(icon = Icons.Filled.SystemUpdate, title = strings.updateMenuTitle, subtitle = strings.updateMenuDesc, iconColor = Color(0xFF00BCD4), onClick = onOpenUpdate)
            MenuRow(icon = Icons.Filled.Info, title = strings.aboutSection, subtitle = strings.aboutMenuDesc, iconColor = Color(0xFF2ECC71), onClick = onOpenAbout)
        }

        DeveloperCreditFooter()
    }
}

/** Small credit line at the very bottom of Configurações, linking out to the
 *  developer's YouTube channel. Uses a generic Material "play/video" icon rather than
 *  YouTube's actual brand mark - Compose's icon library only ships generic Material
 *  Design icons, not trademarked brand logos, so this is the closest visual stand-in
 *  available without pulling in custom vector art. */
@Composable
private fun DeveloperCreditFooter() {
    val scheme = MaterialTheme.colorScheme
    val uriHandler = LocalUriHandler.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp)
            .clickable { uriHandler.openUri("https://www.youtube.com/@odorizzioficial") },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Feito: @odorizzioficial",
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant
        )
        Spacer(Modifier.width(6.dp))
        Icon(
            imageVector = Icons.Filled.SmartDisplay,
            contentDescription = "YouTube",
            tint = Color(0xFFFF0000),
            modifier = Modifier.size(16.dp)
        )
    }
}

/** Shared header (back chevron + title) + scrollable body used by every sub-page. */
@Composable
private fun SubScreenScaffold(
    title: String,
    strings: Strings,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = strings.backAction, tint = scheme.onSurface)
            }
            Spacer(Modifier.width(4.dp))
            Text(text = title, style = MaterialTheme.typography.headlineLarge, color = scheme.onSurface, fontWeight = FontWeight.Bold)
        }
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                content()
            }
        }
    }
}

/** Clickable row on the main menu (icon, title, subtitle, chevron) - matches the
 *  "tap to open a sub-page" pattern from the reference design. */
@Composable
private fun MenuRow(icon: ImageVector, title: String, subtitle: String, iconColor: Color, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = iconColor)
                }
                Column {
                    Text(text = title, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                }
            }
            Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = scheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AboutRow(icon: androidx.compose.ui.graphics.vector.ImageVector, iconColor: Color, title: String, description: String) {
    val scheme = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
        }
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        }
    }
}

/** Plain bordered row (label + value, no click action) - used for the version display,
 *  so it visually matches the other bordered rows/buttons on this screen. */
@Composable
private fun BorderedRow(text: String, trailingText: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(scheme.surfaceContainer.copy(alpha = 0.6f))
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        Text(text = trailingText, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
    }
}

/** Bordered clickable row with an icon + chevron - used for the export/folder actions
 *  on the debug log sub-page. */
@Composable
private fun BorderedClickableRow(text: String, icon: ImageVector, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(scheme.surfaceContainer.copy(alpha = 0.6f))
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = scheme.primary)
            Text(text = text, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface)
        }
        Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = scheme.onSurfaceVariant)
    }
}

/** Which document a tap on "Sobre" opens - each has its own title/body pulled from
 *  Strings, all rendered through the same [InfoDocDialog]. */
private enum class InfoDoc { SHIZUKU, TERMS, PRIVACY, DATA_SAFETY }

/** Row on the "Sobre" sub-page that opens a document (Termos, Privacidade, etc.) in a
 *  scrollable dialog instead of showing the whole text inline. */
@Composable
private fun InfoDocButton(text: String, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(scheme.surfaceContainer.copy(alpha = 0.6f))
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = scheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = scheme.onSurfaceVariant)
    }
}

@Composable
private fun InfoDocDialog(title: String, body: String, closeLabel: String, onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surfaceContainerHigh,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurfaceVariant,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(closeLabel, color = scheme.primary)
            }
        }
    )
}


/** Green dot + "Ativo" when authorized & enabled, yellow + "Conectando..." while the
 *  binder connection is still in progress, red dot + "Inativo" for every other state. */
@Composable
private fun ShizukuStatusIndicator(state: ShizukuState, strings: Strings) {
    val dotColor = when (state) {
        ShizukuState.AUTHORIZED -> Color(0xFF2ECC71)
        ShizukuState.CONNECTING -> Color(0xFFFF9800)
        else -> Color(0xFFE74C3C)
    }
    val label = when (state) {
        ShizukuState.AUTHORIZED -> strings.shizukuActive
        ShizukuState.CONNECTING -> strings.shizukuConnecting
        else -> strings.shizukuInactive
    }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = dotColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * The switch always reflects "is OtimizadorDroid actively using Shizuku right now".
 * - AUTHORIZED -> on; flipping off calls [onEnabledChange](false), which locally
 *   disconnects without touching the Android-level Shizuku grant.
 * - DISABLED / UNAUTHORIZED -> off; flipping on re-enables or requests permission.
 * - NOT_INSTALLED -> disabled switch; tapping instead surfaces the install/permission flow.
 */
@Composable
private fun ShizukuToggle(
    state: ShizukuState,
    onEnabledChange: (Boolean) -> Unit,
    onNeedsInstall: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    when (state) {
        ShizukuState.NOT_INSTALLED -> {
            Switch(checked = false, onCheckedChange = { onNeedsInstall() }, enabled = true)
        }
        else -> {
            Switch(
                checked = state == ShizukuState.AUTHORIZED,
                onCheckedChange = onEnabledChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = scheme.onPrimary,
                    checkedTrackColor = Color(0xFF2ECC71),
                    uncheckedTrackColor = scheme.surfaceContainerHigh
                )
            )
        }
    }
}

@Composable
private fun SectionCard(icon: ImageVector, title: String, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(imageVector = icon, contentDescription = null, tint = scheme.primary)
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = scheme.onSurface,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = scheme.onPrimary,
                checkedTrackColor = scheme.primaryContainer,
                uncheckedTrackColor = scheme.surfaceContainerHigh
            )
        )
    }
}

@Composable
private fun LanguageOption(label: String, code: String, selected: String, onSelect: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val isSelected = code == selected
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) scheme.primaryContainer.copy(alpha = 0.12f) else scheme.surfaceContainer.copy(alpha = 0.4f))
            .clickable { onSelect(code) }
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (isSelected) scheme.primary else scheme.onSurface
        )
        if (isSelected) {
            Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = "Selecionado", tint = scheme.primary)
        }
    }
}


@Composable
private fun UpdateSection(strings: Strings, autoUpdate: Boolean, onAutoUpdateChange: (Boolean) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val ui by com.otimizadordroid.update.UpdateManager.state.collectAsState()
    val installed = com.otimizadordroid.update.UpdateManager.installedVersion(context)
    var installJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    BorderedRow(text = strings.updateInstalledLabel, trailingText = installed)
    var showNews by remember { mutableStateOf(false) }
    if (showNews) WhatsNewDialog(strings = strings, onDismiss = { showNews = false })
    androidx.compose.material3.OutlinedButton(onClick = { showNews = true }, modifier = Modifier.fillMaxWidth()) {
        Text(strings.whatsNewButton)
    }

    val u = ui
    val message: String? = when (u) {
        is com.otimizadordroid.update.UpdateUi.Idle -> null
        is com.otimizadordroid.update.UpdateUi.Checking -> strings.updateChecking
        is com.otimizadordroid.update.UpdateUi.UpToDate -> strings.updateUpToDate
        is com.otimizadordroid.update.UpdateUi.Available -> strings.updateAvailableMsg.replace("{v}", u.info.version)
        is com.otimizadordroid.update.UpdateUi.Downloading -> {
            val pct = if (u.total > 0) " " + (u.downloaded * 100 / u.total) + "%" else ""
            strings.updateDownloading + pct
        }
        is com.otimizadordroid.update.UpdateUi.Installing -> strings.updateInstalling
        is com.otimizadordroid.update.UpdateUi.AwaitingConfirmation -> strings.updateAwaiting
        is com.otimizadordroid.update.UpdateUi.CheckFailed -> when (u.error) {
            com.otimizadordroid.update.UpdateError.NETWORK -> strings.updateErrNetwork
            com.otimizadordroid.update.UpdateError.RATE_LIMIT -> strings.updateErrRate
            com.otimizadordroid.update.UpdateError.NO_RELEASE -> strings.updateErrNoRelease
            com.otimizadordroid.update.UpdateError.INVALID -> strings.updateErrInvalid
        }
        is com.otimizadordroid.update.UpdateUi.InstallFailed -> when (u.kind) {
            com.otimizadordroid.update.InstallFailure.NETWORK -> strings.updateErrNetwork
            com.otimizadordroid.update.InstallFailure.STORAGE -> strings.updateErrStorage
            com.otimizadordroid.update.InstallFailure.SIGNATURE -> strings.updateErrSignature
            com.otimizadordroid.update.InstallFailure.BLOCKED -> strings.updateErrBlocked
            com.otimizadordroid.update.InstallFailure.NO_APK -> strings.updateErrNoApk
            com.otimizadordroid.update.InstallFailure.OTHER -> strings.updateErrOther + (if (u.detail.isNotBlank()) " (" + u.detail + ")" else "")
        }
    }
    if (message != null) {
        val isError = u is com.otimizadordroid.update.UpdateUi.CheckFailed || u is com.otimizadordroid.update.UpdateUi.InstallFailed
        Text(message, style = MaterialTheme.typography.bodyMedium, color = if (isError) scheme.error else scheme.onSurface, fontWeight = FontWeight.SemiBold)
    }
    if (u is com.otimizadordroid.update.UpdateUi.Downloading && u.total > 0) {
        androidx.compose.material3.LinearProgressIndicator(progress = { u.downloaded.toFloat() / u.total }, modifier = Modifier.fillMaxWidth())
    }
    val info = when (u) {
        is com.otimizadordroid.update.UpdateUi.Available -> u.info
        is com.otimizadordroid.update.UpdateUi.InstallFailed -> u.info
        else -> null
    }
    if (info != null && info.notes.isNotBlank()) {
        Text(strings.updateNotesLabel, style = MaterialTheme.typography.labelLarge, color = scheme.onSurfaceVariant)
        Text(info.notes.take(600), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
    }

    val busy = u is com.otimizadordroid.update.UpdateUi.Checking || u is com.otimizadordroid.update.UpdateUi.Downloading ||
        u is com.otimizadordroid.update.UpdateUi.Installing || u is com.otimizadordroid.update.UpdateUi.AwaitingConfirmation
    if (info != null && !busy) {
        androidx.compose.material3.Button(
            onClick = { installJob = scope.launch { com.otimizadordroid.update.UpdateManager.install(context, info) } },
            modifier = Modifier.fillMaxWidth()
        ) { Text(strings.updateNowButton) }
        val shizukuOk = com.otimizadordroid.shizuku.ShizukuManager.state.value == ShizukuState.AUTHORIZED
        if (!shizukuOk && !com.otimizadordroid.update.UpdateManager.canInstallPackages(context)) {
            TextButton(onClick = {
                runCatching {
                    context.startActivity(
                        android.content.Intent(
                            android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            android.net.Uri.parse("package:" + context.packageName)
                        ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }) { Text(strings.updateAllowInstall) }
        }
    }
    if (u is com.otimizadordroid.update.UpdateUi.AwaitingConfirmation && !u.shown) {
        androidx.compose.material3.Button(
            onClick = { com.otimizadordroid.update.UpdateManager.resumeConfirmation(context) },
            modifier = Modifier.fillMaxWidth()
        ) { Text(strings.updateContinue) }
    }
    if (!busy) {
        androidx.compose.material3.OutlinedButton(
            onClick = { scope.launch { com.otimizadordroid.update.UpdateManager.check(context) } },
            modifier = Modifier.fillMaxWidth()
        ) { Text(strings.updateCheckButton) }
    }
    ToggleRow(title = strings.updateAutoTitle, checked = autoUpdate, onCheckedChange = onAutoUpdateChange)
    Text(strings.updateAutoDesc, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
    TextButton(onClick = {
        runCatching {
            context.startActivity(
                android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(com.otimizadordroid.update.UpdateManager.RELEASES_URL))
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }) { Text(strings.updateOpenPage) }
}
