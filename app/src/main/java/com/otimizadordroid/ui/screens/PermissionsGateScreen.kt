package com.otimizadordroid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otimizadordroid.shizuku.ShizukuState
import com.otimizadordroid.ui.components.GlassCard
import com.otimizadordroid.ui.components.GlowButton
import com.otimizadordroid.ui.i18n.Strings

/** Fixed accent for the Shizuku row so it stands out from the other permissions. */
private val ShizukuAccent = Color(0xFF8E6CFF)
private val GrantedGreen = Color(0xFF3DDC84)

/**
 * First screen of a fresh launch: every permission the app can use, in a single
 * "Permissões" category. Shizuku is listed first (own color) because it unlocks the
 * "ativar tudo de uma vez" button. The user can either enable each one by hand with
 * its own button, or - once Shizuku is authorized - grant the rest in one tap.
 */
@Composable
fun PermissionsGateScreen(
    strings: Strings,
    shizukuState: ShizukuState,
    hasNotifications: Boolean,
    hasBattery: Boolean,
    hasExactAlarm: Boolean,
    isGranting: Boolean,
    onRequestShizuku: () -> Unit,
    onRequestNotifications: () -> Unit,
    onRequestBattery: () -> Unit,
    onRequestExactAlarm: () -> Unit,
    onGrantAllViaShizuku: () -> Unit,
    onContinue: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val shizukuReady = shizukuState == ShizukuState.AUTHORIZED
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 32.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = strings.permGateTitle,
            style = MaterialTheme.typography.headlineLarge,
            color = scheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Text(text = strings.permGateDesc, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)

        Text(
            text = strings.permSectionTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = scheme.onSurfaceVariant
        )

        PermissionRow(
            icon = Icons.Filled.Security,
            title = strings.permShizukuTitle,
            desc = strings.permShizukuDesc,
            accent = ShizukuAccent,
            granted = shizukuReady,
            strings = strings,
            onEnable = onRequestShizuku
        )
        PermissionRow(
            icon = Icons.Filled.Notifications,
            title = strings.permNotificationsTitle,
            desc = strings.permNotificationsDesc,
            accent = scheme.primary,
            granted = hasNotifications,
            strings = strings,
            onEnable = onRequestNotifications
        )
        PermissionRow(
            icon = Icons.Filled.BatteryChargingFull,
            title = strings.permBatteryTitle,
            desc = strings.permBatteryDesc,
            accent = scheme.primary,
            granted = hasBattery,
            strings = strings,
            onEnable = onRequestBattery
        )
        PermissionRow(
            icon = Icons.Filled.Schedule,
            title = strings.permExactAlarmTitle,
            desc = strings.permExactAlarmDesc,
            accent = scheme.primary,
            granted = hasExactAlarm,
            strings = strings,
            onEnable = onRequestExactAlarm
        )

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.permViaShizukuTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                Text(
                    text = if (shizukuReady) strings.permViaShizukuDesc else strings.permViaShizukuNeedsShizuku,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
                if (isGranting) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        Text(strings.permGranting, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface)
                    }
                } else {
                    GlowButton(
                        text = strings.permEnableAllViaShizuku,
                        enabled = shizukuReady,
                        onClick = onGrantAllViaShizuku
                    )
                }
            }
        }

        GlowButton(text = strings.permContinue, onClick = onContinue)
        Text(strings.permContinueNote, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    desc: String,
    accent: Color,
    granted: Boolean,
    strings: Strings,
    onEnable: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.10f))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(imageVector = icon, contentDescription = null, tint = accent)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
            if (granted) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    androidx.compose.material3.Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = GrantedGreen, modifier = Modifier.size(20.dp))
                    Text(strings.permGranted, style = MaterialTheme.typography.labelMedium, color = GrantedGreen, fontWeight = FontWeight.SemiBold)
                }
            } else {
                OutlinedButton(onClick = onEnable) { Text(strings.permEnable, color = accent) }
            }
        }
    }
}
