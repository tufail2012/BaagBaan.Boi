package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp

private fun TextStyle.applyFontAndVisibility(
    family: FontFamily,
    fontOption: AppFontFamilyOption,
    visibility: FontVisibilityLevel,
    isDarkOrAmoled: Boolean,
    isDisplayOrTitle: Boolean = false
): TextStyle {
    val adjustedSpacing = when {
        fontOption == AppFontFamilyOption.PLAYFAIR_EDITORIAL && isDisplayOrTitle -> (-0.2).sp
        fontOption == AppFontFamilyOption.ORGANIC_FRAUNCES && isDisplayOrTitle -> (-0.15).sp
        else -> letterSpacing
    }
    val featureSettings = when (fontOption) {
        AppFontFamilyOption.GEOMETRIC_GROTESK -> "tnum"
        else -> fontFeatureSettings
    }
    val contrastShadow = if (visibility == FontVisibilityLevel.HIGH_CONTRAST) {
        legibilityTextShadow(visibility, isDarkOrAmoled)
    } else {
        shadow
    }
    return copy(
        fontFamily = family,
        fontWeight = boostTextWeight(fontWeight, visibility),
        letterSpacing = adjustedSpacing,
        fontFeatureSettings = featureSettings,
        shadow = contrastShadow
    )
}

/**
 * Builds the full Material 3 Typography scale applying [fontOption]'s FontFamily,
 * tailored optical styling, and [visibility]'s weight/shadow boost across all 15 typography slots.
 */
fun buildAppTypography(
    fontOption: AppFontFamilyOption = AppFontFamilyOption.MODERN,
    visibility: FontVisibilityLevel = FontVisibilityLevel.NORMAL,
    isDarkOrAmoled: Boolean = false
): Typography {
    val base = Typography()
    val family = fontOption.toFontFamily()
    val isDotMatrix = fontOption == AppFontFamilyOption.DOT_MATRIX
    val bodyFamily = if (isDotMatrix) FontFamily.SansSerif else family
    return Typography(
        displayLarge = base.displayLarge.applyFontAndVisibility(family, fontOption, visibility, isDarkOrAmoled, isDisplayOrTitle = true),
        displayMedium = base.displayMedium.applyFontAndVisibility(family, fontOption, visibility, isDarkOrAmoled, isDisplayOrTitle = true),
        displaySmall = base.displaySmall.applyFontAndVisibility(family, fontOption, visibility, isDarkOrAmoled, isDisplayOrTitle = true),
        headlineLarge = base.headlineLarge.applyFontAndVisibility(family, fontOption, visibility, isDarkOrAmoled, isDisplayOrTitle = true),
        headlineMedium = base.headlineMedium.applyFontAndVisibility(family, fontOption, visibility, isDarkOrAmoled, isDisplayOrTitle = true),
        headlineSmall = base.headlineSmall.applyFontAndVisibility(family, fontOption, visibility, isDarkOrAmoled, isDisplayOrTitle = true),
        titleLarge = base.titleLarge.applyFontAndVisibility(family, fontOption, visibility, isDarkOrAmoled, isDisplayOrTitle = true),
        titleMedium = base.titleMedium.applyFontAndVisibility(family, fontOption, visibility, isDarkOrAmoled, isDisplayOrTitle = true),
        titleSmall = base.titleSmall.applyFontAndVisibility(family, fontOption, visibility, isDarkOrAmoled, isDisplayOrTitle = true),
        bodyLarge = base.bodyLarge.copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp
        ).applyFontAndVisibility(bodyFamily, fontOption, visibility, isDarkOrAmoled),
        bodyMedium = base.bodyMedium.applyFontAndVisibility(bodyFamily, fontOption, visibility, isDarkOrAmoled),
        bodySmall = base.bodySmall.applyFontAndVisibility(bodyFamily, fontOption, visibility, isDarkOrAmoled),
        labelLarge = base.labelLarge.applyFontAndVisibility(family, fontOption, visibility, isDarkOrAmoled),
        labelMedium = base.labelMedium.applyFontAndVisibility(family, fontOption, visibility, isDarkOrAmoled),
        labelSmall = base.labelSmall.applyFontAndVisibility(family, fontOption, visibility, isDarkOrAmoled)
    )
}

// Default Material typography fallback
val Typography = buildAppTypography()
