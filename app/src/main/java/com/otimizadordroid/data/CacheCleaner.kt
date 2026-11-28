package com.otimizadordroid.data

import android.os.Environment
import android.os.StatFs
import com.otimizadordroid.shizuku.ShizukuManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Limpa o cache de todos os apps de uma vez (via Shizuku). */
object CacheCleaner {
    private fun freeBytes(): Long = StatFs(Environment.getDataDirectory().path).availableBytes

    /** Retorna quantos bytes foram liberados (pode ser 0). */
    suspend fun cleanAll(): Long = withContext(Dispatchers.IO) {
        val before = freeBytes()
        // Pede ao sistema para liberar caches até haver ~1 TB livres = apaga todos os caches.
        ShizukuManager.runCommand("pm trim-caches 999999999999")
        // Caches externos dos apps (melhor esforço).
        ShizukuManager.runCommand("rm -rf /sdcard/Android/data/*/cache/* 2>/dev/null")
        (freeBytes() - before).coerceAtLeast(0L)
    }
}
