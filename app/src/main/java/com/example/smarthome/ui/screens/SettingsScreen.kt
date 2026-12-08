
package com.example.smarthome.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smarthome.viewmodel.SmartHomeViewModel

@Composable
fun SettingsScreen(viewModel: SmartHomeViewModel) {

    val isConnected = viewModel.isConnected.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1020))
            .padding(20.dp)
    ) {

        Text(
            "PREFERENCES",
            color = Color(0xFF6C8CFF),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Settings",
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            "Manage your smart home application.",
            color = Color(0xFF8291AD),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        SettingsCard(
            icon = Icons.Default.Wifi,
            title = "MQTT Connection",
            description = "HiveMQ public broker",
            status = if (isConnected) "Connected" else "Disconnected",
            statusColor = if (isConnected) {
                Color(0xFF35D6C5)
            } else {
                Color(0xFFFF647C)
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        SettingsCard(
            icon = Icons.Default.Cloud,
            title = "MQTT Server",
            description = "broker.hivemq.com:1883",
            status = "Server",
            statusColor = Color(0xFF6C8CFF)
        )

        Spacer(modifier = Modifier.height(14.dp))

        SettingsCard(
            icon = Icons.Default.Memory,
            title = "Controller",
            description = "ESP32 Development Board",
            status = "Hardware",
            statusColor = Color(0xFFB18CFF)
        )

        Spacer(modifier = Modifier.height(14.dp))

        SettingsCard(
            icon = Icons.Default.Info,
            title = "Application",
            description = "Smart Home Automation",
            status = "Version 1.0",
            statusColor = Color(0xFF6C8CFF)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            "CONNECTION INFORMATION",
            color = Color(0xFF8291AD),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Sensor topic: ktech/smartroom/demo2019/sensors",
            color = Color(0xFFB7C3DA),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            "Command topic: ktech/smartroom/demo2019/commands",
            color = Color(0xFFB7C3DA),
            fontSize = 12.sp
        )
    }
}

@Composable
private fun SettingsCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    status: String,
    statusColor: Color
) {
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
            tint = statusColor,
            modifier = Modifier.size(27.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                description,
                color = Color(0xFF8291AD),
                fontSize = 12.sp
            )
        }

        Text(
            status,
            color = statusColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
