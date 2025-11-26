package com.nhom4.englishapp.data.local

import android.content.Context
import android.content.SharedPreferences

object AuthManager {
    private const val PREF_NAME = "auth_prefs"
    private const val KEY_TOKEN = "jwt_token"
    private const val KEY_CURRENT_EMAIL = "current_email"
    private const val KEY_ROLE = "user_role"

    fun saveToken(context: Context, token: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun getToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_TOKEN, null)
    }

    fun saveCurrentEmail(context: Context, email: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CURRENT_EMAIL, email).apply()
    }

    fun getCurrentEmail(context: Context): String? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CURRENT_EMAIL, null)
    }

    fun saveRole(context: Context, role: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_ROLE, role).apply()
    }

    fun getRole(context: Context): String? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ROLE, null)
    }

    fun clearToken(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            remove(KEY_TOKEN)
            remove(KEY_CURRENT_EMAIL)
            remove(KEY_ROLE)
            apply()
        }
    }

    // --- Lưu thông tin User ---
    fun saveUserInfo(context: Context, name: String, avatarUrl: String?) {
        val email = getCurrentEmail(context) ?: return
        saveUserInfoForEmail(context, email, name, avatarUrl)
    }

    fun saveUserInfoForEmail(context: Context, email: String, name: String, avatarUrl: String?) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val keyName = "user_name_$email"
        val keyAvatar = "user_avatar_$email"
        prefs.edit().apply {
            putString(keyName, name)
            if (avatarUrl != null) {
                putString(keyAvatar, avatarUrl)
            }
            apply()
        }
    }

    fun getUserName(context: Context): String? {
        val email = getCurrentEmail(context) ?: return null
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString("user_name_$email", null)
    }

    fun getUserAvatar(context: Context): String? {
        val email = getCurrentEmail(context) ?: return null
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString("user_avatar_$email", null)
    }
}
