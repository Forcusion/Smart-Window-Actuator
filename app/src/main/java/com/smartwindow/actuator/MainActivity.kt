package com.smartwindow.actuator

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.smartwindow.actuator.ui.adddevice.AddDeviceActivity
import com.smartwindow.actuator.ui.bottomnav.ProductsFragment
import com.smartwindow.actuator.ui.bottomnav.ProfileFragment
import com.smartwindow.actuator.ui.bottomnav.SmartFragment
import com.smartwindow.actuator.ui.home.HomeFragment

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNav = findViewById(R.id.bottom_navigation)

        // 启动后台服务
        startBackgroundService()

        // 铃铛点击事件
        findViewById<android.widget.ImageView>(R.id.iv_notification).setOnClickListener {
            val intent = Intent(this, com.smartwindow.actuator.ui.NotificationActivity::class.java)
            startActivity(intent)
        }

        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_smart -> SmartFragment()
                R.id.nav_products -> ProductsFragment()
                R.id.nav_profile -> ProfileFragment()
                else -> HomeFragment()
            }
            loadFragment(fragment)
            true
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    fun navigateToAddDevice() {
        val intent = Intent(this, AddDeviceActivity::class.java)
        startActivity(intent)
    }

    private fun startBackgroundService() {
        try {
            val serviceIntent = Intent(this, BackgroundService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
