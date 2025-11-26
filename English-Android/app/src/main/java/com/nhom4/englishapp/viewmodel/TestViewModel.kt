package com.nhom4.englishapp.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.nhom4.englishapp.data.api.SubmitTestRequest
import com.nhom4.englishapp.data.api.Test
import com.nhom4.englishapp.data.api.UserAnswer
import com.nhom4.englishapp.data.api.UserResult
import com.nhom4.englishapp.data.repository.HomeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class TestState {
    object Loading : TestState()
    data class Content(val test: Test) : TestState()
    data class Error(val message: String) : TestState()
    data class Submitted(val result: UserResult, val test: Test) : TestState()
}

class TestViewModel(
    private val context: Context,
    private val testId: String,
    private val lessonId: String?
) : ViewModel() {

    private val repo = HomeRepository(context)
    private val _state = MutableStateFlow<TestState>(TestState.Loading)
    val state = _state.asStateFlow()

    // Using QuestionID (String) as the key. This is simple and reliable.
    private val _userAnswers = MutableStateFlow<Map<String, String>>(emptyMap())
    val userAnswers = _userAnswers.asStateFlow()

    private var currentTest: Test? = null

    init {
        loadTest()
    }

    private fun loadTest() {
        viewModelScope.launch {
            _state.value = TestState.Loading
            try {
                Log.d("TestViewModel", "Loading test details for id: $testId")
                val response = repo.getTestDetails(testId)
                if (response.isSuccessful && response.body() != null) {
                    val test = response.body()!!
                    currentTest = test
                    
                    // Log questions info for debugging
                    Log.d("TestViewModel", "Test loaded: ${test.title}, Questions: ${test.questions.size}")
                    test.questions.forEachIndexed { index, q ->
                        Log.d("TestViewModel", "Q[$index]: id=${q.id}, type=${q.type}, text=${q.questionText.take(20)}...")
                    }

                    _state.value = TestState.Content(test)
                } else {
                    Log.e("TestViewModel", "Failed to load test: ${response.code()} ${response.message()}")
                    _state.value = TestState.Error("Không thể tải bài test: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("TestViewModel", "Exception loading test", e)
                _state.value = TestState.Error("Lỗi kết nối: ${e.message}")
            }
        }
    }

    // Accepts QuestionID (String) and the chosen answer.
    fun onAnswerSelected(questionId: String, answer: String) {
        Log.d("TestViewModel", "onAnswerSelected: questionId=$questionId, answer=$answer")
        // Use toMutableMap to ensure a new reference and trigger StateFlow update
        val currentMap = _userAnswers.value.toMutableMap()
        currentMap[questionId] = answer
        _userAnswers.value = currentMap
        Log.d("TestViewModel", "New answers map size: ${currentMap.size}")
    }

    fun submitTest() {
        val testToSubmit = currentTest ?: return

        viewModelScope.launch {
            // IMPORTANT: Create the submission payload based on the user's answers
            val submission = SubmitTestRequest(
                testId = testId,
                lessonId = lessonId,
                answers = _userAnswers.value.map { (questionId, answer) -> UserAnswer(questionId, answer) }
            )

            // CRUCIAL DEBUG STEP: Log the exact JSON payload being sent to the server.
            val jsonPayload = Gson().toJson(submission)
            Log.d("SubmitTestPayload", "JSON SENT: $jsonPayload")

            try {
                val response = repo.submitTest(submission)
                if (response.isSuccessful && response.body() != null) {
                    _state.value = TestState.Submitted(response.body()!!, testToSubmit)
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("SubmitTestError", "Code: ${response.code()}, Body: $errorBody")
                    _state.value = TestState.Error("Lỗi khi nộp bài: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("SubmitTestException", "Exception: ${e.message}", e)
                _state.value = TestState.Error("Lỗi kết nối: ${e.message}")
            }
        }
    }
}
