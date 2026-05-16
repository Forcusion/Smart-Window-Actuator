package com.smartwindow.actuator.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.smartwindow.actuator.MainActivity
import com.smartwindow.actuator.R
import com.smartwindow.actuator.data.model.WeatherAlert
import com.smartwindow.actuator.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()

    private lateinit var roomTabAdapter: RoomTabAdapter
    private lateinit var deviceAdapter: HomeAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRoomTabs()
        setupDeviceGrid()
        setupEnvironmentCards()
        setupAlertBanner()
        setupAddButton()
        observeData()
    }

    private fun setupRoomTabs() {
        roomTabAdapter = RoomTabAdapter(
            rooms = viewModel.rooms,
            selectedRoomId = viewModel.selectedRoomId.value
        ) { roomId ->
            viewModel.selectRoom(roomId)
        }
        binding.rvRoomTabs.apply {
            adapter = roomTabAdapter
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        }
    }

    private fun setupDeviceGrid() {
        deviceAdapter = HomeAdapter(
            onDeviceClick = { deviceId ->
                val intent = android.content.Intent(requireContext(), com.smartwindow.actuator.ui.detail.DeviceDetailActivity::class.java)
                intent.putExtra("device_id", deviceId)
                startActivity(intent)
            },
            onToggleClick = { deviceId ->
                viewModel.toggleDevice(deviceId)
            }
        )
        binding.rvDeviceGrid.apply {
            adapter = deviceAdapter
            layoutManager = GridLayoutManager(requireContext(), 2)
        }
    }

    private fun setupEnvironmentCards() {
        val envLayout = binding.layoutEnvironment

        val batteryCard = envLayout.findViewById<View>(R.id.env_battery)
        val tempCard = envLayout.findViewById<View>(R.id.env_temperature)
        val humidityCard = envLayout.findViewById<View>(R.id.env_humidity)

        batteryCard.findViewById<ImageView>(R.id.iv_env_icon).setImageResource(R.drawable.ic_battery)
        batteryCard.findViewById<TextView>(R.id.tv_env_label).text = getString(R.string.env_battery)

        tempCard.findViewById<ImageView>(R.id.iv_env_icon).setImageResource(R.drawable.ic_temperature)
        tempCard.findViewById<TextView>(R.id.tv_env_label).text = getString(R.string.env_temperature)

        humidityCard.findViewById<ImageView>(R.id.iv_env_icon).setImageResource(R.drawable.ic_humidity)
        humidityCard.findViewById<TextView>(R.id.tv_env_label).text = getString(R.string.env_humidity)
    }

    private fun setupAlertBanner() {
        binding.cardAlertBanner.setOnClickListener {
            // 点击横幅 -> 一键关闭所有窗户
            viewModel.closeAllOpenWindows()
        }

        binding.btnDismissAlert.setOnClickListener {
            // 忽略当前显示的警报
            viewModel.dismissCurrentAlert()
        }
    }

    private fun setupAddButton() {
        view?.post {
            (activity as? MainActivity)?.let { mainActivity ->
                val btnAdd = mainActivity.findViewById<TextView>(R.id.btn_add_device)
                btnAdd?.setOnClickListener {
                    mainActivity.navigateToAddDevice()
                }
            }
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // 观察过滤后的设备列表
                launch {
                    viewModel.filteredDevices.collect { devices ->
                        deviceAdapter.submitList(devices)
                    }
                }

                // 观察环境数据
                launch {
                    viewModel.environment.collect { env ->
                        updateEnvironmentCards(env)
                    }
                }

                // 观察警报
                launch {
                    viewModel.alerts.collect { alerts ->
                        updateAlertBanner(alerts)
                    }
                }

                // 观察房间选择变化
                launch {
                    viewModel.selectedRoomId.collect { roomId ->
                        roomTabAdapter = RoomTabAdapter(
                            rooms = viewModel.rooms,
                            selectedRoomId = roomId
                        ) { id ->
                            viewModel.selectRoom(id)
                        }
                        binding.rvRoomTabs.adapter = roomTabAdapter
                    }
                }
            }
        }
    }

    private fun updateEnvironmentCards(env: com.smartwindow.actuator.data.model.EnvironmentData) {
        val envLayout = binding.layoutEnvironment

        val batteryCard = envLayout.findViewById<View>(R.id.env_battery)
        val tempCard = envLayout.findViewById<View>(R.id.env_temperature)
        val humidityCard = envLayout.findViewById<View>(R.id.env_humidity)

        batteryCard.findViewById<TextView>(R.id.tv_env_value).text =
            getString(R.string.battery_format, env.averageBattery)

        tempCard.findViewById<TextView>(R.id.tv_env_value).text =
            getString(R.string.temperature_format, env.temperature)

        humidityCard.findViewById<TextView>(R.id.tv_env_value).text =
            getString(R.string.humidity_format, env.humidity)

        // 更新天气信息
        val weatherText = when (env.weatherCondition) {
            com.smartwindow.actuator.data.model.WeatherCondition.SUNNY -> getString(R.string.weather_sunny)
            com.smartwindow.actuator.data.model.WeatherCondition.CLOUDY -> getString(R.string.weather_cloudy)
            com.smartwindow.actuator.data.model.WeatherCondition.RAINY -> getString(R.string.weather_rainy)
            com.smartwindow.actuator.data.model.WeatherCondition.STORMY -> getString(R.string.weather_stormy)
        }
        binding.tvWeatherInfo.text = weatherText
        binding.tvWeatherInfo.visibility = View.VISIBLE
    }

    private fun updateAlertBanner(alerts: List<WeatherAlert>) {
        if (alerts.isEmpty()) {
            binding.cardAlertBanner.visibility = View.GONE
            return
        }

        val criticalAlert = alerts.firstOrNull { it.severity == com.smartwindow.actuator.data.model.AlertSeverity.CRITICAL }
        val warningAlert = alerts.firstOrNull { it.severity == com.smartwindow.actuator.data.model.AlertSeverity.WARNING }

        val alertToShow = criticalAlert ?: warningAlert ?: alerts.first()

        binding.tvAlertMessage.text = alertToShow.message
        binding.cardAlertBanner.visibility = View.VISIBLE

        // 如果是下雨警报，显示一键关闭
        if (alertToShow.type == com.smartwindow.actuator.data.model.AlertType.RAIN_DETECTED) {
            binding.tvAlertAction.visibility = View.VISIBLE
            binding.ivAlertIcon.setImageResource(R.drawable.ic_rain)
        } else {
            binding.tvAlertAction.visibility = View.GONE
        }

        // 设置横幅颜色
        val cardBg = when (alertToShow.severity) {
            com.smartwindow.actuator.data.model.AlertSeverity.CRITICAL -> R.color.alert_banner_bg
            com.smartwindow.actuator.data.model.AlertSeverity.WARNING -> android.R.color.holo_orange_light
            com.smartwindow.actuator.data.model.AlertSeverity.INFO -> android.R.color.transparent
        }
        binding.cardAlertBanner.setCardBackgroundColor(requireContext().getColor(cardBg))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
