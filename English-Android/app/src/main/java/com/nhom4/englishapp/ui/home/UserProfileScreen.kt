package com.nhom4.englishapp.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    userName: String,
    userEmail: String,
    userLevel: Int,
    lessonsLearned: Int,
    averageScore: Double,
    avatarUrl: Any? = null,
    onUpdateProfile: (String, Any?) -> Unit = { _, _ -> },
    onChangePassword: (String, String) -> Unit = { _, _ -> },
    onLogout: () -> Unit = {}
) {
    // Sử dụng màu từ Theme hoặc màu custom
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondaryContainer

    var isEditing by remember { mutableStateOf(false) }
    var editedName by remember { mutableStateOf(userName) }
    var editedAvatar by remember { mutableStateOf(avatarUrl) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }

    // Khi userName hoặc avatarUrl thay đổi từ bên ngoài (ví dụ load từ API), cập nhật lại state local nếu không đang edit
    LaunchedEffect(userName, avatarUrl) {
        if (!isEditing) {
            editedName = userName
            editedAvatar = avatarUrl
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                editedAvatar = uri
            }
        }
    )

    if (showChangePasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showChangePasswordDialog = false },
            onConfirm = { old, new ->
                onChangePassword(old, new)
                showChangePasswordDialog = false
            }
        )
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(bottom = paddingValues.calculateBottomPadding())
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- 1. Header & Avatar Area ---
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp) // Tổng chiều cao bao gồm phần header và phần avatar lồi ra
            ) {
                // Nền cong phía trên
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 60.dp) // Chừa khoảng trống (1/2 avatar)
                        .clip(RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(primaryColor, secondaryColor)
                            )
                        )
                )

                // Avatar chồng lên ranh giới
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(editedAvatar ?: "https://ui-avatars.com/api/?name=${userName.replace(" ", "+")}&background=random&size=256")
                            .crossfade(true)
                            .build(),
                        contentDescription = "User Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .border(4.dp, Color.White, CircleShape)
                    )

                    // Hiển thị icon Camera khi đang edit
                    if (isEditing) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Change Avatar",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                
                // Nút Edit/Save ở góc phải trên cùng (trong phần Header)
                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopEnd) {
                    if (isEditing) {
                        Row {
                           IconButton(onClick = { 
                               // Cancel
                               isEditing = false
                               editedName = userName
                               editedAvatar = avatarUrl
                           }) {
                               Icon(Icons.Default.Close, contentDescription = "Cancel", tint = Color.White)
                           }
                           IconButton(onClick = {
                               // Save
                               isEditing = false
                               onUpdateProfile(editedName, editedAvatar)
                           }) {
                               Icon(Icons.Default.Check, contentDescription = "Save", tint = Color.White)
                           }
                        }
                    } else {
                        IconButton(onClick = { isEditing = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- 2. Thông tin chính ---
            if (isEditing) {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    label = { Text("Tên hiển thị") },
                    singleLine = true,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            } else {
                Text(
                    text = if (userName != editedName && !isEditing) editedName else userName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            
            Text(
                text = userEmail,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- 3. Cấp độ (Level Badge) ---
            LevelBadge(level = userLevel)

            Spacer(modifier = Modifier.height(32.dp))

            // --- 4. Thẻ thống kê ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatCard(
                    label = "Số bài đã học",
                    value = lessonsLearned.toString(),
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Điểm trung bình",
                    value = String.format("%.1f", averageScore),
                    icon = Icons.Default.Star,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // --- 5. Nút Đổi mật khẩu & Đăng xuất ---
            if (!isEditing) {
                OutlinedButton(
                    onClick = { showChangePasswordDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(
                        text = "Đổi mật khẩu",
                        modifier = Modifier.padding(vertical = 8.dp),
                        fontSize = MaterialTheme.typography.titleMedium.fontSize
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onLogout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF006080) // Màu xanh đậm như trong ảnh mẫu
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(
                        text = "Đăng xuất",
                        modifier = Modifier.padding(vertical = 8.dp),
                        fontSize = MaterialTheme.typography.titleMedium.fontSize
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ChangePasswordDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Đổi mật khẩu") },
        text = {
            Column {
                OutlinedTextField(
                    value = oldPassword,
                    onValueChange = { oldPassword = it },
                    label = { Text("Mật khẩu cũ") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Mật khẩu mới") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Xác nhận mật khẩu mới") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                if (error != null) {
                    Text(text = error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newPassword != confirmPassword) {
                        error = "Mật khẩu xác nhận không khớp"
                    } else if (newPassword.length < 6) {
                        error = "Mật khẩu phải có ít nhất 6 ký tự"
                    } else {
                        onConfirm(oldPassword, newPassword)
                    }
                }
            ) {
                Text("Xác nhận")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
fun LevelBadge(level: Int) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xFFFFF8E1), // Màu nền vàng nhạt
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFC107)), // Viền vàng
        modifier = Modifier.wrapContentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = Color(0xFFFFB300), // Icon vàng đậm
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Level $level",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF8F00) // Text vàng cam
            )
        }
    }
}

@Composable
fun StatCard(
    label: String, 
    value: String, 
    icon: ImageVector, 
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(120.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White) // Nền thẻ màu trắng
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = null, 
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value, 
                style = MaterialTheme.typography.headlineSmall, 
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = label, 
                style = MaterialTheme.typography.bodySmall, 
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UserProfileScreenPreview() {
    MaterialTheme {
        UserProfileScreen(
            userName = "Nguyễn Văn A",
            userEmail = "nguyen.van.a@gmail.com",
            userLevel = 5,
            lessonsLearned = 42,
            averageScore = 8.8
        )
    }
}
