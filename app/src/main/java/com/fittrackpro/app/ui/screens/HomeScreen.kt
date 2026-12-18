package com.fittrackpro.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fittrackpro.app.data.db.MealLogEntity
import com.fittrackpro.app.data.db.UserProfileEntity
import com.fittrackpro.app.domain.CalorieCalculationResult
import com.fittrackpro.app.ui.components.CalorieProgressRing
import com.fittrackpro.app.ui.components.FitCard
import com.fittrackpro.app.ui.components.MacroProgressBar
import com.fittrackpro.app.ui.theme.FitColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    profile: UserProfileEntity,
    calc: CalorieCalculationResult,
    todayMeals: List<MealLogEntity>,
    waterMl: Int,
    onWaterDelta: (Int) -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenWorkout: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val consumedKcal = todayMeals.sumOf { it.calories }.roundToInt()
    val consumedP = todayMeals.sumOf { it.protein }.roundToInt()
    val consumedC = todayMeals.sumOf { it.carbs }.roundToInt()
    val consumedF = todayMeals.sumOf { it.fat }.roundToInt()
    val dateLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FitColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(dateLabel, fontSize = 12.sp, color = FitColors.TextMuted)
                Text(
                    "Hi, ${profile.name}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = FitColors.TextPrimary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(FitColors.Surface)
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = FitColors.TextSecondary, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(FitColors.NeonGreenDim)
                        .clickable(onClick = onOpenProfile),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = "Profile", tint = FitColors.NeonGreen, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Daily Calorie Summary Card
        FitCard {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily Energy", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
                    Text("Target ${calc.activeCalorieTarget} kcal", fontSize = 12.sp, color = FitColors.NeonGreen)
                }
                Spacer(modifier = Modifier.height(14.dp))
                CalorieProgressRing(consumed = consumedKcal, target = calc.activeCalorieTarget)
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$consumedKcal", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FitColors.TextPrimary)
                        Text("Consumed", fontSize = 11.sp, color = FitColors.TextMuted)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${calc.tdee}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FitColors.TextPrimary)
                        Text("TDEE Est.", fontSize = 11.sp, color = FitColors.TextMuted)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${profile.currentWeightKg} kg", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FitColors.TextPrimary)
                        Text("Weight", fontSize = 11.sp, color = FitColors.TextMuted)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MacroProgressBar("Protein", consumedP, calc.macros.proteinGrams, FitColors.NeonGreen, Modifier.weight(1f))
                    MacroProgressBar("Carbs", consumedC, calc.macros.carbsGrams, FitColors.CarbsCyan, Modifier.weight(1f))
                    MacroProgressBar("Fats", consumedF, calc.macros.fatGrams, FitColors.FatAmber, Modifier.weight(1f))
                }
            }
        }

        // Prominent Calculator Shortcut
        FitCard(onClick = onOpenCalculator) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FitColors.NeonGreenDim),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Calculate, contentDescription = null, tint = FitColors.NeonGreen)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Calorie & Macro Calculator", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = FitColors.TextPrimary)
                        Text("BMR ${calc.bmr} · TDEE ${calc.tdee} · Adjust target", fontSize = 12.sp, color = FitColors.TextMuted)
                    }
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = FitColors.TextMuted)
            }
        }

        // Today's Workout Card
        FitCard(onClick = onOpenWorkout) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FitColors.SurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = FitColors.NeonGreen)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Today's Workout", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = FitColors.TextPrimary)
                        Text("Push Day · Chest, Shoulders, Triceps", fontSize = 12.sp, color = FitColors.TextMuted)
                    }
                }
                Text("Start", color = FitColors.NeonGreen, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }

        // Water Intake Card
        FitCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = FitColors.WaterBlue, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Water Intake", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = FitColors.TextPrimary)
                        Text("$waterMl / ${profile.waterGoalMl} ml", fontSize = 12.sp, color = FitColors.TextMuted)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { onWaterDelta(-250) }) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Remove 250ml", tint = FitColors.TextSecondary)
                    }
                    IconButton(
                        onClick = { onWaterDelta(250) },
                        modifier = Modifier.clip(CircleShape).background(FitColors.NeonGreenDim)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add 250ml", tint = FitColors.NeonGreen)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
