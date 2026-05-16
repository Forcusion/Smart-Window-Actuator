package com.smartwindow.actuator.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.smartwindow.actuator.R
import com.smartwindow.actuator.data.model.RoomInfo

class RoomTabAdapter(
    private val rooms: List<RoomInfo>,
    private val selectedRoomId: String,
    private val onRoomSelected: (String) -> Unit
) : RecyclerView.Adapter<RoomTabAdapter.ViewHolder>() {

    private var selectedIndex: Int = rooms.indexOfFirst { it.id == selectedRoomId }.coerceAtLeast(0)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_room_tab, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val room = rooms[position]
        val isSelected = position == selectedIndex
        holder.bind(room, isSelected) {
            val previousIndex = selectedIndex
            selectedIndex = position
            notifyItemChanged(previousIndex)
            notifyItemChanged(position)
            onRoomSelected(room.id)
        }
    }

    override fun getItemCount() = rooms.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tv_room_name)
        private val card: MaterialCardView = itemView.findViewById(R.id.card_room_tab)

        fun bind(room: RoomInfo, isSelected: Boolean, onClick: () -> Unit) {
            tvName.text = room.name
            tvName.setTextColor(
                itemView.context.getColor(
                    if (isSelected) R.color.tab_selected_text
                    else R.color.tab_unselected_text
                )
            )
            card.setCardBackgroundColor(
                itemView.context.getColor(
                    if (isSelected) R.color.tab_selected_bg
                    else R.color.tab_unselected_bg
                )
            )
            itemView.setOnClickListener { onClick() }
        }
    }
}
