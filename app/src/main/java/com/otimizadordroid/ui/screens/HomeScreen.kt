package com.otimizadordroid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.launch
import com.otimizadordroid.shizuku.ShizukuManager
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otimizadordroid.data.repository.AppSettings
import com.otimizadordroid.data.repository.CompileMode
import com.otimizadordroid.shizuku.ShizukuState
import com.otimizadordroid.ui.components.GlassCard
import com.otimizadordroid.ui.components.GlassChip
import com.otimizadordroid.ui.components.GlowButton
import com.otimizadordroid.ui.i18n.LocalStrings
import com.otimizadordroid.ui.i18n.Strings

@Composable
fun HomeScreen(
    appCount: Int,
    selectedMode: CompileMode,
    shizukuState: ShizukuState,
    settings: AppSettings,
    onSelectMode: (CompileMode) -> Unit,
    onRequestShizuku: () -> Unit,
    onLanguageChange: (String) -> Unit
) {
    val strings = LocalStrings.current
    var showLanguagePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick language switcher - the full Idioma menu also lives in Configurações,
        // this is just a shortcut so changing it doesn't require leaving Início. Shows
        // the current language's flag; tap opens the picker, drag up/down cycles
        // through languages directly without opening anything.
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            LanguageQuickSwitch(
                currentLanguage = settings.language,
                onTap = { showLanguagePicker = true },
                onCycle = { newCode -> onLanguageChange(newCode) }
            )
        }

        UpdateBanner(strings)

        // Hero status card - kept as compact as it reasonably can be (smaller text,
        // tighter internal spacing) so all 3 mode cards below it still fit on screen
        // together without needing to scroll on a typical phone.
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GlassChip(text = strings.systemStatus)
                val statusText = when (shizukuState) {
                    ShizukuState.AUTHORIZED -> strings.readyToOptimize
                    ShizukuState.CONNECTING -> strings.shizukuConnecting
                    ShizukuState.UNAUTHORIZED -> strings.waitingShizukuPermission
                    ShizukuState.DISABLED -> strings.shizukuDisabled
                    ShizukuState.NOT_INSTALLED -> strings.shizukuNotFound
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = strings.appsDetected(appCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (shizukuState != ShizukuState.AUTHORIZED && shizukuState != ShizukuState.CONNECTING) {
                    Spacer(Modifier.height(2.dp))
                    GlowButton(text = strings.grantShizukuAccess, onClick = onRequestShizuku)
                }
            }
        }

        // Mode selector cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ModeCard(
                icon = Icons.Filled.Bolt,
                iconColor = Color(0xFFFF9800),
                title = strings.modeSpeedNormalTitle,
                description = strings.modeSpeedNormalDesc,
                selected = selectedMode == CompileMode.SPEED_PROFILE,
                onClick = { onSelectMode(CompileMode.SPEED_PROFILE) }
            )
            ModeCard(
                icon = Icons.Filled.RocketLaunch,
                iconColor = Color(0xFFB57EDC),
                title = strings.modeSpeedCompleteTitle,
                description = strings.modeSpeedCompleteDesc,
                selected = selectedMode == CompileMode.SPEED,
                onClick = { onSelectMode(CompileMode.SPEED) }
            )
            ModeCard(
                icon = Icons.Filled.Whatshot,
                iconColor = Color(0xFFE74C3C),
                title = strings.modeExtremeTitle,
                description = strings.modeExtremeDesc,
                selected = selectedMode == CompileMode.EVERYTHING,
                onClick = { onSelectMode(CompileMode.EVERYTHING) }
            )
        }

        // A fixed spacer instead of weight(1f) - weight isn't compatible with a
        // scrollable Column (which measures with unbounded height), and this screen
        // needs to scroll so the mode cards stay reachable even when the hero card
        // grows taller (e.g. showing the "Conceder acesso" button).
        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showLanguagePicker) {
        LanguagePickerDialog(
            strings = strings,
            selected = settings.language,
            onSelect = { code ->
                onLanguageChange(code)
                showLanguagePicker = false
            },
            onDismiss = { showLanguagePicker = false }
        )
    }
}

@Composable
private fun LanguagePickerDialog(strings: Strings, selected: String, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surfaceContainerHigh,
        titleContentColor = scheme.onSurface,
        title = { Text(strings.languageSection, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickLanguageOption("🇧🇷 " + strings.langPortuguese, "pt-BR", selected, onSelect)
                QuickLanguageOption("🇵🇹 " + strings.langPortugal, "pt-PT", selected, onSelect)
                QuickLanguageOption("🇺🇸 " + strings.langEnglish, "en", selected, onSelect)
                QuickLanguageOption("🇪🇸 " + strings.langSpanish, "es", selected, onSelect)
                QuickLanguageOption("🇷🇴 " + strings.langRomanian, "ro", selected, onSelect)
                QuickLanguageOption("🇫🇷 " + strings.langFrench, "fr", selected, onSelect)
                QuickLanguageOption("🇨🇳 " + strings.langChinese, "zh", selected, onSelect)
                QuickLanguageOption("🇯🇵 " + strings.langJapanese, "ja", selected, onSelect)
                QuickLanguageOption("🇰🇷 " + strings.langKorean, "ko", selected, onSelect)
                QuickLanguageOption("🇮🇳 " + strings.langHindi, "hi", selected, onSelect)
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun QuickLanguageOption(label: String, code: String, selected: String, onSelect: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val isSelected = code == selected
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) scheme.primaryContainer.copy(alpha = 0.15f) else scheme.surfaceContainer.copy(alpha = 0.4f))
            .clickable { onSelect(code) }
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.titleMedium, color = if (isSelected) scheme.primary else scheme.onSurface)
        if (isSelected) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = scheme.primary)
        }
    }
}

