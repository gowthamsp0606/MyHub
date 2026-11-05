package com.gowth.myhub.ui.notes

import com.gowth.myhub.data.model.Note
import com.gowth.myhub.data.model.Task
import com.gowth.myhub.data.repository.NoteRepository
import com.gowth.myhub.data.repository.TaskRepository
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeNoteRepository: FakeNoteRepository
    private lateinit var fakeTaskRepository: FakeTaskRepository
    private lateinit var viewModel: NotesViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeNoteRepository = FakeNoteRepository()
        fakeTaskRepository = FakeTaskRepository()
        viewModel = NotesViewModel(fakeNoteRepository, fakeTaskRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_separatesPinnedAndOtherNotes() = runTest {
        val note1 = Note(id = 1, title = "Pinned Note", body = "Important", isPinned = true)
        val note2 = Note(id = 2, title = "Regular Note", body = "Just an idea", isPinned = false)

        fakeNoteRepository.setNotes(listOf(note1, note2))
        advanceUntilIdle()

        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(2, state.totalCount)
        assertEquals(1, state.pinnedNotes.size)
        assertEquals("Pinned Note", state.pinnedNotes[0].title)
        assertEquals(1, state.otherNotes.size)
        assertEquals("Regular Note", state.otherNotes[0].title)
    }

    @Test
    fun searchNotes_filtersByQuery() = runTest {
        val note1 = Note(id = 1, title = "Groceries", body = "Milk, Eggs")
        val note2 = Note(id = 2, title = "Work meeting", body = "Sprint planning")

        fakeNoteRepository.setNotes(listOf(note1, note2))
        advanceUntilIdle()

        viewModel.setSearchQuery("Groceries")
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.searchQuery == "Groceries" }
        assertEquals(1, state.notes.size)
        assertEquals("Groceries", state.notes[0].title)
    }

    @Test
    fun filterByColorTag_filtersCorrectly() = runTest {
        val note1 = Note(id = 1, title = "Teal Note", body = "Body", colorTag = 2)
        val note2 = Note(id = 2, title = "Amber Note", body = "Body", colorTag = 3)

        fakeNoteRepository.setNotes(listOf(note1, note2))
        advanceUntilIdle()

        viewModel.setColorTag(2)
        advanceUntilIdle()

        val state = viewModel.uiState.first { it.selectedColorTag == 2 }
        assertEquals(1, state.notes.size)
        assertEquals(2, state.notes[0].colorTag)
    }

    @Test
    fun deleteAndUndo_restoresNote() = runTest {
        val note = Note(id = 1, title = "To Delete", body = "Body")
        fakeNoteRepository.setNotes(listOf(note))
        advanceUntilIdle()

        // Wait for initial emission
        val initial = viewModel.uiState.first { !it.isLoading && it.totalCount == 1 }
        assertEquals(1, initial.totalCount)

        viewModel.deleteNote(note)
        advanceUntilIdle()

        val afterDelete = viewModel.uiState.first { it.totalCount == 0 && it.lastDeletedNote != null }
        assertEquals(0, afterDelete.notes.size)
        assertNotNull(afterDelete.lastDeletedNote)

        viewModel.undoDelete()
        advanceUntilIdle()

        val afterUndo = viewModel.uiState.first { it.totalCount == 1 && it.lastDeletedNote == null }
        assertEquals(1, afterUndo.notes.size)
    }

    @Test
    fun convertNoteToTask_addsTaskToTaskRepository() = runTest {
        val note = Note(id = 1, title = "Buy Protein Powder", body = "Chocolate flavor")
        viewModel.convertNoteToTask(note, dueTime = 123456789L)
        advanceUntilIdle()

        val tasks = fakeTaskRepository.allTasks.first()
        assertEquals(1, tasks.size)
        assertEquals("Buy Protein Powder", tasks[0].title)
        assertEquals("Chocolate flavor", tasks[0].notes)
        assertEquals(123456789L, tasks[0].dueTime)
    }
}

class FakeNoteRepository : NoteRepository {
    private val notesFlow = MutableStateFlow<List<Note>>(emptyList())
    override val allNotes: Flow<List<Note>> = notesFlow
    override val notesCount: Flow<Int> = notesFlow.map { it.size }

    fun setNotes(notes: List<Note>) {
        notesFlow.value = notes
    }

    override fun searchNotes(query: String): Flow<List<Note>> {
        return notesFlow.map { list ->
            if (query.isBlank()) list
            else list.filter { it.title.contains(query, ignoreCase = true) || it.body.contains(query, ignoreCase = true) }
        }
    }

    override suspend fun getNoteById(id: Long): Note? = notesFlow.value.find { it.id == id }

    override suspend fun insertNote(note: Note): Long {
        val newId = if (note.id == 0L) (notesFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L else note.id
        val newNote = note.copy(id = newId)
        notesFlow.value = notesFlow.value.filterNot { it.id == newId } + newNote
        return newId
    }

    override suspend fun updateNote(note: Note) {
        notesFlow.value = notesFlow.value.map { if (it.id == note.id) note else it }
    }

    override suspend fun deleteNote(note: Note) {
        notesFlow.value = notesFlow.value.filterNot { it.id == note.id }
    }

    override suspend fun togglePin(note: Note) {
        notesFlow.value = notesFlow.value.map {
            if (it.id == note.id) it.copy(isPinned = !it.isPinned) else it
        }
    }
}

class FakeTaskRepository : TaskRepository {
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
