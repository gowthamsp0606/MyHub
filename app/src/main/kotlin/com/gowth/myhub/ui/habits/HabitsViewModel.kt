package com.gowth.myhub.ui.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gowth.myhub.data.model.Habit
import com.gowth.myhub.data.model.HabitCheckIn
import com.gowth.myhub.data.repository.HabitRepository
import com.gowth.myhub.domain.habits.HabitStreakCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DayStatus(
    val dayLetter: String, // "M", "T", "W", etc.
    val dateStr: String,
    val isDone: Boolean,
    val isScheduled: Boolean,
    val isToday: Boolean
)

data class HabitItemUiState(
    val habit: Habit,
    val currentStreak: Int,
    val bestStreak: Int,
    val isCompletedToday: Boolean,
    val isScheduledToday: Boolean,
    val recentDays: List<DayStatus>
)

data class HabitsUiState(
    val habits: List<HabitItemUiState> = emptyList(),
    val totalScheduledToday: Int = 0,
    val totalCompletedToday: Int = 0,
    val overallCompletionRate: Float = 0f,
    val bestActiveStreak: Int = 0,
    val filterScheduledTodayOnly: Boolean = false,
    val calendarCheckInCounts: Map<String, Int> = emptyMap(),
    val isLoading: Boolean = true
)

class HabitsViewModel(
    private val habitRepository: HabitRepository
) : ViewModel() {

    private val _filterScheduledTodayOnly = MutableStateFlow(false)

    val uiState: StateFlow<HabitsUiState> = combine(
        habitRepository.allHabits,
        habitRepository.allCheckIns,
        _filterScheduledTodayOnly
    ) { habits, checkIns, filterScheduledOnly ->
        val todayMillis = System.currentTimeMillis()
        val todayStr = HabitStreakCalculator.formatDate(todayMillis)

        val checkInsByHabit = checkIns.groupBy { it.habitId }
        val checkInsByDate = checkIns.groupBy { it.date }.mapValues { it.value.size }

        val habitItems = habits.map { habit ->
            val habitCheckInDates = checkInsByHabit[habit.id]?.map { it.date }?.toSet() ?: emptySet()
            val streakResult = HabitStreakCalculator.calculate(
                scheduleDays = habit.scheduleDays,
                checkInDates = habitCheckInDates,
                referenceMillis = todayMillis
            )

            // Calculate last 7 days status (6 days ago -> today)
            val recentDays = (6 downTo 0).map { offset ->
                val dayCal = Calendar.getInstance().apply {
                    timeInMillis = todayMillis
                    add(Calendar.DAY_OF_YEAR, -offset)
                }
                val dateStr = HabitStreakCalculator.formatDate(dayCal.timeInMillis)
                val dayLetter = when (dayCal.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.MONDAY -> "M"
                    Calendar.TUESDAY -> "T"
                    Calendar.WEDNESDAY -> "W"
                    Calendar.THURSDAY -> "T"
                    Calendar.FRIDAY -> "F"
                    Calendar.SATURDAY -> "S"
                    Calendar.SUNDAY -> "S"
                    else -> ""
                }
                val isScheduled = HabitStreakCalculator.isScheduled(
                    dayCal.get(Calendar.DAY_OF_WEEK),
                    habit.scheduleDays
                )
                val isDone = habitCheckInDates.contains(dateStr)

                DayStatus(
                    dayLetter = dayLetter,
                    dateStr = dateStr,
                    isDone = isDone,
                    isScheduled = isScheduled,
                    isToday = (offset == 0)
                )
            }

            HabitItemUiState(
                habit = habit,
                currentStreak = streakResult.currentStreak,
                bestStreak = streakResult.bestStreak,
                isCompletedToday = streakResult.isCompletedToday,
                isScheduledToday = streakResult.isScheduledToday,
                recentDays = recentDays
            )
        }

        val scheduledTodayList = habitItems.filter { it.isScheduledToday }
        val completedTodayCount = scheduledTodayList.count { it.isCompletedToday }
        val totalScheduledCount = scheduledTodayList.size
        val completionRate = if (totalScheduledCount > 0) {
            completedTodayCount.toFloat() / totalScheduledCount
        } else 0f

        val bestActiveStreak = habitItems.maxOfOrNull { it.currentStreak } ?: 0

        val displayHabits = if (filterScheduledOnly) {
            habitItems.filter { it.isScheduledToday }
        } else {
            habitItems
        }

        HabitsUiState(
            habits = displayHabits,
            totalScheduledToday = totalScheduledCount,
            totalCompletedToday = completedTodayCount,
            overallCompletionRate = completionRate,
            bestActiveStreak = bestActiveStreak,
            filterScheduledTodayOnly = filterScheduledOnly,
            calendarCheckInCounts = checkInsByDate,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HabitsUiState(isLoading = true)
    )

    fun toggleCheckIn(habitId: Long, date: String = HabitStreakCalculator.formatDate(System.currentTimeMillis())) {
        viewModelScope.launch {
            habitRepository.toggleCheckIn(habitId, date)
        }
    }

    fun saveHabit(habit: Habit) {
        viewModelScope.launch {
            if (habit.id == 0L) {
                habitRepository.addHabit(habit)
            } else {
                habitRepository.updateHabit(habit)
            }
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            habitRepository.deleteHabit(habit)
        }
    }

    fun toggleFilterScheduledToday() {
        _filterScheduledTodayOnly.value = !_filterScheduledTodayOnly.value
    }

    companion object {
        fun provideFactory(habitRepository: HabitRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HabitsViewModel(habitRepository) as T
                }
            }
    }
}
