package com.otimizadordroid.tile

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.otimizadordroid.data.MemoryCleaner
import com.otimizadordroid.shizuku.ShizukuManager
import com.otimizadordroid.shizuku.ShizukuState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Quick tile: um toque encerra todos os apps do usuário que estão em segundo plano. */
class CleanMemoryTileService : TileService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onStartListening() {
        super.onStartListening()
        val tile = qsTile ?: return
        tile.label = if (isPt()) "Limpar Memória" else "Clean Memory"
        if (Build.VERSION.SDK_INT >= 29) tile.subtitle = if (isPt()) "Toque para limpar" else "Tap to clean"
        tile.state = Tile.STATE_INACTIVE
        tile.updateTile()
    }

    override fun onClick() {
        super.onClick()
        if (ShizukuManager.state.value != ShizukuState.AUTHORIZED) {
            Toast.makeText(this, if (isPt()) "Shizuku não está ativo" else "Shizuku is not active", Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            val n = MemoryCleaner.cleanAll(applicationContext)
            Toast.makeText(
                applicationContext,
                if (isPt()) "$n apps encerrados" else "$n apps closed",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun isPt() = resources.configuration.locales[0].language == "pt"
}
