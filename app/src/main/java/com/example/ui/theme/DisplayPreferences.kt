package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.abs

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

    var activeRefreshRateHz by mutableStateOf(60f)
        private set

    var maxSupportedRefreshRateHz by mutableStateOf(120f)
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
    private fun resolveDisplay(activity: Activity): Display? {
        val fromActivity = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                activity.display
            } else {
                activity.windowManager?.defaultDisplay
            }
        } catch (_: Exception) {
            null
        }
        if (fromActivity != null) return fromActivity
        return try {
            val dm = activity.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
            dm?.getDisplay(Display.DEFAULT_DISPLAY)
        } catch (_: Exception) {
            null
        }
    }

    fun applyRefreshRate(activity: Activity) {
        try {
            val window = activity.window ?: return
            val display = resolveDisplay(activity) ?: return
            val currentMode = display.mode ?: return
            val sameResModes = display.supportedModes.filter {
                it.physicalWidth == currentMode.physicalWidth &&
                    it.physicalHeight == currentMode.physicalHeight
            }.ifEmpty { listOf(currentMode) }

            val maxRate = sameResModes.maxOfOrNull { it.refreshRate } ?: currentMode.refreshRate
            maxSupportedRefreshRateHz = maxRate.coerceAtLeast(60f)

            val lp = window.attributes
            if (highRefreshRateEnabled) {
                val targetMode = sameResModes.maxByOrNull { it.refreshRate } ?: currentMode
                lp.preferredDisplayModeId = targetMode.modeId
                lp.preferredRefreshRate = targetMode.refreshRate
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                    window.frameRateBoostOnTouchEnabled = true
                }
                activeRefreshRateHz = targetMode.refreshRate
            } else {
                val mode60 = sameResModes
                    .filter { it.refreshRate in 58f..62f }
                    .minByOrNull { abs(it.refreshRate - 60f) }
                if (mode60 != null) {
                    lp.preferredDisplayModeId = mode60.modeId
                    lp.preferredRefreshRate = mode60.refreshRate
                    activeRefreshRateHz = mode60.refreshRate
                } else {
                    lp.preferredDisplayModeId = 0
                    lp.preferredRefreshRate = 0f
                    activeRefreshRateHz = currentMode.refreshRate
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                    window.frameRateBoostOnTouchEnabled = false
                }
            }

            window.attributes = lp

            window.decorView.post {
                try {
                    val refreshed = resolveDisplay(activity)?.mode?.refreshRate
                    if (refreshed != null && refreshed > 0f) {
                        activeRefreshRateHz = refreshed
                    }
                } catch (_: Exception) {
                    // Safely ignore if window detached before post executes.
                }
            }
        } catch (_: Exception) {
            // Safely ignore on devices that restrict display mode switching.
        }
    }
}
