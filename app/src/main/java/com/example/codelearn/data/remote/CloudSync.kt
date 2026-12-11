package com.example.codelearn.data.remote

import android.util.Log
import com.example.codelearn.data.local.*
import com.example.codelearn.domain.model.*
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

data class CloudData(
    val enrollments: List<EnrollmentEntity>,
    val progress: List<LessonProgressEntity>,
    val wishlist: List<WishlistEntity>,
    val certificates: List<CertificateEntity>
)

/**
 * Best-effort Firestore synchronization. Local Room data is always written first, so the
 * app keeps working offline or while Firebase is not configured.
 */
class CloudSync(private val db: FirebaseFirestore) {
    private val tag = "CloudSync"

    private suspend fun <T> safe(default: T, block: suspend () -> T): T = try {
        withTimeoutOrNull(15_000) { block() } ?: default
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(tag, "Cloud call failed: ${e.message}")
        default
    }

    private fun user(uid: String) = db.collection("users").document(uid)

    suspend fun pushEnrollment(e: EnrollmentEntity) = safe(Unit) {
        db.collection("enrollments").document("${e.uid}_${e.courseId}")
            .set(mapOf("uid" to e.uid, "courseId" to e.courseId, "enrolledAt" to e.enrolledAt)).await()
        Unit
    }

    suspend fun pushProgress(p: LessonProgressEntity) = safe(Unit) {
        user(p.uid).collection("progress").document(p.lessonId)
            .set(mapOf("lessonId" to p.lessonId, "courseId" to p.courseId, "completedAt" to p.completedAt)).await()
        Unit
    }

    suspend fun setWishlist(uid: String, courseId: String, on: Boolean, at: Long) = safe(Unit) {
        val ref = user(uid).collection("wishlist").document(courseId)
        if (on) ref.set(mapOf("courseId" to courseId, "addedAt" to at)).await() else ref.delete().await()
        Unit
    }

    suspend fun pushCertificate(c: CertificateEntity) = safe(Unit) {
        user(c.uid).collection("certificates").document(c.courseId)
            .set(mapOf("courseId" to c.courseId, "code" to c.code, "issuedAt" to c.issuedAt)).await()
        Unit
    }

    suspend fun pushSubmission(s: SubmissionEntity) = safe(Unit) {
        user(s.uid).collection("submissions").add(
            mapOf(
                "exerciseId" to s.exerciseId, "courseId" to s.courseId, "code" to s.code,
                "passed" to s.passed, "passedCount" to s.passedCount, "total" to s.total, "submittedAt" to s.submittedAt
            )
        ).await()
        Unit
    }

    suspend fun pushQuiz(r: QuizResultEntity) = safe(Unit) {
        user(r.uid).collection("quizResults").add(
            mapOf("quizId" to r.quizId, "courseId" to r.courseId, "score" to r.score, "total" to r.total, "takenAt" to r.takenAt)
        ).await()
        Unit
    }

    suspend fun pushReview(r: ReviewEntity) = safe(Unit) {
        db.collection("reviews").document(r.id).set(
            mapOf(
                "courseId" to r.courseId, "uid" to r.uid, "userName" to r.userName,
                "rating" to r.rating, "comment" to r.comment, "createdAt" to r.createdAt
            )
        ).await()
        Unit
    }

    suspend fun fetchReviews(courseId: String): List<ReviewEntity> = safe(emptyList()) {
        db.collection("reviews").whereEqualTo("courseId", courseId).limit(50).get().await().documents.mapNotNull { d ->
            ReviewEntity(
                id = d.id, courseId = courseId,
                uid = d.getString("uid") ?: return@mapNotNull null,
                userName = d.getString("userName") ?: "Student",
                rating = (d.getLong("rating") ?: 5L).toInt(),
                comment = d.getString("comment") ?: "",
                createdAt = d.getLong("createdAt") ?: 0L
            )
        }
    }

