package com.shield.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED &&
            intent?.action != Intent.ACTION_LOCKED_BOOT_COMPLETED) return

        val prefs = context.getSharedPreferences("shield_state", Context.MODE_PRIVATE)
        val wasRunning = prefs.getBoolean("service_was_running", false)
        if (wasRunning) {
            // Android does not expose a public API that lets a normal app
            // programmatically enable its own accessibility service.
            // The service is therefore re-established when Android restores
            // the enabled accessibility component; otherwise the user must
            // re-enable it in Accessibility settings.
            prefs.edit().putBoolean("boot_seen", true).apply()
        }
    }
}
