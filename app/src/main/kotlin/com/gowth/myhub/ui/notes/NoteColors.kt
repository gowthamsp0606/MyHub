package com.gowth.myhub.ui.notes

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object NoteColors {
    val tagLabels = listOf("All", "Mint", "Sage", "Teal", "Amber", "Rose", "Lavender")

    @Composable
    fun getBackgroundColor(tag: Int, isDarkTheme: Boolean): Color {
        return when (tag) {
            1 -> if (isDarkTheme) Color(0xFF16231C) else Color(0xFFEDF5F0)
            2 -> if (isDarkTheme) Color(0xFF122426) else Color(0xFFE9F4F5)
            3 -> if (isDarkTheme) Color(0xFF262014) else Color(0xFFFBF4E8)
            4 -> if (isDarkTheme) Color(0xFF29181B) else Color(0xFFFAECEE)
            5 -> if (isDarkTheme) Color(0xFF211926) else Color(0xFFF3ECFA)
            else -> if (isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface
        }
    }

    @Composable
    fun getAccentColor(tag: Int): Color {
        return when (tag) {
            1 -> Color(0xFF5B8E71)
            2 -> Color(0xFF2B9EA0)
            3 -> Color(0xFFD9822B)
            4 -> Color(0xFFD9536F)
            5 -> Color(0xFF9065B0)
            else -> MaterialTheme.colorScheme.primary
        }
    }
}
