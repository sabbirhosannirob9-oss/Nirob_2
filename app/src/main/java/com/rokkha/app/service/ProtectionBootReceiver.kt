package com.rokkha.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Legacy accelerometer monitoring is disabled. Do not restart it after reboot.
 */
class ProtectionBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        context.getSharedPreferences(
            ProtectionService.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        ).edit().putBoolean(ProtectionService.PREF_PROTECTION_ENABLED, false).apply()
    }
}
