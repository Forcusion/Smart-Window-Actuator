package com.smartwindow.actuator.util

object Constants {
    const val SIMULATION_TICK_MS = 3000L
    const val ALERT_COOLDOWN_MS = 300_000L // 5分钟
    const val DEVICE_GRID_SPAN_COUNT = 2
    const val DEFAULT_TEMPERATURE = 24.0f
    const val RAIN_PROBABILITY_THRESHOLD = 0.45f
    const val STORM_PROBABILITY_THRESHOLD = 0.7f
    const val TEMP_DROP_ALERT_THRESHOLD = 3.0f
    const val BATTERY_LOW_THRESHOLD = 20
}
