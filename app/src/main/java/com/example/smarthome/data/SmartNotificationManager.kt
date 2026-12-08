
package com.example.smarthome.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.smarthome.R

class SmartNotificationManager(
    private val context: Context
) {

    companion object {
        private const val CHANNEL_ID = "smart_home_alerts"
        private const val SMOKE_NOTIFICATION_ID = 1001
        private const val TEMPERATURE_NOTIFICATION_ID = 1002
    }

    private var smokeWasActive = false
    private var temperatureStatus = "normal"

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Smart Home Safety Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Smoke and temperature warnings"
            }

            val manager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }

    private fun hasNotificationPermission(): Boolean {
        return Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
    }

    fun showSmokeAlert(isDetected: Boolean) {
        if (isDetected && !smokeWasActive) {
            if (hasNotificationPermission()) {
                val notification = NotificationCompat.Builder(
                    context,
                    CHANNEL_ID
                )
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("SMOKE DETECTED!")
                    .setContentText(
                        "Dangerous gas level detected. Check your room immediately."
                    )
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setAutoCancel(true)
                    .build()

                NotificationManagerCompat.from(context).notify(
                    SMOKE_NOTIFICATION_ID,
                    notification
                )
            }
        }

        if (!isDetected && smokeWasActive) {
            NotificationManagerCompat.from(context)
                .cancel(SMOKE_NOTIFICATION_ID)
        }

        smokeWasActive = isDetected
    }

    fun showTemperatureAlert(temperature: Double) {

        val newStatus = when {
            temperature < 20.0 -> "low"
            temperature >= 40.0 -> "high"
            else -> "normal"
        }

        // Notify only when temperature enters a different warning state.
        if (newStatus != temperatureStatus) {

            if (newStatus == "normal") {
                NotificationManagerCompat.from(context)
                    .cancel(TEMPERATURE_NOTIFICATION_ID)
            } else if (hasNotificationPermission()) {

                val title: String
                val message: String

                if (newStatus == "low") {
                    title = "LOW TEMPERATURE"
                    message = "Room temperature is %.1f °C. It is below 20°C."
                        .format(temperature)
                } else {
                    title = "HIGH TEMPERATURE"
                    message = "Room temperature is %.1f °C. It has reached 40°C or higher."
                        .format(temperature)
                }

                val notification = NotificationCompat.Builder(
                    context,
                    CHANNEL_ID
                )
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setAutoCancel(true)
                    .build()

                NotificationManagerCompat.from(context).notify(
                    TEMPERATURE_NOTIFICATION_ID,
                    notification
                )
            }
        }

        temperatureStatus = newStatus
    }
}
