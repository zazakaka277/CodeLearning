package com.example.codelearn.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.codelearn.presentation.LocalVmFactory
import com.example.codelearn.screens.*
import com.example.codelearn.viewmodel.*
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun AppNavHost(nav: NavHostController, authVm: AuthViewModel, mainVm: MainViewModel, modifier: Modifier = Modifier) {
    val factory = LocalVmFactory.current
    NavHost(
        navController = nav,
        startDestination = Routes.Splash,
        modifier = modifier,
        enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 12 } },
        exitTransition = { fadeOut(tween(160)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = { fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { it / 12 } }
    ) {
        composable(Routes.Splash) { SplashScreen(nav, mainVm) }
        composable(Routes.Onboarding) { OnboardingScreen(nav, mainVm) }
        composable(Routes.Login) { LoginScreen(nav, authVm) }
        composable(Routes.Register) { RegisterScreen(nav, authVm) }
        composable(Routes.Forgot) { ForgotPasswordScreen(nav, authVm) }

        composable(Routes.Home) { HomeScreen(nav, mainVm) }
        composable(Routes.Explore) { ExploreScreen(nav, mainVm) }
        composable(Routes.MyCourses) { MyCoursesScreen(nav, mainVm) }
        composable(Routes.Progress) { ProgressScreen(nav, mainVm) }
        composable(Routes.Profile) { ProfileScreen(nav, mainVm) }

        composable(Routes.Categories) { CategoriesScreen(nav) }
        composable(Routes.CategoryPattern, listOf(navArgument("id") { type = NavType.StringType })) {
            CategoryCoursesScreen(nav, mainVm, it.arguments?.getString("id").orEmpty())
        }
        composable(Routes.Search) { SearchScreen(nav, mainVm) }
        composable(Routes.Wishlist) { WishlistScreen(nav, mainVm) }
        composable(Routes.Certificates) { CertificatesScreen(nav, mainVm) }
        composable(Routes.Notifications) { NotificationsScreen(nav, mainVm) }
        composable(Routes.EditProfile) { EditProfileScreen(nav, mainVm) }
        composable(Routes.Settings) { SettingsScreen(nav, mainVm) }
        composable(Routes.Language) { LanguageScreen(nav, mainVm) }
        composable(Routes.Help) { HelpScreen(nav) }
        composable(Routes.Practice) { PracticeScreen(nav, mainVm) }

        composable(Routes.CoursePattern, listOf(navArgument("id") { type = NavType.StringType })) {
            CourseDetailScreen(nav, mainVm, it.arguments?.getString("id").orEmpty())
        }
        composable(
            Routes.LessonPattern,
            listOf(navArgument("courseId") { type = NavType.StringType }, navArgument("lessonId") { type = NavType.StringType })
        ) {
            LessonScreen(nav, mainVm, it.arguments?.getString("courseId").orEmpty(), it.arguments?.getString("lessonId").orEmpty())
        }
        composable(Routes.CodePattern, listOf(navArgument("id") { type = NavType.StringType })) {
            val vm: CodeViewModel = viewModel(factory = factory)
            CodeEditorScreen(nav, mainVm, vm, it.arguments?.getString("id").orEmpty())
        }
        composable(Routes.QuizPattern, listOf(navArgument("id") { type = NavType.StringType })) {
            QuizScreen(nav, mainVm, it.arguments?.getString("id").orEmpty())
        }
        composable(
            Routes.QuizResultPattern,
            listOf(
                navArgument("id") { type = NavType.StringType },
                navArgument("score") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType }
            )
        ) {
            QuizResultScreen(
                nav, it.arguments?.getString("id").orEmpty(),
                it.arguments?.getInt("score") ?: 0, it.arguments?.getInt("total") ?: 1
            )
        }
        composable(Routes.Instructor) {
            val vm: AdminViewModel = viewModel(factory = factory)
            InstructorDashboardScreen(nav, mainVm, vm)
        }
        composable(Routes.Admin) {
            val vm: AdminViewModel = viewModel(factory = factory)
            AdminDashboardScreen(nav, mainVm, vm)
        }
    }
}
