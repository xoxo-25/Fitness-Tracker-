package com.fittrackpro.app.data.db

object SeedData {
    val defaultFoods = listOf(
        // Indian Food Database (values per 100g)
        FoodEntity(name = "Whole Wheat Roti (Chapati)", category = "INDIAN", caloriesPer100g = 297.0, proteinPer100g = 9.0, carbsPer100g = 56.0, fatPer100g = 3.7, servingLabel = "1 medium (35g)", defaultServingGrams = 70.0, isFrequent = true),
        FoodEntity(name = "Dal Tadka (Cooked)", category = "INDIAN", caloriesPer100g = 116.0, proteinPer100g = 6.2, carbsPer100g = 15.8, fatPer100g = 3.2, servingLabel = "1 bowl (150g)", defaultServingGrams = 150.0, isFrequent = true),
        FoodEntity(name = "Paneer Bhurji", category = "INDIAN", caloriesPer100g = 265.0, proteinPer100g = 18.0, carbsPer100g = 5.5, fatPer100g = 19.5, servingLabel = "1 serving (120g)", defaultServingGrams = 120.0, isFrequent = true),
        FoodEntity(name = "Low-Fat Paneer", category = "INDIAN", caloriesPer100g = 182.0, proteinPer100g = 22.0, carbsPer100g = 3.5, fatPer100g = 8.5, servingLabel = "100g", defaultServingGrams = 100.0, isFrequent = false),
        FoodEntity(name = "Cooked White Rice", category = "INDIAN", caloriesPer100g = 130.0, proteinPer100g = 2.7, carbsPer100g = 28.2, fatPer100g = 0.3, servingLabel = "1 bowl (150g)", defaultServingGrams = 150.0, isFrequent = true),
        FoodEntity(name = "Cooked Brown Rice", category = "INDIAN", caloriesPer100g = 111.0, proteinPer100g = 2.6, carbsPer100g = 23.0, fatPer100g = 0.9, servingLabel = "1 bowl (150g)", defaultServingGrams = 150.0, isFrequent = false),
        FoodEntity(name = "Chicken Curry (Home Style)", category = "INDIAN", caloriesPer100g = 165.0, proteinPer100g = 17.5, carbsPer100g = 4.2, fatPer100g = 8.5, servingLabel = "1 bowl (180g)", defaultServingGrams = 180.0, isFrequent = true),
        FoodEntity(name = "Poha (Flattened Rice)", category = "INDIAN", caloriesPer100g = 158.0, proteinPer100g = 3.1, carbsPer100g = 26.8, fatPer100g = 4.4, servingLabel = "1 plate (180g)", defaultServingGrams = 180.0, isFrequent = true),
        FoodEntity(name = "Idli (Steamed)", category = "INDIAN", caloriesPer100g = 146.0, proteinPer100g = 4.5, carbsPer100g = 30.2, fatPer100g = 0.8, servingLabel = "2 idlis (120g)", defaultServingGrams = 120.0, isFrequent = false),
        FoodEntity(name = "Plain Dosa", category = "INDIAN", caloriesPer100g = 168.0, proteinPer100g = 3.9, carbsPer100g = 29.0, fatPer100g = 3.7, servingLabel = "1 dosa (100g)", defaultServingGrams = 100.0, isFrequent = false),
        FoodEntity(name = "Chana Masala", category = "INDIAN", caloriesPer100g = 148.0, proteinPer100g = 7.2, carbsPer100g = 20.4, fatPer100g = 4.1, servingLabel = "1 bowl (180g)", defaultServingGrams = 180.0, isFrequent = false),
        FoodEntity(name = "Rajma Masala", category = "INDIAN", caloriesPer100g = 138.0, proteinPer100g = 7.0, carbsPer100g = 19.5, fatPer100g = 3.5, servingLabel = "1 bowl (180g)", defaultServingGrams = 180.0, isFrequent = false),
        FoodEntity(name = "Moong Dal Chilla", category = "INDIAN", caloriesPer100g = 175.0, proteinPer100g = 9.5, carbsPer100g = 23.0, fatPer100g = 4.8, servingLabel = "2 chillas (140g)", defaultServingGrams = 140.0, isFrequent = false),
        FoodEntity(name = "Dahi / Curd (Toned)", category = "INDIAN", caloriesPer100g = 62.0, proteinPer100g = 3.4, carbsPer100g = 4.7, fatPer100g = 3.1, servingLabel = "1 katori (100g)", defaultServingGrams = 100.0, isFrequent = true),
        FoodEntity(name = "Sattu Powder (Roasted Gram)", category = "INDIAN", caloriesPer100g = 372.0, proteinPer100g = 22.0, carbsPer100g = 60.0, fatPer100g = 4.5, servingLabel = "2 tbsp (40g)", defaultServingGrams = 40.0, isFrequent = false),
        FoodEntity(name = "Moong Dal Khichdi", category = "INDIAN", caloriesPer100g = 122.0, proteinPer100g = 4.6, carbsPer100g = 20.8, fatPer100g = 2.1, servingLabel = "1 bowl (200g)", defaultServingGrams = 200.0, isFrequent = false),
        FoodEntity(name = "Soya Chunks (Boiled)", category = "INDIAN", caloriesPer100g = 115.0, proteinPer100g = 17.3, carbsPer100g = 11.0, fatPer100g = 0.2, servingLabel = "100g boiled", defaultServingGrams = 100.0, isFrequent = false),
        FoodEntity(name = "Fish Curry (Rohu)", category = "INDIAN", caloriesPer100g = 142.0, proteinPer100g = 16.5, carbsPer100g = 2.5, fatPer100g = 7.4, servingLabel = "1 bowl (150g)", defaultServingGrams = 150.0, isFrequent = false),
        // Core Fitness / Global Foods (per 100g)
        FoodEntity(name = "Grilled Chicken Breast", category = "GLOBAL", caloriesPer100g = 165.0, proteinPer100g = 31.0, carbsPer100g = 0.0, fatPer100g = 3.6, servingLabel = "150g fillet", defaultServingGrams = 150.0, isFrequent = true),
        FoodEntity(name = "Whole Boiled Egg", category = "GLOBAL", caloriesPer100g = 155.0, proteinPer100g = 12.6, carbsPer100g = 1.1, fatPer100g = 10.6, servingLabel = "2 eggs (100g)", defaultServingGrams = 100.0, isFrequent = true),
        FoodEntity(name = "Egg Whites (Cooked)", category = "GLOBAL", caloriesPer100g = 52.0, proteinPer100g = 11.0, carbsPer100g = 0.7, fatPer100g = 0.2, servingLabel = "4 whites (132g)", defaultServingGrams = 132.0, isFrequent = false),
        FoodEntity(name = "Whey Protein Isolate", category = "GLOBAL", caloriesPer100g = 375.0, proteinPer100g = 83.0, carbsPer100g = 4.0, fatPer100g = 2.5, servingLabel = "1 scoop (30g)", defaultServingGrams = 30.0, isFrequent = true),
        FoodEntity(name = "Rolled Oats (Dry)", category = "GLOBAL", caloriesPer100g = 389.0, proteinPer100g = 16.9, carbsPer100g = 66.3, fatPer100g = 6.9, servingLabel = "50g bowl", defaultServingGrams = 50.0, isFrequent = true),
        FoodEntity(name = "Banana", category = "GLOBAL", caloriesPer100g = 89.0, proteinPer100g = 1.1, carbsPer100g = 22.8, fatPer100g = 0.3, servingLabel = "1 medium (118g)", defaultServingGrams = 118.0, isFrequent = false),
        FoodEntity(name = "Peanut Butter (Natural)", category = "GLOBAL", caloriesPer100g = 588.0, proteinPer100g = 25.0, carbsPer100g = 20.0, fatPer100g = 50.0, servingLabel = "1 tbsp (16g)", defaultServingGrams = 16.0, isFrequent = false),
        FoodEntity(name = "Almonds (Raw)", category = "GLOBAL", caloriesPer100g = 579.0, proteinPer100g = 21.2, carbsPer100g = 21.6, fatPer100g = 49.9, servingLabel = "25g handful", defaultServingGrams = 25.0, isFrequent = false),
        FoodEntity(name = "Toned Milk", category = "GLOBAL", caloriesPer100g = 58.0, proteinPer100g = 3.0, carbsPer100g = 4.7, fatPer100g = 3.0, servingLabel = "1 glass (250ml)", defaultServingGrams = 250.0, isFrequent = false),
        FoodEntity(name = "Greek Yogurt (Plain)", category = "GLOBAL", caloriesPer100g = 73.0, proteinPer100g = 10.0, carbsPer100g = 3.6, fatPer100g = 1.9, servingLabel = "150g cup", defaultServingGrams = 150.0, isFrequent = false)
    )

