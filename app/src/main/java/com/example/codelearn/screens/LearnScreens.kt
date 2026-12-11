package com.example.codelearn.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavHostController
import com.example.codelearn.R
import com.example.codelearn.components.*
import com.example.codelearn.data.sample.SampleData
import com.example.codelearn.domain.model.Lesson
import com.example.codelearn.domain.model.LessonType
import com.example.codelearn.navigation.Routes
import com.example.codelearn.theme.BrandGradient
import com.example.codelearn.utils.CodeHighlighter
import com.example.codelearn.utils.CourseProgress
import com.example.codelearn.utils.Fmt
import com.example.codelearn.viewmodel.CodeViewModel
import com.example.codelearn.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun CourseDetailScreen(nav: NavHostController, vm: MainViewModel, courseId: String) {
    val course = SampleData.course(courseId)
    if (course == null) {
        ScreenScaffold(title = "", onBack = { nav.popBackStack() }) { EmptyState(Icons.Filled.ErrorOutline, stringResource(R.string.no_results), modifier = Modifier.padding(it)) }
        return
    }
    val snack = LocalSnack.current
    val scope = rememberCoroutineScope()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val enrollments by vm.enrollments.collectAsStateWithLifecycle()
    val wishlist by vm.wishlist.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val quizResults by vm.quizResults.collectAsStateWithLifecycle()
    val submissions by vm.submissions.collectAsStateWithLifecycle()
    val reviews by remember(courseId) { vm.reviews(courseId) }.collectAsStateWithLifecycle(emptyList())
    LaunchedEffect(courseId) { vm.refreshReviews(courseId) }

    val enrolled = enrollments.any { it.courseId == courseId }
    val wished = wishlist.any { it.courseId == courseId }
    val fraction = CourseProgress.fraction(course, progress, quizResults, submissions)
    val doneLessons = progress.filter { it.courseId == courseId }.map { it.lessonId }.toSet()
    val instructor = SampleData.instructor(course.instructorId)
    val needEnroll = "Enroll in this course to unlock the content."

    ScreenScaffold(
        title = course.title, onBack = { nav.popBackStack() },
        actions = {
            IconButton({ vm.toggleWishlist(courseId) }) {
                Icon(if (wished) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = stringResource(R.string.wishlist),
                    tint = if (wished) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
            }
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                CourseThumb(course, Modifier.fillMaxWidth().height(160.dp).clip(MaterialTheme.shapes.large), iconSize = 64.dp)
                Spacer(Modifier.height(12.dp))
                Text(course.title, style = MaterialTheme.typography.headlineSmall)
                Text("${instructor?.name ?: ""} · ${instructor?.title ?: ""}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    Pill(levelLabel(course.level))
                    Pill(Fmt.hours(course.durationHours))
                    Pill("${course.lessons.size} ${stringResource(R.string.lessons).lowercase()}")
                    Pill("${course.quizzes.size} ${stringResource(R.string.quizzes).lowercase()}")
                }
                Spacer(Modifier.height(8.dp))
                RatingText(course.rating, course.studentCount)
                Spacer(Modifier.height(12.dp))
                if (enrolled) {
                    LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape))
                    Text("${(fraction * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    PrimaryButton(stringResource(R.string.continue_btn), onClick = {
                        val next = course.lessons.firstOrNull { it.id !in doneLessons } ?: course.lessons.first()
                        nav.navigate(Routes.lesson(courseId, next.id))
                    })
                } else {
                    PrimaryButton(
                        stringResource(R.string.enroll_now) + " · " + priceLabel(course.priceUsd, settings.currency),
                        onClick = { vm.enroll(courseId); scope.launch { snack.ok("Enrolled in ${course.title}") } }
                    )
                }
            }
            item {
                Text(stringResource(R.string.about), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(course.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.objectives), style = MaterialTheme.typography.titleMedium)
                course.objectives.forEach {
                    Row(Modifier.padding(top = 6.dp)) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(it)
                    }
                }
            }
            item { Text(stringResource(R.string.curriculum), style = MaterialTheme.typography.titleLarge) }
            items(course.lessons, key = { it.id }) { l ->
                ContentRow(
                    icon = if (l.type == LessonType.VIDEO) Icons.Filled.PlayCircle else Icons.Filled.MenuBook,
                    title = l.title, subtitle = "${if (l.type == LessonType.VIDEO) "Video" else "Reading"} · ${l.minutes} min",
                    done = l.id in doneLessons
                ) { if (enrolled) nav.navigate(Routes.lesson(courseId, l.id)) else scope.launch { snack.err(needEnroll) } }
            }
            items(course.quizzes, key = { it.id }) { q ->
                val passed = quizResults.any { it.quizId == q.id && CourseProgress.passed(it.score, it.total) }
                ContentRow(Icons.Filled.Quiz, q.title, "${q.questions.size} questions", passed) {
                    if (enrolled) nav.navigate(Routes.quiz(q.id)) else scope.launch { snack.err(needEnroll) }
                }
            }
            items(course.exercises, key = { it.id }) { e ->
                ContentRow(Icons.Filled.Code, e.title, e.language.replaceFirstChar { it.uppercase() } + " exercise", submissions.any { it.exerciseId == e.id && it.passed }) {
                    if (enrolled) nav.navigate(Routes.code(e.id)) else scope.launch { snack.err(needEnroll) }
                }
            }
            item {
                Text(stringResource(R.string.reviews), style = MaterialTheme.typography.titleLarge)
                if (reviews.isNotEmpty()) {
                    Text("%.1f from %d review(s)".format(reviews.map { it.rating }.average(), reviews.size), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (reviews.isEmpty()) item { Text("No reviews yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(reviews, key = { it.id }) { r ->
                SurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(null, r.userName, 32.dp)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(r.userName, fontWeight = FontWeight.SemiBold)
                            Text(Fmt.date(r.createdAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Stars(r.rating)
                    }
                    if (r.comment.isNotBlank()) { Spacer(Modifier.height(8.dp)); Text(r.comment) }
                }
            }
            if (enrolled) item {
                var rating by rememberSaveable { mutableIntStateOf(5) }
                var comment by rememberSaveable { mutableStateOf("") }
                SurfaceCard {
                    Text("Rate this course", style = MaterialTheme.typography.titleMedium)
                    Row {
                        (1..5).forEach { i ->
                            IconButton({ rating = i }) {
                                Icon(if (i <= rating) Icons.Filled.Star else Icons.Filled.StarBorder, contentDescription = "$i stars", tint = Color(0xFFF59E0B))
                            }
                        }
                    }
                    FormField(comment, { comment = it }, "Your review", singleLine = false, minLines = 2)
                    Spacer(Modifier.height(8.dp))
                    PrimaryButton(stringResource(R.string.submit_answer), onClick = {
                        vm.addReview(courseId, rating, comment); comment = ""
                        scope.launch { snack.ok("Thanks for your review!") }
                    })
                }
            }
        }
    }
}

@Composable
private fun Stars(rating: Int) {
    Row {
        (1..5).forEach { Icon(if (it <= rating) Icons.Filled.Star else Icons.Filled.StarBorder, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp)) }
    }
}

