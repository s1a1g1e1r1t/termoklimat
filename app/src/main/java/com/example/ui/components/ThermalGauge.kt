package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.TemperatureUnit
import com.example.ui.theme.LocalThermalColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ThermalArcGauge(
    temperatureCelsius: Float?,
    unit: TemperatureUnit,
    minRangeC: Float,
    maxRangeC: Float,
    accentColor: Color,
    subtitle: String,
    modifier: Modifier = Modifier,
    gaugeSize: Dp = 156.dp
) {
    val thermalColors = LocalThermalColors.current
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    val normalizedTarget = if (temperatureCelsius != null) {
        ((temperatureCelsius - minRangeC) / (maxRangeC - minRangeC)).coerceIn(0.03f, 1f)
    } else {
        0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = normalizedTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "gauge_progress"
    )

    val dynamicGradient = listOf(
        thermalColors.outdoorAccent,
        thermalColors.comfortAccent,
        accentColor
    )

    val formattedValue = unit.format(temperatureCelsius, decimals = 1)

    Box(
        modifier = modifier
            .size(gaugeSize)
            .semantics {
                contentDescription = "$subtitle: $formattedValue"
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = size.minDimension * 0.095f
            val inset = strokeWidth / 2f + 6.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            val startAngle = 140f
            val totalSweep = 260f

            // Background track
            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Active thermal sweep
            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(colors = dynamicGradient),
                    startAngle = startAngle,
                    sweepAngle = totalSweep * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Precision needle dot at arc tip
                val angleRad = (startAngle + totalSweep * animatedProgress) * (PI / 180.0)
                val radius = arcSize.width / 2f
                val centerX = size.width / 2f
                val centerY = size.height / 2f
                val dotX = centerX + (radius * cos(angleRad)).toFloat()
                val dotY = centerY + (radius * sin(angleRad)).toFloat()

                drawCircle(
                    color = accentColor,
                    radius = strokeWidth * 0.72f,
                    center = Offset(dotX, dotY)
                )
                drawCircle(
                    color = Color.White,
                    radius = strokeWidth * 0.34f,
                    center = Offset(dotX, dotY)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = formattedValue,
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
