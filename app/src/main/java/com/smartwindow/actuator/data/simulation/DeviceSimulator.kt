package com.smartwindow.actuator.data.simulation

import com.smartwindow.actuator.data.model.WindowDevice
import kotlin.random.Random

class DeviceSimulator {

    fun createDevices(): List<WindowDevice> {
        return listOf(
            WindowDevice(
                id = "window_1", name = "主卧窗户", roomId = "bedroom", roomName = "卧室",
                isOpen = true, batteryLevel = 85, signalStrength = 4
            ),
            WindowDevice(
                id = "window_2", name = "次卧窗户", roomId = "bedroom", roomName = "卧室",
                isOpen = false, batteryLevel = 72, signalStrength = 3
            ),
            WindowDevice(
                id = "window_3", name = "客厅窗户", roomId = "living", roomName = "客厅",
                isOpen = true, batteryLevel = 92, signalStrength = 5
            ),
            WindowDevice(
                id = "window_4", name = "门厅窗户", roomId = "hall", roomName = "门厅",
                isOpen = true, batteryLevel = 23, signalStrength = 2
            ),
            WindowDevice(
                id = "window_5", name = "厨房窗户", roomId = "kitchen", roomName = "厨房",
                isOpen = false, batteryLevel = 67, signalStrength = 4
            ),
            WindowDevice(
                id = "window_6", name = "书房窗户", roomId = "bedroom", roomName = "卧室",
                isOpen = false, batteryLevel = 55, signalStrength = 3
            ),
            WindowDevice(
                id = "window_7", name = "阳台窗户", roomId = "living", roomName = "客厅",
                isOpen = true, batteryLevel = 88, signalStrength = 4
            ),
            WindowDevice(
                id = "window_8", name = "客卧窗户", roomId = "hall", roomName = "门厅",
                isOpen = false, batteryLevel = 41, signalStrength = 3
            )
        )
    }

    fun updateDevice(device: WindowDevice): WindowDevice {
        // 10%概率开始/停止充电
        val newCharging = if (Random.nextFloat() < 0.10f) !device.isCharging else device.isCharging
        
        val newBattery = if (newCharging) {
            // 充电：每3秒充2-5%
            (device.batteryLevel + Random.nextInt(2, 6)).coerceIn(0, 100)
        } else {
            // 不充电：每3秒掉0-2%
            (device.batteryLevel - Random.nextInt(0, 2)).coerceIn(0, 100)
        }
        
        val newSignal = (device.signalStrength + Random.nextInt(-1, 1)).coerceIn(0, 5)

        return device.copy(
            isCharging = newCharging,
            batteryLevel = newBattery,
            signalStrength = newSignal,
            lastUpdated = System.currentTimeMillis(),
            isOnline = Random.nextFloat() > 0.02f
        )
    }
}
