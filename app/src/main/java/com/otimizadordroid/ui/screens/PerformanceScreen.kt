package com.otimizadordroid.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.otimizadordroid.data.db.AppEntity
import com.otimizadordroid.data.repository.GraphicsApiMode
import com.otimizadordroid.data.repository.HwuiRenderer
import com.otimizadordroid.data.repository.PerformanceSettings
import com.otimizadordroid.data.repository.RefreshRange
import com.otimizadordroid.shizuku.ShizukuState
import com.otimizadordroid.ui.components.GlassCard
import com.otimizadordroid.ui.i18n.Strings

private enum class PerformanceSection { HUB, HWUI, GRAPHICS_API, CLEAN_MEMORY, CLEAN_CACHE, REFRESH_RATE, DPI }

/**
 * "Modo Desempenho" - a hub (same "tap a row to open a sub-screen" pattern already
 * used by Configurações) whose three rows separate HWUI, API gráfica and taxa de
 * atualização into their own per-app list screens, matching the layout
 * the user asked to mirror from the friend's app.
 */
@Composable
fun PerformanceScreen(
    strings: Strings,
    settings: PerformanceSettings,
    shizukuState: ShizukuState,
    allApps: List<AppEntity>,
    onRendererChange: (HwuiRenderer) -> Unit,
    onResetRenderer: () -> Unit,
    onRestartSystemUi: () -> Unit,
    onReadRenderer: suspend () -> String,
    onReadSupportedRates: suspend () -> List<Int>,
    onReadCurrentRate: suspend () -> Int?,
    onEmergencyResetChange: (Boolean) -> Unit,
    onReadDensity: suspend () -> Pair<Int, Int>?,
    onDpiGlobalChange: (Int?) -> Unit,
    onDpiOverrideChange: (String, Int?) -> Unit,
    onRefreshRateGlobalChange: (RefreshRange) -> Unit,
    onGraphicsApiChange: (String, GraphicsApiMode) -> Unit,
    onRefreshRateOverrideChange: (String, RefreshRange?) -> Unit
) {
    var section by remember { mutableStateOf(PerformanceSection.HUB) }
    BackHandler(enabled = section != PerformanceSection.HUB) { section = PerformanceSection.HUB }

    when (section) {
        PerformanceSection.HUB -> PerformanceHub(
            strings = strings,
            shizukuState = shizukuState,
            onOpen = { section = it }
        )
        PerformanceSection.HWUI -> HwuiSettingsScreen(
            strings = strings,
            renderer = settings.hwuiRenderer,
            onRendererChange = onRendererChange,
            onReset = onResetRenderer,
            onRestartSystemUi = onRestartSystemUi,
            onReadRenderer = onReadRenderer,
            emergencyReset = settings.emergencyReset,
            onEmergencyResetChange = onEmergencyResetChange,
            onBack = { section = PerformanceSection.HUB }
        )
        PerformanceSection.GRAPHICS_API -> GraphicsApiScreen(
            strings = strings,
            allApps = allApps,
            overrides = settings.graphicsApiOverrides,
            emergencyReset = settings.emergencyReset,
            onEmergencyResetChange = onEmergencyResetChange,
            onChange = onGraphicsApiChange,
            onBack = { section = PerformanceSection.HUB }
        )
        PerformanceSection.CLEAN_MEMORY -> CleanMemoryScreen(
            strings = strings,
            shizukuState = shizukuState,
            onBack = { section = PerformanceSection.HUB }
        )
        PerformanceSection.CLEAN_CACHE -> CleanCacheScreen(
            strings = strings,
            shizukuState = shizukuState,
            onBack = { section = PerformanceSection.HUB }
        )
        PerformanceSection.DPI -> DpiScreen(
            strings = strings,
            allApps = allApps,
            global = settings.dpiGlobal,
            overrides = settings.dpiOverrides,
            onReadDensity = onReadDensity,
            onGlobalChange = onDpiGlobalChange,
            onOverrideChange = onDpiOverrideChange,
            onBack = { section = PerformanceSection.HUB }
        )
        PerformanceSection.REFRESH_RATE -> RefreshRateScreen(
            strings = strings,
            onReadSupportedRates = onReadSupportedRates,
            onReadCurrentRate = onReadCurrentRate,
            allApps = allApps,
            global = settings.refreshRateGlobal,
            overrides = settings.refreshRateOverrides,
            onGlobalChange = onRefreshRateGlobalChange,
            onOverrideChange = onRefreshRateOverrideChange,
            onBack = { section = PerformanceSection.HUB }
        )
    }
}

