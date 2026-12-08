
package com.example.smarthome.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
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
fun SmartAlert(
    title: String,
    message: String,
    isDanger: Boolean
) {
    val alertColor = if (isDanger) {
        Color(0xFFFF647C)
    } else {
        Color(0xFFFFA94D)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                alertColor.copy(alpha = 0.12f),
                RoundedCornerShape(18.dp)
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = "Alert",
            tint = alertColor,
            modifier = Modifier.size(30.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text = title,
                color = alertColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = message,
                color = Color(0xFFB7C3DA),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun SafeStatus() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color(0xFF35D6C5).copy(alpha = 0.10f),
                RoundedCornerShape(18.dp)
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Safe",
            tint = Color(0xFF35D6C5),
            modifier = Modifier.size(28.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                "Everything looks good",
                color = Color(0xFF35D6C5),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Text(
                "No active safety alerts.",
                color = Color(0xFFB7C3DA),
                fontSize = 12.sp
            )
        }
    }
}
