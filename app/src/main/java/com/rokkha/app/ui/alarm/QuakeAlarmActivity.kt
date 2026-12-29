// Placeholder alarm Activity; the full cancelable vibration warning is implemented in the detector step.
package com.rokkha.app.ui.alarm

import android.app.Activity
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class QuakeAlarmActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Box(Modifier.fillMaxSize().background(Color(0xFF071326)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text("কম্পন অনুভূত হয়েছে", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text("এটি ভূমিকম্পের নিশ্চিত প্রমাণ নয়। আশপাশের নড়াচড়া থেকেও সতর্কতা আসতে পারে।",
                        color = Color(0xFFB9C9D9), fontSize = 15.sp)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { finish() }, shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00DCD2))) {
                        Text("বুঝেছি", color = Color(0xFF001626), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
