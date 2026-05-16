package com.smartwindow.actuator.data.repository

import com.smartwindow.actuator.data.model.*
import com.smartwindow.actuator.data.simulation.DeviceSimulator
import com.smartwindow.actuator.data.simulation.WeatherSimulator
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DeviceRepository {

    private val deviceSimulator = DeviceSimulator()
    private val weatherSimulator = WeatherSimulator()

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private val _devices = MutableStateFlow(deviceSimulator.createDevices())
    val devices: StateFlow<List<WindowDevice>> = _devices.asStateFlow()

    private val _environment = MutableStateFlow(EnvironmentData())
    val environment: StateFlow<EnvironmentData> = _environment.asStateFlow()

    private val _alerts = MutableStateFlow<List<WeatherAlert>>(emptyList())
    val alerts: StateFlow<List<WeatherAlert>> = _alerts.asStateFlow()

    private val dismissedAlertIds = mutableSetOf<String>()
    private val cooldownMap = mutableMapOf<String, Long>()
    private val rooms = listOf(
        RoomInfo("all", "全屋"),
        RoomInfo("bedroom", "卧室"),
        RoomInfo("hall", "门厅"),
        RoomInfo("living", "客厅"),
        RoomInfo("kitchen", "厨房")
    )
    fun getRooms(): List<RoomInfo> = rooms

    fun startSimulation() {
        scope.launch {
            while (isActive) {
                delay(3000)
                updateSimulation()
            }
        }
    }

    private fun updateSimulation() {
        // 更新天气
        weatherSimulator.update()
        val env = weatherSimulator
        val avgBattery = if (_devices.value.isEmpty()) 0
        else _devices.value.map { it.batteryLevel }.average().toInt()

        _environment.value = EnvironmentData(
            temperature = env.temperature,
            humidity = env.humidity,
            averageBattery = avgBattery,
            weatherCondition = env.weatherCondition,
            lastUpdated = System.currentTimeMillis()
        )

        // 更新设备
        _devices.value = _devices.value.map { deviceSimulator.updateDevice(it) }

        // 评估警报
        evaluateAlerts()
    }

    private fun evaluateAlerts() {
        val currentAlerts = mutableListOf<WeatherAlert>()
        val now = System.currentTimeMillis()

        val openWindows = _devices.value.filter { it.isOpen }

        // 规则1：下雨 + 窗户打开 → CRITICAL
        val isRainy = _environment.value.weatherCondition == WeatherCondition.RAINY ||
                _environment.value.weatherCondition == WeatherCondition.STORMY

        if (isRainy && openWindows.isNotEmpty()) {
            val alertId = "rain_alert"
            val cooldownEnd = cooldownMap[alertId] ?: 0L
            if (alertId !in dismissedAlertIds || now > cooldownEnd) {
                dismissedAlertIds.remove(alertId)
                currentAlerts.add(
                    WeatherAlert(
                        id = alertId,
                        type = AlertType.RAIN_DETECTED,
                        severity = AlertSeverity.CRITICAL,
                        message = "\uD83C\uDF27️ 正在下雨！有 ${openWindows.size} 扇窗户未关闭",
                        relatedDeviceIds = openWindows.map { it.id }
                    )
                )
            }
        }

        // 规则2：气温骤降 > 3°C + 窗户打开 → WARNING
        if (weatherSimulator.getTemperatureDrop() > 3.0f && openWindows.isNotEmpty()) {
            val alertId = "temp_drop_alert"
            val cooldownEnd = cooldownMap[alertId] ?: 0L
            if (alertId !in dismissedAlertIds || now > cooldownEnd) {
                dismissedAlertIds.remove(alertId)
                currentAlerts.add(
                    WeatherAlert(
                        id = alertId,
                        type = AlertType.TEMPERATURE_DROP,
                        severity = AlertSeverity.WARNING,
                        message = "\uD83C\uDF21️ 气温骤降，建议关闭窗户",
                        relatedDeviceIds = openWindows.map { it.id }
                    )
                )
            }
        }

        // 规则3：电池 < 20% → INFO
        _devices.value.filter { it.batteryLevel < 20 }.forEach { device ->
            val alertId = "battery_${device.id}"
            val cooldownEnd = cooldownMap[alertId] ?: 0L
            if (alertId !in dismissedAlertIds || now > cooldownEnd) {
                dismissedAlertIds.remove(alertId)
                currentAlerts.add(
                    WeatherAlert(
                        id = alertId,
                        type = AlertType.BATTERY_LOW,
                        severity = AlertSeverity.INFO,
                        message = "⚠️ ${device.name} 电量不足（${device.batteryLevel}%）",
                        relatedDeviceIds = listOf(device.id)
                    )
                )
            }
        }

        _alerts.value = currentAlerts.sortedByDescending { it.severity.ordinal }
    }

    fun toggleDevice(deviceId: String) {
        _devices.value = _devices.value.map { device ->
            if (device.id == deviceId) {
                device.copy(isOpen = !device.isOpen, lastUpdated = System.currentTimeMillis())
            } else {
                device
            }
        }
        // 重新评估警报（关闭窗户后警报应解除）
        evaluateAlerts()
    }

    fun dismissAlert(alertId: String) {
        dismissedAlertIds.add(alertId)
        cooldownMap[alertId] = System.currentTimeMillis() + 300_000 // 5分钟冷却
        _alerts.value = _alerts.value.filter { it.id != alertId }
    }

    fun getDeviceById(deviceId: String): WindowDevice? {
        return _devices.value.find { it.id == deviceId }
    }

    fun stop() {
        scope.cancel()
    }
}
