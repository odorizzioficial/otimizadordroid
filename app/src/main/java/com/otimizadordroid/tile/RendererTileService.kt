package com.otimizadordroid.tile

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.otimizadordroid.OtimizadorDroidApp
import com.otimizadordroid.data.repository.HwuiRenderer
import com.otimizadordroid.shizuku.ShizukuManager
import com.otimizadordroid.shizuku.ShizukuState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Quick tile: cada toque troca a Renderização Gráfica (Automático → OpenGL → Vulkan). */
class RendererTileService : TileService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onStartListening() {
        super.onStartListening()
        scope.launch { refresh() }
    }

    override fun onClick() {
        super.onClick()
        if (ShizukuManager.state.value != ShizukuState.AUTHORIZED) {
            Toast.makeText(this, if (isPt()) "Shizuku não está ativo" else "Shizuku is not active", Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            val repo = (application as OtimizadorDroidApp).performanceRepository
            val current = withContext(Dispatchers.IO) { repo.settings.first().hwuiRenderer }
            val next = when (current) {
                HwuiRenderer.AUTO -> HwuiRenderer.OPEN_GL
                HwuiRenderer.OPEN_GL -> HwuiRenderer.VULKAN
                HwuiRenderer.VULKAN -> HwuiRenderer.AUTO
            }
            withContext(Dispatchers.IO) { repo.setHwuiRenderer(next) }
            refresh()
        }
    }

    private suspend fun refresh() {
        val tile = qsTile ?: return
        val repo = (application as OtimizadorDroidApp).performanceRepository
        val current = withContext(Dispatchers.IO) { runCatching { repo.settings.first().hwuiRenderer }.getOrDefault(HwuiRenderer.AUTO) }
        tile.label = if (isPt()) "Renderização Gráfica" else "Graphics Rendering"
        val name = when (current) {
            HwuiRenderer.AUTO -> if (isPt()) "Automático" else "Automatic"
            HwuiRenderer.OPEN_GL -> "OpenGL"
            HwuiRenderer.VULKAN -> "Vulkan"
        }
        if (Build.VERSION.SDK_INT >= 29) tile.subtitle = name else tile.label = tile.label.toString() + ": " + name
        tile.state = if (current == HwuiRenderer.AUTO) Tile.STATE_INACTIVE else Tile.STATE_ACTIVE
        tile.updateTile()
    }

    private fun isPt() = resources.configuration.locales[0].language == "pt"
}
