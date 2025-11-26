package com.nhom4.englishapp.ui.test

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.nhom4.englishapp.data.api.Question
import com.nhom4.englishapp.data.api.RetrofitClient
import com.nhom4.englishapp.data.local.AuthManager
import com.nhom4.englishapp.viewmodel.TestState
import com.nhom4.englishapp.viewmodel.TestViewModel
import kotlinx.coroutines.delay
import java.io.IOException
import java.util.concurrent.TimeUnit

class TestViewModelFactory(
    private val context: Context,
    private val testId: String,
    private val lessonId: String?
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TestViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TestViewModel(context, testId, lessonId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestScreen(
    testId: String,
    lessonId: String? = null,
    onTestFinished: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: TestViewModel =
        viewModel(factory = TestViewModelFactory(context.applicationContext, testId, lessonId))
    val state by viewModel.state.collectAsState()

    // Kiểm tra quyền Admin
    val isAdmin = remember {
        val role = AuthManager.getRole(context)
        role.equals("Admin", ignoreCase = true)
    }

    Scaffold(
        topBar = {
            val title = if (state is TestState.Submitted) "Kết quả bài kiểm tra" else "Làm bài kiểm tra"
            TopAppBar(title = { Text(title) })
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            when (val currentState = state) {
                is TestState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is TestState.Error -> Text(text = currentState.message, modifier = Modifier.align(Alignment.Center))
                is TestState.Content -> TestTakingContent(
                    viewModel = viewModel,
                    test = currentState.test,
                    isAdmin = isAdmin,
                    onTestFinished = onTestFinished
                )
                is TestState.Submitted -> TestReviewContent(
                    test = currentState.test,
                    result = currentState.result,
                    onDone = onTestFinished,
                    isAdmin = isAdmin
                )
            }
        }
    }
}

@Composable
fun TestTakingContent(
    viewModel: TestViewModel,
    test: com.nhom4.englishapp.data.api.Test,
    isAdmin: Boolean,
    onTestFinished: () -> Unit
) {
    val userAnswers by viewModel.userAnswers.collectAsState()

    LazyColumn(modifier = Modifier.padding(16.dp)) {
        items(test.questions, key = { it.id ?: it.hashCode() }) { question ->
            QuestionItem(
                question = question,
                selectedAnswer = userAnswers[question.id],
                onAnswerSelected = viewModel::onAnswerSelected,
                isAdmin = isAdmin
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        item {
            Button(
                onClick = {
                    if (isAdmin) {
                        onTestFinished()
                    } else {
                        viewModel.submitTest()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (isAdmin) "Thoát" else "Nộp bài") }
        }
    }
}

@Composable
fun QuestionItem(
    question: Question,
    selectedAnswer: String?,
    onAnswerSelected: (String, String) -> Unit,
    isAdmin: Boolean = false
) {
    Column {
        if (!question.imageId.isNullOrBlank()) {
            AsyncImage(
                model = "http://10.0.2.2:5255/api/files/${question.imageId}",
                contentDescription = "Question Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight() // Để chiều cao tự động theo tỷ lệ ảnh
                    .clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.FillWidth // Fit width như yêu cầu
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Hiển thị Audio nếu có
        if (!question.audioId.isNullOrBlank()) {
            AudioPlayer(audioFileId = question.audioId)
            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(question.questionText, style = MaterialTheme.typography.titleMedium)

        if (isAdmin) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Đáp án đúng: ${question.correctAnswer}",
                color = Color(0xFF2E7D32), // Dark Green
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Xử lý type, bao gồm cả trường hợp type là null hoặc rỗng (để mặc định là mcq)
        // Hoặc kiểm tra cả chữ hoa chữ thường, trim
        val type = question.type?.lowercase()?.trim() ?: "mcq"

        if (type == "mcq" || type == "multiple_choice") {
                question.options.forEachIndexed { index, option ->
                    // Sửa lỗi: Trim dữ liệu khi so sánh
                    val isSelected = selectedAnswer?.trim() == option.trim()

                    val isCorrectOption = if (isAdmin) {
                         val correct = question.correctAnswer.trim()
                         val correctChar = ('A' + index).toString()
                         option.trim().equals(correct, ignoreCase = true) ||
                         correctChar.equals(correct, ignoreCase = true)
                    } else false

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isAdmin && isCorrectOption) Modifier.background(Color(0xFFE8F5E9))
                                else Modifier
                            )
                            .selectable(
                                selected = isSelected,
                                onClick = {
                                    question.id?.let { id -> onAnswerSelected(id, option) }
                                }
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null // Delegated to Row
                        )
                        Text(
                            text = option,
                            modifier = Modifier.padding(start = 8.dp),
                            fontWeight = if (isAdmin && isCorrectOption) FontWeight.Bold else FontWeight.Normal,
                            color = if (isAdmin && isCorrectOption) Color(0xFF2E7D32) else Color.Unspecified
                        )
                    }
                }
        } else if (type == "fill_in_the_blank" || type == "written") {
                // Sửa lỗi: Bỏ key(question.id) để tránh mất focus khi recompose
                OutlinedTextField(
                    value = selectedAnswer ?: "",
                    onValueChange = {
                        question.id?.let { id ->
                            onAnswerSelected(id, it)
                        }
                    },
                    label = { Text("Điền câu trả lời của bạn") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        autoCorrect = true,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    )
                )
        } else {
                Text("Loại câu hỏi không được hỗ trợ: ${question.type}")
        }
    }
}


@Composable
fun TestReviewContent(
    test: com.nhom4.englishapp.data.api.Test,
    result: com.nhom4.englishapp.data.api.UserResult,
    onDone: () -> Unit,
    isAdmin: Boolean = false
) {
    LazyColumn(modifier = Modifier.padding(16.dp)) {
        if (!isAdmin) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("Điểm số của bạn", style = MaterialTheme.typography.titleMedium)
                    Text("${result.score} / 100", style = MaterialTheme.typography.headlineLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        items(test.questions, key = { it.id ?: it.hashCode() }) { question ->
            val userAnswer = result.answers.find { it.questionId == question.id }?.selectedAnswer
            ReviewQuestionItem(question = question, userAnswer = userAnswer)
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Hoàn thành") }
        }
    }
}

@Composable
fun ReviewQuestionItem(question: Question, userAnswer: String?) {
    val type = question.type?.lowercase()?.trim() ?: "mcq"

    val isCorrect = if (type == "mcq" || type == "multiple_choice") {
            val u = userAnswer?.trim() ?: ""
            val c = question.correctAnswer.trim()
            if (u.equals(c, ignoreCase = true)) true
            else {
                val index = question.options.indexOfFirst { it.trim().equals(u, ignoreCase = true) }
                if (index >= 0) {
                    val charCode = 'A' + index
                    charCode.toString().equals(c, ignoreCase = true)
                } else false
            }
    } else {
         userAnswer?.trim().equals(question.correctAnswer.trim(), ignoreCase = true)
    }

    val backgroundColor = when {
        userAnswer == null -> Color.LightGray.copy(alpha = 0.2f)
        isCorrect -> Color.Green.copy(alpha = 0.1f)
        else -> Color.Red.copy(alpha = 0.1f)
    }

    Column(
        modifier = Modifier
            .background(backgroundColor)
            .padding(8.dp)
    ) {
        if (!question.imageId.isNullOrBlank()) {
            AsyncImage(
                model = "http://10.0.2.2:5255/api/files/${question.imageId}",
                contentDescription = "Question Image",
                modifier = Modifier.fillMaxWidth().wrapContentHeight().clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.FillWidth
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Hiển thị Audio nếu có trong Review
        if (!question.audioId.isNullOrBlank()) {
            AudioPlayer(audioFileId = question.audioId)
            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(question.questionText, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        if (type == "mcq" || type == "multiple_choice") {
                question.options.forEachIndexed { index, option ->
                    val isUserChoice = userAnswer?.trim().equals(option.trim(), ignoreCase = true)
                    val correctChar = ('A' + index).toString()
                    val isCorrectOption = question.correctAnswer.trim().equals(option.trim(), ignoreCase = true) ||
                                          question.correctAnswer.trim().equals(correctChar, ignoreCase = true)

                    val textColor = when {
                        isCorrectOption -> Color(0xFF2E7D32)
                        isUserChoice && !isCorrect -> Color.Red
                        else -> Color.Unspecified
                    }
                    val fontWeight = if (isCorrectOption || isUserChoice) FontWeight.Bold else FontWeight.Normal

                    Row(verticalAlignment = Alignment.CenterVertically) {
                         if (isCorrectOption) {
                             Text("✓ ", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                         } else if (isUserChoice && !isCorrect) {
                             Text("✗ ", color = Color.Red, fontWeight = FontWeight.Bold)
                         } else {
                             Spacer(modifier = Modifier.width(16.dp))
                         }
                         Text(
                            text = option,
                            color = textColor,
                            fontWeight = fontWeight
                        )
                    }
                }
        } else {
                Text("Câu trả lời của bạn: ${userAnswer ?: "(Không trả lời)"}",
                     color = if(isCorrect) Color(0xFF2E7D32) else Color.Red,
                     fontWeight = FontWeight.Bold
                )
        }

        if (!isCorrect) {
            Spacer(modifier = Modifier.height(8.dp))
            var displayAnswer = question.correctAnswer
            if ((type == "mcq" || type == "multiple_choice") && question.correctAnswer.length == 1) {
                val char = question.correctAnswer.uppercase().first()
                if (char in 'A'..'Z') {
                    val idx = char - 'A'
                    if (idx >= 0 && idx < question.options.size) {
                        displayAnswer = "${question.correctAnswer}. ${question.options[idx]}"
                    }
                }
            }
            Text(
                "Đáp án đúng: $displayAnswer",
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun AudioPlayer(audioFileId: String) {
    val context = LocalContext.current
    // Sử dụng RetrofitClient.getFileUrl để đảm bảo URL chuẩn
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

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F0F0))
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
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
                        Text(formatDuration(currentPosition.toLong()), style = MaterialTheme.typography.bodySmall)
                        Text(formatDuration(totalDuration.toLong()), style = MaterialTheme.typography.bodySmall)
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
