
package com.example.smarthome.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HistoryLineChart(
    values: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val backgroundColor = Color(0xFF111A2E)
    val gridColor = Color(0xFF26344F)
    val mutedColor = Color(0xFF8291AD)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                backgroundColor,
                RoundedCornerShape(18.dp)
            )
            .padding(16.dp)
    ) {

        if (values.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Waiting for sensor history...",
                    color = mutedColor,
                    fontSize = 13.sp
                )
            }

        } else {

            val minValue = values.minOrNull() ?: 0f
            val maxValue = values.maxOrNull() ?: 1f

            // Prevent division by zero when all readings are equal
            val actualRange = maxValue - minValue
            val range = if (actualRange == 0f) 1f else actualRange

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {

                val left = 8.dp.toPx()
                val right = size.width - 8.dp.toPx()
                val top = 12.dp.toPx()
                val bottom = size.height - 12.dp.toPx()

                val chartWidth = right - left
                val chartHeight = bottom - top

                // Horizontal grid
                for (i in 0..4) {

                    val y = top + chartHeight * i / 4f

                    drawLine(
                        color = gridColor,
                        start = Offset(left, y),
                        end = Offset(right, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Create chart points
                val points = values.mapIndexed { index, value ->

                    val x = if (values.size == 1) {
                        (left + right) / 2f
                    } else {
                        left + index.toFloat() /
                                (values.size - 1) * chartWidth
                    }

                    val normalized = (value - minValue) / range

                    val y = if (actualRange == 0f) {
                        (top + bottom) / 2f
                    } else {
                        bottom - normalized * chartHeight
                    }

                    Offset(x, y)
                }

                // Draw line
                if (points.size > 1) {

                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)

                        points.drop(1).forEach {
                            lineTo(it.x, it.y)
                        }
                    }

                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )
                }

                // Draw points
                points.forEach { point ->

                    drawCircle(
                        color = lineColor.copy(alpha = 0.2f),
                        radius = 8.dp.toPx(),
                        center = point
                    )

                    drawCircle(
                        color = lineColor,
                        radius = 4.dp.toPx(),
                        center = point
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Oldest",
                    color = mutedColor,
                    fontSize = 11.sp
                )

                Text(
                    "Latest",
                    color = mutedColor,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Min: %.1f   Max: %.1f".format(minValue, maxValue),
                color = mutedColor,
                fontSize = 11.sp
            )
        }
    }
}