@Composable
private fun PerformanceHub(
    strings: Strings,
    shizukuState: ShizukuState,
    onOpen: (PerformanceSection) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var tileTarget by remember { mutableStateOf<TileTarget?>(null) }
    tileTarget?.let { t -> AddTileDialog(strings, t) { tileTarget = null } }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(text = strings.performanceTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = scheme.onSurface)

        if (shizukuState != ShizukuState.AUTHORIZED) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(text = strings.performanceShizukuRequiredNote, style = MaterialTheme.typography.bodyMedium, color = scheme.error)
            }
        }

        Text(text = strings.performanceSystemSection, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = scheme.onSurfaceVariant)

        PerfMenuRow(Icons.Filled.Brush, strings.performanceRendererTitle, strings.performanceHubHwuiDesc, scheme.primary,
            onLongClick = { tileTarget = TileTarget.RENDERER }) { onOpen(PerformanceSection.HWUI) }
        PerfMenuRow(Icons.Filled.SportsEsports, strings.graphicsApiTitle, strings.performanceHubGraphicsApiDesc, scheme.secondary) { onOpen(PerformanceSection.GRAPHICS_API) }
        PerfMenuRow(Icons.Filled.CleaningServices, strings.cleanMemTitle, strings.cleanMemHubDesc, scheme.primary,
            onLongClick = { tileTarget = TileTarget.CLEAN }) { onOpen(PerformanceSection.CLEAN_MEMORY) }
        PerfMenuRow(Icons.Filled.DeleteSweep, strings.cleanCacheTitle, strings.cleanCacheHubDesc, scheme.secondary) { onOpen(PerformanceSection.CLEAN_CACHE) }
        PerfMenuRow(Icons.Filled.Speed, strings.performanceRefreshRateTitle, strings.performanceHubRefreshRateDesc, scheme.tertiary) { onOpen(PerformanceSection.REFRESH_RATE) }
        PerfMenuRow(Icons.Filled.ZoomIn, strings.dpiTitle, strings.dpiHubDesc, scheme.error) { onOpen(PerformanceSection.DPI) }
    }
}

@Composable
private fun PerfMenuRow(icon: ImageVector, title: String, subtitle: String, iconColor: Color, onLongClick: (() -> Unit)? = null, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, onClick = onClick, onLongClick = onLongClick) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(iconColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Icon(imageVector = icon, contentDescription = null, tint = iconColor)
                }
                Column {
                    Text(text = title, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                }
            }
            androidx.compose.material3.Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = scheme.onSurfaceVariant)
        }
    }
}

/** Shared header (back chevron + title) + scrollable body used by every sub-screen. */
@Composable
private fun PerfSubScaffold(title: String, strings: Strings, onBack: () -> Unit, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                androidx.compose.material3.Icon(Icons.Filled.ChevronLeft, contentDescription = strings.backAction, tint = scheme.onSurface)
            }
            Spacer(Modifier.width(4.dp))
            Text(text = title, style = MaterialTheme.typography.headlineSmall, color = scheme.onSurface, fontWeight = FontWeight.Bold)
        }
        content()
    }
}

