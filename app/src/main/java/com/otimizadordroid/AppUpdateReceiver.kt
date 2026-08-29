package com.otimizadordroid

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Fires whenever ANY app on the device gets updated (Play Store or any other install
 * source) - `ACTION_PACKAGE_REPLACED` is one of the implicit broadcasts Android still
 * delivers to a manifest-declared receiver even on modern versions (it's explicitly
 * exempted from the Android 8+ implicit-broadcast restrictions), so this works without
 * our app needing to be running.
 *
 * When it fires, the just-updated app gets marked `needsOptimization` (see
 * AppRepository.markNeedsOptimization) - the ART-compiled code from before the update
 * is invalidated by the update anyway, so it genuinely does need re-optimizing.
 */
class AppUpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_PACKAGE_REPLACED) return
        val packageName = intent.data?.schemeSpecificPart ?: return
        if (packageName == context.packageName) return // ignore our own updates

        val app = context.applicationContext as? OtimizadorDroidApp ?: return
        CoroutineScope(Dispatchers.IO).launch {
            app.appRepository.markNeedsOptimization(packageName)
        }
    }
}
