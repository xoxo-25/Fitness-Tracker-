package com.fittrackpro.app.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fittrackpro.app.data.db.BodyMeasurementEntity
import com.fittrackpro.app.data.db.WorkoutSessionEntity
import com.fittrackpro.app.ui.components.FitCard
import com.fittrackpro.app.ui.theme.FitColors

@Composable
fun AnalyticsScreen(
    measurements: List<BodyMeasurementEntity>,
    sessions: List<WorkoutSessionEntity>
) {
    var range by remember { mutableStateOf("Weekly") }
    val weights = remember(measurements) {
        if (measurements.size >= 2) measurements.map { it.weightKg.toFloat() } else listOf(76.2f, 75.8f, 75.5f, 75.1f, 74.8f, 74.5f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FitColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Body Analytics", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = FitColors.TextPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Weekly", "Monthly").forEach { r ->
                FilterChip(selected = range == r, onClick = { range = r }, label = { Text(r) })
            }
        }
        FitCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Weight Progression ($range)", fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
                Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                    val minW = weights.minOrNull() ?: 0f
                    val maxW = (weights.maxOrNull() ?: 1f).coerceAtLeast(minW + 0.5f)
                    val stepX = if (weights.size > 1) size.width / (weights.size - 1) else size.width
                    val path = Path()
                    weights.forEachIndexed { idx, w ->
                        val x = idx * stepX
                        val norm = (w - minW) / (maxW - minW)
                        val y = size.height - (norm * (size.height - 20f)) - 10f
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(color = FitColors.NeonGreen, radius = 6f, center = Offset(x, y))
                    }
                    drawPath(path = path, color = FitColors.NeonGreen, style = Stroke(width = 5f, cap = StrokeCap.Round))
                }
                Text("Latest: ${weights.last()} kg", fontSize = 12.sp, color = FitColors.TextMuted)
            }
        }
        FitCard {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Workout Consistency", fontWeight = FontWeight.SemiBold, color = FitColors.TextPrimary)
                Text("${sessions.size} total logged sessions", fontSize = 13.sp, color = FitColors.NeonGreen)
                Text("Offline Room database storage active", fontSize = 12.sp, color = FitColors.TextMuted)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
