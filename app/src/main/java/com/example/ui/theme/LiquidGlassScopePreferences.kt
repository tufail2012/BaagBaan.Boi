package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class LiquidGlassArea {
    NAV_AND_HEADER,
    RECORDS_AND_CARDS,
    DASHBOARD_AND_TOOLS,
    MENUS_AND_DIALOGS,
    NOTIFICATION_CENTER,
    CONTROLS_AND_SLIDERS,
    NEW_ENTRY_FORMS
}

/**
 * Per-area Liquid Glass scope toggles and blur overrides backed by SharedPreferences.
 * Only applies when Liquid Glass is active and Material 3 Soft Blur is off.
 */
object LiquidGlassScopePreferences {
    private const val PREFS_NAME = "liquid_glass_scope_prefs"
    private const val KEY_NAV_AND_HEADER = "nav_and_header_enabled"
    private const val KEY_RECORDS_AND_CARDS = "records_cards_enabled"
    private const val KEY_DASHBOARD_AND_TOOLS = "dashboard_and_tools_enabled"
    private const val KEY_MENUS_AND_DIALOGS = "menus_and_dialogs_enabled"
    private const val KEY_NOTIFICATION_CENTER = "notification_center_enabled"
    private const val KEY_CONTROLS_AND_SLIDERS = "controls_and_sliders_enabled"
    private const val KEY_NEW_ENTRY_FORMS = "new_entry_forms_enabled"

    private const val KEY_BLUR_NAV_AND_HEADER = "blur_override_nav_and_header"
    private const val KEY_BLUR_RECORDS_AND_CARDS = "blur_override_records_and_cards"
    private const val KEY_BLUR_MENUS_AND_DIALOGS = "blur_override_menus_and_dialogs"
    private const val KEY_BLUR_NOTIFICATION_CENTER = "blur_override_notification_center"
    private const val KEY_BLUR_DASHBOARD_AND_TOOLS = "blur_override_dashboard_and_tools"
    private const val KEY_BLUR_NEW_ENTRY_FORMS = "blur_override_new_entry_forms"
    private const val KEY_BLUR_CONTROLS_AND_SLIDERS = "blur_override_controls_and_sliders"

    const val AUTO_BLUR_DP = -1f
    const val MIN_BLUR_OVERRIDE_DP = 0f
    const val MAX_BLUR_OVERRIDE_DP = 24f

    var navAndHeaderEnabled by mutableStateOf(true)
        private set
    var recordsCardsEnabled by mutableStateOf(true)
        private set
    var dashboardAndToolsEnabled by mutableStateOf(true)
        private set
    var menusAndDialogsEnabled by mutableStateOf(true)
        private set
    var notificationCenterEnabled by mutableStateOf(true)
        private set
    var controlsAndSlidersEnabled by mutableStateOf(true)
        private set
    var newEntryFormsEnabled by mutableStateOf(true)
        private set

    private var blurNavAndHeader by mutableFloatStateOf(AUTO_BLUR_DP)
    private var blurRecordsAndCards by mutableFloatStateOf(AUTO_BLUR_DP)
    private var blurMenusAndDialogs by mutableFloatStateOf(AUTO_BLUR_DP)
    private var blurNotificationCenter by mutableFloatStateOf(AUTO_BLUR_DP)
    private var blurDashboardAndTools by mutableFloatStateOf(AUTO_BLUR_DP)
    private var blurNewEntryForms by mutableFloatStateOf(AUTO_BLUR_DP)
    private var blurControlsAndSliders by mutableFloatStateOf(AUTO_BLUR_DP)

    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        navAndHeaderEnabled = prefs.getBoolean(KEY_NAV_AND_HEADER, true)
        recordsCardsEnabled = prefs.getBoolean(KEY_RECORDS_AND_CARDS, true)
        dashboardAndToolsEnabled = prefs.getBoolean(KEY_DASHBOARD_AND_TOOLS, true)
        menusAndDialogsEnabled = prefs.getBoolean(KEY_MENUS_AND_DIALOGS, true)
        notificationCenterEnabled = prefs.getBoolean(KEY_NOTIFICATION_CENTER, true)
        controlsAndSlidersEnabled = prefs.getBoolean(KEY_CONTROLS_AND_SLIDERS, true)
        newEntryFormsEnabled = prefs.getBoolean(KEY_NEW_ENTRY_FORMS, true)

