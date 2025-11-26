package com.nhom4.englishapp.data.model

import com.google.gson.annotations.SerializedName

data class AuthResponse(
    @SerializedName("message") val message: String? = null,
    @SerializedName("token") val token: String? = null
)
