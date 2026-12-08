
package com.example.smarthome.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DeviceControl(
    name: String,
    isOn: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val accent = when (name.lowercase()) {
        "fan" -> Color(0xFF35D6C5)
        else -> Color(0xFF6C8CFF)
    }

    val icon = when (name.lowercase()) {
        "fan" -> "✥"
        else -> "☼"
    }

    val animatedColor by animateColorAsState(
        targetValue = if (isOn) accent else Color(0xFF8291AD),
        animationSpec = spring(),
        label = "deviceColor"
    )

    val animatedScale by animateFloatAsState(
        targetValue = if (isOn) 1.04f else 1f,
        animationSpec = spring(),
        label = "deviceScale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(animatedScale),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF111A2E)
        ),
        border = BorderStroke(
            1.dp,
            animatedColor.copy(alpha = if (isOn) 0.5f else 0.15f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // DEVICE ICON

            Box(
                modifier = Modifier
                    .size(55.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                animatedColor.copy(alpha = 0.25f),
                                animatedColor.copy(alpha = 0.08f)
                            )
                        ),
                        shape = RoundedCornerShape(17.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = icon,
                    fontSize = 30.sp,
                    color = animatedColor
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // DEVICE INFORMATION

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = name,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(5.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(
                                if (isOn) Color(0xFF35D6C5)
                                else Color(0xFF8291AD),
                                CircleShape
                            )
                    )

                    Spacer(modifier = Modifier.width(7.dp))

                    Text(
                        text = if (isOn) "Running" else "Switched off",
                        color = if (isOn) Color(0xFF35D6C5)
                        else Color(0xFF8291AD),
                        fontSize = 12.sp
                    )
                }
            }

            // SWITCH

            Switch(
                checked = isOn,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF536FE0),
                    uncheckedThumbColor = Color(0xFF8291AD),
                    uncheckedTrackColor = Color(0xFF26344F)
                )
            )
        }
    }
}