/** Igual ao PerfSubScaffold, mas a página inteira rola (cabeçalho + lista de apps numa LazyColumn). */
@Composable
private fun PerfLazyScaffold(title: String, strings: Strings, onBack: () -> Unit, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                androidx.compose.material3.Icon(Icons.Filled.ChevronLeft, contentDescription = strings.backAction, tint = scheme.onSurface)
            }
            Spacer(Modifier.width(4.dp))
            Text(text = title, style = MaterialTheme.typography.headlineSmall, color = scheme.onSurface, fontWeight = FontWeight.Bold)
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@Composable
private fun HwuiSettingsScreen(
    strings: Strings,
    renderer: HwuiRenderer,
    onRendererChange: (HwuiRenderer) -> Unit,
    onReset: () -> Unit,
    onRestartSystemUi: () -> Unit,
    onReadRenderer: suspend () -> String,
    emergencyReset: Boolean,
    onEmergencyResetChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var testing by remember { mutableStateOf(false) }
    var testValue by remember { mutableStateOf<String?>(null) }
    // The renderer swap (OpenGL <-> Vulkan) gives no visible feedback on its own, so show a
    // short blocking "applying" dialog after every change/reset.
    var applying by remember { mutableStateOf(false) }
    LaunchedEffect(applying) {
        if (applying) {
            delay(2500)
            applying = false
        }
    }
    if (applying) {
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator()
                    Text(strings.hwuiApplyingTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = scheme.onSurface, textAlign = TextAlign.Center)
                    Text(strings.hwuiApplyingDesc, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
        }
    }
    PerfSubScaffold(title = strings.performanceRendererTitle, strings = strings, onBack = onBack) {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        Text(text = strings.performanceRendererDesc, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        EmergencyResetCard(strings, emergencyReset, onEmergencyResetChange)

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.performanceRendererTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                SegmentedRow(
                    options = listOf(
                        HwuiRenderer.AUTO to strings.performanceRendererAuto,
                        HwuiRenderer.OPEN_GL to strings.performanceRendererOpenGl,
                        HwuiRenderer.VULKAN to strings.performanceRendererVulkan
                    ),
                    selected = renderer,
                    onSelect = { if (it != renderer) { applying = true; onRendererChange(it) } }
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(strings.hwuiTestTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                        Text(strings.hwuiTestDesc, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                    }
                    OutlinedButton(
                        enabled = !testing,
                        onClick = {
                            testing = true
                            scope.launch {
                                testValue = onReadRenderer()
                                testing = false
                            }
                        }
                    ) { Text(strings.hwuiTestButton) }
                }
                Text(
                    "adb shell getprop debug.hwui.renderer",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
                val tv = testValue
                if (tv != null) {
                    val (label, ok) = when {
                        tv.startsWith("ERROR") -> strings.hwuiTestError to false
                        tv.equals("skiavk", ignoreCase = true) -> strings.hwuiTestVulkan to true
                        tv.equals("skiagl", ignoreCase = true) -> strings.hwuiTestOpenGl to true
                        tv.isBlank() -> strings.hwuiTestAuto to true
                        else -> tv to true
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(scheme.surfaceVariant.copy(alpha = 0.5f)).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "debug.hwui.renderer = " + (if (tv.isBlank()) "(vazio)" else tv.take(60)),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface
                        )
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = if (ok) scheme.primary else scheme.error)
                        Text(strings.hwuiTestNote, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                    }
                }
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(strings.hwuiResetTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                    Text(strings.hwuiResetDesc, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = { applying = true; onReset() }) { Text(strings.hwuiResetButton) }
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(strings.hwuiRestartUiTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                    Text(strings.hwuiRestartUiDesc, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = { applying = true; onRestartSystemUi() }) {
                    androidx.compose.material3.Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.hwuiRestartUiButton)
                }
            }
        }
      }
    }
}

@Composable
private fun GraphicsApiScreen(
    strings: Strings,
    allApps: List<AppEntity>,
    overrides: Map<String, GraphicsApiMode>,
    emergencyReset: Boolean,
    onEmergencyResetChange: (Boolean) -> Unit,
    onChange: (String, GraphicsApiMode) -> Unit,
    onBack: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    var applying by remember { mutableStateOf(false) }
    LaunchedEffect(applying) {
        if (applying) {
            delay(2000)
            applying = false
        }
    }
    if (applying) ApplyingDialog(strings.graphicsApplyingTitle, strings.graphicsApplyingDesc)
    val filtered = remember(allApps, query) {
        if (query.isBlank()) allApps else allApps.filter { it.appName.contains(query.trim(), ignoreCase = true) }
    }
    PerfLazyScaffold(title = strings.graphicsApiTitle, strings = strings, onBack = onBack) {
        item { Text(text = strings.graphicsApiDesc, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant) }
        item { EmergencyResetCard(strings, emergencyReset, onEmergencyResetChange) }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.performanceSearchApps) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (filtered.isEmpty()) {
            item { Text(strings.performanceNoApps, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant) }
        } else {
            items(filtered, key = { it.packageName }) { app ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(app.appName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface, maxLines = 1)
                        SegmentedRow(
                            options = listOf(
                                GraphicsApiMode.DEFAULT to strings.graphicsApiDefault,
                                GraphicsApiMode.NATIVE to strings.graphicsApiNative,
                                GraphicsApiMode.ANGLE to strings.graphicsApiAngle,
                                GraphicsApiMode.VULKAN to "Vulkan"
                            ),
                            selected = overrides[app.packageName] ?: GraphicsApiMode.DEFAULT,
                            onSelect = { applying = true; onChange(app.packageName, it) }
                        )
                    }
                }
            }
        }
    }
}

private val COMMON_REFRESH_RATES = listOf(24, 30, 48, 60, 72, 90, 120, 144)

