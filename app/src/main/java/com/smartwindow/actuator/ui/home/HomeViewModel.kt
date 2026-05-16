package com.smartwindow.actuator.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartwindow.actuator.SmartWindowApp
import com.smartwindow.actuator.data.model.EnvironmentData
import com.smartwindow.actuator.data.model.RoomInfo
import com.smartwindow.actuator.data.model.WeatherAlert
import com.smartwindow.actuator.data.model.WindowDevice
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val repository = SmartWindowApp.instance.deviceRepository

    private val _selectedRoomId = MutableStateFlow("all")
    val selectedRoomId: StateFlow<String> = _selectedRoomId.asStateFlow()

    val rooms: List<RoomInfo> = repository.getRooms()

    val devices: StateFlow<List<WindowDevice>> = repository.devices

    val filteredDevices: StateFlow<List<WindowDevice>> = combine(
        repository.devices,
        _selectedRoomId
    ) { allDevices, roomId ->
        if (roomId == "all") allDevices
        else allDevices.filter { it.roomId == roomId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val environment: StateFlow<EnvironmentData> = repository.environment

    val alerts: StateFlow<List<WeatherAlert>> = repository.alerts

    val hasActiveAlerts: StateFlow<Boolean> = repository.alerts
        .map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun selectRoom(roomId: String) {
        _selectedRoomId.value = roomId
    }

    fun toggleDevice(deviceId: String) {
        viewModelScope.launch {
            repository.toggleDevice(deviceId)
        }
    }

    fun dismissAlert(alertId: String) {
        viewModelScope.launch {
            repository.dismissAlert(alertId)
        }
    }

    fun closeAllOpenWindows() {
        val allDevices = repository.devices.value
        allDevices.filter { it.isOpen }.forEach { device ->
            repository.toggleDevice(device.id)
        }
    }

    fun dismissCurrentAlert() {
        val current = alerts.value.firstOrNull() ?: return
        dismissAlert(current.id)
    }
}
