package com.otimizadordroid.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otimizadordroid.data.CacheCleaner
import com.otimizadordroid.shizuku.ShizukuState
import com.otimizadordroid.ui.i18n.Strings
import kotlinx.coroutines.launch

/** "Limpar Cache": apaga o cache de todos os apps de uma vez. */
@Composable
fun CleanCacheScreen(strings: Strings, shizukuState: ShizukuState, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme
    var working by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ChevronLeft, contentDescription = strings.backAction, tint = scheme.onSurface) }
            Spacer(Modifier.width(4.dp))
            Text(strings.cleanCacheTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = scheme.onSurface)
        }
        Text(strings.cleanCacheDesc, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        if (shizukuState != ShizukuState.AUTHORIZED) {
            Text(strings.performanceShizukuRequiredNote, style = MaterialTheme.typography.bodyMedium, color = scheme.error)
        } else {
            Button(
                enabled = !working,
                onClick = {
                    scope.launch {
                        working = true
                        result = null
                        val freed = CacheCleaner.cleanAll()
                        result = if (freed > 0) strings.cleanCacheDone.replace("{v}", formatSize(freed)) else strings.cleanCacheNone
                        working = false
                    }
                }
            ) { Text(if (working) strings.cleanCacheWorking else strings.cleanCacheButton) }
            result?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = scheme.primary) }
        }
    }
}

private fun formatSize(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024) String.format(java.util.Locale.US, "%.2f GB", mb / 1024) else String.format(java.util.Locale.US, "%.0f MB", mb)
}
