package com.smartwindow.actuator.ui.adddevice

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.smartwindow.actuator.R

class AddDeviceActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_device)

        findViewById<TextView>(R.id.btn_back_add).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.add_manually).setOnClickListener {
            // Placeholder - in a real app this would open a form
            android.widget.Toast.makeText(this, "手动添加功能开发中", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}
