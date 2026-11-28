package com.otimizadordroid.shizuku

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * "Modo cão" (estilo Shizuku Next): serviço em primeiro plano que vigia a conexão com o
 * Shizuku e a refaz sozinho sempre que cair, para o app não ficar sem acesso.
 *
 * Limite real: se o próprio servidor do Shizuku for encerrado (reinício do celular, Wi-Fi
 * desligado no modo sem fio etc.), só ADB ou root conseguem iniciá-lo de novo. Nesse caso
 * o serviço avisa na notificação e basta tocar para abrir o app do Shizuku.
 */
class ShizukuDogService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var job: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannel(this)
        startForeground(NOTIFICATION_ID, buildNotification(this, ShizukuState.CONNECTING))
        if (job?.isActive != true) {
            job = scope.launch {
                var last: ShizukuState? = null
                while (true) {
                    val st = runCatching { ShizukuManager.dogTick() }.getOrDefault(ShizukuState.CONNECTING)
                    if (st != last) {
                        last = st
                        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                        nm.notify(NOTIFICATION_ID, buildNotification(this@ShizukuDogService, st))
                    }
                    delay(1_000L)
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val NOTIFICATION_ID = 4202
        private const val CHANNEL_ID = "shizuku_dog_mode"

        fun apply(context: Context, on: Boolean) {
            val intent = Intent(context, ShizukuDogService::class.java)
            if (on) {
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
                    else context.startService(intent)
                }
            } else {
                context.stopService(intent)
            }
        }

        private fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(CHANNEL_ID, "Modo cão do Shizuku", NotificationManager.IMPORTANCE_LOW)
                manager.createNotificationChannel(channel)
            }
        }

        private fun buildNotification(context: Context, state: ShizukuState): Notification {
            val down = state == ShizukuState.NOT_INSTALLED || state == ShizukuState.UNAUTHORIZED
            val text = when (state) {
                ShizukuState.AUTHORIZED -> "Shizuku conectado - vigiando a conexão."
                ShizukuState.CONNECTING -> "Reconectando ao Shizuku..."
                ShizukuState.DISABLED -> "Shizuku desligado no app."
                ShizukuState.UNAUTHORIZED -> "Shizuku sem permissão - toque para abrir o Shizuku."
                ShizukuState.NOT_INSTALLED -> "O Shizuku parou - toque para abrir e iniciar de novo."
            }
            val target = if (down) {
                listOf("moe.shizuku.privileged.api", "moe.shizuku.manager", "rikka.shizuku.next")
                    .firstNotNullOfOrNull { context.packageManager.getLaunchIntentForPackage(it) }
            } else null
            val launch = target ?: context.packageManager.getLaunchIntentForPackage(context.packageName)
            val pi = launch?.let {
                PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            }
            return NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle("Modo cão do Shizuku")
                .setContentText(text)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(pi)
                .build()
        }
    }
}
