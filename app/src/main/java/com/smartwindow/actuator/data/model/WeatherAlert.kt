package com.smartwindow.actuator.data.model

data class WeatherAlert(
    val id: String,
    val type: AlertType,
    val severity: AlertSeverity,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isDismissed: Boolean = false,
    val relatedDeviceIds: List<String> = emptyList()
)

enum class AlertType {
    RAIN_DETECTED,
    TEMPERATURE_DROP,
    HIGH_HUMIDITY,
    BATTERY_LOW
}

enum class AlertSeverity {
    INFO,
    WARNING,
    CRITICAL
}