    suspend fun pullAll(uid: String): CloudData? = safe<CloudData?>(null) {
        val enrollments = db.collection("enrollments").whereEqualTo("uid", uid).get().await().documents.mapNotNull { d ->
            EnrollmentEntity(uid, d.getString("courseId") ?: return@mapNotNull null, d.getLong("enrolledAt") ?: 0L)
        }
        val progress = user(uid).collection("progress").get().await().documents.mapNotNull { d ->
            LessonProgressEntity(uid, d.id, d.getString("courseId") ?: return@mapNotNull null, d.getLong("completedAt") ?: 0L)
        }
        val wishlist = user(uid).collection("wishlist").get().await().documents.map { d ->
            WishlistEntity(uid, d.id, d.getLong("addedAt") ?: 0L)
        }
        val certs = user(uid).collection("certificates").get().await().documents.map { d ->
            CertificateEntity(uid, d.id, d.getString("code") ?: "", d.getLong("issuedAt") ?: 0L)
        }
        CloudData(enrollments, progress, wishlist, certs)
    }

    // ---- Announcements, users, drafts and stats (instructor / admin tools) ----

    suspend fun announcements(): List<Announcement> = safe(emptyList()) {
        db.collection("announcements").orderBy("createdAt", Query.Direction.DESCENDING).limit(20).get().await()
            .documents.map { d ->
                Announcement(d.id, d.getString("title") ?: "", d.getString("body") ?: "", d.getLong("createdAt") ?: 0L)
            }
    }

    suspend fun postAnnouncement(title: String, body: String): Boolean = safe(false) {
        db.collection("announcements").add(mapOf("title" to title, "body" to body, "createdAt" to System.currentTimeMillis())).await()
        true
    }

    suspend fun listUsers(): List<UserProfile> = safe(emptyList()) {
        db.collection("users").limit(100).get().await().documents.map { d ->
            UserProfile(
                uid = d.id,
                name = d.getString("name") ?: "",
                email = d.getString("email") ?: "",
                country = d.getString("country") ?: "",
                role = runCatching { Role.valueOf(d.getString("role") ?: "STUDENT") }.getOrDefault(Role.STUDENT)
            )
        }
    }

    suspend fun setRole(uid: String, role: Role): Boolean = safe(false) {
        user(uid).update("role", role.name).await()
        true
    }

    suspend fun count(collection: String, field: String? = null, value: Any? = null): Long? = safe<Long?>(null) {
        val base: Query = db.collection(collection)
        val q = if (field != null) base.whereEqualTo(field, value) else base
        q.count().get(AggregateSource.SERVER).await().count
    }

    suspend fun submitDraft(ownerUid: String, ownerName: String, title: String, categoryId: String, description: String): Boolean =
        safe(false) {
            db.collection("courseDrafts").add(
                mapOf(
                    "ownerUid" to ownerUid, "ownerName" to ownerName, "title" to title, "categoryId" to categoryId,
                    "description" to description, "status" to "PENDING", "createdAt" to System.currentTimeMillis()
                )
            ).await()
            true
        }

    suspend fun drafts(ownerUid: String? = null): List<CourseDraft> = safe(emptyList()) {
        val base: Query = db.collection("courseDrafts")
        val q = if (ownerUid != null) base.whereEqualTo("ownerUid", ownerUid) else base
        q.limit(100).get().await().documents.map { d ->
            CourseDraft(
                d.id, d.getString("ownerUid") ?: "", d.getString("ownerName") ?: "", d.getString("title") ?: "",
                d.getString("categoryId") ?: "", d.getString("description") ?: "",
                d.getString("status") ?: "PENDING", d.getLong("createdAt") ?: 0L
            )
        }.sortedByDescending { it.createdAt }
    }

    suspend fun setDraftStatus(id: String, status: String): Boolean = safe(false) {
        db.collection("courseDrafts").document(id).update("status", status).await()
        true
    }
}
