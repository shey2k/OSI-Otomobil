
package com.osi.otomobil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AuthNavy = Color(0xFF14243A)
private val AuthOrange = Color(0xFFFF8A32)

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit,
    onRegisterClick: () -> Unit,
    errorMessage: String = "",
    isLoading: Boolean = false
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AuthBackground {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(45.dp))

            Text(
                "OSİ",
                color = AuthOrange,
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                "Otomobilin yeni adresi",
                color = Color.White,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(45.dp))

            Text(
                "Hoş Geldin!",
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Hesabına giriş yap",
                color = Color.LightGray,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("E-posta") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Şifre") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
            )

            if (errorMessage.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(errorMessage, color = Color(0xFFFF7777))
            }

            Spacer(Modifier.height(22.dp))

            Button(
                onClick = { onLogin(email, password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuthOrange
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (isLoading) "Giriş yapılıyor..." else "Giriş Yap",
                    color = AuthNavy,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(22.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Hesabın yok mu?", color = Color.White)

                TextButton(onClick = onRegisterClick) {
                    Text(
                        "Kayıt Ol",
                        color = AuthOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AuthBackground(
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthNavy),
        contentAlignment = Alignment.Center
    ) {
        Column(content = content)
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = AuthOrange,
    unfocusedBorderColor = Color.LightGray,
    focusedLabelColor = AuthOrange,
    unfocusedLabelColor = Color.LightGray,
    cursorColor = AuthOrange

)

@Composable
fun RegisterScreen(
    onRegister: (String, String, String) -> Unit,
    onLoginClick: () -> Unit,
    errorMessage: String = "",
    isLoading: Boolean = false
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf("") }

    AuthBackground {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(20.dp))

            Text(
                "OSİ",
                color = AuthOrange,
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                "Aramıza Katıl!",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Yeni hesabını oluştur",
                color = Color.LightGray
            )

            Spacer(Modifier.height(25.dp))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    localError = ""
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ad Soyad") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    localError = ""
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("E-posta") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    localError = ""
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Şifre (En az 8 karakter)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    localError = ""
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Şifre Tekrar") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
            )

            val shownError = localError.ifBlank { errorMessage }

            if (shownError.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    shownError,
                    color = Color(0xFFFF7777)
                )
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = {
                    when {
                        name.isBlank() ->
                            localError = "Ad soyad gir."

                        email.isBlank() ->
                            localError = "E-posta gir."

                        password.length < 8 ->
                            localError = "Şifre en az 8 karakter olmalı."

                        password != confirmPassword ->
                            localError = "Şifreler eşleşmiyor."

                        else -> {
                            localError = ""
                            onRegister(name, email, password)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuthOrange
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (isLoading) "Hesap oluşturuluyor..."
                    else "Hesap Oluştur",
                    color = AuthNavy,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(15.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Zaten hesabın var mı?", color = Color.White)

                TextButton(onClick = onLoginClick) {
                    Text(
                        "Giriş Yap",
                        color = AuthOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
