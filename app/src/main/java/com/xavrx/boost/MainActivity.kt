package com.xavrx.boost

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.Process
import android.os.StatFs
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var metrics: TextView
    private lateinit var appStatus: TextView
    private lateinit var gamingButton: Button
    private lateinit var coreEngine: XavrxCoreEngine
    private lateinit var compatibility: DeviceCompatibility
    private lateinit var profileStatus: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var gamingMode = false
    private var originalBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    private var originalSystemUi = 0

    private val refresh = object : Runnable {
        override fun run() {
            updateMetrics()
            handler.postDelayed(this, coreEngine.currentProfile().refreshIntervalMs)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF101827.toInt()
        window.navigationBarColor = 0xFF101827.toInt()
        coreEngine = XavrxCoreEngine(this)
        compatibility = DeviceCompatibility.detect(this)
        originalBrightness = window.attributes.screenBrightness
        originalSystemUi = window.decorView.systemUiVisibility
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

    override fun onDestroy() {
        if (gamingMode) setGamingMode(false)
        handler.removeCallbacks(refresh)
        super.onDestroy()
    }

    private fun buildDashboard() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(20))
            setBackgroundColor(0xFF0B1220.toInt())
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(TextView(this).apply {
            text = "XAVRX-BOOST SYSTEM"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        content.addView(TextView(this).apply {
            text = "ANDROID COMPANION  •  V1.6.0"
            textSize = 11f
            setTextColor(0xFF8EA4C8.toInt())
            setPadding(0, dp(4), 0, dp(18))
        })

        metrics = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFFE6EEFF.toInt())
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(0xFF17243A.toInt())
            setLineSpacing(dp(4).toFloat(), 1f)
        }
        content.addView(metrics, LinearLayout.LayoutParams(-1, -2))

        appStatus = TextView(this).apply {
            textSize = 13f
            setTextColor(0xFFB7C7E2.toInt())
            setPadding(dp(2), dp(12), dp(2), dp(12))
        }
        content.addView(appStatus)

        addSection(content, "XAVRX CORE ENGINE")
        profileStatus = TextView(this).apply {
            textSize = 13f
            setTextColor(0xFFE6EEFF.toInt())
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(0xFF17243A.toInt())
        }
        content.addView(profileStatus, fullWidth())
        content.addView(makeButton("BALANCED PROFILE") {
            selectProfile(BoostProfile.BALANCED)
        }, fullWidth())
        content.addView(makeButton("GAMING PROFILE") {
            selectProfile(BoostProfile.GAMING)
        }, fullWidth())
        content.addView(makeButton("BATTERY SAVER PROFILE") {
            selectProfile(BoostProfile.BATTERY_SAVER)
        }, fullWidth())
        updateProfileStatus()

        addSection(content, "GAMING CENTER")
        content.addView(TextView(this).apply {
            text = "Find games installed on this phone and launch them directly. Android may not label every game correctly, so the library can also show all launchable apps."
            textSize = 12f
            setTextColor(0xFF8EA4C8.toInt())
            setPadding(0, dp(2), 0, dp(8))
        })
        content.addView(makeButton("OPEN GAMING CENTER") { openGamingCenter() }, fullWidth())
        content.addView(makeButton("MANAGE FAVORITE GAMES") { manageFavoriteGames() }, fullWidth())

        gamingButton = makeButton("ENABLE GAMING FOCUS") {
            setGamingMode(!gamingMode)
        }
        content.addView(gamingButton, fullWidth())

        addSection(content, "DEVICE TOOLS")
        content.addView(makeButton("OPEN BATTERY SETTINGS") {
            openSystemSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS)
        }, fullWidth())
        content.addView(makeButton("OPEN DISPLAY SETTINGS") {
            openSystemSettings(Settings.ACTION_DISPLAY_SETTINGS)
        }, fullWidth())
        content.addView(makeButton("OPEN APP STORAGE SETTINGS") {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:$packageName"))
            safeStart(intent)
        }, fullWidth())
        content.addView(makeButton("CLEAR XAVRX BOOST CACHE") {
            clearOwnCache()
        }, fullWidth())

        addSection(content, "HYPEROS INTEGRATION")
        content.addView(TextView(this).apply {
            text = "XAVRX BOOST is designed for Android phones from different manufacturers. It detects each device's reported hardware and adapts its available tools; Xiaomi/HyperOS is supported but is not required. Android keeps control of protected system performance policies."
            textSize = 12f
            setTextColor(0xFF8EA4C8.toInt())
            setPadding(0, dp(4), 0, dp(8))
        })
        content.addView(makeButton("OPEN XAVRX BOOST APP SETTINGS") {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:$packageName"))
            safeStart(intent)
        }, fullWidth())
        content.addView(makeButton("OPEN BATTERY & BACKGROUND SETTINGS") {
            openSystemSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS)
        }, fullWidth())
        content.addView(makeButton("OPEN DISPLAY SETTINGS") {
            openSystemSettings(Settings.ACTION_DISPLAY_SETTINGS)
        }, fullWidth())
        content.addView(makeButton("OPEN STORAGE SETTINGS") {
            openSystemSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
        }, fullWidth())

        addSection(content, "WHAT THIS APP CAN DO")
        content.addView(TextView(this).apply {
            text = "• Detect device manufacturer, Android API, CPU ABI, RAM tier and storage pressure.\n" +
                "• Adapt the dashboard to Android capabilities reported by each phone.\n" +
                "• Monitor Android-reported RAM, internal data storage, battery level and battery temperature.\n" +
                "• Read Android thermal status when the device exposes it.\n" +
                "• Keep this screen awake and enter fullscreen while Gaming Mode is active.\n" +
                "• Open the system's own battery, display and app-storage controls.\n" +
                "• Clear only XAVRX BOOST's temporary cache."
            textSize = 12f
            setTextColor(0xFF8EA4C8.toInt())
            setPadding(0, dp(4), 0, dp(12))
        })

        addSection(content, "LIMITATIONS")
        content.addView(TextView(this).apply {
            text = "XAVRX BOOST does not overclock the CPU/GPU, force-stop other apps, unlock extra RAM, change hidden HyperOS settings or guarantee higher FPS. Android controls system performance and thermal limits. Gaming Focus affects only the XAVRX BOOST app window; it does not boost other games."
            textSize = 12f
            setTextColor(0xFF8EA4C8.toInt())
            setPadding(0, dp(4), 0, dp(16))
        })

        content.addView(makeButton("REFRESH READINGS") { updateMetrics() }, fullWidth())
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }


    private fun openGamingCenter() {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val activities = packageManager.queryIntentActivities(launcherIntent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.US) }

        if (activities.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("Gaming Center")
                .setMessage("No launchable apps were found.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val games = activities.filter {
            it.activityInfo.applicationInfo.category == ApplicationInfo.CATEGORY_GAME
        }
        val useAllApps = games.isEmpty()
        val favoritePackages = favoriteGames()
        val library = (if (useAllApps) activities else games).sortedWith(
            compareByDescending<android.content.pm.ResolveInfo> {
                favoritePackages.contains(it.activityInfo.packageName)
            }.thenBy { it.loadLabel(packageManager).toString().lowercase(Locale.US) }
        )
        val labels = library.map {
            val mark = if (favoritePackages.contains(it.activityInfo.packageName)) "★ " else ""
            mark + it.loadLabel(packageManager).toString()
        }.toTypedArray()
        val title = if (useAllApps) "Gaming Center • All launchable apps"
            else "Gaming Center • " + games.size + " games"

        AlertDialog.Builder(this)
            .setTitle(title)
            .setItems(labels) { _, which -> launchGame(library[which].activityInfo.packageName) }
            .setNeutralButton(if (useAllApps) "Close" else "Show all apps") { _, _ ->
                if (!useAllApps) showAllLaunchableApps(activities)
            }
            .setPositiveButton("Favorites") { _, _ -> manageFavoriteGames() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun favoriteGames(): Set<String> =
        getSharedPreferences("gaming_center", Context.MODE_PRIVATE)
            .getStringSet("favorite_packages", emptySet())?.toSet() ?: emptySet()

    private fun manageFavoriteGames() {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(launcherIntent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.US) }

        if (apps.isEmpty()) {
            Toast.makeText(this, "No launchable apps found.", Toast.LENGTH_SHORT).show()
            return
        }

        val favorites = favoriteGames().toMutableSet()
        val labels = apps.map { it.loadLabel(packageManager).toString() }.toTypedArray()
        val checked = apps.map { favorites.contains(it.activityInfo.packageName) }.toBooleanArray()

        AlertDialog.Builder(this)
            .setTitle("Choose favorite games")
            .setMultiChoiceItems(labels, checked) { _, which, isChecked ->
                val appPackage = apps[which].activityInfo.packageName
                if (isChecked) favorites.add(appPackage) else favorites.remove(appPackage)
            }
            .setPositiveButton("Save") { _, _ ->
                getSharedPreferences("gaming_center", Context.MODE_PRIVATE)
                    .edit().putStringSet("favorite_packages", favorites.toSet()).apply()
                Toast.makeText(this, "Favorite games saved.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun launchGame(appPackage: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(appPackage)
        if (launchIntent == null) {
            Toast.makeText(this, "This app cannot be launched.", Toast.LENGTH_SHORT).show()
            return
        }
        getSharedPreferences("gaming_center", Context.MODE_PRIVATE)
            .edit().putString("last_launched_package", appPackage).apply()
        coreEngine.setProfile(BoostProfile.GAMING)
        updateProfileStatus()
        handler.removeCallbacks(refresh)
        handler.postDelayed(refresh, BoostProfile.GAMING.refreshIntervalMs)
        Toast.makeText(this, "Gaming profile selected. Opening game…", Toast.LENGTH_SHORT).show()
        safeStart(launchIntent)
    }

    private fun showAllLaunchableApps(activities: List<android.content.pm.ResolveInfo>) {
        val labels = activities.map { it.loadLabel(packageManager).toString() }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("All launchable apps")
            .setItems(labels) { _, which ->
                val selectedPackage = activities[which].activityInfo.packageName
                launchGame(selectedPackage)
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun selectProfile(profile: BoostProfile) {
        coreEngine.setProfile(profile)
        handler.removeCallbacks(refresh)
        updateProfileStatus()
        updateMetrics()
        handler.postDelayed(refresh, profile.refreshIntervalMs)
        Toast.makeText(this, "${profile.title} profile saved.", Toast.LENGTH_SHORT).show()
    }

    private fun updateProfileStatus() {
        val profile = coreEngine.currentProfile()
        profileStatus.text = "ACTIVE PROFILE: ${profile.title.toUpperCase(Locale.US)}\n${profile.description}\nDashboard refresh: ${profile.refreshIntervalMs / 1000}s"
    }

    private fun addSection(parent: LinearLayout, heading: String) {
        parent.addView(TextView(this).apply {
            text = heading
            textSize = 12f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextColor(0xFF69A7FF.toInt())
            setPadding(0, dp(20), 0, dp(8))
        })
    }

    private fun makeButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 13f
            setOnClickListener { action() }
        }

    private fun fullWidth() = LinearLayout.LayoutParams(-1, -2).apply {
        bottomMargin = dp(8)
    }

    private fun setGamingMode(enabled: Boolean) {
        gamingMode = enabled
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val params = window.attributes
            params.screenBrightness = 0.8f
            window.attributes = params
            if (Build.VERSION.SDK_INT >= 30) {
                window.insetsController?.hide(
                    android.view.WindowInsets.Type.statusBars() or
                        android.view.WindowInsets.Type.navigationBars()
                )
                window.insetsController?.systemBarsBehavior =
                    android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility =
                    (View.SYSTEM_UI_FLAG_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
            }
            appStatus.text = "Gaming Focus ON • this app stays awake, uses fullscreen and sets its own window brightness to 80%."
            gamingButton.text = "DISABLE GAMING FOCUS"
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val params = window.attributes
            params.screenBrightness = originalBrightness
            window.attributes = params
            if (Build.VERSION.SDK_INT >= 30) {
                window.insetsController?.show(
                    android.view.WindowInsets.Type.statusBars() or
                        android.view.WindowInsets.Type.navigationBars()
                )
            } else {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = originalSystemUi
            }
            appStatus.text = "Gaming Focus OFF • this app's original screen behavior restored."
            gamingButton.text = "ENABLE GAMING MODE"
        }
    }

    private fun updateMetrics() {
        try {
            compatibility = DeviceCompatibility.detect(this)
            val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memory = ActivityManager.MemoryInfo()
            am.getMemoryInfo(memory)
            val totalRam = DeviceMetrics.gib(memory.totalMem)
            val freeRam = DeviceMetrics.gib(memory.availMem)
            val usedRam = (totalRam - freeRam).coerceAtLeast(0.0)
            val usedRamPercent = if (totalRam > 0.0) (usedRam / totalRam * 100.0) else 0.0
            val memoryPressure = if (memory.lowMemory) "Low-memory warning" else "Normal"
            val processMemory = am.getProcessMemoryInfo(intArrayOf(Process.myPid()))
                .firstOrNull()?.totalPss?.div(1024.0) ?: 0.0

            val storage = StatFs(Environment.getDataDirectory().absolutePath)
            val totalStorage = DeviceMetrics.gib(storage.totalBytes)
            val freeStorage = DeviceMetrics.gib(storage.availableBytes)

            val batteryManager = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            val battery = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            val batteryIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
            val batteryTemp = DeviceMetrics.batteryTemperature(tempTenths)
            val charging = when (batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)) {
                BatteryManager.BATTERY_STATUS_CHARGING, BatteryManager.BATTERY_STATUS_FULL -> "Charging / full"
                BatteryManager.BATTERY_STATUS_DISCHARGING -> "Not charging"
                else -> "Unknown"
            }

            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            val batterySaver = if (powerManager.isPowerSaveMode) "ON" else "OFF"
            val storageUsed = (totalStorage - freeStorage).coerceAtLeast(0.0)
            val storageUsedPercent = if (totalStorage > 0.0) (storageUsed / totalStorage * 100.0) else 0.0

            val thermal = if (Build.VERSION.SDK_INT >= 29) {
                when (powerManager.currentThermalStatus) {
                    PowerManager.THERMAL_STATUS_NONE -> "Normal"
                    PowerManager.THERMAL_STATUS_LIGHT -> "Light"
                    PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
                    PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
                    PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
                    PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
                    PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
                    else -> "Unknown"
                }
            } else "Not exposed by Android"

            metrics.text = String.format(
                Locale.US,
                "LIVE DEVICE STATUS\n\nRAM\n%.2f GB used / %.2f GB total (%.0f%%)\n%.2f GB available • %s\nXAVRX BOOST process: %.1f MB PSS\n\nINTERNAL DATA STORAGE\n%.1f GB free / %.1f GB total (%.0f%% used)\n\nBATTERY\n%s • %s\nBattery temperature: %s\nBattery Saver: %s\n\nTHERMAL STATUS\n%s\n\nDEVICE COMPATIBILITY\n%s\nRAM tier: %s • Low-RAM device: %s\nStorage pressure: %s\n\nDEVICE\n%s\nAndroid %s (API %d)\nCPU ABI: %s",
                usedRam, totalRam, usedRamPercent, freeRam, memoryPressure, processMemory,
                freeStorage, totalStorage, storageUsedPercent,
                DeviceMetrics.batteryPercent(battery), charging, batteryTemp, batterySaver, thermal,
                compatibility.deviceLabel, compatibility.ramTier,
                compatibility.isLowRamDevice, compatibility.storagePressure,
                Build.MODEL ?: Build.DEVICE, Build.VERSION.RELEASE, Build.VERSION.SDK_INT,
                Build.SUPPORTED_ABIS.firstOrNull() ?: "Not reported"
            )
            if (!gamingMode) appStatus.text = "Live readings • ${coreEngine.currentProfile().title} profile • refreshes every ${coreEngine.currentProfile().refreshIntervalMs / 1000}s."
        } catch (e: Exception) {
            appStatus.text = "Some device readings are unavailable: ${e.javaClass.simpleName}"
        }
    }

    private fun clearOwnCache() {
        val before = cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        val mb = before / 1048576.0
        Toast.makeText(this,
            String.format(Locale.US, "Cleared %.2f MB from XAVRX BOOST cache only.", mb),
            Toast.LENGTH_LONG).show()
        updateMetrics()
    }

    private fun openSystemSettings(action: String) {
        safeStart(Intent(action))
    }

    private fun safeStart(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "This settings screen is not available on this device.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
