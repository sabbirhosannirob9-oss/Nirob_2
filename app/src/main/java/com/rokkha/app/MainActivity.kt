// Main entry: splash, onboarding, and navigable safety features.
package com.rokkha.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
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
import com.rokkha.app.ui.contacts.ContactsScreen
import com.rokkha.app.ui.earthquake.EarthquakeScreen
import com.rokkha.app.ui.home.HomeScreen
import com.rokkha.app.ui.map.LiveMapScreen
import com.rokkha.app.ui.onboarding.OnboardingScreen
import com.rokkha.app.ui.sos.SosScreen
import com.rokkha.app.ui.splash.SplashScreen
import com.rokkha.app.ui.weather.WeatherScreen
import com.rokkha.app.util.LocationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val ComponentActivity.dataStore by preferencesDataStore(name = "rokkha_settings")
private val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")

private enum class AppTab(val label: String) {
    HOME("হোম"), WEATHER("আবহাওয়া"), EARTHQUAKE("ভূমিকম্প"), CONTACTS("যোগাযোগ"), SOS("SOS"), MAP("মানচিত্র")
}

class MainActivity : ComponentActivity() {
    private fun startProtectionAndScheduleWeather() {
        // Accelerometer movement is not earthquake evidence; legacy motion monitoring stays disabled.
        runCatching { ProtectionService.stop(this) }
        val fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fineGranted && !coarseGranted) return
        lifecycleScope.launch {
            val location = LocationHelper(this@MainActivity).getLocation() ?: return@launch
            WeatherWorker.schedule(this@MainActivity, location.latitude, location.longitude)
        }
    }

    private val automationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        startProtectionAndScheduleWeather()
    }

    private fun requestPermissionsForAutomation() {
        val permissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) permissions += Manifest.permission.POST_NOTIFICATIONS
        val locationGranted =
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val notificationGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (locationGranted && notificationGranted) startProtectionAndScheduleWeather()
        else {
            val missing = permissions.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }.toTypedArray()
            if (missing.isNotEmpty()) automationPermissionLauncher.launch(missing)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var showSplash by remember { mutableStateOf(true) }
            var onboardingDone by remember { mutableStateOf<Boolean?>(null) }
            var selectedTab by remember { mutableStateOf(AppTab.HOME) }

            BackHandler(enabled = selectedTab != AppTab.HOME && onboardingDone == true && !showSplash) {
                selectedTab = AppTab.HOME
            }

            LaunchedEffect(Unit) {
                onboardingDone = dataStore.data.first()[ONBOARDING_DONE] ?: false
                delay(1_000)
                showSplash = false
                if (onboardingDone == true) requestPermissionsForAutomation()
            }

            MaterialTheme(colorScheme = lightColorScheme(
                primary = RokkhaColors.Primary,
                secondary = RokkhaColors.Cyan,
                background = RokkhaColors.Background,
                surface = Color.White,
                onPrimary = Color.White,
                onBackground = RokkhaColors.Text,
                onSurface = RokkhaColors.Text
            )) {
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
                        else -> Scaffold(
                            containerColor = RokkhaColors.Background,
                            bottomBar = {
                                NavigationBar(containerColor = Color.White) {
                                    AppTab.entries.filter { it != AppTab.MAP }.forEach { tab ->
                                        val icon = when (tab) {
                                            AppTab.HOME -> Icons.Default.Home
                                            AppTab.WEATHER -> Icons.Default.Cloud
                                            AppTab.EARTHQUAKE -> Icons.Default.Public
                                            AppTab.MAP -> Icons.Default.Public
                                            AppTab.CONTACTS -> Icons.Default.Contacts
                                            AppTab.SOS -> Icons.Default.Emergency
                                        }
                                        NavigationBarItem(
                                            selected = selectedTab == tab,
                                            onClick = { selectedTab = tab },
                                            icon = { Icon(icon, contentDescription = tab.label) },
                                            label = { Text(tab.label, maxLines = 1) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = RokkhaColors.Primary,
                                                selectedTextColor = RokkhaColors.Primary,
                                                indicatorColor = Color(0xFFE8F5F4),
                                                unselectedIconColor = RokkhaColors.Muted,
                                                unselectedTextColor = RokkhaColors.Muted
                                            )
                                        )
                                    }
                                }
                            }
                        ) { padding ->
                            Surface(Modifier.fillMaxSize().then(Modifier), color = RokkhaColors.Background) {
                                androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().padding(padding)) {
                                    when (selectedTab) {
                                        AppTab.HOME -> HomeScreen(
                                            onOpenSos = { selectedTab = AppTab.SOS },
                                            onOpenWeather = { selectedTab = AppTab.WEATHER },
                                            onOpenEarthquake = { selectedTab = AppTab.EARTHQUAKE },
                                            onOpenContacts = { selectedTab = AppTab.CONTACTS }
                                        )
                                        AppTab.WEATHER -> WeatherScreen(onOpenMap = { selectedTab = AppTab.MAP })
                                        AppTab.EARTHQUAKE -> EarthquakeScreen()
                                        AppTab.CONTACTS -> ContactsScreen()
                                        AppTab.MAP -> LiveMapScreen()
                                        AppTab.SOS -> SosScreen(
                                            onBack = { selectedTab = AppTab.HOME },
                                            onManageContacts = { selectedTab = AppTab.CONTACTS }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

object RokkhaColors {
    val Background = Color(0xFFF4F9FD)
    val Panel = Color(0xFFFFFFFF)
    val Primary = Color(0xFF087F70)
    val Cyan = Color(0xFF29A8D8)
    val Text = Color(0xFF15324B)
    val Muted = Color(0xFF637B8C)
    val White = Color(0xFF172B43)
}
