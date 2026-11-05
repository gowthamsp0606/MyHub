package com.gowth.myhub.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gowth.myhub.data.repository.GymRepository
import com.gowth.myhub.data.repository.HabitRepository
import com.gowth.myhub.data.repository.LifeHubRepository
import com.gowth.myhub.data.repository.TaskRepository
import com.gowth.myhub.ui.components.AnimatedSunMoonToggle
import com.gowth.myhub.ui.components.AppTopBar
import com.gowth.myhub.ui.components.SectionCard
import com.gowth.myhub.ui.components.StatTile
import com.gowth.myhub.ui.components.TonalIconButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportsScreen(
    taskRepository: TaskRepository,
    habitRepository: HabitRepository,
    gymRepository: GymRepository,
    lifeHubRepository: LifeHubRepository,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tasks by taskRepository.allTasks.collectAsState(initial = emptyList())
    val habits by habitRepository.allHabits.collectAsState(initial = emptyList())
    val workouts by gymRepository.completedWorkouts.collectAsState(initial = emptyList())
    val waterLogs by lifeHubRepository.getAllWaterLogs().collectAsState(initial = emptyList())
    val expenses by lifeHubRepository.getAllExpenses().collectAsState(initial = emptyList())
    val moodLogs by lifeHubRepository.getAllMoodLogs().collectAsState(initial = emptyList())

    val completedTasks = tasks.count { it.isDone }
    val totalTasks = tasks.size
    val taskRate = if (totalTasks > 0) (completedTasks * 100) / totalTasks else 0

    val monthPrefix = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
    val monthlyExpenses = expenses.filter { it.date.startsWith(monthPrefix) }.sumOf { it.amount }

    val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val todayWater = waterLogs.filter { it.date == todayDate }.sumOf { it.amountMl }

    val avgMood = if (moodLogs.isNotEmpty()) {
        moodLogs.take(14).map { it.rating }.average()
    } else 4.0

    val moodEmoji = when {
        avgMood >= 4.5 -> "🤩 Great"
        avgMood >= 3.5 -> "😊 Good"
        avgMood >= 2.5 -> "😐 Okay"
        else -> "😔 Reflective"
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = "Analytics & Reports",
            subtitle = "Weekly & Monthly Performance",
            navigationIcon = {
                TonalIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = onNavigateBack
                )
            },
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Life Hub Performance Score",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$taskRate% Task Completion",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${workouts.size} workouts logged • ₹${String.format("%.0f", monthlyExpenses)} spent this month",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            item {
                SectionCard(title = "Key Metrics") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTile(
                                title = "Tasks Done",
                                value = "$completedTasks / $totalTasks",
                                icon = Icons.Default.CheckCircle,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                title = "Active Habits",
                                value = "${habits.size}",
                                icon = Icons.Default.Repeat,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTile(
                                title = "Today's Water",
                                value = "${todayWater} ml",
                                icon = Icons.Default.LocalDrink,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                title = "Month Expenses",
                                value = "₹${String.format("%.0f", monthlyExpenses)}",
                                icon = Icons.Default.AttachMoney,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTile(
                                title = "Gym Sessions",
                                value = "${workouts.size}",
                                icon = Icons.Default.FitnessCenter,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                title = "Mood Trend",
                                value = moodEmoji,
                                icon = Icons.Default.Mood,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
