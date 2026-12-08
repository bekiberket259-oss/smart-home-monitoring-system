
package com.example.smarthome.model

data class SensorData(
    val temperature: Double = 0.0,
    val humidity: Double = 0.0,
    val motion: Boolean = false,
    val light: Int = 0,
    val gas: Int = 0,
    val roomLight: Boolean = false,
    val fan: Boolean = false,
    val smoke: Boolean = false
)
