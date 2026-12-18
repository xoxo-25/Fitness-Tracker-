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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fittrackpro.app.data.db.FoodEntity
import com.fittrackpro.app.data.db.MealLogEntity
import com.fittrackpro.app.ui.components.FitCard
import com.fittrackpro.app.ui.theme.FitColors
import kotlin.math.roundToInt

@Composable
fun NutritionScreen(
    foods: List<FoodEntity>,
    todayMeals: List<MealLogEntity>,
    onLogMeal: (FoodEntity, Double, String) -> Unit,
    onDeleteMeal: (MealLogEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedMealType by remember { mutableStateOf("Breakfast") }
    var filterCategory by remember { mutableStateOf("ALL") }

    val filteredFoods = remember(foods, query, filterCategory) {
        foods.filter { f ->
            val matchQ = query.isBlank() || f.name.contains(query, ignoreCase = true)
            val matchC = when (filterCategory) {
                "INDIAN" -> f.category == "INDIAN"
                "FREQUENT" -> f.isFrequent
                "CUSTOM" -> f.category == "CUSTOM"
                else -> true
            }
            matchQ && matchC
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(FitColors.Background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text("Nutrition Log", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = FitColors.TextPrimary)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Breakfast", "Lunch", "Dinner", "Snacks").forEach { mt ->
                    FilterChip(
                        selected = selectedMealType == mt,
                        onClick = { selectedMealType = mt },
                        label = { Text(mt, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FitColors.NeonGreenDim,
                            selectedLabelColor = FitColors.NeonGreen
                        )
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = FitColors.TextMuted) },
                placeholder = { Text("Search Indian & global foods...", color = FitColors.TextMuted) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FitColors.NeonGreen,
                    unfocusedBorderColor = FitColors.Border,
                    focusedTextColor = FitColors.TextPrimary,
                    unfocusedTextColor = FitColors.TextPrimary
                )
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "All", "INDIAN" to "Indian", "FREQUENT" to "Frequent", "CUSTOM" to "Custom").forEach { (key, label) ->
                    FilterChip(
                        selected = filterCategory == key,
                        onClick = { filterCategory = key },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }
        }
        if (todayMeals.isNotEmpty()) {
            item {
                Text("Logged Today (${todayMeals.size})", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
            }
            items(todayMeals, key = { "log_${it.id}" }) { meal ->
                FitCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(meal.foodName, fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
                            Text(
                                "${meal.mealType} · ${meal.grams.roundToInt()}g · P ${meal.protein.roundToInt()}g / C ${meal.carbs.roundToInt()}g / F ${meal.fat.roundToInt()}g",
                                fontSize = 12.sp,
                                color = FitColors.TextMuted
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${meal.calories.roundToInt()} kcal", color = FitColors.NeonGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            IconButton(onClick = { onDeleteMeal(meal) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = FitColors.TextMuted)
                            }
                        }
                    }
                }
            }
        }
        item {
            Text("Food Database", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
        }
        items(filteredFoods, key = { "food_${it.id}" }) { food ->
            FitCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(food.name, fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
                        Text(
                            "${food.caloriesPer100g.roundToInt()} kcal / 100g · P ${food.proteinPer100g}g · C ${food.carbsPer100g}g · F ${food.fatPer100g}g",
                            fontSize = 11.sp,
                            color = FitColors.TextMuted
                        )
                    }
                    Button(
                        onClick = { onLogMeal(food, food.defaultServingGrams, selectedMealType) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FitColors.NeonGreenDim, contentColor = FitColors.NeonGreen)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
