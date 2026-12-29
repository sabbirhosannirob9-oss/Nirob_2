// Main entry: splash, first-run onboarding, and a temporary post-onboarding landing state.
package com.rokkha.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import com.rokkha.app.ui.home.HomeScreen
import com.rokkha.app.ui.onboarding.OnboardingScreen
import com.rokkha.app.ui.splash.SplashScreen
import com.rokkha.app.ui.sos.SosScreen
import com.rokkha.app.service.ProtectionStatusService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val ComponentActivity.dataStore by preferencesDataStore(name = "rokkha_settings")
private val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")

class MainActivity : ComponentActivity() {
    private fun startProtectionStatus() {
        val intent = Intent(this, ProtectionStatusService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent)
        else startService(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var showSplash by remember { mutableStateOf(true) }
            var onboardingDone by remember { mutableStateOf<Boolean?>(null) }
            var showSos by remember { mutableStateOf(false) }
            val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { startProtectionStatus() }
            LaunchedEffect(Unit) {
                onboardingDone = dataStore.data.first()[ONBOARDING_DONE] ?: false
                if (onboardingDone == true) {
                    if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else startProtectionStatus()
                }
                delay(1250)
                showSplash = false
            }
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = RokkhaColors.Background) {
                    when {
                        showSplash || onboardingDone == null -> SplashScreen()
                        onboardingDone == false -> OnboardingScreen(onFinish = {
                            lifecycleScope.launch {
                                dataStore.edit { it[ONBOARDING_DONE] = true }
                                onboardingDone = true
                                if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                else startProtectionStatus()
                            }
                        })
                        else -> if (showSos) {
                            SosScreen(
                                onBack = { showSos = false },
                                onManageContacts = { showSos = false }
                            )
                        } else {
                            HomeScreen(onOpenSos = { showSos = true })
                        }
                    }
                }
            }
        }
    }
}

object RokkhaColors {
    val Background = Color(0xFF041326)
    val Panel = Color(0xFF09233D)
    val Cyan = Color(0xFF00E5E0)
    val White = Color(0xFFF4FAFF)
}
