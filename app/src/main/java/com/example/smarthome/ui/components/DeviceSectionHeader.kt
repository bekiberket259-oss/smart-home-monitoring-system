
package com.example.smarthome.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DeviceSectionHeader(
    totalDevices: Int,
    activeDevices: Int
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

        Box(
            modifier = Modifier
                .size(45.dp)
                .background(
                    Color(0xFF6C8CFF).copy(alpha = 0.15f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Devices,
                contentDescription = "Devices",
                tint = Color(0xFF6C8CFF)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                "Connected Devices",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "$activeDevices of $totalDevices devices active",
                color = Color(0xFF8291AD),
                fontSize = 12.sp
            )
        }

        Text(
            "$activeDevices/$totalDevices",
            color = Color(0xFF35D6C5),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
