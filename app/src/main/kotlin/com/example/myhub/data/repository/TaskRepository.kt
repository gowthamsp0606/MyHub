package com.example.myhub.data.repository

import android.content.Context
import com.example.myhub.data.database.TaskDao
import com.example.myhub.data.model.Task
import com.example.myhub.reminder.AlarmScheduler
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    val allTasks: Flow<List<Task>>

    suspend fun getTaskById(id: Long): Task?
    suspend fun addTask(title: String, notes: String, dueTime: Long?): Long
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(task: Task)
    suspend fun toggleTaskDone(task: Task)
}

class DefaultTaskRepository(
    private val taskDao: TaskDao,
    private val context: Context
) : TaskRepository {

    override val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    override suspend fun getTaskById(id: Long): Task? {
        return taskDao.getTaskById(id)
    }

    override suspend fun addTask(title: String, notes: String, dueTime: Long?): Long {
        val task = Task(
            title = title.trim(),
            notes = notes.trim(),
            dueTime = dueTime,
            isDone = false
        )
        val taskId = taskDao.insertTask(task)
        val createdTask = task.copy(id = taskId)

        if (dueTime != null) {
            AlarmScheduler.scheduleReminder(context, createdTask)
        }
        return taskId
    }

    override suspend fun updateTask(task: Task) {
        val updated = task.copy(
            title = task.title.trim(),
            notes = task.notes.trim()
        )
        taskDao.updateTask(updated)

        if (updated.isDone || updated.dueTime == null) {
            AlarmScheduler.cancelReminder(context, updated.id)
        } else {
            AlarmScheduler.scheduleReminder(context, updated)
        }
    }

    override suspend fun deleteTask(task: Task) {
        AlarmScheduler.cancelReminder(context, task.id)
        taskDao.deleteTask(task)
    }

    override suspend fun toggleTaskDone(task: Task) {
        val newDoneState = !task.isDone
        val updated = task.copy(isDone = newDoneState)
        taskDao.updateTask(updated)

        if (newDoneState) {
            AlarmScheduler.cancelReminder(context, task.id)
        } else {
            if (task.dueTime != null && task.dueTime > System.currentTimeMillis()) {
                AlarmScheduler.scheduleReminder(context, updated)
            }
        }
    }
}
