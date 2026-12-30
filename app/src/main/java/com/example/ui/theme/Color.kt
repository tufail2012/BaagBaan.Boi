package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp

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
 * Returns the clean solid page background harmonized with [accentColor]:
 * - Pure Black AMOLED (`isAmoled == true`): ALWAYS pitch-black `Color.Black`.
 * - Standard Dark Mode (`isDark && !isAmoled`): Rich charcoal subtly tinted with [accentColor] (neutral: `#101114`).
 * - Light Mode (`!isDark && !isAmoled`): Clean airy canvas subtly harmonized with [accentColor] (neutral: `#F2F2F7`).
 */
fun getAppDimBackgroundColor(
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean = false,
    isNeutral: Boolean = false
): Color = when {
    isAmoled -> Color.Black
    isDark -> if (isNeutral) Color(0xFF101114) else lerp(Color(0xFF101216), accentColor, 0.05f)
    else -> if (isNeutral) Color(0xFFF2F2F7) else lerp(Color(0xFFF5F6F8), accentColor, 0.038f)
}

/**
 * Returns a clean solid background brush harmonized with [accentColor] (zero gradients).
 */
fun getAppDimBackgroundBrush(
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean = false,
    isNeutral: Boolean = false
): Brush = SolidColor(
    getAppDimBackgroundColor(
        accentColor = accentColor,
        isDark = isDark,
        isAmoled = isAmoled,
        isNeutral = isNeutral
    )
)

/**
 * Returns a clean solid background brush harmonized with [palette] (zero gradients).
 */
fun getDynamicPaletteBackgroundBrush(
    palette: AppPalette,
    isDark: Boolean,
    isAmoled: Boolean = false
): Brush = SolidColor(
    when {
        isAmoled -> Color.Black
        isDark -> if (palette.isTwoColor) Color(0xFF101114) else lerp(Color(0xFF101216), palette.getPrimary(true, false), 0.045f)
        else -> if (palette.isTwoColor) Color(0xFFF2F2F7) else lerp(Color(0xFFF5F6F8), palette.getPrimary(false, false), 0.038f)
    }
)

val AgriBackground = Color(0xFFF8F9FA)
val AgriSurface = Color(0xFFFFFFFF)
val AgriOutline = Color(0xFFE0E0E0)

val AgriTextPrimary = Color(0xFF212121)
val AgriTextSecondary = Color(0xFF666666)
val AgriAccentPill = Color(0xFFFFF0F0)

