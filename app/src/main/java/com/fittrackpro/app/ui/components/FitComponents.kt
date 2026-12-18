package com.fittrackpro.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fittrackpro.app.ui.theme.FitColors

@Composable
fun FitCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = FitColors.Surface),
            border = BorderStroke(1.dp, FitColors.Border)
        ) {
            Box(modifier = Modifier.padding(16.dp)) { content() }
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = FitColors.Surface),
            border = BorderStroke(1.dp, FitColors.Border)
        ) {
            Box(modifier = Modifier.padding(16.dp)) { content() }
        }
    }
}

@Composable
fun CalorieProgressRing(
    consumed: Int,
    target: Int,
    modifier: Modifier = Modifier,
    size: Dp = 176.dp,
    strokeWidth: Dp = 14.dp
) {
    val safeTarget = target.coerceAtLeast(1)
    val rawProgress = (consumed.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 650),
        label = "ring"
    )
    val remaining = target - consumed

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = FitColors.SurfaceElevated,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = if (remaining < 0) FitColors.DangerRed else FitColors.NeonGreen,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (remaining >= 0) "$remaining" else "+${-remaining}",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = if (remaining < 0) FitColors.DangerRed else FitColors.TextPrimary
            )
            Text(
                text = if (remaining >= 0) "kcal remaining" else "kcal over",
                fontSize = 12.sp,
                color = FitColors.TextMuted
            )
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    consumedGrams: Int,
    targetGrams: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val pct = (consumedGrams.toFloat() / targetGrams.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animPct by animateFloatAsState(targetValue = pct, animationSpec = tween(500), label = label)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 12.sp, color = FitColors.TextSecondary, fontWeight = FontWeight.Medium)
            Text("${consumedGrams}/${targetGrams}g", fontSize = 12.sp, color = FitColors.TextMuted)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(FitColors.SurfaceElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animPct)
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(accentColor)
            )
        }
    }
}
