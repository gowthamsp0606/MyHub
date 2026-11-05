package com.gowth.myhub.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val notes: String = "",
    val dueTime: Long? = null,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val priority: Int = 1, // 0 = Low, 1 = Medium, 2 = High
    val category: String = "General",
    val subtasksJson: String = "[]",
    val recurringType: String = "NONE", // NONE, DAILY, WEEKLY, MONTHLY
    val recurringDays: Int = 0 // Bitmask for weekly: Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64
)
