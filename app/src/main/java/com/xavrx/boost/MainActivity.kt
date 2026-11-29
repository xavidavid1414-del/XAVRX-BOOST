package com.xavrx.boost

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var metrics: TextView
    private lateinit var status: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var gamingMode = false

    private val refresh = object : Runnable {
        override fun run() {
            updateMetrics()
            handler.postDelayed(this, 3000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF101827.toInt()
        window.navigationBarColor = 0xFF101827.toInt()
        buildDashboard()
        updateMetrics()
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(refresh)
        handler.post(refresh)
    }

    override fun onPause() {
        handler.removeCallbacks(refresh)
        super.onPause()
    }

    private fun buildDashboard() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 20)
            setBackgroundColor(0xFF0B1220.toInt())
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        content.addView(TextView(this).apply {
            text = "XAVRX BOOST"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        content.addView(TextView(this).apply {
            text = "DEVICE CONTROL CENTER  •  V1.0.0"
            textSize = 11f
            setTextColor(0xFF8EA4C8.toInt())
            setPadding(0, 4, 0, 22)
        })

        metrics = TextView(this).apply {
            textSize = 15f
            setTextColor(0xFFE6EEFF.toInt())
            setPadding(18, 18, 18, 18)
            setBackgroundColor(0xFF17243A.toInt())
        }
        content.addView(metrics, LinearLayout.LayoutParams(-1, -2))

        status = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFFB7C7E2.toInt())
            setPadding(2, 18, 2, 18)
        }
        content.addView(status)

        val gamingButton = Button(this).apply {
            text = "ENABLE GAMING PROFILE"
            setOnClickListener {
                gamingMode = !gamingMode
                text = if (gamingMode) "DISABLE GAMING PROFILE" else "ENABLE GAMING PROFILE"
                status.text = if (gamingMode)
                    "Gaming profile enabled: monitoring continues; Android performance settings remain under system control."
                else "Gaming profile disabled."
            }
        }
        content.addView(gamingButton, LinearLayout.LayoutParams(-1, -2))

        content.addView(TextView(this).apply {
            text = "\nSAFETY NOTES\nXAVRX BOOST does not overclock the processor, alter GPU clocks, claim extra RAM, or force-stop other apps. Android and HyperOS control thermal and power limits."
            textSize = 12f
            setTextColor(0xFF8EA4C8.toInt())
        })

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun updateMetrics() {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memory)
        val totalRam = memory.totalMem / 1024.0 / 1024.0 / 1024.0
        val freeRam = memory.availMem / 1024.0 / 1024.0 / 1024.0
        val usedRam = (totalRam - freeRam).coerceAtLeast(0.0)

        val stat = StatFs(filesDir.absolutePath)
        val totalStorage = stat.totalBytes / 1024.0 / 1024.0 / 1024.0
        val freeStorage = stat.availableBytes / 1024.0 / 1024.0 / 1024.0

        val batteryManager = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val battery = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val thermal = if (Build.VERSION.SDK_INT >= 29) {
            when (getSystemService(Context.POWER_SERVICE).let { it as android.os.PowerManager }.currentThermalStatus) {
                0 -> "Normal"
                1 -> "Light"
                2 -> "Moderate"
                3 -> "Severe"
                4 -> "Critical"
                5 -> "Emergency"
                else -> "Unknown"
            }
        } else "Not exposed by Android"

        metrics.text = String.format(
            Locale.US,
            "MEMORY\n%.2f GB used / %.2f GB total\n\nSTORAGE\n%.1f GB free / %.1f GB total\n\nBATTERY\n%d%%\n\nTHERMAL STATUS\n%s\n\nPROCESSOR\n%s",
            usedRam, totalRam, freeStorage, totalStorage, battery, thermal,
            Build.HARDWARE ?: "Not reported"
        )
        if (!::status.isInitialized) return
        if (!gamingMode) status.text = "Live device readings • refreshed every 3 seconds"
    }
}
