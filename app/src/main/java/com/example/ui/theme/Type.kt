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
    fontOption: AppFontFamilyOption,
    visibility: FontVisibilityLevel,
    isDisplayOrTitle: Boolean = false
): TextStyle {
    val baseWeight = fontWeight ?: FontWeight.Normal
    val adjustedSpacing = when {
        fontOption == AppFontFamilyOption.PLAYFAIR_EDITORIAL && isDisplayOrTitle -> (-0.2).sp
        fontOption == AppFontFamilyOption.ORGANIC_FRAUNCES && isDisplayOrTitle -> (-0.15).sp
        else -> letterSpacing
    }
    val featureSettings = when (fontOption) {
        AppFontFamilyOption.GEOMETRIC_GROTESK -> "tnum"
        else -> fontFeatureSettings
    }
    return copy(
        fontFamily = family,
        fontWeight = boostWeight(baseWeight, visibility),
        letterSpacing = adjustedSpacing,
        fontFeatureSettings = featureSettings
    )
}

/**
 * Builds the full Material 3 Typography scale applying [fontOption]'s FontFamily,
 * tailored optical styling, and [visibility]'s weight boost across all 15 typography slots.
 */
fun buildAppTypography(
    fontOption: AppFontFamilyOption = AppFontFamilyOption.MODERN,
    visibility: FontVisibilityLevel = FontVisibilityLevel.NORMAL
): Typography {
    val base = Typography()
    val family = fontOption.toFontFamily()
    val isDotMatrix = fontOption == AppFontFamilyOption.DOT_MATRIX
    val bodyFamily = if (isDotMatrix) FontFamily.SansSerif else family
    val secondaryDisplayFamily = if (isDotMatrix) FontFamily.SansSerif else family
    return Typography(
        displayLarge = base.displayLarge.applyFontAndVisibility(family, fontOption, visibility, isDisplayOrTitle = true),
        displayMedium = base.displayMedium.applyFontAndVisibility(family, fontOption, visibility, isDisplayOrTitle = true),
        displaySmall = base.displaySmall.applyFontAndVisibility(secondaryDisplayFamily, fontOption, visibility, isDisplayOrTitle = true),
        headlineLarge = base.headlineLarge.applyFontAndVisibility(secondaryDisplayFamily, fontOption, visibility, isDisplayOrTitle = true),
        headlineMedium = base.headlineMedium.applyFontAndVisibility(secondaryDisplayFamily, fontOption, visibility, isDisplayOrTitle = true),
        headlineSmall = base.headlineSmall.applyFontAndVisibility(family, fontOption, visibility, isDisplayOrTitle = true),
        titleLarge = base.titleLarge.applyFontAndVisibility(family, fontOption, visibility, isDisplayOrTitle = true),
        titleMedium = base.titleMedium.applyFontAndVisibility(family, fontOption, visibility, isDisplayOrTitle = true),
        titleSmall = base.titleSmall.applyFontAndVisibility(secondaryDisplayFamily, fontOption, visibility, isDisplayOrTitle = true),
        bodyLarge = base.bodyLarge.copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp
        ).applyFontAndVisibility(bodyFamily, fontOption, visibility),
        bodyMedium = base.bodyMedium.applyFontAndVisibility(bodyFamily, fontOption, visibility),
        bodySmall = base.bodySmall.applyFontAndVisibility(bodyFamily, fontOption, visibility),
        labelLarge = base.labelLarge.applyFontAndVisibility(family, fontOption, visibility),
        labelMedium = base.labelMedium.applyFontAndVisibility(bodyFamily, fontOption, visibility),
        labelSmall = base.labelSmall.applyFontAndVisibility(bodyFamily, fontOption, visibility)
    )
}

// Default Material typography fallback
val Typography = buildAppTypography()
