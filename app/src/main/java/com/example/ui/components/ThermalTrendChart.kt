package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TemperatureReadingEntity
import com.example.data.model.TemperatureUnit
import com.example.ui.theme.LocalThermalColors
import com.example.ui.theme.appString

@Composable
fun ThermalTrendChart(
    readings: List<TemperatureReadingEntity>,
    unit: TemperatureUnit,
    modifier: Modifier = Modifier
) {
    val thermalColors = LocalThermalColors.current
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val chronological = readings.take(24).reversed()

    val allValues = chronological.flatMap { entity ->
        listOfNotNull(entity.indoorTempC, entity.outdoorTempC).map { unit.convert(it) }
    }

    val minVal = (allValues.minOrNull() ?: 0f) - 2f
    val maxVal = (allValues.maxOrNull() ?: 30f) + 2f
    val span = (maxVal - minVal).coerceAtLeast(4f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = appString(R.string.chart_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendDot(color = thermalColors.indoorAccent, label = appString(R.string.indoor_title))
                LegendDot(color = thermalColors.outdoorAccent, label = appString(R.string.outdoor_title))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .padding(vertical = 4.dp)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val width = size.width
                val height = size.height
                val horizontalPad = 10.dp.toPx()
                val verticalPad = 12.dp.toPx()
                val plotWidth = (width - horizontalPad * 2).coerceAtLeast(1f)
                val plotHeight = (height - verticalPad * 2).coerceAtLeast(1f)

                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                for (step in 0..3) {
                    val y = verticalPad + plotHeight * (step / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(horizontalPad, y),
                        end = Offset(width - horizontalPad, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )
                }

                fun yFor(tempC: Float): Float {
                    val converted = unit.convert(tempC)
                    val ratio = ((converted - minVal) / span).coerceIn(0f, 1f)
                    return verticalPad + plotHeight * (1f - ratio)
                }

                fun xFor(index: Int): Float {
                    return if (chronological.size <= 1) {
                        width / 2f
                    } else {
                        horizontalPad + plotWidth * (index.toFloat() / (chronological.size - 1))
                    }
                }

                fun drawSeries(selector: (TemperatureReadingEntity) -> Float?, color: Color) {
                    val points = chronological.mapIndexedNotNull { index, entity ->
                        selector(entity)?.let { temp -> Offset(xFor(index), yFor(temp)) }
                    }
                    if (points.size >= 2) {
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(
                                width = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                    points.forEach { pt ->
                        drawCircle(color = color, radius = 4.5.dp.toPx(), center = pt)
                        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
                    }
                }

                drawSeries({ it.outdoorTempC }, thermalColors.outdoorAccent)
                drawSeries({ it.indoorTempC }, thermalColors.indoorAccent)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = appString(R.string.chart_min_format, minVal + 2f, unit.symbol),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = appString(R.string.chart_count_format, chronological.size),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = appString(R.string.chart_max_format, maxVal - 2f, unit.symbol),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
