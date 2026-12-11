package com.example.codelearn.repository

import com.example.codelearn.data.local.*
import com.example.codelearn.data.remote.CloudSync
import com.example.codelearn.data.sample.SampleData
import com.example.codelearn.domain.model.Lesson
import com.example.codelearn.domain.model.Quiz
import com.example.codelearn.utils.CourseProgress
import java.util.UUID

class LearningRepository(private val dao: AppDao, private val cloud: CloudSync) {

    suspend fun enroll(uid: String, courseId: String) {
        val e = EnrollmentEntity(uid, courseId, System.currentTimeMillis())
        dao.enroll(e)
        val title = SampleData.course(courseId)?.title ?: courseId
        notify(uid, "Enrolled", "You are now enrolled in $title. Happy learning!")
        cloud.pushEnrollment(e)
    }

    suspend fun setWishlist(uid: String, courseId: String, on: Boolean) {
        val now = System.currentTimeMillis()
        if (on) dao.addWish(WishlistEntity(uid, courseId, now)) else dao.removeWish(uid, courseId)
        cloud.setWishlist(uid, courseId, on, now)
    }

    suspend fun completeLesson(uid: String, lesson: Lesson) {
        val p = LessonProgressEntity(uid, lesson.id, lesson.courseId, System.currentTimeMillis())
        dao.markLesson(p)
        cloud.pushProgress(p)
        issueCertificateIfDone(uid, lesson.courseId)
    }

    suspend fun saveQuiz(uid: String, quiz: Quiz, score: Int) {
        val r = QuizResultEntity(uid = uid, quizId = quiz.id, courseId = quiz.courseId, score = score, total = quiz.questions.size, takenAt = System.currentTimeMillis())
        dao.addQuizResult(r)
        cloud.pushQuiz(r)
        issueCertificateIfDone(uid, quiz.courseId)
    }

    suspend fun saveSubmission(uid: String, exerciseId: String, courseId: String, code: String, passed: Int, total: Int) {
        val s = SubmissionEntity(
            uid = uid, exerciseId = exerciseId, courseId = courseId, code = code,
            passed = passed == total && total > 0, passedCount = passed, total = total, submittedAt = System.currentTimeMillis()
        )
        dao.addSubmission(s)
        cloud.pushSubmission(s)
        issueCertificateIfDone(uid, courseId)
    }

    private suspend fun issueCertificateIfDone(uid: String, courseId: String) {
        val course = SampleData.course(courseId) ?: return
        if (dao.hasCertificate(uid, courseId) > 0) return
        val f = CourseProgress.fraction(course, dao.progressOnce(uid), dao.quizResultsOnce(uid), dao.submissionsOnce(uid))
        if (f >= 0.999f) {
            val cert = CertificateEntity(uid, courseId, "CL-" + UUID.randomUUID().toString().take(8).uppercase(), System.currentTimeMillis())
            dao.addCertificate(cert)
            notify(uid, "Certificate earned", "You completed ${course.title}. Your certificate is ready.")
            cloud.pushCertificate(cert)
        }
    }

    suspend fun addReview(uid: String, userName: String, courseId: String, rating: Int, comment: String) {
        val r = ReviewEntity("${courseId}_$uid", courseId, uid, userName, rating, comment.trim(), System.currentTimeMillis())
        dao.upsertReview(r)
        cloud.pushReview(r)
    }

    suspend fun refreshReviews(courseId: String) {
        val remote = cloud.fetchReviews(courseId)
        if (remote.isNotEmpty()) dao.upsertReviews(remote)
    }

    suspend fun notify(uid: String, title: String, body: String) {
        dao.addNotification(NotificationEntity(uid = uid, title = title, body = body, createdAt = System.currentTimeMillis()))
    }

    suspend fun welcome(uid: String, name: String) =
        notify(uid, "Welcome to Global CodeLearn", "Hi $name! Pick a course and start your first lesson today.")

    suspend fun pullCloud(uid: String) {
        val data = cloud.pullAll(uid) ?: return
        dao.enrollAll(data.enrollments)
        dao.markLessons(data.progress)
        dao.addWishes(data.wishlist)
        dao.addCertificates(data.certificates)
    }
}