private fun RefreshRange.label(auto: String): String = "${min?.toString() ?: auto}–${max?.toString() ?: auto} Hz"

@Composable
private fun RefreshRateScreen(
    strings: Strings,
    onReadSupportedRates: suspend () -> List<Int>,
    onReadCurrentRate: suspend () -> Int?,
    allApps: List<AppEntity>,
    global: RefreshRange,
    overrides: Map<String, RefreshRange>,
    onGlobalChange: (RefreshRange) -> Unit,
    onOverrideChange: (String, RefreshRange?) -> Unit,
    onBack: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val supported by androidx.compose.runtime.produceState(initialValue = emptyList<Int>()) { value = runCatching { onReadSupportedRates() }.getOrDefault(emptyList()) }
    val rates = remember(supported) { (COMMON_REFRESH_RATES + supported).distinct().sorted() }
    // Taxa real da tela agora (lida do SurfaceFlinger), para você conferir se o ajuste pegou.
    val currentHz by androidx.compose.runtime.produceState<Int?>(initialValue = null) {
        while (true) {
            value = runCatching { onReadCurrentRate() }.getOrNull()
            delay(1500)
        }
    }
    var query by remember { mutableStateOf("") }
    var pickerFor by remember { mutableStateOf<AppEntity?>(null) }
    val filtered = remember(allApps, query) {
        if (query.isBlank()) allApps else allApps.filter { it.appName.contains(query.trim(), ignoreCase = true) }
    }
    PerfLazyScaffold(title = strings.performanceRefreshRateTitle, strings = strings, onBack = onBack) {
        item { Text(text = strings.performanceRefreshRateDesc, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant) }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RangePicker(strings = strings, range = global, rates = rates, onChange = onGlobalChange)
                    currentHz?.let {
                        Text(strings.refreshRateNowLabel.replace("{v}", it.toString()), style = MaterialTheme.typography.labelMedium, color = scheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        if (supported.isNotEmpty()) {
            item { Text(strings.refreshRateSupportedNote.replace("{v}", supported.joinToString(", ") + " Hz"), style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant) }
        }
        item { Text(text = strings.refreshRatePerAppSection, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = scheme.onSurfaceVariant) }
        item { Text(text = strings.refreshRatePerAppDesc, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant) }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.performanceSearchApps) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (filtered.isEmpty()) {
            item { Text(strings.performanceNoApps, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant) }
        } else {
            items(filtered, key = { it.packageName }) { app ->
                val current = overrides[app.packageName]
                GlassCard(modifier = Modifier.fillMaxWidth(), onClick = { pickerFor = app }) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            app.appName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface,
                            maxLines = 1,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Text(
                            text = current?.label(strings.performanceRefreshAuto) ?: "Hz",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (current != null) scheme.primary else scheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    pickerFor?.let { app ->
        val current = overrides[app.packageName] ?: RefreshRange()
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { pickerFor = null },
            title = { Text(app.appName) },
            text = {
                RangePicker(
                    strings = strings,
                    range = current,
                    rates = rates,
                    onChange = { onOverrideChange(app.packageName, if (it.isAuto) null else it) }
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { pickerFor = null }) { Text(strings.appDetailClose) }
            }
        )
    }
}

/** Minimum + maximum Hz selectors - shared by the phone-wide card and the per-app dialog.
 *  Every tap is applied right away. */
@Composable
private fun RangePicker(strings: Strings, range: RefreshRange, rates: List<Int>, onChange: (RefreshRange) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(strings.refreshRateMinLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
        HzChipsRow(strings.performanceRefreshAuto, range.min, rates) { onChange(range.withMin(it)) }
        Text(strings.refreshRateMaxLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
        HzChipsRow(strings.performanceRefreshAuto, range.max, rates) { onChange(range.withMax(it)) }
    }
}

@Composable
private fun HzChipsRow(autoLabel: String, selected: Int?, rates: List<Int>, onSelect: (Int?) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val options: List<Pair<Int?, String>> = listOf<Pair<Int?, String>>(null to autoLabel) + rates.map { it to "$it Hz" }
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) scheme.primaryContainer else scheme.surfaceContainerHigh)
                    .clickable { onSelect(value) }
                    .padding(vertical = 10.dp, horizontal = 14.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun <T> SegmentedRow(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) scheme.primaryContainer else scheme.surfaceContainerHigh)
                    .clickable { onSelect(value) }
                    .padding(vertical = 10.dp, horizontal = 4.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


@Composable
private fun EmergencyResetCard(strings: Strings, checked: Boolean, onChange: (Boolean) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    // 0 = fechado, 1 = aviso com contagem de 5s, 2 = "tem certeza?"
    var step by remember { mutableStateOf(0) }
    var seconds by remember { mutableStateOf(5) }
    LaunchedEffect(step) {
        if (step == 1) {
            seconds = 5
            while (seconds > 0) { delay(1000); seconds -= 1 }
        }
    }
    if (step == 1) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { step = 0 },
            title = { Text(strings.emergencyOffWarnTitle, color = scheme.error) },
            text = { Text(strings.emergencyOffWarnDesc) },
            confirmButton = {
                androidx.compose.material3.TextButton(enabled = seconds == 0, onClick = { step = 2 }) {
                    Text(if (seconds > 0) strings.emergencyOffContinue + " (" + seconds + ")" else strings.emergencyOffContinue)
                }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { step = 0 }) { Text(strings.emergencyOffKeep) } }
        )
    }
    if (step == 2) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { step = 0 },
            title = { Text(strings.emergencyOffSureTitle, color = scheme.error) },
            text = { Text(strings.emergencyOffSureDesc) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { step = 0; onChange(false) }) {
                    Text(strings.emergencyOffConfirm, color = scheme.error)
                }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { step = 0 }) { Text(strings.emergencyOffKeep) } }
        )
    }
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(strings.emergencyResetTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                Text(strings.emergencyResetDesc, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
            androidx.compose.material3.Switch(
                checked = checked,
                onCheckedChange = { on -> if (on) onChange(true) else step = 1 }
            )
        }
    }
}

