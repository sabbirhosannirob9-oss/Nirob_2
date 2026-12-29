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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokkha.app.R
import com.rokkha.app.RokkhaColors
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
        OnboardingPage(
            title = "পরিবারের নিরাপত্তা, একসাথে",
            description = "প্রয়োজনীয় সতর্কতা ও প্রস্তুতির তথ্য হাতের কাছেই রাখুন।",
            illustration = R.drawable.onboarding_weather,
            imageDescription = "সুরক্ষার প্রতীকের নিচে একসঙ্গে থাকা পরিবার"
        ),
        OnboardingPage(
            title = "ঝুঁকি সম্পর্কে আগে জানুন",
            description = "আবহাওয়ার ঝুঁকি দেখুন এবং ফোনের সেন্সরে অস্বাভাবিক কম্পন শনাক্ত হলে সতর্কতা পান।",
            illustration = R.drawable.onboarding_quake,
            imageDescription = "জরুরি সতর্কতা ও কম্পনের প্রতীক"
        ),
        OnboardingPage(
            title = "বিপদে দ্রুত SOS পাঠান",
            description = "আপনার অবস্থানসহ জরুরি বার্তা তৈরি করুন। পাঠানোর আগে বার্তাটি আপনি নিজেই পাঠাবেন।",
            illustration = R.drawable.onboarding_sos,
            imageDescription = "SOS ও জরুরি সহায়তার চিত্র"
        )
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFF))
            .systemBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(38.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "এড়িয়ে যান",
                color = Color(0xFF52627A),
                fontSize = 14.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onFinish() }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            userScrollEnabled = true
        ) { index ->
            val item = pages[index]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(28.dp))
            ) {
                Image(
                    painter = painterResource(item.illustration),
                    contentDescription = item.imageDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.48f to Color.Transparent,
                                    1.0f to Color(0xD9001538)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.title,
                        color = Color.White,
                        fontSize = 25.sp,
                        lineHeight = 33.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = item.description,
                        color = Color(0xFFF0F5FF),
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            pages.indices.forEach { index ->
                Box(
                    modifier = Modifier
                        .width(if (pagerState.currentPage == index) 24.dp else 7.dp)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (pagerState.currentPage == index) Color(0xFF245CE8)
                            else Color(0xFFD0D8E8)
                        )
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (pagerState.currentPage < pages.lastIndex) {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                } else {
                    onFinish()
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(17.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF245CE8),
                contentColor = Color.White
            )
        ) {
            Text(
                text = if (pagerState.currentPage == pages.lastIndex) "রক্ষা ব্যবহার শুরু করুন" else "পরবর্তী",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
