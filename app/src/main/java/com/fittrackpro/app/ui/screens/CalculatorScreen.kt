package com.fittrackpro.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fittrackpro.app.data.db.UserProfileEntity
import com.fittrackpro.app.domain.ActivityLevel
import com.fittrackpro.app.domain.FitnessGoal
import com.fittrackpro.app.domain.Gender
import com.fittrackpro.app.domain.NutritionCalculator
import com.fittrackpro.app.ui.components.FitCard
import com.fittrackpro.app.ui.theme.FitColors
import kotlin.math.roundToInt

@Composable
fun CalculatorScreen(
    profile: UserProfileEntity,
    onSave: (UserProfileEntity) -> Unit,
    onBack: () -> Unit
) {
    var ageText by remember(profile.age) { mutableStateOf(profile.age.toString()) }
    var heightText by remember(profile.heightCm) { mutableStateOf(profile.heightCm.toString()) }
    var weightText by remember(profile.currentWeightKg) { mutableStateOf(profile.currentWeightKg.toString()) }
    var targetWeightText by remember(profile.targetWeightKg) { mutableStateOf(profile.targetWeightKg.toString()) }
    var gender by remember(profile.gender) {
        mutableStateOf(runCatching { Gender.valueOf(profile.gender) }.getOrDefault(Gender.MALE))
    }
    var activity by remember(profile.activityLevel) {
        mutableStateOf(runCatching { ActivityLevel.valueOf(profile.activityLevel) }.getOrDefault(ActivityLevel.MODERATELY_ACTIVE))
    }
    var goal by remember(profile.fitnessGoal) {
        mutableStateOf(runCatching { FitnessGoal.valueOf(profile.fitnessGoal) }.getOrDefault(FitnessGoal.FAT_LOSS))
    }
    var manualOverrideText by remember(profile.manualCalorieOverride) {
        mutableStateOf(profile.manualCalorieOverride?.toString() ?: "")
    }
    var proteinPct by remember(profile.proteinPercent) { mutableIntStateOf(profile.proteinPercent) }
    var carbsPct by remember(profile.carbsPercent) { mutableIntStateOf(profile.carbsPercent) }
    val fatPct = (100 - proteinPct - carbsPct).coerceAtLeast(10)

    val age = ageText.toIntOrNull()?.coerceIn(13, 100) ?: profile.age
    val height = heightText.toDoubleOrNull()?.coerceIn(100.0, 250.0) ?: profile.heightCm
    val weight = weightText.toDoubleOrNull()?.coerceIn(30.0, 250.0) ?: profile.currentWeightKg
    val targetWeight = targetWeightText.toDoubleOrNull()?.coerceIn(30.0, 250.0) ?: profile.targetWeightKg
    val manualOverride = manualOverrideText.toIntOrNull()?.takeIf { it >= 1200 }

    val result = NutritionCalculator.calculateFull(
        age = age, gender = gender, heightCm = height,
        startWeightKg = profile.startWeightKg, currentWeightKg = weight, targetWeightKg = targetWeight,
        activityLevel = activity, goal = goal, manualCalorieOverride = manualOverride,
        proteinPercent = proteinPct, carbsPercent = carbsPct, fatPercent = fatPct
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FitColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = FitColors.TextPrimary)
            }
            Text("Calorie & Macro Calculator", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = FitColors.TextPrimary)
        }

        // Results Summary Card
        FitCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Recommended Target", fontSize = 12.sp, color = FitColors.TextMuted)
                Text("${result.activeCalorieTarget} kcal / day", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = FitColors.NeonGreen)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("BMR: ${result.bmr} kcal", color = FitColors.TextSecondary, fontSize = 13.sp)
                    Text("TDEE: ${result.tdee} kcal", color = FitColors.TextSecondary, fontSize = 13.sp)
                }
                val rateSign = if (result.estimatedWeeklyWeightChangeKg > 0) "+" else ""
                Text(
                    "Est. weekly change: $rateSign${"%.2f".format(result.estimatedWeeklyWeightChangeKg)} kg/wk  ·  Progress: ${result.targetWeightProgressPercent.roundToInt()}%",
                    color = FitColors.TextMuted,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("P: ${result.macros.proteinGrams}g (${result.macros.proteinCalories} kcal)", color = FitColors.NeonGreen, fontSize = 12.sp)
                    Text("C: ${result.macros.carbsGrams}g (${result.macros.carbsCalories} kcal)", color = FitColors.CarbsCyan, fontSize = 12.sp)
                    Text("F: ${result.macros.fatGrams}g (${result.macros.fatCalories} kcal)", color = FitColors.FatAmber, fontSize = 12.sp)
                }
            }
        }

        // Biometrics Card
        FitCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Body Metrics", fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Gender.entries.forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = { gender = g },
                            label = { Text(g.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FitColors.NeonGreenDim,
                                selectedLabelColor = FitColors.NeonGreen
                            )
                        )
                    }
                }
                val tfColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FitColors.NeonGreen,
                    unfocusedBorderColor = FitColors.Border,
                    focusedTextColor = FitColors.TextPrimary,
                    unfocusedTextColor = FitColors.TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = ageText, onValueChange = { ageText = it }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = tfColors)
                    OutlinedTextField(value = heightText, onValueChange = { heightText = it }, label = { Text("Height (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), colors = tfColors)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = weightText, onValueChange = { weightText = it }, label = { Text("Current (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), colors = tfColors)
                    OutlinedTextField(value = targetWeightText, onValueChange = { targetWeightText = it }, label = { Text("Target (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), colors = tfColors)
                }
                OutlinedTextField(
                    value = manualOverrideText,
                    onValueChange = { manualOverrideText = it },
                    label = { Text("Manual Calorie Override (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = tfColors
                )
            }
        }

        // Macro Split Card
        FitCard {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Macro Split ($proteinPct% P / $carbsPct% C / $fatPct% F)", fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
                Slider(
                    value = proteinPct.toFloat(),
                    onValueChange = { proteinPct = it.roundToInt().coerceIn(15, 50) },
                    valueRange = 15f..50f,
                    colors = SliderDefaults.colors(thumbColor = FitColors.NeonGreen, activeTrackColor = FitColors.NeonGreen)
                )
                Slider(
                    value = carbsPct.toFloat(),
                    onValueChange = { carbsPct = it.roundToInt().coerceIn(15, 65 - (proteinPct - 25).coerceAtLeast(0)) },
                    valueRange = 15f..60f,
                    colors = SliderDefaults.colors(thumbColor = FitColors.CarbsCyan, activeTrackColor = FitColors.CarbsCyan)
                )
                Text("Macro total: ${result.macros.totalCalories} kcal", fontSize = 12.sp, color = FitColors.TextMuted)
            }
        }

        // Activity & Goal Card
        FitCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Activity Level", fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
                ActivityLevel.entries.forEach { lvl ->
                    FilterChip(
                        selected = activity == lvl,
                        onClick = { activity = lvl },
                        label = { Text("${lvl.label} (${lvl.multiplier}×)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FitColors.NeonGreenDim,
                            selectedLabelColor = FitColors.NeonGreen
                        )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Fitness Goal", fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
                FitnessGoal.entries.forEach { g ->
                    FilterChip(
                        selected = goal == g,
                        onClick = { goal = g },
                        label = { Text("${g.label} — ${g.note}") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FitColors.NeonGreenDim,
                            selectedLabelColor = FitColors.NeonGreen
                        )
                    )
                }
            }
        }

        Text(
            "Note: BMR (Mifflin-St Jeor), TDEE, macro grams, and weekly weight-change rates are estimates based on standard formulas, not exact medical measurements.",
            fontSize = 11.sp,
            color = FitColors.TextMuted,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Button(
            onClick = {
                onSave(
                    profile.copy(
                        age = age, gender = gender.name, heightCm = height,
                        currentWeightKg = weight, targetWeightKg = targetWeight,
                        activityLevel = activity.name, fitnessGoal = goal.name,
                        manualCalorieOverride = manualOverride,
                        proteinPercent = proteinPct, carbsPercent = carbsPct, fatPercent = fatPct
                    )
                )
                onBack()
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FitColors.NeonGreen, contentColor = FitColors.Background)
        ) {
            Text("Save Daily Targets", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
