package com.example.codelearn.data

import android.content.Context
import com.example.codelearn.BuildConfig
import com.example.codelearn.data.local.AppDatabase
import com.example.codelearn.data.local.SettingsStore
import com.example.codelearn.data.remote.CloudSync
import com.example.codelearn.data.remote.Judge0Client
import com.example.codelearn.repository.AuthRepository
import com.example.codelearn.repository.LearningRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

/** Manual dependency container (keeps the project free of annotation-processing DI setup). */
class AppContainer(ctx: Context) {
    val db: AppDatabase = AppDatabase.build(ctx)
    val settings = SettingsStore(ctx)
    val cloud = CloudSync(FirebaseFirestore.getInstance())
    val auth = AuthRepository(FirebaseAuth.getInstance(), FirebaseFirestore.getInstance(), FirebaseStorage.getInstance())
    val learning = LearningRepository(db.dao(), cloud)
    val judge = Judge0Client(BuildConfig.JUDGE0_BASE_URL, BuildConfig.JUDGE0_API_KEY)
}
