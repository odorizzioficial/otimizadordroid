package com.otimizadordroid.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

/** Recebe do Android o andamento da instalação e, depois dela, avisa que o app foi atualizado. */
class UpdateInstallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION -> UpdateManager.onInstallResult(context, intent)
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                runCatching { context.getSystemService(NotificationManager::class.java).cancel(UpdateManager.NOTIFICATION_ID) }
                showUpdated(context.applicationContext)
            }
        }
    }

    private fun showUpdated(app: Context) {
        runCatching {
            val nm = app.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel("app_updated", "Atualização do app", NotificationManager.IMPORTANCE_HIGH))
            val open = app.packageManager.getLaunchIntentForPackage(app.packageName)
            val pi = PendingIntent.getActivity(app, 1, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val version = UpdateManager.installedVersion(app)
            nm.notify(
                4203,
                NotificationCompat.Builder(app, "app_updated")
                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setContentTitle("OtimizadorDroid atualizado")
                    .setContentText("Versão $version instalada. Toque para abrir.")
                    .setContentIntent(pi)
                    .setAutoCancel(true)
                    .build()
            )
        }
    }

    companion object {
        const val ACTION = "com.otimizadordroid.UPDATE_INSTALL_RESULT"
    }
}
