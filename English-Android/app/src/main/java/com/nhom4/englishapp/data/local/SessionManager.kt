package com.nhom4.englishapp.data.local

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("english_app_prefs", Context.MODE_PRIVATE)

    fun saveAuthToken(token: String, role: String) {
        prefs.edit()
            .putString("token", token)
            .putString("role", role)
            .apply()
    }

    fun getToken(): String? = prefs.getString("token", null)
    fun getRole(): String? = prefs.getString("role", null)

    fun clear() {
        prefs.edit().clear().apply()
    }
}
