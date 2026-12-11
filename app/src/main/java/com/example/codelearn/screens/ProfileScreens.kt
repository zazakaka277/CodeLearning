package com.example.codelearn.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.codelearn.R
import com.example.codelearn.components.*
import com.example.codelearn.data.sample.SampleData
import com.example.codelearn.navigation.Routes
import com.example.codelearn.theme.BrandGradient
import com.example.codelearn.utils.CourseProgress
import com.example.codelearn.utils.Fmt
import com.example.codelearn.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ProgressScreen(nav: NavHostController, vm: MainViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val enrollments by vm.enrollments.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val quizResults by vm.quizResults.collectAsStateWithLifecycle()
    val submissions by vm.submissions.collectAsStateWithLifecycle()
    val certificates by vm.certificates.collectAsStateWithLifecycle()

    val week = CourseProgress.last7Days(CourseProgress.allEvents(progress, quizResults, submissions))
    val streak = CourseProgress.streak(CourseProgress.activityDays(progress, quizResults, submissions))
    val thisWeek = CourseProgress.lessonsThisWeek(progress)
    val mine = enrollments.mapNotNull { e -> SampleData.course(e.courseId)?.let { it to CourseProgress.fraction(it, progress, quizResults, submissions) } }
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    ScreenScaffold(title = stringResource(R.string.nav_progress), tab = true) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(Icons.Filled.LocalFireDepartment, "$streak", "Day streak", Modifier.weight(1f))
                    StatCard(Icons.Filled.CheckCircle, "${progress.size}", stringResource(R.string.lessons), Modifier.weight(1f))
                    StatCard(Icons.Filled.Code, "${submissions.count { it.passed }}", "Solved", Modifier.weight(1f))
                }
            }
            item {
                SurfaceCard {
                    Text("Last 7 days", style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.weekly_goal_lessons, thisWeek, settings.weeklyGoal), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    val max = (week.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
                    Canvas(Modifier.fillMaxWidth().height(120.dp)) {
                        val slot = size.width / week.size
                        val barW = slot * 0.5f
                        week.forEachIndexed { i, (_, n) ->
                            val x = i * slot + (slot - barW) / 2
                            drawRoundRect(trackColor, Offset(x, 0f), Size(barW, size.height), CornerRadius(8f, 8f))
                            val h = size.height * n / max
                            if (n > 0) drawRoundRect(barColor, Offset(x, size.height - h), Size(barW, h), CornerRadius(8f, 8f))
                        }
                    }
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { (d, n) ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()), style = MaterialTheme.typography.labelSmall)
                                Text("$n", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item { SectionHeader(stringResource(R.string.nav_my_courses)) }
            if (mine.isEmpty()) item { EmptyState(Icons.Filled.School, stringResource(R.string.empty_courses), actionText = stringResource(R.string.nav_explore), onAction = { nav.navigate(Routes.Explore) }) }
            items(mine, key = { it.first.id }) { (c, f) -> CourseRow(c, settings.currency, f, { nav.navigate(Routes.course(c.id)) }) }
            item {
                OutlinedButton(onClick = { nav.navigate(Routes.Certificates) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null); Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.certificates) + " (${certificates.size})")
                }
            }
        }
    }
}

