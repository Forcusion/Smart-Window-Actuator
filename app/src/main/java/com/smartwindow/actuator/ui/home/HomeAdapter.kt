package com.smartwindow.actuator.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.smartwindow.actuator.R
import com.smartwindow.actuator.data.model.WindowDevice

class HomeAdapter(
    private val onDeviceClick: (String) -> Unit,
    private val onToggleClick: (String) -> Unit
) : RecyclerView.Adapter<HomeAdapter.ViewHolder>() {

    private var devices: List<WindowDevice> = emptyList()

    fun submitList(newDevices: List<WindowDevice>) {
        devices = newDevices
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_device_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(devices[position])
    }

    override fun getItemCount() = devices.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val card: CardView = itemView.findViewById(R.id.card_device)
        private val ivIcon: ImageView = itemView.findViewById(R.id.iv_device_icon)
        private val tvName: TextView = itemView.findViewById(R.id.tv_device_name)
        private val tvStatus: TextView = itemView.findViewById(R.id.tv_device_status)
        private val tvBattery: TextView = itemView.findViewById(R.id.tv_battery)
        private val tvCharging: TextView = itemView.findViewById(R.id.tv_charging)
        private val btnToggle: TextView = itemView.findViewById(R.id.btn_toggle)
        private val ivBatteryIcon: ImageView = itemView.findViewById(R.id.iv_battery_icon)

        fun bind(device: WindowDevice) {
            tvName.text = device.name

            val context = itemView.context

            if (device.isOpen) {
                ivIcon.setImageResource(R.drawable.ic_window_open)
                tvStatus.text = context.getString(R.string.device_open)
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_open))
            } else {
                ivIcon.setImageResource(R.drawable.ic_window_closed)
                tvStatus.text = context.getString(R.string.device_closed)
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_closed))
            }

            tvBattery.text = context.getString(R.string.battery_format, device.batteryLevel)

            // 电池图标颜色
            val batteryTint = when {
                device.batteryLevel < 20 -> R.color.battery_low
                device.batteryLevel < 50 -> R.color.battery_medium
                else -> R.color.battery_high
            }
            ivBatteryIcon.setColorFilter(ContextCompat.getColor(context, batteryTint))

            // 充电状态
            tvCharging.visibility = if (device.isCharging) View.VISIBLE else View.GONE

            // 开关按钮（使用圆角背景）
            btnToggle.text = if (device.isOpen) {
                context.getString(R.string.btn_close)
            } else {
                context.getString(R.string.btn_open)
            }

            btnToggle.setBackgroundResource(
                if (device.isOpen) R.drawable.bg_button_close else R.drawable.bg_button_rounded
            )

            btnToggle.setOnClickListener {
                onToggleClick(device.id)
            }

            card.setOnClickListener {
                onDeviceClick(device.id)
            }
        }
    }
}
