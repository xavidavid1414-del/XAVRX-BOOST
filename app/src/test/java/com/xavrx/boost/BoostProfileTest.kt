package com.xavrx.boost

import org.junit.Assert.assertEquals
import org.junit.Test

class BoostProfileTest {
    @Test
    fun storedProfileNamesResolveCorrectly() {
        assertEquals(BoostProfile.BALANCED, BoostProfile.fromStoredName("BALANCED"))
        assertEquals(BoostProfile.GAMING, BoostProfile.fromStoredName("GAMING"))
        assertEquals(BoostProfile.BATTERY_SAVER, BoostProfile.fromStoredName("BATTERY_SAVER"))
    }

    @Test
    fun missingOrUnknownProfileFallsBackToBalanced() {
        assertEquals(BoostProfile.BALANCED, BoostProfile.fromStoredName(null))
        assertEquals(BoostProfile.BALANCED, BoostProfile.fromStoredName("UNKNOWN"))
    }

    @Test
    fun profilesUseExpectedRefreshIntervals() {
        assertEquals(5_000L, BoostProfile.BALANCED.refreshIntervalMs)
        assertEquals(2_000L, BoostProfile.GAMING.refreshIntervalMs)
        assertEquals(15_000L, BoostProfile.BATTERY_SAVER.refreshIntervalMs)
    }
}
