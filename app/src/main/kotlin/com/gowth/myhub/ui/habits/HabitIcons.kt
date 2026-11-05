package com.gowth.myhub.ui.habits

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class HabitIconOption(
    val id: String,
    val label: String,
    val icon: ImageVector
)

object HabitIcons {
    val options = listOf(
        HabitIconOption("check", "General", Icons.Default.CheckCircle),
        HabitIconOption("water", "Hydration", Icons.Default.WaterDrop),
        HabitIconOption("fitness", "Exercise", Icons.Default.FitnessCenter),
        HabitIconOption("book", "Reading", Icons.AutoMirrored.Filled.MenuBook),
        HabitIconOption("meditate", "Mindfulness", Icons.Default.SelfImprovement),
        HabitIconOption("code", "Coding", Icons.Default.Code),
        HabitIconOption("walk", "Walking", Icons.AutoMirrored.Filled.DirectionsWalk),
        HabitIconOption("sleep", "Rest", Icons.Default.Bedtime),
        HabitIconOption("heart", "Health", Icons.Default.Favorite),
        HabitIconOption("brain", "Focus", Icons.Default.Psychology)
    )

    fun getIcon(id: String): ImageVector {
        return options.find { it.id == id }?.icon ?: Icons.Default.CheckCircle
    }
}

data class HabitColorPalette(
    val id: Int,
    val name: String,
    val accent: Color,
    val containerLight: Color,
    val containerDark: Color
)

object HabitColors {
    val palettes = listOf(
        HabitColorPalette(0, "Emerald", Color(0xFF2E7D32), Color(0xFFE8F5E9), Color(0xFF1B3E20)),
        HabitColorPalette(1, "Teal", Color(0xFF00796B), Color(0xFFE0F2F1), Color(0xFF133E37)),
        HabitColorPalette(2, "Cyan", Color(0xFF0288D1), Color(0xFFE1F5FE), Color(0xFF123B4E)),
        HabitColorPalette(3, "Amber", Color(0xFFE65100), Color(0xFFFFF3E0), Color(0xFF4E2609)),
        HabitColorPalette(4, "Purple", Color(0xFF7B1FA2), Color(0xFFF3E5F5), Color(0xFF381646)),
        HabitColorPalette(5, "Rose", Color(0xFFC2185B), Color(0xFFFCE4EC), Color(0xFF4E1629))
    )

    fun getPalette(index: Int): HabitColorPalette {
        return palettes.getOrElse(index.coerceIn(0, palettes.lastIndex)) { palettes[0] }
    }
}
