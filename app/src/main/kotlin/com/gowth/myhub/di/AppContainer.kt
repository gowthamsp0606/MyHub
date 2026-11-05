package com.gowth.myhub.di

import android.content.Context
import com.gowth.myhub.data.database.AppDatabase
import com.gowth.myhub.data.preferences.UserPreferencesRepository
import com.gowth.myhub.data.repository.DefaultGymRepository
import com.gowth.myhub.data.repository.DefaultHabitRepository
import com.gowth.myhub.data.repository.DefaultLifeHubRepository
import com.gowth.myhub.data.repository.DefaultNoteRepository
import com.gowth.myhub.data.repository.DefaultTaskRepository
import com.gowth.myhub.data.repository.GymRepository
import com.gowth.myhub.data.repository.HabitRepository
import com.gowth.myhub.data.repository.LifeHubRepository
import com.gowth.myhub.data.repository.NoteRepository
import com.gowth.myhub.data.repository.TaskRepository

interface AppContainer {
    val taskRepository: TaskRepository
    val noteRepository: NoteRepository
    val habitRepository: HabitRepository
    val gymRepository: GymRepository
    val lifeHubRepository: LifeHubRepository
    val userPreferencesRepository: UserPreferencesRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    override val taskRepository: TaskRepository by lazy {
        DefaultTaskRepository(database.taskDao(), context)
    }

    override val noteRepository: NoteRepository by lazy {
        DefaultNoteRepository(database.noteDao())
    }

    override val habitRepository: HabitRepository by lazy {
        DefaultHabitRepository(database.habitDao(), context)
    }

    override val gymRepository: GymRepository by lazy {
        DefaultGymRepository(database.gymDao(), context)
    }

    override val lifeHubRepository: LifeHubRepository by lazy {
        DefaultLifeHubRepository(database.lifeHubDao())
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context)
    }
}
