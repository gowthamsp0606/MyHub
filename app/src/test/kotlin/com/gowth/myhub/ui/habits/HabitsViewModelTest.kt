package com.gowth.myhub.ui.habits

import com.gowth.myhub.data.model.Habit
import com.gowth.myhub.data.model.HabitCheckIn
import com.gowth.myhub.domain.habits.HabitStreakCalculator
import com.gowth.myhub.ui.today.FakeHabitRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HabitsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeHabitRepository: FakeHabitRepository
    private lateinit var viewModel: HabitsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeHabitRepository = FakeHabitRepository()
        viewModel = HabitsViewModel(fakeHabitRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_emptyInitially() = runTest {
        advanceUntilIdle()
        val state = viewModel.uiState.first { !it.isLoading }
        assertTrue(state.habits.isEmpty())
        assertEquals(0, state.totalScheduledToday)
        assertEquals(0, state.totalCompletedToday)
        assertEquals(0f, state.overallCompletionRate)
    }

    @Test
    fun saveHabit_andToggleCheckIn_updatesUiStateAndStreak() = runTest {
        val habit = Habit(
            id = 0L,
            name = "Morning Jog",
            icon = "fitness",
            color = 1,
            scheduleDays = 127
        )

        viewModel.saveHabit(habit)
        advanceUntilIdle()

        val stateWithHabit = viewModel.uiState.first { it.habits.isNotEmpty() }
        assertEquals(1, stateWithHabit.habits.size)
        val createdHabit = stateWithHabit.habits[0]
        assertEquals("Morning Jog", createdHabit.habit.name)
        assertFalse(createdHabit.isCompletedToday)
        assertEquals(0, createdHabit.currentStreak)

        // Toggle check in today
        viewModel.toggleCheckIn(createdHabit.habit.id)
        advanceUntilIdle()

        val stateAfterCheckIn = viewModel.uiState.first { it.totalCompletedToday == 1 }
        assertEquals(1, stateAfterCheckIn.totalCompletedToday)
        assertEquals(1, stateAfterCheckIn.habits[0].currentStreak)
        assertTrue(stateAfterCheckIn.habits[0].isCompletedToday)
        assertEquals(1f, stateAfterCheckIn.overallCompletionRate)
    }

    @Test
    fun deleteHabit_removesFromState() = runTest {
        val habit = Habit(id = 10L, name = "Meditation", scheduleDays = 127)
        fakeHabitRepository.setHabits(listOf(habit))
        advanceUntilIdle()

        val stateBefore = viewModel.uiState.first { it.habits.isNotEmpty() }
        assertEquals(1, stateBefore.habits.size)

        viewModel.deleteHabit(habit)
        advanceUntilIdle()

        val stateAfter = viewModel.uiState.first { it.habits.isEmpty() }
        assertTrue(stateAfter.habits.isEmpty())
    }

    @Test
    fun filterScheduledTodayOnly_togglesCorrectly() = runTest {
        advanceUntilIdle()
        val stateInitial = viewModel.uiState.first { !it.isLoading }
        assertFalse(stateInitial.filterScheduledTodayOnly)

        viewModel.toggleFilterScheduledToday()
        advanceUntilIdle()

        val stateFiltered = viewModel.uiState.first { it.filterScheduledTodayOnly }
        assertTrue(stateFiltered.filterScheduledTodayOnly)
    }
}