    val defaultExercises = listOf(
        ExerciseEntity(name = "Barbell Bench Press", muscleGroup = "Chest", equipment = "Barbell"),
        ExerciseEntity(name = "Incline Dumbbell Press", muscleGroup = "Chest", equipment = "Dumbbell"),
        ExerciseEntity(name = "Cable Chest Fly", muscleGroup = "Chest", equipment = "Cable"),
        ExerciseEntity(name = "Pull-Ups", muscleGroup = "Back", equipment = "Bodyweight"),
        ExerciseEntity(name = "Barbell Bent-Over Row", muscleGroup = "Back", equipment = "Barbell"),
        ExerciseEntity(name = "Lat Pulldown", muscleGroup = "Back", equipment = "Cable"),
        ExerciseEntity(name = "Barbell Back Squat", muscleGroup = "Legs", equipment = "Barbell"),
        ExerciseEntity(name = "Romanian Deadlift", muscleGroup = "Legs", equipment = "Barbell"),
        ExerciseEntity(name = "Leg Press", muscleGroup = "Legs", equipment = "Machine"),
        ExerciseEntity(name = "Walking Lunges", muscleGroup = "Legs", equipment = "Dumbbell"),
        ExerciseEntity(name = "Overhead Barbell Press", muscleGroup = "Shoulders", equipment = "Barbell"),
        ExerciseEntity(name = "Dumbbell Lateral Raise", muscleGroup = "Shoulders", equipment = "Dumbbell"),
        ExerciseEntity(name = "EZ-Bar Bicep Curl", muscleGroup = "Arms", equipment = "Barbell"),
        ExerciseEntity(name = "Tricep Rope Pushdown", muscleGroup = "Arms", equipment = "Cable"),
        ExerciseEntity(name = "Hanging Leg Raise", muscleGroup = "Core", equipment = "Bodyweight"),
        ExerciseEntity(name = "Weighted Plank", muscleGroup = "Core", equipment = "Bodyweight")
    )

    val defaultRoutines = listOf(
        WorkoutRoutineEntity(name = "Push Day (Hypertrophy)", focusArea = "Chest · Shoulders · Triceps", estimatedMinutes = 55),
        WorkoutRoutineEntity(name = "Pull Day (Strength)", focusArea = "Back · Rear Delts · Biceps", estimatedMinutes = 50),
        WorkoutRoutineEntity(name = "Legs & Core", focusArea = "Quads · Hamstrings · Abs", estimatedMinutes = 60),
        WorkoutRoutineEntity(name = "Upper Body Power", focusArea = "Chest · Back · Shoulders", estimatedMinutes = 55)
    )
}
