package com.otimizadordroid.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otimizadordroid.data.db.AppEntity
import com.otimizadordroid.data.db.AppGroupEntity
import com.otimizadordroid.data.db.GroupMembershipEntity
import com.otimizadordroid.data.db.ScheduleHistoryEntity
import com.otimizadordroid.data.repository.CompileMode
import com.otimizadordroid.ui.components.GlassCard
import com.otimizadordroid.ui.i18n.LocalStrings
import com.otimizadordroid.ui.i18n.Strings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val DAY_LABELS = listOf("D", "S", "T", "Q", "Q", "S", "S") // Sun..Sat, single-letter chips

@Composable
fun ScheduleScreen(
    allApps: List<AppEntity>,
    groups: List<AppGroupEntity>,
    memberships: List<GroupMembershipEntity>,
    history: List<ScheduleHistoryEntity>,
    onCreateGroupWithApps: (String, Set<String>) -> Unit,
    onDeleteGroup: (Long) -> Unit,
    onAddToGroup: (Long, Set<String>) -> Unit,
    onRemoveFromGroup: (Long, String) -> Unit,
    onSetSchedule: (groupId: Long, hour: Int, minute: Int, second: Int, daysMask: Int, mode: String, enabled: Boolean, requireChargingOrMinBattery: Boolean, minBatteryPercent: Int) -> Unit,
    onSetScheduleEnabled: (Long, Boolean) -> Unit,
    onClearHistory: () -> Unit,
    hasExactAlarmPermission: Boolean,
    onRequestExactAlarmPermission: () -> Unit
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme

    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var editingGroup by remember { mutableStateOf<AppGroupEntity?>(null) }
    var schedulingGroup by remember { mutableStateOf<AppGroupEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column {
            Text(text = strings.scheduleTitle, style = MaterialTheme.typography.headlineLarge, color = scheme.onSurface, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(text = strings.scheduleSubtitle, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        }

        if (!hasExactAlarmPermission) {
            ExactAlarmPermissionWarning(strings = strings, onRequestPermission = onRequestExactAlarmPermission)
        }

        WirelessDebuggingWarning(strings = strings)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = strings.scheduleGroupsSection, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
                PillActionButton(text = strings.scheduleCreateGroupButton, icon = Icons.Filled.Add, color = Color(0xFF4A90E2), onClick = { showCreateGroupDialog = true })
            }
            if (groups.isEmpty()) {
                Text(text = strings.scheduleGroupsEmpty, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            } else {
                groups.forEach { group ->
                    val count = memberships.count { it.groupId == group.id }
                    GroupRow(
                        group = group,
                        countLabel = strings.scheduleAppsCount(count),
                        strings = strings,
                        onClick = { editingGroup = group },
                        onDelete = { onDeleteGroup(group.id) },
                        onClockClick = { schedulingGroup = group }
                    )
                }
            }
        }

        // Quick-glance log of scheduled runs - what compiled fine and what errored,
        // without needing to dig through the full debug log for it.
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = strings.scheduleHistorySection, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
                if (history.isNotEmpty()) {
                    PillActionButton(text = strings.scheduleClearHistoryButton, icon = Icons.Filled.Delete, color = Color(0xFFE74C3C), onClick = onClearHistory)
                }
            }
            if (history.isEmpty()) {
                Text(text = strings.scheduleHistoryEmpty, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            } else {
                history.forEach { entry -> HistoryRow(entry = entry, strings = strings) }
            }
        }
    }

    if (showCreateGroupDialog) {
        CreateGroupWithAppsDialog(
            allApps = allApps,
            strings = strings,
            onConfirm = { name, packages -> onCreateGroupWithApps(name, packages); showCreateGroupDialog = false },
            onDismiss = { showCreateGroupDialog = false }
        )
    }

    editingGroup?.let { group ->
        GroupMembersDialog(
            group = group,
            allApps = allApps,
            memberPackages = memberships.filter { it.groupId == group.id }.map { it.packageName }.toSet(),
            strings = strings,
            onAdd = { pkgs -> onAddToGroup(group.id, pkgs) },
            onRemove = { pkg -> onRemoveFromGroup(group.id, pkg) },
            onDismiss = { editingGroup = null }
        )
    }

    schedulingGroup?.let { group ->
        var pickedMode by remember(group.id) { mutableStateOf<CompileMode?>(null) }

        if (pickedMode == null) {
            // Mode is picked first, as its own dedicated step, before the rest of the
            // schedule (time/days/etc.) - deliberately separate from the main dialog.
            ChooseModeDialog(
                currentMode = if (group.scheduleHour != null) CompileMode.entries.first { it.flag == group.mode } else null,
                strings = strings,
                onPick = { mode -> pickedMode = mode },
                onDismiss = { schedulingGroup = null }
            )
        } else {
            SetScheduleDialog(
                group = group,
                initialMode = pickedMode!!,
                strings = strings,
                onConfirm = { hour, minute, second, mask, mode, enabled, reqBattery, minBattery ->
                    onSetSchedule(group.id, hour, minute, second, mask, mode, enabled, reqBattery, minBattery)
                    schedulingGroup = null
                },
                onDismiss = { schedulingGroup = null }
            )
        }
    }
}

