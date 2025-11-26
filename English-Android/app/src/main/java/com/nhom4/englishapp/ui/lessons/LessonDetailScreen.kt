package com.nhom4.englishapp.ui.lessons

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.nhom4.englishapp.data.api.LessonPart
import com.nhom4.englishapp.data.api.QuickQuizData
import com.nhom4.englishapp.data.api.RetrofitClient
import com.nhom4.englishapp.data.local.AuthManager
import com.nhom4.englishapp.viewmodel.LessonDetailState
import com.nhom4.englishapp.viewmodel.LessonDetailViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.concurrent.TimeUnit

class LessonDetailViewModelFactory(private val context: Context, private val lessonId: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LessonDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LessonDetailViewModel(context.applicationContext, lessonId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LessonDetailScreen(lessonId: String, onNavigateToTest: (String) -> Unit, onNavigateHome: () -> Unit) {
    val context = LocalContext.current
    val viewModel: LessonDetailViewModel = viewModel(factory = LessonDetailViewModelFactory(context.applicationContext, lessonId))
    val state by viewModel.state.collectAsState()

    // Kiểm tra quyền Admin
    val isAdmin = remember {
        val role = AuthManager.getRole(context)
        role.equals("Admin", ignoreCase = true)
    }

    Scaffold(
        topBar = {
            val lessonTitle = (state as? LessonDetailState.Content)?.lesson?.title ?: "Nội dung bài học"
            TopAppBar(title = { Text(lessonTitle) })
        }
    ) { paddingValues ->
        Box(modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()) {
            when (val currentState = state) {
                is LessonDetailState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is LessonDetailState.Error -> Text(text = currentState.message, modifier = Modifier.align(Alignment.Center))
                is LessonDetailState.Content -> {
                    val lesson = currentState.lesson
                    if (lesson.parts.isEmpty()) {
                        Text("Bài học này chưa có nội dung.", modifier = Modifier.align(Alignment.Center))
                    } else {
                        val pagerState = rememberPagerState(pageCount = { lesson.parts.size })
                        val coroutineScope = rememberCoroutineScope()

                        Column(modifier = Modifier.fillMaxSize()) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.weight(1f)
                            ) { page ->
                                val part = lesson.parts[page]
                                LessonPartContent(
                                    part = part,
                                    onNavigateToTest = onNavigateToTest,
                                    isAdmin = isAdmin
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (pagerState.currentPage > 0) {
                                    IconButton(onClick = {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                        }
                                    }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous")
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(48.dp))
                                }

                                Text("${pagerState.currentPage + 1} / ${lesson.parts.size}")

                                Button(onClick = {
                                    if (pagerState.currentPage < lesson.parts.size - 1) {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                        }
                                    } else {
                                        onNavigateHome()
                                    }
                                }) {
                                    if (pagerState.currentPage < lesson.parts.size - 1) {
                                        Text("Tiếp theo")
                                        Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = "Next")
                                    } else {
                                        Text("Hoàn thành")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LessonPartContent(part: LessonPart, onNavigateToTest: (String) -> Unit, isAdmin: Boolean = false) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val partTypeDisplay = when (part.type.uppercase()) {
            "VOCABULARY" -> "Từ Vựng"
            "GRAMMAR" -> "Ngữ Pháp"
            "READING" -> "Bài Đọc"
            "LISTENING" -> "Bài Nghe"
            "EXAMPLE" -> "Ví Dụ"
            "QUICK_QUIZ" -> "Kiểm Tra Nhanh"
            "FINAL_TEST" -> "Bài Tập Tổng Kết"
            else -> part.type
        }
        Text(partTypeDisplay, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        if (!part.imageId.isNullOrBlank()) {
            AsyncImage(
                model = RetrofitClient.getFileUrl(part.imageId),
                contentDescription = "Lesson Part Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (!part.audioId.isNullOrBlank()) {
            AudioPlayer(audioFileId = part.audioId)
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (!part.textContent.isNullOrBlank()) {
            Text(text = part.textContent, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (part.quickQuiz != null) {
            QuickQuizView(quiz = part.quickQuiz, isAdmin = isAdmin)
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (part.type.uppercase() == "FINAL_TEST") {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Bạn đã hoàn thành phần lý thuyết. Hãy sẵn sàng cho bài kiểm tra cuối bài học!", textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))
            
            if (isAdmin && !part.finalTestId.isNullOrBlank()) {
                Text(
                    text = "[Admin] Final Test ID: ${part.finalTestId}",
                    color = Color.Blue,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (!part.finalTestId.isNullOrBlank()) {
                Button(onClick = { onNavigateToTest(part.finalTestId) }) {
                    Text("Bắt đầu bài kiểm tra")
                }
            } else {
                Text("Bài kiểm tra cho phần này chưa có sẵn.")
            }
        }
    }
}


@Composable
fun QuickQuizView(quiz: QuickQuizData, isAdmin: Boolean = false) {
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var fillInBlankAnswer by remember { mutableStateOf("") }
    var showResult by remember { mutableStateOf(false) }

    val isCorrect = when (quiz.quizType) {
        "MULTIPLE_CHOICE" -> {
            val selected = selectedOption?.trim() ?: ""
            val correct = quiz.correctAnswer.trim()
            
            val contentMatch = selected.equals(correct, ignoreCase = true) || 
                               selected.startsWith(correct + ".", ignoreCase = true)
            
            val indexMatch = quiz.options?.let { options ->
                val index = options.indexOf(selectedOption)
                if (index >= 0) {
                    val charCode = 'A' + index
                    val letter = charCode.toString()
                    letter.equals(correct, ignoreCase = true)
                } else false
            } ?: false

            contentMatch || indexMatch
        }
        "FILL_IN_THE_BLANK" -> {
            fillInBlankAnswer.trim().equals(quiz.correctAnswer.trim(), ignoreCase = true)
        }
        else -> false
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            // REMOVED "--- ADMIN VIEW ---" Text here

            if (!quiz.imageId.isNullOrBlank()) {
                AsyncImage(
                    model = RetrofitClient.getFileUrl(quiz.imageId),
                    contentDescription = "Quiz Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            if (!quiz.audioId.isNullOrBlank()) {
                AudioPlayer(audioFileId = quiz.audioId)
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(quiz.questionText, style = MaterialTheme.typography.titleMedium)
            
            if (isAdmin) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Đáp án đúng: ${quiz.correctAnswer}",
                    color = Color(0xFF006400), // Dark Green
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (quiz.quizType) {
                "MULTIPLE_CHOICE" -> {
                    quiz.options?.forEach { option ->
                        val isThisOptionCorrect = if (isAdmin) {
                            // Check logic hiển thị cho admin
                            val correct = quiz.correctAnswer.trim()
                            option.trim().equals(correct, ignoreCase = true) || 
                            option.trim().startsWith(correct + ".", ignoreCase = true)
                        } else false

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isAdmin && isThisOptionCorrect) 
                                        Modifier.background(Color(0xFFE8F5E9)) // Highlight nhẹ background
                                    else Modifier
                                )
                                .selectable(
                                    selected = selectedOption == option,
                                    onClick = { if (!showResult) selectedOption = option }
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedOption == option,
                                onClick = { if (!showResult) selectedOption = option },
                                enabled = !showResult
                            )
                            Text(
                                text = option, 
                                modifier = Modifier.padding(start = 8.dp),
                                fontWeight = if (isAdmin && isThisOptionCorrect) FontWeight.Bold else FontWeight.Normal,
                                color = if (isAdmin && isThisOptionCorrect) Color(0xFF2E7D32) else Color.Unspecified
                            )
                        }
                    }
                }
                "FILL_IN_THE_BLANK" -> {
                    OutlinedTextField(
                        value = fillInBlankAnswer,
                        onValueChange = { if (!showResult) fillInBlankAnswer = it },
                        label = { Text("Điền câu trả lời") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !showResult
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = { showResult = true }, enabled = !showResult && (selectedOption != null || fillInBlankAnswer.isNotBlank())) {
                Text("Kiểm tra")
            }

            if (showResult) {
                Spacer(modifier = Modifier.height(16.dp))
                val resultText = if (isCorrect) {
                    "Chính xác!"
                } else {
                    val correct = quiz.correctAnswer.trim()
                    // Logic tìm text đầy đủ của đáp án
                    var fullText = quiz.options?.find { 
                        val opt = it.trim()
                        opt.equals(correct, ignoreCase = true) || opt.startsWith(correct + ".", ignoreCase = true)
                    }
                    
                    if (fullText == null && correct.length == 1 && quiz.options != null) {
                        val char = correct.uppercase().first()
                        if (char in 'A'..'Z') {
                            val index = char - 'A'
                            if (index >= 0 && index < quiz.options!!.size) {
                                fullText = quiz.options!![index]
                            }
                        }
                    }
                    
                    val displayAnswer = if (fullText != null) "$correct. $fullText" else correct
                    "Sai rồi. Đáp án đúng là: $displayAnswer"
                }
                val resultColor = if (isCorrect) Color(0xFF2E7D32) else Color.Red 
                Text(resultText, color = resultColor, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AudioPlayer(audioFileId: String) {
    val context = LocalContext.current
    val audioUrl = RetrofitClient.getFileUrl(audioFileId)

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0f) }
    var totalDuration by remember { mutableStateOf(0f) }
    var isPlayerReady by remember { mutableStateOf(false) }

    DisposableEffect(audioUrl) {
        val player = MediaPlayer()
        try {
            player.setDataSource(audioUrl)
            player.setOnErrorListener { _, what, extra ->
                val errorMsg = when (what) {
                    MediaPlayer.MEDIA_ERROR_SERVER_DIED -> "Server died"
                    MediaPlayer.MEDIA_ERROR_UNKNOWN -> "Unknown media error"
                    else -> "Error ($what, $extra)"
                }
                Log.e("AudioPlayer", "MediaPlayer Error: $errorMsg for URL: $audioUrl")
                Toast.makeText(context, "Lỗi: Không thể phát file audio.", Toast.LENGTH_LONG).show()
                isPlayerReady = false
                true
            }
            player.setOnPreparedListener {
                Log.d("AudioPlayer", "MediaPlayer Prepared for $audioUrl")
                totalDuration = it.duration.toFloat()
                mediaPlayer = player
                isPlayerReady = true
            }
            player.prepareAsync()
        } catch (e: IOException) {
            Log.e("AudioPlayer", "Set data source failed for $audioUrl", e)
        } catch (e: Exception) {
            Log.e("AudioPlayer", "An unexpected error occurred", e)
        }

        onDispose {
            mediaPlayer?.release()
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying && mediaPlayer?.isPlaying == true) {
            currentPosition = mediaPlayer!!.currentPosition.toFloat()
            delay(1000)
        }
        if (isPlaying && mediaPlayer?.isPlaying == false) {
            isPlaying = false
            currentPosition = 0f // Reset về đầu
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    mediaPlayer?.let {
                        if (it.isPlaying) {
                            it.pause()
                        } else {
                            it.start()
                        }
                        isPlaying = it.isPlaying
                    }
                }, enabled = isPlayerReady) {
                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pause")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Slider(
                        value = currentPosition,
                        onValueChange = { newValue ->
                            currentPosition = newValue
                            mediaPlayer?.seekTo(newValue.toInt())
                        },
                        valueRange = 0f..if (totalDuration > 0) totalDuration else 1f
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatDuration(currentPosition.toLong()))
                        Text(formatDuration(totalDuration.toLong()))
                    }
                }
            }
        }
    }
}

private fun formatDuration(millis: Long): String {
    val minutes = TimeUnit.MILLISECONDS.toMinutes(millis)
    val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60
    return String.format("%02d:%02d", minutes, seconds)
}
