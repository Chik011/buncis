package com.chiko0085.buncis

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch

val GreenThemeColor = Color(0xFF4CAF50)

data class User(
    val username: String = "",
    val email: String = "",
    val gender: String = "Laki-laki",
    val apiKey: String = ""
)

fun showRegistrationNotification(context: Context, username: String) {
    val channelId = "registration_channel"
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Registrasi",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifikasi saat registrasi berhasil"
        }
        notificationManager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Registrasi Berhasil")
        .setContentText("Selamat datang $username! Akun Anda telah aktif.")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(1, notification)
}

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Halaman Login", style = MaterialTheme.typography.headlineLarge, color = GreenThemeColor)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (username.isEmpty() || password.isEmpty()) {
                    errorMessage = "Username dan password tidak boleh kosong"
                    return@Button
                }
                val email = "$username@buncis.com"
                FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            onLoginSuccess(username)
                        } else {
                            errorMessage = "Login gagal: ${task.exception?.message}"
                        }
                    }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = GreenThemeColor)
        ) {
            Text("Login")
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onNavigateToRegister) {
            Text("Tidak memiliki akun? Register", color = GreenThemeColor)
        }
    }
}

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (!isGranted) {
                Toast.makeText(context, "Izin notifikasi ditolak", Toast.LENGTH_SHORT).show()
            }
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Halaman Register", style = MaterialTheme.typography.headlineLarge, color = GreenThemeColor)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (username.isEmpty() || password.isEmpty()) {
                    errorMessage = "Username dan password tidak boleh kosong"
                    return@Button
                }
                if (password.length < 6) {
                    errorMessage = "Password minimal 6 karakter"
                    return@Button
                }
                val email = "$username@buncis.com"
                val auth = FirebaseAuth.getInstance()
                val database = FirebaseDatabase.getInstance().reference

                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val userId = auth.currentUser?.uid
                            if (userId != null) {
                                database.child("users").child(userId).setValue(User(username, email))
                                    .addOnCompleteListener { dbTask ->
                                        if (dbTask.isSuccessful) {
                                            Toast.makeText(context, "Registrasi Berhasil & Data Tersimpan!", Toast.LENGTH_SHORT).show()
                                            showRegistrationNotification(context, username)
                                            onRegisterSuccess()
                                        } else {
                                            errorMessage = "Gagal simpan data: ${dbTask.exception?.message}"
                                        }
                                    }
                            }
                        } else {
                            errorMessage = "Registrasi gagal: ${task.exception?.message}"
                        }
                    }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = GreenThemeColor)
        ) {
            Text("Register")
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onNavigateToLogin) {
            Text("Sudah memiliki akun? Login", color = GreenThemeColor)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(username: String, onLogout: () -> Unit) {
    var currentScreen by remember { mutableStateOf("Beranda") }
    var showMenu by remember { mutableStateOf(false) }
    var userProfile by remember { mutableStateOf<User?>(null) }
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference

    LaunchedEffect(auth.currentUser?.uid) {
        auth.currentUser?.uid?.let { uid ->
            database.child("users").child(uid).get().addOnSuccessListener { snapshot ->
                userProfile = snapshot.getValue(User::class.java)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buncis App") },
                actions = {
                    Box {
                        IconButton(onClick = { showMenu = !showMenu }) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("User: ${userProfile?.username ?: username}") },
                                onClick = { 
                                    showMenu = false
                                    currentScreen = "Profil"
                                },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Logout") },
                                onClick = {
                                    showMenu = false
                                    FirebaseAuth.getInstance().signOut()
                                    onLogout()
                                },
                                leadingIcon = { Icon(Icons.Default.ExitToApp, contentDescription = null) }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GreenThemeColor,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                val items = listOf("Beranda", "Monitoring", "Deteksi", "Riwayat", "Peringatan")
                val icons = listOf(Icons.Default.Home, Icons.Default.Timeline, Icons.Default.CameraAlt, Icons.Default.History, Icons.Default.Notifications)

                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = {
                            if (item == "Peringatan") {
                                BadgedBox(badge = { Badge { Text("1") } }) {
                                    Icon(icons[index], contentDescription = item)
                                }
                            } else {
                                Icon(icons[index], contentDescription = item)
                            }
                        },
                        label = { Text(item, fontSize = 10.sp) },
                        selected = currentScreen == item,
                        onClick = { currentScreen = item },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GreenThemeColor,
                            selectedTextColor = GreenThemeColor,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8FAF8))
        ) {
            when (currentScreen) {
                "Beranda" -> HomeScreen(userProfile ?: User(username = username))
                "Monitoring" -> MonitoringScreen()
                "Deteksi" -> DeteksiScreen()
                "Riwayat" -> RiwayatScreen()
                "Peringatan" -> PeringatanScreen()
                "Profil" -> ProfileScreen(
                    user = userProfile ?: User(username = username),
                    onProfileUpdated = { updatedUser ->
                        userProfile = updatedUser
                        currentScreen = "Beranda"
                    }
                )
            }
        }
    }
}

@Composable
fun PeringatanScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF004D2C))
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Notifications,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "10. Notifikasi & Peringatan Dini",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Peringatan otomatis kondisi risiko iklim & serangan jamur lahan buncis.",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = { },
                    modifier = Modifier.align(Alignment.CenterEnd),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                ) {
                    Text("Tandai Semua Dibaca", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Notification Items
        PeringatanCard(
            title = "Peringatan Kelembapan Tinggi!",
            time = "10 menit yang lalu",
            description = "Kelembapan tanah mencapai 82% di Tanaman 2 (Petak B). Risiko serangan jamur dan bintik daun meningkat!",
            recommendation = "Matikan irigasi otomatis sementara dan pangkas tajuk bawah untuk sirkulasi udara.",
            type = PeringatanType.WARNING,
            isRead = false
        )

        PeringatanCard(
            title = "Bahaya Kering di Bibit Buncis!",
            time = "35 menit yang lalu",
            description = "Kelembapan tanah turun ke 42% dan suhu 32.5°C di Tanaman 3 (Petak C). Bibit rentan layu.",
            recommendation = "Pompa penyiraman otomatis diaktifkan. Pastikan pasokan air mencukupi.",
            type = PeringatanType.DANGER,
            isRead = true
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

enum class PeringatanType {
    WARNING, DANGER
}

@Composable
fun PeringatanCard(
    title: String,
    time: String,
    description: String,
    recommendation: String,
    type: PeringatanType,
    isRead: Boolean
) {
    val icon = if (type == PeringatanType.WARNING) Icons.Default.Shield else Icons.Default.Warning
    val iconColor = if (type == PeringatanType.WARNING) Color(0xFFFFA000) else Color(0xFFD32F2F)
    val bgColor = if (type == PeringatanType.WARNING) Color(0xFFFFF8E1) else Color(0xFFFFEBEE)
    val borderColor = if (isRead) Color(0xFFEEEEEE) else GreenThemeColor.copy(alpha = 0.3f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Surface(
                    color = bgColor,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = iconColor, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Text(time, fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.End)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(description, fontSize = 13.sp, color = Color.DarkGray, lineHeight = 18.sp)
                }
                if (!isRead) {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp, top = 4.dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(GreenThemeColor.copy(alpha = 0.5f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = Color(0xFFF1F8E9),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Lightbulb, null, tint = Color(0xFFFFA000), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Rekomendasi Tindakan Preventif:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = GreenThemeColor)
                        Text(recommendation, fontSize = 11.sp, color = Color.DarkGray, lineHeight = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Buka Monitoring Sensor >",
                    color = GreenThemeColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { }
                )
                Spacer(modifier = Modifier.weight(1f))
                if (isRead) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                        Text(" Tandai Dibaca", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(user: User) {
    val greetingPrefix = if (user.gender == "Laki-laki") "Pak" else "Bu"
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF006D3E))
        ) {
            Box(modifier = Modifier.padding(20.dp)) {
                Column {
                    Surface(
                        color = Color(0xFF004D2C),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "LAHAN BUNCIS SUBANG SEJAHTERA",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Halo, $greetingPrefix ${user.username} 👋",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "3 Petak Buncis Terkoneksi IoT • Subang",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
                IconButton(
                    onClick = { },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    BadgedBox(badge = { Badge { Text("1") } }) {
                        Icon(Icons.Outlined.Notifications, contentDescription = null, tint = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Ringkasan Kondisi Lahan
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GreenThemeColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ringkasan Kondisi Lahan Real-Time", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(8.dp)) {
                        Text("Update Baru", color = GreenThemeColor, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Indikator Status:", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(12.dp))
                    StatusIndicator(Color(0xFF4CAF50), "Aman")
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusIndicator(Color(0xFFFF9800), "Waspada")
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusIndicator(Color(0xFFF44336), "Bahaya")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ConditionBox(Icons.Default.WaterDrop, "Kelembapan", "64%", "Normal", GreenThemeColor, Modifier.weight(1f))
                    ConditionBox(Icons.Default.Thermostat, "Suhu Udara", "29.8°C", "Optimal", GreenThemeColor, Modifier.weight(1f))
                    ConditionBox(Icons.Default.CheckCircleOutline, "Kesehatan Daun", "Terkendali", "Bintik < 5%", GreenThemeColor, Modifier.weight(1f))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Menu Utama Section
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("MENU UTAMA PEMANTAUAN & AI", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.DarkGray)
            Spacer(modifier = Modifier.weight(1f))
            Text("FITUR UTAMA", fontSize = 10.sp, color = GreenThemeColor, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // IoT Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Row(
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(Color(0xFF2E7D32), Color(0xFF66BB6A))))
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                            Icon(Icons.Default.GraphicEq, null, tint = Color.White, modifier = Modifier.padding(6.dp).size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(color = Color.White.copy(alpha = 0.3f), shape = CircleShape) {
                            Text("SENSOR IOT", color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("1. Monitoring Lahan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Pantau 3 petak buncis, grafik kelembapan, suhu, pH & irigasi.", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Buka Sensor", color = Color(0xFF2E7D32), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                    }
                }
                
                // Rata-rata Chart placeholder
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = 0.64f,
                        modifier = Modifier.size(80.dp),
                        color = Color.White,
                        strokeWidth = 8.dp,
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("64%", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        Text("Rata-rata", color = Color.White, fontSize = 8.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // AI Card
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("2. Deteksi Penyakit AI", color = GreenThemeColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Foto daun buncis & analisis komparatif model VGG19 vs YOLOv11.", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenThemeColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Ambil Foto AI", color = Color.White, fontSize = 12.sp)
                        Icon(Icons.Default.ChevronRight, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.background(Color(0xFFF1F8E9), RoundedCornerShape(12.dp)).padding(8.dp)) {
                    Icon(Icons.Default.ElectricBolt, null, tint = Color(0xFFFFA000))
                    Text("Dual AI", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = GreenThemeColor)
                    Text("VGG19 + YOLO", fontSize = 8.sp, color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Alert Box
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFFFFFDE7),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFFFF176))
        ) {
            Row(modifier = Modifier.padding(12.dp)) {
                Icon(Icons.Default.Info, null, tint = Color(0xFFFBC02D))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Bahaya Kering di Bibit Buncis!", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF7F6000))
                    Text("Kelembapan tanah turun ke 42% dan suhu 32.5°C di Tanaman 3 (Petak C). Bibit rentan layu.", fontSize = 11.sp, color = Color(0xFF7F6000))
                    Text("Lihat Tindakan Preventif →", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF7F6000))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Akses Cepat Section
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Akses Cepat Petak Tanam Buncis", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.weight(1f))
            Text("Lihat Semua (3) →", fontSize = 12.sp, color = GreenThemeColor)
        }

        Spacer(modifier = Modifier.height(12.dp))
        
        PetakItem("Tanaman 1 (Petak A - Buncis Tegak)", "Suhu: 27.2°C • Irigasi: OFF (Mati)", "68%", "Normal", Color(0xFFE8F5E9), Color(0xFF2E7D32))
        PetakItem("Tanaman 2 (Petak B - Buncis Merambat)", "Suhu: 29.8°C • Irigasi: OFF (Mati)", "82%", "Lembab", Color(0xFFFFF8E1), Color(0xFFFFA000))
        PetakItem("Tanaman 3 (Petak C - Seedling / Bibit Buncis)", "Suhu: 32.5°C • Irigasi: ON (Nyala)", "42%", "Kering", Color(0xFFFFEBEE), Color(0xFFD32F2F))

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun StatusIndicator(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun ConditionBox(icon: ImageVector, label: String, value: String, status: String, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Text(label, fontSize = 9.sp, color = Color.Gray)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.DarkGray)
            Surface(color = Color(0xFFF1F8E9), shape = RoundedCornerShape(4.dp)) {
                Text(status, color = color, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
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
        border = BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(subtitle, fontSize = 11.sp, color = Color.Gray)
            }
            Surface(color = bgColor, shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(percent, fontWeight = FontWeight.Black, fontSize = 13.sp, color = textColor)
                    Text("($status)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
        }
    }
}

@Composable
fun MonitoringScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header Card Monitoring
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF004D2C))
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.GraphicEq,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        "5. Daftar Titik Pemantauan Lahan",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Daftar petak tanaman buncis dengan indikator gauge kelembapan & status real-time.",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Monitoring List
        MonitoringItem(
            name = "Tanaman 1",
            status = "Normal",
            statusColor = Color(0xFFE8F5E9),
            statusText = Color(0xFF2E7D32),
            desc = "Petak A - Buncis Tegak",
            temp = "27.2°C",
            ph = "6.5",
            moisture = 68,
            moistureColor = Color(0xFF00C853),
            pumpStatus = "MATI (OFF)",
            sideColor = Color(0xFF00C853)
        )

        MonitoringItem(
            name = "Tanaman 2",
            status = "Lembab",
            statusColor = Color(0xFFFFF8E1),
            statusText = Color(0xFFFFA000),
            desc = "Petak B - Buncis Merambat",
            temp = "29.8°C",
            ph = "6.8",
            moisture = 82,
            moistureColor = Color(0xFFFFA000),
            pumpStatus = "MATI (OFF)",
            sideColor = Color(0xFFFFA000)
        )

        MonitoringItem(
            name = "Tanaman 3",
            status = "Kering",
            statusColor = Color(0xFFFFEBEE),
            statusText = Color(0xFFD32F2F),
            desc = "Petak C - Seedling / Bibit Buncis",
            temp = "32.5°C",
            ph = "6.2",
            moisture = 42,
            moistureColor = Color(0xFFD32F2F),
            pumpStatus = "NYALA (ON)",
            sideColor = Color(0xFFD32F2F)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Semua (5)", "Penyakit (4)", "Sehat (1)")
    var selectedItem by remember { mutableStateOf<RiwayatItemData?>(null) }

    if (selectedItem != null) {
        RiwayatDetailDialog(item = selectedItem!!, onDismiss = { selectedItem = null })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF004D2C))
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.History, null, tint = Color.White, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("9. Riwayat Deteksi Penyakit", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Daftar riwayat deteksi daun buncis. Tap item untuk detail atau hapus dari arsip.", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFFF1F8E9),
            contentColor = GreenThemeColor,
            indicator = {},
            divider = {},
            modifier = Modifier.clip(RoundedCornerShape(12.dp))
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier
                        .padding(4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selectedTab == index) Color.White else Color.Transparent)
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.padding(vertical = 12.dp),
                        fontSize = 12.sp,
                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == index) Color(0xFF004D40) else Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // List
        val riwayatList = listOf(
            RiwayatItemData("Bintik Daun Buncis", "Tanaman 1 (Petak A)", "Hari ini", "98.1%", "Sedang", Color(0xFFFFEBEE), Color(0xFFD32F2F)),
            RiwayatItemData("Karat Daun Buncis", "Tanaman 1 (Petak A)", "Hari ini", "93.1%", "Tinggi", Color(0xFFFFEBEE), Color(0xFFD32F2F)),
            RiwayatItemData("Bintik Daun Buncis", "Tanaman 2 (Petak B)", "27 Juli 2026", "97.8%", "Sedang", Color(0xFFFFEBEE), Color(0xFFD32F2F)),
            RiwayatItemData("Daun Buncis Sehat", "Tanaman 1 (Petak A)", "25 Juli 2026", "99.1%", "Sehat", Color(0xFFE8F5E9), Color(0xFF2E7D32)),
            RiwayatItemData("Karat Daun Buncis", "Tanaman 3 (Petak C)", "22 Juli 2026", "92.4%", "Tinggi", Color(0xFFFFEBEE), Color(0xFFD32F2F))
        )

        riwayatList.forEach { item ->
            RiwayatCard(item, onClick = { selectedItem = item })
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

data class RiwayatItemData(
    val title: String,
    val subtitle: String,
    val date: String,
    val yoloScore: String,
    val severity: String,
    val badgeBg: Color,
    val badgeText: Color
)

@Composable
fun RiwayatCard(item: RiwayatItemData, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            // Thumbnail
            Box(modifier = Modifier.size(70.dp).clip(RoundedCornerShape(12.dp)).background(Color.LightGray)) {
                // Image goes here
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(color = item.badgeBg, shape = RoundedCornerShape(6.dp)) {
                        Text(item.severity, color = item.badgeText, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
                Text(item.subtitle, fontSize = 12.sp, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(Icons.Default.CalendarToday, null, tint = Color.LightGray, modifier = Modifier.size(12.dp))
                    Text(" ${item.date}  •  YOLO: ${item.yoloScore}", fontSize = 11.sp, color = Color.Gray)
                }
            }
            IconButton(onClick = { /* Hapus item */ }) {
                Icon(Icons.Default.DeleteOutline, null, tint = Color(0xFFD32F2F), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatDetailDialog(item: RiwayatItemData, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.9f).padding(16.dp),
        content = {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Arsip Detail Deteksi AI", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.DarkGray, modifier = Modifier.weight(1f))
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, null, tint = Color.Gray)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Detail Image
                    Box(modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(16.dp)).background(Color.Black)) {
                        // Image placeholder
                        Surface(color = Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(8.dp), modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                            Text("${item.date} • ${item.subtitle}", color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    DetailModelScore("VGG19", "94.6%")
                    Spacer(modifier = Modifier.height(8.dp))
                    DetailModelScore("YOLOv11", "98.1%")
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, null, tint = Color(0xFFFFA000), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Treatment:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val steps = listOf(
                        "Pangkas dan musnahkan daun buncis yang terinfeksi bercak agar spora tidak menyebar.",
                        "Semprotkan fungisida organik berbahan aktif tembaga hidroksida / ekstrak mimba.",
                        "Atur jarak tanam & sirkulasi udara di tajuk tanaman."
                    )
                    
                    steps.forEach { step ->
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text("• ", fontWeight = FontWeight.Black)
                            Text(step, fontSize = 11.sp, color = Color.DarkGray)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenThemeColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Buka di Layar Hasil →", color = Color.White)
                    }
                }
            }
        }
    )
}

@Composable
fun DetailModelScore(model: String, score: String) {
    Surface(
        color = Color(0xFFF1F8E9),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Model $model:", fontSize = 10.sp, color = Color.Gray)
            Text("Bintik Daun Buncis ($score)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF004D40))
        }
    }
}

@Composable
fun MonitoringItem(
    name: String,
    status: String,
    statusColor: Color,
    statusText: Color,
    desc: String,
    temp: String,
    ph: String,
    moisture: Int,
    moistureColor: Color,
    pumpStatus: String,
    sideColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Garis warna samping
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(sideColor)
            )

            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(color = statusColor, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                status,
                                color = statusText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(desc, color = Color.Gray, fontSize = 13.sp)
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Thermostat, null, tint = GreenThemeColor, modifier = Modifier.size(16.dp))
                        Text(temp, fontSize = 12.sp, modifier = Modifier.padding(start = 4.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(Icons.Default.Opacity, null, tint = GreenThemeColor, modifier = Modifier.size(16.dp))
                        Text("pH: $ph", fontSize = 12.sp, modifier = Modifier.padding(start = 4.dp))
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Surface(
                        color = Color(0xFFF5F5F5),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ElectricBolt, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                            Text(
                                " Pompa Air: $pumpStatus",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                        }
                    }
                }

                // Gauge Kelembapan
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = moisture / 100f,
                            modifier = Modifier.size(80.dp),
                            color = moistureColor,
                            strokeWidth = 8.dp,
                            trackColor = moistureColor.copy(alpha = 0.1f)
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                moisture.toString(),
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = Color.DarkGray
                            )
                            Text("%", fontSize = 10.sp, modifier = Modifier.padding(bottom = 4.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Kelembapan", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text(
                        "Detail >",
                        fontSize = 11.sp,
                        color = GreenThemeColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun DeteksiScreen() {
    var isShowingResult by remember { mutableStateOf(false) }

    if (isShowingResult) {
        DeteksiResultView(onBack = { isShowingResult = false })
    } else {
        DeteksiMenuView(onShowSampleResult = { isShowingResult = true })
    }
}

@Composable
fun DeteksiMenuView(onShowSampleResult: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF004D2C))
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("7. Deteksi Dini Penyakit Daun Buncis", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Pilih salah satu cara analisis foto di bawah untuk membandingkan model AI VGG19 & YOLOv11.", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Main Options
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DetectionOptionCard(Icons.Default.PhotoCamera, "1. Kamera Langsung", "Ambil foto daun buncis lewat kamera HP", Color(0xFFE8F5E9), GreenThemeColor, Modifier.weight(1f))
            DetectionOptionCard(Icons.Default.Image, "2. Galeri Foto", "Upload foto yang sudah ada dari perangkat", Color.White, Color.Gray, Modifier.weight(1f))
            DetectionOptionCard(Icons.Default.History, "3. Riwayat Deteksi", "Lihat arsip hasil analisis sebelumnya", Color(0xFFFFF8E1), Color(0xFFFFA000), Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Sample Test Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEEEEE))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Grid4x4, null, tint = GreenThemeColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ATAU UJI CONTOH SAMPEL DAUN BUNCIS INSTAN:", fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color.DarkGray, modifier = Modifier.weight(1f))
                    Text("Pilih 1 sampel", fontSize = 10.sp, color = Color.Gray)
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SampleCard("Sampel 1: Bintik Daun", "VGG19 (94%) vs YOLOv11 (97%)", "Terinfeksi Bintik", Color(0xFFE91E63), Modifier.weight(1f), onClick = onShowSampleResult)
                    SampleCard("Sampel 2: Karat Daun", "VGG19 (89%) vs YOLOv11 (92%)", "Terinfeksi Karat", Color(0xFFEF6C00), Modifier.weight(1f), onClick = onShowSampleResult)
                    SampleCard("Sampel 3: Daun Sehat", "VGG19 (98%) vs YOLOv11 (99%)", "Daun Sehat", Color(0xFF00897B), Modifier.weight(1f), onClick = onShowSampleResult)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun DeteksiResultView(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header Result
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF004D2C))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text(" Ulangi / Menu", color = Color.White, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("8. Hasil Deteksi Penyakit", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                    Text("Analisis Komparatif AI Dual-Model", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Image Result Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEEEEE))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = GreenThemeColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Foto Daun Dianalisis", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text("Hari ini • 13.04 WIB", fontSize = 10.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(12.dp))
                // Placeholder for analyzed image with bounding box
                Box(modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)).background(Color.Black)) {
                    // Image would go here
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp).border(2.dp, Color(0xFFE91E63), RoundedCornerShape(4.dp))) {
                        Surface(color = Color(0xFFE91E63), modifier = Modifier.padding(4.dp)) {
                            Text("YOLOv11: Karat Daun Buncis (93.1%)", color = Color.White, fontSize = 8.sp, modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    }
                    Surface(color = Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(8.dp), modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                        Text("Tanaman 1 (Petak A)", color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Comparison Section
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Memory, null, tint = GreenThemeColor, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("HASIL PERBANDINGAN 2 MODEL AI", fontWeight = FontWeight.Black, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(8.dp)) {
                Text("Komparasi Presisi", color = GreenThemeColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModelComparisonCard("VGG19", "Klasifikasi", "Karat Daun Buncis", "(Bean Rust)", "89.2%", 0.89f, "Model VGG19 mengidentifikasi pustul oranye kecokelatan karat", Modifier.weight(1f))
            ModelComparisonCard("YOLOv11", "Deteksi Objek (Bounding)", "Karat Daun Buncis", "(Bean Rust)", "93.1%", 0.93f, "Model YOLOv11 melacak kelompok pustul karat di daun", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Recommendation Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEEEEE))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, null, tint = Color(0xFFFFA000))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("REKOMENDASI TINDAKAN / TREATMENT", fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(20.dp))
                RecommendationStep(1, "Pangkas dan musnahkan daun buncis yang terinfeksi bercak agar spora tidak menyebar.")
                RecommendationStep(2, "Semprotkan fungisida organik berbahan aktif tembaga hidroksida / ekstrak mimba.")
                RecommendationStep(3, "Atur jarak tanam & sirkulasi udara di tajuk tanaman.")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        
        // Save Actions
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { },
                modifier = Modifier.weight(1.5f).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9)),
                border = BorderStroke(1.dp, GreenThemeColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.CheckCircle, null, tint = GreenThemeColor)
                Text(" Tersimpan di Riwayat", color = GreenThemeColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { },
                modifier = Modifier.weight(1f).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5F5F5)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Lihat Riwayat", color = Color.DarkGray, fontSize = 13.sp)
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun DetectionOptionCard(icon: ImageVector, title: String, desc: String, bgColor: Color, iconColor: Color, modifier: Modifier) {
    Card(
        modifier = modifier.height(180.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, if (bgColor == Color.White) Color(0xFFEEEEEE) else GreenThemeColor)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Surface(color = iconColor.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp)) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.padding(8.dp).size(24.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.DarkGray)
            Text(desc, fontSize = 10.sp, color = Color.Gray)
        }
    }
}

@Composable
fun SampleCard(title: String, comparison: String, badge: String, badgeColor: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Column {
            Box {
                // Image placeholder
                Box(modifier = Modifier.fillMaxWidth().height(80.dp).background(Color.LightGray))
                Surface(color = badgeColor, shape = RoundedCornerShape(4.dp), modifier = Modifier.padding(4.dp)) {
                    Text(badge, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                Text("Uji komparasi", fontSize = 8.sp, color = Color.Gray)
                Text(comparison, fontSize = 8.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun ModelComparisonCard(name: String, type: String, disease: String, scientific: String, confidence: String, progress: Float, detail: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = GreenThemeColor, shape = CircleShape) {
                    Text(name.take(1), color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(4.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Model $name", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Surface(color = Color(0xFFF1F8E9), shape = RoundedCornerShape(4.dp)) {
                        Text(type, color = GreenThemeColor, fontSize = 8.sp, modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Penyakit Teridentifikasi:", fontSize = 10.sp, color = Color.Gray)
            Text(disease, fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF004D40))
            Text(scientific, fontSize = 10.sp, color = Color.Gray)
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Skor Keyakinan ", fontSize = 10.sp, color = Color.DarkGray)
                Text(confidence, fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color(0xFF004D40))
            }
            Text("(Confidence):", fontSize = 10.sp, color = Color.Gray)
            
            LinearProgressIndicator(progress = progress, color = GreenThemeColor, trackColor = Color(0xFFEEEEEE), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).height(6.dp).clip(CircleShape))
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(detail, fontSize = 9.sp, color = Color.Gray, lineHeight = 12.sp)
        }
    }
}

@Composable
fun RecommendationStep(num: Int, text: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Surface(color = GreenThemeColor, shape = CircleShape, modifier = Modifier.size(24.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(num.toString(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Surface(color = Color(0xFFF5F5F5), shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
            Text(text, fontSize = 12.sp, modifier = Modifier.padding(12.dp), color = Color.DarkGray)
        }
    }
}

@Composable
fun ProfileScreen(user: User, onProfileUpdated: (User) -> Unit) {
    var username by remember { mutableStateOf(user.username) }
    var newPassword by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf(user.gender) }
    var apiKey by remember { mutableStateOf(user.apiKey) }
    var isUpdating by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Pengaturan Profil", style = MaterialTheme.typography.headlineLarge, color = GreenThemeColor)
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Ubah Username") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Ubah Password Baru") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Text("Pilih Gender:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = gender == "Laki-laki",
                        onClick = { gender = "Laki-laki" }
                    )
                    Text("Laki-laki")
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(
                        selected = gender == "Perempuan",
                        onClick = { gender = "Perempuan" }
                    )
                    Text("Perempuan")
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API Key Alat IoT") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                isUpdating = true
                val uid = auth.currentUser?.uid ?: return@Button
                val updatedUser = user.copy(username = username, gender = gender, apiKey = apiKey)
                
                // Update Database
                database.child("users").child(uid).setValue(updatedUser)
                    .addOnCompleteListener { dbTask ->
                        if (dbTask.isSuccessful) {
                            // Update Password if not empty
                            if (newPassword.isNotEmpty()) {
                                auth.currentUser?.updatePassword(newPassword)
                                    ?.addOnCompleteListener { pwTask ->
                                        isUpdating = false
                                        if (pwTask.isSuccessful) {
                                            Toast.makeText(context, "Profil & Password diperbarui!", Toast.LENGTH_SHORT).show()
                                            onProfileUpdated(updatedUser)
                                        } else {
                                            Toast.makeText(context, "Gagal update password: ${pwTask.exception?.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                            } else {
                                isUpdating = false
                                Toast.makeText(context, "Profil diperbarui!", Toast.LENGTH_SHORT).show()
                                onProfileUpdated(updatedUser)
                            }
                        } else {
                            isUpdating = false
                            Toast.makeText(context, "Gagal simpan data: ${dbTask.exception?.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenThemeColor),
            shape = RoundedCornerShape(12.dp),
            enabled = !isUpdating
        ) {
            if (isUpdating) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Simpan Perubahan")
            }
        }
    }
}
