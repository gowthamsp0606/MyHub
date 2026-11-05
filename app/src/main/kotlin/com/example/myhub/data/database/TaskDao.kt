package com.example.myhub.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.myhub.data.model.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY isDone ASC, CASE WHEN dueTime IS NULL THEN 1 ELSE 0 END, dueTime ASC, createdAt DESC")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE isDone = 0 AND dueTime IS NOT NULL AND dueTime > :currentTime ORDER BY dueTime ASC")
    suspend fun getPendingTasksWithDueTime(currentTime: Long): List<Task>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Long): Task?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    @Query("UPDATE tasks SET isDone = :isDone WHERE id = :id")
    suspend fun setTaskDone(id: Long, isDone: Boolean)

    @Query("UPDATE tasks SET dueTime = :dueTime, isDone = 0 WHERE id = :id")
    suspend fun updateDueTime(id: Long, dueTime: Long?)
}
