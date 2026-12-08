
package com.example.smarthome.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smarthome.viewmodel.SmartHomeViewModel

@Composable
fun ActivityScreen(viewModel: SmartHomeViewModel) {

    val sensor = viewModel.sensorData.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1020))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 28.dp, bottom = 35.dp)
    ) {

        Text(
            "ACTIVITY MONITOR",
            color = Color(0xFF6C8CFF),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Room Activity",
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            "Current sensor activity in your home.",
            color = Color(0xFF8291AD),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        ActivityCard(
            title = "Motion Detection",
            status = if (sensor.motion) "Motion detected" else "No movement",
            icon = Icons.Default.DirectionsRun,
            active = sensor.motion
        )

        Spacer(modifier = Modifier.height(14.dp))

        ActivityCard(
            title = "Smoke Detection",
            status = if (sensor.smoke) "Smoke warning!" else "Air is safe",
            icon = Icons.Default.Warning,
            active = sensor.smoke
        )

        Spacer(modifier = Modifier.height(14.dp))

        ActivityCard(
            title = "Room Light",
            status = if (sensor.roomLight) "Light is ON" else "Light is OFF",
            icon = Icons.Default.LightMode,
            active = sensor.roomLight
        )

        Spacer(modifier = Modifier.height(14.dp))

        ActivityCard(
            title = "Fan",
            status = if (sensor.fan) "Fan is running" else "Fan is OFF",
            icon = Icons.Default.Air,
            active = sensor.fan
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            "LIVE SENSOR STATUS",
            color = Color(0xFF8291AD),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        SensorValue("Temperature", "%.1f °C".format(sensor.temperature))
        SensorValue("Humidity", "%.1f %%".format(sensor.humidity))
        SensorValue("Gas Level", sensor.gas.toString())
        SensorValue("Light Level", sensor.light.toString())

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            "SMART HOME AUTOMATION",
            color = Color(0xFF8291AD),
            fontSize = 10.sp,
            letterSpacing = 2.sp
        )
    }
}

@Composable
private fun SensorValue(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = Color(0xFFB7C3DA),
            fontSize = 14.sp
        )

        Text(
            value,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ActivityCard(
    title: String,
    status: String,
    icon: ImageVector,
    active: Boolean
) {
    val accent = if (active) {
        Color(0xFFFF647C)
    } else {
        Color(0xFF35D6C5)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color(0xFF182541),
                RoundedCornerShape(18.dp)
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accent,
            modifier = Modifier.size(28.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {

            Text(
                title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                status,
                color = accent,
                fontSize = 12.sp
            )
        }

        Box(
            modifier = Modifier
                .size(9.dp)
                .background(accent, RoundedCornerShape(50))
        )
    }
}
