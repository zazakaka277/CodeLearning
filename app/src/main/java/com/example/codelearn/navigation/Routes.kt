package com.example.codelearn.navigation

object Routes {
    const val Splash = "splash"
    const val Onboarding = "onboarding"
    const val Login = "login"
    const val Register = "register"
    const val Forgot = "forgot"
    const val Home = "home"
    const val Explore = "explore"
    const val MyCourses = "my_courses"
    const val Progress = "progress"
    const val Profile = "profile"
    const val Categories = "categories"
    const val Search = "search"
    const val Wishlist = "wishlist"
    const val Certificates = "certificates"
    const val Notifications = "notifications"
    const val EditProfile = "edit_profile"
    const val Settings = "settings"
    const val Language = "language"
    const val Help = "help"
    const val Instructor = "instructor"
    const val Admin = "admin"
    const val Practice = "practice"

    const val CategoryPattern = "category/{id}"
    const val CoursePattern = "course/{id}"
    const val LessonPattern = "lesson/{courseId}/{lessonId}"
    const val CodePattern = "code/{id}"
    const val QuizPattern = "quiz/{id}"
    const val QuizResultPattern = "quiz_result/{id}/{score}/{total}"

    fun category(id: String) = "category/$id"
    fun course(id: String) = "course/$id"
    fun lesson(courseId: String, lessonId: String) = "lesson/$courseId/$lessonId"
    fun code(id: String) = "code/$id"
    fun quiz(id: String) = "quiz/$id"
    fun quizResult(id: String, score: Int, total: Int) = "quiz_result/$id/$score/$total"

    val tabs = listOf(Home, Explore, MyCourses, Progress, Profile)
}
