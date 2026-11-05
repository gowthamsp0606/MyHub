package com.gowth.myhub.data.repository

import com.gowth.myhub.data.database.NoteDao
import com.gowth.myhub.data.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    val allNotes: Flow<List<Note>>
    val notesCount: Flow<Int>
    fun searchNotes(query: String): Flow<List<Note>>
    suspend fun getNoteById(id: Long): Note?
    suspend fun insertNote(note: Note): Long
    suspend fun updateNote(note: Note)
    suspend fun deleteNote(note: Note)
    suspend fun togglePin(note: Note)
}

class DefaultNoteRepository(
    private val noteDao: NoteDao
) : NoteRepository {
    override val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    override val notesCount: Flow<Int> = noteDao.getNotesCount()

    override fun searchNotes(query: String): Flow<List<Note>> =
        if (query.isBlank()) noteDao.getAllNotes() else noteDao.searchNotes(query)

    override suspend fun getNoteById(id: Long): Note? = noteDao.getNoteById(id)

    override suspend fun insertNote(note: Note): Long = noteDao.insertNote(note)

    override suspend fun updateNote(note: Note) = noteDao.updateNote(note)

    override suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)

    override suspend fun togglePin(note: Note) {
        noteDao.setPinned(note.id, !note.isPinned)
    }
}
