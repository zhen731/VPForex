package com.vpforex.app.ui.forex

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vpforex.app.data.TrendData
import com.vpforex.app.ui.theme.NegativeRed
import com.vpforex.app.ui.theme.PositiveGreen
import kotlin.math.roundToInt

@Composable
fun ForexTrendChart(
    data: TrendData,
    modifier: Modifier = Modifier
) {
    val values = data.values
    val labels = data.labels
    if (values.size < 2) {
        Text(
            text = "暂无足够趋势数据",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(vertical = 16.dp)
        )
        return
    }

    val first = values.first()
    val last = values.last()
    val diffPct = if (first != 0.0) ((last - first) / first) * 100.0 else 0.0
    val isUp = diffPct >= 0.0
    val lineColor = if (isUp) PositiveGreen else NegativeRed

    val minVal = remember(values) { values.min() }
    val maxVal = remember(values) { values.max() }
    val range = (maxVal - minVal).takeIf { it > 0.0 } ?: 1.0

    var selectedIndex by remember(data) { mutableStateOf<Int?>(null) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Header summary or scrubbed point
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val idx = selectedIndex
            if (idx != null && idx in values.indices) {
                Text(
                    text = "${labels[idx]}  ·  ${String.format("%.4f", values[idx])}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                Text(
                    text = "高 ${String.format("%.4f", maxVal)}  低 ${String.format("%.4f", minVal)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = String.format("%+.2f%%", diffPct),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = lineColor
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .pointerInput(values) {
                    detectTapGestures { offset ->
                        val ratio = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        selectedIndex = (ratio * (values.size - 1)).roundToInt()
                    }
                }
                .pointerInput(values) {
                    detectHorizontalDragGestures(
                        onDragEnd = { selectedIndex = null },
                        onDragCancel = { selectedIndex = null }
                    ) { change, _ ->
                        val ratio = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        selectedIndex = (ratio * (values.size - 1)).roundToInt()
                    }
                }
        ) {
            val width = size.width
            val height = size.height
            val padY = 12.dp.toPx()
            val drawHeight = (height - padY * 2).coerceAtLeast(1f)
            val stepX = width / (values.size - 1).coerceAtLeast(1)

            val points = values.mapIndexed { i, v ->
                val x = i * stepX
                val normY = ((v - minVal) / range).toFloat()
                val y = padY + drawHeight * (1f - normY)
                Offset(x, y)
            }

            // Subtle horizontal grid lines
            val gridColor = Color.Gray.copy(alpha = 0.14f)
            for (g in 0..2) {
                val gy = padY + drawHeight * (g / 2f)
                drawLine(gridColor, Offset(0f, gy), Offset(width, gy), strokeWidth = 1.dp.toPx())
            }

            // Line path + fill path
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    lineTo(points[i].x, points[i].y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, height)
                lineTo(points.first().x, height)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.24f), lineColor.copy(alpha = 0.0f)),
                    startY = 0f,
                    endY = height
                )
            )

            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(
                    width = 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Active scrub indicator
            val idx = selectedIndex
            if (idx != null && idx in points.indices) {
                val pt = points[idx]
                drawLine(
                    color = lineColor.copy(alpha = 0.5f),
                    start = Offset(pt.x, 0f),
                    end = Offset(pt.x, height),
                    strokeWidth = 1.dp.toPx()
                )
                drawCircle(color = Color.White, radius = 6.dp.toPx(), center = pt)
                drawCircle(color = lineColor, radius = 4.dp.toPx(), center = pt)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Start & end date labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = labels.first(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = labels.last(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
