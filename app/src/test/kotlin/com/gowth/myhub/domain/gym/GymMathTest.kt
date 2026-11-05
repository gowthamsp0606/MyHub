package com.gowth.myhub.domain.gym

import com.gowth.myhub.data.model.WorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GymMathTest {

    @Test
    fun calculateEpley1RM_singleRep_returnsExactWeight() {
        val result = GymMath.calculateEpley1RM(100f, 1)
        assertEquals(100f, result, 0.01f)
    }

    @Test
    fun calculateEpley1RM_tenReps_calculatesCorrectFormula() {
        // 100 * (1 + 10/30) = 100 * 1.3333 = 133.3
        val result = GymMath.calculateEpley1RM(100f, 10)
        assertEquals(133.3f, result, 0.1f)
    }

    @Test
    fun calculateEpley1RM_zeroValues_returnsZero() {
        assertEquals(0f, GymMath.calculateEpley1RM(0f, 10), 0.01f)
        assertEquals(0f, GymMath.calculateEpley1RM(100f, 0), 0.01f)
    }

    @Test
    fun calculateVolume_sumsCompletedNonWarmupSetsOnly() {
        val sets = listOf(
            WorkoutSet(id = 1, workoutId = 1, exerciseId = 1, setNumber = 1, weightKg = 60f, reps = 10, isWarmup = true, isCompleted = true),
            WorkoutSet(id = 2, workoutId = 1, exerciseId = 1, setNumber = 2, weightKg = 100f, reps = 5, isWarmup = false, isCompleted = true),
            WorkoutSet(id = 3, workoutId = 1, exerciseId = 1, setNumber = 3, weightKg = 100f, reps = 5, isWarmup = false, isCompleted = true),
            WorkoutSet(id = 4, workoutId = 1, exerciseId = 1, setNumber = 4, weightKg = 100f, reps = 5, isWarmup = false, isCompleted = false) // not completed
        )

        val volume = GymMath.calculateVolume(sets)
        // 100 * 5 + 100 * 5 = 1000
        assertEquals(1000f, volume, 0.01f)
    }

    @Test
    fun calculatePlates_oneHundredKgTarget() {
        // 100 kg total with 20 kg bar -> 80 kg to load -> 40 kg per side
        // 40 kg = 1x25 kg + 1x15 kg
        val result = GymMath.calculatePlates(100f)
        assertEquals(100f, result.targetWeightKg, 0.01f)
        assertEquals(20f, result.barWeightKg, 0.01f)
        assertEquals(40f, result.weightPerSide, 0.01f)
        assertEquals(0f, result.remainingUnloadedKg, 0.01f)

        assertEquals(2, result.platesPerSide.size)
        assertEquals(25f, result.platesPerSide[0].plateWeightKg, 0.01f)
        assertEquals(1, result.platesPerSide[0].count)
        assertEquals(15f, result.platesPerSide[1].plateWeightKg, 0.01f)
        assertEquals(1, result.platesPerSide[1].count)
    }

    @Test
    fun calculatePlates_barWeightOrLess_returnsEmptyPlates() {
        val result = GymMath.calculatePlates(20f)
        assertEquals(0f, result.weightPerSide, 0.01f)
        assertTrue(result.platesPerSide.isEmpty())
    }

    @Test
    fun calculatePlates_fractionalPlates() {
        // 82.5 kg -> 62.5 kg load -> 31.25 kg per side
        // 31.25 = 1x25 + 1x5 + 1x1.25
        val result = GymMath.calculatePlates(82.5f)
        assertEquals(31.3f, result.weightPerSide, 0.1f)
        assertEquals(0f, result.remainingUnloadedKg, 0.01f)
        assertEquals(3, result.platesPerSide.size)
        assertEquals(25f, result.platesPerSide[0].plateWeightKg, 0.01f)
        assertEquals(5f, result.platesPerSide[1].plateWeightKg, 0.01f)
        assertEquals(1.25f, result.platesPerSide[2].plateWeightKg, 0.01f)
    }

    @Test
    fun isNewPr_detectsHigherWeightOrHigher1RM() {
        val history = listOf(
            WorkoutSet(id = 1, workoutId = 1, exerciseId = 1, setNumber = 1, weightKg = 100f, reps = 5, isWarmup = false, isCompleted = true)
            // 1RM: 100 * (1 + 5/30) = 116.7
        )

        // Lower weight, but 10 reps -> 105 * (1 + 10/30) = 140 -> New PR!
        val set1 = WorkoutSet(id = 2, workoutId = 2, exerciseId = 1, setNumber = 1, weightKg = 105f, reps = 10, isWarmup = false, isCompleted = true)
        assertTrue(GymMath.isNewPr(set1, history))

        // Lower weight and reps -> Not PR
        val set2 = WorkoutSet(id = 3, workoutId = 2, exerciseId = 1, setNumber = 2, weightKg = 90f, reps = 5, isWarmup = false, isCompleted = true)
        assertFalse(GymMath.isNewPr(set2, history))

        // Warmup set -> Not PR
        val set3 = WorkoutSet(id = 4, workoutId = 2, exerciseId = 1, setNumber = 3, weightKg = 150f, reps = 10, isWarmup = true, isCompleted = true)
        assertFalse(GymMath.isNewPr(set3, history))
    }
}
