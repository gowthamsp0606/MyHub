package com.gowth.myhub.ui.today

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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar

import com.gowth.myhub.ui.notes.FakeNoteRepository

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeTaskRepository: FakeTaskRepository
    private lateinit var fakeNoteRepository: FakeNoteRepository
    private lateinit var viewModel: TodayViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeTaskRepository = FakeTaskRepository()
        fakeNoteRepository = FakeNoteRepository()
        viewModel = TodayViewModel(fakeTaskRepository, fakeNoteRepository)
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
}

private class FakeTaskRepository : TaskRepository {
    private val tasksFlow = MutableStateFlow<List<Task>>(emptyList())
    override val allTasks: Flow<List<Task>> = tasksFlow

    fun setTasks(tasks: List<Task>) {
        tasksFlow.value = tasks
    }

    override suspend fun getTaskById(id: Long): Task? = tasksFlow.value.find { it.id == id }

    override suspend fun addTask(title: String, notes: String, dueTime: Long?): Long {
        val newId = (tasksFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        val newTask = Task(id = newId, title = title, notes = notes, dueTime = dueTime)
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
