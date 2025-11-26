package com.nhom4.englishapp.viewmodel

import android.content.Context
import android.util.Base64
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhom4.englishapp.data.local.AuthManager
import com.nhom4.englishapp.data.repository.AuthRepository
import kotlinx.coroutines.launch
import org.json.JSONObject

class AuthViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    // success, message, role
    var loginSuccess: ((Boolean, String, String?) -> Unit)? = null
    var registerSuccess: ((Boolean, String?) -> Unit)? = null
    var changePasswordResult: ((Boolean, String) -> Unit)? = null
    var forgotPasswordResult: ((Boolean, String) -> Unit)? = null

    // 🔹 Hàm đăng nhập
    fun login(context: Context, email: String, password: String) {
        viewModelScope.launch {
            try {
                val response = authRepository.login(email, password)
                Log.d("LOGIN_DEBUG", "Response Code: ${response.code()}")

                if (response.isSuccessful) {
                    val body = response.body()
                    val token = body?.token

                    // Giải mã Token để lấy role (giống logic Web Admin)
                    var role = getRoleFromToken(token) ?: "User"
                    
                    // Chuẩn hóa role (nếu là "admin" -> "Admin")
                    if (role.equals("admin", ignoreCase = true)) {
                        role = "Admin"
                    }

                    Log.d("LOGIN_DEBUG", "Role from Token: $role")

                    if (!token.isNullOrEmpty()) {
                        AuthManager.saveToken(context, token)
                        AuthManager.saveCurrentEmail(context, email)
                        AuthManager.saveRole(context, role)
                        
                        loginSuccess?.invoke(true, "Đăng nhập thành công", role)
                    } else {
                        loginSuccess?.invoke(false, "Token không hợp lệ", null)
                    }
                } else {
                    // Đọc lỗi từ server để debug
                    val errorMsg = response.errorBody()?.string() ?: ""
                    loginSuccess?.invoke(false, "Đăng nhập thất bại: ${response.code()} $errorMsg", null)
                }
            } catch (e: Exception) {
                Log.e("LOGIN_DEBUG", "Error: ${e.message}", e)
                loginSuccess?.invoke(false, "Lỗi: ${e.message}", null)
            }
        }
    }

    // 🔹 Hàm giải mã JWT Token để lấy Role
    private fun getRoleFromToken(token: String?): String? {
        if (token.isNullOrEmpty()) return null
        try {
            // JWT có 3 phần tách nhau bởi dấu chấm. Payload là phần thứ 2.
            val parts = token.split(".")
            if (parts.size != 3) return null

            // Decode Base64 URL Safe
            val payload = String(Base64.decode(parts[1], Base64.URL_SAFE), Charsets.UTF_8)
            val json = JSONObject(payload)

            // Log payload để debug nếu cần
            Log.d("LOGIN_DEBUG", "Token Payload: $payload")

            // 1. Tìm role ở level cao nhất của payload (vd: { "role": "Admin" })
            var role = json.optString("role").takeIf { it.isNotEmpty() }

            // 2. Nếu không có, tìm trong object user (vd: { "user": { "role": "Admin" } })
            if (role == null) {
                val userJson = json.optJSONObject("user")
                role = userJson?.optString("role")?.takeIf { it.isNotEmpty() }
            }

            // 3. Nếu backend dùng chuẩn Microsoft Identity Claims
            if (role == null) {
                role = json.optString("http://schemas.microsoft.com/ws/2008/06/identity/claims/role").takeIf { it.isNotEmpty() }
            }

            return role
        } catch (e: Exception) {
            Log.e("LOGIN_DEBUG", "Failed to decode token", e)
            return null
        }
    }

    // 🔹 Hàm đăng ký
    fun register(context: Context, fullName: String, email: String, password: String) {
        viewModelScope.launch {
            try {
                val response = authRepository.register(fullName, email, password)

                if (response.isSuccessful) {
                    registerSuccess?.invoke(true, "Đăng ký thành công")
                } else {
                    val errorMsg = response.errorBody()?.string() ?: ""
                    registerSuccess?.invoke(false, "Đăng ký thất bại: ${response.code()} $errorMsg")
                }
            } catch (e: Exception) {
                registerSuccess?.invoke(false, "Lỗi: ${e.message}")
            }
        }
    }
    
    // 🔹 Hàm đổi mật khẩu
    fun changePassword(context: Context, oldPass: String, newPass: String) {
        viewModelScope.launch {
            try {
                val response = authRepository.changePassword(context, oldPass, newPass)
                if (response.isSuccessful) {
                    changePasswordResult?.invoke(true, "Đổi mật khẩu thành công")
                } else {
                    val errorMsg = response.errorBody()?.string() ?: ""
                    changePasswordResult?.invoke(false, "Đổi mật khẩu thất bại: ${response.code()} $errorMsg")
                }
            } catch (e: Exception) {
                changePasswordResult?.invoke(false, "Lỗi: ${e.message}")
            }
        }
    }

    // 🔹 Hàm quên mật khẩu
    fun forgotPassword(email: String) {
        viewModelScope.launch {
            try {
                val response = authRepository.forgotPassword(email)
                if (response.isSuccessful) {
                    forgotPasswordResult?.invoke(true, "Đã gửi email khôi phục mật khẩu")
                } else {
                    val errorMsg = response.errorBody()?.string() ?: ""
                    forgotPasswordResult?.invoke(false, "Gửi yêu cầu thất bại: ${response.code()} $errorMsg")
                }
            } catch (e: Exception) {
                forgotPasswordResult?.invoke(false, "Lỗi: ${e.message}")
            }
        }
    }

    // 🔹 Đăng xuất
    fun logout(context: Context) {
        AuthManager.clearToken(context)
    }
}
