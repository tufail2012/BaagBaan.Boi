package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class LiquidGlassArea {
    NAV_AND_HEADER,
    RECORDS_AND_CARDS,
    DASHBOARD_AND_TOOLS,
    MENUS_AND_DIALOGS,
    CONTROLS_AND_SLIDERS,
    NEW_ENTRY_FORMS
}

/**
 * Per-area Liquid Glass scope toggles backed by SharedPreferences.
 * Only applies when Liquid Glass is active and Material 3 Soft Blur is off.
 */
object LiquidGlassScopePreferences {
    private const val PREFS_NAME = "liquid_glass_scope_prefs"
    private const val KEY_NAV_AND_HEADER = "nav_and_header_enabled"
    private const val KEY_RECORDS_AND_CARDS = "records_cards_enabled"
    private const val KEY_DASHBOARD_AND_TOOLS = "dashboard_and_tools_enabled"
    private const val KEY_MENUS_AND_DIALOGS = "menus_and_dialogs_enabled"
    private const val KEY_CONTROLS_AND_SLIDERS = "controls_and_sliders_enabled"
    private const val KEY_NEW_ENTRY_FORMS = "new_entry_forms_enabled"

    var navAndHeaderEnabled by mutableStateOf(true)
        private set
    var recordsCardsEnabled by mutableStateOf(true)
        private set
    var dashboardAndToolsEnabled by mutableStateOf(true)
        private set
    var menusAndDialogsEnabled by mutableStateOf(true)
        private set
    var controlsAndSlidersEnabled by mutableStateOf(true)
        private set
    var newEntryFormsEnabled by mutableStateOf(false)
        private set

    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        navAndHeaderEnabled = prefs.getBoolean(KEY_NAV_AND_HEADER, true)
        recordsCardsEnabled = prefs.getBoolean(KEY_RECORDS_AND_CARDS, true)
        dashboardAndToolsEnabled = prefs.getBoolean(KEY_DASHBOARD_AND_TOOLS, true)
        menusAndDialogsEnabled = prefs.getBoolean(KEY_MENUS_AND_DIALOGS, true)
        controlsAndSlidersEnabled = prefs.getBoolean(KEY_CONTROLS_AND_SLIDERS, true)
        newEntryFormsEnabled = prefs.getBoolean(KEY_NEW_ENTRY_FORMS, false)
        LiquidGlassSettings.setNavBarGlassEnabled(context, navAndHeaderEnabled)
        initialized = true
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
        controls: Boolean,
        newEntry: Boolean
    ) {
        navAndHeaderEnabled = nav
        recordsCardsEnabled = records
        dashboardAndToolsEnabled = dashboard
        menusAndDialogsEnabled = menus
        controlsAndSlidersEnabled = controls
        newEntryFormsEnabled = newEntry
        LiquidGlassSettings.setNavBarGlassEnabled(context, nav)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_NAV_AND_HEADER, nav)
            .putBoolean(KEY_RECORDS_AND_CARDS, records)
            .putBoolean(KEY_DASHBOARD_AND_TOOLS, dashboard)
            .putBoolean(KEY_MENUS_AND_DIALOGS, menus)
            .putBoolean(KEY_CONTROLS_AND_SLIDERS, controls)
            .putBoolean(KEY_NEW_ENTRY_FORMS, newEntry)
            .apply()
    }
}
