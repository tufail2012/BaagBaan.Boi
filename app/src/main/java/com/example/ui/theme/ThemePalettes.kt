package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Calculates high-contrast accessible text/icon color for any surface.
 */
fun getAccessibleTextColor(
    surfaceColor: Color,
    fallbackLight: Color = Color(0xFFFAFAFA),
    fallbackDark: Color = Color(0xFF0F172A)
): Color {
    val lum = surfaceColor.luminance()
    return if (lum > 0.48f) fallbackDark else fallbackLight
}

/**
 * Predefined 4-color and 2-color App Palettes
 *
 * COLOR ROLES:
 * - PRIMARY: Main/primary action buttons, selected tab text/icons, active navigation icon,
 *            selected navigation pill, important action icons (Add, Save, Edit, Refresh),
 *            focused input-field border/glow, active indicators, important interactive highlights.
 * - SECONDARY: Supporting card surfaces, input-field surface tint, secondary button backgrounds,
 *              chips, supporting containers, subtle UI surface accents.
 * - TERTIARY: Status badges, notification accents, small visual highlights, supporting indicators,
 *             secondary decorative accents, subtle gradient/reflection details.
 * - NEUTRAL: General body text, form values, inactive tab text, inactive icons, borders, dividers,
 *            structural UI elements, contrast areas.
 */
