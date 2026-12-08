
package com.example.smarthome

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.ViewModelProvider
import com.example.smarthome.navigation.AppNavigation
import com.example.smarthome.ui.theme.SmartHomeTheme
import com.example.smarthome.viewmodel.SmartHomeViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val viewModel = ViewModelProvider(this)
            .get(SmartHomeViewModel::class.java)

        setContent {
            SmartHomeTheme {

                val permissionLauncher =
                    rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        if (granted) {
                            println("Notification permission granted")
                        } else {
                            println("Notification permission denied")
                        }
                    }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= 33) {
                        permissionLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    }
                }

                AppNavigation(viewModel = viewModel)
            }
        }
    }
}
