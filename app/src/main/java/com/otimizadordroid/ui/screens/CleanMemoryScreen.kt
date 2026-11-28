package com.otimizadordroid.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.otimizadordroid.data.MemoryCleaner
import com.otimizadordroid.shizuku.ShizukuState
import com.otimizadordroid.ui.components.GlassCard
import com.otimizadordroid.ui.i18n.Strings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** "Limpar Memória": apps do usuário em segundo plano + botão que fecha e força a parada de todos. */
@Composable
fun CleanMemoryScreen(strings: Strings, shizukuState: ShizukuState, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme
    var apps by remember { mutableStateOf<List<MemoryCleaner.BgApp>?>(null) }
    var working by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }

    suspend fun reload() {
        apps = MemoryCleaner.listBackground(context)
    }
    LaunchedEffect(shizukuState) { if (shizukuState == ShizukuState.AUTHORIZED) reload() }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ChevronLeft, contentDescription = strings.backAction, tint = scheme.onSurface) }
            Spacer(Modifier.width(4.dp))
            Text(strings.cleanMemTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = scheme.onSurface)
        }
        Text(strings.cleanMemDesc, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)

        if (shizukuState != ShizukuState.AUTHORIZED) {
            Text(strings.performanceShizukuRequiredNote, style = MaterialTheme.typography.bodyMedium, color = scheme.error)
        } else {
            val list = apps
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    enabled = !working && !list.isNullOrEmpty(),
                    onClick = {
                        val pkgs = list.orEmpty().map { it.packageName }
                        scope.launch {
                            working = true
                            val n = MemoryCleaner.clean(pkgs)
                            result = strings.cleanMemDone.replace("{n}", n.toString())
                            reload()
                            working = false
                        }
                    }
                ) { Text(if (working) strings.cleanMemWorking else strings.cleanMemButton) }
                OutlinedButton(enabled = !working, onClick = { scope.launch { result = null; reload() } }) { Text(strings.cleanMemRefresh) }
            }
            result?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = scheme.primary) }

            when {
                list == null -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                list.isEmpty() -> Text(strings.cleanMemEmpty, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                else -> {
                    Text(strings.cleanMemCount.replace("{n}", list.size.toString()), style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 110.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(list, key = { it.packageName }) { app ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    BgAppIcon(app.packageName)
                                    Column {
                                        Text(app.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = scheme.onSurface)
                                        Text(app.packageName, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, color = scheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BgAppIcon(packageName: String) {
    val context = LocalContext.current
    val icon by produceState<ImageBitmap?>(initialValue = null, key1 = packageName) {
        value = withContext(Dispatchers.IO) {
            runCatching { context.packageManager.getApplicationIcon(packageName).toBitmap(96, 96).asImageBitmap() }.getOrNull()
        }
    }
    val loaded = icon
    if (loaded != null) {
        Image(bitmap = loaded, contentDescription = null, modifier = Modifier.size(40.dp))
    } else {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Android, contentDescription = null, modifier = Modifier.size(22.dp))
        }
    }
}
