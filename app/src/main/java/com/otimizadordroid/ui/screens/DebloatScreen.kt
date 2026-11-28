package com.otimizadordroid.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.otimizadordroid.data.db.DebloatRemovedEntity
import com.otimizadordroid.data.debloat.DebloatAppInfo
import com.otimizadordroid.data.debloat.DebloatCategory
import com.otimizadordroid.data.debloat.DebloatResult
import com.otimizadordroid.shizuku.ShizukuState
import com.otimizadordroid.ui.components.GlassCard
import com.otimizadordroid.ui.i18n.Strings
import com.otimizadordroid.ui.theme.FluxColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val AndroidGreen = Color(0xFF3DDC84)

/** Maps each risk tier to its fixed color (see FluxColors) and localized label/description. */
private fun categoryColor(category: DebloatCategory): Color = when (category) {
    DebloatCategory.RECOMMENDED -> FluxColors.CategoryRecommended
    DebloatCategory.ADVANCED -> FluxColors.CategoryAdvanced
    DebloatCategory.EXPERT -> FluxColors.CategoryExpert
    DebloatCategory.RISKY -> FluxColors.CategoryRisky
    DebloatCategory.UNKNOWN -> FluxColors.CategoryUnknown
}

private fun categoryLabel(category: DebloatCategory, strings: Strings): String = when (category) {
    DebloatCategory.RECOMMENDED -> strings.debloatCategoryRecommended
    DebloatCategory.ADVANCED -> strings.debloatCategoryAdvanced
    DebloatCategory.EXPERT -> strings.debloatCategoryExpert
    DebloatCategory.RISKY -> strings.debloatCategoryRisky
    DebloatCategory.UNKNOWN -> strings.debloatCategoryUnknown
}

private fun categoryDesc(category: DebloatCategory, strings: Strings): String = when (category) {
    DebloatCategory.RECOMMENDED -> strings.debloatCategoryDescRecommended
    DebloatCategory.ADVANCED -> strings.debloatCategoryDescAdvanced
    DebloatCategory.EXPERT -> strings.debloatCategoryDescExpert
    DebloatCategory.RISKY -> strings.debloatCategoryDescRisky
    DebloatCategory.UNKNOWN -> strings.debloatCategoryDescUnknown
}

private fun categoryColorName(category: DebloatCategory, strings: Strings): String = when (category) {
    DebloatCategory.RECOMMENDED -> strings.debloatColorGreen
    DebloatCategory.ADVANCED -> strings.debloatColorBlue
    DebloatCategory.EXPERT -> strings.debloatColorOrange
    DebloatCategory.RISKY -> strings.debloatColorRed
    DebloatCategory.UNKNOWN -> strings.debloatColorGray
}