/** First step of setting a group's schedule: pick fast vs complete optimization
 *  before anything else - a dedicated choice rather than just another row buried in
 *  the main schedule dialog. If the group already has a schedule, [currentMode]
 *  highlights its current choice, so it's clear this reopens to let the user switch
 *  it rather than starting from scratch every time. */
@Composable
private fun ChooseModeDialog(currentMode: CompileMode?, strings: Strings, onPick: (CompileMode) -> Unit, onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surfaceContainerHigh,
        titleContentColor = scheme.onSurface,
        title = { Text(strings.scheduleModeLabel, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ModeChoiceRow(
                    icon = Icons.Filled.Bolt,
                    title = strings.modeSpeedNormalTitle,
                    description = strings.modeSpeedNormalDesc,
                    color = Color(0xFFFF9800),
                    selected = currentMode == CompileMode.SPEED_PROFILE,
                    onClick = { onPick(CompileMode.SPEED_PROFILE) }
                )
                ModeChoiceRow(
                    icon = Icons.Filled.RocketLaunch,
                    title = strings.modeSpeedCompleteTitle,
                    description = strings.modeSpeedCompleteDesc,
                    color = Color(0xFFB57EDC),
                    selected = currentMode == CompileMode.SPEED,
                    onClick = { onPick(CompileMode.SPEED) }
                )
                ModeChoiceRow(
                    icon = Icons.Filled.Whatshot,
                    title = strings.modeExtremeTitle,
                    description = strings.modeExtremeDesc,
                    color = Color(0xFFE74C3C),
                    selected = currentMode == CompileMode.EVERYTHING,
                    onClick = { onPick(CompileMode.EVERYTHING) }
                )
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancelSelection, color = scheme.onSurfaceVariant) } }
    )
}

@Composable
private fun ModeChoiceRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String, color: Color, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = if (selected) 0.28f else 0.15f))
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(text = description, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
        }
        if (selected) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = color)
        }
    }
}

/** Icon + color for a compile mode, shared by the group badge, the schedule
 *  confirmation text, and the history log - one place to keep all three visually
 *  consistent instead of three separate if/else chains drifting apart over time. */
private fun modeVisual(mode: CompileMode): Pair<androidx.compose.ui.graphics.vector.ImageVector, Color> = when (mode) {
    CompileMode.SPEED_PROFILE -> Icons.Filled.Bolt to Color(0xFFFF9800)
    CompileMode.SPEED -> Icons.Filled.RocketLaunch to Color(0xFFB57EDC)
    CompileMode.EVERYTHING -> Icons.Filled.Whatshot to Color(0xFFE74C3C)
}

private fun modeLabelFor(mode: CompileMode, strings: Strings): String = when (mode) {
    CompileMode.SPEED_PROFILE -> strings.modeSpeedNormalTitle
    CompileMode.SPEED -> strings.modeSpeedCompleteTitle
    CompileMode.EVERYTHING -> strings.modeExtremeTitle
}

