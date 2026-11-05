package com.gowth.myhub.ui.habits

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gowth.myhub.data.model.Habit
import com.gowth.myhub.ui.components.AnimatedSunMoonToggle
import com.gowth.myhub.ui.components.AppTopBar
import com.gowth.myhub.ui.components.EmptyState
import com.gowth.myhub.ui.components.PillChip
import com.gowth.myhub.ui.components.ProgressRing
import com.gowth.myhub.ui.theme.hubColors

@Composable
fun HabitsScreen(
    viewModel: HabitsViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var habitToEdit by remember { mutableStateOf<Habit?>(null) }
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }
    var showHeatmap by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Habits",
                subtitle = "Build daily momentum",
                actions = {
                    AnimatedSunMoonToggle(
                        isDarkTheme = isDarkTheme,
                        onToggle = onToggleTheme
                    )
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Habit", fontWeight = FontWeight.Bold) }
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Today's Completion Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.hubColors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Progress Ring
                            ProgressRing(
                                progress = uiState.overallCompletionRate,
                                size = 68.dp,
                                strokeWidth = 7.dp,
                                centerContent = {
                                    Text(
                                        text = "${(uiState.overallCompletionRate * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            )

                            Spacer(modifier = Modifier.width(18.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Today's Progress",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${uiState.totalCompletedToday} of ${uiState.totalScheduledToday} scheduled done",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (uiState.bestActiveStreak > 0) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocalFireDepartment,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = androidx.compose.ui.graphics.Color(0xFFFF6D00)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Best streak: ${uiState.bestActiveStreak} days",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Filter Chips Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PillChip(
                                selected = !uiState.filterScheduledTodayOnly,
                                onClick = {
                                    if (uiState.filterScheduledTodayOnly) {
                                        viewModel.toggleFilterScheduledToday()
                                    }
                                },
                                label = "All (${uiState.habits.size})"
                            )

                            PillChip(
                                selected = uiState.filterScheduledTodayOnly,
                                onClick = {
                                    if (!uiState.filterScheduledTodayOnly) {
                                        viewModel.toggleFilterScheduledToday()
                                    }
                                },
                                label = "Today only (${uiState.totalScheduledToday})"
                            )
                        }
                    }
                }
            }

            // Calendar Heatmap section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.hubColors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showHeatmap = !showHeatmap },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Monthly Consistency",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Activity heatmap across habits",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (showHeatmap) {
                                    Icons.Default.KeyboardArrowUp
                                } else {
                                    Icons.Default.KeyboardArrowDown
                                },
                                contentDescription = if (showHeatmap) "Collapse" else "Expand",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(visible = showHeatmap) {
                            Column {
                                Spacer(modifier = Modifier.height(14.dp))
                                CalendarHeatmap(checkInCounts = uiState.calendarCheckInCounts)
                            }
                        }
                    }
                }
            }

            // Habits List or Empty State
            if (uiState.habits.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Default.Repeat,
                        title = "No habits found",
                        message = if (uiState.filterScheduledTodayOnly) {
                            "No habits scheduled for today. Switch to 'All' or add a new habit."
                        } else {
                            "Start small and build daily offline streaks. Track water, exercise, reading, or mindfulness!"
                        },
                        actionButton = {
                            Button(
                                onClick = { showAddDialog = true },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("+ Create Habit")
                            }
                        },
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
            } else {
                items(
                    items = uiState.habits,
                    key = { it.habit.id },
                    contentType = { "habit" }
                ) { habitItem ->
                    HabitItemCard(
                        item = habitItem,
                        onToggleToday = { viewModel.toggleCheckIn(habitItem.habit.id) },
                        onEdit = { habitToEdit = habitItem.habit },
                        onDelete = { habitToDelete = habitItem.habit }
                    )
                }
            }

            // Bottom spacing for FAB
            item {
                Spacer(modifier = Modifier.height(64.dp))
            }
        }
    }

    // Add Habit Dialog
    if (showAddDialog) {
        AddEditHabitDialog(
            initialHabit = null,
            onDismiss = { showAddDialog = false },
            onSave = { newHabit ->
                viewModel.saveHabit(newHabit)
                showAddDialog = false
            }
        )
    }

    // Edit Habit Dialog
    habitToEdit?.let { habit ->
        AddEditHabitDialog(
            initialHabit = habit,
            onDismiss = { habitToEdit = null },
            onSave = { updatedHabit ->
                viewModel.saveHabit(updatedHabit)
                habitToEdit = null
            }
        )
    }

    // Delete Confirmation Dialog
    habitToDelete?.let { habit ->
        AlertDialog(
            onDismissRequest = { habitToDelete = null },
            title = { Text("Delete Habit") },
            text = { Text("Are you sure you want to delete '${habit.name}'? All history and check-in streak records will be permanently removed.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteHabit(habit)
                        habitToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { habitToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