/**
 * "Desinstalar Apps do Sistema" - chip-style filters (etiquetas / apps do sistema / alterados)
 * plus multi-select with checkboxes, in the style of Canta: every row carries its tag
 * color and, for system apps, the Android logo. An info button explains every color. Like Canta, every app can be removed through Shizuku (no root); essential
 * ones (see DebloatCatalog.isProtected) are tagged Arriscado and always ask for an extra
 * confirmation. Previously these were never removable regardless of
 * risk tier or whether "Arriscado" has been unlocked.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DebloatScreen(
    strings: Strings,
    shizukuState: ShizukuState,
    apps: List<DebloatAppInfo>,
    removed: List<DebloatRemovedEntity>,
    riskyUnlocked: Boolean,
    onRemove: (DebloatAppInfo) -> Unit,
    onRemoveMany: (List<DebloatAppInfo>) -> Unit,
    onRestore: (DebloatRemovedEntity) -> Unit,
    onUnlockRisky: () -> Unit,
    result: DebloatResult?,
    onDismissResult: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    var tagFilter by remember { mutableStateOf<DebloatCategory?>(null) }
    // Desmarcado por padrão: só apps instalados pelo usuário. Ligar libera os apps do sistema (com alerta).
    var showSystem by remember { mutableStateOf(false) }
    var showSystemWarning by remember { mutableStateOf(false) }
    var showChanged by remember { mutableStateOf(false) }
    var pendingSelectAll by remember { mutableStateOf<List<DebloatAppInfo>?>(null) }
    var infoDialogOpen by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }

    var pendingSelect by remember { mutableStateOf<DebloatAppInfo?>(null) }
    var pendingRemoval by remember { mutableStateOf<DebloatAppInfo?>(null) }
    var pendingBulkRemoval by remember { mutableStateOf<List<DebloatAppInfo>?>(null) }
    var pendingRestore by remember { mutableStateOf<DebloatRemovedEntity?>(null) }
    var showRiskyWarning by remember { mutableStateOf<(() -> Unit)?>(null) }
    var riskyCheckboxChecked by remember { mutableStateOf(false) }

    val filtered = remember(apps, query, tagFilter, showSystem) {
        apps.filter { app ->
            (query.isBlank() || app.appName.contains(query.trim(), ignoreCase = true)) &&
                (tagFilter == null || app.category == tagFilter) &&
                (showSystem || !app.isSystem)
        }.sortedBy { it.appName.lowercase() }
    }
    val selectedApps = remember(selected, apps) { apps.filter { it.packageName in selected } }

    fun requestRemoval(targets: List<DebloatAppInfo>) {
        val needsWarning = targets.any { (it.category == DebloatCategory.RISKY && !riskyUnlocked) || it.isProtected }
        if (needsWarning) {
            riskyCheckboxChecked = false
            showRiskyWarning = {
                onUnlockRisky()
                if (targets.size == 1) pendingRemoval = targets.first() else pendingBulkRemoval = targets
            }
        } else {
            if (targets.size == 1) pendingRemoval = targets.first() else pendingBulkRemoval = targets
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = strings.debloatTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                PulsingInfoButton(contentDescription = strings.debloatTagsInfoTitle) { infoDialogOpen = true }
            }
        }

        if (shizukuState != ShizukuState.AUTHORIZED) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.performanceShizukuRequiredNote, style = MaterialTheme.typography.bodyMedium, color = scheme.error)
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.debloatSearchApps) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Every tag is visible right away (no scrolling, no hidden menu): tap one to filter.
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.debloatFilterTags, style = MaterialTheme.typography.labelLarge, color = scheme.onSurfaceVariant)
                // Grade alinhada: duas colunas de larguras iguais, uma etiqueta ao lado da outra.
                val chipLabel = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                val tagChips = buildList<@Composable (Modifier) -> Unit> {
                    add { m ->
                        FilterChip(
                            modifier = m,
                            selected = tagFilter == null,
                            onClick = { tagFilter = null },
                            label = { Text(strings.debloatFilterAll, style = chipLabel, maxLines = 1, softWrap = false) }
                        )
                    }
                    DebloatCategory.values().forEach { cat ->
                        add { m ->
                            val c = categoryColor(cat)
                            FilterChip(
                                modifier = m,
                                selected = tagFilter == cat,
                                onClick = { tagFilter = if (tagFilter == cat) null else cat },
                                label = { Text(categoryLabel(cat, strings), style = chipLabel, maxLines = 1, softWrap = false) },
                                leadingIcon = { Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(c)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = c.copy(alpha = 0.28f),
                                    selectedLabelColor = c
                                )
                            )
                        }
                    }
                    add { m ->
                        FilterChip(
                            modifier = m,
                            selected = showSystem,
                            onClick = { if (showSystem) showSystem = false else showSystemWarning = true },
                            label = { Text(strings.debloatFilterSystemApps, style = chipLabel, maxLines = 1, softWrap = false) },
                            leadingIcon = { Icon(Icons.Filled.Android, contentDescription = null, tint = AndroidGreen, modifier = Modifier.size(16.dp)) }
                        )
                    }
                    add { m ->
                        FilterChip(
                            modifier = m,
                            selected = showChanged,
                            onClick = { showChanged = !showChanged },
                            label = { Text(strings.debloatFilterChanged, style = chipLabel, maxLines = 1, softWrap = false) }
                        )
                    }
                }
                tagChips.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { chip -> chip(Modifier.weight(1f)) }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // With a tag active, offer to tick every removable app of that tag at once.
        val selectableNow = filtered.filter { it.packageName !in selected }
        if (!showChanged && tagFilter != null && selectableNow.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = categoryLabel(tagFilter!!, strings) + " (" + selectableNow.size + ")",
                            style = MaterialTheme.typography.bodyMedium,
                            color = categoryColor(tagFilter!!),
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = { pendingSelectAll = selectableNow }) { Text(strings.debloatSelectAll) }
                    }
                }
            }
        }

        // Bulk action bar - only shown once at least one checkbox is ticked.
        if (selected.isNotEmpty() && !showChanged) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.debloatSelectedCount(selected.size), style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface)
                        TextButton(onClick = { requestRemoval(selectedApps) }) {
                            Text(strings.debloatBulkRemoveButton, color = FluxColors.CategoryRisky)
                        }
                    }
                }
            }
        }

        if (showChanged) {
            // "Alterados": everything removed from here, each with its Restaurar button.
            item {
                Text(strings.debloatChangedInfo, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
            val shownRemoved = removed.filter { query.isBlank() || it.appName.contains(query.trim(), ignoreCase = true) }
            if (shownRemoved.isEmpty()) {
                item { Text(strings.debloatRemovedEmpty, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant) }
            } else {
                items(shownRemoved, key = { "removed-" + it.packageName }) { entity ->
                    val cat = runCatching { DebloatCategory.valueOf(entity.category) }.getOrDefault(DebloatCategory.UNKNOWN)
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Android, contentDescription = strings.debloatSystemAppLabel, tint = AndroidGreen, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(entity.appName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface, maxLines = 1)
                                }
                                Text(entity.packageName, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant, maxLines = 1)
                                Spacer(Modifier.height(4.dp))
                                CategoryChip(category = cat, strings = strings)
                            }
                            TextButton(onClick = { pendingRestore = entity }) {
                                Text(strings.debloatRestoreButton, color = scheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        } else {
            if (filtered.isEmpty()) {
                item {
                    Text(
                        if (!showSystem) strings.debloatSystemEmptyHint else strings.performanceNoApps,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                }
            } else {
                items(filtered, key = { "app-" + it.packageName }) { app ->
                    DebloatAppRow(
                        app = app,
                        strings = strings,
                        isSelected = app.packageName in selected,
                        onToggleSelect = {
                            if (app.packageName in selected) selected = selected - app.packageName
                            else pendingSelect = app
                        },
                        onRemoveClick = { requestRemoval(listOf(app)) }
                    )
                }
            }
        }
    }

    // Alert shown every time an app is ticked, so the person knows exactly what is about
    // to happen before it's even queued for removal.
    pendingSelect?.let { app ->
        val color = categoryColor(app.category)
        AlertDialog(
            onDismissRequest = { pendingSelect = null },
            title = { Text(strings.debloatSelectWarnTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.debloatSelectWarnBody(app.appName), style = MaterialTheme.typography.bodyMedium)
                    CategoryChip(category = app.category, strings = strings)
                    Text(categoryDesc(app.category, strings), style = MaterialTheme.typography.bodySmall, color = color)
                }
            },
            confirmButton = {
                TextButton(onClick = { selected = selected + app.packageName; pendingSelect = null }) {
                    Text(strings.debloatSelectWarnConfirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingSelect = null }) { Text(strings.debloatCancelButton) }
            }
        )
    }

    pendingSelectAll?.let { targets ->
        AlertDialog(
            onDismissRequest = { pendingSelectAll = null },
            title = { Text(strings.debloatSelectWarnTitle) },
            text = { Text(strings.debloatSelectAllWarnBody(targets.size)) },
            confirmButton = {
                TextButton(onClick = { selected = selected + targets.map { it.packageName }; pendingSelectAll = null }) {
                    Text(strings.debloatSelectWarnConfirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingSelectAll = null }) { Text(strings.debloatCancelButton) }
            }
        )
    }

    // What really happened after a removal - success count plus the raw answer for any failure.
    result?.let { r ->
        AlertDialog(
            onDismissRequest = onDismissResult,
            title = { Text(strings.debloatResultTitle) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (r.removed > 0) Text(strings.debloatResultRemoved(r.removed), style = MaterialTheme.typography.bodyMedium)
                    if (r.failed.isNotEmpty()) {
                        Text(strings.debloatResultFailedHeader, style = MaterialTheme.typography.bodyMedium, color = FluxColors.CategoryRisky)
                        r.failed.forEach { (name, out) ->
                            Text(name + ": " + out, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = onDismissResult) { Text(strings.appDetailClose) } }
        )
    }

    // (i) legend: what every color / icon on this screen means.
    if (infoDialogOpen) {
        AlertDialog(
            onDismissRequest = { infoDialogOpen = false },
            title = { Text(strings.debloatTagsInfoTitle) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(strings.debloatTagsInfoIntro, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                    DebloatCategory.values().forEach { cat ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            CategoryChip(category = cat, strings = strings)
                            Text(categoryColorName(cat, strings) + ": " + categoryDesc(cat, strings), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Android, contentDescription = null, tint = AndroidGreen, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.debloatLegendSystem, style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = FluxColors.CategoryRisky, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.debloatEssentialNote, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { infoDialogOpen = false }) { Text(strings.appDetailClose) }
            }
        )
    }

    pendingRemoval?.let { app ->
        AlertDialog(
            onDismissRequest = { pendingRemoval = null },
            title = { Text(strings.debloatConfirmRemoveTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.debloatConfirmRemoveMessage(app.appName))
                    if (!app.isSystem) Text(strings.debloatUserAppRemoveNote, style = MaterialTheme.typography.bodySmall, color = FluxColors.CategoryRisky)
                }
            },
            confirmButton = {
                TextButton(onClick = { onRemove(app); selected = selected - app.packageName; pendingRemoval = null }) { Text(strings.debloatConfirmButton) }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemoval = null }) { Text(strings.debloatCancelButton) }
            }
        )
    }

    pendingBulkRemoval?.let { targets ->
        AlertDialog(
            onDismissRequest = { pendingBulkRemoval = null },
            title = { Text(strings.debloatConfirmRemoveTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.debloatSelectedCount(targets.size))
                    if (targets.any { !it.isSystem }) Text(strings.debloatUserAppRemoveNote, style = MaterialTheme.typography.bodySmall, color = FluxColors.CategoryRisky)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onRemoveMany(targets)
                    selected = emptySet()
                    pendingBulkRemoval = null
                }) { Text(strings.debloatConfirmButton) }
            },
            dismissButton = {
                TextButton(onClick = { pendingBulkRemoval = null }) { Text(strings.debloatCancelButton) }
            }
        )
    }

    pendingRestore?.let { entity ->
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text(strings.debloatRestoreButton) },
            text = { Text(strings.debloatConfirmRestoreMessage(entity.appName)) },
            confirmButton = {
                TextButton(onClick = { onRestore(entity); pendingRestore = null }) { Text(strings.debloatConfirmButton) }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestore = null }) { Text(strings.debloatCancelButton) }
            }
        )
    }

    // First-time gate for the Arriscado tier - the "cache"/lock the user asked for so
    // a stray tap can't remove something that can break the phone. Checking the box
    // and confirming both unlocks future risky removals AND proceeds straight to the
    // normal remove-confirmation dialog for whatever was requested (single or bulk).
    if (showSystemWarning) {
        AlertDialog(
            onDismissRequest = { showSystemWarning = false },
            icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = FluxColors.CategoryRisky) },
            title = { Text(strings.debloatSystemWarnTitle, color = FluxColors.CategoryRisky) },
            text = { Text(strings.debloatSystemWarnBody) },
            confirmButton = {
                TextButton(onClick = { showSystem = true; showSystemWarning = false }) {
                    Text(strings.debloatSystemWarnConfirm, color = FluxColors.CategoryRisky)
                }
            },
            dismissButton = { TextButton(onClick = { showSystemWarning = false }) { Text(strings.debloatSystemWarnCancel) } }
        )
    }

    showRiskyWarning?.let { proceed ->
        AlertDialog(
            onDismissRequest = { showRiskyWarning = null },
            title = { Text(strings.debloatRiskyWarningTitle, color = FluxColors.CategoryRisky) },
            text = {
                Column {
                    Text(strings.debloatRiskyWarningBody, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Row {
                        Checkbox(checked = riskyCheckboxChecked, onCheckedChange = { riskyCheckboxChecked = it })
                        Text(
                            strings.debloatRiskyWarningCheckbox,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = riskyCheckboxChecked,
                    onClick = {
                        proceed()
                        showRiskyWarning = null
                    }
                ) { Text(strings.debloatConfirmButton) }
            },
            dismissButton = {
                TextButton(onClick = { showRiskyWarning = null }) { Text(strings.debloatCancelButton) }
            }
        )
    }
}

@Composable
private fun DebloatAppRow(
    app: DebloatAppInfo,
    strings: Strings,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onRemoveClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val color = categoryColor(app.category)
    // Only system, non-protected apps can be removed from here.
    // Every app is removable through Shizuku (like Canta) - essential ones just get an extra warning.
    val removable = true
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(color.copy(alpha = 0.07f))
                // Tag color strip on the left edge - quick visual cue for the risk level.
                .drawBehind { drawRect(color, size = Size(4.dp.toPx(), size.height)) }
                .padding(start = 8.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (removable) {
                Checkbox(checked = isSelected, onCheckedChange = { onToggleSelect() })
            } else {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = strings.debloatProtectedLabel,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp).size(20.dp)
                )
            }
            AppIcon(packageName = app.packageName, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    if (app.isSystem) {
                        Icon(
                            Icons.Filled.Android,
                            contentDescription = strings.debloatSystemAppLabel,
                            tint = AndroidGreen,
                            modifier = Modifier.padding(top = 2.dp).size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        app.appName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (removable) {
                        IconButton(onClick = onRemoveClick, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Delete, contentDescription = strings.debloatRemoveButton, tint = FluxColors.CategoryRisky, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Text(
                    app.packageName,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Default),
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                CategoryChip(category = app.category, strings = strings)
                val note = when {
                    !app.isSystem -> strings.debloatUserAppLabel
                    app.isProtected -> strings.debloatEssentialLabel
                    else -> null
                }
                if (note != null) {
                    Text(
                        note,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Default),
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** The (i) button: pulses in an alert color so people always notice the tag legend. */
@Composable
private fun PulsingInfoButton(contentDescription: String, onClick: () -> Unit) {
    val alertColor = Color(0xFFFFB300)
    val transition = rememberInfiniteTransition(label = "infoPulse")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "infoScale"
    )
    val glow by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "infoGlow"
    )
    IconButton(onClick = onClick) {
        Box(
            modifier = Modifier
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .size(34.dp)
                .clip(RoundedCornerShape(50))
                .background(alertColor.copy(alpha = glow)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Info, contentDescription = contentDescription, tint = alertColor, modifier = Modifier.size(24.dp))
        }
    }
}

/** Real launcher icon of the installed app, loaded off the main thread. */
@Composable
private fun AppIcon(packageName: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val icon by produceState<ImageBitmap?>(initialValue = null, key1 = packageName) {
        value = withContext(Dispatchers.IO) {
            runCatching { context.packageManager.getApplicationIcon(packageName).toBitmap(96, 96).asImageBitmap() }.getOrNull()
        }
    }
    val loaded = icon
    if (loaded != null) {
        Image(bitmap = loaded, contentDescription = null, modifier = modifier)
    } else {
        Box(modifier = modifier.clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Android, contentDescription = null, tint = AndroidGreen, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun CategoryChip(category: DebloatCategory, strings: Strings) {
    val color = categoryColor(category)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.18f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = categoryLabel(category, strings).uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Default, fontSize = 10.sp),
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
