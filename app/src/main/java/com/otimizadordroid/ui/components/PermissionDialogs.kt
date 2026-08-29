package com.otimizadordroid.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.otimizadordroid.ui.i18n.Strings

/** Explains WHY the app is asking for notification permission before the system
 *  prompt appears - shown once during first-run onboarding (right after accepting the
 *  terms), so the request doesn't feel like a random surprise popup. On Android 13+
 *  only; the app just skips straight past this on older versions since there's no
 *  runtime grant needed there. */
@Composable
fun NotificationPermissionDialog(strings: Strings, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surfaceContainerHigh,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurfaceVariant,
        title = { Text(strings.notificationPermissionTitle, fontWeight = FontWeight.Bold) },
        text = {
            Text(
                text = strings.notificationPermissionDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(strings.notificationPermissionContinue, color = scheme.primary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

/** Explains WHY the app is asking to be exempted from battery optimization before the
 *  system dialog appears - shown both right after accepting the terms (onboarding) and
 *  from the Configurações button. */
@Composable
fun BatteryOptimizationDialog(strings: Strings, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surfaceContainerHigh,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurfaceVariant,
        title = { Text(strings.batteryOptimizationButton, fontWeight = FontWeight.Bold) },
        text = {
            Text(
                text = strings.batteryOptimizationDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(strings.batteryOptimizationActivate, color = scheme.primary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.appDetailClose, color = scheme.onSurfaceVariant)
            }
        }
    )
}
