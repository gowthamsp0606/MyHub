package com.gowth.myhub.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String = "check", // e.g. check, water, book, fitness, meditate, code, walk, sleep
    val color: Int = 0, // color tag index 0..5
    val scheduleDays: Int = 127, // bitmask: Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64 (127 = everyday)
    val reminderHour: Int? = null, // 0..23
    val reminderMinute: Int? = null, // 0..59
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_check_ins",
    indices = [Index(value = ["habitId", "date"], unique = true)]
)
data class HabitCheckIn(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val habitId: Long,
    val date: String, // "YYYY-MM-DD"
    val done: Boolean = true
)