@Composable
private fun ContentRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, done: Boolean, onClick: () -> Unit) {
    SurfaceCard(Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (done) Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = MaterialTheme.colorScheme.tertiary)
        }
    }
}

// ---------------------------------------------------------------- Lessons

@Composable
fun LessonScreen(nav: NavHostController, vm: MainViewModel, courseId: String, lessonId: String) {
    val course = SampleData.course(courseId)
    val lesson = SampleData.lesson(lessonId)
    val enrollments by vm.enrollments.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val snack = LocalSnack.current
    val scope = rememberCoroutineScope()

    if (course == null || lesson == null) {
        ScreenScaffold(title = "", onBack = { nav.popBackStack() }) { EmptyState(Icons.Filled.ErrorOutline, stringResource(R.string.no_results), modifier = Modifier.padding(it)) }
        return
    }
    val enrolled = enrollments.any { it.courseId == courseId }
    val done = progress.any { it.lessonId == lessonId }
    val index = course.lessons.indexOfFirst { it.id == lessonId }
    val next = course.lessons.getOrNull(index + 1)

    ScreenScaffold(title = lesson.title, onBack = { nav.popBackStack() }) { padding ->
        if (!enrolled) {
            EmptyState(Icons.Filled.Lock, "Enroll to watch this lesson", actionText = stringResource(R.string.enroll_now), onAction = { vm.enroll(courseId) }, modifier = Modifier.padding(padding))
            return@ScreenScaffold
        }
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (lesson.type == LessonType.VIDEO && lesson.videoUrl != null) VideoPlayer(lesson.videoUrl)
            Text(course.title + " · " + (index + 1) + "/" + course.lessons.size, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(lesson.title, style = MaterialTheme.typography.headlineSmall)
            ReadingContent(lesson.content)
            if (lesson.type == LessonType.VIDEO) {
                Text("Sample clip: replace the lesson video URL in SampleData with your own hosted video.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            PrimaryButton(
                if (done) "Completed" else stringResource(R.string.mark_complete), enabled = !done,
                onClick = { vm.completeLesson(lesson); scope.launch { snack.ok("Lesson completed") } }
            )
            if (next != null) {
                OutlinedButton(onClick = { nav.navigate(Routes.lesson(courseId, next.id)) { popUpTo(Routes.CoursePattern) } }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.next) + ": " + next.title)
                }
            } else {
                OutlinedButton(onClick = { nav.popBackStack() }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.quizzes) + " / " + stringResource(R.string.exercises)) }
            }
        }
    }
}

