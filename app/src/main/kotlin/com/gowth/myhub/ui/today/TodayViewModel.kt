package com.gowth.myhub.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gowth.myhub.data.model.Countdown
import com.gowth.myhub.data.model.Habit
import com.gowth.myhub.data.model.HabitCheckIn
import com.gowth.myhub.data.model.MoodLog
import com.gowth.myhub.data.model.Task
import com.gowth.myhub.data.repository.HabitRepository
import com.gowth.myhub.data.repository.LifeHubRepository
import com.gowth.myhub.data.repository.NoteRepository
import com.gowth.myhub.data.repository.TaskRepository
import com.gowth.myhub.domain.habits.HabitStreakCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

import com.gowth.myhub.data.repository.GymRepository

data class TodayUiState(
    val greeting: String = "",
    val dateString: String = "",
    val dailyThought: String = "Small daily improvements over time lead to stunning results.",
    val dayProgressPercent: Float = 0.5f,
    val dueTodayTasks: List<Task> = emptyList(),
    val nextTask: Task? = null,
    val pendingTasksCount: Int = 0,
    val completedTasksCount: Int = 0,
    val notesCount: Int = 0,
    val habitCompletionPercent: Float = 0f,
    val habitsCount: Int = 0,
    val habitsDoneCount: Int = 0,
    val bestHabitStreak: Int = 0,
    val workoutDayTitle: String = "Upper Body Strength",
    val workoutStatus: String = "Scheduled today • 45 min",
    val isWorkoutActive: Boolean = false,
    val todayWaterMl: Int = 0,
    val targetWaterMl: Int = 2500,
    val todayMood: MoodLog? = null,
    val nextCountdown: Countdown? = null,
    val isLoading: Boolean = false
)

private data class CoreStats(
    val allTasks: List<Task>,
    val notesCount: Int,
    val habits: List<Habit>,
    val checkIns: List<HabitCheckIn>
)

