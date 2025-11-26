package com.nhom4.englishapp.data.api

import com.nhom4.englishapp.data.model.UserResult
import retrofit2.Response
import retrofit2.http.GET

interface UserService {
    @GET("api/results/my-results")
    suspend fun getMyResults(): Response<List<UserResult>>
}
