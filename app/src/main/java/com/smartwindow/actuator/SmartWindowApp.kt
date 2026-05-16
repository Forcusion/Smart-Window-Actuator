package com.smartwindow.actuator

import android.app.Application
import com.smartwindow.actuator.data.repository.DeviceRepository

class SmartWindowApp : Application() {

    lateinit var deviceRepository: DeviceRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        deviceRepository = DeviceRepository()
        deviceRepository.startSimulation()
    }

    companion object {
        lateinit var instance: SmartWindowApp
            private set
    }
}
