package com.rokkha.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokkha.app.RokkhaColors

@Composable
fun HomeScreen(
    onOpenSos: () -> Unit = {},
    onOpenWeather: () -> Unit = {},
    onOpenEarthquake: () -> Unit = {},
    onOpenContacts: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxSize().background(RokkhaColors.Background)
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        Text("রক্ষা", color = RokkhaColors.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("নিরাপদ থাকুন, প্রস্তুত থাকুন", color = RokkhaColors.Muted, fontSize = 14.sp)
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onOpenSos, modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD92D49))
        ) {
            Icon(Icons.Filled.Emergency, null, tint = Color.White, modifier = Modifier.size(23.dp))
            Spacer(Modifier.width(10.dp))
            Text("জরুরি SOS", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(18.dp))
        Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFEAF5F5), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.WifiOff, null, tint = RokkhaColors.Primary, modifier = Modifier.size(25.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("অফলাইনেও প্রস্তুত", color = RokkhaColors.Text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("সংরক্ষিত জরুরি যোগাযোগ অফলাইনেও পাওয়া যাবে। নতুন আবহাওয়া ও ভূমিকম্পের তথ্যের জন্য ইন্টারনেট প্রয়োজন।",
                        color = RokkhaColors.Muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("জরুরি তথ্য ও সুবিধা", color = RokkhaColors.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        FeatureCard("আবহাওয়া", "বর্তমান তাপমাত্রা, ঘণ্টাভিত্তিক ও ৭ দিনের পূর্বাভাস, বৃষ্টি ও বাতাসের তথ্য।", "লাইভ পূর্বাভাস দেখতে খুলুন", Icons.Filled.Cloud, onOpenWeather)
        FeatureCard("সাম্প্রতিক ভূমিকম্প", "বিশ্বের সদ্য রিপোর্ট হওয়া ভূমিকম্পের স্থান, মাত্রা, গভীরতা ও সময়।", "USGS লাইভ ফিড", Icons.Filled.Public, onOpenEarthquake)
        FeatureCard("জরুরি যোগাযোগ", "সর্বোচ্চ ৫টি নম্বর যোগ, সম্পাদনা ও মুছে ফেলুন।", "ফোনেই সংরক্ষিত থাকবে", Icons.Filled.Contacts, onOpenContacts)
        FeatureCard("জরুরি SOS", "GPS অবস্থানসহ SMS তৈরি করুন; পাঠানোর আগে SMS অ্যাপে নিজে Send চাপুন।", "আপনার নিশ্চিতকরণ ছাড়া SMS যাবে না", Icons.Filled.Emergency, onOpenSos)
        Spacer(Modifier.height(12.dp))
        Text("রক্ষা সরকারি দুর্যোগ সতর্কবার্তার বিকল্প নয়। জরুরি পরিস্থিতিতে স্থানীয় কর্তৃপক্ষের নির্দেশনা অনুসরণ করুন।",
            color = RokkhaColors.Muted, fontSize = 12.sp, lineHeight = 18.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
    }
}

@Composable
private fun FeatureCard(title: String, description: String, note: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(bottom = 11.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(48.dp).background(Color(0xFFEAF5F5), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = RokkhaColors.Primary, modifier = Modifier.size(27.dp))
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = RokkhaColors.Text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text(description, color = RokkhaColors.Muted, fontSize = 13.sp, lineHeight = 19.sp)
                Spacer(Modifier.height(7.dp))
                Text(note, color = RokkhaColors.Primary, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
}
