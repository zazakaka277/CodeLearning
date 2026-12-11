package com.example.codelearn.viewmodel

import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.codelearn.data.AppContainer
import com.example.codelearn.data.local.*
import com.example.codelearn.data.sample.SampleData
import com.example.codelearn.domain.model.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class VMFactory(private val c: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(c) as T
        modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(c) as T
        modelClass.isAssignableFrom(CodeViewModel::class.java) -> CodeViewModel(c) as T
        modelClass.isAssignableFrom(AdminViewModel::class.java) -> AdminViewModel(c) as T
        else -> throw IllegalArgumentException("Unknown ViewModel ${modelClass.name}")
    }
}

// ---------------------------------------------------------------- Auth

data class AuthUiState(val loading: Boolean = false, val error: String? = null, val message: String? = null)

class AuthViewModel(private val c: AppContainer) : ViewModel() {
    private val _ui = MutableStateFlow(AuthUiState())
    val ui = _ui.asStateFlow()

    fun clear() { _ui.value = AuthUiState() }

    private fun friendly(e: Throwable): String {
        val m = e.localizedMessage ?: "Something went wrong"
        return when {
            m.contains("API key", true) || m.contains("CONFIGURATION_NOT_FOUND", true) ->
                "Firebase is not configured. Replace app/google-services.json (see README)."
            m.contains("password is invalid", true) || m.contains("credential", true) || m.contains("no user record", true) ->
                "Incorrect email or password."
            m.contains("already in use", true) -> "An account with this email already exists."
            m.contains("network", true) -> "Network error. Check your connection."
            m.contains("badly formatted", true) -> "Please enter a valid email address."
            else -> m
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) { _ui.value = AuthUiState(error = "Enter your email and password."); return }
        viewModelScope.launch {
            _ui.value = AuthUiState(loading = true)
            c.auth.login(email, password)
                .onSuccess { _ui.value = AuthUiState(); onSuccess() }
                .onFailure { _ui.value = AuthUiState(error = friendly(it)) }
        }
    }

    fun register(name: String, email: String, password: String, country: String, onSuccess: () -> Unit) {
        when {
            name.isBlank() || email.isBlank() -> { _ui.value = AuthUiState(error = "Name and email are required."); return }
            password.length < 6 -> { _ui.value = AuthUiState(error = "Password must be at least 6 characters."); return }
        }
        viewModelScope.launch {
            _ui.value = AuthUiState(loading = true)
            c.auth.register(name, email, password, country)
                .onSuccess { uid ->
                    c.learning.welcome(uid, name.trim())
                    _ui.value = AuthUiState(); onSuccess()
                }
                .onFailure { _ui.value = AuthUiState(error = friendly(it)) }
        }
    }

    fun reset(email: String) {
        if (email.isBlank()) { _ui.value = AuthUiState(error = "Enter your email."); return }
        viewModelScope.launch {
            _ui.value = AuthUiState(loading = true)
            c.auth.resetPassword(email)
                .onSuccess { _ui.value = AuthUiState(message = "sent") }
                .onFailure { _ui.value = AuthUiState(error = friendly(it)) }
        }
    }
}

