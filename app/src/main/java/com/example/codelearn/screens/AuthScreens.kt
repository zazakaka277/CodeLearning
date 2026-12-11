package com.example.codelearn.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.codelearn.R
import com.example.codelearn.components.*
import com.example.codelearn.navigation.Routes
import com.example.codelearn.theme.BrandGradient
import com.example.codelearn.viewmodel.AuthViewModel
import com.example.codelearn.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun NavHostController.goClearing(route: String) = navigate(route) { popUpTo(graph.id) { inclusive = true } }

@Composable
fun SplashScreen(nav: NavHostController, vm: MainViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    var started by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (started) 1f else 0.6f, tween(700, easing = FastOutSlowInEasing), label = "logo")
    val alpha by animateFloatAsState(if (started) 1f else 0f, tween(700), label = "alpha")
    LaunchedEffect(Unit) { started = true }
    LaunchedEffect(settings.onboardingDone) {
        val done = settings.onboardingDone ?: return@LaunchedEffect
        delay(1300)
        nav.goClearing(
            when {
                !done -> Routes.Onboarding
                vm.uid.value == null -> Routes.Login
                else -> Routes.Home
            }
        )
    }
    Box(Modifier.fillMaxSize().background(BrandGradient), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.scale(scale).alpha(alpha)) {
            Box(Modifier.size(96.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Code, contentDescription = null, tint = Color.White, modifier = Modifier.size(52.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.app_name), color = Color.White, fontSize = 30.sp, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.tagline), color = Color.White.copy(alpha = 0.9f), textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp))
            Spacer(Modifier.height(32.dp))
            CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
fun OnboardingScreen(nav: NavHostController, vm: MainViewModel) {
    val pages = listOf(
        Triple(Icons.Filled.School, R.string.onboard1_title, R.string.onboard1_body),
        Triple(Icons.Filled.Terminal, R.string.onboard2_title, R.string.onboard2_body),
        Triple(Icons.Filled.EmojiEvents, R.string.onboard3_title, R.string.onboard3_body)
    )
    val pager = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    fun finish() {
        vm.setOnboardingDone()
        nav.goClearing(if (vm.uid.value == null) Routes.Login else Routes.Home)
    }
    ScreenScaffold(title = null) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = ::finish) { Text(stringResource(R.string.skip)) }
            }
            HorizontalPager(pager, Modifier.weight(1f)) { i ->
                val (icon, title, body) = pages[i]
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Box(Modifier.size(180.dp).clip(CircleShape).background(BrandGradient), contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(84.dp))
                    }
                    Spacer(Modifier.height(32.dp))
                    Text(stringResource(title), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(body), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.Center) {
                repeat(pages.size) { i ->
                    val active = pager.currentPage == i
                    Box(
                        Modifier.padding(4.dp).height(8.dp).width(if (active) 24.dp else 8.dp).clip(CircleShape)
                            .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    )
                }
            }
            val last = pager.currentPage == pages.lastIndex
            PrimaryButton(
                text = stringResource(if (last) R.string.get_started else R.string.next),
                onClick = { if (last) finish() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }
            )
        }
    }
}

@Composable
private fun AuthHeader(title: String) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(72.dp).clip(CircleShape).background(BrandGradient), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Code, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text(stringResource(R.string.app_name), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ErrorText(message: String?) {
    if (message != null) Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 8.dp))
}

@Composable
fun LoginScreen(nav: NavHostController, vm: AuthViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    DisposableEffect(Unit) { onDispose { vm.clear() } }
    ScreenScaffold(title = null) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(24.dp))
            AuthHeader(stringResource(R.string.login))
            Spacer(Modifier.height(16.dp))
            FormField(email, { email = it }, stringResource(R.string.email), keyboardType = KeyboardType.Email, leadingIcon = Icons.Filled.Email)
            FormField(password, { password = it }, stringResource(R.string.password), isPassword = true, leadingIcon = Icons.Filled.Lock)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { nav.navigate(Routes.Forgot) }) { Text(stringResource(R.string.forgot_password)) }
            }
            ErrorText(ui.error)
            PrimaryButton(stringResource(R.string.login), onClick = { vm.login(email, password) { nav.goClearing(Routes.Home) } }, loading = ui.loading)
            TextButton(onClick = { nav.navigate(Routes.Register) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(R.string.no_account))
            }
        }
    }
}

@Composable
fun RegisterScreen(nav: NavHostController, vm: AuthViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var country by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    DisposableEffect(Unit) { onDispose { vm.clear() } }
    ScreenScaffold(title = null) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AuthHeader(stringResource(R.string.create_account))
            Spacer(Modifier.height(8.dp))
            FormField(name, { name = it }, stringResource(R.string.full_name), leadingIcon = Icons.Filled.Person)
            FormField(email, { email = it }, stringResource(R.string.email), keyboardType = KeyboardType.Email, leadingIcon = Icons.Filled.Email)
            FormField(country, { country = it }, stringResource(R.string.country), leadingIcon = Icons.Filled.Public)
            FormField(password, { password = it }, stringResource(R.string.password), isPassword = true, leadingIcon = Icons.Filled.Lock)
            ErrorText(ui.error)
            PrimaryButton(stringResource(R.string.create_account), onClick = { vm.register(name, email, password, country) { nav.goClearing(Routes.Home) } }, loading = ui.loading)
            TextButton(onClick = { nav.popBackStack() }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(R.string.have_account))
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(nav: NavHostController, vm: AuthViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    DisposableEffect(Unit) { onDispose { vm.clear() } }
    ScreenScaffold(title = stringResource(R.string.forgot_password), onBack = { nav.popBackStack() }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Enter the email you registered with and we will send you a link to reset your password.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            FormField(email, { email = it }, stringResource(R.string.email), keyboardType = KeyboardType.Email, leadingIcon = Icons.Filled.Email)
            ErrorText(ui.error)
            if (ui.message != null) Text(stringResource(R.string.reset_sent), color = MaterialTheme.colorScheme.tertiary, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            PrimaryButton(stringResource(R.string.send_reset), onClick = { vm.reset(email) }, loading = ui.loading)
        }
    }
}
