package com.example.myhub.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Spa
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Tasks : Screen(
        route = "tasks",
        title = "Tasks",
        icon = Icons.Default.CheckCircle
    )

    data object Notes : Screen(
        route = "notes",
        title = "Notes",
        icon = Icons.Default.Description
    )

    data object Habits : Screen(
        route = "habits",
        title = "Habits",
        icon = Icons.Default.Repeat
    )

    data object Music : Screen(
        route = "music",
        title = "Music",
        icon = Icons.Default.MusicNote
    )

    data object Wellbeing : Screen(
        route = "wellbeing",
        title = "Wellbeing",
        icon = Icons.Default.Spa
    )

    companion object {
        val bottomNavItems = listOf(Tasks, Notes, Habits, Music, Wellbeing)
    }
}
