package com.chiko0085.buncis

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    val context = LocalContext.current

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
            label = { Text("Username", color = Color.Black) },
            modifier = Modifier.fillMaxWidth(),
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
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password", color = Color.Black) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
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
        
        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = {
                val cleanUsername = username.trim().lowercase()
                if (cleanUsername.isEmpty() || password.isEmpty()) {
                    errorMessage = "Username dan password tidak boleh kosong"
                    return@Button
                }

                if (cleanUsername == "admin" && password == "123456") {
                    Toast.makeText(context, "Login Admin Berhasil!", Toast.LENGTH_SHORT).show()
                    onLoginSuccess("admin")
                    return@Button
                }
                
                val email = "$cleanUsername@buncis.com"
                FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            onLoginSuccess(cleanUsername)
                        } else {
                            val err = task.exception?.message ?: "Login gagal"
                            errorMessage = "Login Gagal: $err"
                            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                        }
                    }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = GreenThemeColor)
        ) {
            Text("Login", color = Color.White)
        }
        
        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = onNavigateToRegister) {
            Text("Tidak memiliki akun? Register", color = GreenThemeColor)
        }
    }
}
