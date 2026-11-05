package com.gowth.myhub.ui.tasks

import com.gowth.myhub.data.model.Task
import com.gowth.myhub.data.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
class TasksViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeTaskRepository
    private lateinit var viewModel: TasksViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeTaskRepository()
        viewModel = TasksViewModel(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_reflectsInitialTasks() = runTest {
        val initialTask = Task(id = 1, title = "Initial Task", isDone = false)
        fakeRepository.setTasks(listOf(initialTask))
        advanceUntilIdle()

        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(1, state.tasks.size)
        assertEquals("Initial Task", state.tasks[0].title)
        assertEquals(1, state.totalCount)
        assertEquals(1, state.pendingCount)
        assertEquals(0, state.completedCount)
    }

    @Test
    fun filter_filtersTasksCorrectly() = runTest {
        val pendingTask = Task(id = 1, title = "Task 1", isDone = false)
        val completedTask = Task(id = 2, title = "Task 2", isDone = true)
        fakeRepository.setTasks(listOf(pendingTask, completedTask))
        advanceUntilIdle()

        viewModel.setFilter(TaskFilter.PENDING)
        advanceUntilIdle()
        var state = viewModel.uiState.first { it.selectedFilter == TaskFilter.PENDING }
        assertEquals(1, state.tasks.size)
        assertEquals(1L, state.tasks[0].id)

        viewModel.setFilter(TaskFilter.COMPLETED)
        advanceUntilIdle()
        state = viewModel.uiState.first { it.selectedFilter == TaskFilter.COMPLETED }
        assertEquals(1, state.tasks.size)
        assertEquals(2L, state.tasks[0].id)
    }

    @Test
    fun addTask_callsRepository() = runTest {
        viewModel.addTask("Buy Groceries", "Milk, Eggs", null)
        advanceUntilIdle()

        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(1, state.tasks.size)
        assertEquals("Buy Groceries", state.tasks[0].title)
    }

    @Test
    fun toggleTaskDone_togglesState() = runTest {
        val task = Task(id = 1, title = "Workout", isDone = false)
        fakeRepository.setTasks(listOf(task))
        advanceUntilIdle()

        viewModel.toggleTaskDone(task)
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.completedCount == 1 }
        assertTrue(state.tasks[0].isDone)
    }

    @Test
    fun deleteTask_removesTask() = runTest {
        val task = Task(id = 1, title = "Trash", isDone = false)
        fakeRepository.setTasks(listOf(task))
        advanceUntilIdle()

        viewModel.deleteTask(task)
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.totalCount == 0 }
        assertTrue(state.tasks.isEmpty())
    }

    @Test
    fun updatePermissions_updatesUiState() = runTest {
        viewModel.updatePermissions(hasNotificationPermission = false, canScheduleExactAlarms = false)
        advanceUntilIdle()

        val state = viewModel.uiState.first { !it.hasNotificationPermission }
        assertFalse(state.hasNotificationPermission)
        assertFalse(state.canScheduleExactAlarms)
    }
}

private class FakeTaskRepository : TaskRepository {
    private val tasksFlow = MutableStateFlow<List<Task>>(emptyList())
    override val allTasks: Flow<List<Task>> = tasksFlow

    fun setTasks(tasks: List<Task>) {
        tasksFlow.value = tasks
    }

    override suspend fun getTaskById(id: Long): Task? {
        return tasksFlow.value.find { it.id == id }
    }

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
