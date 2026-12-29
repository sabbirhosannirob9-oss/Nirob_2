package com.rokkha.app.ui.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Air
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokkha.app.data.weather.WeatherRepository
import com.rokkha.app.data.weather.WeatherResult
import com.rokkha.app.data.db.AppDatabase
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import com.rokkha.app.util.LocationHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF172B43)
private val Teal = Color(0xFF078A83)
private val Muted = Color(0xFF64758B)

@Composable
fun WeatherScreen(onOpenMap: () -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationHelper = remember(context) { LocationHelper(context) }
    val repository = remember { WeatherRepository() }
    val database = remember(context) { AppDatabase.getInstance(context) }
    var result by remember { mutableStateOf<WeatherResult?>(null) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("আপনার এলাকার আবহাওয়ার তথ্য আনতে রিফ্রেশ চাপুন।") }

    fun refresh() {
        if (loading) return
        scope.launch {
            loading = true
            message = "আবহাওয়ার তথ্য আনা হচ্ছে…"
            val location = if (locationHelper.hasLocationPermission()) locationHelper.getLocation() else null
            if (location == null) {
                message = "অবস্থান পাওয়া যায়নি। Location permission চালু করে আবার চেষ্টা করুন।"
                loading = false
                return@launch
            }
            when (val response = repository.fetchForecast(location.latitude, location.longitude)) {
                is WeatherResult.Success -> { result = response; message = "সর্বশেষ আপডেট: এখন" }
                is WeatherResult.Failure -> message = response.message
            }
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        val cached = runCatching { database.weatherCacheDao().getLatest() }.getOrNull()
        if (cached != null) {
            val parsed = runCatching { Json { ignoreUnknownKeys = true }.decodeFromString<com.rokkha.app.data.weather.WeatherResponse>(cached.responseJson) }.getOrNull()
            if (parsed != null) {
                result = WeatherResult.Success(parsed)
                message = "শেষ সংরক্ষিত আবহাওয়ার তথ্য দেখানো হচ্ছে"
            }
        }
        refresh()
    }
    val weather = (result as? WeatherResult.Success)?.forecast
    val current = weather?.current
    val daily = weather?.daily
    val hourly = weather?.hourly
    val code = current?.weatherCode ?: -1
    val condition = weatherLabel(code)
    val temperature = current?.temperatureC?.toInt()?.toString()?.plus("°") ?: "--"
    val high = daily?.temperatureMaxC?.firstOrNull()?.toInt()?.toString() ?: "--"
    val low = daily?.temperatureMinC?.firstOrNull()?.toInt()?.toString() ?: "--"

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF6F9FD)),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("আবহাওয়া", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, tint = Teal, modifier = Modifier.size(16.dp))
                        Text("আপনার বর্তমান অবস্থান", color = Muted, fontSize = 12.sp)
                    }
                }
                IconButton(onClick = { refresh() }, enabled = !loading) {
                    if (loading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Default.Refresh, "আপডেট", tint = Teal)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5F4))) {
                Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(weatherIcon(code), null, tint = Teal, modifier = Modifier.size(54.dp))
                    Text(temperature, color = Ink, fontSize = 58.sp, fontWeight = FontWeight.Light)
                    Text(condition, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text("অনুভূত হচ্ছে ${current?.apparentTemperatureC?.toInt()?.toString()?.plus("°") ?: "--"}", color = Muted)
                    Spacer(Modifier.height(12.dp))
                    Text("সর্বোচ্চ $high°   •   সর্বনিম্ন $low°", color = Ink, fontWeight = FontWeight.Medium)
                }
            }
        }
        if (message.isNotBlank()) item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4E5))) {
                Text(message, Modifier.padding(14.dp), color = Color(0xFF855A16))
            }
        }
        item {
            Card(onClick = onOpenMap, colors = CardDefaults.cardColors(containerColor = Color(0xFFE4F2FF)), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = Color(0xFF2676B8))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) { Text("বাংলাদেশের ৬৪ জেলার মানচিত্র", color = Ink, fontWeight = FontWeight.Bold); Text("জেলা নির্বাচন, স্থানীয় পূর্বাভাস ও বৃষ্টির রাডার", color = Muted, fontSize = 11.sp) }
                    Text("খুলুন  ›", color = Color(0xFF2676B8), fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Text("আজকের বিস্তারিত", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WeatherMetric("আর্দ্রতা", "${current?.humidityPercent ?: "--"}%", Icons.Default.WaterDrop, Modifier.weight(1f))
                WeatherMetric("বাতাস", "${current?.windSpeedKmh?.toInt() ?: "--"} কিমি/ঘণ্টা", Icons.Default.Air, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WeatherMetric("বায়ুচাপ", "${current?.pressureHpa?.toInt() ?: "--"} hPa", Icons.Default.Cloud, Modifier.weight(1f))
                WeatherMetric("UV Index", current?.uvIndex?.let { String.format(Locale.US, "%.1f", it) } ?: "--", Icons.Default.Cloud, Modifier.weight(1f))
            }
        }
        item { Text("মাটির আর্দ্রতা · স্তরভিত্তিক", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        item {
            val h = hourly
            fun pct(values: List<Double?>?) = values?.firstOrNull()?.let { "${(it * 100).toInt()}%" } ?: "--"
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    WeatherMetric("০–৭ সেমি", pct(h?.soilMoisture0To7), Icons.Default.WaterDrop, Modifier.weight(1f))
                    WeatherMetric("৭–২৮ সেমি", pct(h?.soilMoisture7To28), Icons.Default.WaterDrop, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    WeatherMetric("২৮–১০০ সেমি", pct(h?.soilMoisture28To100), Icons.Default.WaterDrop, Modifier.weight(1f))
                    WeatherMetric("১০০–২৫৫ সেমি", pct(h?.soilMoisture100To255), Icons.Default.WaterDrop, Modifier.weight(1f))
                }
            }
            Text("এগুলো মডেলভিত্তিক মাটির আর্দ্রতার স্তর; ভূতাত্ত্বিক শিলাস্তর বা ভূমিকম্পের ফোকাল গভীরতা নয়।", color = Muted, fontSize = 10.sp)
        }
        item { Text("ঘণ্টাভিত্তিক পূর্বাভাস", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        item {
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(hourly?.time?.take(24) ?: emptyList()) { index, time ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(13.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(time.takeLast(5), color = Muted, fontSize = 12.sp)
                            Icon(Icons.Default.CloudQueue, null, tint = Teal, modifier = Modifier.padding(vertical = 8.dp))
                            Text("${hourly?.temperatureC?.getOrNull(index)?.toInt() ?: "--"}°", color = Ink, fontWeight = FontWeight.Bold)
                            Text("${hourly?.precipitationProbability?.getOrNull(index) ?: 0}%", color = Muted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        item { Text("সূর্যোদয় ও সূর্যাস্ত", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        item {
            val sunrise = daily?.sunrise?.firstOrNull()?.substringAfter("T") ?: "--"
            val sunset = daily?.sunset?.firstOrNull()?.substringAfter("T") ?: "--"
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WeatherMetric("সূর্যোদয়", sunrise, Icons.Default.Cloud, Modifier.weight(1f))
                WeatherMetric("সূর্যাস্ত", sunset, Icons.Default.Cloud, Modifier.weight(1f))
            }
        }
        item { Text("৭ দিনের পূর্বাভাস", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        itemsIndexed(daily?.time ?: emptyList()) { index, day ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(15.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (index == 0) "আজ" else day, color = Ink, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    Icon(Icons.Default.Cloud, null, tint = Teal)
                    Spacer(Modifier.width(14.dp))
                    Text("${daily?.temperatureMaxC?.getOrNull(index)?.toInt() ?: "--"}° / ${daily?.temperatureMinC?.getOrNull(index)?.toInt() ?: "--"}°", color = Ink)
                }
            }
        }
        item {
            Text("তথ্যসূত্র: Open-Meteo পূর্বাভাস। এটি সরকারি দুর্যোগ সতর্কবার্তার বিকল্প নয়।",
                color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun WeatherMetric(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, null, tint = Teal)
            Text(title, color = Muted, fontSize = 12.sp)
            Text(value, color = Ink, fontWeight = FontWeight.Bold)
        }
    }
}

private fun weatherLabel(code: Int): String = when (code) {
    0 -> "পরিষ্কার আকাশ"
    1, 2 -> "আংশিক মেঘলা"
    3 -> "মেঘলা"
    45, 48 -> "কুয়াশা"
    51, 53, 55, 56, 57 -> "গুঁড়ি গুঁড়ি বৃষ্টি"
    61, 63, 65, 66, 67 -> "বৃষ্টি"
    71, 73, 75, 77 -> "তুষারপাত"
    80, 81, 82 -> "বৃষ্টির ঝাপটা"
    95, 96, 99 -> "বজ্রসহ বৃষ্টি"
    else -> "তথ্য পাওয়া যায়নি"
}

private fun weatherIcon(code: Int) = when (code) {
    0 -> Icons.Default.CloudQueue
    1, 2, 3 -> Icons.Default.Cloud
    else -> Icons.Default.WaterDrop
}
