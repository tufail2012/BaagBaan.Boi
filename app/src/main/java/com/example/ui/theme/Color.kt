package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val AgriRedPrimary = Color(0xFFD32F2F)
val AgriRedLight = Color(0xFFFFEBEE)
val AgriRedDark = Color(0xFF9A0007)

val AgriGreenPrimary = Color(0xFF2E7D32)
val AgriGreenLight = Color(0xFFE8F5E9)

// Section-specific brand accent colors aliased to global primary default to eliminate per-module divergence
val SectionLocalPlantsAccent = AgriRedPrimary
val SectionImportedPlantsAccent = AgriRedPrimary
val SectionRootstocksAccent = AgriRedPrimary
val SectionSiteVisitAccent = AgriRedPrimary
val SectionPruningAccent = AgriRedPrimary
val SectionGardenPlanningAccent = AgriRedPrimary
val SectionBookingsAccent = AgriRedPrimary
val SectionAttendanceAccent = AgriRedPrimary
val SectionInventoryAccent = AgriRedPrimary

/**
 * Returns the definitive global theme primary accent color across all app sections.
 * All per-module hardcoded color overrides have been eliminated to enforce a single,
 * uniform Global Theme Palette across all tabs, headers, sub-tabs, badges, and controls.
 *
 * @param serviceCategory Optional category parameter kept for binary/source compatibility.
 * @param customPaletteColor The active global theme palette color.
 * @param defaultColor Fallback color when customPaletteColor is null.
 */
fun getSectionAccentColor(
    serviceCategory: String = "",
    customPaletteColor: Color? = null,
    defaultColor: Color = AgriRedPrimary
): Color {
    if (!DisplayPreferences.sectionAccentEnabled) {
        return customPaletteColor ?: defaultColor
    }
    return customPaletteColor ?: defaultColor
}

/**
 * Transforms an accent/palette color into a very dim, subdued, low-saturation,
 * and low-luminance background tone while preserving its recognizable hue.
 */
fun getAppDimBackgroundColor(
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean = false
): Color {
    val r = (accentColor.red * 255f).toInt().coerceIn(0, 255)
    val g = (accentColor.green * 255f).toInt().coerceIn(0, 255)
    val b = (accentColor.blue * 255f).toInt().coerceIn(0, 255)
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(r, g, b, hsv)
    val hue = hsv[0]

    return when {
        isAmoled -> {
            // Pure pitch black background for AMOLED Mode
            Color(0xFF000000)
        }
        isDark -> {
            // Refined dark charcoal gray background for standard Dark Mode with a subtle tint
            val darkTone = android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.08f, 0.09f))
            Color(darkTone)
        }
        else -> {
            val toneRgb = android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.055f, 0.950f))
            Color(toneRgb)
        }
    }
}

/**
 * Computes a soft vertical gradient brush using very dim, subdued, low-saturation,
 * and low-luminance tones derived strictly from the selected accent / palette color.
 */
fun getAppDimBackgroundBrush(
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean = false
): Brush {
    val r = (accentColor.red * 255f).toInt().coerceIn(0, 255)
    val g = (accentColor.green * 255f).toInt().coerceIn(0, 255)
    val b = (accentColor.blue * 255f).toInt().coerceIn(0, 255)
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(r, g, b, hsv)
    val hue = hsv[0]

    return when {
        isAmoled -> {
            // Pure pitch black background for AMOLED Mode
            Brush.verticalGradient(
                colors = listOf(Color(0xFF000000), Color(0xFF000000))
            )
        }
        isDark -> {
            // Elegant dark slate/charcoal gray gradient for standard Dark Mode (non-pure-black, softly muted)
            val topColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.070f, 0.110f)))
            val midColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.050f, 0.090f)))
            val bottomColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.035f, 0.078f)))
            Brush.verticalGradient(
                colors = listOf(topColor, midColor, bottomColor)
            )
        }
        else -> {
            // Softer, more muted multi-color vertical gradient for light mode
            val topColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.040f, 0.955f)))
            val midColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.025f, 0.968f)))
            val bottomColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.015f, 0.980f)))
            Brush.verticalGradient(
                colors = listOf(topColor, midColor, bottomColor)
            )
        }
    }
}

/**
 * Computes a subtle, dim multi-color gradient background brush dynamically
 * generated from the currently selected AppPalette.
 *
 * It uses the selected palette's primary, secondary, and tertiary colors converted into
 * soft, low-saturation, dim tones to maintain optimal readability without overpowering the UI.
 * When the user changes palettes, this gradient automatically transforms across the Dashboard.
 */
fun getDynamicPaletteBackgroundBrush(
    palette: AppPalette,
    isDark: Boolean,
    isAmoled: Boolean = false
): Brush {
    if (isAmoled) {
        return Brush.verticalGradient(
            colors = listOf(Color.Black, Color.Black)
        )
    }

    if (palette.isTwoColor) {
        return if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF131316),
                    Color(0xFF101013),
                    Color(0xFF0D0D0F)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF8FAFC),
                    Color(0xFFF1F5F9),
                    Color(0xFFE2E8F0)
                )
            )
        }
    }

    fun toDimSoftTone(color: Color, saturationFactor: Float, valueLight: Float, valueDark: Float): Color {
        val r = (color.red * 255f).toInt().coerceIn(0, 255)
        val g = (color.green * 255f).toInt().coerceIn(0, 255)
        val b = (color.blue * 255f).toInt().coerceIn(0, 255)
        val hsv = FloatArray(3)
        android.graphics.Color.RGBToHSV(r, g, b, hsv)
        val hue = hsv[0]

        return if (isDark) {
            val sat = (hsv[1] * saturationFactor * 0.70f).coerceIn(0.04f, 0.12f)
            Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, valueDark)))
        } else {
            val sat = (hsv[1] * saturationFactor).coerceIn(0.025f, 0.065f)
            Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, valueLight)))
        }
    }

    val topTone = toDimSoftTone(palette.primary, saturationFactor = 0.18f, valueLight = 0.962f, valueDark = 0.110f)
    val midTone = toDimSoftTone(palette.secondary, saturationFactor = 0.16f, valueLight = 0.968f, valueDark = 0.092f)
    val bottomTone = toDimSoftTone(palette.tertiary, saturationFactor = 0.14f, valueLight = 0.976f, valueDark = 0.080f)

    return Brush.verticalGradient(
        colors = listOf(topTone, midTone, bottomTone)
    )
}

val AgriBackground = Color(0xFFF8F9FA)
val AgriSurface = Color(0xFFFFFFFF)
val AgriOutline = Color(0xFFE0E0E0)

val AgriTextPrimary = Color(0xFF212121)
val AgriTextSecondary = Color(0xFF666666)
val AgriAccentPill = Color(0xFFFFF0F0)

