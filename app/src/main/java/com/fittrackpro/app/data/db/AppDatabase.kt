package com.fittrackpro.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfileEntity::class,
        FoodEntity::class,
        MealLogEntity::class,
        WaterLogEntity::class,
        ExerciseEntity::class,
        WorkoutRoutineEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSetEntity::class,
        BodyMeasurementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun foodDao(): FoodDao
    abstract fun mealLogDao(): MealLogDao
    abstract fun waterLogDao(): WaterLogDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun bodyMeasurementDao(): BodyMeasurementDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fittrack_pro.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                CoroutineScope(Dispatchers.IO).launch {
                    seedIfEmpty(instance)
                }
                instance
            }
        }

        private suspend fun seedIfEmpty(db: AppDatabase) {
            if (db.foodDao().countFoods() == 0) {
                db.foodDao().insertAll(SeedData.defaultFoods)
            }
            if (db.workoutDao().countExercises() == 0) {
                db.workoutDao().insertExercises(SeedData.defaultExercises)
            }
            if (db.workoutDao().countRoutines() == 0) {
                db.workoutDao().insertRoutines(SeedData.defaultRoutines)
            }
            db.userProfileDao().upsertProfile(UserProfileEntity())
        }
    }
}
