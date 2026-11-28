package com.otimizadordroid.update

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/** Procura versão nova a cada ~12h; quem avisa o usuário é o UpdateManager (notificação). */
class UpdateCheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        runCatching { UpdateManager.check(applicationContext) }
        return Result.success()
    }
}
