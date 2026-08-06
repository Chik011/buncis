package com.chiko0085.buncis

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

data class MonitoringData(
    val url: String,
    val name: String,
    val moisture: Double = 0.0,
    val airMoisture: Double = 0.0,
    val temp: Double = 0.0,
    val ph: Double = 0.0,
    val tds: Double = 0.0,
    val ec: Double = 0.0,
    val lastUpdate: String = "Unknown"
)

@Composable
fun MonitoringScreen(user: User) {
    val context = LocalContext.current
    var selectedItem by remember { mutableStateOf<MonitoringData?>(null) }
    val devicesData = remember { mutableStateMapOf<String, MonitoringData>() }

    LaunchedEffect(user.deviceUrls) {
        user.deviceUrls.forEach { url ->
            try {
                val appName = "IoT_${url.hashCode()}"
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
                val ref = db.child("buncis_monitoring").child("latest")

                ref.addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            val data = MonitoringData(
                                url = url,
                                name = "Alat ${user.deviceUrls.indexOf(url) + 1}",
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

    if (selectedItem != null) {
        MonitoringDetailDialog(item = selectedItem!!, onDismiss = { selectedItem = null })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF8FAF8))
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF004D2C))
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Devices, null, tint = Color.White, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Multi-Device Monitoring", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Memantau ${user.deviceUrls.size} alat IoT.", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        user.deviceUrls.forEach { url ->
            val data = devicesData[url] ?: MonitoringData(url = url, name = "Menghubungkan...")
            MultiMonitoringItem(data = data, onClickDetail = { selectedItem = data })
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable 
fun MultiMonitoringItem(data: MonitoringData, onClickDetail: () -> Unit) {
    val moistureColor = if (data.moisture < 40.0) Color(0xFFD32F2F) else if (data.moisture > 85.0) Color(0xFFFFA000) else Color(0xFF00C853)
    
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(data.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GreenThemeColor)
                Text(data.url.take(25) + "...", color = Color.Black.copy(alpha = 0.6f), fontSize = 11.sp)
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Thermostat, null, tint = GreenThemeColor, modifier = Modifier.size(16.dp))
                    Text("${data.temp}°C", fontSize = 12.sp, color = Color.Black)
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(Icons.Default.Opacity, null, tint = GreenThemeColor, modifier = Modifier.size(16.dp))
                    Text("pH: ${data.ph}", fontSize = 12.sp, color = Color.Black)
                }
            }

            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(70.dp)) {
                CircularProgressIndicator(
                    progress = { (data.moisture / 100f).toFloat() },
                    modifier = Modifier.fillMaxSize(),
                    color = moistureColor,
                    strokeWidth = 6.dp,
                    trackColor = moistureColor.copy(alpha = 0.1f)
                )
                Text("${data.moisture.toInt()}%", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
            }
            
            IconButton(onClick = onClickDetail) {
                Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitoringDetailDialog(item: MonitoringData, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        content = {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = GreenThemeColor)
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        DetailInfoBox("Tanah", "${item.moisture}%", GreenThemeColor)
                        DetailInfoBox("Udara", "${item.airMoisture}%", Color(0xFF03A9F4))
                        DetailInfoBox("Suhu", "${item.temp}°C", Color(0xFFFFA000))
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        DetailInfoBox("pH Tanah", "${item.ph}", Color(0xFF009688))
                        DetailInfoBox("TDS", "${item.tds}", Color(0xFF1976D2))
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = GreenThemeColor)) {
                        Text("Tutup", color = Color.White)
                    }
                }
            }
        }
    )
}

@Composable
fun DetailInfoBox(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = Color.Black.copy(alpha = 0.6f))
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
