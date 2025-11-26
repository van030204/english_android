package com.nhom4.englishapp.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nhom4.englishapp.data.api.Lesson
import com.nhom4.englishapp.data.api.Test
import com.nhom4.englishapp.data.api.UserAdminView
import com.nhom4.englishapp.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onLogout: () -> Unit,
    onNavigateToLessonEditor: (String?) -> Unit,
    onNavigateToLessonDetail: (String) -> Unit,
    onNavigateToTestEditor: (String?) -> Unit, // Added
    onNavigateToTestDetail: (String) -> Unit, // Added
    viewModel: AdminViewModel = viewModel()
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.initService(context)
        viewModel.fetchLessons()
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Bài học", "Bài Test", "Người học")
    
    // Dialog State
    var showDeleteDialog by remember { mutableStateOf(false) }
    var itemToDeleteId by remember { mutableStateOf<String?>(null) }

    if (showDeleteDialog && itemToDeleteId != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Xác nhận xóa") },
            text = { Text("Bạn có chắc chắn muốn xóa mục này không? Hành động này không thể hoàn tác.") },
            confirmButton = {
                TextButton(onClick = {
                    if (selectedTabIndex == 0) {
                        viewModel.deleteLesson(itemToDeleteId!!)
                    } else if (selectedTabIndex == 1) {
                        viewModel.deleteTest(itemToDeleteId!!)
                    }
                    showDeleteDialog = false
                    itemToDeleteId = null
                }) {
                    Text("Xóa", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Hủy") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard") },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Logout", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTabIndex == index,
                        onClick = { 
                            selectedTabIndex = index 
                            when(index) {
                                0 -> viewModel.fetchLessons()
                                1 -> viewModel.fetchTests()
                                2 -> viewModel.fetchUsers()
                            }
                        },
                        label = { Text(title) },
                        icon = {
                             when (index) {
                                 0 -> Icon(Icons.Default.Edit, contentDescription = null)
                                 1 -> Icon(Icons.Default.Edit, contentDescription = null)
                                 2 -> Icon(Icons.Default.Person, contentDescription = null)
                                 else -> Icon(Icons.Default.Add, contentDescription = null)
                             }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTabIndex == 0) {
                FloatingActionButton(onClick = { onNavigateToLessonEditor(null) }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Lesson")
                }
            } else if (selectedTabIndex == 1) {
                 FloatingActionButton(onClick = { onNavigateToTestEditor(null) }) { // Added
                    Icon(Icons.Default.Add, contentDescription = "Add Test")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (viewModel.isLoading.value) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                when (selectedTabIndex) {
                    0 -> LessonsTab(
                        lessons = viewModel.lessons, 
                        onEdit = { lessonId -> onNavigateToLessonEditor(lessonId) },
                        onDelete = { id -> 
                            itemToDeleteId = id
                            showDeleteDialog = true
                        },
                        onDetail = { lessonId -> onNavigateToLessonDetail(lessonId) }
                    )
                    1 -> TestsTab(
                        tests = viewModel.tests, 
                        onEdit = { testId -> onNavigateToTestEditor(testId) }, // Added
                        onDetail = { testId -> onNavigateToTestDetail(testId) }, // Added
                        onDelete = { id -> 
                            itemToDeleteId = id
                            showDeleteDialog = true
                        }
                    )
                    2 -> UsersTab(viewModel.users)
                }
            }
        }
    }
}

@Composable
fun LessonsTab(lessons: List<Lesson>, onEdit: (String) -> Unit, onDelete: (String) -> Unit, onDetail: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        items(lessons) { lesson ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = lesson.title, style = MaterialTheme.typography.titleMedium)
                        Text(text = "Parts: ${lesson.parts.size}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row {
                        IconButton(onClick = { lesson.id?.let { onDetail(it) } }) {
                            Icon(Icons.Default.Visibility, contentDescription = "Detail", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { lesson.id?.let { onEdit(it) } }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { lesson.id?.let { onDelete(it) } }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TestsTab(tests: List<Test>, onEdit: (String) -> Unit, onDetail: (String) -> Unit, onDelete: (String) -> Unit) { // Added onDetail
    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        items(tests) { test ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = test.title, style = MaterialTheme.typography.titleMedium)
                        Text(text = test.description, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                    }
                    Row {
                        IconButton(onClick = { test.id?.let { onDetail(it) } }) { // Added
                            Icon(Icons.Default.Visibility, contentDescription = "Detail", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { test.id?.let { onEdit(it) } }) { // Added
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { test.id?.let { onDelete(it) } }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UsersTab(users: List<UserAdminView>) {
    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        items(users) { user ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = user.fullName, style = MaterialTheme.typography.titleMedium)
                    Text(text = user.email, style = MaterialTheme.typography.bodyMedium)
                    Text(text = "Role: ${user.role}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    user.progress?.let {
                        Text(text = "Level: ${it.level}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Average Stars: ${it.averageStars}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
