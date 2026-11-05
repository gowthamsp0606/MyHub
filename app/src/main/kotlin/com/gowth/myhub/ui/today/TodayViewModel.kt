package com.gowth.myhub.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gowth.myhub.data.model.Task
import com.gowth.myhub.data.repository.HabitRepository
import com.gowth.myhub.data.repository.NoteRepository
import com.gowth.myhub.data.repository.TaskRepository
import com.gowth.myhub.domain.habits.HabitStreakCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class TodayUiState(
    val greeting: String = "",
    val dateString: String = "",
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
    val isLoading: Boolean = false
)

class TodayViewModel(
    private val taskRepository: TaskRepository,
    private val noteRepository: NoteRepository,
    private val habitRepository: HabitRepository
) : ViewModel() {

    val uiState: StateFlow<TodayUiState> = combine(
        taskRepository.allTasks,
        noteRepository.notesCount,
        habitRepository.allHabits,
        habitRepository.allCheckIns
    ) { allTasks, notesCount, habits, checkIns ->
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

        TodayUiState(
            greeting = greeting,
            dateString = dateString,
            dueTodayTasks = dueToday,
            nextTask = nextTask,
            pendingTasksCount = pending.size,
            completedTasksCount = allTasks.count { it.isDone },
            notesCount = notesCount,
            habitCompletionPercent = habitCompletionPercent,
            habitsCount = habitsCount,
            habitsDoneCount = habitsDoneCount,
            bestHabitStreak = bestHabitStreak,
            workoutDayTitle = "Upper Body Strength",
            workoutStatus = "Scheduled today • 45 min",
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

    companion object {
        fun provideFactory(
            taskRepository: TaskRepository,
            noteRepository: NoteRepository,
            habitRepository: HabitRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TodayViewModel(taskRepository, noteRepository, habitRepository) as T
                }
            }
    }
}