data class AppPalette(
    val id: String,
    val name: String,
    val isTwoColor: Boolean = false,
    val primaryHex: String,
    val secondaryHex: String,
    val tertiaryHex: String = secondaryHex,
    val neutralHex: String = secondaryHex,
    val primaryName: String = "",
    val secondaryName: String = "",
    val tertiaryName: String = "",
    val neutralName: String = ""
) {
    val isPredefinedPalette: Boolean
        get() = PredefinedThemePalettes.any { it.id.equals(id, ignoreCase = true) }

    val primary: Color get() = try {
        Color(android.graphics.Color.parseColor(primaryHex))
    } catch (e: Exception) {
        Color(0xFFD32F2F)
    }

    val secondary: Color get() = try {
        Color(android.graphics.Color.parseColor(secondaryHex))
    } catch (e: Exception) {
        Color(0xFFFB923C)
    }

    val tertiary: Color get() = try {
        Color(android.graphics.Color.parseColor(tertiaryHex))
    } catch (e: Exception) {
        Color(0xFF10B981)
    }

    val neutral: Color get() = try {
        Color(android.graphics.Color.parseColor(neutralHex))
    } catch (e: Exception) {
        Color(0xFFE2E8F0)
    }

    /**
     * Resolves the Primary color for interactive components across light, dark, and AMOLED modes.
     * Differentiates Monochrome (Zinc/Graphite) from Black & White (pure ink-and-paper contrast),
     * and brightens deep 4-color accents in Dark/AMOLED for crisp legibility.
     */
    fun getPrimary(isDark: Boolean, isAmoled: Boolean = false): Color {
        val darkOrAmoled = isDark || isAmoled
        return when (id.lowercase()) {
            "monochrome" -> if (darkOrAmoled) Color(0xFFE4E4E7) else Color(0xFF27272A)
            "black_and_white" -> if (darkOrAmoled) Color.White else Color.Black
            "apple_bloom" -> if (darkOrAmoled) Color(0xFFEF4444) else primary
            "royal_garden" -> if (darkOrAmoled) Color(0xFFA78BFA) else primary
            "ocean_breeze" -> if (darkOrAmoled) Color(0xFF38BDF8) else primary
            "tropical_garden" -> if (darkOrAmoled) Color(0xFF14B8A6) else primary
            "sunset_orchard" -> if (darkOrAmoled) Color(0xFFFB923C) else primary
            "berry_blossom" -> if (darkOrAmoled) Color(0xFFF472B6) else primary
            else -> if (isTwoColor) {
                if (darkOrAmoled) Color.White else Color(0xFF09090B)
            } else {
                primary
            }
        }
    }

    /**
     * Resolves the Secondary color for supporting surfaces, chips, and containers.
     */
    fun getSecondary(isDark: Boolean, isAmoled: Boolean = false): Color {
        val darkOrAmoled = isDark || isAmoled
        return when (id.lowercase()) {
            "monochrome" -> if (darkOrAmoled) Color(0xFF3F3F46) else Color(0xFFE4E4E7)
            "black_and_white" -> if (darkOrAmoled) Color(0xFF1A1A1A) else Color(0xFFF2F2F2)
            else -> if (isTwoColor) {
                if (darkOrAmoled) Color(0xFF18181B) else Color(0xFFF4F4F5)
            } else {
                secondary
            }
        }
    }

    /**
     * Resolves the Tertiary color for status badges, notification accents, and highlights.
     */
    fun getTertiary(isDark: Boolean, isAmoled: Boolean = false): Color {
        val darkOrAmoled = isDark || isAmoled
        return when (id.lowercase()) {
            "monochrome" -> if (darkOrAmoled) Color(0xFFA1A1AA) else Color(0xFF52525B)
            "black_and_white" -> if (darkOrAmoled) Color(0xFFD4D4D8) else Color(0xFF262626)
            else -> if (isTwoColor) {
                if (darkOrAmoled) Color(0xFFA1A1AA) else Color(0xFF52525B)
            } else {
                tertiary
            }
        }
    }

    /**
     * Resolves the Neutral color.
     */
    fun getNeutral(isDark: Boolean, isAmoled: Boolean = false): Color {
        val darkOrAmoled = isDark || isAmoled
        return when (id.lowercase()) {
            "monochrome" -> if (darkOrAmoled) Color(0xFFE4E4E7) else Color(0xFF18181B)
            "black_and_white" -> if (darkOrAmoled) Color.White else Color.Black
            else -> if (isTwoColor) {
                if (darkOrAmoled) Color.White else Color(0xFF0F172A)
            } else {
                neutral
            }
        }
    }

    /**
     * Resolves high-contrast readable text for body, headings, and form values.
     * Guaranteed never to produce dark text on dark surfaces or light text on light surfaces.
     */
    fun getNeutralTextColor(isDark: Boolean): Color {
        return if (isDark) {
            if (isTwoColor) Color(0xFFFAFAFA) else {
                if (neutral.luminance() > 0.45f) neutral else Color(0xFFF8FAFC)
            }
        } else {
            if (isTwoColor) Color(0xFF09090B) else Color(0xFF0F172A)
        }
    }

    /**
     * Resolves secondary/muted text color for inactive tabs, subtitles, and labels.
     */
    fun getNeutralMutedTextColor(isDark: Boolean): Color {
        return if (isDark) {
            if (isTwoColor) Color(0xFFD4D4D8) else Color(0xFFCBD5E1)
        } else {
            if (isTwoColor) Color(0xFF52525B) else Color(0xFF475569)
        }
    }

    /**
     * Resolves border and divider colors with high structural clarity.
     */
    fun getNeutralBorderColor(isDark: Boolean): Color {
        return if (isDark) {
            if (isTwoColor) Color(0xFF3F3F46) else neutral.copy(alpha = 0.35f)
        } else {
            if (isTwoColor) Color(0xFFE4E4E7) else neutral.copy(alpha = 0.40f)
        }
    }

    /**
     * Resolves inactive icon color.
     */
    fun getNeutralIconColor(isDark: Boolean): Color {
        return if (isDark) {
            if (isTwoColor) Color(0xFFD4D4D8) else Color(0xFF94A3B8)
        } else {
            if (isTwoColor) Color(0xFF52525B) else Color(0xFF64748B)
        }
    }

    /**
     * Resolves supporting card background tint.
     */
    fun getSupportingCardTint(isDark: Boolean, isAmoled: Boolean = false): Color {
        return if (isTwoColor) {
            if (isAmoled) Color(0xFF0A0A0A) else if (isDark) Color(0xFF18181B) else Color(0xFFF4F4F5)
        } else {
            if (isDark) secondary.copy(alpha = 0.12f) else secondary.copy(alpha = 0.08f)
        }
    }

    /**
     * Resolves input field inner surface tint.
     */
    fun getInputSurfaceTint(isDark: Boolean, isAmoled: Boolean = false): Color {
        return if (isTwoColor) {
            if (isDark || isAmoled) Color(0xFF141416) else Color(0xFFF9FAFB)
        } else {
            if (isDark) secondary.copy(alpha = 0.08f) else secondary.copy(alpha = 0.06f)
        }
    }
}

