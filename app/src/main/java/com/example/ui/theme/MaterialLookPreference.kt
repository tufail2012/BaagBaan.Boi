package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Master switch for "Material look" (Material 3 Expressive):
 * rounder shapes, springy motion, and solid surfaces using dynamic wallpaper
 * colours on Android 12+, with no glass or blur. Turning it off restores the
 * user's previous theme and Liquid Glass look.
 */
object MaterialLookPreference {
    private const val PREFS_NAME = "material_look_prefs"
    private const val KEY_ENABLED = "material_look_enabled"
    private var initialized = false

    var enabled by mutableStateOf(false)
        private set

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        enabled = prefs.getBoolean(KEY_ENABLED, false)
        // Reconcile if both preferences were previously persisted as true
        if (enabled && LiquidGlassPreference.enabled) {
            LiquidGlassPreference.setEnabled(context, false)
        }
    }

    fun setEnabled(context: Context, value: Boolean) {
        enabled = value
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, value)
            .apply()
        if (value && LiquidGlassPreference.enabled) {
            LiquidGlassPreference.setEnabled(context, false)
        }
    }
}
