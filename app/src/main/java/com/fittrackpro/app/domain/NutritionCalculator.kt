package com.fittrackpro.app.domain

import kotlin.math.abs
import kotlin.math.roundToInt

enum class Gender(val label: String) {
    MALE("Male"),
    FEMALE("Female")
}

enum class ActivityLevel(val label: String, val multiplier: Double, val description: String) {
    SEDENTARY("Sedentary", 1.2, "Little or no exercise, desk job"),
    LIGHTLY_ACTIVE("Lightly Active", 1.375, "Light exercise 1–3 days/week"),
    MODERATELY_ACTIVE("Moderately Active", 1.55, "Moderate exercise 3–5 days/week"),
    VERY_ACTIVE("Very Active", 1.725, "Hard training 6–7 days/week"),
    EXTRA_ACTIVE("Extra Active", 1.9, "Physical job + intense daily training")
}

enum class FitnessGoal(val label: String, val defaultDeltaKcal: Int, val note: String) {
    FAT_LOSS("Fat Loss", -400, "300–500 kcal below TDEE"),
    MAINTENANCE("Maintenance", 0, "Matches your estimated TDEE"),
    LEAN_GAIN("Lean Muscle Gain", 200, "150–250 kcal above TDEE"),
    BODY_RECOMP("Body Recomposition", 0, "Start near maintenance, fine-tune manually")
}

data class MacroBreakdown(
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val proteinCalories: Int,
    val carbsCalories: Int,
    val fatCalories: Int,
    val totalCalories: Int
)

data class CalorieCalculationResult(
    val bmr: Int,
    val tdee: Int,
    val maintenanceCalories: Int,
    val recommendedCalories: Int,
    val activeCalorieTarget: Int,
    val estimatedWeeklyWeightChangeKg: Double,
    val targetWeightProgressPercent: Float,
    val macros: MacroBreakdown
)

object NutritionCalculator {

    const val PROTEIN_KCAL_PER_GRAM = 4
    const val CARBS_KCAL_PER_GRAM = 4
    const val FAT_KCAL_PER_GRAM = 9
    private const val KCAL_PER_KG_BODYWEIGHT = 7700.0

    /**
     * Mifflin-St Jeor Equation:
     * Male:   (10 × weight) + (6.25 × height) - (5 × age) + 5
     * Female: (10 × weight) + (6.25 × height) - (5 × age) - 161
     */
    fun calculateBmr(
        weightKg: Double,
        heightCm: Double,
        age: Int,
        gender: Gender
    ): Double {
        val base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age)
        return when (gender) {
            Gender.MALE -> base + 5.0
            Gender.FEMALE -> base - 161.0
        }
    }

    fun calculateTdee(bmr: Double, activityLevel: ActivityLevel): Double =
        bmr * activityLevel.multiplier

    fun calculateRecommendedCalories(
        tdee: Double,
        goal: FitnessGoal,
        goalOffsetOverride: Int? = null
    ): Int {
        val delta = goalOffsetOverride ?: goal.defaultDeltaKcal
        return (tdee + delta).roundToInt().coerceAtLeast(1200)
    }

    fun estimateWeeklyWeightChangeKg(targetCalories: Int, tdee: Int): Double {
        val weeklyDeltaKcal = (targetCalories - tdee) * 7.0
        return weeklyDeltaKcal / KCAL_PER_KG_BODYWEIGHT
    }

    fun calculateTargetWeightProgress(
        startWeightKg: Double,
        currentWeightKg: Double,
        targetWeightKg: Double
    ): Float {
        val totalDistance = abs(startWeightKg - targetWeightKg)
        if (totalDistance < 0.05) return 100f
        val moved = if (startWeightKg > targetWeightKg) {
            startWeightKg - currentWeightKg
        } else {
            currentWeightKg - startWeightKg
        }
        return ((moved / totalDistance) * 100.0).toFloat().coerceIn(0f, 100f)
    }

    /**
     * Calculates daily macro grams from percentage targets while ensuring
     * macro calories add up tightly to the daily calorie target.
     */
    fun calculateMacros(
        dailyCalorieTarget: Int,
        proteinPercent: Int,
        carbsPercent: Int,
        fatPercent: Int
    ): MacroBreakdown {
        val sumPct = (proteinPercent + carbsPercent + fatPercent).coerceAtLeast(1)
        val normP = proteinPercent.toDouble() / sumPct
        val normC = carbsPercent.toDouble() / sumPct
        val normF = fatPercent.toDouble() / sumPct

        val safeTarget = dailyCalorieTarget.coerceAtLeast(800)

        var proteinG = ((safeTarget * normP) / PROTEIN_KCAL_PER_GRAM).roundToInt()
        var fatG = ((safeTarget * normF) / FAT_KCAL_PER_GRAM).roundToInt()
        var carbsG = ((safeTarget * normC) / CARBS_KCAL_PER_GRAM).roundToInt()

        // Reconcile rounding residue onto carbohydrates (4 kcal/g)
        val currentSum = proteinG * PROTEIN_KCAL_PER_GRAM +
            carbsG * CARBS_KCAL_PER_GRAM +
            fatG * FAT_KCAL_PER_GRAM
        val residue = safeTarget - currentSum
        carbsG = (carbsG + (residue / CARBS_KCAL_PER_GRAM.toDouble()).roundToInt()).coerceAtLeast(0)

        val pKcal = proteinG * PROTEIN_KCAL_PER_GRAM
        val cKcal = carbsG * CARBS_KCAL_PER_GRAM
        val fKcal = fatG * FAT_KCAL_PER_GRAM

        return MacroBreakdown(
            proteinGrams = proteinG,
            carbsGrams = carbsG,
            fatGrams = fatG,
            proteinCalories = pKcal,
            carbsCalories = cKcal,
            fatCalories = fKcal,
            totalCalories = pKcal + cKcal + fKcal
        )
    }

    fun calculateFull(
        age: Int,
        gender: Gender,
        heightCm: Double,
        startWeightKg: Double,
        currentWeightKg: Double,
        targetWeightKg: Double,
        activityLevel: ActivityLevel,
        goal: FitnessGoal,
        manualCalorieOverride: Int?,
        proteinPercent: Int,
        carbsPercent: Int,
        fatPercent: Int
    ): CalorieCalculationResult {
        val bmrRaw = calculateBmr(currentWeightKg, heightCm, age, gender)
        val tdeeRaw = calculateTdee(bmrRaw, activityLevel)
        val bmr = bmrRaw.roundToInt()
        val tdee = tdeeRaw.roundToInt()
        val recommended = calculateRecommendedCalories(tdeeRaw, goal)
        val activeTarget = (manualCalorieOverride ?: recommended).coerceAtLeast(1200)
        val weeklyChange = estimateWeeklyWeightChangeKg(activeTarget, tdee)
        val progress = calculateTargetWeightProgress(startWeightKg, currentWeightKg, targetWeightKg)
        val macros = calculateMacros(activeTarget, proteinPercent, carbsPercent, fatPercent)

        return CalorieCalculationResult(
            bmr = bmr,
            tdee = tdee,
            maintenanceCalories = tdee,
            recommendedCalories = recommended,
            activeCalorieTarget = activeTarget,
            estimatedWeeklyWeightChangeKg = weeklyChange,
            targetWeightProgressPercent = progress,
            macros = macros
        )
    }

    /** Epley formula for estimated 1RM progression tracking. */
    fun estimateOneRepMax(weightKg: Double, reps: Int): Double {
        if (reps <= 0 || weightKg <= 0.0) return 0.0
        if (reps == 1) return weightKg
        return weightKg * (1.0 + reps / 30.0)
    }
}