@Composable
private fun LanguageQuickSwitch(currentLanguage: String, onTap: () -> Unit, onCycle: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val languageCodes = remember { listOf("pt-BR", "pt-PT", "en", "es", "ro", "fr", "zh", "ja", "ko", "hi") }
    var dragAccum by remember { mutableStateOf(0f) }

    fun cycle(forward: Boolean) {
        val idx = languageCodes.indexOf(currentLanguage).let { if (it < 0) 0 else it }
        val nextIdx = if (forward) (idx + 1).mod(languageCodes.size) else (idx - 1 + languageCodes.size).mod(languageCodes.size)
        onCycle(languageCodes[nextIdx])
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(scheme.surfaceContainerHigh.copy(alpha = 0.7f))
            .pointerInput(currentLanguage) {
                detectVerticalDragGestures(
                    onDragEnd = { dragAccum = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragAccum += dragAmount
                        val threshold = 56f
                        if (dragAccum <= -threshold) {
                            cycle(forward = true) // dragged up -> next language
                            dragAccum = 0f
                        } else if (dragAccum >= threshold) {
                            cycle(forward = false) // dragged down -> previous language
                            dragAccum = 0f
                        }
                    }
                )
            }
            .clickable(onClick = onTap)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = flagFor(currentLanguage), style = MaterialTheme.typography.titleMedium)
    }
}

private fun flagFor(code: String): String = when (code) {
    "pt-BR" -> "🇧🇷"
    "pt-PT" -> "🇵🇹"
    "en" -> "🇺🇸"
    "es" -> "🇪🇸"
    "ro" -> "🇷🇴"
    "fr" -> "🇫🇷"
    "zh" -> "🇨🇳"
    "ja" -> "🇯🇵"
    "ko" -> "🇰🇷"
    "hi" -> "🇮🇳"
    else -> "🌐"
}

@Composable
private fun ModeCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: androidx.compose.ui.graphics.Color,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    GlassCard(modifier = Modifier.fillMaxWidth(), active = selected, onClick = onClick) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) iconColor.copy(alpha = 0.25f) else iconColor.copy(alpha = 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
                }
                if (selected) {
                    Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = "Selecionado", tint = scheme.primary)
                } else {
                    Icon(
                        imageVector = Icons.Filled.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = scheme.outline
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) scheme.primary else scheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(text = description, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
        }
    }
}


/** Aviso na página inicial quando há versão nova (ou enquanto ela baixa/instala). */
@Composable
private fun UpdateBanner(strings: Strings) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val ui by com.otimizadordroid.update.UpdateManager.state.collectAsState()
    val u = ui
    val info = when (u) {
        is com.otimizadordroid.update.UpdateUi.Available -> u.info
        is com.otimizadordroid.update.UpdateUi.InstallFailed -> u.info
        is com.otimizadordroid.update.UpdateUi.Downloading -> u.info
        is com.otimizadordroid.update.UpdateUi.Installing -> u.info
        is com.otimizadordroid.update.UpdateUi.AwaitingConfirmation -> u.info
        else -> return
    }
    val busy = u is com.otimizadordroid.update.UpdateUi.Downloading || u is com.otimizadordroid.update.UpdateUi.Installing ||
        u is com.otimizadordroid.update.UpdateUi.AwaitingConfirmation
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                strings.updateAvailableMsg.replace("{v}", info.version),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            when {
                u is com.otimizadordroid.update.UpdateUi.Downloading -> {
                    val pct = if (u.total > 0) " " + (u.downloaded * 100 / u.total) + "%" else ""
                    Text(strings.updateDownloading + pct, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                u is com.otimizadordroid.update.UpdateUi.Installing ->
                    Text(strings.updateInstalling, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                u is com.otimizadordroid.update.UpdateUi.AwaitingConfirmation ->
                    Text(strings.updateAwaiting, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                u is com.otimizadordroid.update.UpdateUi.InstallFailed ->
                    Text(strings.updateErrOther + (if (u.detail.isNotBlank()) " (" + u.detail + ")" else ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            if (!busy) {
                GlowButton(text = strings.updateNowButton, onClick = {
                    val shizukuOk = ShizukuManager.state.value == ShizukuState.AUTHORIZED
                    if (!shizukuOk && !com.otimizadordroid.update.UpdateManager.canInstallPackages(context)) {
                        runCatching {
                            context.startActivity(
                                android.content.Intent(
                                    android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                    android.net.Uri.parse("package:" + context.packageName)
                                ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    } else {
                        scope.launch { com.otimizadordroid.update.UpdateManager.install(context, info) }
                    }
                })
            }
        }
    }
}
