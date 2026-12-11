package com.example.codelearn.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.codelearn.R
import com.example.codelearn.components.*
import com.example.codelearn.data.sample.SampleData
import com.example.codelearn.domain.model.Level
import com.example.codelearn.navigation.Routes
import com.example.codelearn.theme.BrandGradient
import com.example.codelearn.utils.CourseProgress
import com.example.codelearn.utils.Fmt
import com.example.codelearn.utils.iconFor
import com.example.codelearn.viewmodel.MainViewModel

@Composable
fun HomeScreen(nav: NavHostController, vm: MainViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val enrollments by vm.enrollments.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val quizResults by vm.quizResults.collectAsStateWithLifecycle()
    val submissions by vm.submissions.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val certificates by vm.certificates.collectAsStateWithLifecycle()

    val courses = SampleData.courses
    val enrolledIds = enrollments.map { it.courseId }.toSet()
    fun frac(id: String) = SampleData.course(id)?.let { CourseProgress.fraction(it, progress, quizResults, submissions) } ?: 0f
    val continueList = courses.filter { it.id in enrolledIds && frac(it.id) < 1f }
    val streak = CourseProgress.streak(CourseProgress.activityDays(progress, quizResults, submissions))
    val week = CourseProgress.lessonsThisWeek(progress)
    val enrolledCats = courses.filter { it.id in enrolledIds }.map { it.categoryId }.toSet()
    val recommended = courses.filter { it.id !in enrolledIds }
        .sortedWith(compareByDescending<com.example.codelearn.domain.model.Course> { it.categoryId in enrolledCats }.thenByDescending { it.rating })
        .take(6)
    val popular = courses.sortedByDescending { it.studentCount }.take(6)
    val unread = notifications.count { !it.read }
    val name = profile?.name?.substringBefore(' ').orEmpty().ifBlank { "Student" }

    ScreenScaffold(title = null, tab = true) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.clickable { nav.navigate(Routes.Profile) }) { Avatar(profile?.photoUrl, profile?.name ?: name, 52.dp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.welcome_back, name), style = MaterialTheme.typography.titleLarge)
                        Text(stringResource(R.string.tagline), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { nav.navigate(Routes.Notifications) }) {
                        BadgedBox(badge = { if (unread > 0) Badge { Text("$unread") } }) {
                            Icon(Icons.Filled.Notifications, contentDescription = stringResource(R.string.notifications))
                        }
                    }
                }
            }
            item { SearchBarButton { nav.navigate(Routes.Search) } }
            item {
                Box(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(BrandGradient).padding(20.dp)) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.streak_days, streak), color = Color.White, style = MaterialTheme.typography.titleLarge)
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(stringResource(R.string.weekly_goal), color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (week.toFloat() / settings.weeklyGoal).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = Color.White, trackColor = Color.White.copy(alpha = 0.3f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.weekly_goal_lessons, week, settings.weeklyGoal), color = Color.White, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                Text(stringResource(R.string.learning_stats), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(Icons.Filled.School, "${enrolledIds.size}", stringResource(R.string.nav_my_courses), Modifier.weight(1f))
                    StatCard(Icons.Filled.CheckCircle, "${progress.size}", stringResource(R.string.lessons), Modifier.weight(1f))
                    StatCard(Icons.Filled.EmojiEvents, "${certificates.size}", stringResource(R.string.certificates), Modifier.weight(1f))
                }
            }
            if (continueList.isNotEmpty()) item {
                SectionHeader(stringResource(R.string.continue_learning))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
                    items(continueList, key = { it.id }) { c -> CourseTile(c, settings.currency, frac(c.id)) { nav.navigate(Routes.course(c.id)) } }
                }
            }
            item {
                SectionHeader(stringResource(R.string.categories), stringResource(R.string.see_all)) { nav.navigate(Routes.Categories) }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SampleData.categories, key = { it.id }) { cat ->
                        AssistChip(
                            onClick = { nav.navigate(Routes.category(cat.id)) },
                            label = { Text(cat.name) },
                            leadingIcon = { Icon(iconFor(cat.iconKey), contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                }
            }
            item {
                OutlinedButton(onClick = { nav.navigate(Routes.Practice) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Terminal, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.practice))
                }
            }
            item {
                SectionHeader(stringResource(R.string.recommended))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
                    items(recommended, key = { it.id }) { c -> CourseTile(c, settings.currency, null) { nav.navigate(Routes.course(c.id)) } }
                }
            }
            item {
                SectionHeader(stringResource(R.string.popular))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
                    items(popular, key = { it.id }) { c -> CourseTile(c, settings.currency, null) { nav.navigate(Routes.course(c.id)) } }
                }
            }
            item {
                SectionHeader(stringResource(R.string.recent_activity))
                val recent = CourseProgress.recent(progress, quizResults, submissions)
                if (recent.isEmpty()) {
                    Text("Your lessons, quizzes and exercises will show up here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    SurfaceCard {
                        recent.forEach { a ->
                            Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    when (a.kind) { "quiz" -> Icons.Filled.Quiz; "code" -> Icons.Filled.Code; else -> Icons.Filled.CheckCircle },
                                    contentDescription = null, tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(a.title, style = MaterialTheme.typography.bodyMedium)
                                    Text(Fmt.dateTime(a.time), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBarButton(onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(stringResource(R.string.search_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ExploreScreen(nav: NavHostController, vm: MainViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val list = SampleData.courses.filter { selected == null || it.categoryId == selected }
    ScreenScaffold(title = stringResource(R.string.nav_explore), tab = true) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { SearchBarButton { nav.navigate(Routes.Search) } }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(selected == null, { selected = null }, label = { Text("All") }) }
                    items(SampleData.categories, key = { it.id }) { c ->
                        FilterChip(selected == c.id, { selected = c.id }, label = { Text(c.name) })
                    }
                }
            }
            items(list, key = { it.id }) { c -> CourseRow(c, settings.currency, null, { nav.navigate(Routes.course(c.id)) }) }
        }
    }
}

@Composable
fun CategoriesScreen(nav: NavHostController) {
    ScreenScaffold(title = stringResource(R.string.categories), onBack = { nav.popBackStack() }) { padding ->
        LazyVerticalGrid(
            GridCells.Adaptive(150.dp), Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(SampleData.categories, key = { it.id }) { cat ->
                val count = SampleData.courses.count { it.categoryId == cat.id }
                Card(onClick = { nav.navigate(Routes.category(cat.id)) }, shape = MaterialTheme.shapes.medium) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Box(Modifier.size(48.dp).clip(CircleShape).background(BrandGradient), contentAlignment = Alignment.Center) {
                            Icon(iconFor(cat.iconKey), contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(cat.name, style = MaterialTheme.typography.titleMedium)
                        Text("$count courses", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryCoursesScreen(nav: NavHostController, vm: MainViewModel, categoryId: String) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val cat = SampleData.category(categoryId)
    val list = SampleData.courses.filter { it.categoryId == categoryId }
    ScreenScaffold(title = cat?.name ?: stringResource(R.string.categories), onBack = { nav.popBackStack() }) { padding ->
        if (list.isEmpty()) EmptyState(Icons.Filled.SearchOff, stringResource(R.string.no_results), modifier = Modifier.padding(padding))
        else LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(list, key = { it.id }) { c -> CourseRow(c, settings.currency, null, { nav.navigate(Routes.course(c.id)) }) }
        }
    }
}

@Composable
fun SearchScreen(nav: NavHostController, vm: MainViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var level by rememberSaveable { mutableStateOf<Level?>(null) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val results = SampleData.courses.filter {
        (level == null || it.level == level) &&
            (query.isBlank() || it.title.contains(query, true) || it.description.contains(query, true) ||
                (SampleData.category(it.categoryId)?.name?.contains(query, true) == true))
    }
    ScreenScaffold(title = stringResource(R.string.nav_explore), onBack = { nav.popBackStack() }) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                query, { query = it }, Modifier.fillMaxWidth().focusRequester(focus), singleLine = true,
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = { if (query.isNotEmpty()) IconButton({ query = "" }) { Icon(Icons.Filled.Close, contentDescription = "Clear") } },
                shape = RoundedCornerShape(50)
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Level.values().forEach { l ->
                    FilterChip(level == l, { level = if (level == l) null else l }, label = { Text(levelLabel(l)) })
                }
            }
            Spacer(Modifier.height(8.dp))
            if (results.isEmpty()) EmptyState(Icons.Filled.SearchOff, stringResource(R.string.no_results))
            else LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(results, key = { it.id }) { c -> CourseRow(c, settings.currency, null, { nav.navigate(Routes.course(c.id)) }) }
            }
        }
    }
}

@Composable
fun WishlistScreen(nav: NavHostController, vm: MainViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val wishlist by vm.wishlist.collectAsStateWithLifecycle()
    val list = wishlist.mapNotNull { SampleData.course(it.courseId) }
    ScreenScaffold(title = stringResource(R.string.wishlist), onBack = { nav.popBackStack() }) { padding ->
        if (list.isEmpty()) EmptyState(Icons.Filled.FavoriteBorder, stringResource(R.string.empty_wishlist), actionText = stringResource(R.string.nav_explore), onAction = { nav.navigate(Routes.Explore) }, modifier = Modifier.padding(padding))
        else LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(list, key = { it.id }) { c ->
                CourseRow(c, settings.currency, null, { nav.navigate(Routes.course(c.id)) }, trailing = {
                    IconButton({ vm.toggleWishlist(c.id) }) { Icon(Icons.Filled.Favorite, contentDescription = "Remove from saved", tint = MaterialTheme.colorScheme.error) }
                })
            }
        }
    }
}

@Composable
fun MyCoursesScreen(nav: NavHostController, vm: MainViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val enrollments by vm.enrollments.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val quizResults by vm.quizResults.collectAsStateWithLifecycle()
    val submissions by vm.submissions.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val mine = enrollments.sortedByDescending { it.enrolledAt }.mapNotNull { e ->
        SampleData.course(e.courseId)?.let { it to CourseProgress.fraction(it, progress, quizResults, submissions) }
    }
    val shown = when (tab) { 1 -> mine.filter { it.second < 1f }; 2 -> mine.filter { it.second >= 1f }; else -> mine }
    ScreenScaffold(title = stringResource(R.string.nav_my_courses), tab = true) { padding ->
        Column(Modifier.padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                listOf("All", "In progress", "Completed").forEachIndexed { i, t ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) })
                }
            }
            if (shown.isEmpty()) EmptyState(Icons.Filled.School, stringResource(R.string.empty_courses), actionText = stringResource(R.string.nav_explore), onAction = { nav.navigate(Routes.Explore) })
            else LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(shown, key = { it.first.id }) { (c, f) -> CourseRow(c, settings.currency, f, { nav.navigate(Routes.course(c.id)) }) }
            }
        }
    }
}
