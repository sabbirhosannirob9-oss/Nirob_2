package com.rokkha.app.ui.map

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.rokkha.app.data.weather.WeatherRepository
import com.rokkha.app.data.weather.WeatherResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URL
import java.util.concurrent.TimeUnit

private data class DistrictShape(val name: String, val division: String, val rings: List<List<Pair<Double, Double>>>, val lat: Double, val lon: Double)

@Composable
fun LiveMapScreen() {
    val context = LocalContext.current
    var districts by remember { mutableStateOf<List<DistrictShape>>(emptyList()) }
    var selected by remember { mutableStateOf("Dhaka") }
    var districtLoading by remember { mutableStateOf(true) }
    var temperature by remember { mutableStateOf("--") }
    var districtStatus by remember { mutableStateOf("জেলার আবহাওয়া আনতে অপেক্ষা করুন") }
    var radarBitmap by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    var radarFrames by remember { mutableStateOf<List<Pair<Long, String>>>(emptyList()) }
    var frameIndex by remember { mutableIntStateOf(0) }
    var radarLoading by remember { mutableStateOf(false) }
    var radarStatus by remember { mutableStateOf("রাডার তথ্য লোড হচ্ছে") }
    var mode by remember { mutableStateOf("জেলা মানচিত্র") }

    LaunchedEffect(Unit) {
        districtLoading = true
        districts = withContext(Dispatchers.IO) {
            runCatching {
                val text = context.assets.open("bangladesh_districts.geojson").bufferedReader().use { it.readText() }
                val root = Json.parseToJsonElement(text).jsonObject
                root["features"]!!.jsonArray.mapNotNull { f ->
                    val obj = f.jsonObject
                    val props = obj["properties"]!!.jsonObject
                    val name = props["ADM2_EN"]?.jsonPrimitive?.content ?: return@mapNotNull null
                    val division = props["ADM1_EN"]?.jsonPrimitive?.content ?: ""
                    val coords = obj["geometry"]!!.jsonObject["coordinates"]!!.jsonArray
                    val rings = mutableListOf<List<Pair<Double, Double>>>()
                    fun collect(value: JsonElement) {
                        if (value is JsonArray && value.firstOrNull() is JsonPrimitive) {
                            if (value.size >= 2) {
                                val lon = value[0].jsonPrimitive.doubleOrNull
                                val lat = value[1].jsonPrimitive.doubleOrNull
                                if (lon != null && lat != null) points.add(lon to lat)
                            }
                        } else if (value is JsonArray) value.forEach { collect(it) }
                    }
                    val points = mutableListOf<Pair<Double, Double>>()
                    collect(coords)
                    // Keep boundaries lightweight: simplify by sampling the source coordinate stream.
                    val simplified = points.filterIndexed { index, _ -> index % 3 == 0 }
                    if (simplified.size < 3) return@mapNotNull null
                    rings.add(simplified)
                    DistrictShape(name, division, rings, simplified.map { it.second }.average(), simplified.map { it.first }.average())
                }
            }.getOrElse { emptyList() }
        }
        districtLoading = false
    }

    LaunchedEffect(selected) {
        val district = districts.firstOrNull { it.name == selected } ?: return@LaunchedEffect
        districtStatus = "জেলার বর্তমান পূর্বাভাস আনা হচ্ছে…"
        when (val result = WeatherRepository().fetchForecast(district.lat, district.lon)) {
            is WeatherResult.Success -> {
                temperature = result.forecast.current?.temperatureC?.let { "${it.toInt()}°C" } ?: "--"
                districtStatus = "Open-Meteo পূর্বাভাস · ${district.division} বিভাগ"
            }
            is WeatherResult.Failure -> districtStatus = result.message
        }
    }

    LaunchedEffect(mode, frameIndex) {
        if (mode != "বৃষ্টির রাডার") return@LaunchedEffect
        radarLoading = true
        radarStatus = "রাডার ফ্রেম লোড হচ্ছে…"
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val client = OkHttpClient.Builder().callTimeout(15, TimeUnit.SECONDS).build()
                val jsonRequest = Request.Builder().url("https://api.rainviewer.com/public/weather-maps.json").build()
                val root = client.newCall(jsonRequest).execute().use { response ->
                    if (!response.isSuccessful) error("রাডার সার্ভার সাড়া দেয়নি")
                    Json.parseToJsonElement(response.body?.string().orEmpty()).jsonObject
                }
                val host = root["host"]!!.jsonPrimitive.content
                val frames = root["radar"]!!.jsonObject["past"]!!.jsonArray.map {
                    it.jsonObject["time"]!!.jsonPrimitive.long to it.jsonObject["path"]!!.jsonPrimitive.content
                }
                val frame = frames.getOrNull(frameIndex.coerceIn(0, frames.lastIndex)) ?: frames.last()
                val url = "$host${frame.second}/256/4/23.685/90.356/2/1_1.png"
                val bitmap = URL(url).openStream().use { BitmapFactory.decodeStream(it) }
                    ?: error("রাডার ছবি পাওয়া যায়নি")
                Triple(bitmap, frames, frame.first)
            }
        }
        result.onSuccess { (bitmap, frames, time) ->
            radarBitmap = bitmap.asImageBitmap()
            radarFrames = frames
            radarStatus = "রাডার ফ্রেম: " + java.text.SimpleDateFormat("dd MMM, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(time * 1000))
        }.onFailure { radarStatus = it.message ?: "রাডার ডেটা পাওয়া যায়নি" }
        radarLoading = false
    }

    Column(Modifier.fillMaxSize().background(Color(0xFFF4F9FD)).padding(16.dp)) {
        Text("বাংলাদেশ লাইভ মানচিত্র", color = Color(0xFF15324B), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("জেলা সীমানা, স্থানীয় পূর্বাভাস ও বৃষ্টির রাডার", color = Color(0xFF637B8C), fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("জেলা মানচিত্র", "বৃষ্টির রাডার").forEach { tab ->
                FilterChip(selected = mode == tab, onClick = { mode = tab }, label = { Text(tab) })
            }
        }
        if (mode == "জেলা মানচিত্র") {
            Spacer(Modifier.height(8.dp))
            if (districtLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (districts.isNotEmpty()) {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                    Canvas(Modifier.fillMaxWidth().height(300.dp).padding(12.dp)) {
                        val minLon = 88.0; val maxLon = 92.8; val minLat = 20.5; val maxLat = 26.7
                        val sx = size.width / (maxLon - minLon)
                        val sy = size.height / (maxLat - minLat)
                        districts.forEachIndexed { index, district ->
                            val path = Path()
                            district.rings.firstOrNull()?.forEachIndexed { i, point ->
                                val x = ((point.first - minLon) * sx).toFloat()
                                val y = (size.height - (point.second - minLat) * sy).toFloat()
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            path.close()
                            val colors = listOf(Color(0xFFD9F2E7), Color(0xFFFFE7C2), Color(0xFFDDEBFF), Color(0xFFF8DDE5), Color(0xFFE8E1FF), Color(0xFFD8F1F5), Color(0xFFFFE9D8), Color(0xFFE4EFCB))
                            drawPath(path, colors[index % colors.size])
                            drawPath(path, Color.White, style = Stroke(width = 1.2f))
                        }
                    }
                }
                Text("৬৪ জেলার সীমানা · জেলা নির্বাচন করুন", color = Color(0xFF15324B), fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(districts.sortedBy { it.name }) { d ->
                        FilterChip(selected = selected == d.name, onClick = { selected = d.name }, label = { Text(d.name) })
                    }
                }
                val d = districts.firstOrNull { it.name == selected }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5F4)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(d?.name ?: selected, color = Color(0xFF15324B), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(districtStatus, color = Color(0xFF637B8C), fontSize = 12.sp)
                        Text(temperature, color = Color(0xFF087F70), fontSize = 36.sp, fontWeight = FontWeight.Bold)
                        Text("জেলার কেন্দ্রীয় স্থানাঙ্কের পূর্বাভাস; পুরো জেলার প্রতিটি স্থানের আবহাওয়া এক নয়।", color = Color(0xFF637B8C), fontSize = 11.sp)
                    }
                }
            } else if (!districtLoading) Text("জেলার মানচিত্র লোড করা যায়নি।", color = Color(0xFFB42318))
        } else {
            Spacer(Modifier.height(10.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Text("বৃষ্টির রাডার · বাংলাদেশ অঞ্চল", color = Color(0xFF15324B), fontWeight = FontWeight.Bold)
                    Text("RainViewer · অতীতের রাডার ফ্রেম; ভবিষ্যৎ বৃষ্টির নিশ্চয়তা নয়।", color = Color(0xFF637B8C), fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    if (radarBitmap != null) Image(radarBitmap!!, null, Modifier.fillMaxWidth().height(300.dp))
                    else Box(Modifier.fillMaxWidth().height(240.dp), contentAlignment = Alignment.Center) {
                        if (radarLoading) CircularProgressIndicator() else Text("রাডার ছবি পাওয়া যায়নি")
                    }
                    Text(radarStatus, color = Color(0xFF637B8C), fontSize = 12.sp)
                    if (radarFrames.isNotEmpty()) {
                        Slider(value = frameIndex.toFloat(), onValueChange = { frameIndex = it.toInt() }, valueRange = 0f..(radarFrames.lastIndex.coerceAtLeast(0)).toFloat(), steps = (radarFrames.size - 2).coerceAtLeast(0))
                        Text("সময় নির্বাচন করে আগের রাডার ফ্রেম দেখুন", color = Color(0xFF637B8C), fontSize = 11.sp)
                    }
                    Text("তথ্যসূত্র: RainViewer. রাডার কভারেজ অঞ্চলভেদে সীমিত হতে পারে।", color = Color(0xFF637B8C), fontSize = 10.sp)
                }
            }
        }
    }
}
