package com.example.ui.components

import com.example.ui.theme.DateDisplayFormat
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.NumberGrouping
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Central display-only formatter reading user preferences from [DisplayPreferences].
 * Never use these helpers for storage keys, Firestore values, parsing, or backup file names.
 */
object AppFormatter {

    private val INDIAN_LOCALE = Locale("en", "IN")
    private val INTERNATIONAL_LOCALE = Locale.US

    private val STORED_DATE_PATTERNS = listOf(
        "dd/MM/yyyy",
        "yyyy-MM-dd",
        "dd-MM-yyyy",
        "dd MMM yyyy",
        "yyyy/MM/dd",
        "MM/dd/yyyy"
    )

    private fun activeLocale(): Locale = when (DisplayPreferences.numberGrouping) {
        NumberGrouping.INDIAN -> INDIAN_LOCALE
        NumberGrouping.INTERNATIONAL -> INTERNATIONAL_LOCALE
    }

    /**
     * Formats a monetary amount using the rupee symbol (₹), 2 fraction digits,
     * and the configured [NumberGrouping].
     */
    fun formatMoney(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(activeLocale()).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        val sign = if (amount < 0.0) "-" else ""
        return "${sign}₹${formatter.format(abs(amount))}"
    }

    /**
     * Formats a whole-rupee amount using the rupee symbol (₹), zero fraction digits,
     * and the configured [NumberGrouping]. Matches existing `"₹${numberFmt.format(x.toLong())}"` output
     * when [NumberGrouping.INDIAN] is active.
     */
    fun formatMoneyWhole(amount: Double): String {
        val whole = amount.toLong()
        val sign = if (whole < 0L) "-" else ""
        return "${sign}₹${formatNumber(abs(whole))}"
    }

    /**
     * Formats a numeric value using the configured [NumberGrouping].
     */
    fun formatNumber(
        value: Double,
        minFractionDigits: Int = 0,
        maxFractionDigits: Int = 3
    ): String {
        val formatter = NumberFormat.getNumberInstance(activeLocale()).apply {
            minimumFractionDigits = minFractionDigits
            maximumFractionDigits = maxFractionDigits
        }
        return formatter.format(value)
    }

    fun formatNumber(value: Long): String =
        NumberFormat.getNumberInstance(activeLocale()).format(value)

    fun formatNumber(value: Int): String =
        NumberFormat.getNumberInstance(activeLocale()).format(value)

    /**
     * Formats epoch milliseconds using the configured [DateDisplayFormat].
     */
    fun formatDisplayDate(millis: Long): String {
        val pattern = DisplayPreferences.dateDisplayFormat.pattern
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(millis))
    }

    /**
     * Display-only helper for stored date strings (e.g. booking dates kept as `dd/MM/yyyy` or `yyyy-MM-dd`).
     * Returns [raw] unchanged if blank or unparseable.
     */
    fun formatDisplayDateString(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return raw
        for (pattern in STORED_DATE_PATTERNS) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                }
                val parsed = parser.parse(trimmed)
                if (parsed != null) {
                    return formatDisplayDate(parsed.time)
                }
            } catch (_: Exception) {
                // Try next known stored format.
            }
        }
        return raw
    }

    /**
     * Formats a sample preview string for the Formats settings screen.
     */
    fun formatSampleNumber(grouping: NumberGrouping, value: Long): String {
        val locale = if (grouping == NumberGrouping.INDIAN) INDIAN_LOCALE else INTERNATIONAL_LOCALE
        return NumberFormat.getNumberInstance(locale).format(value)
    }

    /**
     * Formats a sample preview date string for the Formats settings screen.
     */
    fun formatSampleDate(format: DateDisplayFormat, millis: Long): String {
        return SimpleDateFormat(format.pattern, Locale.getDefault()).format(Date(millis))
    }
}
