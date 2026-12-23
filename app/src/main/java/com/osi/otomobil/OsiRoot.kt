
package com.osi.otomobil

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osi.otomobil.data.AuthManager
import com.osi.otomobil.data.AuthResult
import com.osi.otomobil.data.OsiDatabase
import com.osi.otomobil.data.UserEntity
import kotlinx.coroutines.launch

@Composable
fun OsiRoot(database: OsiDatabase) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val authManager = remember {
        AuthManager(database.userDao())
    }

    val preferences = remember {
        context.getSharedPreferences(
            "osi_session",
            Context.MODE_PRIVATE
        )
    }

    var currentUser by remember {
        mutableStateOf<UserEntity?>(null)
    }

    var currentPage by remember {
        mutableStateOf("login")
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var isCheckingSession by remember {
        mutableStateOf(true)
    }

    fun saveSession(user: UserEntity) {
        preferences.edit()
            .putInt("user_id", user.id)
            .apply()

        currentUser = user
        currentPage = "home"
        errorMessage = ""
        isLoading = false
    }

    LaunchedEffect(Unit) {
        val savedUserId = preferences.getInt("user_id", -1)

        if (savedUserId != -1) {
            currentUser = database.userDao()
                .getUserById(savedUserId)

            if (currentUser != null) {
                currentPage = "home"
            } else {
                preferences.edit().clear().apply()
            }
        }

        isCheckingSession = false
    }

    if (isCheckingSession) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF14243A)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "OSİ",
                color = Color(0xFFFF8A32),
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        return
    }

    when (currentPage) {

        "login" -> {
            LoginScreen(
                onLogin = { email, password ->

                    if (!isLoading) {
                        scope.launch {
                            isLoading = true
                            errorMessage = ""

                            when (
                                val result = authManager.login(
                                    email,
                                    password
                                )
                            ) {
                                is AuthResult.Success -> {
                                    saveSession(result.user)
                                }

                                is AuthResult.Error -> {
                                    errorMessage = result.message
                                    isLoading = false
                                }
                            }
                        }
                    }
                },
                onRegisterClick = {
                    errorMessage = ""
                    currentPage = "register"
                },
                errorMessage = errorMessage,
                isLoading = isLoading
            )
        }

        "register" -> {
            RegisterScreen(
                onRegister = { name, email, password ->

                    if (!isLoading) {
                        scope.launch {
                            isLoading = true
                            errorMessage = ""

                            when (
                                val result = authManager.register(
                                    name,
                                    email,
                                    password
                                )
                            ) {
                                is AuthResult.Success -> {
                                    saveSession(result.user)
                                }

                                is AuthResult.Error -> {
                                    errorMessage = result.message
                                    isLoading = false
                                }
                            }
                        }
                    }
                },
                onLoginClick = {
                    errorMessage = ""
                    currentPage = "login"
                },
                errorMessage = errorMessage,
                isLoading = isLoading
            )
        }

        "home" -> {
            val user = currentUser

            if (user != null) {
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {

                    OsiHomeScreen(
                        dao = database.carDao(),
                        favoriteDao = database.favoriteDao(),
                        userId = user.id
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 10.dp, end = 12.dp)
                            .background(
                                Color.White.copy(alpha = 0.95f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                preferences.edit().clear().apply()
                                currentUser = null
                                currentPage = "login"
                                errorMessage = ""
                            }
                            .padding(
                                horizontal = 12.dp,
                                vertical = 8.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Çıkış Yap",
                            color = Color(0xFF14243A),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF14243A)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Oturum bulunamadı.",
                        color = Color.White
                    )
                }
            }
        }
    }
}
