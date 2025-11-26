package com.nhom4.englishapp.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhom4.englishapp.data.api.Lesson
import com.nhom4.englishapp.data.repository.HomeRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// --- State Models ---
sealed class HomeState {
    object Loading : HomeState()
    data class Content(
        val lessons: List<LessonItem> = emptyList(),
        val userProgress: UserProgressSummary? = null,
        val adminData: AdminDashboardState? = null,
        val history: List<TestHistoryItem> = emptyList()
    ) : HomeState()
    data class Error(val message: String) : HomeState()
}

data class LessonItem(
    val lesson: Lesson,
    val isUnlocked: Boolean,
    val scoreToUnlock: Double?, // Điểm của bài trước (điều kiện mở khóa)
    val currentScore: Double?   // Điểm cao nhất của bài hiện tại
)

data class UserProgressSummary(
    val level: Int,
    val lessonsPerWeek: Int,
    val averageStars: Double
)

data class AdminDashboardState(
    val totalUsers: Int,
    val activeUsers: Int,
    val lessonsCount: Int,
    val testsCount: Int
)

data class TestHistoryItem(
    val testId: String,
    val testTitle: String,
    val highestScore: Double,
    val latestDate: String,
    val lessonId: String?
)

// --- ViewModel ---
class HomeViewModel(private val context: Context) : ViewModel() {

    private val repo: HomeRepository = HomeRepository(context)

    private val _homeState = MutableStateFlow<HomeState>(HomeState.Loading)
    val homeState = _homeState.asStateFlow()

    fun loadUserData() {
        viewModelScope.launch {
            _homeState.value = HomeState.Loading
            try {
                val allLessonsDeferred = async { repo.getAllLessons() }
                val userResultsDeferred = async { repo.getMyResults() }

                val lessonsResponse = allLessonsDeferred.await()
                val resultsResponse = userResultsDeferred.await()

                if (lessonsResponse.isSuccessful && resultsResponse.isSuccessful) {
                    // Sử dụng thứ tự gốc từ server
                    val allLessons = lessonsResponse.body() ?: emptyList()
                    val userResults = resultsResponse.body() ?: emptyList()

                    // Sửa lỗi: Các bài học dùng chung Test ID bị đồng bộ điểm số.
                    // Giải pháp: Group kết quả theo testId, sắp xếp theo điểm giảm dần (ưu tiên điểm cao nhất).
                    // Khi duyệt qua các bài học, mỗi bài học sẽ "lấy" một kết quả từ danh sách này nếu testId trùng nhau.
                    val resultsMap = userResults
                        .groupBy { it.testId }
                        .mapValues { (_, results) -> 
                            results.sortedByDescending { it.score } 
                        }

                    // Map theo dõi số lượng kết quả đã được sử dụng cho mỗi testId
                    val testUsageMap = mutableMapOf<String, Int>()
                    
                    // List lưu điểm của các bài học đã duyệt qua để tính toán mở khóa cho bài sau
                    val computedScores = ArrayList<Double?>()

                    val lessonItems = allLessons.mapIndexed { index, lesson ->
                        var isUnlocked = false
                        var scoreToUnlock: Double? = null

                        // 1. Xử lý Logic Mở khóa (Dựa vào bài trước)
                        if (index == 0) {
                            isUnlocked = true
                        } else {
                            val previousLesson = allLessons.getOrNull(index - 1)
                            val prevTestId = previousLesson?.parts?.find { it.type == "FINAL_TEST" }?.finalTestId

                            if (prevTestId == null) {
                                // Bài trước không có bài test -> Mặc định mở
                                isUnlocked = true
                            } else {
                                // Lấy điểm ĐÃ TÍNH TOÁN của bài trước
                                val prevScore = computedScores.getOrNull(index - 1)
                                scoreToUnlock = prevScore
                                if (prevScore != null && prevScore >= 50) {
                                    isUnlocked = true
                                }
                            }
                        }

                        // 2. Xử lý Logic Điểm số Hiện tại (Hỗ trợ trùng Test ID)
                        var currentScore: Double? = null
                        val currentTestId = lesson.parts.find { it.type == "FINAL_TEST" }?.finalTestId

                        if (currentTestId != null) {
                            val usageCount = testUsageMap.getOrDefault(currentTestId, 0)
                            val availableResults = resultsMap[currentTestId] ?: emptyList()

                            // Nếu còn kết quả chưa dùng cho testId này, lấy kết quả tốt nhất tiếp theo
                            if (usageCount < availableResults.size) {
                                currentScore = availableResults[usageCount].score
                            }
                            
                            // Tăng biến đếm để bài học sau (nếu dùng chung testId) sẽ lấy kết quả tiếp theo
                            testUsageMap[currentTestId] = usageCount + 1
                        }

                        // Lưu lại điểm của bài này để dùng cho bài sau check unlock
                        computedScores.add(currentScore)

                        LessonItem(
                            lesson = lesson, 
                            isUnlocked = isUnlocked, 
                            scoreToUnlock = scoreToUnlock,
                            currentScore = currentScore
                        )
                    }

                    // --- Tính toán Lịch Sử ---
                    val testIdToLessonMap = allLessons.flatMap { lesson ->
                        lesson.parts
                            .filter { it.type == "FINAL_TEST" && it.finalTestId != null }
                            .map { it.finalTestId!! to lesson }
                    }.toMap()

                    val historyList = resultsMap.mapNotNull { (testId, results) ->
                        if (testId == null) return@mapNotNull null
                        val lesson = testIdToLessonMap[testId]
                        val testTitle = lesson?.title ?: "Bài kiểm tra (Test ID: $testId)"
                        
                        // results sorted by score descending
                        val highestScore = results.firstOrNull()?.score ?: 0.0
                        val latestDate = results.maxOfOrNull { it.takenAt } ?: ""

                        TestHistoryItem(
                            testId = testId,
                            testTitle = testTitle,
                            highestScore = highestScore,
                            latestDate = latestDate,
                            lessonId = lesson?.id
                        )
                    }.sortedByDescending { it.latestDate }

                    // --- Tính toán tiến độ tổng quan ---
                    val assignedScores = computedScores.filterNotNull()
                    val totalCompleted = assignedScores.count { it >= 50 }
                    val level = (totalCompleted / 5) + 1

                    val averageScore = if (assignedScores.isNotEmpty()) assignedScores.average() else 0.0
                    val averageStars = averageScore / 20.0

                    val progressSummary = UserProgressSummary(level, 0, averageStars)

                    _homeState.value = HomeState.Content(
                        lessons = lessonItems,
                        userProgress = progressSummary,
                        history = historyList
                    )

                } else {
                    _homeState.value = HomeState.Error("Lỗi tải dữ liệu. Lessons: ${lessonsResponse.code()}, Results: ${resultsResponse.code()}")
                }
            } catch (e: Exception) {
                _homeState.value = HomeState.Error("Lỗi kết nối: ${e.message}")
            }
        }
    }
}
