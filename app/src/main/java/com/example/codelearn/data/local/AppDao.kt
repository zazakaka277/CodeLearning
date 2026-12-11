package com.example.codelearn.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Enrollments
    @Query("SELECT * FROM enrollments WHERE uid = :uid") fun enrollments(uid: String): Flow<List<EnrollmentEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun enroll(e: EnrollmentEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun enrollAll(e: List<EnrollmentEntity>)

    // Lesson progress
    @Query("SELECT * FROM lesson_progress WHERE uid = :uid") fun progress(uid: String): Flow<List<LessonProgressEntity>>
    @Query("SELECT * FROM lesson_progress WHERE uid = :uid") suspend fun progressOnce(uid: String): List<LessonProgressEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun markLesson(p: LessonProgressEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun markLessons(p: List<LessonProgressEntity>)

    // Wishlist
    @Query("SELECT * FROM wishlist WHERE uid = :uid ORDER BY addedAt DESC") fun wishlist(uid: String): Flow<List<WishlistEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addWish(w: WishlistEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addWishes(w: List<WishlistEntity>)
    @Query("DELETE FROM wishlist WHERE uid = :uid AND courseId = :courseId") suspend fun removeWish(uid: String, courseId: String)

    // Submissions
    @Query("SELECT * FROM submissions WHERE uid = :uid ORDER BY submittedAt DESC") fun submissions(uid: String): Flow<List<SubmissionEntity>>
    @Query("SELECT * FROM submissions WHERE uid = :uid") suspend fun submissionsOnce(uid: String): List<SubmissionEntity>
    @Insert suspend fun addSubmission(s: SubmissionEntity): Long

    // Quiz results
    @Query("SELECT * FROM quiz_results WHERE uid = :uid ORDER BY takenAt DESC") fun quizResults(uid: String): Flow<List<QuizResultEntity>>
    @Query("SELECT * FROM quiz_results WHERE uid = :uid") suspend fun quizResultsOnce(uid: String): List<QuizResultEntity>
    @Insert suspend fun addQuizResult(r: QuizResultEntity): Long

    // Certificates
    @Query("SELECT * FROM certificates WHERE uid = :uid ORDER BY issuedAt DESC") fun certificates(uid: String): Flow<List<CertificateEntity>>
    @Query("SELECT COUNT(*) FROM certificates WHERE uid = :uid AND courseId = :courseId") suspend fun hasCertificate(uid: String, courseId: String): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addCertificate(c: CertificateEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addCertificates(c: List<CertificateEntity>)

    // Reviews
    @Query("SELECT * FROM reviews WHERE courseId = :courseId ORDER BY createdAt DESC") fun reviews(courseId: String): Flow<List<ReviewEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertReview(r: ReviewEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertReviews(r: List<ReviewEntity>)

    // Notifications
    @Query("SELECT * FROM notifications WHERE uid = :uid ORDER BY createdAt DESC") fun notifications(uid: String): Flow<List<NotificationEntity>>
    @Insert suspend fun addNotification(n: NotificationEntity)
    @Query("UPDATE notifications SET `read` = 1 WHERE uid = :uid") suspend fun markAllRead(uid: String)
}
