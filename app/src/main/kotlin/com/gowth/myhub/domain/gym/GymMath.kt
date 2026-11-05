package com.gowth.myhub.domain.gym

import com.gowth.myhub.data.model.WorkoutSet
import kotlin.math.roundToInt

data class PlateCalculationResult(
    val targetWeightKg: Float,
    val barWeightKg: Float,
    val weightPerSide: Float,
    val platesPerSide: List<PlateCount>,
    val remainingUnloadedKg: Float
)

data class PlateCount(
    val plateWeightKg: Float,
    val count: Int
)

data class ExercisePrInfo(
    val exerciseId: Long,
    val maxWeightKg: Float,
    val bestEstimated1RM: Float,
    val bestSetReps: Int
)

object GymMath {

    const val DEFAULT_BAR_WEIGHT_KG = 20.0f
    val STANDARD_PLATES_KG = listOf(25.0f, 20.0f, 15.0f, 10.0f, 5.0f, 2.5f, 1.25f)

    /**
     * Epley 1RM formula: weight * (1 + reps / 30)
     */
    fun calculateEpley1RM(weightKg: Float, reps: Int): Float {
        if (weightKg <= 0f || reps <= 0) return 0f
        if (reps == 1) return weightKg
        val oneRm = weightKg * (1f + reps.toFloat() / 30f)
        return (oneRm * 10f).roundToInt() / 10f // round to 1 decimal place
    }

    /**
     * Calculates total workout volume (weight * reps) excluding warm-up sets.
     */
    fun calculateVolume(sets: List<WorkoutSet>): Float {
        return sets
            .filter { it.isCompleted && !it.isWarmup }
            .sumOf { (it.weightKg * it.reps).toDouble() }
            .toFloat()
    }

    /**
     * Plate calculator for loading an Olympic barbell evenly.
     */
    fun calculatePlates(
        targetWeightKg: Float,
        barWeightKg: Float = DEFAULT_BAR_WEIGHT_KG,
        availablePlates: List<Float> = STANDARD_PLATES_KG
    ): PlateCalculationResult {
        if (targetWeightKg <= barWeightKg) {
            return PlateCalculationResult(
                targetWeightKg = targetWeightKg,
                barWeightKg = barWeightKg,
                weightPerSide = 0f,
                platesPerSide = emptyList(),
                remainingUnloadedKg = 0f
            )
        }

        val neededTotal = targetWeightKg - barWeightKg
        var neededPerSide = neededTotal / 2f
        val sortedPlates = availablePlates.sortedDescending()
        val resultPlates = mutableListOf<PlateCount>()

        for (plate in sortedPlates) {
            if (neededPerSide >= plate) {
                val count = (neededPerSide / plate).toInt()
                if (count > 0) {
                    resultPlates.add(PlateCount(plate, count))
                    neededPerSide -= count * plate
                }
            }
        }

        val remainingUnloaded = (neededPerSide * 2f * 10f).roundToInt() / 10f

        return PlateCalculationResult(
            targetWeightKg = targetWeightKg,
            barWeightKg = barWeightKg,
            weightPerSide = (neededTotal / 2f * 10f).roundToInt() / 10f,
            platesPerSide = resultPlates,
            remainingUnloadedKg = remainingUnloaded
        )
    }

    /**
     * Finds personal records across all completed sets for an exercise.
     */
    fun computePrInfo(exerciseId: Long, completedSets: List<WorkoutSet>): ExercisePrInfo {
        val exerciseSets = completedSets.filter { it.exerciseId == exerciseId && it.isCompleted && !it.isWarmup }
        if (exerciseSets.isEmpty()) {
            return ExercisePrInfo(exerciseId, 0f, 0f, 0)
        }

        var maxWeight = 0f
        var best1Rm = 0f
        var bestReps = 0

        for (set in exerciseSets) {
            if (set.weightKg > maxWeight) {
                maxWeight = set.weightKg
            }
            val est1Rm = calculateEpley1RM(set.weightKg, set.reps)
            if (est1Rm > best1Rm) {
                best1Rm = est1Rm
                bestReps = set.reps
            }
        }

        return ExercisePrInfo(
            exerciseId = exerciseId,
            maxWeightKg = maxWeight,
            bestEstimated1RM = best1Rm,
            bestSetReps = bestReps
        )
    }

    /**
     * Checks if a new set represents a new PR compared to previous historical sets.
     */
    fun isNewPr(newSet: WorkoutSet, historicalSets: List<WorkoutSet>): Boolean {
        if (!newSet.isCompleted || newSet.isWarmup) return false
        val prevInfo = computePrInfo(newSet.exerciseId, historicalSets)
        val new1Rm = calculateEpley1RM(newSet.weightKg, newSet.reps)

        // It is a PR if it beats previous max weight OR previous best estimated 1RM
        return (newSet.weightKg > prevInfo.maxWeightKg && prevInfo.maxWeightKg > 0f) ||
                (new1Rm > prevInfo.bestEstimated1RM && prevInfo.bestEstimated1RM > 0f)
    }
}
