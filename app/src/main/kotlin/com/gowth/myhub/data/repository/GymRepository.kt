package com.gowth.myhub.data.repository

import android.content.Context
import com.gowth.myhub.data.database.GymDao
import com.gowth.myhub.data.model.BodyMetric
import com.gowth.myhub.data.model.Exercise
import com.gowth.myhub.data.model.Routine
import com.gowth.myhub.data.model.RoutineExercise
import com.gowth.myhub.data.model.Workout
import com.gowth.myhub.data.model.WorkoutSet
import com.gowth.myhub.reminder.RestTimerManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.json.JSONArray

interface GymRepository {
    val allExercises: Flow<List<Exercise>>
    val allRoutines: Flow<List<Routine>>
    val activeWorkout: Flow<Workout?>
    val completedWorkouts: Flow<List<Workout>>
    val allCompletedSets: Flow<List<WorkoutSet>>
    val allBodyMetrics: Flow<List<BodyMetric>>

    fun searchExercises(query: String, muscleGroup: String?): Flow<List<Exercise>>
    fun getSetsForWorkout(workoutId: Long): Flow<List<WorkoutSet>>
    fun getRoutineExercises(routineId: Long): Flow<List<RoutineExercise>>
    fun getSetsForExercise(exerciseId: Long): Flow<List<WorkoutSet>>

    suspend fun startWorkout(routineId: Long? = null, customTitle: String? = null): Long
    suspend fun saveSet(set: WorkoutSet)
    suspend fun addSetToExercise(workoutId: Long, exerciseId: Long, supersetId: String? = null): Long
    suspend fun deleteSet(set: WorkoutSet)
    suspend fun addExerciseToActiveWorkout(workoutId: Long, exerciseId: Long)
    suspend fun finishWorkout(workoutId: Long, durationSeconds: Long, notes: String = "")
    suspend fun cancelWorkout(workoutId: Long)

    suspend fun saveRoutine(routine: Routine, exercises: List<Pair<Long, Int>>)
    suspend fun deleteRoutine(routine: Routine)

    suspend fun addCustomExercise(name: String, muscleGroup: String, equipment: String): Long
    suspend fun addBodyMetric(metric: BodyMetric): Long
    suspend fun deleteBodyMetric(metric: BodyMetric)
}

