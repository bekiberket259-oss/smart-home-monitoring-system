
package com.example.smarthome.viewmodel

import android.app.Application
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smarthome.data.AppDatabase
import com.example.smarthome.data.MqttManager
import com.example.smarthome.data.SensorHistory
import com.example.smarthome.data.SmartNotificationManager
import com.example.smarthome.model.SensorData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject

class SmartHomeViewModel(application: Application) :
    AndroidViewModel(application) {

    // Sensor information
    var sensorData = mutableStateOf(SensorData())
        private set

    // Device states
    var lightOn = mutableStateOf(false)
        private set

    var fanOn = mutableStateOf(false)
        private set

    // MQTT connection
    var isConnected = mutableStateOf(false)
        private set

    // Device modes: true = AUTO, false = MANUAL
    var lightAutoMode = mutableStateOf(true)
        private set

    var fanAutoMode = mutableStateOf(true)
        private set

    private val mainHandler = Handler(Looper.getMainLooper())

    // Room database
    private val database = AppDatabase.getDatabase(application)
    private val historyDao = database.sensorHistoryDao()

    // Notifications
    private val notificationManager =
        SmartNotificationManager(application)

    // MQTT manager
    private val mqttManager = MqttManager(
        onMessageReceived = { message ->
            handleSensorMessage(message)
        },
        onConnectionChanged = { connected ->
            mainHandler.post {
                isConnected.value = connected
            }
        }
    )

    init {
        mqttManager.connect()
    }

    // Receive sensor data from ESP32
    private fun handleSensorMessage(message: String) {
        mainHandler.post {
            try {
                val json = JSONObject(message)

                val data = SensorData(
                    temperature = json.optDouble("temperature"),
                    humidity = json.optDouble("humidity"),
                    motion = json.optBoolean("motion"),
                    light = json.optInt("light"),
                    gas = json.optInt("gas"),
                    roomLight = json.optBoolean("roomLight"),
                    fan = json.optBoolean("fan"),
                    smoke = json.optBoolean("smoke")
                )

                sensorData.value = data

                // Update actual device states from ESP32
                lightOn.value = data.roomLight
                fanOn.value = data.fan

                // Notifications
                notificationManager.showSmokeAlert(data.smoke)
                notificationManager.showTemperatureAlert(data.temperature)

                // Save sensor history
                saveSensorHistory(data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Save sensor readings to Room database
    private fun saveSensorHistory(data: SensorData) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val reading = SensorHistory(
                    temperature = data.temperature,
                    humidity = data.humidity,
                    gas = data.gas,
                    light = data.light,
                    motion = data.motion,
                    smoke = data.smoke,
                    roomLight = data.roomLight,
                    fan = data.fan
                )

                historyDao.insertReading(reading)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // -------------------------
    // LIGHT CONTROL
    // -------------------------

    // Switch light to MANUAL mode
    fun setLightManual() {
        lightAutoMode.value = false
    }

    // Switch light to AUTO mode
    fun setLightAuto() {
        val command = JSONObject().apply {
            put("device", "light")
            put("mode", "auto")
        }

        mqttManager.publishCommand(command.toString())
        lightAutoMode.value = true
    }

    // Manually turn light ON or OFF
    fun toggleLight(state: Boolean) {
        lightAutoMode.value = false
        lightOn.value = state

        val command = JSONObject().apply {
            put("device", "light")
            put("state", state)
        }

        mqttManager.publishCommand(command.toString())
    }

    // -------------------------
    // FAN CONTROL
    // -------------------------

    // Switch fan to MANUAL mode
    fun setFanManual() {
        fanAutoMode.value = false
    }

    // Switch fan to AUTO mode
    fun setFanAuto() {
        val command = JSONObject().apply {
            put("device", "fan")
            put("mode", "auto")
        }

        mqttManager.publishCommand(command.toString())
        fanAutoMode.value = true
    }

    // Manually turn fan ON or OFF
    fun toggleFan(state: Boolean) {
        fanAutoMode.value = false
        fanOn.value = state

        val command = JSONObject().apply {
            put("device", "fan")
            put("state", state)
        }

        mqttManager.publishCommand(command.toString())
    }

    // Disconnect MQTT when ViewModel is cleared
    override fun onCleared() {
        mqttManager.disconnect()
        super.onCleared()
    }
}
