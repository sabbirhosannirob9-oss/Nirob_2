// Prepares an SOS SMS for the user's messaging app; this code never sends SMS automatically.
package com.rokkha.app.domain

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SosSender(private val context: Context) {

    companion object {
        private val BANGLADESH_MOBILE = Regex("^(\\+88)?01[3-9]\\d{8}$")
    }

    fun isValidBangladeshNumber(number: String): Boolean =
        BANGLADESH_MOBILE.matches(number.trim())

    /** Opens the default SMS app with a prepared message; user must press Send. */
    fun openSmsComposer(
        recipients: List<String>,
        latitude: Double?,
        longitude: Double?
    ): Boolean {
        val validRecipients = recipients
            .map(String::trim)
            .filter(::isValidBangladeshNumber)
            .take(5)
        if (validRecipients.isEmpty()) return false

        val locationLine = if (latitude != null && longitude != null) {
            "https://maps.google.com/?q=$latitude,$longitude"
        } else {
            "লোকেশন পাওয়া যায়নি"
        }
        val time = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale("bn", "BD")).format(Date())
        val battery = batteryPercent()?.let { "$it%" } ?: "তথ্য নেই"
        val message = buildString {
            appendLine("SOS! আমি বিপদে আছি। আমার অবস্থান:")
            appendLine(locationLine)
            appendLine("সময়: $time")
            append("ব্যাটারি: $battery")
        }

        return try {
            val smsUri = Uri.fromParts("smsto", validRecipients.joinToString(";"), null)
            val intent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
                putExtra("sms_body", message)
                if (context !is android.app.Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun batteryPercent(): Int? {
        val intent = context.registerReceiver(
            null,
            android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        ) ?: return null
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale <= 0) return null
        return (level * 100 / scale).coerceIn(0, 100)
    }
}
