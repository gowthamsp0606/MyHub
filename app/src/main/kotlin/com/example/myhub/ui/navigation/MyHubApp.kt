package com.example.myhub.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myhub.data.preferences.ThemePreferences
import com.example.myhub.ui.placeholder.PlaceholderScreen
import com.example.myhub.ui.tasks.TasksScreen
import com.example.myhub.ui.tasks.TasksViewModel
import com.example.myhub.ui.theme.MyHubTheme
import com.example.myhub.ui.theme.ThemeSelectionDialog

@Composable
fun MyHubApp() {
    val context = LocalContext.current
    val themePreferences = remember { ThemePreferences.getInstance(context) }
    val themeMode by themePreferences.themeMode.collectAsStateWithLifecycle()
    val isDynamicColor by themePreferences.dynamicColor.collectAsStateWithLifecycle()

    var showThemeDialog by remember { mutableStateOf(false) }

    MyHubTheme(
        themeMode = themeMode,
        dynamicColor = isDynamicColor
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Tasks.route

            val tasksViewModel: TasksViewModel = viewModel(
                factory = TasksViewModel.provideFactory(context)
            )

            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        Screen.bottomNavItems.forEach { screen ->
                            val selected = currentRoute == screen.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute != screen.route) {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = screen.icon,
                                        contentDescription = screen.title
                                    )
                                },
                                label = { Text(text = screen.title) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Screen.Tasks.route,
                    modifier = Modifier.padding(innerPadding),
                    enterTransition = { EnterTransition.None },
                    exitTransition = { ExitTransition.None }
                ) {
                    composable(Screen.Tasks.route) {
                        TasksScreen(
                            viewModel = tasksViewModel,
                            onOpenThemeDialog = { showThemeDialog = true }
                        )
                    }

                    composable(Screen.Notes.route) {
                        PlaceholderScreen(
                            title = Screen.Notes.title,
                            icon = Screen.Notes.icon,
                            description = "Quickly capture ideas, checklists, and rich markdown notes stored securely on your device.",
                            onOpenThemeDialog = { showThemeDialog = true }
                        )
                    }

                    composable(Screen.Habits.route) {
                        PlaceholderScreen(
                            title = Screen.Habits.title,
                            icon = Screen.Habits.icon,
                            description = "Form strong positive habits and track daily completion streaks offline.",
                            onOpenThemeDialog = { showThemeDialog = true }
                        )
                    }

                    composable(Screen.Music.route) {
                        PlaceholderScreen(
                            title = Screen.Music.title,
                            icon = Screen.Music.icon,
                            description = "Play local audio files, manage offline playlists, and unwind with focus sounds.",
                            onOpenThemeDialog = { showThemeDialog = true }
                        )
                    }

                    composable(Screen.Wellbeing.route) {
                        PlaceholderScreen(
                            title = Screen.Wellbeing.title,
                            icon = Screen.Wellbeing.icon,
                            description = "Guided breathing exercises, daily mindfulness check-ins, and gratitude reflections.",
                            onOpenThemeDialog = { showThemeDialog = true }
                        )
                    }
                }
            }

            if (showThemeDialog) {
                ThemeSelectionDialog(
                    currentThemeMode = themeMode,
                    isDynamicColor = isDynamicColor,
                    onThemeModeSelected = { themePreferences.setThemeMode(it) },
                    onDynamicColorChanged = { themePreferences.setDynamicColor(it) },
                    onDismiss = { showThemeDialog = false }
                )
            }
        }
    }
}
