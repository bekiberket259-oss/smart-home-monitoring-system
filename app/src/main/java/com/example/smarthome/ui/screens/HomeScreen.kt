
package com.example.smarthome.ui.screens

import androidx.compose.runtime.Composable
import com.example.smarthome.viewmodel.SmartHomeViewModel

@Composable
fun HomeScreen(viewModel: SmartHomeViewModel) {
    SmartHomeDashboard(viewModel)
}
