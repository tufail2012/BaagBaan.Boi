package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun boostWeight(base: FontWeight, level: FontVisibilityLevel): FontWeight = when (level) {
    FontVisibilityLevel.NORMAL -> base
    FontVisibilityLevel.CRISP -> when {
        base.weight <= FontWeight.Normal.weight -> FontWeight.Medium
        base.weight <= FontWeight.Medium.weight -> FontWeight.SemiBold
        base.weight <= FontWeight.SemiBold.weight -> FontWeight.Bold
        else -> FontWeight.ExtraBold
    }
    FontVisibilityLevel.HIGH_CONTRAST -> when {
        base.weight <= FontWeight.Normal.weight -> FontWeight.SemiBold
        base.weight <= FontWeight.Medium.weight -> FontWeight.Bold
        base.weight <= FontWeight.SemiBold.weight -> FontWeight.ExtraBold
        else -> FontWeight.Black
    }
}

private fun TextStyle.applyFontAndVisibility(
    family: FontFamily,
    visibility: FontVisibilityLevel
): TextStyle {
    val baseWeight = fontWeight ?: FontWeight.Normal
    return copy(
        fontFamily = family,
        fontWeight = boostWeight(baseWeight, visibility)
    )
}

/**
 * Builds the full Material 3 Typography scale applying [fontOption]'s FontFamily
 * and [visibility]'s weight boost across all 15 typography slots.
 */
fun buildAppTypography(
    fontOption: AppFontFamilyOption = AppFontFamilyOption.MODERN,
    visibility: FontVisibilityLevel = FontVisibilityLevel.NORMAL
): Typography {
    val base = Typography()
    val family = fontOption.toFontFamily()
    return Typography(
        displayLarge = base.displayLarge.applyFontAndVisibility(family, visibility),
        displayMedium = base.displayMedium.applyFontAndVisibility(family, visibility),
        displaySmall = base.displaySmall.applyFontAndVisibility(family, visibility),
        headlineLarge = base.headlineLarge.applyFontAndVisibility(family, visibility),
        headlineMedium = base.headlineMedium.applyFontAndVisibility(family, visibility),
        headlineSmall = base.headlineSmall.applyFontAndVisibility(family, visibility),
        titleLarge = base.titleLarge.applyFontAndVisibility(family, visibility),
        titleMedium = base.titleMedium.applyFontAndVisibility(family, visibility),
        titleSmall = base.titleSmall.applyFontAndVisibility(family, visibility),
        bodyLarge = base.bodyLarge.copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp
        ).applyFontAndVisibility(family, visibility),
        bodyMedium = base.bodyMedium.applyFontAndVisibility(family, visibility),
        bodySmall = base.bodySmall.applyFontAndVisibility(family, visibility),
        labelLarge = base.labelLarge.applyFontAndVisibility(family, visibility),
        labelMedium = base.labelMedium.applyFontAndVisibility(family, visibility),
        labelSmall = base.labelSmall.applyFontAndVisibility(family, visibility)
    )
}

// Default Material typography fallback
val Typography = buildAppTypography()
