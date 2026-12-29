package com.rokkha.app.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokkha.app.R

@Composable
fun SplashScreen() {
    Box(Modifier.fillMaxSize().background(Color(0xFFF5FAFF)), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxWidth().fillMaxHeight(0.48f).align(Alignment.TopCenter)
            .background(Brush.verticalGradient(listOf(Color(0xFFDDF7F1), Color(0xFFF5FAFF)))))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(R.drawable.ic_launcher_foreground), null, Modifier.size(124.dp))
            Spacer(Modifier.height(18.dp))
            Text("রক্ষা", color = Color(0xFF15324B), fontSize = 38.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            Text("বাংলাদেশ দুর্যোগ ও ভূমিকম্প পর্যবেক্ষণ", color = Color(0xFF58748A), fontSize = 14.sp)
            Spacer(Modifier.height(30.dp))
            Box(Modifier.width(112.dp).height(5.dp).clip(CircleShape).background(Color(0xFFD9E8EE))) {
                Box(Modifier.fillMaxWidth(0.58f).fillMaxHeight().clip(CircleShape).background(Color(0xFF078A83)))
            }
        }
    }
}