@Composable
private fun ApplyingDialog(title: String, desc: String) {
    val scheme = MaterialTheme.colorScheme
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CircularProgressIndicator()
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = scheme.onSurface, textAlign = TextAlign.Center)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
    }
}

/** Densidade (dpi): celular todo ou por app, no mesmo estilo da Taxa de Atualização. */
@Composable
private fun DpiScreen(
    strings: Strings,
    allApps: List<AppEntity>,
    global: Int?,
    overrides: Map<String, Int>,
    onReadDensity: suspend () -> Pair<Int, Int>?,
    onGlobalChange: (Int?) -> Unit,
    onOverrideChange: (String, Int?) -> Unit,
    onBack: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    // null até a primeira leitura: os atalhos só aparecem depois, com o valor real (sem números "pulando").
    var density by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var reloadKey by remember { mutableStateOf(0) }
    LaunchedEffect(global, reloadKey) {
        density = runCatching { onReadDensity() }.getOrNull() ?: density
    }
    val physical = density?.first
    val current = density?.second
    val presets = remember(physical) {
        if (physical == null) emptyList()
        else listOf(0.70f, 0.80f, 0.90f, 1.00f, 1.10f, 1.25f, 1.40f).map { Math.round(physical * it / 4f) * 4 }.distinct().filter { it != physical }
    }

    var query by remember { mutableStateOf("") }
    var pickerFor by remember { mutableStateOf<AppEntity?>(null) }
    var customGlobal by remember { mutableStateOf("") }
    // Confirmação com contagem regressiva: se a tela ficar ilegível, volta sozinho ao valor anterior.
    var pendingRevert by remember { mutableStateOf<Int?>(null) }   // dpi anterior (0 = padrão)
    var secondsLeft by remember { mutableStateOf(10) }
    LaunchedEffect(pendingRevert) {
        if (pendingRevert != null) {
            secondsLeft = 10
            while (secondsLeft > 0) { delay(1000); secondsLeft -= 1 }
            val prev = pendingRevert
            pendingRevert = null
            onGlobalChange(if (prev == null || prev == 0) null else prev)
        }
    }
    fun applyGlobal(value: Int?) {
        pendingRevert = if (value == null) null else (global ?: 0)
        onGlobalChange(value)
    }

    val filtered = remember(allApps, query) {
        if (query.isBlank()) allApps else allApps.filter { it.appName.contains(query.trim(), ignoreCase = true) }
    }
    PerfLazyScaffold(title = strings.dpiTitle, strings = strings, onBack = onBack) {
        item { Text(text = strings.dpiDesc, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant) }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.dpiGlobalSection, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                    if (physical == null || current == null) {
                        Text(strings.dpiReading, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                    } else {
                        Text(
                            strings.dpiCurrent.replace("{v}", current.toString()).replace("{d}", physical.toString()),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                        DpiChipsRow(strings.dpiDefaultChip, if (current != physical) current else null, presets) { applyGlobal(it) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = customGlobal,
                            onValueChange = { customGlobal = it.filter { c -> c.isDigit() }.take(4) },
                            placeholder = { Text(strings.dpiCustomLabel) },
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            enabled = (customGlobal.toIntOrNull() ?: 0) in 120..900,
                            onClick = { applyGlobal(customGlobal.toInt()); customGlobal = "" }
                        ) { Text(strings.dpiApply) }
                    }
                }
            }
        }
        item { Text(text = strings.dpiPerAppSection, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = scheme.onSurfaceVariant) }
        item { Text(text = strings.dpiPerAppDesc, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant) }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.performanceSearchApps) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (filtered.isEmpty()) {
            item { Text(strings.performanceNoApps, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant) }
        } else {
            items(filtered, key = { it.packageName }) { app ->
                val value = overrides[app.packageName]
                GlassCard(modifier = Modifier.fillMaxWidth(), onClick = { pickerFor = app }) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            app.appName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface,
                            maxLines = 1,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Text(
                            text = if (value != null) "$value dpi" else "dpi",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (value != null) scheme.primary else scheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    pickerFor?.let { app ->
        var custom by remember(app.packageName) { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { pickerFor = null },
            title = { Text(app.appName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DpiChipsRow(strings.dpiDefaultChip, overrides[app.packageName], presets) { onOverrideChange(app.packageName, it) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = custom,
                            onValueChange = { custom = it.filter { c -> c.isDigit() }.take(4) },
                            placeholder = { Text(strings.dpiCustomLabel) },
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            enabled = (custom.toIntOrNull() ?: 0) in 120..900,
                            onClick = { onOverrideChange(app.packageName, custom.toInt()); custom = "" }
                        ) { Text(strings.dpiApply) }
                    }
                    Text(strings.dpiWarn, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { pickerFor = null }) { Text(strings.appDetailClose) }
            }
        )
    }

    if (pendingRevert != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = {},
            title = { Text(strings.dpiConfirmTitle) },
            text = { Text(strings.dpiConfirmDesc.replace("{s}", secondsLeft.toString())) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { pendingRevert = null; reloadKey++ }) { Text(strings.dpiKeep) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = {
                    val prev = pendingRevert
                    pendingRevert = null
                    onGlobalChange(if (prev == null || prev == 0) null else prev)
                }) { Text(strings.dpiRevert) }
            }
        )
    }
}

