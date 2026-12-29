// Main entry: splash, first-run onboarding, and a temporary post-onboarding landing state.
package com.rokkha.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import com.rokkha.app.ui.onboarding.OnboardingScreen
import com.rokkha.app.ui.splash.SplashScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val ComponentActivity.dataStore by preferencesDataStore(name = "rokkha_settings")
private val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var showSplash by remember { mutableStateOf(true) }
            var onboardingDone by remember { mutableStateOf<Boolean?>(null) }
            LaunchedEffect(Unit) {
                onboardingDone = dataStore.data.first()[ONBOARDING_DONE] ?: false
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
                            }
                        })
                        else -> Box(
                            Modifier.fillMaxSize().background(
                                Brush.verticalGradient(listOf(RokkhaColors.Background, RokkhaColors.Panel))
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("রক্ষা", color = RokkhaColors.Cyan, fontSize = 36.sp)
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
