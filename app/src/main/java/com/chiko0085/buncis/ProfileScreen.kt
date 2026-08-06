package com.chiko0085.buncis

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ProfileScreen(user: User, onProfileUpdated: (User) -> Unit) {
    var username by remember { mutableStateOf(user.username) }
    var newPassword by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf(user.gender) }
    val deviceUrls = remember { mutableStateListOf<String>().apply { addAll(user.deviceUrls) } }
    var newUrl by remember { mutableStateOf("") }
    
    var isUpdating by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF8FAF8))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Pengaturan Profil", 
            style = MaterialTheme.typography.headlineLarge, 
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Basic Info Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Informasi Dasar", fontWeight = FontWeight.Bold, color = GreenThemeColor)
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Ubah Username", color = Color.Black) },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = Color.Black) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = GreenThemeColor,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = GreenThemeColor,
                        unfocusedLabelColor = Color.Black,
                        cursorColor = GreenThemeColor
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Password Baru (Opsional)", color = Color.Black) },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color.Black) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = GreenThemeColor,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = GreenThemeColor,
                        unfocusedLabelColor = Color.Black,
                        cursorColor = GreenThemeColor
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                Text("Gender:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = gender == "Laki-laki", 
                        onClick = { gender = "Laki-laki" },
                        colors = RadioButtonDefaults.colors(selectedColor = GreenThemeColor, unselectedColor = Color.Black)
                    )
                    Text("Laki-laki", color = Color.Black)
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(
                        selected = gender == "Perempuan", 
                        onClick = { gender = "Perempuan" },
                        colors = RadioButtonDefaults.colors(selectedColor = GreenThemeColor, unselectedColor = Color.Black)
                    )
                    Text("Perempuan", color = Color.Black)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // IoT Multi-Device Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
            border = BorderStroke(1.dp, GreenThemeColor.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Hubungkan Alat IoT", fontWeight = FontWeight.Bold, color = GreenThemeColor)
                Text("Masukkan URL Firebase Realtime Database alat Anda", fontSize = 11.sp, color = Color.Black.copy(alpha = 0.6f))
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newUrl,
                        onValueChange = { newUrl = it },
                        label = { Text("Link URL Baru", color = Color.Black) },
                        modifier = Modifier.weight(1f),
                        leadingIcon = { Icon(Icons.Outlined.Link, null, tint = Color.Black) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = GreenThemeColor,
                            unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = GreenThemeColor,
                            unfocusedLabelColor = Color.Black,
                            cursorColor = GreenThemeColor
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (newUrl.startsWith("https://")) {
                                deviceUrls.add(newUrl.trim())
                                newUrl = ""
                            } else {
                                Toast.makeText(context, "URL harus diawali https://", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.background(GreenThemeColor, RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Default.Add, null, tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                Text("Daftar Alat (${deviceUrls.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                
                deviceUrls.forEachIndexed { index, url ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f))
                    ) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Dns, null, tint = GreenThemeColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                url.take(25) + "...", 
                                fontSize = 11.sp, 
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                color = Color.Black
                            )
                            IconButton(onClick = { deviceUrls.removeAt(index) }) {
                                Icon(Icons.Default.Delete, null, tint = Color.Red, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                isUpdating = true
                val uid = auth.currentUser?.uid ?: return@Button
                val updatedUser = user.copy(
                    username = username, 
                    gender = gender, 
                    deviceUrls = deviceUrls.toList()
                )
                
                firestore.collection("users").document(uid).set(updatedUser)
                    .addOnSuccessListener {
                        if (newPassword.isNotEmpty()) {
                            auth.currentUser?.updatePassword(newPassword)
                                ?.addOnCompleteListener { pwTask ->
                                    isUpdating = false
                                    if (pwTask.isSuccessful) {
                                        Toast.makeText(context, "Berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                                        onProfileUpdated(updatedUser)
                                    } else {
                                        Toast.makeText(context, "Gagal password: ${pwTask.exception?.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        } else {
                            isUpdating = false
                            Toast.makeText(context, "Berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                            onProfileUpdated(updatedUser)
                        }
                    }
                    .addOnFailureListener { e ->
                        isUpdating = false
                        Toast.makeText(context, "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenThemeColor),
            shape = RoundedCornerShape(12.dp),
            enabled = !isUpdating
        ) {
            if (isUpdating) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Simpan Perubahan", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
