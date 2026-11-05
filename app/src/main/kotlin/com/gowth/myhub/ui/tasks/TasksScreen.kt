package com.gowth.myhub.ui.tasks

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gowth.myhub.data.model.Task
import com.gowth.myhub.reminder.AlarmScheduler
import com.gowth.myhub.ui.components.AnimatedSunMoonToggle
import com.gowth.myhub.ui.components.AppTopBar
import com.gowth.myhub.ui.components.EmptyState
import com.gowth.myhub.ui.components.PillChip
import com.gowth.myhub.ui.theme.hubColors

@Composable
fun TasksScreen(
    viewModel: TasksViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    var showAddEditDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }

    // Launcher for Android 13+ Notification permission
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.updatePermissions(
            hasNotificationPermission = isGranted,
            canScheduleExactAlarms = AlarmScheduler.canScheduleExactAlarms(context)
        )
    }

    // Refresh permission statuses on resume
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.updatePermissions(
                    hasNotificationPermission = AlarmScheduler.hasNotificationPermission(context),
                    canScheduleExactAlarms = AlarmScheduler.canScheduleExactAlarms(context)
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = "Tasks",
                subtitle = "${uiState.pendingCount} pending • ${uiState.completedCount} done",
                actions = {
                    AnimatedSunMoonToggle(
                        isDarkTheme = isDarkTheme,
                        onToggle = onToggleTheme
                    )
                }
            )

            // Permission Prompt 1: Notification Permission (Android 13+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !uiState.hasNotificationPermission) {
                PermissionCard(
                    icon = Icons.Default.NotificationsActive,
                    title = "Enable Notifications",
                    message = "Allow notifications so MyHub can ring reminders when your tasks are due.",
                    buttonText = "Allow",
                    onAction = {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                )
            }

            // Permission Prompt 2: Exact Alarm Permission (Android 12+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !uiState.canScheduleExactAlarms) {
                PermissionCard(
                    icon = Icons.Default.Alarm,
                    title = "Exact Alarms Required",
                    message = "Android 12+ requires exact alarm permission to fire task reminders precisely on time.",
                    buttonText = "Allow in Settings",
                    onAction = {
                        val intent = Intent(
                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    }
                )
            }

            // Filter Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    PillChip(
                        selected = uiState.selectedFilter == TaskFilter.ALL,
                        onClick = { viewModel.setFilter(TaskFilter.ALL) },
                        label = "All",
                        badgeCount = uiState.totalCount
                    )
                }
                item {
                    PillChip(
                        selected = uiState.selectedFilter == TaskFilter.PENDING,
                        onClick = { viewModel.setFilter(TaskFilter.PENDING) },
                        label = "Pending",
                        badgeCount = uiState.pendingCount
                    )
                }
                item {
                    PillChip(
                        selected = uiState.selectedFilter == TaskFilter.COMPLETED,
                        onClick = { viewModel.setFilter(TaskFilter.COMPLETED) },
                        label = "Completed",
                        badgeCount = uiState.completedCount
                    )
                }
                if (uiState.overdueCount > 0) {
                    item {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.hubColors.dangerContainer,
                            modifier = Modifier.padding(start = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.hubColors.danger,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${uiState.overdueCount} Overdue",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.hubColors.danger
                                )
                            }
                        }
                    }
                }
            }

            // Task List or Empty State
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (uiState.tasks.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.CheckCircle,
                    title = when (uiState.selectedFilter) {
                        TaskFilter.ALL -> "No tasks created yet"
                        TaskFilter.PENDING -> "All caught up!"
                        TaskFilter.COMPLETED -> "No completed tasks"
                    },
                    message = when (uiState.selectedFilter) {
                        TaskFilter.ALL -> "Capture to-dos, set exact alarms, and stay organized offline."
                        TaskFilter.PENDING -> "Great job! All your tasks are completed."
                        TaskFilter.COMPLETED -> "Complete tasks to see your accomplishments here."
                    },
                    actionButton = if (uiState.selectedFilter != TaskFilter.COMPLETED) {
                        {
                            FilledTonalButton(
                                onClick = {
                                    taskToEdit = null
                                    showAddEditDialog = true
                                },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Add Task")
                            }
                        }
                    } else null
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = uiState.tasks,
                        key = { it.id },
                        contentType = { "task" }
                    ) { task ->
                        TaskItemCard(
                            task = task,
                            onToggleDone = { viewModel.toggleTaskDone(task) },
                            onEdit = {
                                taskToEdit = task
                                showAddEditDialog = true
                            },
                            onDelete = { taskToDelete = task }
                        )
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                taskToEdit = null
                showAddEditDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 96.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Task",
                modifier = Modifier.size(24.dp)
            )
        }
    }

    if (showAddEditDialog) {
        AddEditTaskDialog(
            taskToEdit = taskToEdit,
            onDismiss = {
                showAddEditDialog = false
                taskToEdit = null
            },
            onSave = { title, notes, dueTime, priority, category, recurringType ->
                if (taskToEdit == null) {
                    viewModel.addTask(title, notes, dueTime, priority, category, recurringType)
                } else {
                    viewModel.updateTask(
                        taskToEdit!!.copy(
                            title = title,
                            notes = notes,
                            dueTime = dueTime,
                            priority = priority,
                            category = category,
                            recurringType = recurringType
                        )
                    )
                }
                showAddEditDialog = false
                taskToEdit = null
            }
        )
    }

    if (taskToDelete != null) {
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = {
                Text(
                    text = "Delete Task",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${taskToDelete?.title}\"? This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        taskToDelete?.let { viewModel.deleteTask(it) }
                        taskToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.hubColors.danger,
                        contentColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    message: String,
    buttonText: String,
    onAction: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.hubColors.warningContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.hubColors.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.hubColors.warning,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.hubColors.onWarning
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.hubColors.onWarning.copy(alpha = 0.9f)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAction()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.hubColors.warning,
                    contentColor = MaterialTheme.hubColors.onWarning
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = buttonText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