@Composable
private fun DpiChipsRow(defaultLabel: String, selected: Int?, values: List<Int>, onSelect: (Int?) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val options: List<Pair<Int?, String>> = listOf<Pair<Int?, String>>(null to defaultLabel) + values.map { it to "$it" }
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) scheme.primaryContainer else scheme.surfaceContainerHigh)
                    .clickable { onSelect(value) }
                    .padding(vertical = 10.dp, horizontal = 14.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
                )
            }
        }
    }
}


private enum class TileTarget(val tileClass: Class<*>) {
    RENDERER(com.otimizadordroid.tile.RendererTileService::class.java),
    CLEAN(com.otimizadordroid.tile.CleanMemoryTileService::class.java)
}

/** Aparece ao segurar o menu: oferece colocar o atalho no painel de configurações rápidas. */
@Composable
private fun AddTileDialog(strings: Strings, target: TileTarget, onDismiss: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val name = if (target == TileTarget.RENDERER) strings.performanceRendererTitle else strings.cleanMemTitle
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.tileAddTitle) },
        text = {
            Text(
                if (android.os.Build.VERSION.SDK_INT >= 33) strings.tileAddDesc.replace("{name}", name)
                else strings.tileAddManual.replace("{name}", name)
            )
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = {
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    val sbm = context.getSystemService(android.app.StatusBarManager::class.java)
                    val icon = android.graphics.drawable.Icon.createWithResource(
                        context,
                        if (target == TileTarget.RENDERER) com.otimizadordroid.R.drawable.ic_tile_render else com.otimizadordroid.R.drawable.ic_tile_clean
                    )
                    runCatching {
                        sbm.requestAddTileService(
                            android.content.ComponentName(context, target.tileClass),
                            name, icon, context.mainExecutor
                        ) { }
                    }
                }
                onDismiss()
            }) { Text(if (android.os.Build.VERSION.SDK_INT >= 33) strings.tileAddAction else strings.tileCancel) }
        },
        dismissButton = {
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                androidx.compose.material3.TextButton(onClick = onDismiss) { Text(strings.tileCancel) }
            }
        }
    )
}
