package com.example.codelearn.repository

import android.net.Uri
import com.example.codelearn.domain.model.Role
import com.example.codelearn.domain.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.time.ZoneId

class AuthRepository(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    val currentUser: FirebaseUser? get() = auth.currentUser

    fun authState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        Unit
    }

    suspend fun register(name: String, email: String, password: String, country: String): Result<String> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("Registration failed")
        user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()).await()
        // Self-registered accounts are always STUDENT; Firestore rules prevent self-promotion.
        db.collection("users").document(user.uid).set(
            mapOf(
                "name" to name.trim(), "email" to email.trim(), "country" to country.trim(), "bio" to "",
                "role" to Role.STUDENT.name, "timezone" to ZoneId.systemDefault().id,
                "createdAt" to System.currentTimeMillis()
            )
        ).await()
        user.uid
    }

    suspend fun resetPassword(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email.trim()).await()
        Unit
    }

    fun logout() = auth.signOut()

    fun localProfile(): UserProfile? = auth.currentUser?.let {
        UserProfile(
            uid = it.uid, name = it.displayName ?: it.email?.substringBefore('@') ?: "Student",
            email = it.email ?: "", photoUrl = it.photoUrl?.toString(), timezone = ZoneId.systemDefault().id
        )
    }

    suspend fun loadProfile(uid: String): UserProfile? = try {
        val d = db.collection("users").document(uid).get().await()
        val base = localProfile()
        if (!d.exists() || base == null) base else base.copy(
            name = d.getString("name") ?: base.name,
            country = d.getString("country") ?: "",
            bio = d.getString("bio") ?: "",
            photoUrl = d.getString("photoUrl") ?: base.photoUrl,
            role = runCatching { Role.valueOf(d.getString("role") ?: "STUDENT") }.getOrDefault(Role.STUDENT),
            timezone = d.getString("timezone") ?: base.timezone
        )
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        localProfile()
    }

    suspend fun updateProfile(uid: String, name: String, country: String, bio: String, photo: Uri?): Result<Unit> = runCatching {
        var photoUrl: String? = null
        if (photo != null) {
            val ref = storage.reference.child("avatars/$uid.jpg")
            ref.putFile(photo).await()
            photoUrl = ref.downloadUrl.await().toString()
        }
        val data = mutableMapOf<String, Any>("name" to name.trim(), "country" to country.trim(), "bio" to bio.trim())
        if (photoUrl != null) data["photoUrl"] = photoUrl
        db.collection("users").document(uid).set(data, com.google.firebase.firestore.SetOptions.merge()).await()
        val req = UserProfileChangeRequest.Builder().setDisplayName(name.trim())
        if (photoUrl != null) req.setPhotoUri(Uri.parse(photoUrl))
        auth.currentUser?.updateProfile(req.build())?.await()
        Unit
    }
}
