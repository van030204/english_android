package com.nhom4.englishapp.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhom4.englishapp.data.api.RetrofitClient
import com.nhom4.englishapp.data.model.UserResult
import kotlinx.coroutines.launch

class UserResultsViewModel(private val context: Context) : ViewModel() {
    var results: List<UserResult> = emptyList()
        private set

    var error: String? = null
        private set

    var averageScore: Double = 0.0
        private set

    fun loadResults(onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                val api = RetrofitClient.getInstance(context)
                    .create(com.nhom4.englishapp.data.api.UserService::class.java)
                val response = api.getMyResults()

                if (response.isSuccessful && response.body() != null) {
                    results = response.body()!!
                    averageScore = if (results.isNotEmpty()) results.map { it.score }.average() else 0.0
                } else {
                    error = "Không thể tải dữ liệu (${response.code()})"
                }
            } catch (e: Exception) {
                error = e.message
            }
            onComplete()
        }
    }
}
