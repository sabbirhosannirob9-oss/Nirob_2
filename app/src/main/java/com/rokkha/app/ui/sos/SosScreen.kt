package com.rokkha.app.ui.sos

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.rokkha.app.data.db.AppDatabase
import com.rokkha.app.domain.SosSender
import com.rokkha.app.util.LocationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SosScreen(onBack: () -> Unit, onManageContacts: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember(context) { AppDatabase.getInstance(context) }
    val locationHelper = remember(context) { LocationHelper(context) }
    val sender = remember(context) { SosSender(context) }

    var countdown by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("জরুরি প্রয়োজনে SOS চাপুন। ১৫ সেকেন্ডের মধ্যে বাতিল করা যাবে।") }
    var pendingPermission by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var countdownJob by remember { mutableStateOf<Job?>(null) }

    fun startCountdown() {
        if (busy || countdown > 0) return
        countdownJob = scope.launch {
            val contacts = database.contactDao().getAll()
            if (contacts.isEmpty()) {
                status = "আগে অন্তত একটি জরুরি যোগাযোগ নম্বর যোগ করুন।"
                return@launch
            }
            busy = true
            countdown = 15
            while (countdown > 0) {
                delay(1_000)
                countdown -= 1
            }
            val location = if (locationHelper.hasLocationPermission()) {
                locationHelper.getLocation()
            } else null
            val opened = sender.openSmsComposer(
                recipients = contacts.sortedBy { it.priority }.map { it.phoneNumber },
                latitude = location?.latitude,
                longitude = location?.longitude
            )
            status = if (opened) "SMS অ্যাপ খুলেছে। বার্তাটি দেখে এবার Send চাপুন।"
            else "SMS অ্যাপ খোলা যায়নি। ফোনে SMS অ্যাপ আছে কি না পরীক্ষা করুন।"
            busy = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        pendingPermission = false
        // SOS can continue without location; the message will say location unavailable.
        startCountdown()
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color(0xFF041326))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack) { Text("ফিরে যান") }
            Spacer(Modifier.width(12.dp))
            Text("জরুরি SOS", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(28.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF351523)
        ) {
            Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("বিপদে পড়লে সাহায্য চান", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "আপনার সংরক্ষিত জরুরি নম্বরগুলোতে GPS অবস্থানসহ SMS তৈরি হবে। আপনার অনুমতি ছাড়া SMS পাঠানো হবে না।",
                    color = Color(0xFFFFD9E0), textAlign = TextAlign.Center, fontSize = 13.sp, lineHeight = 19.sp
                )
            }
        }
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = {
                if (locationHelper.hasLocationPermission()) {
                    startCountdown()
                } else {
                    pendingPermission = true
                    permissionLauncher.launch(arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ))
                }
            },
            enabled = !busy && countdown == 0,
            modifier = Modifier.size(190.dp),
            shape = RoundedCornerShape(100.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFE52343),
                disabledContainerColor = Color(0xFF8B3445)
            )
        ) {
            Text(if (countdown > 0) "$countdown" else "SOS", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
        Spacer(Modifier.height(18.dp))
        if (countdown > 0) {
            OutlinedButton(
                onClick = { countdownJob?.cancel(); countdownJob = null; countdown = 0; busy = false; status = "SOS বাতিল করা হয়েছে।" },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) { Text("বাতিল করুন") }
        }
        Spacer(Modifier.height(16.dp))
        Text(status, color = Color(0xFFB8CDE0), textAlign = TextAlign.Center, fontSize = 14.sp, lineHeight = 21.sp)
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onManageContacts, modifier = Modifier.fillMaxWidth()) {
            Text("জরুরি যোগাযোগ নম্বর পরিচালনা করুন")
        }
        Text(
            "মনে রাখুন: SMS পাঠাতে SMS অ্যাপে গিয়ে নিজে Send চাপতে হবে।",
            color = Color(0xFF8FA9C0), fontSize = 11.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}
