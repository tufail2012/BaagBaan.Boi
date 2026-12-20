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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.R
import kotlin.math.abs

enum class AppIconOption(
    val id: String,
    val label: String,
    val aliasClassName: String
) {
    CLASSIC("classic", "Classic", "com.example.LauncherClassic"),
    MIDNIGHT("midnight", "Midnight", "com.example.LauncherMidnight"),
    ROYAL_GOLD("royal_gold", "Gold", "com.example.LauncherRoyalGold"),
    MINIMAL_MONO("minimal_mono", "Mono", "com.example.LauncherMinimalMono"),
    KASHMIR_BLOSSOM("kashmir_blossom", "Blossom", "com.example.LauncherKashmirBlossom"),
    EMERALD_PRISM("emerald_prism", "Prism", "com.example.LauncherEmeraldPrism"),
    OBSIDIAN_GOLD("obsidian_gold", "Obsidian", "com.example.LauncherObsidianGold");

    companion object {
        fun fromId(id: String?): AppIconOption =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

enum class AppFontFamilyOption(val id: String, val label: String) {
    MODERN("modern", "Modern"),
    EDITORIAL("editorial", "Serif"),
    SOFT_ROUND("soft", "Rounded"),
    LEDGER_MONO("mono", "Mono"),
    PLAYFAIR_EDITORIAL("playfair", "Editorial"),
    GEOMETRIC_GROTESK("geometric", "Geometric"),
    ORGANIC_FRAUNCES("organic", "Organic");

    fun toFontFamily(): FontFamily = when (this) {
        MODERN -> FontFamily.SansSerif
        EDITORIAL -> FontFamily.Serif
        SOFT_ROUND -> SOFT_ROUND_FONT_FAMILY
        LEDGER_MONO -> FontFamily.Monospace
        PLAYFAIR_EDITORIAL -> PLAYFAIR_FONT_FAMILY
        GEOMETRIC_GROTESK -> SPACE_GROTESK_FONT_FAMILY
        ORGANIC_FRAUNCES -> FRAUNCES_FONT_FAMILY
    }

    companion object {
        private val SOFT_ROUND_FONT_FAMILY = FontFamily(
            Typeface.create("sans-serif-medium", Typeface.NORMAL)
        )
        private val PLAYFAIR_FONT_FAMILY = FontFamily(
            Font(R.font.playfair_display, FontWeight.Normal)
        )
        private val SPACE_GROTESK_FONT_FAMILY = FontFamily(
            Font(R.font.space_grotesk, FontWeight.Normal)
        )
        private val FRAUNCES_FONT_FAMILY = FontFamily(
            Font(R.font.fraunces, FontWeight.Normal)
        )

        fun fromId(id: String?): AppFontFamilyOption =
            entries.firstOrNull { it.id == id } ?: MODERN
    }
}

enum class CornerRoundnessPreset(
    val id: String,
    val label: String,
    val cardDp: Float,
    val mediumDp: Float,
    val smallDp: Float
) {
    EXPRESSIVE("expressive", "Expressive", 28f, 20f, 14f),
    SOFT("soft", "Soft", 20f, 14f, 10f),
    CRISP("crisp", "Crisp", 12f, 8f, 6f);

    companion object {
        fun fromId(id: String?): CornerRoundnessPreset =
            entries.firstOrNull { it.id == id } ?: EXPRESSIVE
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
    private const val KEY_CORNER_PRESET = "corner_roundness_preset"
    private const val KEY_CUSTOM_CORNER_DP = "custom_corner_dp"
    private const val KEY_STANDARD_MATERIAL_SHAPES = "standard_material_shapes"

    const val MIN_FONT_SCALE = 0.85f
    const val MAX_FONT_SCALE = 1.25f
    const val MIN_CORNER_DP = 8f
    const val MAX_CORNER_DP = 32f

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

    var cornerRoundnessPreset by mutableStateOf(CornerRoundnessPreset.EXPRESSIVE)
        private set

    var customCornerDp by mutableStateOf<Float?>(null)
        private set

    var standardMaterialShapes by mutableStateOf(false)
        private set

    fun effectiveCardCornerDp(): Float = when {
        standardMaterialShapes -> 12f
        else -> (customCornerDp ?: cornerRoundnessPreset.cardDp).coerceIn(MIN_CORNER_DP, MAX_CORNER_DP)
    }

    fun effectiveMediumCornerDp(): Float = when {
        standardMaterialShapes -> 10f
        customCornerDp != null -> (customCornerDp!! * 0.72f).coerceIn(6f, 24f)
        else -> cornerRoundnessPreset.mediumDp
    }

    fun effectiveSmallCornerDp(): Float = when {
        standardMaterialShapes -> 8f
        customCornerDp != null -> (customCornerDp!! * 0.5f).coerceIn(4f, 18f)
        else -> cornerRoundnessPreset.smallDp
    }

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
        cornerRoundnessPreset = CornerRoundnessPreset.fromId(
            prefs.getString(KEY_CORNER_PRESET, CornerRoundnessPreset.EXPRESSIVE.id)
        )
        customCornerDp = if (prefs.contains(KEY_CUSTOM_CORNER_DP)) {
            prefs.getFloat(KEY_CUSTOM_CORNER_DP, CornerRoundnessPreset.EXPRESSIVE.cardDp)
                .coerceIn(MIN_CORNER_DP, MAX_CORNER_DP)
        } else {
            null
        }
        standardMaterialShapes = prefs.getBoolean(KEY_STANDARD_MATERIAL_SHAPES, false)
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

    fun setCornerRoundnessPreset(context: Context, preset: CornerRoundnessPreset) {
        cornerRoundnessPreset = preset
        customCornerDp = null
        standardMaterialShapes = false
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CORNER_PRESET, preset.id)
            .remove(KEY_CUSTOM_CORNER_DP)
            .putBoolean(KEY_STANDARD_MATERIAL_SHAPES, false)
            .apply()
    }

    fun setCustomCornerDp(context: Context, dp: Float?) {
        val clamped = dp?.coerceIn(MIN_CORNER_DP, MAX_CORNER_DP)
        customCornerDp = clamped
        if (clamped != null) {
            standardMaterialShapes = false
        }
        val editor = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
        if (clamped != null) {
            editor.putFloat(KEY_CUSTOM_CORNER_DP, clamped)
            editor.putBoolean(KEY_STANDARD_MATERIAL_SHAPES, false)
        } else {
            editor.remove(KEY_CUSTOM_CORNER_DP)
        }
        editor.apply()
    }

    fun setStandardMaterialShapes(context: Context, enabled: Boolean) {
        standardMaterialShapes = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_STANDARD_MATERIAL_SHAPES, enabled)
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
