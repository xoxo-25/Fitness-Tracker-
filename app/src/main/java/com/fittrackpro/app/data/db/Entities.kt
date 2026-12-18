package com.fittrackpro.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Athlete",
    val age: Int = 26,
    val gender: String = "MALE",
    val heightCm: Double = 175.0,
    val startWeightKg: Double = 78.0,
    val currentWeightKg: Double = 74.5,
    val targetWeightKg: Double = 70.0,
    val activityLevel: String = "MODERATELY_ACTIVE",
    val fitnessGoal: String = "FAT_LOSS",
    val manualCalorieOverride: Int? = null,
    val proteinPercent: Int = 30,
    val carbsPercent: Int = 45,
    val fatPercent: Int = 25,
    val waterGoalMl: Int = 3000
)

@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // "INDIAN", "GLOBAL", "CUSTOM"
    val caloriesPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val servingLabel: String = "100g",
    val defaultServingGrams: Double = 100.0,
    val isFrequent: Boolean = false
)

@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val mealType: String, // "Breakfast", "Lunch", "Dinner", "Snacks"
    val foodId: Long,
    val foodName: String,
    val grams: Double,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey val date: String, // YYYY-MM-DD
    val milliliters: Int = 0
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val isCustom: Boolean = false
)

@Entity(tableName = "workout_routines")
data class WorkoutRoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val focusArea: String,
    val estimatedMinutes: Int
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val routineName: String,
    val durationSeconds: Int,
    val totalVolumeKg: Double,
    val completedSets: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_sets")
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val date: String,
    val exerciseName: String,
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val isPr: Boolean = false
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val weightKg: Double,
    val waistCm: Double? = null,
    val chestCm: Double? = null,
    val armsCm: Double? = null,
    val bodyFatPercent: Double? = null
)
