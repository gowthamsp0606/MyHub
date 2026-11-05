package com.gowth.myhub.ui.navigation

import android.os.Build
import android.os.SystemClock
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.gowth.myhub.MyHubApplication
import com.gowth.myhub.data.preferences.ThemeMode
import com.gowth.myhub.ui.gym.GymScreen
import com.gowth.myhub.ui.gym.GymViewModel
import com.gowth.myhub.ui.habits.HabitsScreen
import com.gowth.myhub.ui.habits.HabitsViewModel
import com.gowth.myhub.ui.more.MoreScreen
import com.gowth.myhub.ui.music.MiniPlayer
import com.gowth.myhub.ui.music.NowPlayingDialog
import com.gowth.myhub.ui.music.NowPlayingState
import com.gowth.myhub.ui.notes.NotesScreen
import com.gowth.myhub.ui.notes.NotesViewModel
import com.gowth.myhub.ui.placeholder.PlaceholderScreen
import com.gowth.myhub.ui.settings.SettingsScreen
import com.gowth.myhub.ui.tasks.TasksScreen
import com.gowth.myhub.ui.tasks.TasksViewModel
import com.gowth.myhub.ui.today.TodayScreen
import com.gowth.myhub.ui.today.TodayViewModel
import com.gowth.myhub.ui.theme.MyHubTheme
import com.gowth.myhub.ui.theme.hubColors
import kotlinx.coroutines.launch

