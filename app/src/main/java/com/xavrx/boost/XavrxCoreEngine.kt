package com.xavrx.boost

import android.content.Context

/**
 * Persistent profile coordinator for XAVRX BOOST.
 *
 * Profiles currently control XAVRX BOOST's own dashboard refresh cadence.
 * They do not change Android/HyperOS CPU, GPU, scheduler, or thermal policies.
 */
enum class BoostProfile(
    val title: String,
    val refreshIntervalMs: Long,
    val description: String
) {
    BALANCED(
        "Balanced",
        5_000L,
        "Standard monitoring cadence with a balanced dashboard refresh."
    ),
    GAMING(
        "Gaming",
        2_000L,
        "Faster dashboard updates while you play. No FPS or clock-speed changes."
    ),
    BATTERY_SAVER(
        "Battery Saver",
        15_000L,
        "Slower dashboard updates to reduce XAVRX BOOST's own background work."
    );

    companion object {
        fun fromStoredName(value: String?): BoostProfile =
            entries.firstOrNull { it.name == value } ?: BALANCED
    }
}

class XavrxCoreEngine(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun currentProfile(): BoostProfile =
        BoostProfile.fromStoredName(preferences.getString(KEY_PROFILE, null))

    fun setProfile(profile: BoostProfile) {
        preferences.edit().putString(KEY_PROFILE, profile.name).apply()
    }

    fun cycleProfile(): BoostProfile {
        val profiles = BoostProfile.entries
        val next = profiles[(profiles.indexOf(currentProfile()) + 1) % profiles.size]
        setProfile(next)
        return next
    }

    companion object {
        private const val PREFS_NAME = "xavrx_boost_core"
        private const val KEY_PROFILE = "active_profile"
    }
}
