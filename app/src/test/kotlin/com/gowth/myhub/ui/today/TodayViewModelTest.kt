package com.gowth.myhub.ui.today

import com.gowth.myhub.data.model.AppLimit
import com.gowth.myhub.data.model.Checklist
import com.gowth.myhub.data.model.Countdown
import com.gowth.myhub.data.model.Expense
import com.gowth.myhub.data.model.FocusSession
import com.gowth.myhub.data.model.Habit
import com.gowth.myhub.data.model.HabitCheckIn
import com.gowth.myhub.data.model.JournalEntry
import com.gowth.myhub.data.model.MoodLog
import com.gowth.myhub.data.model.Task
import com.gowth.myhub.data.model.TimetableBlock
import com.gowth.myhub.data.model.WaterLog
import com.gowth.myhub.data.repository.HabitRepository
import com.gowth.myhub.data.repository.LifeHubRepository
import com.gowth.myhub.data.repository.TaskRepository
import com.gowth.myhub.domain.habits.HabitStreakCalculator
import com.gowth.myhub.ui.notes.FakeNoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeTaskRepository: FakeTaskRepository
    private lateinit var fakeNoteRepository: FakeNoteRepository
    private lateinit var fakeHabitRepository: FakeHabitRepository
    private lateinit var fakeLifeHubRepository: FakeLifeHubRepository
    private lateinit var viewModel: TodayViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeTaskRepository = FakeTaskRepository()
        fakeNoteRepository = FakeNoteRepository()
        fakeHabitRepository = FakeHabitRepository()
        fakeLifeHubRepository = FakeLifeHubRepository()
        viewModel = TodayViewModel(
            fakeTaskRepository,
            fakeNoteRepository,
            fakeHabitRepository,
            fakeLifeHubRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_calculatesDueTodayAndPendingCountsCorrectly() = runTest {
        val now = Calendar.getInstance().timeInMillis
        val taskDueToday = Task(id = 1, title = "Task Today", dueTime = now, isDone = false)
        val taskPendingFuture = Task(id = 2, title = "Future Task", dueTime = now + 86400000L * 3, isDone = false)
        val taskCompleted = Task(id = 3, title = "Done Task", isDone = true)

        fakeTaskRepository.setTasks(listOf(taskDueToday, taskPendingFuture, taskCompleted))
        advanceUntilIdle()

        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(2, state.pendingTasksCount)
        assertEquals(1, state.completedTasksCount)
        assertEquals(1, state.dueTodayTasks.size)
        assertEquals("Task Today", state.dueTodayTasks[0].title)
        assertNotNull(state.nextTask)
        assertTrue(state.greeting.isNotBlank())
        assertTrue(state.dateString.isNotBlank())
    }

    @Test
    fun toggleTaskDone_delegatesToRepository() = runTest {
        val task = Task(id = 1, title = "Water Plants", isDone = false)
        fakeTaskRepository.setTasks(listOf(task))
        advanceUntilIdle()

        viewModel.toggleTaskDone(task)
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.completedTasksCount == 1 }
        assertEquals(1, state.completedTasksCount)
        assertEquals(0, state.pendingTasksCount)
    }

    @Test
    fun uiState_calculatesHabitsCorrectly() = runTest {
        val habit1 = Habit(id = 1, name = "Meditate", scheduleDays = 127) // Everyday
        val habit2 = Habit(id = 2, name = "Workout", scheduleDays = 127)
        fakeHabitRepository.setHabits(listOf(habit1, habit2))

        val todayStr = HabitStreakCalculator.formatDate(System.currentTimeMillis())
        fakeHabitRepository.setCheckIns(listOf(HabitCheckIn(id = 1, habitId = 1, date = todayStr)))
        advanceUntilIdle()

        val state = viewModel.uiState.first { !it.isLoading && it.habitsCount == 2 }
        assertEquals(2, state.habitsCount)
        assertEquals(1, state.habitsDoneCount)
        assertEquals(0.5f, state.habitCompletionPercent)
    }

    @Test
    fun addWater_recordsInRepository() = runTest {
        viewModel.addWater(250)
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.todayWaterMl == 250 }
        assertEquals(250, state.todayWaterMl)
    }
}

class FakeHabitRepository : HabitRepository {
    private val habitsFlow = MutableStateFlow<List<Habit>>(emptyList())
    private val checkInsFlow = MutableStateFlow<List<HabitCheckIn>>(emptyList())

    override val allHabits: Flow<List<Habit>> = habitsFlow
    override val allCheckIns: Flow<List<HabitCheckIn>> = checkInsFlow

