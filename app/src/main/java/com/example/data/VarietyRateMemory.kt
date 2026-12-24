package com.example.data

import android.content.Context
import java.util.Locale

/**
 * Lightweight SharedPreferences memory for the last saved unit rate per
 * normalized "${serviceType}_${plantVariety}" pair.
 */
object VarietyRateMemory {
    private const val PREFS_NAME = "variety_rate_memory"

    private fun keyFor(serviceType: String, variety: String): String {
        val normService = serviceType.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), "_")
        val normVariety = variety.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), "_")
        return "${normService}_${normVariety}"
    }

    fun saveRate(context: Context, serviceType: String, variety: String, rate: Double) {
        if (serviceType.isBlank() || variety.isBlank() || !rate.isFinite() || rate <= 0.0) return
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(keyFor(serviceType, variety), formatRate(rate))
            .apply()
    }

    fun getLastRate(context: Context, serviceType: String, variety: String): Double? {
        if (serviceType.isBlank() || variety.isBlank()) return null
        val raw = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(keyFor(serviceType, variety), null)
            ?: return null
        val parsed = raw.toDoubleOrNull() ?: return null
        return parsed.takeIf { it.isFinite() && it > 0.0 }
    }

    fun formatRate(rate: Double): String {
        if (!rate.isFinite() || rate <= 0.0) return ""
        return if (rate % 1.0 == 0.0) {
            rate.toLong().toString()
        } else {
            val formatted = String.format(Locale.US, "%.2f", rate)
            formatted.trimEnd('0').trimEnd('.')
        }
    }
}
