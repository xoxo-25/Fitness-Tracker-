package com.fittrackpro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fittrackpro.app.ui.FitTrackViewModel
import com.fittrackpro.app.ui.screens.AnalyticsScreen
import com.fittrackpro.app.ui.screens.CalculatorScreen
import com.fittrackpro.app.ui.screens.HomeScreen
import com.fittrackpro.app.ui.screens.NutritionScreen
import com.fittrackpro.app.ui.screens.ProfileScreen
import com.fittrackpro.app.ui.screens.WorkoutScreen
import com.fittrackpro.app.ui.theme.FitColors
import com.fittrackpro.app.ui.theme.FitTrackProTheme

private sealed class Dest(val route: String, val label: String, val icon: ImageVector) {
    data object Home : Dest("home", "Home", Icons.Rounded.Home)
    data object Nutrition : Dest("nutrition", "Nutrition", Icons.Rounded.Restaurant)
    data object Workout : Dest("workout", "Workout", Icons.Rounded.FitnessCenter)
    data object Analytics : Dest("analytics", "Analytics", Icons.Rounded.Analytics)
    data object Profile : Dest("profile", "Profile", Icons.Rounded.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitTrackProTheme {
                FitTrackRoot()
            }
        }
    }
}

@Composable
private fun FitTrackRoot(vm: FitTrackViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val bottomItems = listOf(Dest.Home, Dest.Nutrition, Dest.Workout, Dest.Analytics, Dest.Profile)

    val profile by vm.profile.collectAsStateWithLifecycle()
    val calc by vm.calculation.collectAsStateWithLifecycle()
    val foods by vm.foods.collectAsStateWithLifecycle()
    val todayMeals by vm.todayMeals.collectAsStateWithLifecycle()
    val waterMl by vm.waterMl.collectAsStateWithLifecycle()
    val exercises by vm.exercises.collectAsStateWithLifecycle()
    val routines by vm.routines.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val measurements by vm.measurements.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize().background(FitColors.Background),
        containerColor = FitColors.Background,
        bottomBar = {
            if (currentRoute != "calculator") {
                NavigationBar(containerColor = FitColors.Surface) {
                    bottomItems.forEach { dest ->
                        NavigationBarItem(
                            selected = currentRoute == dest.route,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(Dest.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = FitColors.NeonGreen,
                                selectedTextColor = FitColors.NeonGreen,
                                unselectedIconColor = FitColors.TextMuted,
                                unselectedTextColor = FitColors.TextMuted,
                                indicatorColor = FitColors.NeonGreenDim
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Dest.Home.route,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
            ) {
                composable(Dest.Home.route) {
                    HomeScreen(
                        profile = profile,
                        calc = calc,
                        todayMeals = todayMeals,
                        waterMl = waterMl,
                        onWaterDelta = vm::adjustWater,
                        onOpenCalculator = { navController.navigate("calculator") },
                        onOpenWorkout = { navController.navigate(Dest.Workout.route) },
                        onOpenProfile = { navController.navigate(Dest.Profile.route) }
                    )
                }
                composable(Dest.Nutrition.route) {
                    NutritionScreen(
                        foods = foods,
                        todayMeals = todayMeals,
                        onLogMeal = vm::logMeal,
                        onDeleteMeal = vm::deleteMeal
                    )
                }
                composable(Dest.Workout.route) {
                    WorkoutScreen(
                        routines = routines,
                        exercises = exercises,
                        sessions = sessions,
                        onCompleteQuickSession = vm::logWorkoutSession
                    )
                }
                composable(Dest.Analytics.route) {
                    AnalyticsScreen(
                        measurements = measurements,
                        sessions = sessions
                    )
                }
                composable(Dest.Profile.route) {
                    ProfileScreen(
                        profile = profile,
                        calc = calc,
                        onOpenCalculator = { navController.navigate("calculator") }
                    )
                }
                composable("calculator") {
                    CalculatorScreen(
                        profile = profile,
                        onSave = vm::saveProfile,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
