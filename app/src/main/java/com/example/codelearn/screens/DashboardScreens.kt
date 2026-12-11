package com.example.codelearn.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.codelearn.R
import com.example.codelearn.components.*
import com.example.codelearn.data.sample.SampleData
import com.example.codelearn.domain.model.CourseDraft
import com.example.codelearn.domain.model.Role
import com.example.codelearn.utils.Fmt
import com.example.codelearn.viewmodel.AdminViewModel
import com.example.codelearn.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
private fun Restricted(nav: NavHostController, title: String) {
    ScreenScaffold(title = title, onBack = { nav.popBackStack() }) { padding ->
        EmptyState(
            Icons.Filled.Lock, "Access restricted",
            "This area is only available to accounts with the required role. Roles are assigned by an administrator.",
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
private fun DraftCard(d: CourseDraft, actions: @Composable (() -> Unit)? = null) {
    SurfaceCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(d.title, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Pill(d.status.lowercase().replaceFirstChar { it.uppercase() })
        }
        Text((SampleData.category(d.categoryId)?.name ?: d.categoryId) + " · " + d.ownerName + " · " + Fmt.date(d.createdAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (d.description.isNotBlank()) { Spacer(Modifier.height(4.dp)); Text(d.description) }
        if (actions != null) { Spacer(Modifier.height(8.dp)); actions() }
    }
}

@Composable
fun InstructorDashboardScreen(nav: NavHostController, main: MainViewModel, vm: AdminViewModel) {
    val profile by main.profile.collectAsStateWithLifecycle()
    val ui by vm.ui.collectAsStateWithLifecycle()
    val snack = LocalSnack.current
    val scope = rememberCoroutineScope()
    val p = profile
    if (p == null || p.role == Role.STUDENT) { Restricted(nav, stringResource(R.string.instructor_dashboard)); return }
    LaunchedEffect(p.uid) { vm.loadInstructor(p.uid) }
    var dialog by remember { mutableStateOf(false) }

    ScreenScaffold(title = stringResource(R.string.instructor_dashboard), onBack = { nav.popBackStack() }) { padding ->
        if (ui.loading) { LoadingView(Modifier.padding(padding)); return@ScreenScaffold }
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("Student enrollments per course, read from Firestore. A dash means the count could not be loaded (offline or Firebase not configured).",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(SampleData.courses, key = { it.id }) { c ->
                SurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CourseThumb(c, Modifier.size(40.dp), iconSize = 22.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.title, fontWeight = FontWeight.SemiBold)
                            Text("${c.lessons.size} lessons · ${c.quizzes.size} quiz · ${c.exercises.size} exercise", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(ui.courseEnrollments[c.id]?.toString() ?: "—", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
            item {
                SectionHeader("My course drafts")
                Button(onClick = { dialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Add, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Create course draft")
                }
            }
            if (ui.drafts.isEmpty()) item { Text("No drafts yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(ui.drafts, key = { it.id }) { DraftCard(it) }
        }
    }

    if (dialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf(SampleData.categories.first().id) }
        AlertDialog(
            onDismissRequest = { dialog = false },
            title = { Text("New course draft") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormField(title, { title = it }, "Course title")
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SampleData.categories.forEach { c -> FilterChip(cat == c.id, { cat = c.id }, label = { Text(c.name) }) }
                    }
                    FormField(desc, { desc = it }, "Description", singleLine = false, minLines = 3)
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank(), onClick = {
                    dialog = false
                    vm.submitDraft(p.uid, p.name, title.trim(), cat, desc.trim()) { ok ->
                        scope.launch { if (ok) snack.ok("Draft sent for admin review") else snack.err("Could not save the draft. Check your connection and Firebase setup.") }
                    }
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton({ dialog = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

@Composable
fun AdminDashboardScreen(nav: NavHostController, main: MainViewModel, vm: AdminViewModel) {
    val profile by main.profile.collectAsStateWithLifecycle()
    val ui by vm.ui.collectAsStateWithLifecycle()
    val snack = LocalSnack.current
    val scope = rememberCoroutineScope()
    val p = profile
    if (p == null || p.role != Role.ADMIN) { Restricted(nav, stringResource(R.string.admin_dashboard)); return }
    LaunchedEffect(p.uid) { vm.loadAdmin() }
    var annTitle by remember { mutableStateOf("") }
    var annBody by remember { mutableStateOf("") }

    ScreenScaffold(
        title = stringResource(R.string.admin_dashboard), onBack = { nav.popBackStack() },
        actions = { IconButton({ vm.loadAdmin() }) { Icon(Icons.Filled.Refresh, contentDescription = "Refresh") } }
    ) { padding ->
        if (ui.loading) { LoadingView(Modifier.padding(padding)); return@ScreenScaffold }
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(Icons.Filled.People, ui.userCount?.toString() ?: "—", "Users", Modifier.weight(1f))
                    StatCard(Icons.Filled.School, ui.enrollmentCount?.toString() ?: "—", "Enrollments", Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(Icons.Filled.Pending, ui.pendingDrafts?.toString() ?: "—", "Pending drafts", Modifier.weight(1f))
                    StatCard(Icons.Filled.MenuBook, "${SampleData.courses.size}", "Catalog courses", Modifier.weight(1f))
                }
            }
            item {
                SectionHeader("Catalog")
                SurfaceCard {
                    Text("Categories: " + SampleData.categories.joinToString { it.name })
                    Spacer(Modifier.height(4.dp))
                    Text("Instructors: " + SampleData.instructors.joinToString { it.name })
                    Spacer(Modifier.height(4.dp))
                    Text("The catalog is bundled with the app (SampleData.kt). Editing it from the dashboard needs a Firestore-backed catalog.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                SectionHeader("Announcement")
                SurfaceCard {
                    FormField(annTitle, { annTitle = it }, "Title")
                    Spacer(Modifier.height(8.dp))
                    FormField(annBody, { annBody = it }, "Message", singleLine = false, minLines = 2)
                    Spacer(Modifier.height(8.dp))
                    PrimaryButton("Publish", enabled = annTitle.isNotBlank() && annBody.isNotBlank(), onClick = {
                        vm.postAnnouncement(annTitle.trim(), annBody.trim()) { ok ->
                            scope.launch { if (ok) { snack.ok("Announcement published"); annTitle = ""; annBody = "" } else snack.err("Could not publish") }
                        }
                    })
                }
            }
            item { SectionHeader("Course drafts") }
            if (ui.drafts.isEmpty()) item { Text("No drafts submitted.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(ui.drafts, key = { it.id }) { d ->
                DraftCard(d) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton({ vm.setDraftStatus(d.id, "APPROVED") { ok -> scope.launch { if (!ok) snack.err("Update failed") } } }) { Text("Approve") }
                        OutlinedButton({ vm.setDraftStatus(d.id, "REJECTED") { ok -> scope.launch { if (!ok) snack.err("Update failed") } } }) { Text("Reject") }
                    }
                }
            }
            item { SectionHeader("Users") }
            items(ui.users, key = { it.uid }) { u ->
                var menu by remember { mutableStateOf(false) }
                SurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(null, u.name, 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(u.name.ifBlank { "(no name)" }, fontWeight = FontWeight.SemiBold)
                            Text(u.email + if (u.country.isNotBlank()) " · ${u.country}" else "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Box {
                            AssistChip(onClick = { menu = true }, label = { Text(u.role.name.lowercase().replaceFirstChar { it.uppercase() }) }, trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) })
                            DropdownMenu(menu, { menu = false }) {
                                Role.values().forEach { r ->
                                    DropdownMenuItem(text = { Text(r.name.lowercase().replaceFirstChar { it.uppercase() }) }, onClick = {
                                        menu = false
                                        vm.setRole(u.uid, r) { ok -> scope.launch { if (ok) snack.ok("Role updated") else snack.err("Could not update role") } }
                                    })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
