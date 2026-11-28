package com.otimizadordroid.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

enum class FluxDestination(val route: String) {
    HOME("home"),
    OPTIMIZE("optimize"),
    PERFORMANCE("performance"),
    DEBLOAT("debloat"),
    SCHEDULE("schedule"),
    SETTINGS("settings")
}

private fun iconFor(dest: FluxDestination): ImageVector = when (dest) {
    FluxDestination.HOME -> Icons.Filled.Dashboard
    FluxDestination.OPTIMIZE -> Icons.Filled.RocketLaunch
    FluxDestination.PERFORMANCE -> Icons.Filled.Speed
    FluxDestination.DEBLOAT -> Icons.Filled.DeleteSweep
    FluxDestination.SCHEDULE -> Icons.Filled.CalendarMonth
    FluxDestination.SETTINGS -> Icons.Filled.Settings
}

/**
 * Icon-only bottom nav: cleaner, and immune to label-length issues (long localized
 * words or the previous "Otimizar • Speed-Completo" badge used to push siblings
 * off-screen or truncate). [labelFor] is still used for each icon's accessibility
 * content description.
 */
@Composable
fun BottomNavBar(
    current: FluxDestination,
    onSelect: (FluxDestination) -> Unit,
    labelFor: (FluxDestination) -> String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (LocalGlassEffectsEnabled.current) {
                    MaterialTheme.colorScheme.surfaceContainer.copy(alpha = (LocalGlassOpacity.current + 0.55f).coerceAtMost(1f))
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                }
            )
            .padding(horizontal = 4.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FluxDestination.entries.forEach { dest ->
            NavItem(
                dest = dest,
                contentDescription = labelFor(dest),
                selected = dest == current,
                onClick = { onSelect(dest) }
            )
        }
    }
}

@Composable
private fun RowScope.NavItem(dest: FluxDestination, contentDescription: String, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val fg = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .clickable { onClick() }
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = iconFor(dest), contentDescription = contentDescription, tint = fg)
    }
}
