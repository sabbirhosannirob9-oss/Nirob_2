// Main entry: splash, onboarding, and background protection startup.
package com.rokkha.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import com.rokkha.app.service.ProtectionService
import com.rokkha.app.service.WeatherWorker
import com.rokkha.app.ui.home.HomeScreen
import com.rokkha.app.ui.onboarding.OnboardingScreen
import com.rokkha.app.ui.sos.SosScreen
import com.rokkha.app.ui.splash.SplashScreen
import com.rokkha.app.util.LocationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val ComponentActivity.dataStore by preferencesDataStore(name = "rokkha_settings")
private val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")

class MainActivity : ComponentActivity() {
    private fun startProtectionAndScheduleWeather() {
        // Phone movement must never be presented as an earthquake. Disable the old
        // accelerometer foreground service and clear its reboot-restart preference.
        runCatching { ProtectionService.stop(this) }

        val fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fineGranted && !coarseGranted) return
        lifecycleScope.launch {
            val location = LocationHelper(this@MainActivity).getLocation() ?: return@launch
            WeatherWorker.schedule(this@MainActivity, location.latitude, location.longitude)
        }
    }

    private val automationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        // Start the foreground service after the permission prompt returns while this Activity is visible.
        startProtectionAndScheduleWeather()
    }

    private fun requestPermissionsForAutomation() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions += Manifest.permission.POST_NOTIFICATIONS
        }
        val locationGranted =
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val notificationGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

        if (locationGranted && notificationGranted) {
            startProtectionAndScheduleWeather()
        } else {
            val missing = permissions.filter { permission ->
                ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED
            }.toTypedArray()
            if (missing.isNotEmpty()) automationPermissionLauncher.launch(missing)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var showSplash by remember { mutableStateOf(true) }
            var onboardingDone by remember { mutableStateOf<Boolean?>(null) }
            var showSos by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                onboardingDone = dataStore.data.first()[ONBOARDING_DONE] ?: false
                delay(1_250)
                showSplash = false
                if (onboardingDone == true) requestPermissionsForAutomation()
            }

            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = RokkhaColors.Background) {
                    when {
                        showSplash || onboardingDone == null -> SplashScreen()
                        onboardingDone == false -> OnboardingScreen(onFinish = {
                            lifecycleScope.launch {
                                dataStore.edit { it[ONBOARDING_DONE] = true }
                                onboardingDone = true
                                requestPermissionsForAutomation()
                            }
                        })
                        showSos -> SosScreen(
                            onBack = { showSos = false },
                            onManageContacts = { showSos = false }
                        )
                        else -> HomeScreen(onOpenSos = { showSos = true })
                    }
                }
            }
        }
    }
}

object RokkhaColors {
    val Background = Color(0xFFF6F9FD)
    val Panel = Color(0xFFFFFFFF)
    val Primary = Color(0xFF078A83)
    val Cyan = Color(0xFF078A83)
    val Text = Color(0xFF172B43)
    val Muted = Color(0xFF64758B)
    val White = Color(0xFF172B43)
}
