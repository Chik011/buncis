package com.chiko0085.buncis

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.core.app.NotificationCompat

import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.database.FirebaseDatabase

val GreenThemeColor = Color(0xFF4CAF50)

fun getIotDatabase(context: Context): FirebaseDatabase {
    val secondAppName = "IoTProject"
    val apps = FirebaseApp.getApps(context)
    val existingApp = apps.find { it.name == secondAppName }

    val iotUrl = "https://data-sensor-e17ed-default-rtdb.asia-southeast1.firebasedatabase.app"
    val iotApp = existingApp ?: run {
        val options = FirebaseOptions.Builder()
            .setProjectId("data-sensor-e17ed")
            .setApplicationId("1:922303269174:android:745d214db28c9e1fa38b97")
            .setApiKey("AIzaSyByjimmdGY22-nhRqTomrrMmdI0O3ApVAs")
            .setDatabaseUrl(iotUrl)
            .build()

        android.util.Log.d("FirebaseIoT", "Initializing IoT Project with URL: $iotUrl")
        FirebaseApp.initializeApp(context, options, secondAppName)
    }

    // Explicitly pass the URL to handle regional database instances correctly
    return FirebaseDatabase.getInstance(iotApp, iotUrl)
}

data class User(
    val uid: String = "",
    val username: String = "",
    val email: String = "",
    val gender: String = "Laki-laki",
    val role: String = "user", // "user" or "admin"
    val deviceUrls: List<String> = emptyList() // List of Firebase DB URLs
)

data class RiwayatItemData(
    val title: String,
    val subtitle: String,
    val date: String,
    val yoloScore: String,
    val severity: String,
    val badgeBg: Color,
    val badgeText: Color,
    val imageBitmap: android.graphics.Bitmap? = null,
    val imageUrl: String? = null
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