@Composable
fun CertificatesScreen(nav: NavHostController, vm: MainViewModel) {
    val certs by vm.certificates.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    ScreenScaffold(title = stringResource(R.string.certificates), onBack = { nav.popBackStack() }) { padding ->
        if (certs.isEmpty()) EmptyState(Icons.Filled.EmojiEvents, stringResource(R.string.empty_certs), actionText = stringResource(R.string.nav_my_courses), onAction = { nav.navigate(Routes.MyCourses) }, modifier = Modifier.padding(padding))
        else LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(certs, key = { it.courseId }) { cert ->
                val course = SampleData.course(cert.courseId)
                Column(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(BrandGradient).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(48.dp))
                    Text("Certificate of Completion", color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    Text("This certifies that", color = Color.White.copy(alpha = 0.85f))
                    Text(profile?.name ?: "Student", color = Color.White, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                    Text("has successfully completed", color = Color.White.copy(alpha = 0.85f))
                    Text(course?.title ?: cert.courseId, color = Color.White, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Text(Fmt.date(cert.issuedAt) + " · " + cert.code, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(12.dp))
                    FilledTonalButton(onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "I completed ${course?.title} on Global CodeLearn! Certificate ${cert.code}")
                        }
                        ctx.startActivity(Intent.createChooser(send, null))
                    }) { Icon(Icons.Filled.Share, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Share") }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(nav: NavHostController, vm: MainViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val enrollments by vm.enrollments.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val certs by vm.certificates.collectAsStateWithLifecycle()
    val p = profile
    ScreenScaffold(title = stringResource(R.string.nav_profile), tab = true) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Avatar(p?.photoUrl, p?.name ?: "", 96.dp)
                Spacer(Modifier.height(12.dp))
                Text(p?.name ?: "", style = MaterialTheme.typography.headlineSmall)
                Text(p?.email ?: "", color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!p?.country.isNullOrBlank()) Text(p?.country ?: "", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Pill(p?.role?.name?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Student")
                if (!p?.bio.isNullOrBlank()) { Spacer(Modifier.height(8.dp)); Text(p?.bio ?: "", textAlign = TextAlign.Center) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Filled.School, "${enrollments.size}", stringResource(R.string.nav_my_courses), Modifier.weight(1f))
                StatCard(Icons.Filled.CheckCircle, "${progress.size}", stringResource(R.string.lessons), Modifier.weight(1f))
                StatCard(Icons.Filled.EmojiEvents, "${certs.size}", stringResource(R.string.certificates), Modifier.weight(1f))
            }
            SettingRow(Icons.Filled.Edit, stringResource(R.string.edit_profile), onClick = { nav.navigate(Routes.EditProfile) })
            SettingRow(Icons.Filled.Favorite, stringResource(R.string.wishlist), onClick = { nav.navigate(Routes.Wishlist) })
            SettingRow(Icons.Filled.EmojiEvents, stringResource(R.string.certificates), onClick = { nav.navigate(Routes.Certificates) })
            SettingRow(Icons.Filled.Notifications, stringResource(R.string.notifications), onClick = { nav.navigate(Routes.Notifications) })
            SettingRow(Icons.Filled.Settings, stringResource(R.string.settings), onClick = { nav.navigate(Routes.Settings) })
            SettingRow(Icons.Filled.Info, stringResource(R.string.help_support), onClick = { nav.navigate(Routes.Help) })
            if (p?.role == com.example.codelearn.domain.model.Role.INSTRUCTOR || p?.role == com.example.codelearn.domain.model.Role.ADMIN)
                SettingRow(Icons.Filled.Dashboard, stringResource(R.string.instructor_dashboard), onClick = { nav.navigate(Routes.Instructor) })
            if (p?.role == com.example.codelearn.domain.model.Role.ADMIN)
                SettingRow(Icons.Filled.AdminPanelSettings, stringResource(R.string.admin_dashboard), onClick = { nav.navigate(Routes.Admin) })
            SettingRow(Icons.AutoMirrored.Filled.Logout, stringResource(R.string.sign_out), onClick = { vm.signOut(); nav.goClearing(Routes.Login) })
        }
    }
}

@Composable
fun EditProfileScreen(nav: NavHostController, vm: MainViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val snack = LocalSnack.current
    val scope = rememberCoroutineScope()
    var name by rememberSaveable(profile?.uid) { mutableStateOf(profile?.name ?: "") }
    var country by rememberSaveable(profile?.uid) { mutableStateOf(profile?.country ?: "") }
    var bio by rememberSaveable(profile?.uid) { mutableStateOf(profile?.bio ?: "") }
    var photo by remember { mutableStateOf<Uri?>(null) }
    var saving by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { photo = it }

    ScreenScaffold(title = stringResource(R.string.edit_profile), onBack = { nav.popBackStack() }) { padding ->
        Column(Modifier.padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                    Avatar(photo?.toString() ?: profile?.photoUrl, name, 96.dp)
                }
                TextButton({ picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Text("Change photo") }
            }
            FormField(name, { name = it }, stringResource(R.string.full_name), leadingIcon = Icons.Filled.Person)
            FormField(country, { country = it }, stringResource(R.string.country), leadingIcon = Icons.Filled.Public)
            FormField(bio, { bio = it }, "Bio", singleLine = false, minLines = 3)
            PrimaryButton(stringResource(R.string.save), loading = saving, enabled = name.isNotBlank(), onClick = {
                saving = true
                vm.updateProfile(name, country, bio, photo) { r ->
                    saving = false
                    scope.launch {
                        if (r.isSuccess) { snack.ok("Profile updated"); nav.popBackStack() }
                        else snack.err(r.exceptionOrNull()?.localizedMessage ?: "Could not save profile")
                    }
                }
            })
        }
    }
}

@Composable
fun NotificationsScreen(nav: NavHostController, vm: MainViewModel) {
    val local by vm.notifications.collectAsStateWithLifecycle()
    val announcements by vm.announcements.collectAsStateWithLifecycle()
    data class NotifRow(val title: String, val body: String, val time: Long, val unread: Boolean, val announcement: Boolean)
    val rows = (local.map { NotifRow(it.title, it.body, it.createdAt, !it.read, false) } +
        announcements.map { NotifRow(it.title, it.body, it.createdAt, false, true) }).sortedByDescending { it.time }
    ScreenScaffold(
        title = stringResource(R.string.notifications), onBack = { nav.popBackStack() },
        actions = { if (local.any { !it.read }) TextButton({ vm.markNotificationsRead() }) { Text(stringResource(R.string.mark_all_read)) } }
    ) { padding ->
        if (rows.isEmpty()) EmptyState(Icons.Filled.NotificationsNone, stringResource(R.string.empty_notifs), modifier = Modifier.padding(padding))
        else LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(rows) { r ->
                SurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (r.announcement) Icons.Filled.Campaign else Icons.Filled.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(r.title, fontWeight = if (r.unread) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f))
                        if (r.unread) Box(Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(r.body, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Fmt.dateTime(r.time), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(nav: NavHostController, vm: MainViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    var currencyDialog by remember { mutableStateOf(false) }
    val themes = listOf(R.string.theme_system, R.string.theme_light, R.string.theme_dark)
    ScreenScaffold(title = stringResource(R.string.settings), onBack = { nav.popBackStack() }) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.dark_mode), style = MaterialTheme.typography.titleMedium)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                themes.forEachIndexed { i, label ->
                    SegmentedButton(selected = s.themeMode == i, onClick = { vm.setTheme(i) }, shape = SegmentedButtonDefaults.itemShape(i, themes.size)) { Text(stringResource(label)) }
                }
            }
            SettingRow(Icons.Filled.Language, stringResource(R.string.language), if (s.language == "km") "ភាសាខ្មែរ" else "English", onClick = { nav.navigate(Routes.Language) })
            SettingRow(Icons.Filled.Payments, stringResource(R.string.currency), s.currency, onClick = { currencyDialog = true })
            SettingRow(Icons.Filled.Schedule, stringResource(R.string.time_zone), ZoneId.systemDefault().id, onClick = {})
            SurfaceCard {
                Text(stringResource(R.string.weekly_goal), style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton({ vm.setWeeklyGoal(s.weeklyGoal - 1) }) { Icon(Icons.Filled.Remove, contentDescription = "Decrease goal") }
                    Text("${s.weeklyGoal} " + stringResource(R.string.lessons).lowercase(), Modifier.weight(1f), textAlign = TextAlign.Center)
                    IconButton({ vm.setWeeklyGoal(s.weeklyGoal + 1) }) { Icon(Icons.Filled.Add, contentDescription = "Increase goal") }
                }
            }
            Text("Prices are shown using fixed approximate exchange rates. Dates use your device time zone.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Global CodeLearn 1.0.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (currencyDialog) {
        AlertDialog(
            onDismissRequest = { currencyDialog = false },
            confirmButton = { TextButton({ currencyDialog = false }) { Text(stringResource(R.string.cancel)) } },
            title = { Text(stringResource(R.string.currency)) },
            text = {
                Column(Modifier.selectableGroup()) {
                    Fmt.currencies.forEach { code ->
                        Row(
                            Modifier.fillMaxWidth().selectable(selected = s.currency == code, role = Role.RadioButton, onClick = { vm.setCurrency(code); currencyDialog = false }).padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) { RadioButton(selected = s.currency == code, onClick = null); Spacer(Modifier.width(12.dp)); Text(code + " · " + Fmt.price(10.0, code)) }
                    }
                }
            }
        )
    }
}

@Composable
fun LanguageScreen(nav: NavHostController, vm: MainViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val options = listOf("en" to "English", "km" to "ភាសាខ្មែរ (Khmer)")
    ScreenScaffold(title = stringResource(R.string.language), onBack = { nav.popBackStack() }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).selectableGroup()) {
            options.forEach { (tag, label) ->
                Row(
                    Modifier.fillMaxWidth().selectable(selected = s.language == tag, role = Role.RadioButton, onClick = { vm.setLanguage(tag) }).padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) { RadioButton(selected = s.language == tag, onClick = null); Spacer(Modifier.width(12.dp)); Text(label, style = MaterialTheme.typography.bodyLarge) }
            }
            Spacer(Modifier.height(12.dp))
            Text("Interface text is translated. Course content is currently English.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun HelpScreen(nav: NavHostController) {
    val ctx = LocalContext.current
    val faqs = listOf(
        "How do I enroll in a course?" to "Open a course and tap Enroll now. Your progress syncs to your account.",
        "How do I earn a certificate?" to "Complete every lesson, pass each quiz (60% or more) and solve each coding exercise.",
        "Why does Run code need internet?" to "Code is executed securely on a remote service, not on your phone.",
        "How do I change the language?" to "Go to Profile > Settings > Language and choose English or Khmer.",
        "I forgot my password" to "On the login screen tap Forgot password and follow the email link."
    )
    ScreenScaffold(title = stringResource(R.string.help_support), onBack = { nav.popBackStack() }) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(faqs) { (q, a) ->
                var open by remember { mutableStateOf(false) }
                SurfaceCard(Modifier.clickable { open = !open }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(q, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                    }
                    if (open) { Spacer(Modifier.height(8.dp)); Text(a, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
            item {
                PrimaryButton("Contact support", onClick = {
                    // Replace with your real support address.
                    ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@example.com")).putExtra(Intent.EXTRA_SUBJECT, "Global CodeLearn support"))
                })
            }
        }
    }
}
