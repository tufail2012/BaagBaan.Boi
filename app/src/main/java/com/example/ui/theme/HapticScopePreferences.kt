package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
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
        initialized = true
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
