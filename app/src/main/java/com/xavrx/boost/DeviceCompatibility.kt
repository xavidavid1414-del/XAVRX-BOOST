package com.xavrx.boost

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.os.StatFs
import android.os.Environment
import java.util.Locale

/**
 * Runtime capability detection for Android devices from different OEMs.
 * Reports what the OS exposes; it does not promise privileged CPU/GPU control.
 */
data class DeviceCompatibility(
    val manufacturer: String,
    val model: String,
    val androidRelease: String,
    val apiLevel: Int,
    val supportedAbis: List<String>,
    val totalRamBytes: Long,
    val availableRamBytes: Long,
    val totalDataBytes: Long,
    val availableDataBytes: Long,
    val lowMemory: Boolean,
    val powerSaveMode: Boolean,
    val thermalApiAvailable: Boolean,
    val thermalStatus: Int?,
    val isLowRamDevice: Boolean
) {
    val deviceLabel: String
        get() = listOf(manufacturer, model).filter { it.isNotBlank() }
            .joinToString(" ").ifBlank { Build.DEVICE ?: "Unknown Android device" }

    val ramTier: String
        get() = when {
            totalRamBytes < 3L * GIB -> "LOW"
            totalRamBytes < 6L * GIB -> "ENTRY / MID"
            totalRamBytes < 10L * GIB -> "MID / HIGH"
            else -> "HIGH"
        }

    val storagePressure: String
        get() = when {
            totalDataBytes <= 0L -> "UNKNOWN"
            availableDataBytes * 100L / totalDataBytes < 5L -> "CRITICAL"
            availableDataBytes * 100L / totalDataBytes < 15L -> "LOW"
            else -> "NORMAL"
        }

    companion object {
        private const val GIB = 1024L * 1024L * 1024L

        fun detect(context: Context): DeviceCompatibility {
            val activityManager =
                context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memory = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(memory)

            val stat = StatFs(Environment.getDataDirectory().absolutePath)
            val powerManager =
                context.getSystemService(Context.POWER_SERVICE) as PowerManager

            val thermalAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            val thermal = if (thermalAvailable) {
                runCatching { powerManager.currentThermalStatus }.getOrNull()
            } else null

            return DeviceCompatibility(
                manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString()
                },
                model = Build.MODEL.orEmpty(),
                androidRelease = Build.VERSION.RELEASE.orEmpty(),
                apiLevel = Build.VERSION.SDK_INT,
                supportedAbis = Build.SUPPORTED_ABIS.toList(),
                totalRamBytes = memory.totalMem,
                availableRamBytes = memory.availMem,
                totalDataBytes = stat.totalBytes,
                availableDataBytes = stat.availableBytes,
                lowMemory = memory.lowMemory,
                powerSaveMode = powerManager.isPowerSaveMode,
                thermalApiAvailable = thermalAvailable,
                thermalStatus = thermal,
                isLowRamDevice = activityManager.isLowRamDevice
            )
        }
    }
}
