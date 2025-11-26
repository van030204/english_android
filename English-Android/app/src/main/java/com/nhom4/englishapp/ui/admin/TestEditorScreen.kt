package com.nhom4.englishapp.ui.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nhom4.englishapp.data.api.Question
import com.nhom4.englishapp.data.api.Test
import com.nhom4.englishapp.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestEditorScreen(
    testId: String? = null,
    onNavigateBack: () -> Unit,
    viewModel: AdminViewModel = viewModel()
) {
    val context = LocalContext.current

    // States
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var createdAt by remember { mutableStateOf("") } // Added state for createdAt
    var questions by remember { mutableStateOf(mutableListOf<Question>()) }
    var isInitialLoad by remember { mutableStateOf(true) }

    // Error handling
    LaunchedEffect(viewModel.errorMessage.value) {
        viewModel.errorMessage.value?.let {
            Toast.makeText(context, "Lỗi: $it", Toast.LENGTH_LONG).show()
            viewModel.errorMessage.value = null
        }
    }

    // Load Data
    LaunchedEffect(testId) {
        viewModel.initService(context)
        if (testId != null && isInitialLoad) {
            viewModel.fetchTestById(testId) { test ->
                if (test != null) {
                    title = test.title
                    description = test.description ?: ""
                    questions = (test.questions ?: emptyList()).toMutableList()
                    createdAt = test.createdAt // Preserve createdAt
                }
                isInitialLoad = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (testId == null) "Thêm bài Test" else "Sửa bài Test") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        // Clean data
                        val cleanedQuestions = questions.map { q ->
                            q.copy(
                                id = if (q.id.isNullOrBlank()) null else q.id, // Let backend generate ID if new
                                imageId = if (q.imageId.isNullOrBlank()) null else q.imageId
                            )
                        }

                        val newTest = Test(
                            id = testId,
                            title = title,
                            description = description,
                            createdAt = createdAt, // Use preserved createdAt (empty if new)
                            questions = cleanedQuestions
                        )

                        if (testId == null) {
                            viewModel.createTest(newTest) {
                                Toast.makeText(context, "Tạo bài test thành công", Toast.LENGTH_SHORT).show()
                                onNavigateBack()
                            }
                        } else {
                            viewModel.updateTest(testId, newTest) {
                                Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                                onNavigateBack()
                            }
                        }
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Tiêu đề") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Mô tả") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Danh sách câu hỏi", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                itemsIndexed(questions) { index, question ->
                    QuestionEditorItem(
                        question = question,
                        index = index,
                        onUpdate = { updated ->
                            questions = questions.toMutableList().apply { set(index, updated) }
                        },
                        onDelete = {
                            questions = questions.toMutableList().apply { removeAt(index) }
                        },
                        viewModel = viewModel
                    )
                }
                item {
                    Button(
                        onClick = {
                            questions = questions.toMutableList().apply {
                                add(Question(id = null, questionText = "", type = "mcq", options = listOf("", "", "", "")))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Thêm câu hỏi")
                    }
                }
            }
        }
    }
}

@Composable
fun QuestionEditorItem(
    question: Question,
    index: Int,
    onUpdate: (Question) -> Unit,
    onDelete: () -> Unit,
    viewModel: AdminViewModel
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Câu hỏi ${index + 1}", style = MaterialTheme.typography.titleSmall)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }

            OutlinedTextField(
                value = question.questionText,
                onValueChange = { onUpdate(question.copy(questionText = it)) },
                label = { Text("Nội dung câu hỏi") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Image Upload for Question
            FileUploader(
                label = "Ảnh câu hỏi (Optional)",
                currentId = question.imageId,
                onUpload = { fileId -> onUpdate(question.copy(imageId = fileId)) },
                viewModel = viewModel
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Type Selector
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Loại: ")
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(
                    selected = question.type == "mcq",
                    onClick = { onUpdate(question.copy(type = "mcq", options = listOf("", "", "", ""))) },
                    label = { Text("Trắc nghiệm") }
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(
                    selected = question.type == "written",
                    onClick = { onUpdate(question.copy(type = "written", options = emptyList())) },
                    label = { Text("Tự luận") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (question.type == "mcq") {
                Text("Các lựa chọn (A, B, C, D):", style = MaterialTheme.typography.bodySmall)
                val options = question.options.toMutableList()
                // Ensure exactly 4 options for simplicity
                while (options.size < 4) options.add("")
                
                options.forEachIndexed { i, opt ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "${('A' + i)}.", modifier = Modifier.width(24.dp))
                        OutlinedTextField(
                            value = opt,
                            onValueChange = { newVal ->
                                options[i] = newVal
                                onUpdate(question.copy(options = options))
                            },
                            modifier = Modifier.weight(1f).padding(vertical = 4.dp)
                        )
                        // Radio to select correct answer
                        RadioButton(
                            selected = question.correctAnswer == opt && opt.isNotBlank(),
                            onClick = { onUpdate(question.copy(correctAnswer = opt)) }
                        )
                    }
                }
                Text("Chọn Radio bên cạnh đáp án đúng.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            } else {
                // Written
                OutlinedTextField(
                    value = question.correctAnswer,
                    onValueChange = { onUpdate(question.copy(correctAnswer = it)) },
                    label = { Text("Đáp án mẫu (để chấm điểm)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
