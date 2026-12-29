package com.rokkha.app.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
            title = "বিপদের আগে প্রস্তুত থাকুন",
            description = "আপনার এলাকার আবহাওয়া ও সম্ভাব্য ঝুঁকির তথ্য সহজেই দেখুন।",
            illustration = R.drawable.onboarding_weather,
            imageDescription = "আবহাওয়া ও দুর্যোগ সতর্কতার চিত্র"
        ),
        OnboardingPage(
            title = "অস্বাভাবিক কম্পনে সতর্কতা",
            description = "অনুমতি দিলে ফোনের সেন্সর ব্যাকগ্রাউন্ডেও নড়াচড়া পর্যবেক্ষণ করবে। এটি ভূমিকম্প নিশ্চিত করে না।",
            illustration = R.drawable.onboarding_quake,
            imageDescription = "কম্পন পর্যবেক্ষণের চিত্র"
        ),
        OnboardingPage(
            title = "জরুরিতে SOS পাঠান",
            description = "আপনার অবস্থানসহ জরুরি বার্তা তৈরি করে পরিচিতদের কাছে পাঠাতে পারবেন। পাঠানোর আগে আপনি নিজেই নিশ্চিত করবেন।",
            illustration = R.drawable.onboarding_sos,
            imageDescription = "জরুরি SOS সহায়তার চিত্র"
        )
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val page = pages[pagerState.currentPage]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF061326))
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "এড়িয়ে যান",
                color = Color(0xFF9CB4C8),
                fontSize = 14.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF10243A))
                    .clickableNoRipple { onFinish() }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            userScrollEnabled = true
        ) { index ->
            val item = pages[index]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(item.illustration),
                    contentDescription = item.imageDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 4.dp, vertical = 12.dp)
                )
                Spacer(Modifier.height(26.dp))
                Text(
                    text = item.title,
                    color = Color.White,
                    fontSize = 26.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = item.description,
                    color = Color(0xFFB8C9D9),
                    fontSize = 15.sp,
                    lineHeight = 25.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Spacer(Modifier.height(30.dp))
            }
        }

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
                            if (pagerState.currentPage == index) RokkhaColors.Cyan
                            else Color(0xFF40546A)
                        )
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                if (pagerState.currentPage < pages.lastIndex) {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                } else {
                    onFinish()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RokkhaColors.Cyan,
                contentColor = Color(0xFF001827)
            )
        ) {
            Text(
                text = if (pagerState.currentPage == pages.lastIndex) "রক্ষা ব্যবহার শুরু করুন" else "পরবর্তী",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
    androidx.compose.foundation.clickable(onClick = onClick)
