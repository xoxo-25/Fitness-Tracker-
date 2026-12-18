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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fittrackpro.app.data.db.UserProfileEntity
import com.fittrackpro.app.domain.CalorieCalculationResult
import com.fittrackpro.app.ui.components.FitCard
import com.fittrackpro.app.ui.theme.FitColors

@Composable
fun ProfileScreen(
    profile: UserProfileEntity,
    calc: CalorieCalculationResult,
    onOpenCalculator: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FitColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Profile & Tools", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = FitColors.TextPrimary)
        FitCard {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(profile.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = FitColors.TextPrimary)
                Text("${profile.age} yrs · ${profile.heightCm} cm · ${profile.currentWeightKg} kg → ${profile.targetWeightKg} kg", fontSize = 13.sp, color = FitColors.TextMuted)
                Text("Daily Target: ${calc.activeCalorieTarget} kcal (P ${calc.macros.proteinGrams}g / C ${calc.macros.carbsGrams}g / F ${calc.macros.fatGrams}g)", fontSize = 12.sp, color = FitColors.NeonGreen)
            }
        }
        FitCard(onClick = onOpenCalculator) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, tint = FitColors.NeonGreen)
                    Column {
                        Text("Advanced Calorie Calculator", fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
                        Text("BMR, TDEE, goals & macro split", fontSize = 12.sp, color = FitColors.TextMuted)
                    }
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = FitColors.TextMuted)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
