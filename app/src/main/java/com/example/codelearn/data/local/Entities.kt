package com.example.codelearn.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "enrollments", primaryKeys = ["uid", "courseId"])
data class EnrollmentEntity(val uid: String, val courseId: String, val enrolledAt: Long)

@Entity(tableName = "lesson_progress", primaryKeys = ["uid", "lessonId"])
data class LessonProgressEntity(val uid: String, val lessonId: String, val courseId: String, val completedAt: Long)

@Entity(tableName = "wishlist", primaryKeys = ["uid", "courseId"])
data class WishlistEntity(val uid: String, val courseId: String, val addedAt: Long)

@Entity(tableName = "submissions")
data class SubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uid: String,
    val exerciseId: String,
    val courseId: String,
    val code: String,
    val passed: Boolean,
    val passedCount: Int,
    val total: Int,
    val submittedAt: Long
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uid: String,
    val quizId: String,
    val courseId: String,
    val score: Int,
    val total: Int,
    val takenAt: Long
)

@Entity(tableName = "certificates", primaryKeys = ["uid", "courseId"])
data class CertificateEntity(val uid: String, val courseId: String, val code: String, val issuedAt: Long)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val uid: String,
    val userName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uid: String,
    val title: String,
    val body: String,
    val createdAt: Long,
    val read: Boolean = false
)
