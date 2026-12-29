package com.rokkha.app.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rokkha.app.R
import com.rokkha.app.domain.WeatherRisk

/**
 * Sends only actionable weather-risk alerts. Notifications are ordinary,
 * dismissible alerts; no ongoing/service notification is created.
 */
object WeatherRiskNotifier {
    private const val CHANNEL_ID = "rokkha_weather_alerts"
    private const val NOTIFICATION_ID = 2402
    private const val PREFS = "rokkha_alert_state"
    private const val LAST_RISK_KEY = "last_weather_risk_signature"

    fun notifyIfNeeded(context: Context, risks: List<WeatherRisk>) {
        val appContext = context.applicationContext
        createChannel(appContext)
        val preferences = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val signature = risks.map { it.name }.sorted().joinToString("|")

        if (signature.isBlank()) {
            preferences.edit().remove(LAST_RISK_KEY).apply()
            return
        }
        if (preferences.getString(LAST_RISK_KEY, null) == signature) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                appContext, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        val details = risks.joinToString(" • ") { it.title }
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("সম্ভাব্য আবহাওয়া ঝুঁকি")
            .setContentText(details)
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                details + "\nএটি পূর্বাভাসভিত্তিক সতর্কতা; স্থানীয় কর্তৃপক্ষের নির্দেশনা অনুসরণ করুন।"
            ))
            .setCategory(NotificationCompat.CATEGORY_WARNING)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setOngoing(false)
            .build()

        try {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
            preferences.edit().putString(LAST_RISK_KEY, signature).apply()
        } catch (_: SecurityException) {
            // Notifications are optional; weather caching must still succeed.
        }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "আবহাওয়া ও দুর্যোগ সতর্কতা",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "শুধু শনাক্ত করা সম্ভাব্য আবহাওয়া ঝুঁকির সতর্কতা"
            setShowBadge(true)
        }
        manager.createNotificationChannel(channel)
    }
}
