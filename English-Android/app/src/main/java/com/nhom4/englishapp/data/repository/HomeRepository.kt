package com.nhom4.englishapp.data.repository

import android.content.Context
import com.nhom4.englishapp.data.api.HomeService
import com.nhom4.englishapp.data.api.RetrofitClient
import com.nhom4.englishapp.data.api.SubmitTestRequest

class HomeRepository(private val context: Context) {

    private val api = RetrofitClient.getInstance(context).create(HomeService::class.java)

    suspend fun getMyResults() = api.getMyResults()

    suspend fun getAllLessons() = api.getAllLessons()

    suspend fun getLessonDetails(lessonId: String) = api.getLessonDetails(lessonId)

    suspend fun getTestDetails(testId: String) = api.getTestDetails(testId)

    // Gửi kết quả bài test
    suspend fun submitTest(submission: SubmitTestRequest) = api.submitTest(submission)

    suspend fun getAdminDashboard() = api.getAdminDashboard()
}