@Composable
fun MyHubApp(
    initialActionRoute: String? = null
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyHubApplication).container
    val userPreferencesRepository = appContainer.userPreferencesRepository
    val coroutineScope = rememberCoroutineScope()

    val themeMode by userPreferencesRepository.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    val isAmoledBlack by userPreferencesRepository.isAmoledBlack.collectAsStateWithLifecycle(initialValue = false)
    val isDynamicColor by userPreferencesRepository.isDynamicColor.collectAsStateWithLifecycle(initialValue = false)

    val systemInDark = isSystemInDarkTheme()
    val isCurrentDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemInDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val onToggleTheme: () -> Unit = {
        coroutineScope.launch {
            val newMode = if (isCurrentDark) ThemeMode.LIGHT else ThemeMode.DARK
            userPreferencesRepository.setThemeMode(newMode)
        }
    }

    var nowPlayingState by remember {
        mutableStateOf(NowPlayingState())
    }
    var showNowPlayingDialog by remember { mutableStateOf(false) }

    MyHubTheme(
        themeMode = themeMode,
        isAmoledBlack = isAmoledBlack,
        dynamicColor = isDynamicColor
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Today.route

            val isBottomNavVisible = Screen.bottomNavItems.any { it.route == currentRoute }

            var lastNavClickTime by remember { mutableStateOf(0L) }
            var lastSwitchDurationMs by remember { mutableStateOf(0L) }

            LaunchedEffect(currentRoute) {
                if (lastNavClickTime > 0L) {
                    val duration = SystemClock.uptimeMillis() - lastNavClickTime
                    lastSwitchDurationMs = duration
                    android.util.Log.i("MyHubPerf", "Tab switch to '$currentRoute' rendered in ${duration}ms")
                }
            }

            val tasksViewModel: TasksViewModel = viewModel(
                factory = TasksViewModel.provideFactory(appContainer.taskRepository, context)
            )
            val todayViewModel: TodayViewModel = viewModel(
                factory = TodayViewModel.provideFactory(
                    appContainer.taskRepository,
                    appContainer.noteRepository,
                    appContainer.habitRepository
                )
            )
            val notesViewModel: NotesViewModel = viewModel(
                factory = NotesViewModel.provideFactory(appContainer.noteRepository, appContainer.taskRepository)
            )
            val habitsViewModel: HabitsViewModel = viewModel(
                factory = HabitsViewModel.provideFactory(appContainer.habitRepository)
            )
            val gymViewModel: GymViewModel = viewModel(
                factory = GymViewModel.provideFactory(appContainer.gymRepository, context)
            )

            LaunchedEffect(initialActionRoute) {
                when (initialActionRoute) {
                    "new_note" -> navController.navigate(Screen.Notes.route)
                    "new_task" -> navController.navigate(Screen.Tasks.route)
                }
            }

            Scaffold(
                bottomBar = {
                    if (isBottomNavVisible) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Floating mini-player directly above bottom nav
                            MiniPlayer(
                                state = nowPlayingState,
                                onTogglePlay = {
                                    nowPlayingState = nowPlayingState.copy(isPlaying = !nowPlayingState.isPlaying)
                                },
                                onSkipNext = {
                                    val nextTitle = if (nowPlayingState.title == "Emerald Forest Focus") {
                                        "Deep Binaural Beats"
                                    } else {
                                        "Emerald Forest Focus"
                                    }
                                    nowPlayingState = nowPlayingState.copy(
                                        title = nextTitle,
                                        progress = 0f
                                    )
                                },
                                onOpenNowPlaying = {
                                    showNowPlayingDialog = true
                                }
                            )

                            // Translucent bottom navigation bar with pill indicator
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface.copy(
                                    alpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.92f else 0.98f
                                ),
                                tonalElevation = 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(BorderStroke(1.dp, MaterialTheme.hubColors.cardBorder))
                            ) {
                                Screen.bottomNavItems.forEach { screen ->
                                    val selected = currentRoute == screen.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (currentRoute != screen.route) {
                                                lastNavClickTime = SystemClock.uptimeMillis()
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
                                        label = {
                                            Text(
                                                text = screen.title,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Screen.Today.route,
                    modifier = Modifier.padding(innerPadding),
                    enterTransition = {
                        fadeIn(animationSpec = tween(180, easing = LinearOutSlowInEasing)) +
                            slideInHorizontally(
                                initialOffsetX = { it / 10 },
                                animationSpec = tween(180, easing = LinearOutSlowInEasing)
                            )
                    },
                    exitTransition = {
                        fadeOut(animationSpec = tween(150, easing = FastOutLinearInEasing)) +
                            slideOutHorizontally(
                                targetOffsetX = { -it / 10 },
                                animationSpec = tween(150, easing = FastOutLinearInEasing)
                            )
                    },
                    popEnterTransition = {
                        fadeIn(animationSpec = tween(180, easing = LinearOutSlowInEasing)) +
                            slideInHorizontally(
                                initialOffsetX = { -it / 10 },
                                animationSpec = tween(180, easing = LinearOutSlowInEasing)
                            )
                    },
                    popExitTransition = {
                        fadeOut(animationSpec = tween(150, easing = FastOutLinearInEasing)) +
                            slideOutHorizontally(
                                targetOffsetX = { it / 10 },
                                animationSpec = tween(150, easing = FastOutLinearInEasing)
                            )
                    }
                ) {
                    composable(Screen.Today.route) {
                        TodayScreen(
                            viewModel = todayViewModel,
                            isDarkTheme = isCurrentDark,
                            onToggleTheme = onToggleTheme,
                            onNavigateToTasks = { navController.navigate(Screen.Tasks.route) },
                            onNavigateToNotes = { navController.navigate(Screen.Notes.route) },
                            onNavigateToHabits = { navController.navigate(Screen.Habits.route) },
                            onNavigateToGym = { navController.navigate(Screen.Gym.route) }
                        )
                    }

                    composable(Screen.Tasks.route) {
                        TasksScreen(
                            viewModel = tasksViewModel,
                            isDarkTheme = isCurrentDark,
                            onToggleTheme = onToggleTheme
                        )
                    }

                    composable(Screen.Habits.route) {
                        HabitsScreen(
                            viewModel = habitsViewModel,
                            isDarkTheme = isCurrentDark,
                            onToggleTheme = onToggleTheme
                        )
                    }

                    composable(Screen.Gym.route) {
                        GymScreen(
                            viewModel = gymViewModel,
                            isDarkTheme = isCurrentDark,
                            onToggleTheme = onToggleTheme
                        )
                    }

                    composable(Screen.More.route) {
                        MoreScreen(
                            isDarkTheme = isCurrentDark,
                            onToggleTheme = onToggleTheme,
                            onNavigateToNotes = { navController.navigate(Screen.Notes.route) },
                            onNavigateToWellbeing = { navController.navigate(Screen.Wellbeing.route) },
                            onNavigateToReports = { navController.navigate(Screen.Reports.route) },
                            onNavigateToBackup = { navController.navigate(Screen.Backup.route) },
                            onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                        )
                    }

                    composable(Screen.Notes.route) {
                        NotesScreen(
                            viewModel = notesViewModel,
                            isDarkTheme = isCurrentDark,
                            onToggleTheme = onToggleTheme,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable(Screen.Wellbeing.route) {
                        PlaceholderScreen(
                            title = "Wellbeing & Mindfulness",
                            icon = Icons.Default.Spa,
                            description = "Guided breathing exercises, daily mindfulness check-ins, and gratitude reflections.",
                            isDarkTheme = isCurrentDark,
                            onToggleTheme = onToggleTheme,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable(Screen.Reports.route) {
                        PlaceholderScreen(
                            title = "Analytics & Reports",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            description = "Comprehensive reports, charts, and correlations across tasks, habits, and workouts.",
                            isDarkTheme = isCurrentDark,
                            onToggleTheme = onToggleTheme,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable(Screen.Backup.route) {
                        PlaceholderScreen(
                            title = "Backup & Restore",
                            icon = Icons.Default.Sync,
                            description = "Encrypted local vault export and backup. Stage 8.",
                            isDarkTheme = isCurrentDark,
                            onToggleTheme = onToggleTheme,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            userPreferencesRepository = userPreferencesRepository,
                            currentThemeMode = themeMode,
                            isAmoledBlack = isAmoledBlack,
                            isDynamicColor = isDynamicColor,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }

            if (showNowPlayingDialog) {
                NowPlayingDialog(
                    state = nowPlayingState,
                    onTogglePlay = {
                        nowPlayingState = nowPlayingState.copy(isPlaying = !nowPlayingState.isPlaying)
                    },
                    onSkipNext = {
                        val nextTitle = if (nowPlayingState.title == "Emerald Forest Focus") {
                            "Deep Binaural Beats"
                        } else {
                            "Emerald Forest Focus"
                        }
                        nowPlayingState = nowPlayingState.copy(
                            title = nextTitle,
                            progress = 0f
                        )
                    },
                    onSkipPrevious = {
                        nowPlayingState = nowPlayingState.copy(progress = 0f)
                    },
                    onDismiss = { showNowPlayingDialog = false }
                )
            }
        }
    }
}
