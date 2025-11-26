package com.nhom4.englishapp.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface HomeService {
    // Lấy kết quả của user đã đăng nhập
    @GET("results/my-results")
    suspend fun getMyResults(): Response<List<UserResult>>

    // Lấy tất cả bài học
    @GET("lessons")
    suspend fun getAllLessons(): Response<List<Lesson>>

    // Lấy chi tiết một bài học
    @GET("lessons/{id}")
    suspend fun getLessonDetails(@Path("id") lessonId: String): Response<Lesson>

    // Lấy chi tiết một bài test
    @GET("tests/{id}")
    suspend fun getTestDetails(@Path("id") testId: String): Response<Test>

    // Gửi kết quả bài test
    @POST("results/submit")
    suspend fun submitTest(@Body submission: SubmitTestRequest): Response<UserResult>

    // Lấy dữ liệu cho trang admin
    @GET("admin/dashboard")
    suspend fun getAdminDashboard(): Response<AdminDashboard>
}
