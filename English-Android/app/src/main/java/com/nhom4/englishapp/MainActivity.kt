package com.nhom4.englishapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nhom4.englishapp.data.local.AuthManager
import com.nhom4.englishapp.ui.auth.LoginScreen
import com.nhom4.englishapp.ui.auth.RegisterScreen
import com.nhom4.englishapp.ui.home.HomeScreen
import com.nhom4.englishapp.ui.admin.AdminDashboardScreen
import com.nhom4.englishapp.ui.admin.LessonEditorScreen
import com.nhom4.englishapp.ui.admin.TestEditorScreen
import com.nhom4.englishapp.ui.lessons.LessonDetailScreen
import com.nhom4.englishapp.ui.test.TestScreen
import com.nhom4.englishapp.ui.theme.EnglishappTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EnglishappTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onLoginSuccess = { role ->
                    val destination = if (role.equals("Admin", ignoreCase = true)) "admin_dashboard" else "home"
                    navController.navigate(destination) {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.navigate("login") { popUpTo("register") { inclusive = true } }
                },
                onRegisterSuccess = {
                    navController.navigate("login") { popUpTo("register") { inclusive = true } }
                }
            )
        }
        composable("home") {
            HomeScreen(
                onLogout = { navController.navigate("login") { popUpTo("home") { inclusive = true } } },
                onNavigateToLesson = { lessonId -> navController.navigate("lesson/$lessonId") },
                onNavigateToTest = { testId, lessonId ->
                    if (lessonId != null) {
                        navController.navigate("test/$testId?lessonId=$lessonId")
                    } else {
                        navController.navigate("test/$testId")
                    }
                }
            )
        }
        composable("admin_dashboard") {
            AdminDashboardScreen(
                onLogout = { navController.navigate("login") { popUpTo("admin_dashboard") { inclusive = true } } },
                onNavigateToLessonEditor = { lessonId ->
                    if (lessonId == null) {
                        navController.navigate("lesson_editor")
                    } else {
                        navController.navigate("lesson_editor?lessonId=$lessonId")
                    }
                },
                onNavigateToLessonDetail = { lessonId ->
                    navController.navigate("lesson/$lessonId")
                },
                onNavigateToTestEditor = { testId ->
                    if (testId == null) {
                        navController.navigate("test_editor")
                    } else {
                        navController.navigate("test_editor?testId=$testId")
                    }
                },
                onNavigateToTestDetail = { testId ->
                    navController.navigate("test/$testId")
                }
            )
        }
        composable(
            route = "lesson_editor?lessonId={lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType; nullable = true })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId")
            LessonEditorScreen(
                lessonId = lessonId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "test_editor?testId={testId}",
            arguments = listOf(navArgument("testId") { type = NavType.StringType; nullable = true })
        ) { backStackEntry ->
            val testId = backStackEntry.arguments?.getString("testId")
            TestEditorScreen(
                testId = testId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "lesson/{lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId")!!
            LessonDetailScreen(
                lessonId = lessonId,
                onNavigateToTest = { testId ->
                    navController.navigate("test/$testId?lessonId=$lessonId")
                },
                onNavigateHome = {
                    val role = AuthManager.getRole(context)
                    if (role.equals("Admin", ignoreCase = true)) {
                        navController.navigate("admin_dashboard") {
                            popUpTo("admin_dashboard") { inclusive = true }
                        }
                    } else {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                }
            )
        }
        composable(
            route = "test/{testId}?lessonId={lessonId}",
            arguments = listOf(
                navArgument("testId") { type = NavType.StringType },
                navArgument("lessonId") { type = NavType.StringType; nullable = true }
            )
        ) { backStackEntry ->
            val testId = backStackEntry.arguments?.getString("testId")!!
            val lessonId = backStackEntry.arguments?.getString("lessonId")
            TestScreen(
                testId = testId,
                lessonId = lessonId,
                onTestFinished = {
                    val role = AuthManager.getRole(context)
                    if (role.equals("Admin", ignoreCase = true)) {
                        navController.navigate("admin_dashboard") {
                            popUpTo("admin_dashboard") { inclusive = true }
                        }
                    } else {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}
