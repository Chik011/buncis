package com.chiko0085.buncis

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

@Composable
fun HomeScreen(user: User, onNavigateToPeringatan: () -> Unit, onAddRiwayat: (RiwayatItemData) -> Unit) {
    val greetingPrefix = if (user.gender == "Laki-laki") "Pak" else "Bu"
    var showAllPetak by remember { mutableStateOf(false) }
    var showLahanSelection by remember { mutableStateOf(false) }
    var pendingResult by remember { mutableStateOf<RiwayatItemData?>(null) }
    var aiDetectionResult by remember { mutableStateOf<String?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    
    val devicesData = remember { mutableStateMapOf<String, MonitoringData>() }

    LaunchedEffect(user.deviceUrls) {
        user.deviceUrls.forEach { url ->
            try {
                val appName = "HomeIoT_${url.hashCode()}"
                val existingApp = FirebaseApp.getApps(context).find { it.name == appName }
                val iotApp = existingApp ?: run {
                    val options = FirebaseOptions.Builder()
                        .setApiKey("AIzaSyByjimmdGY22-nhRqTomrrMmdI0O3ApVAs")
                        .setApplicationId("1:922303269174:android:745d214db28c9e1fa38b97")
                        .setDatabaseUrl(url)
                        .build()
                    FirebaseApp.initializeApp(context, options, appName)
                }
                val db = FirebaseDatabase.getInstance(iotApp, url).reference
                db.child("buncis_monitoring").child("latest").addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            val data = MonitoringData(
                                url = url,
                                name = "Petak ${user.deviceUrls.indexOf(url) + 1}",
                                moisture = (snapshot.child("kelembapan_tanah").value as? Number)?.toDouble() ?: 0.0,
                                airMoisture = (snapshot.child("kelembapan_udara").value as? Number)?.toDouble() ?: 0.0,
                                temp = (snapshot.child("suhu").value as? Number)?.toDouble() ?: 0.0,
                                ph = (snapshot.child("ph").value as? Number)?.toDouble() ?: 0.0,
                                tds = (snapshot.child("tds").value as? Number)?.toDouble() ?: 0.0
                            )
                            devicesData[url] = data
                        }
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })
            } catch (_: Exception) {}
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            if (uri != null) {
                isUploading = true
                CloudinaryHelper.uploadUri(
                    uri = uri,
                    username = user.username,
                    onSuccess = { imageUrl ->
                        try {
                            val inputStream = context.contentResolver.openInputStream(uri)
                            val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                            if (bitmap != null) {
                                ApiService.predictImage(
                                    bitmap = bitmap,
                                    onSuccess = { result ->
                                        isUploading = false
                                        pendingResult = ApiService.getRiwayatFromPrediction(
                                            result = result,
                                            subtitle = "Lahan Belum Dipilih",
                                            bitmap = bitmap,
                                            imageUrl = imageUrl
                                        )
                                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                                            showLahanSelection = true
                                        }
                                    },
                                    onError = { error ->
                                        isUploading = false
                                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                                            Toast.makeText(context, "Gagal deteksi AI: $error", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                )
                            } else {
                                isUploading = false
                                Toast.makeText(context, "Gagal memuat gambar galeri.", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            isUploading = false
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onError = { error ->
                        isUploading = false
                        Toast.makeText(context, "Gagal upload: $error", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    )

    if (showLahanSelection) {
        AlertDialog(
            onDismissRequest = { showLahanSelection = false },
            title = { Text("Pilih Lahan", fontWeight = FontWeight.Bold, color = Color.Black) },
            text = { Text("Dari lahan mana foto buncis ini diambil?", color = Color.Black) },
            confirmButton = {
                Column {
                    user.deviceUrls.forEachIndexed { index, _ ->
                        val label = "Tanaman ${index + 1} (Petak ${'A' + index})"
                        TextButton(
                            onClick = {
                                val result = pendingResult?.copy(subtitle = label, date = "Hari ini") ?: RiwayatItemData(
                                    title = "Bintik Daun Buncis",
                                    subtitle = label,
                                    date = "Hari ini",
                                    yoloScore = "96.4%",
                                    severity = "Sedang",
                                    badgeBg = Color(0xFFFFF9C4),
                                    badgeText = Color(0xFFFBC02D)
                                )
                                onAddRiwayat(result)
                                aiDetectionResult = "${result.title} (${result.severity})"
                                showLahanSelection = false
                                Toast.makeText(context, "Berhasil dikirim ke AI!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(label, color = GreenThemeColor)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showLahanSelection = false }) {
                    Text("Batal", color = Color.Gray)
                }
            }
        )
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = { bitmap ->
            if (bitmap != null) {
                isUploading = true
                CloudinaryHelper.uploadImage(
                    context = context,
                    bitmap = bitmap,
                    username = user.username,
                    onSuccess = { imageUrl ->
                        ApiService.predictImage(
                            bitmap = bitmap,
                            onSuccess = { result ->
                                isUploading = false
                                pendingResult = ApiService.getRiwayatFromPrediction(
                                    result = result,
                                    subtitle = "Lahan Belum Dipilih",
                                    bitmap = bitmap,
                                    imageUrl = imageUrl
                                )
                                android.os.Handler(android.os.Looper.getMainLooper()).post {
                                    showLahanSelection = true
                                }
                            },
                            onError = { error ->
                                isUploading = false
                                android.os.Handler(android.os.Looper.getMainLooper()).post {
                                    Toast.makeText(context, "Gagal deteksi AI: $error", Toast.LENGTH_LONG).show()
                                }
                            }
                        )
                    },
                    onError = { error ->
                        isUploading = false
                        Toast.makeText(context, "Gagal upload: $error", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                cameraLauncher.launch(null)
            }
        }
    )

    if (isUploading) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            title = { Text("Sedang Upload...", color = Color.Black) },
            text = { 
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GreenThemeColor)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF8FAF8))
            .padding(16.dp)
    ) {
        // GREETING CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF006D3E))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Halo, $greetingPrefix ${user.username} 👋",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${user.deviceUrls.size} Alat IoT Terkoneksi • Subang",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // MENU 1: AI DETECTION
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Deteksi Penyakit AI", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Foto daun buncis & analisis AI", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    cameraLauncher.launch(null)
                                } else {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenThemeColor),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoCamera, null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Kamera", fontSize = 11.sp, color = Color.White)
                        }
                        Button(
                            onClick = { galleryLauncher.launch("image/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Image, null, tint = Color.DarkGray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Galeri", color = Color.DarkGray, fontSize = 11.sp)
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.background(Color(0xFFF1F8E9), RoundedCornerShape(12.dp)).padding(8.dp)) {
                    Icon(Icons.Default.ElectricBolt, null, tint = Color(0xFFFFA000))
                    Text("VGG19 + YOLO", fontSize = 8.sp, color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI RESULT ALERT
        if (aiDetectionResult != null) {
            val isHealthy = aiDetectionResult?.contains("Sehat") == true
            val isHigh = aiDetectionResult?.contains("Tinggi") == true
            val bgColor = if (isHealthy) Color(0xFFE8F5E9) else if (isHigh) Color(0xFFFFEBEE) else Color(0xFFFFF9C4)
            val iconColor = if (isHealthy) GreenThemeColor else if (isHigh) Color(0xFFD32F2F) else Color(0xFFFBC02D)
            val textColor = if (isHealthy) Color(0xFF1B5E20) else if (isHigh) Color(0xFFC62828) else Color(0xFF827717)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = bgColor,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, iconColor)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (isHealthy) Icons.Default.CheckCircle else Icons.Default.Warning, null, tint = iconColor)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hasil Deteksi AI Berhasil!", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = textColor)
                        Text("Terdeteksi: $aiDetectionResult", fontSize = 11.sp, color = textColor)
                    }
                    IconButton(onClick = { aiDetectionResult = null }) {
                        Icon(Icons.Default.Close, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // AKES CEPAT
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Petak Tanam Buncis", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
            Spacer(modifier = Modifier.weight(1f))
            Text("Total (${user.deviceUrls.size})", fontSize = 12.sp, color = GreenThemeColor)
        }

        Spacer(modifier = Modifier.height(12.dp))
        
        user.deviceUrls.forEachIndexed { index, url ->
            val data = devicesData[url]
            val petakLabel = "Tanaman ${index + 1} (Petak ${'A' + index})"
            val moisture = data?.moisture ?: 0.0
            val status = if (moisture < 40.0) "Kering" else if (moisture > 85.0) "Lembab" else "Normal"
            val bgColor = if (moisture < 40.0) Color(0xFFFFEBEE) else if (moisture > 85.0) Color(0xFFFFF8E1) else Color(0xFFE8F5E9)
            val txtColor = if (moisture < 40.0) Color(0xFFD32F2F) else if (moisture > 85.0) Color(0xFFFFA000) else Color(0xFF2E7D32)
            
            PetakItem(
                title = petakLabel, 
                subtitle = "Suhu: ${data?.temp ?: "--"}°C", 
                percent = "${moisture.toInt()}%", 
                status = status, 
                bgColor = bgColor, 
                textColor = txtColor
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // REAL-TIME SENSOR SUMMARY
        if (user.deviceUrls.isNotEmpty()) {
            val firstUrl = user.deviceUrls.first()
            val data = devicesData[firstUrl]
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, null, tint = GreenThemeColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ringkasan Lahan (Alat 1)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SensorSummaryItem(Icons.Default.WaterDrop, "Lembab Tanah", "${data?.moisture ?: 0.0}%", Color(0xFF4CAF50), Modifier.weight(1f))
                            SensorSummaryItem(Icons.Default.CloudQueue, "Lembab Udara", "${data?.airMoisture ?: 0.0}%", Color(0xFF03A9F4), Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SensorSummaryItem(Icons.Default.Thermostat, "Suhu", "${data?.temp ?: 0.0}°C", Color(0xFFFFA000), Modifier.weight(1f))
                            SensorSummaryItem(Icons.Default.Opacity, "pH Tanah", "${data?.ph ?: 0.0}", Color(0xFF009688), Modifier.weight(1f))
                        }
                        SensorSummaryItem(Icons.Default.Waves, "TDS", "${data?.tds ?: 0.0}", Color(0xFF1976D2), Modifier.fillMaxWidth())
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun SensorSummaryItem(icon: ImageVector, label: String, value: String, color: Color, modifier: Modifier) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(label, fontSize = 10.sp, color = Color.Black.copy(alpha = 0.6f))
                Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.Black)
            }
        }
    }
}

@Composable
fun PetakItem(title: String, subtitle: String, percent: String, status: String, bgColor: Color, textColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.1f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                Text(subtitle, fontSize = 11.sp, color = Color.Black.copy(alpha = 0.6f))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Surface(color = bgColor, shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(percent, fontWeight = FontWeight.Black, fontSize = 13.sp, color = textColor)
                    Text("($status)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor)
                }
            }
        }
    }
}
