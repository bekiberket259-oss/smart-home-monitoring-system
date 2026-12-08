
package com.example.smarthome.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorHistoryDao {

    // Save a new sensor reading
    @Insert
    suspend fun insertReading(reading: SensorHistory)

    // Get all readings, newest first
    @Query("SELECT * FROM sensor_history ORDER BY timestamp DESC")
    fun getAllReadings(): Flow<List<SensorHistory>>

    // Get the latest readings for charts
    @Query("""
        SELECT * FROM sensor_history
        ORDER BY timestamp DESC
        LIMIT :limit
    """)
    fun getLatestReadings(limit: Int): Flow<List<SensorHistory>>

    // Delete all saved readings
    @Query("DELETE FROM sensor_history")
    suspend fun deleteAllReadings()

    // Count saved readings
    @Query("SELECT COUNT(*) FROM sensor_history")
    fun getReadingCount(): Flow<Int>
}