/**
 * Visible, non-dismissible warning at the top of the Agendar tab explaining that
 * schedules can run late (not "never" - see ScheduleCheckWorker's automatic retry
 * every ~15 minutes) if Shizuku is activated via wireless debugging, since that
 * connection can drop when the phone sleeps deeply. Root-based or USB-tethered Shizuku
 * don't have this issue. This is a real Shizuku/Android limitation outside the app's
 * control, not a bug - the warning exists so anyone downloading this app (which may
 * be published for others to use, each with a different Shizuku setup) understands
 * the tradeoff upfront instead of being surprised by it.
 */
@Composable
private fun ExactAlarmPermissionWarning(strings: Strings, onRequestPermission: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val warningColor = Color(0xFFE74C3C)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(warningColor.copy(alpha = 0.15f))
            .padding(14.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Alarm, contentDescription = null, tint = warningColor, modifier = Modifier.size(20.dp))
            Text(text = strings.scheduleExactAlarmWarningTitle, style = MaterialTheme.typography.titleMedium, color = warningColor, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        Text(text = strings.scheduleExactAlarmWarningDesc, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Text(
            text = strings.scheduleExactAlarmWarningButton,
            style = MaterialTheme.typography.labelLarge,
            color = warningColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(warningColor.copy(alpha = 0.2f))
                .clickable(onClick = onRequestPermission)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun WirelessDebuggingWarning(strings: Strings) {
    val scheme = MaterialTheme.colorScheme
    val warningColor = Color(0xFFFF9800)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(warningColor.copy(alpha = 0.15f))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = warningColor, modifier = Modifier.size(20.dp))
        Column {
            Text(text = strings.scheduleWarningTitle, style = MaterialTheme.typography.titleMedium, color = warningColor, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(text = strings.scheduleWarningDesc, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PillActionButton(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit, enabled: Boolean = true) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = if (enabled) 0.22f else 0.08f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = text, tint = if (enabled) color else color.copy(alpha = 0.4f))
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = if (enabled) color else color.copy(alpha = 0.4f))
    }
}

/** Formats a group's attached schedule (if any) as a short reminder line, e.g.
 *  "Todo dia às 03:30" - this replaces what used to be a whole separate "Horários"
 *  list; now the reminder just lives right under the group it belongs to. */
private fun scheduleReminder(group: AppGroupEntity, strings: Strings): String? {
    val hour = group.scheduleHour ?: return null
    val minute = group.scheduleMinute ?: return null
    val timeLabel = if (group.scheduleSecond > 0) {
        "%02d:%02d:%02d".format(hour, minute, group.scheduleSecond)
    } else {
        "%02d:%02d".format(hour, minute)
    }
    val daysLabel = if (group.daysOfWeekMask == 0) {
        strings.scheduleEveryDay
    } else {
        (0..6).filter { (group.daysOfWeekMask shr it) and 1 == 1 }.joinToString(" ") { DAY_LABELS[it] }
    }
    return "$daysLabel · $timeLabel"
}

@Composable
private fun HistoryRow(entry: ScheduleHistoryEntity, strings: Strings) {
    val scheme = MaterialTheme.colorScheme
    val hasErrors = entry.errorCount > 0
    val statusColor = if (hasErrors) Color(0xFFE74C3C) else Color(0xFF2ECC71)
    val statusIcon = if (hasErrors) Icons.Filled.Error else Icons.Filled.CheckCircle
    val (modeIcon, modeColor) = modeVisual(CompileMode.entries.first { it.flag == entry.mode })
    val dateLabel = remember(entry.timestamp) {
        SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(entry.timestamp))
    }

    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(18.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = entry.groupName, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
                        Icon(modeIcon, contentDescription = modeLabelFor(CompileMode.entries.first { it.flag == entry.mode }, strings), tint = modeColor, modifier = Modifier.size(13.dp))
                    }
                    Text(text = dateLabel, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                }
            }
            Text(
                text = strings.scheduleHistoryResult(entry.successCount, entry.errorCount),
                style = MaterialTheme.typography.labelSmall,
                color = statusColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun GroupRow(
    group: AppGroupEntity,
    countLabel: String,
    strings: Strings,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onClockClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val reminder = scheduleReminder(group, strings)
    val clockColor = if (group.scheduleEnabled) Color(0xFF2ECC71) else scheme.onSurfaceVariant
    val (modeIcon, modeColor) = modeVisual(CompileMode.entries.first { it.flag == group.mode })

    GlassCard(modifier = Modifier.fillMaxWidth(), active = group.scheduleEnabled, cornerRadius = 16.dp, onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF4A90E2).copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Folder, contentDescription = null, tint = Color(0xFF4A90E2), modifier = Modifier.size(18.dp))
                }
                Column {
                    Text(text = group.name, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Text(text = countLabel, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                    if (reminder != null) {
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Filled.Alarm, contentDescription = null, tint = clockColor, modifier = Modifier.size(12.dp))
                            Text(text = reminder, style = MaterialTheme.typography.labelSmall, color = clockColor, fontWeight = FontWeight.SemiBold)
                            // Which mode this group's schedule uses - tap the clock to
                            // change it (goes through the mode step again, pre-selected).
                            Icon(modeIcon, contentDescription = null, tint = modeColor, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClockClick) {
                    Icon(Icons.Filled.Alarm, contentDescription = strings.scheduleTimeLabel, tint = clockColor)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = scheme.error)
                }
            }
        }
    }
}

