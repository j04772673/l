package com.realworld.game.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.realworld.game.data.AppDatabase
import com.realworld.game.data.TripEntity
import com.realworld.game.model.Vehicle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).tripDao()
    private val prefs = app.getSharedPreferences("realworld", Context.MODE_PRIVATE)

    val vehicle = MutableStateFlow(Vehicle.from(prefs.getString("vehicle", Vehicle.WALKING.name)))

    val trips: StateFlow<List<TripEntity>> = dao.observeFinished()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectVehicle(v: Vehicle) {
        vehicle.value = v
        prefs.edit().putString("vehicle", v.name).apply()
    }

    fun deleteTrip(id: Long) {
        viewModelScope.launch(Dispatchers.IO) { dao.deleteTrip(id) }
    }
}
