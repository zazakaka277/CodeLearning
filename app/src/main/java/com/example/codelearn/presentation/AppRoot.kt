package com.example.codelearn.presentation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.codelearn.R
import com.example.codelearn.components.LocalSnack
import com.example.codelearn.navigation.AppNavHost
import com.example.codelearn.navigation.Routes
import com.example.codelearn.theme.SuccessDark
import com.example.codelearn.viewmodel.AuthViewModel
import com.example.codelearn.viewmodel.MainViewModel

val LocalVmFactory = staticCompositionLocalOf<ViewModelProvider.Factory> { error("VM factory not provided") }

private data class Tab(val route: String, val label: Int, val icon: ImageVector)

@Composable
fun AppRoot(authVm: AuthViewModel, mainVm: MainViewModel) {
    val nav = rememberNavController()
    val snack = remember { SnackbarHostState() }
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tabs = listOf(
        Tab(Routes.Home, R.string.nav_home, Icons.Filled.Home),
        Tab(Routes.Explore, R.string.nav_explore, Icons.Filled.Explore),
        Tab(Routes.MyCourses, R.string.nav_my_courses, Icons.Filled.School),
        Tab(Routes.Progress, R.string.nav_progress, Icons.Filled.BarChart),
        Tab(Routes.Profile, R.string.nav_profile, Icons.Filled.Person)
    )

    CompositionLocalProvider(LocalSnack provides snack) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(snack) { data ->
                    val msg = data.visuals.message
                    val ok = msg.startsWith("OK:")
                    Snackbar(
                        containerColor = if (ok) SuccessDark else MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    ) { Text(msg.removePrefix("OK:").removePrefix("ERR:")) }
                }
            },
            bottomBar = {
                if (route in Routes.tabs) {
                    NavigationBar {
                        tabs.forEach { t ->
                            val label = stringResource(t.label)
                            NavigationBarItem(
                                selected = route == t.route,
                                onClick = {
                                    nav.navigate(t.route) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(t.icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { padding: PaddingValues ->
            AppNavHost(nav, authVm, mainVm, Modifier.padding(padding))
        }
    }
}
