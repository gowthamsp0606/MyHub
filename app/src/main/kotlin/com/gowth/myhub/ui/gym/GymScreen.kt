package com.gowth.myhub.ui.gym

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gowth.myhub.data.model.BodyMetric
import com.gowth.myhub.data.model.Routine
import com.gowth.myhub.domain.habits.HabitStreakCalculator
import com.gowth.myhub.ui.components.AnimatedSunMoonToggle
import com.gowth.myhub.ui.components.AppTopBar
import com.gowth.myhub.ui.components.EmptyState
import com.gowth.myhub.ui.components.PillChip
import com.gowth.myhub.ui.components.SectionCard
import com.gowth.myhub.ui.theme.hubColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GymScreen(
    viewModel: GymViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prCelebration by viewModel.prCelebration.collectAsStateWithLifecycle()
    val restTimer by viewModel.restTimer.collectAsStateWithLifecycle()

    var showActiveWorkoutFullScreen by remember { mutableStateOf(false) }
    var showPlateCalc by remember { mutableStateOf(false) }
    var showLogWeightDialog by remember { mutableStateOf(false) }

    // If active workout exists and user wants to view it
    if (uiState.activeWorkout != null && showActiveWorkoutFullScreen) {
        ActiveWorkoutScreen(
            workout = uiState.activeWorkout!!,
            exercisesWithSets = uiState.activeWorkoutExercises,
            allExercises = uiState.allExercises,
            restTimer = restTimer,
            onUpdateSet = { viewModel.updateSet(it) },
            onToggleSetComplete = { viewModel.toggleSetComplete(it) },
            onAddSet = { exId, supersetId -> viewModel.addSet(exId, supersetId) },
            onDeleteSet = { viewModel.deleteSet(it) },
            onAddExercise = { exId -> viewModel.addExerciseToWorkout(exId) },
            onAddCustomExercise = { name, m, eq -> viewModel.addCustomExercise(name, m, eq) },
            onFinishWorkout = { dur, notes ->
                viewModel.finishWorkout(dur, notes)
                showActiveWorkoutFullScreen = false
            },
            onCancelWorkout = {
                viewModel.cancelWorkout()
                showActiveWorkoutFullScreen = false
            },
            onAddRestSeconds = { viewModel.addRestTime(it) },
            onSkipRest = { viewModel.cancelRestTimer() },
            onBack = { showActiveWorkoutFullScreen = false }
        )
        return
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Gym",
                subtitle = "Offline strength & conditioning",
                actions = {
                    AnimatedSunMoonToggle(
                        isDarkTheme = isDarkTheme,
                        onToggle = onToggleTheme
                    )
                }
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
            // Active Workout Banner if running
            uiState.activeWorkout?.let { active ->
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showActiveWorkoutFullScreen = true },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column {
                                    Text(
                                        text = "WORKOUT IN PROGRESS",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = active.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            Button(
                                onClick = { showActiveWorkoutFullScreen = true },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Resume")
                            }
                        }
                    }
                }
            }

            // Segmented Tab Selector (Workouts | Routines | History | Progress)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PillChip(
                        selected = uiState.selectedTab == GymTab.WORKOUT,
                        onClick = { viewModel.selectTab(GymTab.WORKOUT) },
                        label = "Workout",
                        modifier = Modifier.weight(1f)
                    )
                    PillChip(
                        selected = uiState.selectedTab == GymTab.ROUTINES,
                        onClick = { viewModel.selectTab(GymTab.ROUTINES) },
                        label = "Routines",
                        modifier = Modifier.weight(1f)
                    )
                    PillChip(
                        selected = uiState.selectedTab == GymTab.HISTORY,
                        onClick = { viewModel.selectTab(GymTab.HISTORY) },
                        label = "History",
                        modifier = Modifier.weight(1f)
                    )
                    PillChip(
                        selected = uiState.selectedTab == GymTab.PROGRESS,
                        onClick = { viewModel.selectTab(GymTab.PROGRESS) },
                        label = "Progress",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Tab Content
            when (uiState.selectedTab) {
                GymTab.WORKOUT -> {
                    // Start Empty Workout Hero Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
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
                                Text(
                                    text = "Quick Workout",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Start logging sets immediately without a preset routine.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = {
                                        viewModel.startWorkout()
                                        showActiveWorkoutFullScreen = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Start Empty Workout", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Quick Routines Carousel
                    item {
                        Text(
                            text = "Routines",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    items(uiState.routines, key = { it.id }, contentType = { "routine" }) { routine ->
                        RoutineCard(
                            routine = routine,
                            onStart = {
                                viewModel.startWorkout(routine.id)
                                showActiveWorkoutFullScreen = true
                            }
                        )
                    }
                }

                GymTab.ROUTINES -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Training Routines (${uiState.routines.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    items(uiState.routines, key = { it.id }, contentType = { "routine" }) { routine ->
                        RoutineCard(
                            routine = routine,
                            onStart = {
                                viewModel.startWorkout(routine.id)
                                showActiveWorkoutFullScreen = true
                            }
                        )
                    }
                }

                GymTab.HISTORY -> {
                    item {
                        Text(
                            text = "Workout History (${uiState.completedWorkouts.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (uiState.completedWorkouts.isEmpty()) {
                        item {
                            EmptyState(
                                icon = Icons.Default.History,
                                title = "No completed workouts",
                                message = "Complete your first training session to view detailed duration, sets, and volume history.",
                                actionButton = {
                                    Button(
                                        onClick = {
                                            viewModel.startWorkout()
                                            showActiveWorkoutFullScreen = true
                                        },
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text("Start Workout")
                                    }
                                }
                            )
                        }
                    } else {
                        items(uiState.completedWorkouts, key = { it.id }, contentType = { "workout" }) { workout ->
                            WorkoutHistoryCard(workout = workout)
                        }
                    }
                }

                GymTab.PROGRESS -> {
                    // Plate Calculator Launcher
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPlateCalc = true },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.hubColors.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Calculate,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Barbell Plate Calculator",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Calculate exact plates needed per side",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Body Weight Section
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.hubColors.cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.MonitorWeight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Body Weight Log",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { showLogWeightDialog = true },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("+ Log Weight", style = MaterialTheme.typography.labelSmall)
                                    }
                                }

                                if (uiState.bodyMetrics.isEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "No body weight entries yet.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    uiState.bodyMetrics.take(5).forEach { metric ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(metric.date, style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                "${metric.weightKg} kg",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Personal Records (PR) Section
                    item {
                        Text(
                            text = "Personal Records (PRs)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (uiState.prList.isEmpty()) {
                        item {
                            EmptyState(
                                icon = Icons.Default.EmojiEvents,
                                title = "No PRs recorded yet",
                                message = "Complete heavy sets during workouts to automatically establish personal records and 1RMs."
                            )
                        }
                    } else {
                        items(uiState.prList, key = { it.exerciseId }, contentType = { "pr" }) { pr ->
                            val exName = uiState.allExercises.find { it.id == pr.exerciseId }?.name ?: "Exercise #${pr.exerciseId}"
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.hubColors.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = exName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Max: ${pr.maxWeightKg} kg • Best set: ${pr.bestSetReps} reps",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "1RM: ${pr.bestEstimated1RM} kg",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(64.dp)) }
        }
    }

    if (showPlateCalc) {
        PlateCalculatorDialog(
            initialWeightKg = 100f,
            onDismiss = { showPlateCalc = false }
        )
    }

    if (showLogWeightDialog) {
        LogWeightDialog(
            onDismiss = { showLogWeightDialog = false },
            onSave = { weight, fat, date ->
                viewModel.addBodyMetric(weight, fat, date)
                showLogWeightDialog = false
            }
        )
    }

    prCelebration?.let { celebration ->
        PrCelebrationOverlay(
            celebration = celebration,
            onDismiss = { viewModel.dismissPrCelebration() }
        )
    }
}

@Composable
fun RoutineCard(
    routine: Routine,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.hubColors.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = routine.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (routine.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = routine.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Button(
                onClick = onStart,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Start")
            }
        }
    }
}

@Composable
fun WorkoutHistoryCard(
    workout: com.gowth.myhub.data.model.Workout,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault())
    val dateStr = dateFormat.format(Date(workout.startTime))
    val minutes = workout.durationSeconds / 60

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.hubColors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = workout.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${minutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dateStr,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (workout.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = workout.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun LogWeightDialog(
    onDismiss: () -> Unit,
    onSave: (Float, Float?, String) -> Unit
) {
    var weightStr by remember { mutableStateOf("75.0") }
    var fatStr by remember { mutableStateOf("") }
    val todayDate = HabitStreakCalculator.formatDate(System.currentTimeMillis())

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Log Body Weight",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = weightStr,
                    onValueChange = { weightStr = it },
                    label = { Text("Weight (kg)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = fatStr,
                    onValueChange = { fatStr = it },
                    label = { Text("Body Fat % (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            val w = weightStr.toFloatOrNull()
                            if (w != null && w > 0f) {
                                onSave(w, fatStr.toFloatOrNull(), todayDate)
                            }
                        }
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
