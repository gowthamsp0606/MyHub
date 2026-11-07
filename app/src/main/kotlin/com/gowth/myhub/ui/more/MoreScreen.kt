package com.gowth.myhub.ui.more

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gowth.myhub.ui.components.AnimatedSunMoonToggle
import com.gowth.myhub.ui.components.AppTopBar
import com.gowth.myhub.ui.components.SectionCard
import com.gowth.myhub.ui.theme.hubColors

@Composable
fun MoreScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToExpenses: () -> Unit,
    onNavigateToFocus: () -> Unit,
    onNavigateToPlanning: () -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToWellbeing: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToBackup: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenSoundscapes: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = "More",
            subtitle = "Hub Extensions & Tools",
            actions = {
                AnimatedSunMoonToggle(
                    isDarkTheme = isDarkTheme,
                    onToggle = onToggleTheme
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SectionCard(title = "Modules & Trackers") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MoreMenuItem(
                            title = "Notes & Quick Capture",
                            subtitle = "Checklists, ideas, markdown notes",
                            icon = Icons.Default.Description,
                            onClick = onNavigateToNotes
                        )
                        MoreMenuItem(
                            title = "Expense Tracker",
                            subtitle = "Budget, spending, INR totals",
                            icon = Icons.Default.AttachMoney,
                            badge = "₹ INR",
                            onClick = onNavigateToExpenses
                        )
                        MoreMenuItem(
                            title = "Focus (Pomodoro)",
                            subtitle = "25-min interval deep work sessions",
                            icon = Icons.Default.HourglassTop,
                            onClick = onNavigateToFocus
                        )
                        MoreMenuItem(
                            title = "Focus Soundscapes & Audio",
                            subtitle = "Offline rain, brown noise, ocean waves & 432Hz",
                            icon = Icons.Default.GraphicEq,
                            badge = "Offline",
                            onClick = onOpenSoundscapes
                        )
                        MoreMenuItem(
                            title = "Planning & Schedules",
                            subtitle = "Countdowns, exams & weekly timetable",
                            icon = Icons.Default.CalendarToday,
                            onClick = onNavigateToPlanning
                        )
                        MoreMenuItem(
                            title = "Daily Journal",
                            subtitle = "Mindful thoughts, reflections & log",
                            icon = Icons.Default.EditNote,
                            onClick = onNavigateToJournal
                        )
                        MoreMenuItem(
                            title = "Digital Wellbeing",
                            subtitle = "Real screen time & app limits",
                            icon = Icons.Default.Spa,
                            onClick = onNavigateToWellbeing
                        )
                        MoreMenuItem(
                            title = "Analytics & Reports",
                            subtitle = "Weekly trends, completion scores & volume",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            onClick = onNavigateToReports
                        )
                        MoreMenuItem(
                            title = "Local Backup & Export",
                            subtitle = "100% offline JSON vault backup & restore",
                            icon = Icons.Default.Sync,
                            onClick = onNavigateToBackup
                        )
                    }
                }
            }

            item {
                SectionCard(title = "System") {
                    MoreMenuItem(
                        title = "Settings & Reliability",
                        subtitle = "Themes, AMOLED, Xiaomi/HyperOS guide",
                        icon = Icons.Default.Settings,
                        onClick = onNavigateToSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    badge: String? = null
) {
    val haptic = LocalHapticFeedback.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (badge != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
