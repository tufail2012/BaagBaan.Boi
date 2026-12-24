package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class HapticArea {
    NAV_AND_PILLS,
    BUTTONS_AND_ACTIONS,
    SWITCHES_AND_SLIDERS,
    CARDS_AND_GESTURES,
    SUCCESS_AND_ALERTS,
    TYPING_AND_INPUTS
}

enum class HapticStyle(val displayName: String, val subtitle: String) {
    TAPTIC_CRISP("iOS Taptic Crisp", "Sharp, precise micro-clicks"),
    SOFT_VELVET("Soft Velvet", "Gentle, cushioned light ticks"),
    MECHANICAL_THOCK("Mechanical Thock", "Firm, punchy tactile snap"),
    ORGANIC_PULSE("Organic Pulse", "Warm resonant beat");

    companion object {
        fun fromName(name: String?): HapticStyle =
            entries.firstOrNull { it.name == name } ?: TAPTIC_CRISP
    }
}

enum class TouchSoundPreset(val displayName: String, val subtitle: String) {
    NONE("Off", "Silent taps"),
    LIQUID_DROP("Liquid Drop", "Soft glassy water droplet pop"),
    IOS_POP("iOS Soft Pop", "Crisp subtle keyboard pop"),
    MECHANICAL_CLICK("Mechanical Click", "Tight switch click + thock"),
    ORCHARD_WOOD("Orchard Wood", "Warm wooden marimba tick");

    companion object {
        fun fromName(name: String?): TouchSoundPreset =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

/**
 * Per-area haptic feedback scope toggles backed by SharedPreferences,
 * mirroring [LiquidGlassScopePreferences] so users can dial tactile feel
 * down to the exact areas they prefer.
 */
object HapticScopePreferences {
    private const val PREFS_NAME = "haptic_scope_prefs"
    private const val KEY_NAV_AND_PILLS = "nav_and_pills_enabled"
    private const val KEY_BUTTONS_AND_ACTIONS = "buttons_and_actions_enabled"
    private const val KEY_SWITCHES_AND_SLIDERS = "switches_and_sliders_enabled"
    private const val KEY_CARDS_AND_GESTURES = "cards_and_gestures_enabled"
    private const val KEY_SUCCESS_AND_ALERTS = "success_and_alerts_enabled"
    private const val KEY_TYPING_AND_INPUTS = "typing_and_inputs_enabled"
    private const val KEY_HAPTIC_STYLE = "haptic_style"
    private const val KEY_TOUCH_SOUND_PRESET = "touch_sound_preset"
    private const val KEY_TOUCH_SOUND_VOLUME = "touch_sound_volume"

    const val MIN_TOUCH_SOUND_VOLUME = 0.15f
    const val MAX_TOUCH_SOUND_VOLUME = 1.0f
    const val DEFAULT_TOUCH_SOUND_VOLUME = 0.55f

    var navAndPillsEnabled by mutableStateOf(true)
        private set
    var buttonsAndActionsEnabled by mutableStateOf(true)
        private set
    var switchesAndSlidersEnabled by mutableStateOf(true)
        private set
    var cardsAndGesturesEnabled by mutableStateOf(true)
        private set
    var successAndAlertsEnabled by mutableStateOf(true)
        private set
    var typingAndInputsEnabled by mutableStateOf(false)
        private set
    var hapticStyle by mutableStateOf(HapticStyle.TAPTIC_CRISP)
        private set
    var touchSoundPreset by mutableStateOf(TouchSoundPreset.NONE)
        private set
    var touchSoundVolume by mutableFloatStateOf(DEFAULT_TOUCH_SOUND_VOLUME)
        private set

    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        navAndPillsEnabled = prefs.getBoolean(KEY_NAV_AND_PILLS, true)
        buttonsAndActionsEnabled = prefs.getBoolean(KEY_BUTTONS_AND_ACTIONS, true)
        switchesAndSlidersEnabled = prefs.getBoolean(KEY_SWITCHES_AND_SLIDERS, true)
        cardsAndGesturesEnabled = prefs.getBoolean(KEY_CARDS_AND_GESTURES, true)
        successAndAlertsEnabled = prefs.getBoolean(KEY_SUCCESS_AND_ALERTS, true)
        typingAndInputsEnabled = prefs.getBoolean(KEY_TYPING_AND_INPUTS, false)
        hapticStyle = HapticStyle.fromName(prefs.getString(KEY_HAPTIC_STYLE, HapticStyle.TAPTIC_CRISP.name))
        touchSoundPreset = if (prefs.contains(KEY_TOUCH_SOUND_PRESET)) {
            TouchSoundPreset.fromName(prefs.getString(KEY_TOUCH_SOUND_PRESET, TouchSoundPreset.NONE.name))
        } else if (DisplayPreferences.tactileClickSoundEnabled) {
            TouchSoundPreset.IOS_POP
        } else {
            TouchSoundPreset.NONE
        }
        touchSoundVolume = prefs.getFloat(KEY_TOUCH_SOUND_VOLUME, DEFAULT_TOUCH_SOUND_VOLUME)
            .coerceIn(MIN_TOUCH_SOUND_VOLUME, MAX_TOUCH_SOUND_VOLUME)
        initialized = true
    }

    fun setHapticStyle(context: Context, style: HapticStyle) {
        hapticStyle = style
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HAPTIC_STYLE, style.name)
            .apply()
    }

