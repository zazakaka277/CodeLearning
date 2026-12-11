package com.example.codelearn.domain.model

enum class Role { STUDENT, INSTRUCTOR, ADMIN }
enum class Level { BEGINNER, INTERMEDIATE, ADVANCED }
enum class LessonType { VIDEO, READING }

data class Category(val id: String, val name: String, val iconKey: String)
data class Instructor(val id: String, val name: String, val title: String, val bio: String)

data class Lesson(
    val id: String,
    val courseId: String,
    val title: String,
    val type: LessonType,
    val minutes: Int,
    val content: String,
    val videoUrl: String? = null
)

data class Question(
    val id: String,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class Quiz(val id: String, val courseId: String, val title: String, val questions: List<Question>)
data class TestCase(val input: String, val expectedOutput: String)

data class CodingExercise(
    val id: String,
    val courseId: String,
    val title: String,
    val description: String,
    val language: String,
    val starterCode: String,
    val testCases: List<TestCase>
)

data class Course(
    val id: String,
    val title: String,
    val categoryId: String,
    val instructorId: String,
    val description: String,
    val level: Level,
    val durationHours: Double,
    val priceUsd: Double,
    val rating: Double,
    val studentCount: Int,
    val colorStart: Long,
    val colorEnd: Long,
    val iconKey: String,
    val objectives: List<String>,
    val lessons: List<Lesson>,
    val quizzes: List<Quiz>,
    val exercises: List<CodingExercise>
) {
    val totalUnits: Int get() = lessons.size + quizzes.size + exercises.size
}

data class UserProfile(
    val uid: String,
    val name: String,
    val email: String,
    val country: String = "",
    val bio: String = "",
    val photoUrl: String? = null,
    val role: Role = Role.STUDENT,
    val timezone: String = ""
)

data class Announcement(val id: String, val title: String, val body: String, val createdAt: Long)

data class CourseDraft(
    val id: String,
    val ownerUid: String,
    val ownerName: String,
    val title: String,
    val categoryId: String,
    val description: String,
    val status: String,
    val createdAt: Long
)

data class RunResult(val stdout: String, val error: String, val status: String, val timeSeconds: String?) {
    val ok: Boolean get() = error.isBlank() && status == "Accepted"
}

data class ActivityItem(val title: String, val time: Long, val kind: String)
