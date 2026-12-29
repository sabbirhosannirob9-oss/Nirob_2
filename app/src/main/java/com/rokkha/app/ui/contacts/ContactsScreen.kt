package com.rokkha.app.ui.contacts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokkha.app.data.db.AppDatabase
import com.rokkha.app.data.db.EmergencyContactEntity
import kotlinx.coroutines.launch

@Composable
fun ContactsScreen() {
    val context = LocalContext.current
    val db = remember(context) { AppDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()
    val contacts by db.contactDao().observeAll().collectAsState(initial = emptyList())
    var editing by remember { mutableStateOf<EmergencyContactEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    fun openEditor(contact: EmergencyContactEntity?) {
        editing = contact
        name = contact?.name.orEmpty()
        phone = contact?.phoneNumber.orEmpty()
        error = ""
        showDialog = true
    }

    Column(Modifier.fillMaxSize().background(Color(0xFFF6F9FD)).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("জরুরি যোগাযোগ", color = Color(0xFF172B43), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("সর্বোচ্চ ৫টি নম্বর এই ফোনে সংরক্ষিত থাকবে", color = Color(0xFF64758B), fontSize = 12.sp)
            }
            FilledTonalIconButton(onClick = { openEditor(null) }, enabled = contacts.size < 5) {
                Icon(Icons.Default.Add, "যোগ করুন")
            }
        }
        Spacer(Modifier.height(14.dp))
        if (contacts.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("এখনো কোনো জরুরি নম্বর যোগ করা হয়নি", color = Color(0xFF64758B))
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { openEditor(null) }) { Text("প্রথম নম্বর যোগ করুন") }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(contacts, key = { it.id }) { contact ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(contact.name, color = Color(0xFF172B43), fontWeight = FontWeight.Bold)
                                Text(contact.phoneNumber, color = Color(0xFF64758B))
                                Text("অগ্রাধিকার ${contact.priority}", color = Color(0xFF078A83), fontSize = 11.sp)
                            }
                            IconButton(onClick = { openEditor(contact) }) { Icon(Icons.Default.Edit, "সম্পাদনা", tint = Color(0xFF078A83)) }
                            IconButton(onClick = { scope.launch { db.contactDao().delete(contact) } }) { Icon(Icons.Default.Delete, "মুছুন", tint = Color(0xFFD92D49)) }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editing == null) "জরুরি নম্বর যোগ করুন" else "নম্বর সম্পাদনা") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("নাম") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("মোবাইল নম্বর") }, singleLine = true)
                    if (error.isNotBlank()) Text(error, color = Color(0xFFB42318), fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val normalized = phone.filter { it.isDigit() || it == '+' }
                    if (name.isBlank()) error = "নাম লিখুন"
                    else if (!Regex("^(\\+88)?01[3-9]\\d{8}$").matches(normalized)) error = "সঠিক বাংলাদেশি মোবাইল নম্বর লিখুন"
                    else scope.launch {
                        if (editing == null && contacts.size >= 5) error = "সর্বোচ্চ ৫টি নম্বর রাখা যাবে"
                        else if (editing == null) db.contactDao().insert(EmergencyContactEntity(name = name.trim(), phoneNumber = normalized, priority = contacts.size + 1))
                        else db.contactDao().update(editing!!.copy(name = name.trim(), phoneNumber = normalized))
                        showDialog = false
                    }
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("বাতিল") } }
        )
    }
}