/**
 * 8 Predefined Theme Palettes
 */
val PredefinedThemePalettes = listOf(
    // 1. Apple Bloom
    AppPalette(
        id = "apple_bloom",
        name = "1. Apple Bloom",
        isTwoColor = false,
        primaryHex = "#E53935",
        secondaryHex = "#FF8A65",
        tertiaryHex = "#4CAF50",
        neutralHex = "#FFF8E7",
        primaryName = "Apple Red",
        secondaryName = "Coral Peach",
        tertiaryName = "Leaf Green",
        neutralName = "Warm Cream"
    ),
    // 2. Royal Garden
    AppPalette(
        id = "royal_garden",
        name = "2. Royal Garden",
        isTwoColor = false,
        primaryHex = "#7C3AED",
        secondaryHex = "#C084FC",
        tertiaryHex = "#10B981",
        neutralHex = "#EDE9FE",
        primaryName = "Royal Purple",
        secondaryName = "Soft Orchid",
        tertiaryName = "Garden Green",
        neutralName = "Pale Lavender"
    ),
    // 3. Ocean Breeze
    AppPalette(
        id = "ocean_breeze",
        name = "3. Ocean Breeze",
        isTwoColor = false,
        primaryHex = "#0284C7",
        secondaryHex = "#06B6D4",
        tertiaryHex = "#2DD4BF",
        neutralHex = "#E0F2FE",
        primaryName = "Ocean Blue",
        secondaryName = "Aqua Teal",
        tertiaryName = "Seafoam Green",
        neutralName = "Soft Sky"
    ),
    // 4. Tropical Garden
    AppPalette(
        id = "tropical_garden",
        name = "4. Tropical Garden",
        isTwoColor = false,
        primaryHex = "#0F766E",
        secondaryHex = "#06B6D4",
        tertiaryHex = "#EAB308",
        neutralHex = "#BEF264",
        primaryName = "Emerald Teal",
        secondaryName = "Tropical Cyan",
        tertiaryName = "Golden Yellow",
        neutralName = "Fresh Lime"
    ),
    // 5. Sunset Orchard
    AppPalette(
        id = "sunset_orchard",
        name = "5. Sunset Orchard",
        isTwoColor = false,
        primaryHex = "#EA580C",
        secondaryHex = "#FB7185",
        tertiaryHex = "#F59E0B",
        neutralHex = "#FFEDD5",
        primaryName = "Sunset Orange",
        secondaryName = "Coral Pink",
        tertiaryName = "Golden Amber",
        neutralName = "Peach Cream"
    ),
    // 6. Berry Blossom
    AppPalette(
        id = "berry_blossom",
        name = "6. Berry Blossom",
        isTwoColor = false,
        primaryHex = "#DB2777",
        secondaryHex = "#8B5CF6",
        tertiaryHex = "#F472B6",
        neutralHex = "#FCE7F3",
        primaryName = "Berry Magenta",
        secondaryName = "Soft Violet",
        tertiaryName = "Rose Pink",
        neutralName = "Pale Blush"
    ),
    // 7. Monochrome (Refined Zinc / Graphite contrast)
    AppPalette(
        id = "monochrome",
        name = "7. Monochrome",
        isTwoColor = true,
        primaryHex = "#27272A",
        secondaryHex = "#E4E4E7",
        tertiaryHex = "#52525B",
        neutralHex = "#A1A1AA",
        primaryName = "Graphite",
        secondaryName = "Soft Zinc",
        tertiaryName = "Steel Gray",
        neutralName = "Silver Zinc"
    ),
    // 8. Black & White (Pure maximum ink-and-paper contrast)
    AppPalette(
        id = "black_and_white",
        name = "8. Black & White",
        isTwoColor = true,
        primaryHex = "#000000",
        secondaryHex = "#FFFFFF",
        tertiaryHex = "#262626",
        neutralHex = "#D4D4D8",
        primaryName = "Pure Black",
        secondaryName = "Pure White",
        tertiaryName = "Deep Ink",
        neutralName = "Crisp Light"
    ),
    // 9. Pixel Iris (Material 3 Expressive)
    AppPalette(
        id = "pixel_iris",
        name = "Pixel Iris",
        isTwoColor = false,
        primaryHex = "#6750A4",
        secondaryHex = "#625B71",
        tertiaryHex = "#B5437A",
        neutralHex = "#E8DEF8",
        primaryName = "Iris Violet",
        secondaryName = "Muted Plum",
        tertiaryName = "Berry Rose",
        neutralName = "Soft Lavender"
    ),
    // 10. Pixel Botanical (Material 3 Expressive)
    AppPalette(
        id = "pixel_botanical",
        name = "Pixel Botanical",
        isTwoColor = false,
        primaryHex = "#2D6A4F",
        secondaryHex = "#52796F",
        tertiaryHex = "#C87D32",
        neutralHex = "#D8F3DC",
        primaryName = "Deep Forest",
        secondaryName = "Sage Slate",
        tertiaryName = "Warm Ochre",
        neutralName = "Mint Cream"
    ),
    // 11. Pixel Terracotta (Material 3 Expressive)
    AppPalette(
        id = "pixel_terracotta",
        name = "Pixel Terracotta",
        isTwoColor = false,
        primaryHex = "#B84A27",
        secondaryHex = "#7D5260",
        tertiaryHex = "#3B6B5C",
        neutralHex = "#F6E4DC",
        primaryName = "Terracotta Clay",
        secondaryName = "Dusty Mauve",
        tertiaryName = "Pine Sage",
        neutralName = "Warm Sand"
    ),
    // 12. Pixel Cobalt (Material 3 Expressive)
    AppPalette(
        id = "pixel_cobalt",
        name = "Pixel Cobalt",
        isTwoColor = false,
        primaryHex = "#2563EB",
        secondaryHex = "#4F5D75",
        tertiaryHex = "#D97706",
        neutralHex = "#DBEAFE",
        primaryName = "Cobalt Blue",
        secondaryName = "Steel Slate",
        tertiaryName = "Amber Gold",
        neutralName = "Ice Tint"
    )
)