    fun setHabits(habits: List<Habit>) {
        habitsFlow.value = habits
    }

    fun setCheckIns(checkIns: List<HabitCheckIn>) {
        checkInsFlow.value = checkIns
    }

    override fun getCheckInsForHabit(habitId: Long): Flow<List<HabitCheckIn>> {
        return checkInsFlow.map { list -> list.filter { it.habitId == habitId } }
    }

    override fun getCheckInsForDate(date: String): Flow<List<HabitCheckIn>> {
        return checkInsFlow.map { list -> list.filter { it.date == date } }
    }

    override suspend fun getHabitById(habitId: Long): Habit? =
        habitsFlow.value.find { it.id == habitId }

    override suspend fun addHabit(habit: Habit): Long {
        val id = (habitsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        habitsFlow.value = habitsFlow.value + habit.copy(id = id)
        return id
    }

    override suspend fun updateHabit(habit: Habit) {
        habitsFlow.value = habitsFlow.value.map { if (it.id == habit.id) habit else it }
    }

    override suspend fun deleteHabit(habit: Habit) {
        habitsFlow.value = habitsFlow.value.filterNot { it.id == habit.id }
        checkInsFlow.value = checkInsFlow.value.filterNot { it.habitId == habit.id }
    }

    override suspend fun toggleCheckIn(habitId: Long, date: String) {
        val existing = checkInsFlow.value.find { it.habitId == habitId && it.date == date }
        if (existing != null) {
            checkInsFlow.value = checkInsFlow.value.filterNot { it == existing }
        } else {
            val id = (checkInsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
            checkInsFlow.value = checkInsFlow.value + HabitCheckIn(id = id, habitId = habitId, date = date)
        }
    }

    override suspend fun setCheckIn(habitId: Long, date: String, isDone: Boolean) {
        if (isDone) {
            if (checkInsFlow.value.none { it.habitId == habitId && it.date == date }) {
                val id = (checkInsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
                checkInsFlow.value = checkInsFlow.value + HabitCheckIn(id = id, habitId = habitId, date = date)
            }
        } else {
            checkInsFlow.value = checkInsFlow.value.filterNot { it.habitId == habitId && it.date == date }
        }
    }
}

class FakeLifeHubRepository : LifeHubRepository {
    private val waterFlow = MutableStateFlow<List<WaterLog>>(emptyList())
    private val moodFlow = MutableStateFlow<List<MoodLog>>(emptyList())
    private val journalFlow = MutableStateFlow<List<JournalEntry>>(emptyList())
    private val expensesFlow = MutableStateFlow<List<Expense>>(emptyList())
    private val countdownsFlow = MutableStateFlow<List<Countdown>>(emptyList())
    private val timetableFlow = MutableStateFlow<List<TimetableBlock>>(emptyList())
    private val checklistsFlow = MutableStateFlow<List<Checklist>>(emptyList())
    private val focusFlow = MutableStateFlow<List<FocusSession>>(emptyList())
    private val limitsFlow = MutableStateFlow<List<AppLimit>>(emptyList())

    override fun getTodayWaterLogs(date: String): Flow<List<WaterLog>> =
        waterFlow.map { list -> list.filter { it.date == date } }

    override fun getAllWaterLogs(): Flow<List<WaterLog>> = waterFlow

    override suspend fun addWater(amountMl: Int, date: String): Long {
        val id = (waterFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        waterFlow.value = waterFlow.value + WaterLog(id = id, amountMl = amountMl, date = date)
        return id
    }

    override suspend fun removeLatestWater(date: String) {
        val latest = waterFlow.value.filter { it.date == date }.lastOrNull()
        if (latest != null) {
            waterFlow.value = waterFlow.value.filterNot { it.id == latest.id }
        }
    }

    override fun getAllMoodLogs(): Flow<List<MoodLog>> = moodFlow

    override fun getTodayMood(date: String): Flow<MoodLog?> =
        moodFlow.map { list -> list.find { it.date == date } }

    override suspend fun recordMood(rating: Int, note: String, date: String): Long {
        val id = (moodFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        moodFlow.value = moodFlow.value + MoodLog(id = id, rating = rating, note = note, date = date)
        return id
    }

    override fun getAllJournalEntries(): Flow<List<JournalEntry>> = journalFlow
    override fun searchJournal(query: String): Flow<List<JournalEntry>> =
        journalFlow.map { list -> list.filter { it.title.contains(query) || it.content.contains(query) } }
    override suspend fun saveJournalEntry(entry: JournalEntry): Long {
        journalFlow.value = journalFlow.value + entry
        return entry.id
    }
    override suspend fun deleteJournalEntry(entry: JournalEntry) {
        journalFlow.value = journalFlow.value.filterNot { it.id == entry.id }
    }

    override fun getAllExpenses(): Flow<List<Expense>> = expensesFlow
    override fun getExpensesForMonth(monthPrefix: String): Flow<List<Expense>> =
        expensesFlow.map { list -> list.filter { it.date.startsWith(monthPrefix) } }
    override suspend fun addExpense(amount: Double, category: String, note: String, date: String): Long {
        val id = (expensesFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        expensesFlow.value = expensesFlow.value + Expense(id = id, amount = amount, category = category, note = note, date = date)
        return id
    }
    override suspend fun deleteExpense(expense: Expense) {
        expensesFlow.value = expensesFlow.value.filterNot { it.id == expense.id }
    }

    override fun getAllCountdowns(): Flow<List<Countdown>> = countdownsFlow
    override suspend fun addCountdown(title: String, targetDate: String, category: String): Long {
        val id = (countdownsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        countdownsFlow.value = countdownsFlow.value + Countdown(id = id, title = title, targetDate = targetDate, category = category)
        return id
    }
    override suspend fun deleteCountdown(countdown: Countdown) {
        countdownsFlow.value = countdownsFlow.value.filterNot { it.id == countdown.id }
    }

    override fun getAllTimetableBlocks(): Flow<List<TimetableBlock>> = timetableFlow
    override fun getBlocksForDay(dayOfWeek: Int): Flow<List<TimetableBlock>> =
        timetableFlow.map { list -> list.filter { it.dayOfWeek == dayOfWeek } }
    override suspend fun addTimetableBlock(block: TimetableBlock): Long {
        timetableFlow.value = timetableFlow.value + block
        return block.id
    }
    override suspend fun deleteTimetableBlock(block: TimetableBlock) {
        timetableFlow.value = timetableFlow.value.filterNot { it.id == block.id }
    }

    override fun getAllChecklists(): Flow<List<Checklist>> = checklistsFlow
    override suspend fun saveChecklist(checklist: Checklist): Long {
        checklistsFlow.value = checklistsFlow.value + checklist
        return checklist.id
    }
    override suspend fun deleteChecklist(checklist: Checklist) {
        checklistsFlow.value = checklistsFlow.value.filterNot { it.id == checklist.id }
    }

    override fun getAllFocusSessions(): Flow<List<FocusSession>> = focusFlow
    override suspend fun recordFocusSession(durationMinutes: Int, tag: String): Long {
        val id = (focusFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        focusFlow.value = focusFlow.value + FocusSession(id = id, durationMinutes = durationMinutes, tag = tag)
        return id
    }

    override fun getAllAppLimits(): Flow<List<AppLimit>> = limitsFlow
    override suspend fun saveAppLimit(limit: AppLimit) {
        limitsFlow.value = limitsFlow.value.filterNot { it.packageName == limit.packageName } + limit
    }
    override suspend fun deleteAppLimit(packageName: String) {
        limitsFlow.value = limitsFlow.value.filterNot { it.packageName == packageName }
    }
}

private class FakeTaskRepository : TaskRepository {
    private val tasksFlow = MutableStateFlow<List<Task>>(emptyList())
    override val allTasks: Flow<List<Task>> = tasksFlow

    fun setTasks(tasks: List<Task>) {
        tasksFlow.value = tasks
    }

    override suspend fun getTaskById(id: Long): Task? = tasksFlow.value.find { it.id == id }

    override suspend fun addTask(
        title: String,
        notes: String,
        dueTime: Long?,
        priority: Int,
        category: String,
        subtasksJson: String,
        recurringType: String,
        recurringDays: Int
    ): Long {
        val newId = (tasksFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        val newTask = Task(
            id = newId,
            title = title,
            notes = notes,
            dueTime = dueTime,
            priority = priority,
            category = category,
            subtasksJson = subtasksJson,
            recurringType = recurringType,
            recurringDays = recurringDays
        )
        tasksFlow.value = tasksFlow.value + newTask
        return newId
    }

    override suspend fun updateTask(task: Task) {
        tasksFlow.value = tasksFlow.value.map { if (it.id == task.id) task else it }
    }

    override suspend fun deleteTask(task: Task) {
        tasksFlow.value = tasksFlow.value.filterNot { it.id == task.id }
    }

    override suspend fun toggleTaskDone(task: Task) {
        tasksFlow.value = tasksFlow.value.map {
            if (it.id == task.id) it.copy(isDone = !it.isDone) else it
        }
    }
}
