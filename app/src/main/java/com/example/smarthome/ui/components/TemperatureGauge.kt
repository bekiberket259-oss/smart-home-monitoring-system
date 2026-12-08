
package com.example.smarthome.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import java.util.Locale

// ======================================
// GAUGE COLORS
// ======================================

private data class GaugeColors(
    val cool: Color,
    val comfortable: Color,
    val warm: Color,
    val hot: Color,
    val track: Color,
    val label: Color,
    val value: Color
)

// ======================================
// TEMPERATURE GAUGE
// ======================================

@Composable
fun TemperatureGauge(
    temperature: Float,
    modifier: Modifier = Modifier
) {

    val colorScheme = MaterialTheme.colorScheme

    val colors = GaugeColors(
        cool = Color(0xFF38BDF8),
        comfortable = colorScheme.secondary,
        warm = Color(0xFFFFA94D),
        hot = colorScheme.error,
        track = colorScheme.surfaceVariant,
        label = colorScheme.onSurfaceVariant,
        value = colorScheme.onSurface
    )

    // ==================================
    // TEMPERATURE PROGRESS
    // ==================================

    val targetProgress =
        (temperature / 100f).coerceIn(0f, 1f)

    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(
            durationMillis = 1000
        ),
        label = "temperatureProgress"
    )

    // ==================================
    // TEMPERATURE COLOR
    // ==================================

    val targetColor = when {
        temperature < 18f -> colors.cool
        temperature < 30f -> colors.comfortable
        temperature < 40f -> colors.warm
        else -> colors.hot
    }

    val gaugeColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(
            durationMillis = 900
        ),
        label = "temperatureColor"
    )

    // ==================================
    // GRADIENT TRACK COLORS
    // ==================================

    val gradientColors = listOf(
        colors.cool,
        colors.comfortable,
        colors.warm,
        colors.hot
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ==================================
        // GAUGE AREA
        // ==================================

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.6f)
        ) {

            val gaugeHeight = maxHeight

            // ==================================
            // DRAW GAUGE
            // ==================================

            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {

                        val centerX = size.width / 2f

                        val centerY = size.height * 0.84f

                        val radius = min(
                            size.width * 0.40f,
                            size.height * 0.70f
                        )

                        val strokeWidth = 17.dp.toPx()

                        val arcTopLeft = Offset(
                            centerX - radius,
                            centerY - radius
                        )

                        val arcSize = androidx.compose.ui.geometry.Size(
                            radius * 2f,
                            radius * 2f
                        )

                        val trackBrush = Brush.sweepGradient(
                            colors = gradientColors,
                            center = Offset(centerX, centerY)
                        )

                        // ==================================
                        // PRECOMPUTE TICK GEOMETRY
                        // ==================================

                        data class GaugeTick(
                            val start: Offset,
                            val end: Offset,
                            val major: Boolean
                        )

                        val ticks = (0..100 step 10).map { value ->

                            val angle = Math.toRadians(
                                180.0 + value * 1.8
                            )

                            val major = value % 20 == 0

                            val outerRadius =
                                radius - strokeWidth / 2f

                            val innerRadius =
                                outerRadius -
                                        if (major) {
                                            13.dp.toPx()
                                        } else {
                                            7.dp.toPx()
                                        }

                            val start = Offset(
                                centerX +
                                        outerRadius * cos(angle).toFloat(),

                                centerY +
                                        outerRadius * sin(angle).toFloat()
                            )

                            val end = Offset(
                                centerX +
                                        innerRadius * cos(angle).toFloat(),

                                centerY +
                                        innerRadius * sin(angle).toFloat()
                            )

                            GaugeTick(
                                start = start,
                                end = end,
                                major = major
                            )
                        }

                        // ==================================
                        // DRAWING
                        // ==================================

                        onDrawBehind {

                            // Gradient background track

                            drawArc(
                                brush = trackBrush,
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = strokeWidth,
                                    cap = StrokeCap.Round
                                )
                            )

                            // Animated progress arc

                            drawArc(
                                color = gaugeColor,
                                startAngle = 180f,
                                sweepAngle = progress * 180f,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = strokeWidth,
                                    cap = StrokeCap.Round
                                )
                            )

                            // Tick marks

                            ticks.forEach { tick ->

                                drawLine(
                                    color = colors.label.copy(
                                        alpha = if (tick.major) 0.75f else 0.35f
                                    ),
                                    start = tick.start,
                                    end = tick.end,
                                    strokeWidth = if (tick.major) {
                                        2.dp.toPx()
                                    } else {
                                        1.dp.toPx()
                                    },
                                    cap = StrokeCap.Round
                                )
                            }

                            // Animated progress thumb

                            val angle = Math.toRadians(
                                180.0 + progress * 180f
                            )

                            val thumbPosition = Offset(
                                centerX +
                                        radius * cos(angle).toFloat(),

                                centerY +
                                        radius * sin(angle).toFloat()
                            )

                            // Thumb glow

                            drawCircle(
                                color = gaugeColor.copy(
                                    alpha = 0.22f
                                ),
                                radius = 15.dp.toPx(),
                                center = thumbPosition
                            )

                            // Thumb border

                            drawCircle(
                                color = colors.value,
                                radius = 9.dp.toPx(),
                                center = thumbPosition
                            )

                            // Thumb center

                            drawCircle(
                                color = gaugeColor,
                                radius = 5.dp.toPx(),
                                center = thumbPosition
                            )
                        }
                    }
            )

            // ==================================
            // TEMPERATURE VALUE
            // ==================================

            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = gaugeHeight * 0.17f),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {

                Text(
                    text = String.format(
                        Locale.US,
                        "%.1f",
                        temperature
                    ),
                    color = colors.value,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 42.sp
                )

                Spacer(
                    modifier = Modifier.width(5.dp)
                )

                Text(
                    text = "°C",
                    color = gaugeColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        bottom = 5.dp
                    )
                )
            }
        }

        // ==================================
        // GAUGE LABELS
        // ==================================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = "0°C",
                color = colors.label,
                fontSize = 12.sp
            )

            Text(
                text = "100°C",
                color = colors.label,
                fontSize = 12.sp
            )
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        // ==================================
        // TEMPERATURE DESCRIPTION
        // ==================================

        Text(
            text = when {
                temperature < 18f ->
                    "Cool Environment"

                temperature < 30f ->
                    "Comfortable Temperature"

                temperature < 40f ->
                    "Warm Environment"

                else ->
                    "High Temperature"
            },
            color = gaugeColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
