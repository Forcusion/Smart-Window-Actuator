package com.smartwindow.actuator.data.model

data class WindowDevice(
    val id: String,
    val name: String,
    val roomId: String,
    val roomName: String,
    val isOpen: Boolean = false,
    val isCharging: Boolean = false,
    val batteryLevel: Int = 100,
    val signalStrength: Int = 4,
    val isOnline: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)
