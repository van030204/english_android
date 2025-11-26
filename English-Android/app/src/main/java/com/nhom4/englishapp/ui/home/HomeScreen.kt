package com.nhom4.englishapp.ui.home

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit, 
    onNavigateToLesson: (String) -> Unit,
    onNavigateToTest: (String, String?) -> Unit
) {
    // Giả sử sau này bạn có lưu role vào SharedPreferences
    // val role = AuthManager.getUserRole(context) ?: "User"
    val role = "User" // Tạm thời gán cứng để test

    when (role) {
        "Admin" -> AdminHomeScreen(onLogout = onLogout)
        else -> UserHomeScreen(
            onLogout = onLogout, 
            onNavigateToLesson = onNavigateToLesson,
            onNavigateToTest = onNavigateToTest
        )
    }
}
