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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fittrackpro.app.data.db.ExerciseEntity
import com.fittrackpro.app.data.db.WorkoutRoutineEntity
import com.fittrackpro.app.data.db.WorkoutSessionEntity
import com.fittrackpro.app.ui.components.FitCard
import com.fittrackpro.app.ui.theme.FitColors
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(
    routines: List<WorkoutRoutineEntity>,
    exercises: List<ExerciseEntity>,
    sessions: List<WorkoutSessionEntity>,
    onCompleteQuickSession: (String, Int, List<Triple<String, Double, Int>>) -> Unit
) {
    var restSeconds by remember { mutableIntStateOf(0) }
    var restRunning by remember { mutableStateOf(false) }
    var workoutSeconds by remember { mutableIntStateOf(0) }
    var workoutActive by remember { mutableStateOf(false) }

    LaunchedEffect(restRunning, restSeconds) {
        if (restRunning && restSeconds > 0) {
            delay(1000L)
            restSeconds -= 1
            if (restSeconds == 0) restRunning = false
        }
    }

    LaunchedEffect(workoutActive) {
        while (workoutActive) {
            delay(1000L)
            workoutSeconds += 1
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
            Text("Workouts", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = FitColors.TextPrimary)
        }
        item {
            FitCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Session Timer", fontSize = 12.sp, color = FitColors.TextMuted)
                            Text(
                                "%02d:%02d".format(workoutSeconds / 60, workoutSeconds % 60),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = FitColors.TextPrimary
                            )
                        }
                        Button(
                            onClick = {
                                if (workoutActive) {
                                    workoutActive = false
                                    onCompleteQuickSession(
                                        routines.firstOrNull()?.name ?: "Custom Workout",
                                        workoutSeconds,
                                        listOf(Triple("Barbell Bench Press", 60.0, 10))
                                    )
                                    workoutSeconds = 0
                                } else {
                                    workoutActive = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (workoutActive) FitColors.DangerRed else FitColors.NeonGreen,
                                contentColor = FitColors.Background
                            )
                        ) {
                            Text(if (workoutActive) "Finish" else "Start", fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("Rest Timer: ${if (restSeconds > 0) "${restSeconds}s" else "Ready"}", color = FitColors.NeonGreen, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(60, 90, 120).forEach { sec ->
                            FilterChip(
                                selected = restSeconds == sec && restRunning,
                                onClick = { restSeconds = sec; restRunning = true },
                                label = { Text("${sec}s") }
                            )
                        }
                    }
                }
            }
        }
        item {
            Text("Routines", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
        }
        items(routines, key = { "r_${it.id}" }) { r ->
            FitCard {
                Column {
                    Text(r.name, fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
                    Text("${r.focusArea} · ~${r.estimatedMinutes} min", fontSize = 12.sp, color = FitColors.TextMuted)
                }
            }
        }
        item {
            Text("Exercise Library (${exercises.size})", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
        }
        items(exercises, key = { "ex_${it.id}" }) { ex ->
            FitCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(ex.name, color = FitColors.TextPrimary, fontWeight = FontWeight.Medium)
                    Text("${ex.muscleGroup} · ${ex.equipment}", fontSize = 12.sp, color = FitColors.TextMuted)
                }
            }
        }
        if (sessions.isNotEmpty()) {
            item { Text("Recent Sessions", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary) }
            items(sessions, key = { "s_${it.id}" }) { s ->
                FitCard {
                    Column {
                        Text(s.routineName, fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
                        Text("${s.date} · ${s.completedSets} sets · ${s.totalVolumeKg.toInt()} kg vol", fontSize = 12.sp, color = FitColors.TextMuted)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
