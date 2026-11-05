package com.gowth.myhub.data.repository

import android.content.Context
import com.gowth.myhub.data.database.HabitDao
import com.gowth.myhub.data.model.Habit
import com.gowth.myhub.data.model.HabitCheckIn
import com.gowth.myhub.reminder.AlarmScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

interface HabitRepository {
    val allHabits: Flow<List<Habit>>
    val allCheckIns: Flow<List<HabitCheckIn>>

    fun getCheckInsForHabit(habitId: Long): Flow<List<HabitCheckIn>>
    fun getCheckInsForDate(date: String): Flow<List<HabitCheckIn>>
    suspend fun getHabitById(habitId: Long): Habit?
    suspend fun addHabit(habit: Habit): Long
    suspend fun updateHabit(habit: Habit)
    suspend fun deleteHabit(habit: Habit)
    suspend fun toggleCheckIn(habitId: Long, date: String)
    suspend fun setCheckIn(habitId: Long, date: String, isDone: Boolean)
}

class DefaultHabitRepository(
    private val habitDao: HabitDao,
    private val context: Context
) : HabitRepository {

    override val allHabits: Flow<List<Habit>> = habitDao.getAllHabits()
    override val allCheckIns: Flow<List<HabitCheckIn>> = habitDao.getAllCheckIns()

    override fun getCheckInsForHabit(habitId: Long): Flow<List<HabitCheckIn>> {
        return habitDao.getCheckInsForHabit(habitId)
    }

    override fun getCheckInsForDate(date: String): Flow<List<HabitCheckIn>> {
        return habitDao.getCheckInsForDate(date)
    }

    override suspend fun getHabitById(habitId: Long): Habit? {
        return habitDao.getHabitByIdSync(habitId)
    }

    override suspend fun addHabit(habit: Habit): Long {
        val habitId = habitDao.insertHabit(habit)
        val created = habit.copy(id = habitId)
        if (created.reminderHour != null && created.reminderMinute != null) {
            AlarmScheduler.scheduleHabitReminder(context, created)
        }
        return habitId
    }

    override suspend fun updateHabit(habit: Habit) {
        habitDao.updateHabit(habit)
        if (habit.reminderHour != null && habit.reminderMinute != null) {
            AlarmScheduler.scheduleHabitReminder(context, habit)
        } else {
            AlarmScheduler.cancelHabitReminder(context, habit.id)
        }
    }

    override suspend fun deleteHabit(habit: Habit) {
        AlarmScheduler.cancelHabitReminder(context, habit.id)
        habitDao.deleteCheckInsForHabit(habit.id)
        habitDao.deleteHabit(habit)
    }

    override suspend fun toggleCheckIn(habitId: Long, date: String) {
        val checkIns = habitDao.getCheckInsForHabitSync(habitId)
        val exists = checkIns.any { it.date == date }
        if (exists) {
            habitDao.deleteCheckIn(habitId, date)
        } else {
            habitDao.insertCheckIn(
                HabitCheckIn(
                    habitId = habitId,
                    date = date,
                    done = true
                )
            )
        }
    }

    override suspend fun setCheckIn(habitId: Long, date: String, isDone: Boolean) {
        if (isDone) {
            habitDao.insertCheckIn(
                HabitCheckIn(
                    habitId = habitId,
                    date = date,
                    done = true
                )
            )
        } else {
            habitDao.deleteCheckIn(habitId, date)
        }
    }
}
