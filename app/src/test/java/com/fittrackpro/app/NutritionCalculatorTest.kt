package com.fittrackpro.app

import com.fittrackpro.app.domain.ActivityLevel
import com.fittrackpro.app.domain.FitnessGoal
import com.fittrackpro.app.domain.Gender
import com.fittrackpro.app.domain.NutritionCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionCalculatorTest {

    @Test
    fun bmr_mifflinStJeor_male() {
        val bmr = NutritionCalculator.calculateBmr(weightKg = 75.0, heightCm = 175.0, age = 26, gender = Gender.MALE)
        // 750 + 1093.75 - 130 + 5 = 1718.75
        assertEquals(1718.75, bmr, 0.01)
    }

    @Test
    fun bmr_mifflinStJeor_female() {
        val bmr = NutritionCalculator.calculateBmr(weightKg = 60.0, heightCm = 165.0, age = 25, gender = Gender.FEMALE)
        // 600 + 1031.25 - 125 - 161 = 1345.25
        assertEquals(1345.25, bmr, 0.01)
    }

    @Test
    fun tdee_and_macros_sum_to_target() {
        val result = NutritionCalculator.calculateFull(
            age = 26,
            gender = Gender.MALE,
            heightCm = 175.0,
            startWeightKg = 78.0,
            currentWeightKg = 75.0,
            targetWeightKg = 70.0,
            activityLevel = ActivityLevel.MODERATELY_ACTIVE,
            goal = FitnessGoal.FAT_LOSS,
            manualCalorieOverride = null,
            proteinPercent = 30,
            carbsPercent = 45,
            fatPercent = 25
        )
        assertTrue(result.tdee in 2650..2680)
        assertEquals(result.tdee - 400, result.recommendedCalories)
        assertTrue(kotlin.math.abs(result.macros.totalCalories - result.activeCalorieTarget) <= 4)
        assertEquals(37.5f, result.targetWeightProgressPercent, 0.5f)
    }
}
