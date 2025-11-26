package com.nhom4.englishapp.data.model

data class UserProgress(
    val userId: Int,
    val currentLesson: String,
    val progress: Float,
    val level: Int,
    val weeklyLessons: Int,
    val averageStars: Double,
    val canUnlockNextLesson: Boolean
)
