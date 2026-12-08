
package com.example.smarthome.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smarthome.data.AppDatabase
import com.example.smarthome.data.SensorHistory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class SensorHistoryViewModel(application: Application) :
    AndroidViewModel(application) {

    private val historyDao =
        AppDatabase.getDatabase(application).sensorHistoryDao()

    val sensorHistory: StateFlow<List<SensorHistory>> =
        historyDao.getAllReadings().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val readingCount: StateFlow<Int> =
        historyDao.getReadingCount().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
}
