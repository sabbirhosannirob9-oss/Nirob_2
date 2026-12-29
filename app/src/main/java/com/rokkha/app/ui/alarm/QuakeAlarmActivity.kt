package com.rokkha.app.ui.alarm

import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class QuakeAlarmActivity : ComponentActivity() {
    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )
        startWarningEffects()

        setContent {
            var secondsLeft by remember { mutableIntStateOf(15) }
            DisposableEffect(Unit) {
                timer = object : CountDownTimer(15_000L, 1_000L) {
                    override fun onTick(millisUntilFinished: Long) {
                        secondsLeft = ((millisUntilFinished + 999L) / 1_000L).toInt()
                    }
                    override fun onFinish() {
                        secondsLeft = 0
                        stopWarningEffects()
                    }
                }.start()
                onDispose { timer?.cancel() }
            }

            Box(
                Modifier.fillMaxSize().background(Color(0xFF071326)).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("অস্বাভাবিক কম্পন শনাক্ত", color = Color(0xFFFF5A64),
                        fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    Text("সতর্কতা বন্ধ হতে বাকি", color = Color(0xFFB9C9D9), fontSize = 15.sp)
                    Text("$secondsLeft", color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "এটি ভূমিকম্পের নিশ্চিত প্রমাণ নয়। ফোনের নড়াচড়া বা আশপাশের কম্পন থেকেও সতর্কতা আসতে পারে। নিরাপদ স্থানে থাকার চেষ্টা করুন।",
                        color = Color(0xFFB9C9D9), fontSize = 15.sp
                    )
                    Spacer(Modifier.height(28.dp))
                    Button(
                        onClick = { stopWarningEffects(); finish() },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00DCD2))
                    ) {
                        Text("সতর্কতা বন্ধ করুন", color = Color(0xFF001626), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    private fun startWarningEffects() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ringtone = RingtoneManager.getRingtone(this, uri)?.apply {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) isLooping = true
                play()
            }
        } catch (_: Exception) { }

        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as? Vibrator
        }
        try {
            vibrator?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    it.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 500, 300), 0))
                } else {
                    @Suppress("DEPRECATION")
                    it.vibrate(longArrayOf(0, 500, 300), 0)
                }
            }
        } catch (_: Exception) { }
    }

    private fun stopWarningEffects() {
        timer?.cancel()
        timer = null
        try { ringtone?.stop() } catch (_: Exception) { }
        ringtone = null
        vibrator?.cancel()
    }

    override fun onDestroy() {
        stopWarningEffects()
        super.onDestroy()
    }
}
