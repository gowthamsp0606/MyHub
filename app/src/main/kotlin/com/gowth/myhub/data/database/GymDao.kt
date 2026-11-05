package com.gowth.myhub.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gowth.myhub.data.model.BodyMetric
import com.gowth.myhub.data.model.Exercise
import com.gowth.myhub.data.model.Routine
import com.gowth.myhub.data.model.RoutineExercise
import com.gowth.myhub.data.model.Workout
import com.gowth.myhub.data.model.WorkoutSet
import kotlinx.coroutines.flow.Flow

@Dao
interface GymDao {

    // --- Exercises ---
    @Query("SELECT * FROM exercises ORDER BY name ASC")
    fun getAllExercises(): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    suspend fun getAllExercisesSync(): List<Exercise>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun getExerciseCount(): Int

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun getExerciseById(id: Long): Flow<Exercise?>

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getExerciseByIdSync(id: Long): Exercise?

    @Query("""
        SELECT * FROM exercises 
        WHERE (:query = '' OR name LIKE '%' || :query || '%')
        AND (:muscleGroup IS NULL OR :muscleGroup = 'All' OR muscleGroup = :muscleGroup)
        ORDER BY name ASC
    """)
    fun searchExercises(query: String, muscleGroup: String?): Flow<List<Exercise>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: Exercise): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<Exercise>)

    @Delete
    suspend fun deleteExercise(exercise: Exercise)

    // --- Routines ---
    @Query("SELECT * FROM routines ORDER BY createdAt ASC")
    fun getAllRoutines(): Flow<List<Routine>>

    @Query("SELECT * FROM routines ORDER BY createdAt ASC")
    suspend fun getAllRoutinesSync(): List<Routine>

    @Query("SELECT * FROM routines WHERE id = :id")
    fun getRoutineById(id: Long): Flow<Routine?>

    @Query("SELECT * FROM routines WHERE id = :id")
    suspend fun getRoutineByIdSync(id: Long): Routine?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: Routine): Long

    @Update
    suspend fun updateRoutine(routine: Routine)

    @Delete
    suspend fun deleteRoutine(routine: Routine)

    // --- Routine Exercises ---
    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY orderIndex ASC")
    fun getRoutineExercises(routineId: Long): Flow<List<RoutineExercise>>

    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY orderIndex ASC")
    suspend fun getRoutineExercisesSync(routineId: Long): List<RoutineExercise>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercises(exercises: List<RoutineExercise>)

    @Query("DELETE FROM routine_exercises WHERE routineId = :routineId")
    suspend fun deleteRoutineExercises(routineId: Long)

    // --- Workouts ---
    @Query("SELECT * FROM workouts WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    fun getActiveWorkout(): Flow<Workout?>

    @Query("SELECT * FROM workouts WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    suspend fun getActiveWorkoutSync(): Workout?

    @Query("SELECT * FROM workouts WHERE endTime IS NOT NULL ORDER BY startTime DESC")
    fun getCompletedWorkouts(): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE id = :id")
    fun getWorkoutById(id: Long): Flow<Workout?>

    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun getWorkoutByIdSync(id: Long): Workout?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: Workout): Long

    @Update
    suspend fun updateWorkout(workout: Workout)

    @Delete
    suspend fun deleteWorkout(workout: Workout)

    // --- Workout Sets ---
    @Query("SELECT * FROM workout_sets WHERE workoutId = :workoutId ORDER BY setNumber ASC")
    fun getSetsForWorkout(workoutId: Long): Flow<List<WorkoutSet>>

    @Query("SELECT * FROM workout_sets WHERE workoutId = :workoutId ORDER BY setNumber ASC")
    suspend fun getSetsForWorkoutSync(workoutId: Long): List<WorkoutSet>

    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId AND isCompleted = 1 ORDER BY completedAt DESC")
    fun getSetsForExercise(exerciseId: Long): Flow<List<WorkoutSet>>

    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId AND isCompleted = 1 ORDER BY completedAt DESC")
    suspend fun getSetsForExerciseSync(exerciseId: Long): List<WorkoutSet>

    @Query("SELECT * FROM workout_sets WHERE isCompleted = 1")
    fun getAllCompletedSets(): Flow<List<WorkoutSet>>

    @Query("""
        SELECT * FROM workout_sets 
        WHERE exerciseId = :exerciseId 
        AND workoutId != :currentWorkoutId 
        AND isCompleted = 1 
        ORDER BY completedAt DESC 
        LIMIT 10
    """)
    suspend fun getLastSessionSetsForExercise(exerciseId: Long, currentWorkoutId: Long): List<WorkoutSet>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSet(set: WorkoutSet): Long

    @Update
    suspend fun updateWorkoutSet(set: WorkoutSet)

    @Delete
    suspend fun deleteWorkoutSet(set: WorkoutSet)

    @Query("DELETE FROM workout_sets WHERE id = :id")
    suspend fun deleteWorkoutSetById(id: Long)

    @Query("DELETE FROM workout_sets WHERE workoutId = :workoutId")
    suspend fun deleteSetsForWorkout(workoutId: Long)

    // --- Body Metrics ---
    @Query("SELECT * FROM body_metrics ORDER BY date DESC")
    fun getAllBodyMetrics(): Flow<List<BodyMetric>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBodyMetric(bodyMetric: BodyMetric): Long

    @Delete
    suspend fun deleteBodyMetric(bodyMetric: BodyMetric)
}