/** Combined "name it, then search and add apps" flow in one dialog - the group is
 *  only actually created (with its apps already attached) when the user confirms. */
@Composable
private fun CreateGroupWithAppsDialog(allApps: List<AppEntity>, strings: Strings, onConfirm: (String, Set<String>) -> Unit, onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    var name by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var picked by remember { mutableStateOf(setOf<String>()) }
    val pickedApps = allApps.filter { it.packageName in picked }
    // Shows every app (user AND system - allApps is already the fully unfiltered
    // source) right away, not just after typing - query just narrows it further.
    val browseResults = remember(allApps, query, picked) {
        val remaining = allApps.filter { it.packageName !in picked }
        if (query.isBlank()) remaining else remaining.filter { it.appName.contains(query.trim(), ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surfaceContainerHigh,
        titleContentColor = scheme.onSurface,
        title = { Text(strings.scheduleCreateGroupButton, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    placeholder = { Text(strings.scheduleGroupNamePlaceholder) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF4A90E2))
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text(strings.addAppSearchPlaceholder) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    keyboardOptions = KeyboardOptions.Default,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF4A90E2))
                )
                if (pickedApps.isNotEmpty()) {
                    Text(strings.scheduleAppsCount(pickedApps.size), style = MaterialTheme.typography.labelSmall, color = scheme.primary, fontWeight = FontWeight.SemiBold)
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 110.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(pickedApps, key = { it.packageName }) { app ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = app.appName, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface)
                                IconButton(onClick = { picked = picked - app.packageName }) {
                                    Icon(Icons.Filled.Close, contentDescription = null, tint = scheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(browseResults, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { picked = picked + app.packageName }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = app.appName, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface)
                            Icon(Icons.Filled.Add, contentDescription = null, tint = Color(0xFF4A90E2), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onConfirm(name.trim(), picked) }, enabled = name.isNotBlank()) {
                Text(strings.scheduleCreateGroupButton, color = scheme.primary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancelSelection, color = scheme.onSurfaceVariant) } }
    )
}

@Composable
private fun GroupMembersDialog(
    group: AppGroupEntity,
    allApps: List<AppEntity>,
    memberPackages: Set<String>,
    strings: Strings,
    onAdd: (Set<String>) -> Unit,
    onRemove: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    val members = allApps.filter { it.packageName in memberPackages }
    // Same fix as the group-creation dialog: browse every app (user + system) right
    // away, query just narrows the same list further as the user types.
    val browseResults = remember(allApps, query, memberPackages) {
        val remaining = allApps.filter { it.packageName !in memberPackages }
        if (query.isBlank()) remaining else remaining.filter { it.appName.contains(query.trim(), ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surfaceContainerHigh,
        titleContentColor = scheme.onSurface,
        title = { Text(group.name, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text(strings.addAppSearchPlaceholder) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    keyboardOptions = KeyboardOptions.Default,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF4A90E2))
                )
                if (members.isNotEmpty()) {
                    Text(strings.scheduleAppsCount(members.size), style = MaterialTheme.typography.labelSmall, color = scheme.primary, fontWeight = FontWeight.SemiBold)
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 110.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(members, key = { it.packageName }) { app ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = app.appName, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface)
                                IconButton(onClick = { onRemove(app.packageName) }) {
                                    Icon(Icons.Filled.Close, contentDescription = null, tint = scheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(browseResults, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAdd(setOf(app.packageName)) }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = app.appName, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface)
                            Icon(Icons.Filled.Add, contentDescription = null, tint = Color(0xFF4A90E2), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(strings.appDetailClose, color = scheme.primary) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetScheduleDialog(
    group: AppGroupEntity,
    initialMode: CompileMode,
    strings: Strings,
    onConfirm: (hour: Int, minute: Int, second: Int, mask: Int, mode: String, enabled: Boolean, reqBattery: Boolean, minBattery: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val now = Calendar.getInstance()
    val timeState = rememberTimePickerState(
        initialHour = group.scheduleHour ?: now.get(Calendar.HOUR_OF_DAY),
        initialMinute = group.scheduleMinute ?: now.get(Calendar.MINUTE),
        is24Hour = true
    )
    var second by remember { mutableIntStateOf(group.scheduleSecond) }
    var selectedDays by remember {
        mutableStateOf((0..6).filter { (group.daysOfWeekMask shr it) and 1 == 1 }.toSet())
    }
    val mode = initialMode
    var enabled by remember { mutableStateOf(true) }
    var requireBattery by remember { mutableStateOf(group.requireChargingOrMinBattery) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surfaceContainerHigh,
        titleContentColor = scheme.onSurface,
        title = { Text(group.name, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(strings.scheduleTimeLabel, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                TimePicker(state = timeState)

                // Optional seconds - Material3's TimePicker only offers hour/minute, so
                // this is a slider for that extra precision: easier to drag straight to
                // a value than tapping +/- one at a time up to 59 times.
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.scheduleSecondsLabel, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                        Text(text = "%02d".format(second), style = MaterialTheme.typography.titleMedium, color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
                    }
                    androidx.compose.material3.Slider(
                        value = second.toFloat(),
                        onValueChange = { second = it.toInt() },
                        valueRange = 0f..59f,
                        steps = 58,
                        colors = androidx.compose.material3.SliderDefaults.colors(
                            thumbColor = Color(0xFF2ECC71),
                            activeTrackColor = Color(0xFF2ECC71)
                        )
                    )
                }

                Text(strings.scheduleDaysLabel, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DAY_LABELS.forEachIndexed { index, label ->
                        val selected = index in selectedDays
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (selected) Color(0xFF2ECC71).copy(alpha = 0.3f) else scheme.surfaceContainer)
                                .clickable { selectedDays = if (selected) selectedDays - index else selectedDays + index },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = label, style = MaterialTheme.typography.labelSmall, color = if (selected) Color(0xFF2ECC71) else scheme.onSurfaceVariant)
                        }
                    }
                }
                Text(strings.scheduleDaysHint, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)

                // Mode was already picked in the previous step (see ChooseModeDialog) -
                // just a small confirmation of that choice here, not another picker.
                val modeLabel = modeLabelFor(mode, strings)
                Text(
                    text = "${strings.scheduleModeLabel}: $modeLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.batteryOptimizationButton, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                    Switch(
                        checked = requireBattery,
                        onCheckedChange = { requireBattery = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = scheme.onPrimary, checkedTrackColor = Color(0xFF2ECC71))
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.scheduleEnabledLabel, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = scheme.onPrimary, checkedTrackColor = Color(0xFF2ECC71))
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val mask = if (selectedDays.isEmpty()) 0 else selectedDays.fold(0) { acc, d -> acc or (1 shl d) }
                onConfirm(timeState.hour, timeState.minute, second, mask, mode.flag, enabled, requireBattery, 30)
            }) {
                Text(strings.scheduleSaveButton, color = Color(0xFF2ECC71), fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancelSelection, color = scheme.onSurfaceVariant) } }
    )
}
