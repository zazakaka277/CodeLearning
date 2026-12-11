package com.example.codelearn.utils

import com.example.codelearn.data.local.LessonProgressEntity
import com.example.codelearn.data.local.QuizResultEntity
import com.example.codelearn.data.local.SubmissionEntity
import com.example.codelearn.domain.model.ActivityItem
import com.example.codelearn.domain.model.Course
import com.example.codelearn.data.sample.SampleData
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

object CourseProgress {
    const val PASS_PERCENT = 60

    fun passed(score: Int, total: Int) = total > 0 && score * 100 >= total * PASS_PERCENT

    fun fraction(
        course: Course,
        lessons: List<LessonProgressEntity>,
        quizzes: List<QuizResultEntity>,
        subs: List<SubmissionEntity>
    ): Float {
        if (course.totalUnits == 0) return 0f
        val l = lessons.filter { it.courseId == course.id }.map { it.lessonId }.toSet().size
        val q = course.quizzes.count { qz -> quizzes.any { it.quizId == qz.id && passed(it.score, it.total) } }
        val e = course.exercises.count { ex -> subs.any { it.exerciseId == ex.id && it.passed } }
        return ((l + q + e).toFloat() / course.totalUnits).coerceIn(0f, 1f)
    }

    private fun day(epoch: Long): LocalDate = Instant.ofEpochMilli(epoch).atZone(ZoneId.systemDefault()).toLocalDate()

    fun activityDays(lessons: List<LessonProgressEntity>, quizzes: List<QuizResultEntity>, subs: List<SubmissionEntity>): Set<LocalDate> =
        (lessons.map { it.completedAt } + quizzes.map { it.takenAt } + subs.map { it.submittedAt }).map { day(it) }.toSet()

    fun streak(days: Set<LocalDate>): Int {
        var d = LocalDate.now()
        if (d !in days) d = d.minusDays(1)
        var n = 0
        while (d in days) {
            n++
            d = d.minusDays(1)
        }
        return n
    }

    fun lessonsThisWeek(lessons: List<LessonProgressEntity>): Int {
        val monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return lessons.count { !day(it.completedAt).isBefore(monday) }
    }

    /** Activity counts for the last 7 days, oldest first. */
    fun last7Days(days: List<Long>): List<Pair<LocalDate, Int>> {
        val today = LocalDate.now()
        val counts = days.map { day(it) }.groupingBy { it }.eachCount()
        return (6 downTo 0).map { today.minusDays(it.toLong()).let { d -> d to (counts[d] ?: 0) } }
    }

    fun allEvents(lessons: List<LessonProgressEntity>, quizzes: List<QuizResultEntity>, subs: List<SubmissionEntity>): List<Long> =
        lessons.map { it.completedAt } + quizzes.map { it.takenAt } + subs.map { it.submittedAt }

    fun recent(lessons: List<LessonProgressEntity>, quizzes: List<QuizResultEntity>, subs: List<SubmissionEntity>): List<ActivityItem> {
        val a = lessons.map { ActivityItem("Completed: " + (SampleData.lesson(it.lessonId)?.title ?: "lesson"), it.completedAt, "lesson") }
        val b = quizzes.map { ActivityItem("Quiz ${it.score}/${it.total}: " + (SampleData.quiz(it.quizId)?.title ?: "quiz"), it.takenAt, "quiz") }
        val c = subs.map {
            ActivityItem((if (it.passed) "Solved: " else "Attempted: ") + (SampleData.exercise(it.exerciseId)?.title ?: "exercise"), it.submittedAt, "code")
        }
        return (a + b + c).sortedByDescending { it.time }.take(6)
    }
}
