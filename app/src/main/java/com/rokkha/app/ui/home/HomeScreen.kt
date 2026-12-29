// Bengali home dashboard for the five scoped Rokkha V1 capabilities.
package com.rokkha.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokkha.app.RokkhaColors

@Composable
fun HomeScreen(onOpenSos: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF061A35), Color(0xFF020B19))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text("রক্ষা", color = RokkhaColors.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("নিরাপদ থাকুন, প্রস্তুত থাকুন", color = Color(0xFF9BB8D0), fontSize = 14.sp)
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onOpenSos,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE52343))
        ) {
            Icon(Icons.Filled.Emergency, null, tint = Color.White, modifier = Modifier.size(23.dp))
            Spacer(Modifier.width(10.dp))
            Text("জরুরি SOS", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF102B48),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.WifiOff, null, tint = RokkhaColors.Cyan, modifier = Modifier.size(25.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("অফলাইনেও প্রস্তুত", color = RokkhaColors.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("সংরক্ষিত তথ্য ইন্টারনেট ছাড়াও দেখা যাবে। নতুন আবহাওয়ার তথ্যের জন্য ইন্টারনেট প্রয়োজন।",
                        color = Color(0xFFB8CDE0), fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("জরুরি সুবিধা", color = RokkhaColors.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        FeatureCard(
            title = "আবহাওয়া ও দুর্যোগ সতর্কতা",
            description = "আপনার অবস্থান অনুযায়ী আবহাওয়ার পূর্বাভাস ও নির্ধারিত ঝুঁকির সংকেত।",
            note = "নতুন তথ্য পেতে ইন্টারনেট প্রয়োজন",
            icon = { Icon(Icons.Filled.Cloud, null, tint = RokkhaColors.Cyan, modifier = Modifier.size(28.dp)) }
        )
        FeatureCard(
            title = "কম্পন শনাক্তকরণ",
            description = "সুরক্ষা চালু থাকলে ব্যাকগ্রাউন্ডেও ফোনের অ্যাক্সিলেরোমিটারের অস্বাভাবিক নড়াচড়া পর্যবেক্ষণ।",
            note = "ফোনের নড়াচড়া ভূমিকম্পের নিশ্চিত প্রমাণ নয়",
            icon = { Icon(Icons.Filled.Sensors, null, tint = Color(0xFFFF657A), modifier = Modifier.size(28.dp)) }
        )
        FeatureCard(
            title = "জরুরি SOS",
            description = "GPS অবস্থানসহ বার্তা তৈরি হবে; SMS অ্যাপে গিয়ে আপনাকেই Send চাপতে হবে।",
            note = "আপনার নিশ্চিতকরণ ছাড়া SMS পাঠানো হবে না",
            icon = { Icon(Icons.Filled.Emergency, null, tint = Color(0xFFFF405B), modifier = Modifier.size(28.dp)) }
        )
        FeatureCard(
            title = "জরুরি যোগাযোগ",
            description = "সর্বোচ্চ ৫টি জরুরি নম্বর অগ্রাধিকার অনুযায়ী সংরক্ষণ করুন।",
            note = "তথ্য এই ফোনেই সংরক্ষিত থাকবে",
            icon = { Icon(Icons.Filled.Contacts, null, tint = RokkhaColors.Cyan, modifier = Modifier.size(28.dp)) }
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "সতর্কতা: রক্ষা সরকারি দুর্যোগ সতর্কবার্তার বিকল্প নয়। জরুরি পরিস্থিতিতে স্থানীয় কর্তৃপক্ষের নির্দেশনা অনুসরণ করুন।",
            color = Color(0xFF91A9BF), fontSize = 12.sp, lineHeight = 18.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
        )
    }
}

@Composable
private fun FeatureCard(
    title: String,
    description: String,
    note: String,
    icon: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0A2039),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.Top) {
            Box(
                Modifier.size(48.dp).background(Color(0xFF123451), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) { icon() }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = RokkhaColors.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text(description, color = Color(0xFFB8CDE0), fontSize = 13.sp, lineHeight = 19.sp)
                Spacer(Modifier.height(7.dp))
                Text(note, color = RokkhaColors.Cyan, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
}
