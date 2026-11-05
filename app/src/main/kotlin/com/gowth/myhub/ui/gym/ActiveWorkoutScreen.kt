package com.gowth.myhub.ui.gym

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gowth.myhub.data.model.Exercise
import com.gowth.myhub.data.model.Workout
import com.gowth.myhub.data.model.WorkoutSet
import com.gowth.myhub.domain.gym.GymMath
import com.gowth.myhub.reminder.ActiveRestTimer
import com.gowth.myhub.ui.theme.hubColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    workout: Workout,
    exercisesWithSets: List<ExerciseWithSets>,
    allExercises: List<Exercise>,
    restTimer: ActiveRestTimer?,
    onUpdateSet: (WorkoutSet) -> Unit,
    onToggleSetComplete: (WorkoutSet) -> Unit,
    onAddSet: (exerciseId: Long, supersetId: String?) -> Unit,
    onDeleteSet: (WorkoutSet) -> Unit,
    onAddExercise: (exerciseId: Long) -> Unit,
    onAddCustomExercise: (String, String, String) -> Unit,
    onFinishWorkout: (durationSeconds: Long, notes: String) -> Unit,
    onCancelWorkout: () -> Unit,
    onAddRestSeconds: (Int) -> Unit,
    onSkipRest: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    // Live elapsed timer
    var elapsedSeconds by remember {
        mutableLongStateOf((System.currentTimeMillis() - workout.startTime) / 1000L)
    }

    LaunchedEffect(workout.startTime) {
        while (true) {
            elapsedSeconds = (System.currentTimeMillis() - workout.startTime) / 1000L
            delay(1000)
        }
    }

    val hours = elapsedSeconds / 3600
    val minutes = (elapsedSeconds % 3600) / 60
    val seconds = elapsedSeconds % 60
    val durationFormatted = if (hours > 0) {
        String.format(java.util.Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(java.util.Locale.US, "%02d:%02d", minutes, seconds)
    }

    var showPlateCalc by remember { mutableStateOf(false) }
    var plateCalcInitialWeight by remember { mutableStateOf(100f) }
    var showExercisePicker by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }
    var workoutNotes by remember { mutableStateOf(workout.notes) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = workout.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = durationFormatted,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Minimize workout")
                    }
                },
                actions = {
                    IconButton(onClick = { showPlateCalc = true }) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = "Plate calculator",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Button(
                        onClick = { showFinishDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Finish", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            if (restTimer != null) {
                RestTimerBar(
                    timer = restTimer,
                    onAddSeconds = onAddRestSeconds,
                    onSkip = onSkipRest
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            items(exercisesWithSets, key = { it.exercise.id }) { item ->
                ActiveExerciseCard(
                    exercise = item.exercise,
                    sets = item.sets,
                    onUpdateSet = onUpdateSet,
                    onToggleSetComplete = { set ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleSetComplete(set)
                    },
                    onAddSet = { supersetId -> onAddSet(item.exercise.id, supersetId) },
                    onDeleteSet = onDeleteSet,
                    onOpenPlateCalc = { weight ->
                        plateCalcInitialWeight = weight
                        showPlateCalc = true
                    }
                )
            }

            // Add Exercise button
            item {
                OutlinedButton(
                    onClick = { showExercisePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("+ Add Exercise", fontWeight = FontWeight.Bold)
                }
            }

            // Discard Workout Button
            item {
                TextButton(
                    onClick = { showCancelDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Discard Workout",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }

    if (showPlateCalc) {
        PlateCalculatorDialog(
            initialWeightKg = plateCalcInitialWeight,
            onDismiss = { showPlateCalc = false }
        )
    }

    if (showExercisePicker) {
        ExercisePickerSheet(
            exercises = allExercises,
            onSelectExercise = { ex -> onAddExercise(ex.id) },
            onAddCustomExercise = onAddCustomExercise,
            onDismiss = { showExercisePicker = false }
        )
    }

    if (showFinishDialog) {
        val totalVolume = GymMath.calculateVolume(exercisesWithSets.flatMap { it.sets })
        val completedCount = exercisesWithSets.flatMap { it.sets }.count { it.isCompleted }

        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Complete Workout") },
            text = {
                Column {
                    Text("Duration: $durationFormatted")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Completed Sets: $completedCount")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Total Volume: ${totalVolume.toInt()} kg")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = workoutNotes,
                        onValueChange = { workoutNotes = it },
                        label = { Text("Workout notes (optional)") },
                        placeholder = { Text("Felt great on bench, increased weight...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinishDialog = false
                        onFinishWorkout(elapsedSeconds, workoutNotes)
                    }
                ) {
                    Text("Save Workout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text("Keep Going")
                }
            }
        )
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Discard Workout?") },
            text = { Text("Are you sure you want to discard this workout? All logged sets will be permanently deleted.") },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelDialog = false
                        onCancelWorkout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Discard")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ActiveExerciseCard(
    exercise: Exercise,
    sets: List<WorkoutSet>,
    onUpdateSet: (WorkoutSet) -> Unit,
    onToggleSetComplete: (WorkoutSet) -> Unit,
    onAddSet: (supersetId: String?) -> Unit,
    onDeleteSet: (WorkoutSet) -> Unit,
    onOpenPlateCalc: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.hubColors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Exercise Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${exercise.muscleGroup} • ${exercise.equipment}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Table Header: SET | KG | REPS | W | DONE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SET", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.width(6.dp))
                Text("KG", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.width(6.dp))
                Text("REPS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.width(6.dp))
                Text("TYPE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(38.dp), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.width(6.dp))
                Text("CHECK", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(44.dp), textAlign = TextAlign.Center)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Sets
            sets.forEachIndexed { index, set ->
                SetRowItem(
                    set = set,
                    displayNumber = index + 1,
                    onUpdateSet = onUpdateSet,
                    onToggleComplete = { onToggleSetComplete(set) },
                    onDelete = { onDeleteSet(set) },
                    onPlateCalc = { onOpenPlateCalc(set.weightKg) }
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Add Set row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { onAddSet(null) }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Add Set")
                }
            }
        }
    }
}

@Composable
fun SetRowItem(
    set: WorkoutSet,
    displayNumber: Int,
    onUpdateSet: (WorkoutSet) -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit,
    onPlateCalc: () -> Unit
) {
    val rowBg = if (set.isCompleted) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    }

    var weightText by remember(set.weightKg) { mutableStateOf(set.weightKg.toString()) }
    var repsText by remember(set.reps) { mutableStateOf(set.reps.toString()) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(rowBg)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Set number
        Text(
            text = "$displayNumber",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(36.dp),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.width(6.dp))

        // Weight Input
        Surface(
            modifier = Modifier
                .weight(1.2f)
                .clip(RoundedCornerShape(8.dp))
                .clickable { onPlateCalc() },
            color = MaterialTheme.colorScheme.surface
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${set.weightKg} kg",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Reps Stepper (+ / -)
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable {
                        val newReps = (set.reps - 1).coerceAtLeast(1)
                        onUpdateSet(set.copy(reps = newReps))
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("-", fontWeight = FontWeight.Bold)
            }

            Text(
                text = "${set.reps}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable {
                        val newReps = set.reps + 1
                        onUpdateSet(set.copy(reps = newReps))
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("+", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Warmup Toggle ("W")
        Surface(
            modifier = Modifier
                .width(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { onUpdateSet(set.copy(isWarmup = !set.isWarmup)) },
            color = if (set.isWarmup) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface
        ) {
            Box(
                modifier = Modifier.padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (set.isWarmup) "W" else "1",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (set.isWarmup) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Check Button
        Surface(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape),
            color = if (set.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            border = if (!set.isCompleted) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)) else null,
            onClick = onToggleComplete
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (set.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
