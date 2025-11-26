package com.nhom4.englishapp.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhom4.englishapp.data.api.Lesson
import com.nhom4.englishapp.data.repository.HomeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Đơn giản hóa State, không cần chứa thông tin Test nữa
sealed class LessonDetailState {
    object Loading : LessonDetailState()
    data class Content(val lesson: Lesson) : LessonDetailState() // Chỉ cần Lesson
    data class Error(val message: String) : LessonDetailState()
}

class LessonDetailViewModel(context: Context, private val lessonId: String) : ViewModel() {

    private val repo = HomeRepository(context)

    private val _state = MutableStateFlow<LessonDetailState>(LessonDetailState.Loading)
    val state = _state.asStateFlow()

    init {
        loadLessonDetails()
    }

    private fun loadLessonDetails() {
        viewModelScope.launch {
            _state.value = LessonDetailState.Loading
            try {
                val lessonResponse = repo.getLessonDetails(lessonId)

                if (lessonResponse.isSuccessful && lessonResponse.body() != null) {
                    val lesson = lessonResponse.body()!!
                    // Không cần tải thông tin Test ở đây nữa.
                    // Logic điều hướng đã được xử lý ở trong View (LessonDetailScreen).
                    _state.value = LessonDetailState.Content(lesson)
                } else {
                    _state.value = LessonDetailState.Error("Không thể tải bài học: ${lessonResponse.code()}")
                }
            } catch (e: Exception) {
                _state.value = LessonDetailState.Error("Lỗi kết nối: ${e.message}")
            }
        }
    }
}
