package com.chiko0085.buncis

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(username: String, onLogout: () -> Unit) {
    var currentScreen by remember { mutableStateOf("Beranda") }
    var showProfileDialog by remember { mutableStateOf(false) }
    var userProfile by remember { mutableStateOf<User?>(null) }
    val context = LocalContext.current
    
    // Shared History State
    val riwayatList = remember {
        mutableStateListOf(
            RiwayatItemData("Bintik Daun Buncis", "Tanaman 1 (Petak A)", "Hari ini", "98.1%", "Sedang", Color(0xFFFFF9C4), Color(0xFFFBC02D)),
            RiwayatItemData("Karat Daun Buncis", "Tanaman 1 (Petak A)", "Hari ini", "93.1%", "Tinggi", Color(0xFFFFEBEE), Color(0xFFD32F2F)),
            RiwayatItemData("Daun Buncis Sehat", "Tanaman 1 (Petak A)", "25 Juli 2026", "99.1%", "Sehat", Color(0xFFE8F5E9), Color(0xFF2E7D32))
        )
    }

    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val rtdb = FirebaseDatabase.getInstance().reference
    var isRoleLoading by remember { mutableStateOf(true) }

    LaunchedEffect(auth.currentUser?.uid, username) {
        val uid = auth.currentUser?.uid
        val currentUsername = username.lowercase().trim()

        if (currentUsername == "admin") {
            userProfile = User(
                uid = uid ?: "master_admin",
                username = "Admin",
                email = "admin@buncis.com",
                role = "admin"
            )
            isRoleLoading = false
            return@LaunchedEffect
        }

        if (uid != null) {
            firestore.collection("users").document(uid).get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        userProfile = snapshot.toObject(User::class.java)
                    }
                    isRoleLoading = false
                }
                .addOnFailureListener {
                    isRoleLoading = false
                }
        } else {
            isRoleLoading = false
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = GreenThemeColor,
            background = Color(0xFFF8FAF8),
            surface = Color.White,
            onBackground = Color.Black,
            onSurface = Color.Black
        )
    ) {
        if (showProfileDialog) {
            ProfileDialog(
                user = userProfile ?: User(username = username),
                onDismiss = { showProfileDialog = false },
                onNavigateToProfile = {
                    showProfileDialog = false
                    currentScreen = "Profil"
                },
                onLogout = {
                    showProfileDialog = false
                    FirebaseAuth.getInstance().signOut()
                    onLogout()
                }
            )
        }

        if (isRoleLoading) {
            Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GreenThemeColor)
            }
        } else if (username.lowercase().trim() == "admin" || userProfile?.role?.lowercase() == "admin") {
            // ADMIN VIEW
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Manajemen Member", fontWeight = FontWeight.Bold) },
                        actions = {
                            IconButton(onClick = { showProfileDialog = true }) {
                                Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = GreenThemeColor,
                            titleContentColor = Color.White,
                            actionIconContentColor = Color.White
                        )
                    )
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding).fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    AdminScreen()
                }
            }
        } else {
            // USER VIEW
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { 
                            Text("Lahan Buncis Subang Sejahtera", fontSize = 15.sp, fontWeight = FontWeight.Bold) 
                        },
                        actions = {
                            IconButton(onClick = { currentScreen = "Peringatan" }) {
                                BadgedBox(badge = { Badge { Text("1") } }) {
                                    Icon(Icons.Outlined.Notifications, contentDescription = null, tint = Color.White)
                                }
                            }
                            IconButton(onClick = { showProfileDialog = true }) {
                                Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = GreenThemeColor,
                            titleContentColor = Color.White,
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
                                label = { Text(item, fontSize = 10.sp, color = Color.Black) },
                                selected = currentScreen == item,
                                onClick = { currentScreen = item },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = GreenThemeColor,
                                    selectedTextColor = GreenThemeColor,
                                    unselectedIconColor = Color.Gray,
                                    unselectedTextColor = Color.Black,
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
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    when (currentScreen) {
                        "Beranda" -> HomeScreen(
                            user = userProfile ?: User(username = username),
                            onNavigateToPeringatan = { currentScreen = "Peringatan" },
                            onAddRiwayat = { riwayatList.add(0, it) }
                        )
                        "Monitoring" -> MonitoringScreen(user = userProfile ?: User(username = username))
                        "Deteksi" -> DeteksiScreen(
                            user = userProfile ?: User(username = username),
                            onAddRiwayat = { riwayatList.add(0, it) }
                        )
                        "Riwayat" -> RiwayatScreen(
                            riwayatList = riwayatList,
                            onDeleteItem = { riwayatList.remove(it) }
                        )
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
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDialog(
    user: User,
    onDismiss: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.85f),
        content = {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Color(0xFF006D3E), Color(0xFF2E7D32))))
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                modifier = Modifier.size(80.dp),
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f),
                                border = BorderStroke(2.dp, Color.White)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Person, null, modifier = Modifier.size(48.dp), tint = Color.White)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(user.username, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text(user.email, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                            Icon(Icons.Default.Close, null, tint = Color.White)
                        }
                    }

                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            ProfileInfoItem(Icons.Default.Face, user.gender)
                            VerticalDivider(modifier = Modifier.height(24.dp))
                            ProfileInfoItem(Icons.Default.SettingsInputComponent, if (user.deviceUrls.isNotEmpty()) "IoT Aktif" else "No Device")
                        }
                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = {
                                onNavigateToProfile()
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenThemeColor),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Settings, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pengaturan Profil", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onLogout,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
                            border = BorderStroke(1.dp, Color(0xFFD32F2F)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.ExitToApp, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Logout", fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun ProfileInfoItem(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = GreenThemeColor, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, fontSize = 13.sp, color = Color.Black, fontWeight = FontWeight.Medium)
    }
}
