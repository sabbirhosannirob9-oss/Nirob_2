package com.rokkha.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.rokkha.app.R

class ProtectionStatusService : Service() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("রক্ষা — ROKKHA")
            .setContentText("সুরক্ষা পর্যবেক্ষণ চালু আছে")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("রক্ষা চালু আছে। ব্যাকগ্রাউন্ড সুরক্ষা পরিষেবা সক্রিয়।")
            )
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "রক্ষার সুরক্ষা অবস্থা",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "রক্ষা ব্যাকগ্রাউন্ডে চালু আছে তা দেখায়"
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "rokkha_protection_status"
        const val NOTIFICATION_ID = 2401
    }
}
