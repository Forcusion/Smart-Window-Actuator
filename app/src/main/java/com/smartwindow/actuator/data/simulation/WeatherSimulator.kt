package com.smartwindow.actuator.data.simulation

import com.smartwindow.actuator.data.model.WeatherCondition
import kotlin.random.Random

class WeatherSimulator {

    var temperature: Float = 24.0f
        private set
    var humidity: Int = 55
        private set
    var weatherCondition: WeatherCondition = WeatherCondition.SUNNY
        private set
    var rainProbability: Float = 0.0f
        private set

    private var previousTemperature: Float = 24.0f
    private var consecutiveRainTicks: Int = 0

    fun update() {
        // 温度小幅波动 (±0.5°C)
        previousTemperature = temperature
        temperature += (Random.nextFloat() - 0.5f) * 1.0f
        temperature = temperature.coerceIn(15.0f, 38.0f)

        // 降雨概率调整
        rainProbability += (Random.nextFloat() - 0.48f) * 0.08f
        rainProbability = rainProbability.coerceIn(0.0f, 1.0f)

        // 根据降雨概率决定天气
        if (rainProbability > 0.7f) {
            weatherCondition = WeatherCondition.STORMY
            consecutiveRainTicks++
        } else if (rainProbability > 0.45f) {
            weatherCondition = WeatherCondition.RAINY
            consecutiveRainTicks++
        } else if (rainProbability > 0.25f) {
            weatherCondition = WeatherCondition.CLOUDY
            consecutiveRainTicks = 0
        } else {
            weatherCondition = WeatherCondition.SUNNY
            consecutiveRainTicks = 0
        }

        // 长时间下雨后会逐渐减弱
        if (consecutiveRainTicks > 10) {
            rainProbability -= 0.05f
        }

        // 湿度随天气调整
        humidity = when (weatherCondition) {
            WeatherCondition.SUNNY -> (55 + Random.nextInt(-5, 5)).coerceIn(30, 70)
            WeatherCondition.CLOUDY -> (65 + Random.nextInt(-5, 5)).coerceIn(40, 80)
            WeatherCondition.RAINY -> (80 + Random.nextInt(-5, 5)).coerceIn(60, 95)
            WeatherCondition.STORMY -> (90 + Random.nextInt(-3, 3)).coerceIn(70, 99)
        }
    }

    fun getTemperatureDrop(): Float {
        return previousTemperature - temperature
    }
}
