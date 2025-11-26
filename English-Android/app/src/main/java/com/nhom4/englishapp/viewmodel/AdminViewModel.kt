package com.nhom4.englishapp.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhom4.englishapp.data.api.AdminService
import com.nhom4.englishapp.data.api.Lesson
import com.nhom4.englishapp.data.api.RetrofitClient
import com.nhom4.englishapp.data.api.Test
import com.nhom4.englishapp.data.api.UserAdminView
import kotlinx.coroutines.launch
import java.io.File
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody

class AdminViewModel : ViewModel() {
    
    var lessons = mutableStateListOf<Lesson>()
    var tests = mutableStateListOf<Test>() // Dùng để hiển thị trong Dropdown chọn bài test
    var users = mutableStateListOf<UserAdminView>()
    var isLoading = mutableStateOf(false)
    var errorMessage = mutableStateOf<String?>(null)
    
    private var adminService: AdminService? = null

    fun initService(context: Context) {
        if (adminService == null) {
            adminService = RetrofitClient.getInstance(context).create(AdminService::class.java)
        }
    }

    fun fetchLessons() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = adminService?.getAllLessons()
                if (response?.isSuccessful == true) {
                    lessons.clear()
                    lessons.addAll(response.body() ?: emptyList())
                } else {
                    errorMessage.value = "Failed to load lessons"
                }
            } catch (e: Exception) {
                errorMessage.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }

    fun fetchLessonById(id: String, onResult: (Lesson?) -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = adminService?.getLessonById(id)
                if (response?.isSuccessful == true) {
                    onResult(response.body())
                } else {
                    errorMessage.value = "Failed to load lesson details"
                    onResult(null)
                }
            } catch (e: Exception) {
                errorMessage.value = e.message
                onResult(null)
            } finally {
                isLoading.value = false
            }
        }
    }

    fun fetchTests() {
        viewModelScope.launch {
            // Không set isLoading toàn cục để tránh reload màn hình lesson editor
            try {
                val response = adminService?.getAllTests()
                if (response?.isSuccessful == true) {
                    tests.clear()
                    tests.addAll(response.body() ?: emptyList())
                }
            } catch (e: Exception) {
                errorMessage.value = "Failed to load tests: ${e.message}"
            }
        }
    }

    // Added: Fetch a single test by ID
    fun fetchTestById(id: String, onResult: (Test?) -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = adminService?.getTestById(id)
                if (response?.isSuccessful == true) {
                    onResult(response.body())
                } else {
                    errorMessage.value = "Failed to load test details"
                    onResult(null)
                }
            } catch (e: Exception) {
                errorMessage.value = e.message
                onResult(null)
            } finally {
                isLoading.value = false
            }
        }
    }

    fun fetchUsers() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = adminService?.getAllUsers()
                if (response?.isSuccessful == true) {
                    users.clear()
                    users.addAll(response.body() ?: emptyList())
                } else {
                    errorMessage.value = "Failed to load users"
                }
            } catch (e: Exception) {
                errorMessage.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }
    
    fun deleteLesson(id: String) {
        viewModelScope.launch {
            try {
                val response = adminService?.deleteLesson(id)
                if (response?.isSuccessful == true) {
                    lessons.removeIf { it.id == id }
                } else {
                    errorMessage.value = "Delete failed: ${response?.code()}"
                }
            } catch (e: Exception) {
                errorMessage.value = "Delete failed: ${e.message}"
            }
        }
    }
    
    fun createLesson(lesson: Lesson, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = adminService?.createLesson(lesson)
                if (response?.isSuccessful == true) {
                    fetchLessons()
                    onSuccess()
                } else {
                    errorMessage.value = "Create failed: ${response?.code()} - ${response?.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                errorMessage.value = "Create failed: ${e.message}"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun updateLesson(id: String, lesson: Lesson, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = adminService?.updateLesson(id, lesson)
                if (response?.isSuccessful == true) {
                    fetchLessons()
                    onSuccess()
                } else {
                    errorMessage.value = "Update failed: ${response?.code()} - ${response?.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                errorMessage.value = "Update failed: ${e.message}"
            } finally {
                isLoading.value = false
            }
        }
    }
    
    fun uploadFile(file: File, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                // Xác định MIME Type dựa trên đuôi file, mặc định là image/jpeg nếu không rõ
                val extension = file.extension.lowercase()
                val mimeType = when (extension) {
                    "png" -> "image/png"
                    "jpg", "jpeg" -> "image/jpeg"
                    "mp3" -> "audio/mpeg"
                    "wav" -> "audio/wav"
                    else -> "application/octet-stream"
                }
                
                val requestFile = file.asRequestBody(mimeType.toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
                
                val response = adminService?.uploadFile(body)
                Log.d("UPLOAD_DEBUG", "Code: ${response?.code()}, Message: ${response?.message()}")
                
                if (response?.isSuccessful == true) {
                    // C# API trả về { "FileId": "..." } (PascalCase)
                    val fileId = response.body()?.get("FileId") 
                               ?: response.body()?.get("fileId") // Fallback check
                    
                    Log.d("UPLOAD_DEBUG", "Success, FileId: $fileId")
                    onResult(fileId)
                } else {
                    Log.e("UPLOAD_DEBUG", "Error Body: ${response?.errorBody()?.string()}")
                    onResult(null)
                }
            } catch (e: Exception) {
                Log.e("AdminViewModel", "Upload failed exception", e)
                onResult(null)
            }
        }
    }

    fun deleteTest(id: String) {
        viewModelScope.launch {
             try {
                val response = adminService?.deleteTest(id)
                if (response?.isSuccessful == true) {
                    tests.removeIf { it.id == id }
                }
            } catch (e: Exception) {
                errorMessage.value = "Delete failed: ${e.message}"
            }
        }
    }

    fun createTest(test: Test, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = adminService?.createTest(test)
                if (response?.isSuccessful == true) {
                    fetchTests()
                    onSuccess()
                } else {
                    errorMessage.value = "Create test failed: ${response?.code()} - ${response?.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                errorMessage.value = "Create test failed: ${e.message}"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun updateTest(id: String, test: Test, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = adminService?.updateTest(id, test)
                if (response?.isSuccessful == true) {
                    fetchTests()
                    onSuccess()
                } else {
                    errorMessage.value = "Update test failed: ${response?.code()} - ${response?.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                errorMessage.value = "Update test failed: ${e.message}"
            } finally {
                isLoading.value = false
            }
        }
    }
}
