package com.smartwindow.actuator.ui.detail

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.smartwindow.actuator.R
import com.smartwindow.actuator.util.DateUtils
import kotlinx.coroutines.launch

class DeviceDetailActivity : AppCompatActivity() {

    private val viewModel = DeviceDetailViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_device_detail)

        val deviceId = intent.getStringExtra("device_id") ?: return

        // 返回按钮
        findViewById<TextView>(R.id.btn_back).setOnClickListener {
            finish()
        }

        // 加载设备数据
        viewModel.loadDevice(deviceId)

        // 观察数据
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.device.collect { device ->
                        device?.let { updateUI(it) }
                    }
                }
                launch {
                    viewModel.environment.collect { env ->
                        updateEnvironmentUI(env)
                    }
                }
            }
        }

        // 开关按钮
        findViewById<TextView>(R.id.btn_detail_toggle).setOnClickListener {
            viewModel.toggleDevice()
        }
    }

    private fun updateUI(device: com.smartwindow.actuator.data.model.WindowDevice) {
        findViewById<TextView>(R.id.tv_device_name_title).text = device.name

        val ivIcon = findViewById<ImageView>(R.id.iv_device_large_icon)
        val tvStatus = findViewById<TextView>(R.id.tv_device_status_text)
        val btnToggle = findViewById<TextView>(R.id.btn_detail_toggle)

        if (device.isOpen) {
            ivIcon.setImageResource(R.drawable.ic_window_open)
            tvStatus.text = getString(R.string.device_open)
            tvStatus.setTextColor(getColor(R.color.status_open))
            btnToggle.text = getString(R.string.btn_close)
            btnToggle.setBackgroundResource(R.drawable.bg_button_close)
        } else {
            ivIcon.setImageResource(R.drawable.ic_window_closed)
            tvStatus.text = getString(R.string.device_closed)
            tvStatus.setTextColor(getColor(R.color.status_closed))
            btnToggle.text = getString(R.string.btn_open)
            btnToggle.setBackgroundResource(R.drawable.bg_button_rounded)
        }

        val detailBattery = findViewById<TextView>(R.id.tv_detail_battery)
        detailBattery.text = getString(R.string.battery_format, device.batteryLevel)

        val signalText = when (device.signalStrength) {
            5 -> "信号强"
            3, 4 -> "信号良好"
            1, 2 -> "信号弱"
            else -> "无信号"
        }
        findViewById<TextView>(R.id.tv_detail_signal).text = "${getString(R.string.signal_strength)}: $signalText"

        findViewById<TextView>(R.id.tv_detail_last_updated).text =
            "${getString(R.string.last_updated)}: ${DateUtils.formatRelativeTime(device.lastUpdated)}"
    }

    private fun updateEnvironmentUI(env: com.smartwindow.actuator.data.model.EnvironmentData) {
        findViewById<TextView>(R.id.tv_detail_temp).text =
            getString(R.string.temperature_format, env.temperature)
        findViewById<TextView>(R.id.tv_detail_humidity).text =
            getString(R.string.humidity_format, env.humidity)
    }
}