class TodayViewModel(
    private val taskRepository: TaskRepository,
    private val noteRepository: NoteRepository,
    private val habitRepository: HabitRepository,
    private val lifeHubRepository: LifeHubRepository,
    private val gymRepository: GymRepository? = null
) : ViewModel() {

    private val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    private val dailyThoughts = listOf(
        "Small daily improvements over time lead to stunning results.",
        "Focus on the step in front of you, not the whole staircase.",
        "Action is the foundational key to all success.",
        "Simplicity is the prerequisite for reliability.",
        "Your habits shape your identity. Make them count today.",
        "Discipline is choosing between what you want now and what you want most.",
        "Momentum is built one completed task at a time."
    )

    private val coreStatsFlow = combine(
        taskRepository.allTasks,
        noteRepository.notesCount,
        habitRepository.allHabits,
        habitRepository.allCheckIns
    ) { allTasks, notesCount, habits, checkIns ->
        CoreStats(allTasks, notesCount, habits, checkIns)
    }

    private val gymInfoFlow = if (gymRepository != null) {
        combine(gymRepository.activeWorkout, gymRepository.allRoutines) { active, routines ->
            active to routines
        }
    } else {
        flowOf(null to emptyList())
    }

    val uiState: StateFlow<TodayUiState> = combine(
        coreStatsFlow,
        lifeHubRepository.getTodayWaterLogs(todayKey),
        lifeHubRepository.getTodayMood(todayKey),
        lifeHubRepository.getAllCountdowns(),
        gymInfoFlow
    ) { core, waterLogs, todayMood, countdowns, gymInfo ->
        val allTasks = core.allTasks
        val notesCount = core.notesCount
        val habits = core.habits
        val checkIns = core.checkIns

        val now = Calendar.getInstance()
        val startOfDay = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val endOfDay = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis

        val hour = now.get(Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }

        val dateFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        val dateString = dateFormat.format(now.time)

        val dueToday = allTasks.filter {
            val due = it.dueTime
            due != null && due in startOfDay..endOfDay
        }

        val pending = allTasks.filter { !it.isDone }
        val nextTask = dueToday.firstOrNull { !it.isDone } ?: pending.firstOrNull()

        // Habits calculation
        val todayStr = HabitStreakCalculator.formatDate(now.timeInMillis)
        val dayOfWeek = now.get(Calendar.DAY_OF_WEEK)
        val checkInsByHabit = checkIns.groupBy { it.habitId }

        val scheduledHabitsToday = habits.filter { habit ->
            HabitStreakCalculator.isScheduled(dayOfWeek, habit.scheduleDays)
        }

        val habitsDoneCount = scheduledHabitsToday.count { habit ->
            checkIns.any { it.habitId == habit.id && it.date == todayStr }
        }

        val habitsCount = scheduledHabitsToday.size
        val habitCompletionPercent = if (habitsCount > 0) {
            habitsDoneCount.toFloat() / habitsCount
        } else 0f

        val bestHabitStreak = habits.maxOfOrNull { habit ->
            val habitCheckInDates = checkInsByHabit[habit.id]?.map { it.date }?.toSet() ?: emptySet()
            HabitStreakCalculator.calculate(habit.scheduleDays, habitCheckInDates, now.timeInMillis).currentStreak
        } ?: 0

        val totalWater = waterLogs.sumOf { it.amountMl }
        val nextCountdown = countdowns.firstOrNull()

        val (activeWorkout, routines) = gymInfo
        val workoutDayTitle = if (activeWorkout != null) {
            activeWorkout.title
        } else {
            routines.firstOrNull()?.name ?: "Upper Body Strength"
        }
        val workoutStatus = if (activeWorkout != null) {
            "Workout in progress • Tap to resume"
        } else {
            "Scheduled today • 45 min"
        }
        val isWorkoutActive = activeWorkout != null

        val dayOfMonth = now.get(Calendar.DAY_OF_MONTH)
        val dailyThought = dailyThoughts[(dayOfMonth - 1) % dailyThoughts.size]
        val minutesPassed = hour * 60 + now.get(Calendar.MINUTE)
        val dayProgressPercent = (minutesPassed / 1440f).coerceIn(0f, 1f)

        TodayUiState(
            greeting = greeting,
            dateString = dateString,
            dailyThought = dailyThought,
            dayProgressPercent = dayProgressPercent,
            dueTodayTasks = dueToday,
            nextTask = nextTask,
            pendingTasksCount = pending.size,
            completedTasksCount = allTasks.count { it.isDone },
            notesCount = notesCount,
            habitCompletionPercent = habitCompletionPercent,
            habitsCount = habitsCount,
            habitsDoneCount = habitsDoneCount,
            bestHabitStreak = bestHabitStreak,
            workoutDayTitle = workoutDayTitle,
            workoutStatus = workoutStatus,
            isWorkoutActive = isWorkoutActive,
            todayWaterMl = totalWater,
            todayMood = todayMood,
            nextCountdown = nextCountdown,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TodayUiState(isLoading = true)
    )

    fun toggleTaskDone(task: Task) {
        viewModelScope.launch {
            taskRepository.toggleTaskDone(task)
        }
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            lifeHubRepository.addWater(amountMl, todayKey)
        }
    }

    fun removeLatestWater() {
        viewModelScope.launch {
            lifeHubRepository.removeLatestWater(todayKey)
        }
    }

    fun recordMood(rating: Int) {
        viewModelScope.launch {
            lifeHubRepository.recordMood(rating, "", todayKey)
        }
    }

    fun addTask(
        title: String,
        notes: String = "",
        dueTime: Long? = null,
        priority: Int = 1,
        category: String = "General",
        subtasksJson: String = "[]",
        recurringType: String = "NONE",
        recurringDays: Int = 0
    ) {
        viewModelScope.launch {
            taskRepository.addTask(
                title = title,
                notes = notes,
                dueTime = dueTime,
                priority = priority,
                category = category,
                subtasksJson = subtasksJson,
                recurringType = recurringType,
                recurringDays = recurringDays
            )
        }
    }

    companion object {
        fun provideFactory(
            taskRepository: TaskRepository,
            noteRepository: NoteRepository,
            habitRepository: HabitRepository,
            lifeHubRepository: LifeHubRepository,
            gymRepository: GymRepository? = null
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TodayViewModel(taskRepository, noteRepository, habitRepository, lifeHubRepository, gymRepository) as T
                }
            }
    }
}
