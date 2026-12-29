package com.rokkha.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.Manifest
import android.content.pm.PackageManager
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rokkha.app.R
import com.rokkha.app.ui.alarm.QuakeAlarmActivity
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * App-visible-started foreground service for continuous accelerometer observation.
 * This detects sustained phone movement only; it is not a certified earthquake detector.
 */
class ProtectionService : Service(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private val deltas = ArrayDeque<Float>()
    private var aboveThresholdSince = 0L
    private var alertRaised = false

    override fun onCreate() {
        super.onCreate()
        createChannels()
        startForeground(ONGOING_NOTIFICATION_ID, buildOngoingNotification())
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        accelerometer?.let {
            val registered = sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            if (!registered) updateOngoingStatus("সেন্সর চালু করা যায়নি")
        } ?: updateOngoingStatus("এই ফোনে অ্যাক্সিলেরোমিটার নেই")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER || event.values.size < 3) return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val magnitude = sqrt(x * x + y * y + z * z)
        val delta = abs(magnitude - 9.81f)
        deltas.addLast(delta)
        if (deltas.size > AVERAGE_SAMPLES) deltas.removeFirst()
        if (deltas.size < AVERAGE_SAMPLES) return

        val average = deltas.average().toFloat()
        val now = event.timestamp / 1_000_000L
        if (average > THRESHOLD) {
            if (aboveThresholdSince == 0L) aboveThresholdSince = now
            if (!alertRaised && now - aboveThresholdSince >= REQUIRED_DURATION_MS) {
                alertRaised = true
                postMovementAlert()
            }
        } else {
            aboveThresholdSince = 0L
            alertRaised = false
        }
    }

    private fun postMovementAlert() {
        val intent = Intent(this, QuakeAlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, ALARM_REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, ALERT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("রক্ষা: অস্বাভাবিক কম্পন শনাক্ত")
            .setContentText("এটি ভূমিকম্পের নিশ্চিত প্রমাণ নয়। সতর্কতা দেখতে চাপ দিন।")
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            try {
                NotificationManagerCompat.from(this).notify(ALERT_NOTIFICATION_ID, notification)
            } catch (_: SecurityException) {
                // Keep monitoring even when the user has denied alert notifications.
            }
        }
    }

    private fun buildOngoingNotification(): Notification {
        val openApp = packageManager.getLaunchIntentForPackage(packageName)
        val pendingIntent = openApp?.let {
            PendingIntent.getActivity(
                this, OPEN_APP_REQUEST_CODE, it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        return NotificationCompat.Builder(this, STATUS_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("রক্ষা সক্রিয়")
            .setContentText("ব্যাকগ্রাউন্ড সুরক্ষা পর্যবেক্ষণ চলছে")
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun updateOngoingStatus(message: String) {
        val notification = NotificationCompat.Builder(this, STATUS_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("রক্ষা সক্রিয়")
            .setContentText(message)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
        try {
            NotificationManagerCompat.from(this).notify(ONGOING_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) { }
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                STATUS_CHANNEL_ID,
                "সুরক্ষা সেবা",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "ব্যাকগ্রাউন্ড সুরক্ষা পর্যবেক্ষণ সচল রাখার Android আবশ্যক নোটিফিকেশন"
                setShowBadge(false)
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                ALERT_CHANNEL_ID,
                "কম্পন সতর্কতা",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "ফোনে অস্বাভাবিক কম্পন শনাক্ত হলে সতর্কতা"
            }
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onDestroy() {
        sensorManager.unregisterListener(this)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val STATUS_CHANNEL_ID = "rokkha_protection_service"
        private const val ALERT_CHANNEL_ID = "rokkha_motion_alerts"
        private const val ONGOING_NOTIFICATION_ID = 2401
        private const val ALERT_NOTIFICATION_ID = 2403
        private const val OPEN_APP_REQUEST_CODE = 2404
        private const val ALARM_REQUEST_CODE = 2405
        private const val AVERAGE_SAMPLES = 8
        private const val THRESHOLD = 0.3f
        private const val REQUIRED_DURATION_MS = 1_500L
        const val PREFERENCES_NAME = "rokkha_protection_state"
        const val PREF_PROTECTION_ENABLED = "protection_enabled"

        fun start(context: Context) {
            context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(PREF_PROTECTION_ENABLED, true).apply()
            val intent = Intent(context, ProtectionService::class.java)
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(PREF_PROTECTION_ENABLED, false).apply()
            context.stopService(Intent(context, ProtectionService::class.java))
        }
    }
}
