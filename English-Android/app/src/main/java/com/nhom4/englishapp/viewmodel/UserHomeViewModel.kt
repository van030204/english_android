package com.nhom4.englishapp.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhom4.englishapp.data.api.HomeService
import com.nhom4.englishapp.data.api.RetrofitClient
import com.nhom4.englishapp.data.api.UserProgress
import com.nhom4.englishapp.data.local.AuthManager
import kotlinx.coroutines.launch
import java.time.ZonedDateTime
import java.time.format.DateTimeParseException
import java.time.temporal.WeekFields
import java.util.Locale

class UserHomeViewModel : ViewModel() {

    // 💡 Callback để thông báo kết quả cho UI
    var onProgressLoaded: ((UserProgress?) -> Unit)? = null
    var onError: ((String) -> Unit)? = null

    // 🔹 Lấy dữ liệu tiến độ của user
    fun fetchUserProgress(context: Context) { // 📝 Bỏ userId
        viewModelScope.launch {
            try {
                // FIX: Sử dụng client CÓ interceptor
                val service = RetrofitClient.getInstance(context).create(HomeService::class.java)
                // FIX: Gọi hàm không cần tham số token
                val response = service.getMyResults()

                if (response.isSuccessful && response.body() != null) {
                    val results = response.body()!!

                    // --- Logic tính toán tiến độ từ UserResult ---
                    val totalLessonsCompleted = results.distinctBy { it.testId }.size
                    val level = (totalLessonsCompleted / 5) + 1

                    val lessonsThisWeek = results.filter {
                        try {
                            val takenAtDate = ZonedDateTime.parse(it.takenAt).toLocalDate()
                            val weekFields = WeekFields.of(Locale.getDefault())
                            val weekOfYear = takenAtDate.get(weekFields.weekOfWeekBasedYear())
                            val currentWeek = ZonedDateTime.now().toLocalDate().get(weekFields.weekOfWeekBasedYear())
                            weekOfYear == currentWeek
                        } catch (e: DateTimeParseException) {
                            false // Bỏ qua nếu định dạng ngày tháng sai
                        }
                    }.size

                    val averageScore = if (results.isNotEmpty()) results.map { it.score }.average() else 0.0
                    val averageStars = averageScore / 20.0 // Chuyển đổi điểm 100 thành thang 5 sao

                    val progress = UserProgress(
                        currentLesson = "Bài học ${totalLessonsCompleted + 1}",
                        level = level.toString(),
                        lessonsPerWeek = lessonsThisWeek,
                        averageStars = averageStars,
                        progressSummary = emptyList() // Cấu trúc này không rõ ràng, tạm để trống
                    )

                    onProgressLoaded?.invoke(progress)
                } else {
                    onError?.invoke("Lỗi tải dữ liệu: ${response.code()}")
                }
            } catch (e: Exception) {
                onError?.invoke("Lỗi mạng: ${e.message}")
            }
        }
    }
}
