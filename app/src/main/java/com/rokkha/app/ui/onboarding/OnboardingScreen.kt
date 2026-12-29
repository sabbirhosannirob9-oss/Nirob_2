// Three-page Bengali onboarding with swipe navigation and first-run completion.
package com.rokkha.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokkha.app.RokkhaColors
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val title: String, val accent: String, val description: String,
    val bullets: List<String>, val illustration: Int
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = remember {
        listOf(
            OnboardingPage("বিপদ আগে জানুন", "সতর্ক থাকুন",
                "আবহাওয়া ও সম্ভাব্য ঝুঁকির পূর্বাভাস আপনার অবস্থান অনুযায়ী দেখুন।",
                listOf("আবহাওয়ার পূর্বাভাস", "ঝুঁকির সতর্কতা", "শেষ সংরক্ষিত তথ্য"), 0),
            OnboardingPage("কম্পনেই সতর্ক হোন", "সচেতন থাকুন",
                "অ্যাপ খোলা থাকা অবস্থায় ফোনের নড়াচড়া অস্বাভাবিক হলে সতর্ক সংকেত পাবেন।",
                listOf("ফোনের কম্পন পর্যবেক্ষণ", "বাতিলযোগ্য সতর্কতা", "এটি ভূমিকম্প নিশ্চিত করে না"), 1),
            OnboardingPage("জরুরি সহায়তা পান", "প্রস্তুত থাকুন",
                "SOS বার্তায় আপনার অবস্থান যোগ করে নির্বাচিত জরুরি যোগাযোগে পাঠাতে পারবেন।",
                listOf("এক ট্যাপে SOS প্রস্তুত", "সর্বোচ্চ ৫ জরুরি যোগাযোগ", "পাঠানোর আগে আপনার অনুমতি"), 2)
        )
    }
    val pager = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF061A35), Color(0xFF020B19), Color(0xFF04162B)))
        ).padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text("${pager.currentPage + 1} / 3", color = RokkhaColors.Cyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        HorizontalPager(state = pager, modifier = Modifier.weight(1f).fillMaxWidth()) { index ->
            val page = pages[index]
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(16.dp))
                Text(page.title, color = RokkhaColors.White, fontSize = 27.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(page.accent, color = RokkhaColors.Cyan, fontSize = 25.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text(page.description, color = RokkhaColors.White, fontSize = 15.sp, lineHeight = 23.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(18.dp))
                OnboardingIllustration(index, Modifier.fillMaxWidth().weight(1f))
                Spacer(Modifier.height(14.dp))
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(Color(0xCC071A2D)).padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    page.bullets.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 5.dp)) {
                            Icon(Icons.Filled.CheckCircle, null, tint = RokkhaColors.Cyan, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(item, color = RokkhaColors.White, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(3) { index ->
                Box(
                    Modifier.size(if (pager.currentPage == index) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (pager.currentPage == index) RokkhaColors.Cyan else Color(0xFF47617E))
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                if (pager.currentPage < 2) scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                else onFinish()
            },
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RokkhaColors.Cyan, contentColor = Color(0xFF001626))
        ) {
            Text(if (pager.currentPage == 2) "শুরু করি" else "পরবর্তী", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.ArrowForward, contentDescription = null)
        }
    }
}

@Composable
private fun OnboardingIllustration(index: Int, modifier: Modifier = Modifier) {
    val icon = when (index) {
        0 -> Icons.Filled.Cloud
        1 -> Icons.Filled.Sensors
        else -> Icons.Filled.Emergency
    }
    val glow = when (index) {
        0 -> Color(0xFF138BFF)
        1 -> Color(0xFFFF3B58)
        else -> Color(0xFF00D9D0)
    }
    Box(
        modifier.clip(RoundedCornerShape(24.dp)).background(
            Brush.verticalGradient(listOf(glow.copy(alpha = 0.28f), Color(0xFF071A31), Color(0xFF020A17)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(174.dp).clip(CircleShape)
            .background(Brush.radialGradient(listOf(glow.copy(alpha = 0.35f), Color.Transparent))))
        Icon(icon, contentDescription = null, tint = glow, modifier = Modifier.size(118.dp))
        if (index == 2) {
            Surface(Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp),
                shape = RoundedCornerShape(28.dp), color = Color(0xFFE92342)) {
                Text("SOS", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 30.dp, vertical = 9.dp))
            }
        }
    }
}
