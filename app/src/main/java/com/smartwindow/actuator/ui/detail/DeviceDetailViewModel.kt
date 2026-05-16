package com.smartwindow.actuator.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartwindow.actuator.SmartWindowApp
import com.smartwindow.actuator.data.model.EnvironmentData
import com.smartwindow.actuator.data.model.WindowDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DeviceDetailViewModel : ViewModel() {

    private val repository = SmartWindowApp.instance.deviceRepository

    private val _device = MutableStateFlow<WindowDevice?>(null)
    val device: StateFlow<WindowDevice?> = _device.asStateFlow()

    private val _environment = MutableStateFlow(EnvironmentData())
    val environment: StateFlow<EnvironmentData> = _environment.asStateFlow()

    fun loadDevice(deviceId: String) {
        _device.value = repository.getDeviceById(deviceId)
        _environment.value = repository.environment.value

        viewModelScope.launch {
            repository.devices.collect { devices ->
                _device.value = devices.find { it.id == deviceId }
            }
        }
        viewModelScope.launch {
            repository.environment.collect { env ->
                _environment.value = env
            }
        }
    }

    fun toggleDevice() {
        _device.value?.let { device ->
            repository.toggleDevice(device.id)
        }
    }
}
