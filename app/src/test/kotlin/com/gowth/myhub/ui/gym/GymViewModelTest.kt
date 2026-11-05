package com.gowth.myhub.ui.gym

import com.gowth.myhub.data.model.BodyMetric
import com.gowth.myhub.data.model.Exercise
import com.gowth.myhub.data.model.Routine
import com.gowth.myhub.data.model.RoutineExercise
import com.gowth.myhub.data.model.Workout
import com.gowth.myhub.data.model.WorkoutSet
import com.gowth.myhub.data.repository.GymRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeGymRepository : GymRepository {
    val exercisesFlow = MutableStateFlow<List<Exercise>>(
        listOf(
            Exercise(id = 1, name = "Barbell Bench Press", muscleGroup = "Chest", equipment = "Barbell"),
            Exercise(id = 2, name = "Barbell Back Squat", muscleGroup = "Legs", equipment = "Barbell"),
            Exercise(id = 3, name = "Barbell Deadlift", muscleGroup = "Back", equipment = "Barbell")
        )
    )
    val routinesFlow = MutableStateFlow<List<Routine>>(
        listOf(
            Routine(id = 1, name = "Push Day", notes = "Chest & Shoulders")
        )
    )
    val activeWorkoutFlow = MutableStateFlow<Workout?>(null)
    val completedWorkoutsFlow = MutableStateFlow<List<Workout>>(emptyList())
    val setsFlow = MutableStateFlow<List<WorkoutSet>>(emptyList())
    val bodyMetricsFlow = MutableStateFlow<List<BodyMetric>>(emptyList())

    override val allExercises: Flow<List<Exercise>> = exercisesFlow
    override val allRoutines: Flow<List<Routine>> = routinesFlow
    override val activeWorkout: Flow<Workout?> = activeWorkoutFlow
    override val completedWorkouts: Flow<List<Workout>> = completedWorkoutsFlow
    override val allCompletedSets: Flow<List<WorkoutSet>> = setsFlow.map { list -> list.filter { it.isCompleted } }
    override val allBodyMetrics: Flow<List<BodyMetric>> = bodyMetricsFlow

    override fun searchExercises(query: String, muscleGroup: String?): Flow<List<Exercise>> {
        return exercisesFlow.map { list ->
            list.filter {
                (query.isBlank() || it.name.contains(query, true)) &&
                        (muscleGroup == null || muscleGroup == "All" || it.muscleGroup.equals(muscleGroup, true))
            }
        }
    }

    override fun getSetsForWorkout(workoutId: Long): Flow<List<WorkoutSet>> {
        return setsFlow.map { list -> list.filter { it.workoutId == workoutId } }
    }

    override fun getRoutineExercises(routineId: Long): Flow<List<RoutineExercise>> {
        return MutableStateFlow(
            listOf(
                RoutineExercise(id = 1, routineId = routineId, exerciseId = 1, orderIndex = 0, targetSets = 3, targetReps = "8")
            )
        )
    }

    override fun getSetsForExercise(exerciseId: Long): Flow<List<WorkoutSet>> {
        return setsFlow.map { list -> list.filter { it.exerciseId == exerciseId } }
    }

    override suspend fun startWorkout(routineId: Long?, customTitle: String?): Long {
        val workout = Workout(
            id = 101L,
            routineId = routineId,
            title = customTitle ?: "Test Workout",
            startTime = System.currentTimeMillis()
        )
        activeWorkoutFlow.value = workout

        val initialSet = WorkoutSet(
            id = 1L,
            workoutId = 101L,
            exerciseId = 1L,
            setNumber = 1,
            weightKg = 80f,
            reps = 8,
            isCompleted = false
        )
        setsFlow.value = listOf(initialSet)
        return 101L
    }

    override suspend fun saveSet(set: WorkoutSet) {
        setsFlow.value = setsFlow.value.map { if (it.id == set.id) set else it }
    }

    override suspend fun addSetToExercise(workoutId: Long, exerciseId: Long, supersetId: String?): Long {
        val newId = (setsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        val maxSetNum = setsFlow.value.filter { it.workoutId == workoutId }.maxOfOrNull { it.setNumber } ?: 0
        val newSet = WorkoutSet(
            id = newId,
            workoutId = workoutId,
            exerciseId = exerciseId,
            setNumber = maxSetNum + 1,
            weightKg = 80f,
            reps = 8,
            isCompleted = false,
            supersetId = supersetId
        )
        setsFlow.value = setsFlow.value + newSet
        return newId
    }

    override suspend fun addExerciseToActiveWorkout(workoutId: Long, exerciseId: Long) {
        val newId = (setsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        val newSet = WorkoutSet(
            id = newId,
            workoutId = workoutId,
            exerciseId = exerciseId,
            setNumber = 1,
            weightKg = 60f,
            reps = 10,
            isCompleted = false
        )
        setsFlow.value = setsFlow.value + newSet
    }

    override suspend fun deleteSet(set: WorkoutSet) {
        setsFlow.value = setsFlow.value.filterNot { it.id == set.id }
    }

    override suspend fun finishWorkout(workoutId: Long, durationSeconds: Long, notes: String) {
        val active = activeWorkoutFlow.value ?: return
        val completed = active.copy(endTime = System.currentTimeMillis(), durationSeconds = durationSeconds, notes = notes)
        completedWorkoutsFlow.value = completedWorkoutsFlow.value + completed
        activeWorkoutFlow.value = null
    }

    override suspend fun cancelWorkout(workoutId: Long) {
        setsFlow.value = setsFlow.value.filterNot { it.workoutId == workoutId }
        activeWorkoutFlow.value = null
    }

    override suspend fun saveRoutine(routine: Routine, exercises: List<Pair<Long, Int>>) {
        val id = if (routine.id == 0L) 99L else routine.id
        routinesFlow.value = routinesFlow.value + routine.copy(id = id)
    }

    override suspend fun deleteRoutine(routine: Routine) {
        routinesFlow.value = routinesFlow.value.filterNot { it.id == routine.id }
    }

    override suspend fun addCustomExercise(name: String, muscleGroup: String, equipment: String): Long {
        val id = (exercisesFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        exercisesFlow.value = exercisesFlow.value + Exercise(id = id, name = name, muscleGroup = muscleGroup, equipment = equipment, isCustom = true)
        return id
    }

    override suspend fun addBodyMetric(metric: BodyMetric): Long {
        val id = (bodyMetricsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        bodyMetricsFlow.value = bodyMetricsFlow.value + metric.copy(id = id)
        return id
    }

    override suspend fun deleteBodyMetric(metric: BodyMetric) {
        bodyMetricsFlow.value = bodyMetricsFlow.value.filterNot { it.id == metric.id }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class GymViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeGymRepository: FakeGymRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeGymRepository = FakeGymRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun startWorkout_andLogSet_andFinish() = runTest {
        val initialActive = fakeGymRepository.activeWorkout.first()
        assertNull(initialActive)

        // Start workout
        fakeGymRepository.startWorkout(customTitle = "Chest Hypertrophy")
        val active = fakeGymRepository.activeWorkout.first()
        assertNotNull(active)
        assertEquals("Chest Hypertrophy", active?.title)

        // Add a set
        val setsBefore = fakeGymRepository.getSetsForWorkout(101L).first()
        assertEquals(1, setsBefore.size)

        fakeGymRepository.addSetToExercise(101L, 1L)
        val setsAfter = fakeGymRepository.getSetsForWorkout(101L).first()
        assertEquals(2, setsAfter.size)

        // Mark set completed
        val setToComplete = setsAfter[0].copy(isCompleted = true, weightKg = 100f, reps = 5)
        fakeGymRepository.saveSet(setToComplete)

        val updatedSets = fakeGymRepository.getSetsForWorkout(101L).first()
        assertTrue(updatedSets[0].isCompleted)
        assertEquals(100f, updatedSets[0].weightKg)

        // Finish workout
        fakeGymRepository.finishWorkout(101L, 3600L, "Felt awesome")
        val finalActive = fakeGymRepository.activeWorkout.first()
        assertNull(finalActive)

        val completed = fakeGymRepository.completedWorkouts.first()
        assertEquals(1, completed.size)
        assertEquals(3600L, completed[0].durationSeconds)
        assertEquals("Felt awesome", completed[0].notes)
    }

    @Test
    fun addCustomExercise_appearsInExerciseList() = runTest {
        val exercisesBefore = fakeGymRepository.allExercises.first()
        assertEquals(3, exercisesBefore.size)

        fakeGymRepository.addCustomExercise("Zercher Squat", "Legs", "Barbell")
        val exercisesAfter = fakeGymRepository.allExercises.first()
        assertEquals(4, exercisesAfter.size)
        assertTrue(exercisesAfter.any { it.name == "Zercher Squat" })
    }

    @Test
    fun addBodyMetric_recordsWeight() = runTest {
        fakeGymRepository.addBodyMetric(
            BodyMetric(date = "2026-11-05", weightKg = 78.5f, bodyFatPercent = 14.5f)
        )
        val metrics = fakeGymRepository.allBodyMetrics.first()
        assertEquals(1, metrics.size)
        assertEquals(78.5f, metrics[0].weightKg)
    }
}
