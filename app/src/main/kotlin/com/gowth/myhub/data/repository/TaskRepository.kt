package com.gowth.myhub.data.repository

import android.content.Context
import com.gowth.myhub.data.database.TaskDao
import com.gowth.myhub.data.model.Task
import com.gowth.myhub.reminder.AlarmScheduler
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

interface TaskRepository {
    val allTasks: Flow<List<Task>>

    suspend fun getTaskById(id: Long): Task?
    suspend fun addTask(
        title: String,
        notes: String = "",
        dueTime: Long? = null,
        priority: Int = 1,
        category: String = "General",
        subtasksJson: String = "[]",
        recurringType: String = "NONE",
        recurringDays: Int = 0
    ): Long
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
        val task = Task(
            title = title.trim(),
            notes = notes.trim(),
            dueTime = dueTime,
            isDone = false,
            priority = priority,
            category = category,
            subtasksJson = subtasksJson,
            recurringType = recurringType,
            recurringDays = recurringDays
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

            // Auto-schedule next occurrence for recurring tasks
            if (task.recurringType != "NONE" && task.dueTime != null) {
                val nextDue = calculateNextDueTime(task.dueTime, task.recurringType)
                val nextTask = task.copy(
                    id = 0,
                    isDone = false,
                    dueTime = nextDue,
                    createdAt = System.currentTimeMillis()
                )
                val newId = taskDao.insertTask(nextTask)
                AlarmScheduler.scheduleReminder(context, nextTask.copy(id = newId))
            }
        } else {
            if (task.dueTime != null && task.dueTime > System.currentTimeMillis()) {
                AlarmScheduler.scheduleReminder(context, updated)
            }
        }
    }

    private fun calculateNextDueTime(currentDue: Long, recurringType: String): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = currentDue }
        when (recurringType.uppercase()) {
            "DAILY" -> cal.add(Calendar.DAY_OF_YEAR, 1)
            "WEEKLY" -> cal.add(Calendar.WEEK_OF_YEAR, 1)
            "MONTHLY" -> cal.add(Calendar.MONTH, 1)
            else -> cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }
}
