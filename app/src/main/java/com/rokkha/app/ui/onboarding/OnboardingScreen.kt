package com.rokkha.app.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokkha.app.R
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val title: String,
    val description: String,
    val illustration: Int,
    val imageDescription: String
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = listOf(
        OnboardingPage("পরিবারের নিরাপত্তা, একসাথে", "প্রয়োজনীয় সতর্কতা ও প্রস্তুতির তথ্য হাতের কাছেই রাখুন।", R.drawable.onboarding_weather, "সুরক্ষার প্রতীকের নিচে একসঙ্গে থাকা পরিবার"),
        OnboardingPage("ঝুঁকি সম্পর্কে আগে জানুন", "জেলার আবহাওয়া, বৃষ্টির রাডার ও বিশ্বজুড়ে রিপোর্ট হওয়া ভূমিকম্প পর্যবেক্ষণ করুন।", R.drawable.onboarding_quake, "জরুরি সতর্কতা ও কম্পনের প্রতীক"),
        OnboardingPage("বিপদে দ্রুত SOS পাঠান", "আপনার অবস্থানসহ জরুরি বার্তা তৈরি করুন। পাঠানোর আগে বার্তাটি আপনি নিজেই পাঠাবেন।", R.drawable.onboarding_sos, "SOS ও জরুরি সহায়তার চিত্র")
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF6F9FD))
            .systemBarsPadding().padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth().height(38.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
            Text("এড়িয়ে যান", color = Color(0xFF64758B), fontSize = 14.sp,
                modifier = Modifier.clip(RoundedCornerShape(20.dp)).clickable { onFinish() }.padding(horizontal = 12.dp, vertical = 7.dp))
        }
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f).fillMaxWidth()) { index ->
            val item = pages[index]
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(26.dp)).background(Color.White)) {
                Image(
                    painter = painterResource(item.illustration),
                    contentDescription = item.imageDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(0.70f).align(Alignment.TopCenter)
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .background(Color.White).padding(horizontal = 22.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(item.title, color = Color(0xFF172B43), fontSize = 24.sp,
                        lineHeight = 32.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(9.dp))
                    Text(item.description, color = Color(0xFF64758B), fontSize = 14.sp,
                        lineHeight = 22.sp, textAlign = TextAlign.Center)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            pages.indices.forEach { index ->
                Box(Modifier.width(if (pagerState.currentPage == index) 24.dp else 7.dp)
                    .height(7.dp).clip(CircleShape)
                    .background(if (pagerState.currentPage == index) Color(0xFF078A83) else Color(0xFFD5DFE9)))
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (pagerState.currentPage < pages.lastIndex) scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                else onFinish()
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF078A83), contentColor = Color.White)
        ) {
            Text(if (pagerState.currentPage == pages.lastIndex) "রক্ষা ব্যবহার শুরু করুন" else "পরবর্তী",
                fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
