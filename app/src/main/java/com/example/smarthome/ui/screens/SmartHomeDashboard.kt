
package com.example.smarthome.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

import com.example.smarthome.ui.components.SensorCard
import com.example.smarthome.ui.components.ConnectionStatus
import com.example.smarthome.ui.components.TemperatureGauge
import com.example.smarthome.ui.components.SmartAlert
import com.example.smarthome.ui.components.SafeStatus
import com.example.smarthome.viewmodel.SmartHomeViewModel

private val TextMuted = Color(0xFF829AC4)
private val Blue = Color(0xFF477BFF)
private val Teal = Color(0xFF35D6C5)
private val Purple = Color(0xFFB18CFF)
private val Red = Color(0xFFFF647C)

@Composable
fun SmartHomeDashboard(viewModel: SmartHomeViewModel) {

    val sensor = viewModel.sensorData.value
    val isConnected = viewModel.isConnected.value

    val smokeAlert = sensor.smoke
    val lowTemperatureAlert = sensor.temperature < 20.0
    val highTemperatureAlert = sensor.temperature >= 40.0

    val hasWarning =
        smokeAlert || lowTemperatureAlert || highTemperatureAlert

    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    val greeting = when (hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF080E20),
                        Color(0xFF111A33),
                        Color(0xFF080E20)
                    )
                )
            )
    ) {

        // Background blue glow
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-100).dp, y = (-100).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Blue.copy(alpha = 0.22f),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
        )

        Scaffold(
            containerColor = Color.Transparent
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 24.dp, bottom = 32.dp)
            ) {

                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "SMART LIVING",
                            color = Color(0xFF38BDF8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = greeting,
                            color = Color.White,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Your home at a glance.",
                            color = TextMuted,
                            fontSize = 14.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .shadow(16.dp, CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF743BFF),
                                        Color(0xFF087BFF)
                                    )
                                ),
                                CircleShape
                            )
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.25f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // SUMMARY CHIPS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryChip(
                        icon = Icons.Default.Thermostat,
                        value = "%.1f °C".format(sensor.temperature),
                        accent = Red,
                        modifier = Modifier.weight(1f)
                    )

                    SummaryChip(
                        icon = Icons.Default.WaterDrop,
                        value = "%.0f %%".format(sensor.humidity),
                        accent = Blue,
                        modifier = Modifier.weight(1f)
                    )

                    SummaryChip(
                        icon = Icons.Default.VerifiedUser,
                        value = if (hasWarning) "Warning" else "All Safe",
                        accent = if (hasWarning) Red else Teal,
                        modifier = Modifier.weight(1.15f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // MQTT CONNECTION
                ConnectionStatus(isConnected = isConnected)

                Spacer(modifier = Modifier.height(30.dp))

                // SMART ALERTS
                SectionTitle(
                    title = "Smart Alerts",
                    subtitle = "Live safety monitoring"
                )

                Spacer(modifier = Modifier.height(14.dp))

                AnimatedVisibility(
                    visible = smokeAlert,
                    enter = fadeIn() + expandVertically()
                ) {
                    Column {
                        SmartAlert(
                            title = "SMOKE DETECTED!",
                            message = "Dangerous gas level detected. Check your room immediately.",
                            isDanger = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                AnimatedVisibility(
                    visible = lowTemperatureAlert,
                    enter = fadeIn() + expandVertically()
                ) {
                    Column {
                        SmartAlert(
                            title = "LOW TEMPERATURE",
                            message = "Room temperature is ${"%.1f".format(sensor.temperature)} °C. It is below 20°C.",
                            isDanger = false
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                AnimatedVisibility(
                    visible = highTemperatureAlert,
                    enter = fadeIn() + expandVertically()
                ) {
                    Column {
                        SmartAlert(
                            title = "HIGH TEMPERATURE",
                            message = "Room temperature is ${"%.1f".format(sensor.temperature)} °C. Check the room.",
                            isDanger = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                if (!hasWarning) {
                    SafeStatus()
                }

                Spacer(modifier = Modifier.height(30.dp))

                // TEMPERATURE GAUGE
                SectionTitle(
                    title = "Room Temperature",
                    subtitle = "Live temperature monitoring"
                )

                Spacer(modifier = Modifier.height(14.dp))

                TemperatureGauge(
                    temperature = sensor.temperature.toFloat()
                )

                Spacer(modifier = Modifier.height(30.dp))

                // SENSOR CARDS
                SectionTitle(
                    title = "Environment",
                    subtitle = "Tap a glass card to explore sensor details"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // HUMIDITY
                SensorCard(
                    name = "Humidity",
                    value = "%.1f %%".format(sensor.humidity),
                    icon = Icons.Default.WaterDrop,
                    description = "Air moisture",
                    accentColor = Blue,
                    detail = "The humidity sensor measures the amount of moisture in the room air. Current reading: ${"%.1f".format(sensor.humidity)}%.",
                    progress = sensor.humidity.toFloat() / 100f,
                    progressLabel = "Humidity level"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // MOTION
                SensorCard(
                    name = "Motion",
                    value = if (sensor.motion) "Detected" else "Clear",
                    icon = Icons.Default.DirectionsRun,
                    description = "PIR motion sensor",
                    accentColor = Color(0xFFFFA52F),
                    detail = if (sensor.motion) {
                        "Movement has been detected in the room by the PIR sensor."
                    } else {
                        "No movement is currently detected by the PIR sensor."
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // SMOKE
                SensorCard(
                    name = "Smoke",
                    value = if (sensor.smoke) "DANGER" else "Safe",
                    icon = Icons.Default.Warning,
                    description = "Gas detection",
                    accentColor = if (sensor.smoke) Red else Color(0xFFFF55B8),
                    detail = if (sensor.smoke) {
                        "Warning: the smoke/gas threshold has been exceeded. Check the room immediately."
                    } else {
                        "No smoke warning is currently active. The MQ-2 sensor is monitoring the room."
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // LIGHT LEVEL
                SensorCard(
                    name = "Light Level",
                    value = sensor.light.toString(),
                    icon = Icons.Default.LightMode,
                    description = "Ambient light",
                    accentColor = Purple,
                    detail = "This reading comes from the room's LDR light sensor. It changes as the surrounding light changes.",
                    progress = sensor.light.toFloat() / 4095f,
                    progressLabel = "Light reading"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // GAS LEVEL
                SensorCard(
                    name = "Gas Level",
                    value = sensor.gas.toString(),
                    icon = Icons.Default.Air,
                    description = "MQ-2 sensor reading",
                    accentColor = Purple,
                    detail = "The MQ-2 sensor measures the gas level. The displayed value is the raw sensor reading received from the ESP32.",
                    progress = sensor.gas.toFloat() / 4095f,
                    progressLabel = "Gas sensor reading"
                )

                Spacer(modifier = Modifier.height(30.dp))

                // FOOTER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(Blue.copy(alpha = 0.6f))
                    )

                    Text(
                        text = "  SMART HOME AUTOMATION  ",
                        color = TextMuted,
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(Blue.copy(alpha = 0.6f))
                    )
                }
            }
        }
    }
}

// SUMMARY CHIP
@Composable
private fun SummaryChip(
    icon: ImageVector,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        accent.copy(alpha = 0.20f),
                        Color(0xFF15233F)
                    )
                )
            )
            .border(
                1.dp,
                accent.copy(alpha = 0.35f),
                RoundedCornerShape(30.dp)
            )
            .padding(horizontal = 10.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = value,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

// SECTION TITLE
@Composable
private fun SectionTitle(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            text = title,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = subtitle,
            color = TextMuted,
            fontSize = 13.sp
        )
    }
}
