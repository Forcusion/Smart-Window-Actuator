package com.smartwindow.actuator.data.model

data class EnvironmentData(
    val temperature: Float = 23.5f,
    val humidity: Int = 55,
    val averageBattery: Int = 80,
    val weatherCondition: WeatherCondition = WeatherCondition.SUNNY,
    val lastUpdated: Long = System.currentTimeMillis()
)

enum class WeatherCondition {
    SUNNY,
    CLOUDY,
    RAINY,
    STORMY
}
