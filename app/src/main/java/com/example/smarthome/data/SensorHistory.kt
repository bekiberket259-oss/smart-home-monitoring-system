
package com.example.smarthome.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensor_history")
data class SensorHistory(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val temperature: Double,

    val humidity: Double,

    val gas: Int,

    val light: Int,

    val motion: Boolean,

    val smoke: Boolean,

    val roomLight: Boolean,

    val fan: Boolean,

    val timestamp: Long = System.currentTimeMillis()
)
