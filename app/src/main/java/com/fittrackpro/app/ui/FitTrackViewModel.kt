package com.fittrackpro.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fittrackpro.app.data.db.AppDatabase
import com.fittrackpro.app.data.db.BodyMeasurementEntity
import com.fittrackpro.app.data.db.ExerciseEntity
import com.fittrackpro.app.data.db.FoodEntity
import com.fittrackpro.app.data.db.MealLogEntity
import com.fittrackpro.app.data.db.UserProfileEntity
import com.fittrackpro.app.data.db.WaterLogEntity
import com.fittrackpro.app.data.db.WorkoutRoutineEntity
import com.fittrackpro.app.data.db.WorkoutSessionEntity
import com.fittrackpro.app.data.db.WorkoutSetEntity
import com.fittrackpro.app.domain.ActivityLevel
import com.fittrackpro.app.domain.CalorieCalculationResult
import com.fittrackpro.app.domain.FitnessGoal
import com.fittrackpro.app.domain.Gender
import com.fittrackpro.app.domain.NutritionCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class FitTrackViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    val todayDate: String = LocalDate.now().toString()

    val profile: StateFlow<UserProfileEntity> = db.userProfileDao()
        .observeProfile()
        .map { it ?: UserProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserProfileEntity())

    val calculation: StateFlow<CalorieCalculationResult> = profile
        .map { p ->
            NutritionCalculator.calculateFull(
                age = p.age,
                gender = runCatching { Gender.valueOf(p.gender) }.getOrDefault(Gender.MALE),
                heightCm = p.heightCm,
                startWeightKg = p.startWeightKg,
                currentWeightKg = p.currentWeightKg,
                targetWeightKg = p.targetWeightKg,
                activityLevel = runCatching { ActivityLevel.valueOf(p.activityLevel) }
                    .getOrDefault(ActivityLevel.MODERATELY_ACTIVE),
                goal = runCatching { FitnessGoal.valueOf(p.fitnessGoal) }
                    .getOrDefault(FitnessGoal.FAT_LOSS),
                manualCalorieOverride = p.manualCalorieOverride,
                proteinPercent = p.proteinPercent,
                carbsPercent = p.carbsPercent,
                fatPercent = p.fatPercent
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            NutritionCalculator.calculateFull(
                age = 26, gender = Gender.MALE, heightCm = 175.0,
                startWeightKg = 78.0, currentWeightKg = 74.5, targetWeightKg = 70.0,
                activityLevel = ActivityLevel.MODERATELY_ACTIVE,
                goal = FitnessGoal.FAT_LOSS, manualCalorieOverride = null,
                proteinPercent = 30, carbsPercent = 45, fatPercent = 25
            )
        )

    val foods: StateFlow<List<FoodEntity>> = db.foodDao()
        .observeAllFoods()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val todayMeals: StateFlow<List<MealLogEntity>> = db.mealLogDao()
        .observeMealsForDate(todayDate)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val waterMl: StateFlow<Int> = db.waterLogDao()
        .observeWaterForDate(todayDate)
        .map { it?.milliliters ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val exercises: StateFlow<List<ExerciseEntity>> = db.workoutDao()
        .observeExercises()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val routines: StateFlow<List<WorkoutRoutineEntity>> = db.workoutDao()
        .observeRoutines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val sessions: StateFlow<List<WorkoutSessionEntity>> = db.workoutDao()
        .observeSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val workoutSets: StateFlow<List<WorkoutSetEntity>> = db.workoutDao()
        .observeAllSets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val measurements: StateFlow<List<BodyMeasurementEntity>> = db.bodyMeasurementDao()
        .observeMeasurements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun saveProfile(updated: UserProfileEntity) {
        viewModelScope.launch {
            db.userProfileDao().upsertProfile(updated)
        }
    }

    fun adjustWater(deltaMl: Int) {
        viewModelScope.launch {
            val next = (waterMl.value + deltaMl).coerceIn(0, 8000)
            db.waterLogDao().upsertWater(WaterLogEntity(date = todayDate, milliliters = next))
        }
    }

    fun logMeal(food: FoodEntity, grams: Double, mealType: String) {
        if (grams <= 0.0) return
        val factor = grams / 100.0
        viewModelScope.launch {
            db.mealLogDao().insertMeal(
                MealLogEntity(
                    date = todayDate,
                    mealType = mealType,
                    foodId = food.id,
                    foodName = food.name,
                    grams = grams,
                    calories = food.caloriesPer100g * factor,
                    protein = food.proteinPer100g * factor,
                    carbs = food.carbsPer100g * factor,
                    fat = food.fatPer100g * factor
                )
            )
            db.foodDao().setFrequent(food.id, true)
        }
    }

    fun deleteMeal(meal: MealLogEntity) {
        viewModelScope.launch { db.mealLogDao().deleteMeal(meal) }
    }

    fun updateMealGrams(meal: MealLogEntity, newGrams: Double) {
        if (newGrams <= 0.0 || meal.grams <= 0.0) return
        val ratio = newGrams / meal.grams
        viewModelScope.launch {
            db.mealLogDao().updateMeal(
                meal.copy(
                    grams = newGrams,
                    calories = meal.calories * ratio,
                    protein = meal.protein * ratio,
                    carbs = meal.carbs * ratio,
                    fat = meal.fat * ratio
                )
            )
        }
    }

    fun addCustomFood(
        name: String,
        caloriesPer100g: Double,
        proteinPer100g: Double,
        carbsPer100g: Double,
        fatPer100g: Double
    ) {
        viewModelScope.launch {
            db.foodDao().insert(
                FoodEntity(
                    name = name.trim(),
                    category = "CUSTOM",
                    caloriesPer100g = caloriesPer100g,
                    proteinPer100g = proteinPer100g,
                    carbsPer100g = carbsPer100g,
                    fatPer100g = fatPer100g,
                    isFrequent = true
                )
            )
        }
    }

    fun logWorkoutSession(
        routineName: String,
        durationSeconds: Int,
        sets: List<Triple<String, Double, Int>> // exerciseName, weightKg, reps
    ) {
        if (sets.isEmpty()) return
        viewModelScope.launch {
            val totalVol = sets.sumOf { it.second * it.third }
            val sessionId = db.workoutDao().insertSession(
                WorkoutSessionEntity(
                    date = todayDate,
                    routineName = routineName,
                    durationSeconds = durationSeconds,
                    totalVolumeKg = totalVol,
                    completedSets = sets.size
                )
            )
            val setEntities = sets.mapIndexed { idx, (exercise, weight, reps) ->
                val best = db.workoutDao().getBestSetForExercise(exercise)
                val newE1rm = NutritionCalculator.estimateOneRepMax(weight, reps)
                val bestE1rm = best?.let { NutritionCalculator.estimateOneRepMax(it.weightKg, it.reps) } ?: 0.0
                WorkoutSetEntity(
                    sessionId = sessionId,
                    date = todayDate,
                    exerciseName = exercise,
                    setNumber = idx + 1,
                    weightKg = weight,
                    reps = reps,
                    isPr = newE1rm > bestE1rm
                )
            }
            db.workoutDao().insertSets(setEntities)
        }
    }

    fun addMeasurement(weightKg: Double, waistCm: Double?) {
        viewModelScope.launch {
            db.bodyMeasurementDao().insert(
                BodyMeasurementEntity(
                    date = todayDate,
                    weightKg = weightKg,
                    waistCm = waistCm
                )
            )
            saveProfile(profile.value.copy(currentWeightKg = weightKg))
        }
    }
}
