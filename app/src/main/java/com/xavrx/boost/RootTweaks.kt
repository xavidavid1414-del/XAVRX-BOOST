package com.xavrx.boost

import android.content.Context

internal object RootTweaks {
    private val keys = listOf("window_animation_scale", "transition_animation_scale", "animator_duration_scale")
    private const val PREFS = "root_tweak_backup"
    data class Result(val success: Boolean, val message: String)

    fun checkRoot(): Result {
        val (code, output) = runSu("id")
        return if (code == 0 && output.contains("uid=0")) Result(true, "Root access granted.")
        else Result(false, "Root access is not available or permission was denied.")
    }

    fun applyHalfSpeed(context: Context): Result {
        val root = checkRoot()
        if (!root.success) return root
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        for (key in keys) {
            val (code, output) = runSu("settings get global $key")
            if (code != 0) return Result(false, "Could not read $key; no changes were made.")
            val value = output.trim()
            if (value != "null" && !value.matches(Regex("[0-9]+(\\.[0-9]+)?"))) return Result(false, "Unexpected system value for $key; no changes were made.")
            editor.putString(key, if (value == "null") "1.0" else value)
        }
        if (!editor.commit()) return Result(false, "Could not save restore point; no changes were made.")
        val command = keys.joinToString("; ") { "settings put global $it 0.5" }
        val (code, output) = runSu(command)
        if (code != 0) {
            restore(context)
            return Result(false, "Android rejected the tweak. $output")
        }
        return Result(true, "Applied 0.5x animation scales. Use RESTORE to return to saved values.")
    }

    fun restore(context: Context): Result {
        val root = checkRoot()
        if (!root.success) return root
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.contains(keys.first())) return Result(false, "No saved XAVRX restore point exists.")
        val command = keys.joinToString("; ") { key ->
            val value = prefs.getString(key, "1.0") ?: "1.0"
            "settings put global $key $value"
        }
        val (code, output) = runSu(command)
        if (code != 0) return Result(false, "Could not restore settings. $output")
        prefs.edit().clear().apply()
        return Result(true, "Original animation values restored.")
    }

    private fun runSu(command: String): Pair<Int, String> = try {
        val process = ProcessBuilder("su", "-c", command).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        Pair(process.waitFor(), output.trim())
    } catch (e: Exception) {
        Pair(-1, e.javaClass.simpleName)
    }
}
