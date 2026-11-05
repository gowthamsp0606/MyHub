package com.gowth.myhub.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gowth.myhub.data.model.Habit
import com.gowth.myhub.data.model.HabitCheckIn
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    fun getAllHabits(): Flow<List<Habit>>

    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    suspend fun getAllHabitsSync(): List<Habit>

    @Query("SELECT * FROM habits")
    suspend fun getHabitsForTodaySync(): List<Habit>

    @Query("SELECT * FROM habits WHERE id = :id")
    fun getHabitById(id: Long): Flow<Habit?>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitByIdSync(id: Long): Habit?

    @Query("SELECT * FROM habits WHERE reminderHour IS NOT NULL AND reminderMinute IS NOT NULL")
    suspend fun getHabitsWithRemindersSync(): List<Habit>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit): Long

    @Update
    suspend fun updateHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitById(id: Long)

    @Query("SELECT * FROM habit_check_ins")
    fun getAllCheckIns(): Flow<List<HabitCheckIn>>

    @Query("SELECT * FROM habit_check_ins WHERE habitId = :habitId")
    fun getCheckInsForHabit(habitId: Long): Flow<List<HabitCheckIn>>

    @Query("SELECT * FROM habit_check_ins WHERE habitId = :habitId")
    suspend fun getCheckInsForHabitSync(habitId: Long): List<HabitCheckIn>

    @Query("SELECT * FROM habit_check_ins WHERE date = :date")
    fun getCheckInsForDate(date: String): Flow<List<HabitCheckIn>>

    @Query("SELECT * FROM habit_check_ins WHERE date = :date")
    suspend fun getCheckInsForDateSync(date: String): List<HabitCheckIn>

    @Query("SELECT * FROM habit_check_ins WHERE date BETWEEN :startDate AND :endDate")
    fun getCheckInsBetween(startDate: String, endDate: String): Flow<List<HabitCheckIn>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: HabitCheckIn): Long

    @Query("DELETE FROM habit_check_ins WHERE habitId = :habitId AND date = :date")
    suspend fun deleteCheckIn(habitId: Long, date: String)

    @Query("DELETE FROM habit_check_ins WHERE habitId = :habitId")
    suspend fun deleteCheckInsForHabit(habitId: Long)
}