    fun setTouchSoundPreset(context: Context, preset: TouchSoundPreset) {
        touchSoundPreset = preset
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TOUCH_SOUND_PRESET, preset.name)
            .apply()
        DisplayPreferences.setTactileClickSoundEnabled(context, preset != TouchSoundPreset.NONE)
    }

    fun setTouchSoundVolume(context: Context, volume: Float) {
        val clamped = volume.coerceIn(MIN_TOUCH_SOUND_VOLUME, MAX_TOUCH_SOUND_VOLUME)
        touchSoundVolume = clamped
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_TOUCH_SOUND_VOLUME, clamped)
            .apply()
    }

    fun setAreaEnabled(context: Context, area: HapticArea, enabled: Boolean) {
        when (area) {
            HapticArea.NAV_AND_PILLS -> {
                navAndPillsEnabled = enabled
                persist(context, KEY_NAV_AND_PILLS, enabled)
            }
            HapticArea.BUTTONS_AND_ACTIONS -> {
                buttonsAndActionsEnabled = enabled
                persist(context, KEY_BUTTONS_AND_ACTIONS, enabled)
            }
            HapticArea.SWITCHES_AND_SLIDERS -> {
                switchesAndSlidersEnabled = enabled
                persist(context, KEY_SWITCHES_AND_SLIDERS, enabled)
            }
            HapticArea.CARDS_AND_GESTURES -> {
                cardsAndGesturesEnabled = enabled
                persist(context, KEY_CARDS_AND_GESTURES, enabled)
            }
            HapticArea.SUCCESS_AND_ALERTS -> {
                successAndAlertsEnabled = enabled
                persist(context, KEY_SUCCESS_AND_ALERTS, enabled)
            }
            HapticArea.TYPING_AND_INPUTS -> {
                typingAndInputsEnabled = enabled
                persist(context, KEY_TYPING_AND_INPUTS, enabled)
            }
        }
    }

    fun applyAllOn(context: Context) {
        setAll(
            context = context,
            navAndPills = true,
            buttonsAndActions = true,
            switchesAndSliders = true,
            cardsAndGestures = true,
            successAndAlerts = true,
            typingAndInputs = true
        )
    }

    fun applyEssential(context: Context) {
        setAll(
            context = context,
            navAndPills = true,
            buttonsAndActions = true,
            switchesAndSliders = true,
            cardsAndGestures = true,
            successAndAlerts = true,
            typingAndInputs = false
        )
    }

    fun applyNavOnly(context: Context) {
        setAll(
            context = context,
            navAndPills = true,
            buttonsAndActions = false,
            switchesAndSliders = true,
            cardsAndGestures = false,
            successAndAlerts = false,
            typingAndInputs = false
        )
    }

    fun isEnabled(area: HapticArea): Boolean = when (area) {
        HapticArea.NAV_AND_PILLS -> navAndPillsEnabled
        HapticArea.BUTTONS_AND_ACTIONS -> buttonsAndActionsEnabled
        HapticArea.SWITCHES_AND_SLIDERS -> switchesAndSlidersEnabled
        HapticArea.CARDS_AND_GESTURES -> cardsAndGesturesEnabled
        HapticArea.SUCCESS_AND_ALERTS -> successAndAlertsEnabled
        HapticArea.TYPING_AND_INPUTS -> typingAndInputsEnabled
    }

    fun activeCount(): Int = HapticArea.entries.count { isEnabled(it) }

    fun isAllOnPreset(): Boolean = HapticArea.entries.all { isEnabled(it) }

    fun isEssentialPreset(): Boolean =
        navAndPillsEnabled &&
            buttonsAndActionsEnabled &&
            switchesAndSlidersEnabled &&
            cardsAndGesturesEnabled &&
            successAndAlertsEnabled &&
            !typingAndInputsEnabled

    fun isNavOnlyPreset(): Boolean =
        navAndPillsEnabled &&
            switchesAndSlidersEnabled &&
            !buttonsAndActionsEnabled &&
            !cardsAndGesturesEnabled &&
            !successAndAlertsEnabled &&
            !typingAndInputsEnabled

    private fun persist(context: Context, key: String, value: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(key, value)
            .apply()
    }

    private fun setAll(
        context: Context,
        navAndPills: Boolean,
        buttonsAndActions: Boolean,
        switchesAndSliders: Boolean,
        cardsAndGestures: Boolean,
        successAndAlerts: Boolean,
        typingAndInputs: Boolean
    ) {
        navAndPillsEnabled = navAndPills
        buttonsAndActionsEnabled = buttonsAndActions
        switchesAndSlidersEnabled = switchesAndSliders
        cardsAndGesturesEnabled = cardsAndGestures
        successAndAlertsEnabled = successAndAlerts
        typingAndInputsEnabled = typingAndInputs
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_NAV_AND_PILLS, navAndPills)
            .putBoolean(KEY_BUTTONS_AND_ACTIONS, buttonsAndActions)
            .putBoolean(KEY_SWITCHES_AND_SLIDERS, switchesAndSliders)
            .putBoolean(KEY_CARDS_AND_GESTURES, cardsAndGestures)
            .putBoolean(KEY_SUCCESS_AND_ALERTS, successAndAlerts)
            .putBoolean(KEY_TYPING_AND_INPUTS, typingAndInputs)
            .apply()
    }
}
