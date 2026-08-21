package com.example.chocoline.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun SimpleBarChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    if (values.isEmpty()) return
    val max = values.max().coerceAtLeast(1f)
    Canvas(modifier.fillMaxWidth().height(180.dp)) {
        val gap = size.width * 0.04f
        val barWidth = ((size.width - gap * (values.size + 1)) / values.size).coerceAtLeast(8f)
        values.forEachIndexed { index, value ->
            val h = (value / max) * (size.height * 0.9f)
            val x = gap + index * (barWidth + gap)
            drawRoundRect(
                color = color,
                topLeft = Offset(x, size.height - h),
                size = Size(barWidth, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f),
            )
        }
    }
}

@Composable
fun SimpleLineChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.tertiary,
) {
    if (values.isEmpty()) return
    val max = values.max().coerceAtLeast(1f)
    Canvas(modifier.fillMaxWidth().height(180.dp)) {
        val path = Path()
        values.forEachIndexed { index, value ->
            val x = if (values.size == 1) size.width / 2 else size.width * index / (values.size - 1)
            val y = size.height - (value / max) * (size.height * 0.9f)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(color, radius = 8f, center = Offset(x, y))
        }
        drawPath(path, color, style = Stroke(width = 6f))
    }
}
