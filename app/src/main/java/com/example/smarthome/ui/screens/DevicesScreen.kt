
package com.example.smarthome.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.smarthome.ui.components.DeviceControl
import com.example.smarthome.ui.components.DeviceSectionHeader
import com.example.smarthome.viewmodel.SmartHomeViewModel

@Composable
fun DevicesScreen(viewModel: SmartHomeViewModel) {

    val lightOn = viewModel.lightOn.value
    val fanOn = viewModel.fanOn.value

    val lightAuto = viewModel.lightAutoMode.value
    val fanAuto = viewModel.fanAutoMode.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 28.dp, bottom = 30.dp)
    ) {

        // HEADER
        Text(
            text = "MY DEVICES",
            color = Color(0xFF6C8CFF),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Device Control",
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Manage your smart home devices.",
            color = Color(0xFF8291AD),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        DeviceSectionHeader(
            totalDevices = 2,
            activeDevices = listOf(lightOn, fanOn).count { it }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // =========================
        // LIGHTING SECTION
        // =========================

        Text(
            text = "LIGHTING",
            color = Color(0xFF8291AD),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        ModeSelector(
            isAuto = lightAuto,
            onAuto = { viewModel.setLightAuto() },
            onManual = { viewModel.setLightManual() }
        )

        Spacer(modifier = Modifier.height(12.dp))

        DeviceControl(
            name = "Room Light",
            isOn = lightOn,
            onToggle = { state ->
                if (!lightAuto) {
                    viewModel.toggleLight(state)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (lightAuto) {
                "AUTO MODE • Motion detection controls the light"
            } else {
                "MANUAL MODE • You control the light"
            },
            color = if (lightAuto)
                Color(0xFF35D6C5)
            else
                Color(0xFFFFB86B),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // =========================
        // CLIMATE SECTION
        // =========================

        Text(
            text = "CLIMATE",
            color = Color(0xFF8291AD),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        ModeSelector(
            isAuto = fanAuto,
            onAuto = { viewModel.setFanAuto() },
            onManual = { viewModel.setFanManual() }
        )

        Spacer(modifier = Modifier.height(12.dp))

        DeviceControl(
            name = "Fan",
            isOn = fanOn,
            onToggle = { state ->
                if (!fanAuto) {
                    viewModel.toggleFan(state)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (fanAuto) {
                "AUTO MODE • Temperature controls the fan"
            } else {
                "MANUAL MODE • You control the fan"
            },
            color = if (fanAuto)
                Color(0xFF35D6C5)
            else
                Color(0xFFFFB86B),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Changes are sent to your ESP32 through MQTT.",
            color = Color(0xFF8291AD),
            fontSize = 12.sp
        )
    }
}

// =========================
// AUTO / MANUAL SELECTOR
// =========================

@Composable
private fun ModeSelector(
    isAuto: Boolean,
    onAuto: () -> Unit,
    onManual: () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        ModeButton(
            text = "AUTO",
            selected = isAuto,
            onClick = onAuto,
            modifier = Modifier.weight(1f)
        )

        ModeButton(
            text = "MANUAL",
            selected = !isAuto,
            onClick = onManual,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ModeButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Button(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected)
                Color(0xFF526FEA)
            else
                Color(0xFF1B2740),
            contentColor = Color.White
        )
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
