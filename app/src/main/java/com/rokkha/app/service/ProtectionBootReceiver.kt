package com.rokkha.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Restores protection after a normal device reboot only when the user previously enabled it.
 * Android/OEM background-start limits may still prevent automatic restart on some devices.
 */
class ProtectionBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val enabled = context.getSharedPreferences(
            ProtectionService.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        ).getBoolean(ProtectionService.PREF_PROTECTION_ENABLED, false)
        if (!enabled) return

        try {
            val serviceIntent = Intent(context, ProtectionService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(context, serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        } catch (_: Exception) {
            // Some Android builds restrict boot-time foreground service starts.
            // The next user launch can start protection again.
        }
    }
}
