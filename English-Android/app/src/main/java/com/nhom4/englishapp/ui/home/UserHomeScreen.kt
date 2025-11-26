package com.nhom4.englishapp.ui.home

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nhom4.englishapp.data.local.AuthManager
import com.nhom4.englishapp.viewmodel.AuthViewModel
import com.nhom4.englishapp.viewmodel.HomeState
import com.nhom4.englishapp.viewmodel.HomeViewModel
import com.nhom4.englishapp.viewmodel.HomeViewModelFactory
import com.nhom4.englishapp.viewmodel.LessonItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserHomeScreen(
    onLogout: () -> Unit, 
    onNavigateToLesson: (String) -> Unit,
    onNavigateToTest: (String, String?) -> Unit // New callback
) {
    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(context.applicationContext))
    val authViewModel: AuthViewModel = viewModel() // ViewModel cho đổi mật khẩu
    
    val homeState by viewModel.homeState.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }

    // Lấy thông tin đã lưu từ SharedPreferences
    val savedName = AuthManager.getUserName(context) ?: "Người dùng"
    val savedAvatar = AuthManager.getUserAvatar(context)
    val savedEmail = AuthManager.getCurrentEmail(context) ?: "user@email.com"

    // Thêm state cục bộ để lưu tên người dùng tạm thời
    var currentUserName by remember { mutableStateOf(savedName) }
    var currentUserEmail by remember { mutableStateOf(savedEmail) }
    var currentUserAvatar by remember { mutableStateOf<Any?>(savedAvatar) }
    
    // Khi savedName hoặc savedEmail thay đổi từ AuthManager (do đăng nhập lại), cập nhật lại state
    LaunchedEffect(savedName, savedEmail, savedAvatar) {
        currentUserName = savedName
        currentUserEmail = savedEmail
        currentUserAvatar = savedAvatar
    }

    LaunchedEffect(Unit) {
        viewModel.loadUserData()
        
        // Lắng nghe kết quả đổi mật khẩu
        authViewModel.changePasswordResult = { success, message ->
             Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Trang chủ") },
                    label = { Text("Trang chủ") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.History, contentDescription = "Lịch sử") },
                    label = { Text("Lịch sử") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Hồ sơ") },
                    label = { Text("Hồ sơ") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (val state = homeState) {
                is HomeState.Loading -> CircularProgressIndicator()
                is HomeState.Error -> Text("❌ ${state.message}")
                is HomeState.Content -> {
                    when (selectedTab) {
                        0 -> {
                            // --- Tab Trang Chủ (Danh sách bài học) ---
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                item {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "Xin chào, $currentUserName",
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))

                                        state.userProgress?.let { progress ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(16.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Cấp độ hiện tại", style = MaterialTheme.typography.labelMedium)
                                                        Text(
                                                            text = "Level ${progress.level}",
                                                            style = MaterialTheme.typography.titleLarge,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                    Column(horizontalAlignment = Alignment.End) {
                                                        Text("Điểm trung bình", style = MaterialTheme.typography.labelMedium)
                                                        Text(
                                                            text = "${String.format("%.1f", progress.averageStars)} ⭐",
                                                            style = MaterialTheme.typography.titleMedium
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(24.dp))
                                        }
                                    }

                                    Text("Danh sách bài học", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(16.dp))
                                }

                                items(state.lessons.size) { index ->
                                    LessonCard(lessonItem = state.lessons[index], onNavigateToLesson = onNavigateToLesson)
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                        }
                        1 -> {
                            // --- Tab Lịch Sử ---
                            TestHistoryScreen(
                                history = state.history,
                                onRetakeTest = onNavigateToTest
                            )
                        }
                        2 -> {
                            // --- Tab Hồ Sơ ---
                            val userProgress = state.userProgress
                            UserProfileScreen(
                                userName = currentUserName, 
                                userEmail = currentUserEmail, 
                                userLevel = userProgress?.level ?: 1,
                                lessonsLearned = state.lessons.count { (it.currentScore ?: 0.0) >= 50 }, // Tính số bài đã hoàn thành
                                averageScore = (userProgress?.averageStars ?: 0.0) * 20, // Quy đổi lại về thang 100
                                avatarUrl = currentUserAvatar,
                                onUpdateProfile = { newName, newAvatar ->
                                    currentUserName = newName
                                    val avatarStr = newAvatar?.toString() // Chuyển đổi Uri hoặc String thành String để lưu
                                    if (newAvatar != null) {
                                        currentUserAvatar = newAvatar
                                    }
                                    // Lưu vào SharedPreferences để tồn tại sau khi tắt app/logout
                                    AuthManager.saveUserInfo(context, newName, avatarStr)
                                },
                                onChangePassword = { oldPass, newPass ->
                                    authViewModel.changePassword(context, oldPass, newPass)
                                },
                                onLogout = onLogout // Truyền onLogout vào UserProfileScreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserProgressCard(progress: com.nhom4.englishapp.viewmodel.UserProgressSummary?) {
    if (progress == null) return
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Tổng quan tiến độ", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Row {
                Text("Cấp độ: ${progress.level}", modifier = Modifier.weight(1f))
                Text("Số sao: ${String.format("%.1f", progress.averageStars)} ⭐")
            }
        }
    }
}

@Composable
fun LessonCard(lessonItem: LessonItem, onNavigateToLesson: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = lessonItem.isUnlocked) {
                lessonItem.lesson.id?.let { onNavigateToLesson(it) }
            },
        colors = CardDefaults.cardColors(
            containerColor = if (lessonItem.isUnlocked) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon trạng thái
            Box(
                modifier = Modifier.size(40.dp).background(if(lessonItem.isUnlocked) Color(0xFFE0E0E0) else Color.Gray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (!lessonItem.isUnlocked) {
                    Icon(Icons.Default.Lock, contentDescription = "Khóa", tint = Color.White)
                }
                // SỬA LỖI: Hiển thị Check xanh nếu bài HIỆN TẠI đã hoàn thành (>= 50)
                else if (lessonItem.currentScore != null && lessonItem.currentScore >= 50) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Hoàn thành", tint = Color.Green)
                } else {
                    // Đã mở khóa nhưng chưa hoàn thành hoặc điểm thấp
                    Icon(Icons.Default.Star, contentDescription = "Chưa hoàn thành", tint = Color.Blue)
                }
            }
            Spacer(Modifier.width(16.dp))
            // Tiêu đề và điểm
            Column(modifier = Modifier.weight(1f)) {
                Text(lessonItem.lesson.title, fontWeight = FontWeight.Bold)
                
                // SỬA LỖI: Hiển thị điểm của bài hiện tại thay vì điểm mở khóa
                if (lessonItem.currentScore != null) {
                     Text("Điểm cao nhất: ${lessonItem.currentScore}", color = if(lessonItem.currentScore >= 50) Color(0xFF2E7D32) else Color.Red)
                } else if (lessonItem.isUnlocked) {
                    Text("Chưa làm bài kiểm tra", style = MaterialTheme.typography.bodySmall)
                } else {
                     Text("Hoàn thành bài trước để mở khóa", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
