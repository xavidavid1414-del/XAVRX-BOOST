package com.xavrx.boost

import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceMetricsTest {
    @Test fun convertsBytesToGibibytes() {
        assertEquals(1.0, DeviceMetrics.gib(1073741824L), 0.000001)
    }

    @Test fun clampsNegativeStorageToZero() {
        assertEquals(0.0, DeviceMetrics.gib(-1L), 0.0)
    }

    @Test fun formatsBatteryTemperatureFromTenths() {
        assertEquals("32.5 °C", DeviceMetrics.batteryTemperature(325))
    }

    @Test fun handlesUnavailableBatteryTemperature() {
        assertEquals("Not reported", DeviceMetrics.batteryTemperature(-1))
    }

    @Test fun validatesBatteryPercentage() {
        assertEquals("87%", DeviceMetrics.batteryPercent(87))
        assertEquals("Not reported", DeviceMetrics.batteryPercent(101))
    }
}
