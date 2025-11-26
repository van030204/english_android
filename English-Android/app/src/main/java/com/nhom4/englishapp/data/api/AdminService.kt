package com.nhom4.englishapp.data.api

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface AdminService {

    // --- Manage Lessons ---
    @GET("lessons")
    suspend fun getAllLessons(): Response<List<Lesson>>
    
    @GET("lessons/{id}")
    suspend fun getLessonById(@Path("id") id: String): Response<Lesson>

    @POST("lessons")
    suspend fun createLesson(@Body lesson: Lesson): Response<Lesson>

    @PUT("lessons/{id}")
    suspend fun updateLesson(@Path("id") id: String, @Body lesson: Lesson): Response<Lesson>

    @DELETE("lessons/{id}")
    suspend fun deleteLesson(@Path("id") id: String): Response<Void>

    // --- Upload File ---
    @Multipart
    @POST("files/upload")
    suspend fun uploadFile(@Part file: MultipartBody.Part): Response<Map<String, String>>

    // --- Manage Tests ---
    @GET("tests")
    suspend fun getAllTests(): Response<List<Test>>

    @GET("tests/{id}")
    suspend fun getTestById(@Path("id") id: String): Response<Test>

    @POST("tests")
    suspend fun createTest(@Body test: Test): Response<Test>

    @PUT("tests/{id}")
    suspend fun updateTest(@Path("id") id: String, @Body test: Test): Response<Test>

    @DELETE("tests/{id}")
    suspend fun deleteTest(@Path("id") id: String): Response<Void>

    // --- Manage Users ---
    @GET("users")
    suspend fun getAllUsers(): Response<List<UserAdminView>>
}

data class UserAdminView(
    val id: String,
    val email: String,
    val fullName: String,
    val role: String,
    val progress: UserProgress?
)
