package com.example.ksheerasagara.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class PieSlice(val label: String, val value: Double, val color: Color)

@Composable
fun PieChart(
    slices: List<PieSlice>,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    strokeWidth: Dp = 32.dp
) {
    val total = slices.sumOf { it.value }.takeIf { it > 0 } ?: 1.0

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 900, easing = EaseOutCubic),
        label = "pie_anim"
    )

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(size)) {
                var startAngle = -90f
                slices.forEach { slice ->
                    val sweep = (slice.value / total * 360f * animProgress).toFloat()
                    drawArc(
                        color      = slice.color,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter  = false,
                        style      = Stroke(width = strokeWidth.toPx()),
                        topLeft    = Offset(strokeWidth.toPx() / 2, strokeWidth.toPx() / 2),
                        size       = Size(
                            this.size.width  - strokeWidth.toPx(),
                            this.size.height - strokeWidth.toPx()
                        )
                    )
                    startAngle += sweep
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        // Legend
        slices.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { slice ->
                    LegendItem(slice, total)
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RowScope.LegendItem(slice: PieSlice, total: Double) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f).padding(vertical = 3.dp, horizontal = 4.dp)
    ) {
        Canvas(modifier = Modifier.size(10.dp)) {
            drawCircle(color = slice.color)
        }
        Spacer(Modifier.width(6.dp))
        Column {
            Text(
                text  = slice.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text  = "%.1f%%".format(slice.value / total * 100),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = slice.color
            )
        }
    }
}
