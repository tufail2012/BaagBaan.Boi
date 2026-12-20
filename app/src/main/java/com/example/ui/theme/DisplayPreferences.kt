package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.os.Build
import android.view.Display
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Persisted display & startup preferences for the Appearance studio.
 */
object DisplayPreferences {
    private const val PREFS_NAME = "display_preferences"
    private const val KEY_DEFAULT_OPEN_TAB = "default_open_tab"
    private const val KEY_HIGH_REFRESH_RATE = "high_refresh_rate_enabled"

    val DEFAULT_OPEN_TABS = listOf(
        "Local Plants",
        "Imported",
        "Rootstocks",
        "Site Visit",
        "Pruning",
        "Garden Planning",
        "Dashboard"
    )

    private var initialized = false

    var defaultOpenTab by mutableStateOf("Local Plants")
        private set

    var highRefreshRateEnabled by mutableStateOf(true)
        private set

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedTab = prefs.getString(KEY_DEFAULT_OPEN_TAB, "Local Plants") ?: "Local Plants"
        defaultOpenTab = if (savedTab in DEFAULT_OPEN_TABS) savedTab else "Local Plants"
        highRefreshRateEnabled = prefs.getBoolean(KEY_HIGH_REFRESH_RATE, true)
    }

    fun setDefaultOpenTab(context: Context, tab: String) {
        val valid = if (tab in DEFAULT_OPEN_TABS) tab else "Local Plants"
        defaultOpenTab = valid
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DEFAULT_OPEN_TAB, valid)
            .apply()
    }

    fun setHighRefreshRateEnabled(context: Context, enabled: Boolean, activity: Activity? = null) {
        highRefreshRateEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HIGH_REFRESH_RATE, enabled)
            .apply()
        activity?.let { applyRefreshRate(it) }
    }

    @Suppress("DEPRECATION")
    fun applyRefreshRate(activity: Activity) {
        try {
            val window = activity.window ?: return
            val lp = window.attributes
            if (!highRefreshRateEnabled) {
                lp.preferredDisplayModeId = 0
                window.attributes = lp
                return
            }

            val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                activity.display
            } else {
                activity.windowManager?.defaultDisplay
            }
            val currentMode = display?.mode ?: return
            val bestMode = display.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
            if (bestMode != null && bestMode.modeId != lp.preferredDisplayModeId) {
                lp.preferredDisplayModeId = bestMode.modeId
                window.attributes = lp
            }
        } catch (_: Exception) {
            // Safely ignore on devices that restrict display mode switching.
        }
    }
}
