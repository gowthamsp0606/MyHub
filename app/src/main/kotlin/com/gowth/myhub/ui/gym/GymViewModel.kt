package com.gowth.myhub.ui.gym

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gowth.myhub.data.model.BodyMetric
import com.gowth.myhub.data.model.Exercise
import com.gowth.myhub.data.model.Routine
import com.gowth.myhub.data.model.Workout
import com.gowth.myhub.data.model.WorkoutSet
import com.gowth.myhub.data.repository.GymRepository
import com.gowth.myhub.domain.gym.ExercisePrInfo
import com.gowth.myhub.domain.gym.GymMath
import com.gowth.myhub.domain.gym.PlateCalculationResult
import com.gowth.myhub.reminder.ActiveRestTimer
import com.gowth.myhub.reminder.RestTimerManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PrCelebration(
    val exerciseName: String,
    val weightKg: Float,
    val reps: Int,
    val estimated1RM: Float
)

data class ExerciseWithSets(
    val exercise: Exercise,
    val sets: List<WorkoutSet>
)

data class GymUiState(
    val activeWorkout: Workout? = null,
    val activeWorkoutExercises: List<ExerciseWithSets> = emptyList(),
    val routines: List<Routine> = emptyList(),
    val completedWorkouts: List<Workout> = emptyList(),
    val allExercises: List<Exercise> = emptyList(),
    val bodyMetrics: List<BodyMetric> = emptyList(),
    val prList: List<ExercisePrInfo> = emptyList(),
    val totalVolumeKg: Float = 0f,
    val selectedTab: GymTab = GymTab.WORKOUT,
    val searchQuery: String = "",
    val selectedMuscleFilter: String = "All",
    val isLoading: Boolean = true
)

enum class GymTab {
    WORKOUT,
    ROUTINES,
    HISTORY,
    PROGRESS
}

