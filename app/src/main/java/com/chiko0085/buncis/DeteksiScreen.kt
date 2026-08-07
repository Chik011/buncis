package com.chiko0085.buncis

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeteksiScreen(user: User, onAddRiwayat: (RiwayatItemData) -> Unit) {
    val context = LocalContext.current
    var isAnalyzing by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = { bitmap ->
            if (bitmap != null) {
                isAnalyzing = true
                CloudinaryHelper.uploadImage(
                    context = context,
                    bitmap = bitmap,
                    username = user.username,
                    onSuccess = { imageUrl ->
                        ApiService.predictImage(
                            bitmap = bitmap,
                            onSuccess = { result ->
                                isAnalyzing = false
                                val riwayatItem = ApiService.getRiwayatFromPrediction(
                                    result = result,
                                    subtitle = "Lahan 1",
                                    bitmap = bitmap,
                                    imageUrl = imageUrl
                                )
                                onAddRiwayat(riwayatItem)
                                android.os.Handler(android.os.Looper.getMainLooper()).post {
                                    Toast.makeText(context, "Upload Berhasil & Deteksi Selesai!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onError = { error ->
                                isAnalyzing = false
                                android.os.Handler(android.os.Looper.getMainLooper()).post {
                                    Toast.makeText(context, "Gagal deteksi AI: $error", Toast.LENGTH_LONG).show()
                                }
                            }
                        )
                    },
                    onError = { error ->
                        isAnalyzing = false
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
            } else {
                Toast.makeText(context, "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF8))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = GreenThemeColor)
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Deteksi Penyakit AI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Kirim foto ke AI YOLO Online", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (isAnalyzing) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = GreenThemeColor)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Sedang Upload & Memproses...", color = Color.Black, fontSize = 14.sp)
            }
        } else {
            Button(
                onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        cameraLauncher.launch(null)
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenThemeColor)
            ) {
                Icon(Icons.Default.PhotoCamera, null, tint = Color.White)
                Spacer(modifier = Modifier.width(12.dp))
                Text("Ambil Foto Sekarang", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