@Composable
fun VideoPlayer(url: String) {
    val ctx = LocalContext.current
    val player = remember(url) {
        ExoPlayer.Builder(ctx).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    AndroidView(
        factory = { PlayerView(it).apply { this.player = player } },
        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.medium).background(Color.Black)
    )
}

/** Renders simple lesson text; fenced ``` blocks are shown as code. */
@Composable
fun ReadingContent(text: String) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val blocks = remember(text) {
        val out = mutableListOf<Pair<Boolean, String>>()
        var inCode = false
        val buf = StringBuilder()
        text.lines().forEach { line ->
            if (line.trim().startsWith("```")) {
                if (buf.isNotEmpty()) out += inCode to buf.toString().trimEnd()
                buf.clear(); inCode = !inCode
            } else buf.appendLine(line)
        }
        if (buf.isNotEmpty()) out += inCode to buf.toString().trimEnd()
        out
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        blocks.forEach { (code, body) ->
            if (code) {
                Text(
                    body, fontFamily = FontFamily.Monospace, fontSize = 13.sp,
                    color = if (dark) Color(0xFFE2E8F0) else Color(0xFFE2E8F0),
                    modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).background(Color(0xFF0F172A)).horizontalScroll(rememberScrollState()).padding(12.dp)
                )
            } else Text(body.trim(), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

// ---------------------------------------------------------------- Practice and editor

@Composable
fun PracticeScreen(nav: NavHostController, vm: MainViewModel) {
    val submissions by vm.submissions.collectAsStateWithLifecycle()
    val items = SampleData.courses.flatMap { c -> c.exercises.map { c to it } }
    ScreenScaffold(title = stringResource(R.string.practice), onBack = { nav.popBackStack() }) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text("Code runs on a remote execution service. You need an internet connection.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(items, key = { it.second.id }) { (c, e) ->
                val solved = submissions.any { it.exerciseId == e.id && it.passed }
                Card(onClick = { nav.navigate(Routes.code(e.id)) }, shape = MaterialTheme.shapes.medium) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        CourseThumb(c, Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)), iconSize = 24.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(e.title, style = MaterialTheme.typography.titleMedium)
                            Text(c.title + " · " + e.language, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (solved) Icon(Icons.Filled.CheckCircle, contentDescription = "Solved", tint = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
    }
}

@Composable
fun CodeEditorScreen(nav: NavHostController, main: MainViewModel, vm: CodeViewModel, exerciseId: String) {
    val ex = SampleData.exercise(exerciseId)
    if (ex == null) {
        ScreenScaffold(title = "", onBack = { nav.popBackStack() }) { EmptyState(Icons.Filled.ErrorOutline, stringResource(R.string.no_results), modifier = Modifier.padding(it)) }
        return
    }
    val ui by vm.ui.collectAsStateWithLifecycle()
    val snack = LocalSnack.current
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    var code by rememberSaveable(ex.id) { mutableStateOf(ex.starterCode) }
    var stdin by rememberSaveable(ex.id) { mutableStateOf(ex.testCases.firstOrNull()?.input ?: "") }
    val highlighter = remember(ex.language, dark) { CodeHighlighter(ex.language, dark) }

    LaunchedEffect(ui.submitMessage) {
        val m = ui.submitMessage ?: return@LaunchedEffect
        if (ui.results.all { it.passed }) snack.ok(m) else snack.err(m)
    }

    ScreenScaffold(title = ex.title, onBack = { nav.popBackStack() }) { padding ->
        Column(Modifier.padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SurfaceCard {
                Pill(ex.language.replaceFirstChar { it.uppercase() })
                Spacer(Modifier.height(8.dp))
                Text(ex.description)
                Spacer(Modifier.height(8.dp))
                Text("Example: input \"${ex.testCases.first().input.ifBlank { "(none)" }}\" → output \"${ex.testCases.first().expectedOutput}\"",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            BasicTextField(
                value = code, onValueChange = { code = it },
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 20.sp),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                visualTransformation = highlighter,
                modifier = Modifier.fillMaxWidth().heightIn(min = 240.dp).clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), MaterialTheme.shapes.medium).padding(12.dp)
            )
            FormField(stdin, { stdin = it }, "Input (stdin)", singleLine = false, minLines = 1)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { vm.run(ex, code, stdin) }, enabled = !ui.running, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null); Spacer(Modifier.width(4.dp)); Text(stringResource(R.string.run_code))
                }
                Button(onClick = { vm.submit(ex, code) }, enabled = !ui.running, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Icon(Icons.Filled.Send, contentDescription = null); Spacer(Modifier.width(4.dp)); Text(stringResource(R.string.submit_answer))
                }
            }
            TextButton(onClick = { code = ex.starterCode }) { Text("Reset to starter code") }
            if (ui.running) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (ui.output.isNotBlank()) {
                Text(stringResource(R.string.output), style = MaterialTheme.typography.titleMedium)
                Text(
                    ui.output, fontFamily = FontFamily.Monospace, fontSize = 13.sp,
                    color = if (ui.isError) Color(0xFFFCA5A5) else Color(0xFFE2E8F0),
                    modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(Color(0xFF0B1220)).padding(12.dp)
                )
            }
            if (ui.results.isNotEmpty()) {
                Text("Test cases", style = MaterialTheme.typography.titleMedium)
                ui.results.forEach { r ->
                    SurfaceCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (r.passed) Icons.Filled.CheckCircle else Icons.Filled.Cancel, contentDescription = if (r.passed) "Passed" else "Failed",
                                tint = if (r.passed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(8.dp))
                            Text("Test ${r.index}: " + if (r.passed) "passed" else "failed", fontWeight = FontWeight.SemiBold)
                        }
                        if (!r.passed) {
                            Text("Expected: ${r.expected}", fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                            Text("Got: ${r.actual.ifBlank { r.error.ifBlank { "(no output)" } }}", fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Quiz

@Composable
fun QuizScreen(nav: NavHostController, vm: MainViewModel, quizId: String) {
    val quiz = SampleData.quiz(quizId)
    if (quiz == null) {
        ScreenScaffold(title = "", onBack = { nav.popBackStack() }) { EmptyState(Icons.Filled.ErrorOutline, stringResource(R.string.no_results), modifier = Modifier.padding(it)) }
        return
    }
    val orders = remember(quizId) { quiz.questions.mapIndexed { i, q -> q.options.indices.shuffled(Random(quizId.hashCode() + i)) } }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var checked by rememberSaveable { mutableStateOf(false) }
    val q = quiz.questions[index]
    val order = orders[index]
    val last = index == quiz.questions.lastIndex

    ScreenScaffold(title = quiz.title, onBack = { nav.popBackStack() }) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LinearProgressIndicator(progress = { (index + 1f) / quiz.questions.size }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape))
            Text("Question ${index + 1} of ${quiz.questions.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(q.text, style = MaterialTheme.typography.titleLarge)
            order.forEachIndexed { pos, optIdx ->
                val isCorrect = optIdx == q.correctIndex
                val isSelected = selected == pos
                val container = when {
                    checked && isCorrect -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f)
                    checked && isSelected -> MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                Card(
                    onClick = { if (!checked) selected = pos },
                    colors = CardDefaults.cardColors(containerColor = container),
                    shape = MaterialTheme.shapes.medium,
                    border = androidx.compose.foundation.BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = isSelected, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(q.options[optIdx], Modifier.weight(1f))
                        if (checked && isCorrect) Icon(Icons.Filled.CheckCircle, contentDescription = "Correct answer", tint = MaterialTheme.colorScheme.tertiary)
                        if (checked && isSelected && !isCorrect) Icon(Icons.Filled.Cancel, contentDescription = "Wrong answer", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            if (checked) {
                SurfaceCard { Text(q.explanation) }
                PrimaryButton(if (last) "Finish" else stringResource(R.string.next), onClick = {
                    if (last) {
                        vm.saveQuiz(quiz, score)
                        nav.navigate(Routes.quizResult(quizId, score, quiz.questions.size)) { popUpTo(Routes.CoursePattern) }
                    } else { index++; selected = -1; checked = false }
                })
            } else {
                PrimaryButton("Check answer", enabled = selected >= 0, onClick = {
                    checked = true
                    if (order[selected] == q.correctIndex) score++
                })
            }
        }
    }
}

@Composable
fun QuizResultScreen(nav: NavHostController, quizId: String, score: Int, total: Int) {
    val quiz = SampleData.quiz(quizId)
    val passed = CourseProgress.passed(score, total)
    val pct = if (total == 0) 0f else score.toFloat() / total
    val anim = remember { Animatable(0f) }
    LaunchedEffect(pct) { anim.animateTo(pct, tween(900)) }
    val color = if (passed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
    val track = MaterialTheme.colorScheme.surfaceVariant
    ScreenScaffold(title = quiz?.title ?: "", onBack = { nav.popBackStack() }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 18.dp.toPx()
                    drawArc(track, 0f, 360f, false, topLeft = Offset(stroke / 2, stroke / 2), size = Size(size.width - stroke, size.height - stroke), style = Stroke(stroke))
                    drawArc(color, -90f, 360f * anim.value, false, topLeft = Offset(stroke / 2, stroke / 2), size = Size(size.width - stroke, size.height - stroke), style = Stroke(stroke, cap = StrokeCap.Round))
                }
                Text("${(pct * 100).toInt()}%", style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(Modifier.height(24.dp))
            Text("$score / $total", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(if (passed) R.string.quiz_passed else R.string.quiz_failed), textAlign = TextAlign.Center, color = color, fontWeight = FontWeight.SemiBold)
            Text("Pass mark: ${CourseProgress.PASS_PERCENT}%", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(32.dp))
            PrimaryButton(stringResource(R.string.retry), onClick = { nav.navigate(Routes.quiz(quizId)) { popUpTo(Routes.QuizResultPattern) { inclusive = true } } })
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { quiz?.let { nav.popBackStack(Routes.CoursePattern, false) } }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(quiz?.let { SampleData.course(it.courseId)?.title } ?: "Back")
            }
        }
    }
}

