package com.otimizadordroid

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Runs while a batch optimization is in progress. Two problems this solves at once:
 *
 * 1. Without a foreground service, Android is free to kill our process once the app
 *    backgrounds or the screen turns off (Doze/App Standby) - which silently kills a
 *    long batch (100+ apps, each `pm compile` taking real time) partway through. The
 *    user then has to notice and tap "Iniciar Otimização" again to resume.
 * 2. The Shizuku remote connection can drop mid-call once the OS starts throttling the
 *    process, which is what produced the "ERROR: null" failures on individual apps.
 *
 * A foreground service (with a visible notification, as Android requires) plus a
 * partial wake lock keeps the CPU running and makes the process much less likely to be
 * killed, so the whole batch reliably runs to completion in one go.
 *
 * IMPORTANT CAVEAT: some phone brands (Xiaomi/MIUI, Samsung/One UI, Huawei, OnePlus,
 * etc.) run their own, much more aggressive app-killer on top of stock Android that
 * can still kill a foreground service despite doing everything "by the book" here -
 * this is a well-known Android fragmentation problem, not something any app can fully
 * work around from code alone. The real fix on those phones is the user manually
 * exempting the app from battery optimization (see MainActivity's
 * requestIgnoreBatteryOptimizations flow, exposed as a button in Configurações).
 */
class OptimizationService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildProgressNotification(this, null))
        acquireWakeLock()
        return START_STICKY
    }

    override fun onDestroy() {
        releaseWakeLock()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "OtimizadorDroid:optimizationWakeLock"
        ).apply {
            // Safety cap so a stuck run can never hold the wake lock forever - generous
            // (2h) since a large batch (100+ apps) can legitimately take a long while.
            acquire(2 * 60 * 60 * 1000L)
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
    }

    companion object {
        private const val NOTIFICATION_ID = 4201
        private const val CHANNEL_ID = "optimization_progress"

        private fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Otimização em andamento",
                    NotificationManager.IMPORTANCE_LOW
                )
                manager.createNotificationChannel(channel)
            }
        }

        private fun contentIntent(context: Context): PendingIntent? {
            val openAppIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            return openAppIntent?.let {
                PendingIntent.getActivity(
                    context, 0, it,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            }
        }

        /** progress = null means "just starting, no count yet". Visible on the lock
         *  screen (VISIBILITY_PUBLIC) so the user can see it's still working without
         *  unlocking the phone. */
        private fun buildProgressNotification(context: Context, progress: Pair<Int, Int>?): Notification {
            ensureChannel(context)
            val text = if (progress != null) {
                "Otimizando ${progress.first} de ${progress.second} aplicativos..."
            } else {
                "Otimizando aplicativos em segundo plano..."
            }
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setContentTitle("OtimizadorDroid")
                .setContentText(text)
                .setSmallIcon(android.R.drawable.ic_popup_sync)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setContentIntent(contentIntent(context))
            if (progress != null && progress.second > 0) {
                builder.setProgress(progress.second, progress.first, false)
            }
            return builder.build()
        }

        /** Called from the optimization loop (see OptimizerViewModel) after each app,
         *  so the notification's progress bar and "X de Y" text update live, including
         *  on the lock screen. */
        fun updateProgress(context: Context, done: Int, total: Int) {
            ensureChannel(context)
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, buildProgressNotification(context, done to total))
        }

        /** Replaces the ongoing progress notification with a dismissible "Concluído"
         *  one right before the service stops, so the user sees the batch actually
         *  finished (including on the lock screen) instead of the notification just
         *  vanishing silently. */
        fun showCompleted(context: Context, total: Int) {
            ensureChannel(context)
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setContentTitle("OtimizadorDroid")
                .setContentText("Otimização concluída - $total aplicativos processados.")
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setOngoing(false)
                .setAutoCancel(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setContentIntent(contentIntent(context))
                .build()
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }

        fun start(context: Context) {
            val intent = Intent(context, OptimizationService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, OptimizationService::class.java))
        }
    }
}
