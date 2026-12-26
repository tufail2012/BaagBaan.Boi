package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor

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
 * Returns the clean flat default page background matching SettingsScreen:
 * Color.Black in Dark/AMOLED modes and Color(0xFFF2F2F7) in Light mode.
 */
@Suppress("UNUSED_PARAMETER")
fun getAppDimBackgroundColor(
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean = false
): Color = if (isDark || isAmoled) Color.Black else Color(0xFFF2F2F7)

/**
 * Returns a clean solid background brush matching SettingsScreen:
 * Color.Black in Dark/AMOLED modes and Color(0xFFF2F2F7) in Light mode.
 */
@Suppress("UNUSED_PARAMETER")
fun getAppDimBackgroundBrush(
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean = false
): Brush = SolidColor(if (isDark || isAmoled) Color.Black else Color(0xFFF2F2F7))

/**
 * Returns a clean solid background brush matching SettingsScreen:
 * Color.Black in Dark/AMOLED modes and Color(0xFFF2F2F7) in Light mode.
 */
@Suppress("UNUSED_PARAMETER")
fun getDynamicPaletteBackgroundBrush(
    palette: AppPalette,
    isDark: Boolean,
    isAmoled: Boolean = false
): Brush = SolidColor(if (isDark || isAmoled) Color.Black else Color(0xFFF2F2F7))

val AgriBackground = Color(0xFFF8F9FA)
val AgriSurface = Color(0xFFFFFFFF)
val AgriOutline = Color(0xFFE0E0E0)

val AgriTextPrimary = Color(0xFF212121)
val AgriTextSecondary = Color(0xFF666666)
val AgriAccentPill = Color(0xFFFFF0F0)

