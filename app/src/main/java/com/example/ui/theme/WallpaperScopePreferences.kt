package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf

enum class WallpaperScreen(
    val key: String,
    val label: String,
    val subtitle: String
) {
    RECORDS("records", "Records", "All 6 booking & service record lists"),
    NEW_ENTRY("new_entry", "New Entry Forms", "All 6 new entry accordion forms"),
    VIEW_DETAILS("view_details", "View Details", "Booking & garden record detail screens"),
    DASHBOARD("dashboard", "Dashboard", "Business overview & quick hub"),
    PAYFLOW("payflow", "PayFlow", "Khata ledger & party details"),
    CONTACTS("contacts", "Contacts", "Contact directory & 360° farmer profiles"),
    ATTENDANCE("attendance", "Attendance", "Workers, daily marking & payroll calendar"),
    INVENTORY("inventory", "Inventory", "Stock & nursery inventory manager"),
    REMINDERS("reminders", "Reminders", "Payment & seasonal reminders"),
    GLOBAL_SEARCH("global_search", "Global Search", "Cross-book search results"),
    NOTIFICATIONS("notifications", "Notifications", "Notification Center sheet"),
    SETTINGS("settings", "Settings & Account", "Settings & account security screens"),
    APPEARANCE("appearance", "Appearance & Studios", "Theme, palettes, glass & studio sub-pages"),
    BUSINESS_AND_TEMPLATES("business_templates", "Business & Templates", "Business info & WhatsApp/SMS templates"),
    BACKUP_AND_RECYCLE_BIN("backup_recycle", "Backup & Recycle Bin", "Cloud/local backup & deleted items"),
    APP_LOCK_AND_LOGIN("applock_login", "App Lock & Login", "PIN/pattern/password lock & sign-in")
}

/**
 * Per-page custom Wallpaper scope toggles backed by SharedPreferences
 * and Compose observable state. Defaults to true for every screen so once
 * a user selects a wallpaper it appears everywhere, and individual screens
 * can be turned off independently with zero lag.
 */
object WallpaperScopePreferences {
    private const val PREFS_NAME = "wallpaper_scope_prefs"
    private const val KEY_PREFIX = "wallpaper_screen_"

    private val screenStates = mutableStateMapOf<WallpaperScreen, Boolean>()
    private var initialized = false

    val enabledCount: Int
        get() = WallpaperScreen.entries.count { isEnabled(it) }

    fun init(context: Context) {
        if (initialized) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        WallpaperScreen.entries.forEach { screen ->
            screenStates[screen] = prefs.getBoolean(KEY_PREFIX + screen.key, true)
        }
        initialized = true
    }

    fun isEnabled(screen: WallpaperScreen): Boolean = screenStates[screen] ?: true

    fun setEnabled(context: Context, screen: WallpaperScreen, enabled: Boolean) {
        screenStates[screen] = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PREFIX + screen.key, enabled)
            .apply()
    }

    fun setAll(context: Context, enabled: Boolean) {
        val editor = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
        WallpaperScreen.entries.forEach { screen ->
            screenStates[screen] = enabled
            editor.putBoolean(KEY_PREFIX + screen.key, enabled)
        }
        editor.apply()
    }
}
