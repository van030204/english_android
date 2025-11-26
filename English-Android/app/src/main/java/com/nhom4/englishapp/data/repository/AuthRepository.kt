package com.nhom4.englishapp.data.repository

import android.content.Context
import com.nhom4.englishapp.data.api.AuthService
import com.nhom4.englishapp.data.api.RetrofitClient
import com.nhom4.englishapp.data.api.LoginRequest
import com.nhom4.englishapp.data.api.RegisterRequest
import com.nhom4.englishapp.data.api.ChangePasswordRequest
import com.nhom4.englishapp.data.api.ForgotPasswordRequest

class AuthRepository {

    // 🔧 Dùng Retrofit KHÔNG cần token cho login & register
    private val service = RetrofitClient.getInstanceNoAuth().create(AuthService::class.java)

    // Các hàm này sẽ trả về nguyên bản Response từ Retrofit
    // ViewModel sẽ xử lý response này
    suspend fun login(email: String, password: String) =
        service.login(LoginRequest(email, password)) 

    suspend fun register(fullName: String, email: String, password: String) =
        service.register(RegisterRequest(fullName, email, password)) 
        
    suspend fun changePassword(context: Context, oldPass: String, newPass: String) =
        RetrofitClient.getInstance(context).create(AuthService::class.java)
            .changePassword(ChangePasswordRequest(oldPass, newPass))

    suspend fun forgotPassword(email: String) =
        service.forgotPassword(ForgotPasswordRequest(email))
}
