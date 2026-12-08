
package com.example.smarthome.navigation

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.graphics.vector.ImageVector

import com.example.smarthome.ui.components.BottomNavigationBar
import com.example.smarthome.ui.screens.HomeScreen
import com.example.smarthome.ui.screens.DevicesScreen
import com.example.smarthome.ui.screens.ActivityScreen
import com.example.smarthome.ui.screens.SettingsScreen
import com.example.smarthome.ui.screens.StatisticsScreen
import com.example.smarthome.viewmodel.SmartHomeViewModel
import com.example.smarthome.viewmodel.SensorHistoryViewModel

@Composable
fun AppNavigation(viewModel: SmartHomeViewModel) {

    val navController = rememberNavController()

    // Get the history ViewModel from the current Activity
    val activity = LocalContext.current as ComponentActivity

    val historyViewModel = ViewModelProvider(activity)
        .get(SensorHistoryViewModel::class.java)

    // Bottom navigation items
    val navItems = listOf(
        NavigationItem("Home", "home", Icons.Default.Home),
        NavigationItem("Devices", "devices", Icons.Default.Devices),
        NavigationItem("Activity", "activity", Icons.Default.History),
        NavigationItem("Statistics", "statistics", Icons.Default.ShowChart),
        NavigationItem("Settings", "settings", Icons.Default.Settings)
    )

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                items = navItems,
                currentRoute = currentRoute,
                onItemClick = { item ->

                    navController.navigate(item.route) {

                        popUpTo(
                            navController.graph.findStartDestination().id
                        ) {
                            saveState = true
                        }

                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {

            composable("home") {
                HomeScreen(viewModel)
            }

            composable("devices") {
                DevicesScreen(viewModel)
            }

            composable("activity") {
                ActivityScreen(viewModel)
            }

            composable("statistics") {
                StatisticsScreen(historyViewModel)
            }

            composable("settings") {
                SettingsScreen(viewModel)
            }
        }
    }
}

data class NavigationItem(
    val title: String,
    val route: String,
    val icon: ImageVector
)
