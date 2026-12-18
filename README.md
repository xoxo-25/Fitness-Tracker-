# FitTrack Pro — Native Android (Kotlin + Jetpack Compose + Room)

## Design System
- Matte Black background: `#0B0B0D`
- Deep Charcoal cards: `#141417` with `#26262D` borders
- Neon Green primary accent: `#39E75F`
- Macro accents: Carbs Cyan `#38BDF8`, Fats Amber `#FBBF24`, Water Blue `#60A5FA`

## Architecture
- **UI**: Jetpack Compose + Material 3 + Navigation Compose (5 bottom tabs + dedicated `CalculatorScreen`)
- **State**: `FitTrackViewModel` + `StateFlow`
- **Database**: Room (`AppDatabase`) with offline persistence for profile, meals, water, foods (Indian & global), routines, exercises, workout sessions, sets/PRs, and body measurements
- **Domain**: `NutritionCalculator` implementing Mifflin-St Jeor BMR, TDEE multipliers, goal-based targets, weekly weight change estimates, target progress, macro calorie reconciliation (4/4/9 kcal/g), and Epley e1RM progression.

## Building the APK
1. Open the `FITTRACK_PRO_Android` folder in **Android Studio Ladybug (2024.2+)** or newer.
2. Let Gradle sync (uses `gradle/libs.versions.toml` with AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, Room 2.6.1).
3. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```
4. Build a debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`
5. Build a release APK (configure your keystore in Android Studio → Build → Generate Signed App Bundle / APK):
   ```bash
   ./gradlew assembleRelease
   ```
