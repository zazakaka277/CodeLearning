package com.example.codelearn.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        EnrollmentEntity::class, LessonProgressEntity::class, WishlistEntity::class,
        SubmissionEntity::class, QuizResultEntity::class, CertificateEntity::class,
        ReviewEntity::class, NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        fun build(ctx: Context): AppDatabase =
            Room.databaseBuilder(ctx.applicationContext, AppDatabase::class.java, "codelearn.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
