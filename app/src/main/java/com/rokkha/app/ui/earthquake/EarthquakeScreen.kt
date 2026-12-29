package com.rokkha.app.ui.earthquake

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import java.io.IOException
import androidx.compose.ui.platform.LocalContext
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.serialization.json.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private data class QuakeEvent(val id: String, val place: String, val magnitude: Double, val depthKm: Double, val latitude: Double, val longitude: Double, val time: Long, val url: String)

@Composable
fun EarthquakeScreen() {
    var events by remember { mutableStateOf<List<QuakeEvent>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var refreshed by remember { mutableLongStateOf(0L) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var landPolygons by remember { mutableStateOf<List<List<Pair<Double, Double>>>>(emptyList()) }

    suspend fun load() {
        loading = true
        error = ""
        try {
            val data = withContext(Dispatchers.IO) {
                val client = OkHttpClient.Builder().callTimeout(20, TimeUnit.SECONDS).build()
                val request = Request.Builder().url("https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_day.geojson").build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IOException("সার্ভার থেকে তথ্য পাওয়া যায়নি")
                    val root = Json.parseToJsonElement(response.body?.string().orEmpty()).jsonObject
                    root["features"]?.jsonArray.orEmpty().mapNotNull { feature ->
                        val obj = feature.jsonObject
                        val props = obj["properties"]?.jsonObject ?: return@mapNotNull null
                        val geo = obj["geometry"]?.jsonObject?.get("coordinates")?.jsonArray
                        QuakeEvent(
                            id = obj["id"]?.jsonPrimitive?.content ?: return@mapNotNull null,
                            place = props["place"]?.jsonPrimitive?.content ?: "অজানা স্থান",
                            magnitude = props["mag"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                            depthKm = geo?.getOrNull(2)?.jsonPrimitive?.doubleOrNull ?: 0.0,
                            longitude = geo?.getOrNull(0)?.jsonPrimitive?.doubleOrNull ?: 0.0,
                            latitude = geo?.getOrNull(1)?.jsonPrimitive?.doubleOrNull ?: 0.0,
                            time = props["time"]?.jsonPrimitive?.longOrNull ?: 0L,
                            url = props["url"]?.jsonPrimitive?.content ?: "https://earthquake.usgs.gov/"
                        )
                    }.sortedByDescending { it.time }
                }
            }
            events = data
            refreshed = System.currentTimeMillis()
        } catch (e: Exception) {
            error = e.message ?: "ভূমিকম্পের তথ্য আনা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।"
        }
        loading = false
    }

    LaunchedEffect(Unit) {
        landPolygons = withContext(Dispatchers.IO) {
            runCatching {
                val root = Json.parseToJsonElement(context.assets.open("world_land_simplified.json").bufferedReader().use { it.readText() }).jsonObject
                root["polygons"]!!.jsonArray.mapNotNull { ring ->
                    ring.jsonArray.mapNotNull { pair ->
                        val a = pair.jsonArray
                        val lon = a.getOrNull(0)?.jsonPrimitive?.doubleOrNull
                        val lat = a.getOrNull(1)?.jsonPrimitive?.doubleOrNull
                        if (lon != null && lat != null) lon to lat else null
                    }.takeIf { it.size > 2 }
                }
            }.getOrElse { emptyList() }
        }
        while (true) { load(); kotlinx.coroutines.delay(60_000) }
    }
    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFF6F9FD)),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ভূমিকম্প", color = Color(0xFF172B43), fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("বিশ্বজুড়ে গত ২৪ ঘণ্টার রিপোর্ট", color = Color(0xFF64758B), fontSize = 12.sp)
                }
                IconButton(onClick = { scope.launch { load() } }, enabled = !loading) {
                    if (loading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Default.Refresh, "রিফ্রেশ", tint = Color(0xFF078A83))
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5F4)), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Public, null, tint = Color(0xFF078A83), modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("USGS লাইভ ফিড", color = Color(0xFF172B43), fontWeight = FontWeight.Bold)
                        Text("প্রতিবেদন পাওয়া মাত্র তালিকায় দেখানো হবে। এটি আগাম সতর্কতা নয়।", color = Color(0xFF64758B), fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF4FB)), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Text("বিশ্ব ভূমিকম্প মানচিত্র", color = Color(0xFF172B43), fontWeight = FontWeight.Bold)
                    Text("গত ২৪ ঘণ্টার USGS রিপোর্ট · প্রতি ১ মিনিটে আপডেট", color = Color(0xFF64758B), fontSize = 11.sp)
                    Canvas(Modifier.fillMaxWidth().height(190.dp).padding(top = 8.dp)) {
                        val left = 8f; val top = 8f; val w = size.width - 16f; val h = size.height - 16f
                        for (i in 0..6) {
                            val x = left + w * i / 6f
                            drawLine(Color(0xFFD2E2EC), androidx.compose.ui.geometry.Offset(x, top), androidx.compose.ui.geometry.Offset(x, top + h), 1f)
                        }
                        for (i in 0..4) {
                            val y = top + h * i / 4f
                            drawLine(Color(0xFFD2E2EC), androidx.compose.ui.geometry.Offset(left, y), androidx.compose.ui.geometry.Offset(left + w, y), 1f)
                        }
                        landPolygons.forEach { ring ->
                            val path = Path()
                            ring.forEachIndexed { index, point ->
                                val x = left + ((point.first + 180.0) / 360.0 * w).toFloat()
                                val y = top + ((90.0 - point.second) / 180.0 * h).toFloat()
                                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            path.close()
                            drawPath(path, Color(0xFFD9E8D8))
                            drawPath(path, Color(0xFFB7CDBB), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.6f))
                        }
                        events.forEach { event ->
                            val x = left + ((event.longitude + 180.0) / 360.0 * w).toFloat()
                            val y = top + ((90.0 - event.latitude) / 180.0 * h).toFloat()
                            val radius = 3f + event.magnitude.toFloat().coerceIn(0f, 8f) * 1.1f
                            drawCircle(Color(0xFFE34F55).copy(alpha = 0.18f), radius * 2.2f, androidx.compose.ui.geometry.Offset(x, y))
                            drawCircle(Color(0xFFD92D49), radius, androidx.compose.ui.geometry.Offset(x, y))
                        }
                    }
                    Text("লাল বিন্দু = রিপোর্ট হওয়া ভূমিকম্প; এটি Natural Earth-এর সরলীকৃত বিশ্বভূমি সীমানার ওপর রিপোর্টের অবস্থান।", color = Color(0xFF64758B), fontSize = 10.sp)
                }
            }
        }

        if (error.isNotBlank()) item { Text(error, color = Color(0xFFB42318)) }
        if (!loading && events.isEmpty() && error.isBlank()) item { Text("এই সময়সীমায় কোনো রিপোর্ট পাওয়া যায়নি।", color = Color(0xFF64758B)) }
        items(events, key = { it.id }) { event ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color(0xFFFFF0E5), shape = RoundedCornerShape(10.dp)) {
                            Text("M ${"%.1f".format(Locale.US, event.magnitude)}", Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                color = Color(0xFFB45309), fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(event.place, color = Color(0xFF172B43), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    }
                    Text("গভীরতা: ${"%.1f".format(Locale.US, event.depthKm)} কিমি", color = Color(0xFF64758B), fontSize = 12.sp)
                    Text(SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(event.time)),
                        color = Color(0xFF64758B), fontSize = 12.sp)
                    TextButton(onClick = {
                        runCatching { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(event.url))) }
                    }) { Text("USGS-এ বিস্তারিত দেখুন") }
                }
            }
        }
        item { Text("তথ্যসূত্র: United States Geological Survey (USGS). রিপোর্টের সময় ও অবস্থান প্রাথমিক/পরিবর্তনশীল হতে পারে।", color = Color(0xFF64758B), fontSize = 11.sp) }
    }
}
