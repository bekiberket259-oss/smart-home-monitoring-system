

package com.example.smarthome.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smarthome.ui.components.HistoryLineChart
import com.example.smarthome.viewmodel.SensorHistoryViewModel

private val Background = Color(0xFF0B1020)
private val CardBackground = Color(0xFF111A2E)
private val TextMuted = Color(0xFF8291AD)
private val Blue = Color(0xFF6C8CFF)
private val Teal = Color(0xFF35D6C5)
private val Purple = Color(0xFFB18CFF)
private val Orange = Color(0xFFFFA94D)

@Composable
fun StatisticsScreen(
    viewModel: SensorHistoryViewModel
) {
    val history by viewModel.sensorHistory.collectAsState()
    val readingCount by viewModel.readingCount.collectAsState()

    // Display oldest readings first
    val chartHistory = history.reversed()

    // Debug database records
    Log.d(
        "SMART_HISTORY",
        "Total records: ${history.size}, Chart records: ${chartHistory.size}"
    )

    val temperatures = chartHistory.map {
        it.temperature.toFloat()
    }

    val humidities = chartHistory.map {
        it.humidity.toFloat()
    }

    val gasLevels = chartHistory.map {
        it.gas.toFloat()
    }

    val averageTemperature =
        temperatures.takeIf { it.isNotEmpty() }
            ?.average()?.toFloat() ?: 0f

    val highestTemperature =
        temperatures.maxOrNull() ?: 0f

    val lowestTemperature =
        temperatures.minOrNull() ?: 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 32.dp)
    ) {

        Text(
            "SMART ANALYTICS",
            color = Blue,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Statistics",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Understand your home's sensor history.",
            color = TextMuted,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // SAVED READINGS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    CardBackground,
                    RoundedCornerShape(18.dp)
                )
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Storage,
                contentDescription = "Database",
                tint = Blue,
                modifier = Modifier.size(34.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    "Saved Sensor Readings",
                    color = TextMuted,
                    fontSize = 13.sp
                )

                Text(
                    readingCount.toString(),
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // TEMPERATURE SUMMARY
        SectionHeading(
            "Temperature Overview",
            "Room temperature statistics"
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(Modifier.weight(1f)) {
                SummaryCard(
                    "Average",
                    "%.1f°C".format(averageTemperature),
                    Icons.Default.Thermostat,
                    Orange
                )
            }

            Box(Modifier.weight(1f)) {
                SummaryCard(
                    "Highest",
                    "%.1f°C".format(highestTemperature),
                    Icons.Default.TrendingUp,
                    Color(0xFFFF647C)
                )
            }

            Box(Modifier.weight(1f)) {
                SummaryCard(
                    "Lowest",
                    "%.1f°C".format(lowestTemperature),
                    Icons.Default.TrendingDown,
                    Teal
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // TEMPERATURE CHART
        SectionHeading(
            "Temperature History",
            "Changes in room temperature"
        )

        Spacer(modifier = Modifier.height(12.dp))

        HistoryLineChart(
            values = temperatures,
            lineColor = Orange
        )

        Spacer(modifier = Modifier.height(24.dp))

        // HUMIDITY CHART
        SectionHeading(
            "Humidity History",
            "Changes in air moisture"
        )

        Spacer(modifier = Modifier.height(12.dp))

        HistoryLineChart(
            values = humidities,
            lineColor = Teal
        )

        Spacer(modifier = Modifier.height(24.dp))

        // GAS CHART
        SectionHeading(
            "Gas Level History",
            "MQ-2 sensor readings"
        )

        Spacer(modifier = Modifier.height(12.dp))

        HistoryLineChart(
            values = gasLevels,
            lineColor = Purple
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "DATA STORED LOCALLY ON YOUR DEVICE",
            modifier = Modifier.fillMaxWidth(),
            color = TextMuted,
            fontSize = 10.sp,
            letterSpacing = 1.5.sp
        )
    }
}

@Composable
private fun SectionHeading(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            title,
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            subtitle,
            color = TextMuted,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                CardBackground,
                RoundedCornerShape(16.dp)
            )
            .padding(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = color,
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            title,
            color = TextMuted,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            value,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