// ---------------------------------------------------------------- Main (shared, activity scoped)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(private val c: AppContainer) : ViewModel() {
    private val dao get() = c.db.dao()

    val uid: StateFlow<String?> = c.auth.authState().map { it?.uid }
        .stateIn(viewModelScope, SharingStarted.Eagerly, c.auth.currentUser?.uid)

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile = _profile.asStateFlow()

    val settings: StateFlow<AppSettings> = c.settings.flow.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    private fun <T> perUser(f: (String) -> Flow<List<T>>): StateFlow<List<T>> =
        uid.flatMapLatest { u -> if (u == null) flowOf(emptyList()) else f(u) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val enrollments = perUser { dao.enrollments(it) }
    val progress = perUser { dao.progress(it) }
    val wishlist = perUser { dao.wishlist(it) }
    val submissions = perUser { dao.submissions(it) }
    val quizResults = perUser { dao.quizResults(it) }
    val certificates = perUser { dao.certificates(it) }
    val notifications = perUser { dao.notifications(it) }

    private val _announcements = MutableStateFlow<List<Announcement>>(emptyList())
    val announcements = _announcements.asStateFlow()

    init {
        viewModelScope.launch {
            uid.collect { u ->
                if (u == null) {
                    _profile.value = null
                } else {
                    _profile.value = c.auth.localProfile()
                    c.auth.loadProfile(u)?.let { _profile.value = it }
                    c.learning.pullCloud(u)
                    _announcements.value = c.cloud.announcements()
                }
            }
        }
    }

    fun reviews(courseId: String): Flow<List<ReviewEntity>> = dao.reviews(courseId)

    fun refreshReviews(courseId: String) = viewModelScope.launch { c.learning.refreshReviews(courseId) }

    fun refreshProfile() = viewModelScope.launch {
        uid.value?.let { u -> c.auth.loadProfile(u)?.let { _profile.value = it } }
    }

    fun enroll(courseId: String) = viewModelScope.launch { uid.value?.let { c.learning.enroll(it, courseId) } }

    fun toggleWishlist(courseId: String) = viewModelScope.launch {
        val u = uid.value ?: return@launch
        val on = wishlist.value.none { it.courseId == courseId }
        c.learning.setWishlist(u, courseId, on)
    }

    fun completeLesson(lesson: Lesson) = viewModelScope.launch { uid.value?.let { c.learning.completeLesson(it, lesson) } }

    fun saveQuiz(quiz: Quiz, score: Int) = viewModelScope.launch { uid.value?.let { c.learning.saveQuiz(it, quiz, score) } }

    fun addReview(courseId: String, rating: Int, comment: String) = viewModelScope.launch {
        val u = uid.value ?: return@launch
        c.learning.addReview(u, profile.value?.name ?: "Student", courseId, rating, comment)
    }

    fun markNotificationsRead() = viewModelScope.launch { uid.value?.let { dao.markAllRead(it) } }

    fun updateProfile(name: String, country: String, bio: String, photo: Uri?, onResult: (Result<Unit>) -> Unit) = viewModelScope.launch {
        val u = uid.value ?: return@launch
        val r = c.auth.updateProfile(u, name, country, bio, photo)
        if (r.isSuccess) refreshProfile().join()
        onResult(r)
    }

    fun signOut() = c.auth.logout()

    fun setOnboardingDone() = viewModelScope.launch { c.settings.setOnboardingDone() }
    fun setTheme(v: Int) = viewModelScope.launch { c.settings.setTheme(v) }
    fun setCurrency(v: String) = viewModelScope.launch { c.settings.setCurrency(v) }
    fun setWeeklyGoal(v: Int) = viewModelScope.launch { c.settings.setWeeklyGoal(v.coerceIn(1, 30)) }
    fun setLanguage(tag: String) = viewModelScope.launch {
        c.settings.setLanguage(tag)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }
}

// ---------------------------------------------------------------- Code editor

data class TestResult(val index: Int, val passed: Boolean, val expected: String, val actual: String, val error: String)

data class CodeUiState(
    val running: Boolean = false,
    val output: String = "",
    val isError: Boolean = false,
    val results: List<TestResult> = emptyList(),
    val submitMessage: String? = null
)

class CodeViewModel(private val c: AppContainer) : ViewModel() {
    private val _ui = MutableStateFlow(CodeUiState())
    val ui = _ui.asStateFlow()

    private fun norm(s: String) = s.replace("\r\n", "\n").trim()

