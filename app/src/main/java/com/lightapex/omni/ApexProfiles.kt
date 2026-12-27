package com.lightapex.omni

import android.content.Context

data class ApexProfile(
    val key: String,
    val label: String,
    val fps: Int,
    val scale: String,
    val aa: String
) {
    val summary: String get() = "$label • ${fps}Hz"
}

object ApexProfiles {

    const val PREFS_NAME = "light_apex_v7_native"
    const val KEY_BOOST_PROFILE = "boost_profile"
    const val ACTION_APPLY_PROFILE = "com.lightapex.omni.ACTION_APPLY_PROFILE"
    const val EXTRA_PROFILE = "profile"
    const val DEFAULT_PROFILE = "balance"
    const val DEFAULT_PKG = "com.garena.game.codm"

    val battery = ApexProfile("battery", "BATTERY", 60, "0.65", "off")
    val balance = ApexProfile("balance", "BALANCE", 90, "0.75", "off")
    val maximum = ApexProfile("maximum", "MAXIMUM", 120, "0.85", "fxaa")
    val all = listOf(battery, balance, maximum)

    fun find(key: String?): ApexProfile = when (key?.lowercase()) {
        "battery" -> battery
        "maximum" -> maximum
        "balance" -> balance
        else -> balance
    }

    fun savedKey(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_BOOST_PROFILE, DEFAULT_PROFILE) ?: DEFAULT_PROFILE
        return if (all.any { it.key == saved }) saved else DEFAULT_PROFILE
    }

    fun saved(context: Context): ApexProfile = find(savedKey(context))

    fun saveSelection(context: Context, key: String) {
        val profile = find(key)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BOOST_PROFILE, profile.key)
            .putInt("fps", profile.fps)
            .putString("scale", profile.scale)
            .putString("aa", profile.aa)
            .apply()
    }

    fun apply(context: Context, profile: ApexProfile): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val targetPkg = prefs.getString("pkg", DEFAULT_PKG)?.takeIf { it.isNotBlank() } ?: DEFAULT_PKG
        val anim = prefs.getString("anim", "0.0") ?: "0.0"
        val blur = prefs.getBoolean("blur", true)
        saveSelection(context, profile.key)
        val engine = ApexEngine.applyConfig(context, targetPkg, profile.fps, profile.scale, anim, blur, true)
        val antialias = ApexEngine.applyAntiAliasing(context, profile.aa)
        return "$engine\n$antialias"
    }

    fun firstError(result: String): String? =
        result.lineSequence().map { it.trim() }.firstOrNull { it.startsWith("ERR") }

    fun firstProblem(result: String): String? =
        result.lineSequence().map { it.trim() }
            .firstOrNull { it.startsWith("ERR") || it.startsWith("WARN") }
}
