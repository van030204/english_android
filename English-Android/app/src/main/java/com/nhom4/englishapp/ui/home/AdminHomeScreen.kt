package com.nhom4.englishapp.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AdminHomeScreen(onLogout: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Quản trị viên 👨‍💼",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { /* TODO: mở trang quản lý bài học */ },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Quản lý bài học") }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { /* TODO: mở trang quản lý bài test */ },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Quản lý bài kiểm tra") }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { /* TODO: mở danh sách người học */ },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Tiến độ học viên") }

        Spacer(Modifier.height(20.dp))

        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Đăng xuất")
        }
    }
}
