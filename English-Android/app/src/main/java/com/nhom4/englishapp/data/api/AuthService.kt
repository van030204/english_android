package com.nhom4.englishapp.data.api

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// --- Request Models ---
data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val fullName: String, val email: String, val password: String)
data class SubmitTestRequest(val testId: String, val lessonId: String?, val answers: List<UserAnswer>)

data class ChangePasswordRequest(
    @SerializedName("oldPassword") val oldPass: String,
    @SerializedName("newPassword") val newPass: String
)

data class ForgotPasswordRequest(
    @SerializedName("email") val email: String
)

// --- Response/Shared Models ---
data class UserAuthData(
    @SerializedName("_id") val _id: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("role") val role: String?,
    @SerializedName("fullName") val fullName: String?
)

data class AuthResponse(
    @SerializedName("token") val token: String?,
    @SerializedName("role") val role: String?,
    @SerializedName("message") val message: String?,
    @SerializedName("user") val user: UserAuthData?,
    @SerializedName("data") val data: UserAuthData? // Support 'data' wrapper if exists
)

// --- Data Models for Lessons ---

data class QuickQuizData(
    val quizType: String = "MULTIPLE_CHOICE",
    val questionText: String = "",
    val options: List<String>? = null,
    val correctAnswer: String = "",
    val imageId: String? = null,
    val audioId: String? = null
)

data class LessonPart(
    val type: String,
    val textContent: String? = null,
    val imageId: String? = null,
    val audioId: String? = null,
    val quickQuiz: QuickQuizData? = null,
    @SerializedName("finalTestId", alternate = ["FinalTestId"])
    val finalTestId: String? = null
)

data class Lesson(
    @SerializedName("id", alternate = ["_id", "Id"])
    val id: String?,
    val title: String = "",
    val parts: List<LessonPart> = emptyList(),
    val createdAt: String
)


// --- Data Models for Tests & Results ---
data class Test(
    @SerializedName("id", alternate = ["_id", "Id"])
    val id: String?,
    val title: String = "",
    val description: String = "",
    val createdAt: String,
    val questions: List<Question> = emptyList()
)

data class Question(
    @SerializedName("id", alternate = ["_id", "Id"])
    val id: String?,
    val questionText: String = "",
    val imageId: String? = null,
    val audioId: String? = null,
    val options: List<String> = emptyList(),
    val correctAnswer: String = "",
    val type: String = "mcq"
)

data class UserResult(
    val id: String?,
    val userId: String?,
    val testId: String?,
    val score: Double = 0.0,
    val takenAt: String,
    val answers: List<UserAnswer> = emptyList()
)

data class UserAnswer(
    val questionId: String?,
    val selectedAnswer: String? = ""
)


// --- Data Models for User & Admin ---
data class UserProgress(
    val currentLesson: String = "",
    val level: String = "",
    val lessonsPerWeek: Int = 0,
    val averageStars: Double = 0.0,
    val progressSummary: List<Map<String, Int>> = emptyList()
)

data class AdminDashboard(
    val totalUsers: Int = 0,
    val activeUsers: Int = 0,
    val lessons: List<Map<String, Any>> = emptyList(),
    val tests: List<Map<String, Any>> = emptyList()
)


interface AuthService {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>

    // Changed from users/change-password to auth/change-password to match other auth endpoints
    @POST("auth/change-password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): Response<Map<String, Any>>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): Response<Map<String, Any>>
}