    fun run(ex: CodingExercise, code: String, stdin: String) {
        viewModelScope.launch {
            _ui.value = CodeUiState(running = true, output = "Running on the execution service…")
            try {
                val r = c.judge.run(ex.language, code, stdin)
                _ui.value = CodeUiState(
                    output = if (r.ok) r.stdout.ifBlank { "(no output)" } + (r.timeSeconds?.let { "\n\n— ${it}s" } ?: "") else r.error,
                    isError = !r.ok
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _ui.value = CodeUiState(output = e.localizedMessage ?: "Could not reach the execution service", isError = true)
            }
        }
    }

    fun submit(ex: CodingExercise, code: String) {
        viewModelScope.launch {
            _ui.value = CodeUiState(running = true, output = "Running ${ex.testCases.size} test case(s)…")
            val results = mutableListOf<TestResult>()
            try {
                ex.testCases.forEachIndexed { i, t ->
                    val r = c.judge.run(ex.language, code, t.input)
                    val ok = r.ok && norm(r.stdout) == norm(t.expectedOutput)
                    results += TestResult(i + 1, ok, t.expectedOutput, r.stdout.trim(), if (r.ok) "" else r.error)
                }
                val passed = results.count { it.passed }
                c.auth.currentUser?.uid?.let { c.learning.saveSubmission(it, ex.id, ex.courseId, code, passed, results.size) }
                _ui.value = CodeUiState(
                    results = results,
                    submitMessage = if (passed == results.size) "All $passed tests passed!" else "$passed of ${results.size} tests passed."
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _ui.value = CodeUiState(output = e.localizedMessage ?: "Could not reach the execution service", isError = true)
            }
        }
    }
}

// ---------------------------------------------------------------- Instructor / Admin

data class AdminUiState(
    val loading: Boolean = true,
    val userCount: Long? = null,
    val enrollmentCount: Long? = null,
    val pendingDrafts: Long? = null,
    val courseEnrollments: Map<String, Long?> = emptyMap(),
    val users: List<UserProfile> = emptyList(),
    val drafts: List<CourseDraft> = emptyList()
)

class AdminViewModel(private val c: AppContainer) : ViewModel() {
    private val _ui = MutableStateFlow(AdminUiState())
    val ui = _ui.asStateFlow()

    fun loadAdmin() = viewModelScope.launch {
        _ui.value = _ui.value.copy(loading = true)
        _ui.value = AdminUiState(
            loading = false,
            userCount = c.cloud.count("users"),
            enrollmentCount = c.cloud.count("enrollments"),
            pendingDrafts = c.cloud.count("courseDrafts", "status", "PENDING"),
            users = c.cloud.listUsers(),
            drafts = c.cloud.drafts()
        )
    }

    fun loadInstructor(uid: String) = viewModelScope.launch {
        _ui.value = _ui.value.copy(loading = true)
        val counts = SampleData.courses.associate { it.id to c.cloud.count("enrollments", "courseId", it.id) }
        _ui.value = AdminUiState(loading = false, courseEnrollments = counts, drafts = c.cloud.drafts(uid))
    }

    fun setRole(uid: String, role: Role, done: (Boolean) -> Unit) = viewModelScope.launch {
        val ok = c.cloud.setRole(uid, role)
        if (ok) _ui.value = _ui.value.copy(users = _ui.value.users.map { if (it.uid == uid) it.copy(role = role) else it })
        done(ok)
    }

    fun setDraftStatus(id: String, status: String, done: (Boolean) -> Unit) = viewModelScope.launch {
        val ok = c.cloud.setDraftStatus(id, status)
        if (ok) _ui.value = _ui.value.copy(drafts = _ui.value.drafts.map { if (it.id == id) it.copy(status = status) else it })
        done(ok)
    }

    fun postAnnouncement(title: String, body: String, done: (Boolean) -> Unit) = viewModelScope.launch {
        done(c.cloud.postAnnouncement(title, body))
    }

    fun submitDraft(ownerUid: String, ownerName: String, title: String, categoryId: String, description: String, done: (Boolean) -> Unit) =
        viewModelScope.launch {
            val ok = c.cloud.submitDraft(ownerUid, ownerName, title, categoryId, description)
            if (ok) _ui.value = _ui.value.copy(drafts = c.cloud.drafts(ownerUid))
            done(ok)
        }
}
