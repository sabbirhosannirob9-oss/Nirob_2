// Branded splash screen. Use a plain VectorDrawable here: AdaptiveIconDrawable is not
// supported by Compose painterResource on older Android versions (including Android 10).
package com.rokkha.app.ui.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokkha.app.R

@Composable
fun SplashScreen() {
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF061A35), Color(0xFF020B19), Color(0xFF061A35)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(154.dp)
                    .shadow(24.dp, RoundedCornerShape(34.dp))
                    .background(Color(0xFF0B2540), RoundedCornerShape(34.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = "রক্ষা অ্যাপের প্রতীক",
                    modifier = Modifier.fillMaxSize().padding(8.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
            Text("রক্ষা", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("নিরাপদ থাকুন, প্রস্তুত থাকুন", color = Color(0xFFBBD5E8), fontSize = 15.sp)
            Spacer(Modifier.height(54.dp))
            Box(Modifier.width(150.dp).height(3.dp).background(Color(0xFF0D3654), RoundedCornerShape(50))) {
                Box(Modifier.fillMaxWidth(0.42f).fillMaxHeight().background(Color(0xFF00E5D4), RoundedCornerShape(50)))
            }
        }
    }
}