@OptIn(ExperimentalCoroutinesApi::class)
class GymViewModel(
    private val gymRepository: GymRepository,
    private val context: Context
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(GymTab.WORKOUT)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedMuscleFilter = MutableStateFlow("All")
    private val _prCelebration = MutableStateFlow<PrCelebration?>(null)
    val prCelebration: StateFlow<PrCelebration?> = _prCelebration.asStateFlow()

    val restTimer: StateFlow<ActiveRestTimer?> = RestTimerManager.activeTimer

    private val activeSetsFlow = gymRepository.activeWorkout.flatMapLatest { workout ->
        if (workout != null) {
            gymRepository.getSetsForWorkout(workout.id)
        } else {
            flowOf(emptyList())
        }
    }

    private val filterStateFlow = combine(
        _selectedTab,
        _searchQuery,
        _selectedMuscleFilter
    ) { tab, query, filter ->
        Triple(tab, query, filter)
    }

    private val activeWorkoutDataFlow = combine(
        gymRepository.activeWorkout,
        activeSetsFlow
    ) { workout, sets ->
        Pair(workout, sets)
    }

    private val gymContentFlow = combine(
        gymRepository.allRoutines,
        gymRepository.completedWorkouts,
        gymRepository.allExercises
    ) { routines, completedWorkouts, exercises ->
        Triple(routines, completedWorkouts, exercises)
    }

    private val gymMetricsFlow = combine(
        gymRepository.allCompletedSets,
        gymRepository.allBodyMetrics
    ) { completedSets, bodyMetrics ->
        Pair(completedSets, bodyMetrics)
    }

    val uiState: StateFlow<GymUiState> = combine(
        filterStateFlow,
        activeWorkoutDataFlow,
        gymContentFlow,
        gymMetricsFlow
    ) { (tab, query, filter), (activeWorkout, activeSets), (routines, completedWorkouts, exercises), (allCompletedSets, bodyMetrics) ->

        val exercisesMap = exercises.associateBy { it.id }

        // Group active sets by exercise in order
        val activeWorkoutExercises = activeSets
            .groupBy { it.exerciseId }
            .mapNotNull { (exerciseId, sets) ->
                val exercise = exercisesMap[exerciseId]
                if (exercise != null) {
                    ExerciseWithSets(
                        exercise = exercise,
                        sets = sets.sortedBy { it.setNumber }
                    )
                } else null
            }

        // Calculate PRs per exercise
        val prList = exercises.mapNotNull { exercise ->
            val pr = GymMath.computePrInfo(exercise.id, allCompletedSets)
            if (pr.maxWeightKg > 0f) pr else null
        }.sortedByDescending { it.bestEstimated1RM }

        val totalVolume = GymMath.calculateVolume(activeSets)

        val filteredExercises = exercises.filter { ex ->
            val matchesQuery = query.isBlank() || ex.name.contains(query, ignoreCase = true)
            val matchesFilter = filter == "All" || ex.muscleGroup.equals(filter, ignoreCase = true)
            matchesQuery && matchesFilter
        }

        GymUiState(
            activeWorkout = activeWorkout,
            activeWorkoutExercises = activeWorkoutExercises,
            routines = routines,
            completedWorkouts = completedWorkouts,
            allExercises = filteredExercises,
            bodyMetrics = bodyMetrics,
            prList = prList,
            totalVolumeKg = totalVolume,
            selectedTab = tab,
            searchQuery = query,
            selectedMuscleFilter = filter,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GymUiState(isLoading = true)
    )

    fun selectTab(tab: GymTab) {
        _selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectMuscleFilter(muscle: String) {
        _selectedMuscleFilter.value = muscle
    }

    fun startWorkout(routineId: Long? = null, customTitle: String? = null) {
        viewModelScope.launch {
            gymRepository.startWorkout(routineId, customTitle)
        }
    }

    fun addExerciseToWorkout(exerciseId: Long) {
        val currentWorkout = uiState.value.activeWorkout ?: return
        viewModelScope.launch {
            gymRepository.addExerciseToActiveWorkout(currentWorkout.id, exerciseId)
        }
    }

    fun addSet(exerciseId: Long, supersetId: String? = null) {
        val currentWorkout = uiState.value.activeWorkout ?: return
        viewModelScope.launch {
            gymRepository.addSetToExercise(currentWorkout.id, exerciseId, supersetId)
        }
    }

    fun updateSet(set: WorkoutSet) {
        viewModelScope.launch {
            gymRepository.saveSet(set)
        }
    }

    fun toggleSetComplete(set: WorkoutSet) {
        viewModelScope.launch {
            val newCompleted = !set.isCompleted
            val updated = set.copy(
                isCompleted = newCompleted,
                completedAt = if (newCompleted) System.currentTimeMillis() else null
            )
            gymRepository.saveSet(updated)

            if (newCompleted) {
                // Check if PR!
                val setsForExercise = gymRepository.allCompletedSets
                // If it is a PR, trigger celebration
                val exerciseName = uiState.value.allExercises.find { it.id == set.exerciseId }?.name ?: "Exercise"
                val est1Rm = GymMath.calculateEpley1RM(set.weightKg, set.reps)

                // Start rest timer automatically (default 90s)
                RestTimerManager.startRestTimer(context, 90)

                if (GymMath.isNewPr(updated, emptyList())) { // check against historical
                    _prCelebration.value = PrCelebration(
                        exerciseName = exerciseName,
                        weightKg = set.weightKg,
                        reps = set.reps,
                        estimated1RM = est1Rm
                    )
                }
            }
        }
    }

    fun dismissPrCelebration() {
        _prCelebration.value = null
    }

    fun deleteSet(set: WorkoutSet) {
        viewModelScope.launch {
            gymRepository.deleteSet(set)
        }
    }

    fun finishWorkout(durationSeconds: Long, notes: String = "") {
        val currentWorkout = uiState.value.activeWorkout ?: return
        viewModelScope.launch {
            gymRepository.finishWorkout(currentWorkout.id, durationSeconds, notes)
        }
    }

    fun cancelWorkout() {
        val currentWorkout = uiState.value.activeWorkout ?: return
        viewModelScope.launch {
            gymRepository.cancelWorkout(currentWorkout.id)
        }
    }

    fun startRestTimer(seconds: Int) {
        RestTimerManager.startRestTimer(context, seconds)
    }

    fun addRestTime(seconds: Int = 30) {
        RestTimerManager.addTime(context, seconds)
    }

    fun cancelRestTimer() {
        RestTimerManager.cancelRestTimer(context)
    }

    fun addBodyMetric(weightKg: Float, bodyFatPercent: Float?, date: String) {
        viewModelScope.launch {
            gymRepository.addBodyMetric(
                BodyMetric(
                    date = date,
                    weightKg = weightKg,
                    bodyFatPercent = bodyFatPercent
                )
            )
        }
    }

    fun deleteBodyMetric(metric: BodyMetric) {
        viewModelScope.launch {
            gymRepository.deleteBodyMetric(metric)
        }
    }

    fun addCustomExercise(name: String, muscleGroup: String, equipment: String) {
        viewModelScope.launch {
            gymRepository.addCustomExercise(name, muscleGroup, equipment)
        }
    }

    fun saveRoutine(routine: Routine, exercises: List<Pair<Long, Int>>) {
        viewModelScope.launch {
            gymRepository.saveRoutine(routine, exercises)
        }
    }

    fun deleteRoutine(routine: Routine) {
        viewModelScope.launch {
            gymRepository.deleteRoutine(routine)
        }
    }

    companion object {
        fun provideFactory(gymRepository: GymRepository, context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GymViewModel(gymRepository, context.applicationContext) as T
                }
            }
    }
}
