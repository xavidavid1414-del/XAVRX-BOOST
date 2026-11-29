package com.xavrx.boost

import java.util.Locale

internal object DeviceMetrics {
    private const val BYTES_PER_GIB = 1073741824.0

    fun gib(bytes: Long): Double = bytes.coerceAtLeast(0L) / BYTES_PER_GIB

    fun batteryTemperature(tempTenthsC: Int): String =
        if (tempTenthsC < 0) "Not reported"
        else String.format(Locale.US, "%.1f °C", tempTenthsC / 10.0)

    fun batteryPercent(percent: Int): String =
        if (percent in 0..100) "$percent%" else "Not reported"
}
