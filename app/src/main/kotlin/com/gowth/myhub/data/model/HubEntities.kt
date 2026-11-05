package com.gowth.myhub.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "water_logs",
    indices = [Index(value = ["date"])]
)
data class WaterLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amountMl: Int,
    val date: String, // "YYYY-MM-DD"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "mood_logs",
    indices = [Index(value = ["date"])]
)
data class MoodLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val rating: Int, // 1..5: 1=Awful, 2=Bad, 3=Okay, 4=Good, 5=Great
    val note: String = "",
    val date: String, // "YYYY-MM-DD"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val date: String, // "YYYY-MM-DD"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "expenses",
    indices = [Index(value = ["date"])]
)
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: String, // Food, Transport, Bills, Shopping, Health, Other
    val note: String = "",
    val date: String, // "YYYY-MM-DD"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "countdowns")
data class Countdown(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val targetDate: String, // "YYYY-MM-DD"
    val category: String = "General",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "timetable_blocks")
data class TimetableBlock(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val dayOfWeek: Int, // 1 = Monday .. 7 = Sunday
    val startTime: String, // "HH:mm"
    val endTime: String, // "HH:mm"
    val location: String = "",
    val color: Int = 0
)

@Entity(tableName = "checklists")
data class Checklist(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val itemsJson: String = "[]", // JSON array of items: [{"title":"Item","done":false}]
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val durationMinutes: Int,
    val tag: String = "Work",
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_limits")
data class AppLimit(
    @PrimaryKey
    val packageName: String,
    val limitMinutes: Int,
    val snoozeUntil: Long = 0L
)
