package com.gowth.myhub.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exercises",
    indices = [
        Index(value = ["name"]),
        Index(value = ["muscleGroup"])
    ]
)
data class Exercise(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val muscleGroup: String, // Chest, Back, Shoulders, Legs, Arms, Core, Full Body
    val equipment: String, // Barbell, Dumbbell, Cable, Machine, Bodyweight, Kettlebell
    val isCustom: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "routine_exercises",
    indices = [
        Index(value = ["routineId"]),
        Index(value = ["exerciseId"])
    ]
)
data class RoutineExercise(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val routineId: Long,
    val exerciseId: Long,
    val orderIndex: Int,
    val targetSets: Int = 3,
    val targetReps: String = "8-12"
)

@Entity(
    tableName = "workouts",
    indices = [Index(value = ["startTime"])]
)
data class Workout(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val routineId: Long? = null,
    val title: String,
    val startTime: Long,
    val endTime: Long? = null,
    val notes: String = "",
    val durationSeconds: Long = 0L
)

@Entity(
    tableName = "workout_sets",
    indices = [
        Index(value = ["workoutId"]),
        Index(value = ["exerciseId"])
    ]
)
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val workoutId: Long,
    val exerciseId: Long,
    val setNumber: Int,
    val weightKg: Float,
    val reps: Int,
    val isWarmup: Boolean = false,
    val rpe: Float? = null,
    val isCompleted: Boolean = false,
    val supersetId: String? = null, // e.g. "A", "B"
    val completedAt: Long? = null
)

@Entity(
    tableName = "body_metrics",
    indices = [Index(value = ["date"], unique = true)]
)
data class BodyMetric(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // "YYYY-MM-DD"
    val weightKg: Float,
    val bodyFatPercent: Float? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