/**
 * Finds predefined palette by its ID.
 */
fun getPredefinedPaletteById(id: String?): AppPalette? {
    if (id == null) return null
    return PredefinedThemePalettes.firstOrNull { it.id.equals(id, ignoreCase = true) }
}

/**
 * Builds an AppPalette from either a selected palette ID or a fallback solid color hex.
 */
fun resolveAppPalette(paletteId: String?, solidAccentHex: String): AppPalette {
    val customArgb = DisplayPreferences.customAccentArgb
    val ignoreCustom = MaterialLookPreference.enabled && getPredefinedPaletteById(paletteId) == null
    val customHex = if (customArgb != 0 && !ignoreCustom) {
        String.format("#%06X", 0xFFFFFF and customArgb)
    } else {
        null
    }

    val predefined = getPredefinedPaletteById(paletteId)
    if (predefined != null) {
        return if (customHex != null) predefined.copy(primaryHex = customHex) else predefined
    }

    val effectivePrimaryHex = customHex ?: solidAccentHex
    // Construct a harmonious fallback palette from the solid color
    return AppPalette(
        id = "solid_${effectivePrimaryHex.lowercase()}",
        name = "Solid Color",
        isTwoColor = false,
        primaryHex = effectivePrimaryHex,
        secondaryHex = solidAccentHex,
        tertiaryHex = solidAccentHex,
        neutralHex = "#E2E8F0",
        primaryName = "Accent",
        secondaryName = "Secondary",
        tertiaryName = "Tertiary",
        neutralName = "Neutral"
    )
}

val LocalAppPalette = compositionLocalOf {
    PredefinedThemePalettes[0]
}

/** Contrast-safe accent for SECONDARY-role UI (selection indicators, chips, supporting highlights). */
@Composable
fun paletteSecondaryAccent(): Color {
    val palette = LocalAppPalette.current
    val cs = MaterialTheme.colorScheme
    return if (palette.isTwoColor) cs.tertiary else cs.secondary
}

/** Contrast-safe accent for TERTIARY-role UI (badges, notification accents, small highlights). */
@Composable
fun paletteTertiaryAccent(): Color = MaterialTheme.colorScheme.tertiary


