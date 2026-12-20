package com.example.ui.theme

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontFamily
import kotlin.math.abs

enum class AppIconOption(
    val id: String,
    val label: String,
    val aliasClassName: String
) {
    CLASSIC("classic", "Classic", "com.example.LauncherClassic"),
    MIDNIGHT("midnight", "Midnight", "com.example.LauncherMidnight"),
    ROYAL_GOLD("royal_gold", "Gold", "com.example.LauncherRoyalGold"),
    MINIMAL_MONO("minimal_mono", "Mono", "com.example.LauncherMinimalMono");

    companion object {
        fun fromId(id: String?): AppIconOption =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

enum class AppFontFamilyOption(val id: String, val label: String) {
    MODERN("modern", "Modern"),
    EDITORIAL("editorial", "Serif"),
    SOFT_ROUND("soft", "Rounded"),
    LEDGER_MONO("mono", "Mono");

    fun toFontFamily(): FontFamily = when (this) {
        MODERN -> FontFamily.SansSerif
        EDITORIAL -> FontFamily.Serif
        SOFT_ROUND -> SOFT_ROUND_FONT_FAMILY
        LEDGER_MONO -> FontFamily.Monospace
    }

    companion object {
        private val SOFT_ROUND_FONT_FAMILY = FontFamily(
            Typeface.create("sans-serif-medium", Typeface.NORMAL)
        )

        fun fromId(id: String?): AppFontFamilyOption =
            entries.firstOrNull { it.id == id } ?: MODERN
    }
}

enum class FontVisibilityLevel(val id: String, val label: String) {
    NORMAL("normal", "Normal"),
    CRISP("crisp", "Crisp"),
    HIGH_CONTRAST("high_contrast", "Max");

    companion object {
        fun fromId(id: String?): FontVisibilityLevel =
            entries.firstOrNull { it.id == id } ?: NORMAL
    }
}

/**
 * Persisted display, typography, launcher icon, haptic, and startup preferences
 * for the Appearance studio.
 */
object DisplayPreferences {
    private const val PREFS_NAME = "display_preferences"
    private const val KEY_DEFAULT_OPEN_TAB = "default_open_tab"
    private const val KEY_HIGH_REFRESH_RATE = "high_refresh_rate_enabled"
    private const val KEY_SELECTED_APP_ICON = "selected_app_icon_id"
    private const val KEY_FONT_FAMILY = "selected_font_family_id"
    private const val KEY_FONT_SCALE = "font_scale_multiplier"
    private const val KEY_FONT_VISIBILITY = "font_visibility_level_id"
    private const val KEY_HAPTICS_ENABLED = "haptics_enabled"

    const val MIN_FONT_SCALE = 0.85f
    const val MAX_FONT_SCALE = 1.25f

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

    var selectedAppIconId by mutableStateOf(AppIconOption.CLASSIC.id)
        private set

    var selectedFontFamily by mutableStateOf(AppFontFamilyOption.MODERN)
        private set

    var fontScaleMultiplier by mutableFloatStateOf(1.0f)
        private set

    var fontVisibilityLevel by mutableStateOf(FontVisibilityLevel.NORMAL)
        private set

    var hapticsEnabled by mutableStateOf(true)
        private set

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedTab = prefs.getString(KEY_DEFAULT_OPEN_TAB, "Local Plants") ?: "Local Plants"
        defaultOpenTab = if (savedTab in DEFAULT_OPEN_TABS) savedTab else "Local Plants"
        highRefreshRateEnabled = prefs.getBoolean(KEY_HIGH_REFRESH_RATE, true)
        selectedAppIconId = AppIconOption.fromId(prefs.getString(KEY_SELECTED_APP_ICON, AppIconOption.CLASSIC.id)).id
        selectedFontFamily = AppFontFamilyOption.fromId(prefs.getString(KEY_FONT_FAMILY, AppFontFamilyOption.MODERN.id))
        fontScaleMultiplier = prefs.getFloat(KEY_FONT_SCALE, 1.0f).coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        fontVisibilityLevel = FontVisibilityLevel.fromId(prefs.getString(KEY_FONT_VISIBILITY, FontVisibilityLevel.NORMAL.id))
        hapticsEnabled = prefs.getBoolean(KEY_HAPTICS_ENABLED, true)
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

    fun setAppIcon(context: Context, iconId: String): Boolean {
        val target = AppIconOption.fromId(iconId)
        val changed = target.id != selectedAppIconId
        selectedAppIconId = target.id
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SELECTED_APP_ICON, target.id)
            .apply()
        try {
            val appContext = context.applicationContext
            val pm = appContext.packageManager
            val pkg = appContext.packageName
            // Enable the newly chosen launcher alias FIRST so the launcher never sees zero entry points.
            pm.setComponentEnabledSetting(
                ComponentName(pkg, target.aliasClassName),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            AppIconOption.entries.forEach { option ->
                if (option != target) {
                    pm.setComponentEnabledSetting(
                        ComponentName(pkg, option.aliasClassName),
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
        } catch (_: Exception) {
            // Safely ignore if the launcher or sandboxed environment restricts component toggling.
        }
        return changed
    }

    fun setFontFamily(context: Context, option: AppFontFamilyOption) {
        selectedFontFamily = option
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FONT_FAMILY, option.id)
            .apply()
    }

    fun setFontScaleMultiplier(context: Context, multiplier: Float) {
        val clamped = multiplier.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        fontScaleMultiplier = clamped
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_FONT_SCALE, clamped)
            .apply()
    }

    fun setFontVisibilityLevel(context: Context, level: FontVisibilityLevel) {
        fontVisibilityLevel = level
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FONT_VISIBILITY, level.id)
            .apply()
    }

    fun setHapticsEnabled(context: Context, enabled: Boolean) {
        hapticsEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HAPTICS_ENABLED, enabled)
            .apply()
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
