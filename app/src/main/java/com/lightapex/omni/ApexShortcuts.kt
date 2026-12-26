package com.lightapex.omni

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat

object ApexShortcuts {

    private const val ID_PREFIX = "apex_profile_"
    private const val PIN_ID_PREFIX = "apex_pin_"

    fun profileIntent(context: Context, profileKey: String): Intent =
        Intent(context, MainActivity::class.java).apply {
            action = ApexProfiles.ACTION_APPLY_PROFILE
            putExtra(ApexProfiles.EXTRA_PROFILE, ApexProfiles.find(profileKey).key)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

    private fun buildShortcut(
        context: Context,
        profile: ApexProfile,
        pinned: Boolean = false
    ): ShortcutInfoCompat {
        val prefix = if (pinned) PIN_ID_PREFIX else ID_PREFIX
        return ShortcutInfoCompat.Builder(context, prefix + profile.key)
            .setShortLabel("APEX ${profile.label}")
            .setLongLabel("LIGHT APEX ${profile.label} • ${profile.fps}Hz")
            .setIcon(IconCompat.createWithResource(context, R.drawable.ic_shortcut_apex))
            .setIntent(profileIntent(context, profile.key))
            .build()
    }

    fun registerDynamic(context: Context) {
        try {
            ShortcutManagerCompat.setDynamicShortcuts(
                context,
                ApexProfiles.all.map { buildShortcut(context, it) }
            )
        } catch (_: Throwable) {
        }
    }

    fun pin(context: Context, profileKey: String): Boolean {
        return try {
            if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) return false
            val shortcut = buildShortcut(context, ApexProfiles.find(profileKey), pinned = true)
            ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
        } catch (_: Throwable) {
            false
        }
    }
}
