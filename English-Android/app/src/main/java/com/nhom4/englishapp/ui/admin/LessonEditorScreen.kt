package com.nhom4.englishapp.ui.admin

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.nhom4.englishapp.data.api.Lesson
import com.nhom4.englishapp.data.api.LessonPart
import com.nhom4.englishapp.data.api.QuickQuizData
import com.nhom4.englishapp.viewmodel.AdminViewModel
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonEditorScreen(
    lessonId: String? = null, // If null -> Create, else -> Edit
    onNavigateBack: () -> Unit,
    viewModel: AdminViewModel = viewModel()
) {
    val context = LocalContext.current
    
    // States
    var title by remember { mutableStateOf("") }
    var parts by remember { mutableStateOf(mutableListOf<LessonPart>()) }
    var isInitialLoad by remember { mutableStateOf(true) }
    var isFetching by remember { mutableStateOf(false) }

    // Load data
    LaunchedEffect(lessonId) {
        viewModel.initService(context)
        // Fetch tests để dùng cho Dropdown Final Test
        viewModel.fetchTests()
        
        if (lessonId != null && isInitialLoad) {
            isFetching = true
            // Tìm trong danh sách đã có trước
            val existingLesson = viewModel.lessons.find { it.id == lessonId }
            if (existingLesson != null) {
                title = existingLesson.title
                parts = existingLesson.parts.toMutableList()
                isFetching = false
            } else {
                // Nếu không tìm thấy, gọi API lấy chi tiết
                viewModel.fetchLessonById(lessonId) { lesson ->
                    if (lesson != null) {
                        title = lesson.title
                        parts = lesson.parts.toMutableList()
                    } else {
                        Toast.makeText(context, "Không thể tải thông tin bài học", Toast.LENGTH_SHORT).show()
                    }
                    isFetching = false
                }
            }
            isInitialLoad = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (lessonId == null) "Thêm bài học" else "Sửa bài học") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        // Clean data before sending: "" -> null for ObjectIds
                        val cleanedParts = parts.map { part ->
                            part.copy(
                                imageId = if (part.imageId.isNullOrBlank()) null else part.imageId,
                                audioId = if (part.audioId.isNullOrBlank()) null else part.audioId,
                                finalTestId = if (part.finalTestId.isNullOrBlank()) null else part.finalTestId,
                                quickQuiz = if (part.type == "QUICK_QUIZ") part.quickQuiz else null
                            )
                        }

                        val newLesson = Lesson(
                            id = lessonId,
                            title = title,
                            parts = cleanedParts,
                            createdAt = ""
                        )
                        if (lessonId == null) {
                            viewModel.createLesson(newLesson) {
                                Toast.makeText(context, "Tạo thành công", Toast.LENGTH_SHORT).show()
                                onNavigateBack()
                            }
                        } else {
                            viewModel.updateLesson(lessonId, newLesson) {
                                Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                                // Fetch again to update the list in AdminDashboard
                                viewModel.fetchLessons()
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
        if (isFetching) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tiêu đề bài học") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Danh sách các phần (Parts)", style = MaterialTheme.typography.titleMedium)
                
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    itemsIndexed(parts) { index, part ->
                        LessonPartItem(
                            part = part,
                            index = index,
                            onUpdate = { updatedPart ->
                                parts = parts.toMutableList().apply { set(index, updatedPart) }
                            },
                            onDelete = {
                                parts = parts.toMutableList().apply { removeAt(index) }
                            },
                            viewModel = viewModel
                        )
                    }
                    item {
                        Button(
                            onClick = {
                                parts = parts.toMutableList().apply {
                                    add(LessonPart(type = "GRAMMAR", textContent = ""))
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Thêm phần mới")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LessonPartItem(
    part: LessonPart,
    index: Int,
    onUpdate: (LessonPart) -> Unit,
    onDelete: () -> Unit,
    viewModel: AdminViewModel
) {
    val context = LocalContext.current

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
                Text("Phần ${index + 1}", style = MaterialTheme.typography.titleSmall)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }

            // Type Selector
            val types = listOf(
                "VOCABULARY" to "Từ vựng",
                "GRAMMAR" to "Ngữ pháp",
                "READING" to "Bài đọc",
                "LISTENING" to "Bài nghe",
                "EXAMPLE" to "Ví dụ",
                "QUICK_QUIZ" to "Kiểm tra nhanh",
                "FINAL_TEST" to "Final Test"
            )
            
            var expandedType by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { expandedType = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(types.find { it.first == part.type }?.second ?: part.type)
                }
                DropdownMenu(expanded = expandedType, onDismissRequest = { expandedType = false }) {
                    types.forEach { (typeKey, typeLabel) ->
                        DropdownMenuItem(
                            text = { Text(typeLabel) },
                            onClick = {
                                val newPart = part.copy(
                                    type = typeKey,
                                    quickQuiz = if (typeKey == "QUICK_QUIZ" && part.quickQuiz == null) 
                                        QuickQuizData(options = listOf("", "", "", "")) 
                                        else part.quickQuiz
                                )
                                onUpdate(newPart)
                                expandedType = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (part.type == "QUICK_QUIZ") {
                QuickQuizEditor(
                    quiz = part.quickQuiz ?: QuickQuizData(),
                    onUpdate = { updatedQuiz ->
                        onUpdate(part.copy(quickQuiz = updatedQuiz))
                    }
                )
            } else if (part.type == "FINAL_TEST") {
                // Final Test Dropdown Selector
                var expandedTest by remember { mutableStateOf(false) }
                val selectedTest = viewModel.tests.find { it.id == part.finalTestId }
                
                Column {
                    Text("Chọn bài Test cuối bài:", style = MaterialTheme.typography.bodySmall)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { expandedTest = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = selectedTest?.title ?: "Chọn bài Test...")
                        }
                        DropdownMenu(
                            expanded = expandedTest,
                            onDismissRequest = { expandedTest = false },
                             modifier = Modifier.heightIn(max = 300.dp) // Limit height for scrolling
                        ) {
                            if (viewModel.tests.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Không có bài test nào") },
                                    onClick = { expandedTest = false }
                                )
                            }
                            viewModel.tests.forEach { test ->
                                DropdownMenuItem(
                                    text = { Text(test.title) },
                                    onClick = {
                                        onUpdate(part.copy(finalTestId = test.id))
                                        expandedTest = false
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                // Standard Content Editor
                OutlinedTextField(
                    value = part.textContent ?: "",
                    onValueChange = { onUpdate(part.copy(textContent = it)) },
                    label = { Text("Nội dung văn bản") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Image Upload
                FileUploader(
                    label = "Ảnh (Image ID)",
                    currentId = part.imageId,
                    onUpload = { fileId -> onUpdate(part.copy(imageId = fileId)) },
                    viewModel = viewModel
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Audio Upload
                FileUploader(
                    label = "Audio (Audio ID)",
                    currentId = part.audioId,
                    onUpload = { fileId -> onUpdate(part.copy(audioId = fileId)) },
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun QuickQuizEditor(
    quiz: QuickQuizData,
    onUpdate: (QuickQuizData) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF7FAFF))
            .border(1.dp, Color(0xFFCCE5FF))
            .padding(8.dp)
    ) {
        OutlinedTextField(
            value = quiz.questionText,
            onValueChange = { onUpdate(quiz.copy(questionText = it)) },
            label = { Text("Câu hỏi") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Quiz Type
        var expandedType by remember { mutableStateOf(false) }
        Box {
            OutlinedButton(onClick = { expandedType = true }) {
                Text(if (quiz.quizType == "MULTIPLE_CHOICE") "Trắc nghiệm" else "Điền từ")
            }
            DropdownMenu(expanded = expandedType, onDismissRequest = { expandedType = false }) {
                DropdownMenuItem(
                    text = { Text("Trắc nghiệm") },
                    onClick = { onUpdate(quiz.copy(quizType = "MULTIPLE_CHOICE")); expandedType = false }
                )
                DropdownMenuItem(
                    text = { Text("Điền từ") },
                    onClick = { onUpdate(quiz.copy(quizType = "FILL_IN_THE_BLANK")); expandedType = false }
                )
            }
        }

        if (quiz.quizType == "MULTIPLE_CHOICE") {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Lựa chọn (A, B, C, D):")
            val options = quiz.options ?: listOf("", "", "", "")
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    options.take(2).forEachIndexed { i, opt ->
                        OutlinedTextField(
                            value = opt,
                            onValueChange = { newText ->
                                val newOptions = options.toMutableList()
                                newOptions[i] = newText
                                onUpdate(quiz.copy(options = newOptions))
                            },
                            label = { Text(if (i==0) "A" else "B") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    options.drop(2).take(2).forEachIndexed { i, opt ->
                        OutlinedTextField(
                            value = opt,
                            onValueChange = { newText ->
                                val newOptions = options.toMutableList()
                                newOptions[i + 2] = newText
                                onUpdate(quiz.copy(options = newOptions))
                            },
                            label = { Text(if (i==0) "C" else "D") },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = quiz.correctAnswer,
            onValueChange = { onUpdate(quiz.copy(correctAnswer = it)) },
            label = { Text(if(quiz.quizType == "MULTIPLE_CHOICE") "Đáp án đúng (VD: A)" else "Đáp án đúng") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun FileUploader(
    label: String,
    currentId: String?,
    onUpload: (String) -> Unit,
    viewModel: AdminViewModel
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            // Create temp file from uri
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                // Get MIME type to determine extension
                val mimeType = context.contentResolver.getType(uri)
                val extension = when(mimeType) {
                    "image/png" -> "png"
                    "image/jpeg" -> "jpg"
                    "audio/mpeg" -> "mp3"
                    else -> "bin"
                }
                
                val file = File(context.cacheDir, "upload_${System.currentTimeMillis()}.$extension")
                val outputStream = FileOutputStream(file)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                viewModel.uploadFile(file) { fileId ->
                    if (fileId != null) {
                        onUpload(fileId)
                        Toast.makeText(context, "Upload thành công!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Upload thất bại", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi xử lý file: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = currentId ?: "",
            onValueChange = { onUpload(it) }, // Allow manual input
            label = { Text(label) },
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Button(onClick = { launcher.launch("*/*") }) {
            Text("Upload")
        }
    }
}
