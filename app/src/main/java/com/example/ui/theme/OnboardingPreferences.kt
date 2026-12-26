package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * SharedPreferences-backed flag tracking whether the user has completed (or
 * skipped) the interactive first-time App Setup Wizard.
 */
object OnboardingPreferences {
    private const val PREFS_NAME = "baagbaan_onboarding_prefs"
    private const val KEY_HAS_COMPLETED_SETUP = "has_completed_setup"

    private var initialized = false

    var hasCompletedSetup by mutableStateOf(false)
        private set

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        hasCompletedSetup = prefs.getBoolean(KEY_HAS_COMPLETED_SETUP, false)
    }

    fun setCompleted(context: Context, completed: Boolean) {
        initialized = true
        hasCompletedSetup = completed
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HAS_COMPLETED_SETUP, completed)
            .apply()
    }
}
