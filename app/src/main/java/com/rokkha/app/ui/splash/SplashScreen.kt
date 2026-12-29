package com.rokkha.app.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SplashScreen() {
    Box(
        Modifier.fillMaxSize().background(Color(0xFFF6F9FD)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(66.dp).background(Color(0xFFE2F5F3), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(22.dp).background(Color(0xFF078A83), CircleShape))
            }
            Spacer(Modifier.height(20.dp))
            Text("রক্ষা", color = Color(0xFF172B43), fontSize = 38.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text("নিরাপদ থাকুন, প্রস্তুত থাকুন", color = Color(0xFF64758B), fontSize = 15.sp)
            Spacer(Modifier.height(34.dp))
            Box(Modifier.width(112.dp).height(4.dp).background(Color(0xFFDDE7EF), CircleShape)) {
                Box(Modifier.fillMaxWidth(0.45f).fillMaxHeight().background(Color(0xFF078A83), CircleShape))
            }
        }
    }
}