class DefaultGymRepository(
    private val gymDao: GymDao,
    private val context: Context
) : GymRepository {

    override val allExercises: Flow<List<Exercise>> = gymDao.getAllExercises()
    override val allRoutines: Flow<List<Routine>> = gymDao.getAllRoutines()
    override val activeWorkout: Flow<Workout?> = gymDao.getActiveWorkout()
    override val completedWorkouts: Flow<List<Workout>> = gymDao.getCompletedWorkouts()
    override val allCompletedSets: Flow<List<WorkoutSet>> = gymDao.getAllCompletedSets()
    override val allBodyMetrics: Flow<List<BodyMetric>> = gymDao.getAllBodyMetrics()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                seedInitialDataIfNeeded()
            } catch (e: Throwable) {
                android.util.Log.e("GymRepository", "Error during gym data seeding", e)
            }
        }
    }

    private suspend fun seedInitialDataIfNeeded() {
        try {
            if (gymDao.getExerciseCount() == 0) {
                val jsonString = try {
                    context.assets.open("exercises.json").bufferedReader().use { it.readText() }
                } catch (e: Exception) {
                    android.util.Log.e("GymRepository", "Failed to open exercises.json from assets", e)
                    ""
                }

            if (jsonString.isNotBlank()) {
                val jsonArray = JSONArray(jsonString)
                val exercises = mutableListOf<Exercise>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    exercises.add(
                        Exercise(
                            name = obj.getString("name"),
                            muscleGroup = obj.getString("muscleGroup"),
                            equipment = obj.getString("equipment"),
                            isCustom = false
                        )
                    )
                }
                gymDao.insertExercises(exercises)
            }

            // Seed default routines: Push, Pull, Legs, Upper Body, Lower Body, Full Body
            val allEx = gymDao.getAllExercisesSync()
            if (allEx.isNotEmpty()) {
                fun findEx(name: String): Long = allEx.find { it.name.contains(name, ignoreCase = true) }?.id ?: allEx.first().id

                // 1. Push
                val pushId = gymDao.insertRoutine(Routine(name = "Push Day", notes = "Chest, Shoulders & Triceps focus"))
                gymDao.insertRoutineExercises(
                    listOf(
                        RoutineExercise(routineId = pushId, exerciseId = findEx("Barbell Bench Press"), orderIndex = 0, targetSets = 4, targetReps = "6-8"),
                        RoutineExercise(routineId = pushId, exerciseId = findEx("Overhead Press"), orderIndex = 1, targetSets = 3, targetReps = "8-10"),
                        RoutineExercise(routineId = pushId, exerciseId = findEx("Incline Dumbbell Press"), orderIndex = 2, targetSets = 3, targetReps = "8-12"),
                        RoutineExercise(routineId = pushId, exerciseId = findEx("Dumbbell Lateral Raise"), orderIndex = 3, targetSets = 4, targetReps = "12-15"),
                        RoutineExercise(routineId = pushId, exerciseId = findEx("Tricep Rope Pushdown"), orderIndex = 4, targetSets = 3, targetReps = "10-12")
                    )
                )

                // 2. Pull
                val pullId = gymDao.insertRoutine(Routine(name = "Pull Day", notes = "Back & Biceps focus"))
                gymDao.insertRoutineExercises(
                    listOf(
                        RoutineExercise(routineId = pullId, exerciseId = findEx("Barbell Deadlift"), orderIndex = 0, targetSets = 3, targetReps = "5"),
                        RoutineExercise(routineId = pullId, exerciseId = findEx("Barbell Bent-Over Row"), orderIndex = 1, targetSets = 4, targetReps = "8-10"),
                        RoutineExercise(routineId = pullId, exerciseId = findEx("Lat Pulldown"), orderIndex = 2, targetSets = 3, targetReps = "10-12"),
                        RoutineExercise(routineId = pullId, exerciseId = findEx("Face Pull"), orderIndex = 3, targetSets = 3, targetReps = "12-15"),
                        RoutineExercise(routineId = pullId, exerciseId = findEx("Barbell Bicep Curl"), orderIndex = 4, targetSets = 3, targetReps = "10-12")
                    )
                )

                // 3. Legs
                val legsId = gymDao.insertRoutine(Routine(name = "Leg Day", notes = "Quads, Hamstrings & Calves"))
                gymDao.insertRoutineExercises(
                    listOf(
                        RoutineExercise(routineId = legsId, exerciseId = findEx("Barbell Back Squat"), orderIndex = 0, targetSets = 4, targetReps = "6-8"),
                        RoutineExercise(routineId = legsId, exerciseId = findEx("Romanian Deadlift"), orderIndex = 1, targetSets = 3, targetReps = "8-10"),
                        RoutineExercise(routineId = legsId, exerciseId = findEx("Leg Press"), orderIndex = 2, targetSets = 3, targetReps = "10-12"),
                        RoutineExercise(routineId = legsId, exerciseId = findEx("Leg Extension"), orderIndex = 3, targetSets = 3, targetReps = "12-15"),
                        RoutineExercise(routineId = legsId, exerciseId = findEx("Standing Calf Raise"), orderIndex = 4, targetSets = 4, targetReps = "15-20")
                    )
                )

                // 4. Full Body
                val fullBodyId = gymDao.insertRoutine(Routine(name = "Full Body", notes = "Compound movements for full body stimulus"))
                gymDao.insertRoutineExercises(
                    listOf(
                        RoutineExercise(routineId = fullBodyId, exerciseId = findEx("Barbell Back Squat"), orderIndex = 0, targetSets = 3, targetReps = "8"),
                        RoutineExercise(routineId = fullBodyId, exerciseId = findEx("Barbell Bench Press"), orderIndex = 1, targetSets = 3, targetReps = "8"),
                        RoutineExercise(routineId = fullBodyId, exerciseId = findEx("Barbell Bent-Over Row"), orderIndex = 2, targetSets = 3, targetReps = "8"),
                        RoutineExercise(routineId = fullBodyId, exerciseId = findEx("Overhead Press"), orderIndex = 3, targetSets = 3, targetReps = "10")
                    )
                )
            }
        }
    } catch (e: Throwable) {
        android.util.Log.e("GymRepository", "Error inside seedInitialDataIfNeeded", e)
    }
}

    override fun searchExercises(query: String, muscleGroup: String?): Flow<List<Exercise>> {
        return gymDao.searchExercises(query.trim(), muscleGroup)
    }

    override fun getSetsForWorkout(workoutId: Long): Flow<List<WorkoutSet>> {
        return gymDao.getSetsForWorkout(workoutId)
    }

    override fun getRoutineExercises(routineId: Long): Flow<List<RoutineExercise>> {
        return gymDao.getRoutineExercises(routineId)
    }

    override fun getSetsForExercise(exerciseId: Long): Flow<List<WorkoutSet>> {
        return gymDao.getSetsForExercise(exerciseId)
    }

    override suspend fun startWorkout(routineId: Long?, customTitle: String?): Long {
        val existingActive = gymDao.getActiveWorkoutSync()
        if (existingActive != null) {
            return existingActive.id
        }

        val title = when {
            !customTitle.isNullOrBlank() -> customTitle
            routineId != null -> {
                val routine = gymDao.getRoutineByIdSync(routineId)
                routine?.name ?: "Workout"
            }
            else -> "Quick Workout"
        }

        val workoutId = gymDao.insertWorkout(
            Workout(
                routineId = routineId,
                title = title,
                startTime = System.currentTimeMillis()
            )
        )

        // Pre-fill sets if starting from a routine
        if (routineId != null) {
            val routineExercises = gymDao.getRoutineExercisesSync(routineId)
            var currentSetNum = 1
            for (re in routineExercises) {
                val lastSets = gymDao.getLastSessionSetsForExercise(re.exerciseId, workoutId)
                val targetSetsCount = re.targetSets.coerceAtLeast(1)

                for (s in 1..targetSetsCount) {
                    val prevSet = lastSets.getOrNull(s - 1)
                    gymDao.insertWorkoutSet(
                        WorkoutSet(
                            workoutId = workoutId,
                            exerciseId = re.exerciseId,
                            setNumber = currentSetNum++,
                            weightKg = prevSet?.weightKg ?: 20.0f,
                            reps = prevSet?.reps ?: 10,
                            isWarmup = false,
                            isCompleted = false
                        )
                    )
                }
            }
        }

        return workoutId
    }

    override suspend fun saveSet(set: WorkoutSet) {
        gymDao.updateWorkoutSet(set)
    }

    override suspend fun addSetToExercise(workoutId: Long, exerciseId: Long, supersetId: String?): Long {
        val existingSets = gymDao.getSetsForWorkoutSync(workoutId)
        val maxSetNum = existingSets.maxOfOrNull { it.setNumber } ?: 0
        val lastSets = gymDao.getLastSessionSetsForExercise(exerciseId, workoutId)
        val defaultWeight = lastSets.firstOrNull()?.weightKg ?: 20f
        val defaultReps = lastSets.firstOrNull()?.reps ?: 10

        return gymDao.insertWorkoutSet(
            WorkoutSet(
                workoutId = workoutId,
                exerciseId = exerciseId,
                setNumber = maxSetNum + 1,
                weightKg = defaultWeight,
                reps = defaultReps,
                isWarmup = false,
                isCompleted = false,
                supersetId = supersetId
            )
        )
    }

    override suspend fun addExerciseToActiveWorkout(workoutId: Long, exerciseId: Long) {
        val existingSets = gymDao.getSetsForWorkoutSync(workoutId)
        var maxSetNum = existingSets.maxOfOrNull { it.setNumber } ?: 0
        val lastSets = gymDao.getLastSessionSetsForExercise(exerciseId, workoutId)

        // Add 3 default sets
        for (i in 1..3) {
            val prev = lastSets.getOrNull(i - 1) ?: lastSets.firstOrNull()
            gymDao.insertWorkoutSet(
                WorkoutSet(
                    workoutId = workoutId,
                    exerciseId = exerciseId,
                    setNumber = ++maxSetNum,
                    weightKg = prev?.weightKg ?: 20f,
                    reps = prev?.reps ?: 10,
                    isWarmup = false,
                    isCompleted = false
                )
            )
        }
    }

    override suspend fun deleteSet(set: WorkoutSet) {
        gymDao.deleteWorkoutSet(set)
    }

    override suspend fun finishWorkout(workoutId: Long, durationSeconds: Long, notes: String) {
        val workout = gymDao.getWorkoutByIdSync(workoutId) ?: return
        gymDao.updateWorkout(
            workout.copy(
                endTime = System.currentTimeMillis(),
                durationSeconds = durationSeconds,
                notes = notes
            )
        )
        RestTimerManager.cancelRestTimer(context)
    }

    override suspend fun cancelWorkout(workoutId: Long) {
        gymDao.deleteSetsForWorkout(workoutId)
        val workout = gymDao.getWorkoutByIdSync(workoutId)
        if (workout != null) {
            gymDao.deleteWorkout(workout)
        }
        RestTimerManager.cancelRestTimer(context)
    }

    override suspend fun saveRoutine(routine: Routine, exercises: List<Pair<Long, Int>>) {
        val routineId = if (routine.id == 0L) {
            gymDao.insertRoutine(routine)
        } else {
            gymDao.updateRoutine(routine)
            routine.id
        }

        gymDao.deleteRoutineExercises(routineId)
        val routineExercises = exercises.mapIndexed { index, (exId, sets) ->
            RoutineExercise(
                routineId = routineId,
                exerciseId = exId,
                orderIndex = index,
                targetSets = sets,
                targetReps = "8-12"
            )
        }
        gymDao.insertRoutineExercises(routineExercises)
    }

    override suspend fun deleteRoutine(routine: Routine) {
        gymDao.deleteRoutineExercises(routine.id)
        gymDao.deleteRoutine(routine)
    }

    override suspend fun addCustomExercise(name: String, muscleGroup: String, equipment: String): Long {
        return gymDao.insertExercise(
            Exercise(
                name = name.trim(),
                muscleGroup = muscleGroup,
                equipment = equipment,
                isCustom = true
            )
        )
    }

    override suspend fun addBodyMetric(metric: BodyMetric): Long {
        return gymDao.insertBodyMetric(metric)
    }

    override suspend fun deleteBodyMetric(metric: BodyMetric) {
        gymDao.deleteBodyMetric(metric)
    }
}
