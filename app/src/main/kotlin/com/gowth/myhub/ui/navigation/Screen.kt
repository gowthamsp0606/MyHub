package com.gowth.myhub.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Sync
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Today : Screen("today", "Today", Icons.Default.CalendarToday)
    data object Tasks : Screen("tasks", "Tasks", Icons.Default.CheckCircle)
    data object Habits : Screen("habits", "Habits", Icons.Default.Repeat)
    data object Gym : Screen("gym", "Gym", Icons.Default.FitnessCenter)
    data object More : Screen("more", "More", Icons.Default.MoreHoriz)

    // Sub-screens under More
    data object Notes : Screen("notes", "Notes", Icons.Default.Description)
    data object Wellbeing : Screen("wellbeing", "Wellbeing", Icons.Default.Spa)
    data object Reports : Screen("reports", "Reports", Icons.AutoMirrored.Filled.TrendingUp)
    data object Backup : Screen("backup", "Backup", Icons.Default.Sync)
    data object Settings : Screen("settings", "Settings", Icons.Default.Settings)

    companion object {
        val bottomNavItems: List<Screen>
            get() = listOf(Today, Tasks, Habits, Gym, More)
    }
}