        blurNavAndHeader = sanitizeBlurOverride(prefs.getFloat(KEY_BLUR_NAV_AND_HEADER, AUTO_BLUR_DP))
        blurRecordsAndCards = sanitizeBlurOverride(prefs.getFloat(KEY_BLUR_RECORDS_AND_CARDS, AUTO_BLUR_DP))
        blurMenusAndDialogs = sanitizeBlurOverride(prefs.getFloat(KEY_BLUR_MENUS_AND_DIALOGS, AUTO_BLUR_DP))
        blurNotificationCenter = sanitizeBlurOverride(prefs.getFloat(KEY_BLUR_NOTIFICATION_CENTER, AUTO_BLUR_DP))
        blurDashboardAndTools = sanitizeBlurOverride(prefs.getFloat(KEY_BLUR_DASHBOARD_AND_TOOLS, AUTO_BLUR_DP))
        blurNewEntryForms = sanitizeBlurOverride(prefs.getFloat(KEY_BLUR_NEW_ENTRY_FORMS, AUTO_BLUR_DP))
        blurControlsAndSliders = sanitizeBlurOverride(prefs.getFloat(KEY_BLUR_CONTROLS_AND_SLIDERS, AUTO_BLUR_DP))

        LiquidGlassSettings.setNavBarGlassEnabled(context, navAndHeaderEnabled)
        initialized = true
    }

    private fun sanitizeBlurOverride(value: Float): Float =
        if (!value.isFinite() || value < 0f) AUTO_BLUR_DP else value.coerceIn(MIN_BLUR_OVERRIDE_DP, MAX_BLUR_OVERRIDE_DP)

    fun getAreaBlurOverrideDp(area: LiquidGlassArea): Float = when (area) {
        LiquidGlassArea.NAV_AND_HEADER -> blurNavAndHeader
        LiquidGlassArea.RECORDS_AND_CARDS -> blurRecordsAndCards
        LiquidGlassArea.MENUS_AND_DIALOGS -> blurMenusAndDialogs
        LiquidGlassArea.NOTIFICATION_CENTER -> blurNotificationCenter
        LiquidGlassArea.DASHBOARD_AND_TOOLS -> blurDashboardAndTools
        LiquidGlassArea.NEW_ENTRY_FORMS -> blurNewEntryForms
        LiquidGlassArea.CONTROLS_AND_SLIDERS -> blurControlsAndSliders
    }

    fun setAreaBlurOverrideDp(context: Context, area: LiquidGlassArea, dp: Float) {
        val sanitized = sanitizeBlurOverride(dp)
        val key = when (area) {
            LiquidGlassArea.NAV_AND_HEADER -> {
                blurNavAndHeader = sanitized
                KEY_BLUR_NAV_AND_HEADER
            }
            LiquidGlassArea.RECORDS_AND_CARDS -> {
                blurRecordsAndCards = sanitized
                KEY_BLUR_RECORDS_AND_CARDS
            }
            LiquidGlassArea.MENUS_AND_DIALOGS -> {
                blurMenusAndDialogs = sanitized
                KEY_BLUR_MENUS_AND_DIALOGS
            }
            LiquidGlassArea.NOTIFICATION_CENTER -> {
                blurNotificationCenter = sanitized
                KEY_BLUR_NOTIFICATION_CENTER
            }
            LiquidGlassArea.DASHBOARD_AND_TOOLS -> {
                blurDashboardAndTools = sanitized
                KEY_BLUR_DASHBOARD_AND_TOOLS
            }
            LiquidGlassArea.NEW_ENTRY_FORMS -> {
                blurNewEntryForms = sanitized
                KEY_BLUR_NEW_ENTRY_FORMS
            }
            LiquidGlassArea.CONTROLS_AND_SLIDERS -> {
                blurControlsAndSliders = sanitized
                KEY_BLUR_CONTROLS_AND_SLIDERS
            }
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(key, sanitized)
            .apply()
    }

    fun resetAllAreaBlurs(context: Context) {
        blurNavAndHeader = AUTO_BLUR_DP
        blurRecordsAndCards = AUTO_BLUR_DP
        blurMenusAndDialogs = AUTO_BLUR_DP
        blurNotificationCenter = AUTO_BLUR_DP
        blurDashboardAndTools = AUTO_BLUR_DP
        blurNewEntryForms = AUTO_BLUR_DP
        blurControlsAndSliders = AUTO_BLUR_DP
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_BLUR_NAV_AND_HEADER, AUTO_BLUR_DP)
            .putFloat(KEY_BLUR_RECORDS_AND_CARDS, AUTO_BLUR_DP)
            .putFloat(KEY_BLUR_MENUS_AND_DIALOGS, AUTO_BLUR_DP)
            .putFloat(KEY_BLUR_NOTIFICATION_CENTER, AUTO_BLUR_DP)
            .putFloat(KEY_BLUR_DASHBOARD_AND_TOOLS, AUTO_BLUR_DP)
            .putFloat(KEY_BLUR_NEW_ENTRY_FORMS, AUTO_BLUR_DP)
            .putFloat(KEY_BLUR_CONTROLS_AND_SLIDERS, AUTO_BLUR_DP)
            .apply()
    }

    fun setNavAndHeaderEnabled(context: Context, value: Boolean) {
        navAndHeaderEnabled = value
        persist(context, KEY_NAV_AND_HEADER, value)
        LiquidGlassSettings.setNavBarGlassEnabled(context, value)
    }

    fun setRecordsCardsEnabled(context: Context, value: Boolean) {
        recordsCardsEnabled = value
        persist(context, KEY_RECORDS_AND_CARDS, value)
    }

    fun setDashboardAndToolsEnabled(context: Context, value: Boolean) {
        dashboardAndToolsEnabled = value
        persist(context, KEY_DASHBOARD_AND_TOOLS, value)
    }

    fun setMenusAndDialogsEnabled(context: Context, value: Boolean) {
        menusAndDialogsEnabled = value
        persist(context, KEY_MENUS_AND_DIALOGS, value)
    }

    fun setNotificationCenterEnabled(context: Context, value: Boolean) {
        notificationCenterEnabled = value
        persist(context, KEY_NOTIFICATION_CENTER, value)
    }

    fun setControlsAndSlidersEnabled(context: Context, value: Boolean) {
        controlsAndSlidersEnabled = value
        persist(context, KEY_CONTROLS_AND_SLIDERS, value)
    }

    fun setNewEntryFormsEnabled(context: Context, value: Boolean) {
        newEntryFormsEnabled = value
        persist(context, KEY_NEW_ENTRY_FORMS, value)
    }

    fun enableAll(context: Context) {
        setAll(
            context = context,
            nav = true,
            records = true,
            dashboard = true,
            menus = true,
            notifications = true,
            controls = true,
            newEntry = true
        )
    }

    fun enableNavOnly(context: Context) {
        setAll(
            context = context,
            nav = true,
            records = false,
            dashboard = false,
            menus = false,
            notifications = false,
            controls = false,
            newEntry = false
        )
    }

    fun resetDefaults(context: Context) {
        setAll(
            context = context,
            nav = true,
            records = true,
            dashboard = true,
            menus = true,
            notifications = true,
            controls = true,
            newEntry = false
        )
    }

    fun isEnabled(area: LiquidGlassArea): Boolean {
        if (!LiquidGlassPreference.enabled || MaterialLookPreference.enabled) return false
        return when (area) {
            LiquidGlassArea.NAV_AND_HEADER -> navAndHeaderEnabled
            LiquidGlassArea.RECORDS_AND_CARDS -> recordsCardsEnabled
            LiquidGlassArea.DASHBOARD_AND_TOOLS -> dashboardAndToolsEnabled
            LiquidGlassArea.MENUS_AND_DIALOGS -> menusAndDialogsEnabled
            LiquidGlassArea.NOTIFICATION_CENTER -> notificationCenterEnabled
            LiquidGlassArea.CONTROLS_AND_SLIDERS -> controlsAndSlidersEnabled
            LiquidGlassArea.NEW_ENTRY_FORMS -> newEntryFormsEnabled
        }
    }

    private fun persist(context: Context, key: String, value: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(key, value)
            .apply()
    }

    private fun setAll(
        context: Context,
        nav: Boolean,
        records: Boolean,
        dashboard: Boolean,
        menus: Boolean,
        notifications: Boolean,
        controls: Boolean,
        newEntry: Boolean
    ) {
        navAndHeaderEnabled = nav
        recordsCardsEnabled = records
        dashboardAndToolsEnabled = dashboard
        menusAndDialogsEnabled = menus
        notificationCenterEnabled = notifications
        controlsAndSlidersEnabled = controls
        newEntryFormsEnabled = newEntry
        LiquidGlassSettings.setNavBarGlassEnabled(context, nav)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_NAV_AND_HEADER, nav)
            .putBoolean(KEY_RECORDS_AND_CARDS, records)
            .putBoolean(KEY_DASHBOARD_AND_TOOLS, dashboard)
            .putBoolean(KEY_MENUS_AND_DIALOGS, menus)
            .putBoolean(KEY_NOTIFICATION_CENTER, notifications)
            .putBoolean(KEY_CONTROLS_AND_SLIDERS, controls)
            .putBoolean(KEY_NEW_ENTRY_FORMS, newEntry)
            .apply()
    }
}
