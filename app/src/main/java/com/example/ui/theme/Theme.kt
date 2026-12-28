package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.ui.AppThemeMode

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.animation.IosMotion
import com.example.ui.haptics.playSystemScaledHaptic

private val NoOpHapticFeedback = object : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

val LocalAppCardCornerDp = compositionLocalOf<Dp> { 24.dp }
val LocalUiDensityScale = compositionLocalOf { 1f }
val LocalAppLookColors = compositionLocalOf<LookColors?> { null }
val LocalFontVisibilityLevel = staticCompositionLocalOf { FontVisibilityLevel.NORMAL }

/**
 * Boosts a [FontWeight] according to the app-wide [FontVisibilityLevel] (`Normal | Crisp | Max`).
 */
fun boostTextWeight(
    base: FontWeight?,
    level: FontVisibilityLevel
): FontWeight {
    val safeBase = base ?: FontWeight.Normal
    return when (level) {
        FontVisibilityLevel.NORMAL -> safeBase
        FontVisibilityLevel.CRISP -> when {
            safeBase.weight <= FontWeight.Normal.weight -> FontWeight.Medium
            safeBase.weight <= FontWeight.Medium.weight -> FontWeight.SemiBold
            safeBase.weight <= FontWeight.SemiBold.weight -> FontWeight.Bold
            else -> FontWeight.ExtraBold
        }
        FontVisibilityLevel.HIGH_CONTRAST -> when {
            safeBase.weight <= FontWeight.Normal.weight -> FontWeight.SemiBold
            safeBase.weight <= FontWeight.Medium.weight -> FontWeight.Bold
            safeBase.weight <= FontWeight.SemiBold.weight -> FontWeight.ExtraBold
            safeBase.weight <= FontWeight.Bold.weight -> FontWeight.ExtraBold
            else -> FontWeight.Black
        }
    }
}

/**
 * Lifts muted text alpha values under `CRISP` / `HIGH_CONTRAST` (`Max`) so secondary labels
 * remain unmistakable over wallpapers and frosted glass.
 */
fun boostMutedAlpha(
    baseAlpha: Float,
    level: FontVisibilityLevel
): Float = when (level) {
    FontVisibilityLevel.NORMAL -> baseAlpha
    FontVisibilityLevel.CRISP -> (baseAlpha + 0.16f).coerceIn(baseAlpha, 0.90f)
    FontVisibilityLevel.HIGH_CONTRAST -> if (baseAlpha in 0.45f..0.88f) {
        baseAlpha.coerceAtLeast(0.90f).coerceAtMost(1f)
    } else {
        (baseAlpha + 0.24f).coerceIn(baseAlpha, 1f)
    }
}

/**
 * Returns a subtle crisp legibility shadow for headings/text over glass in `CRISP`/`HIGH_CONTRAST`.
 */
fun legibilityTextShadow(
    level: FontVisibilityLevel,
    isDarkOrAmoled: Boolean
): Shadow? = when (level) {
    FontVisibilityLevel.NORMAL -> null
    FontVisibilityLevel.CRISP -> Shadow(
        color = if (isDarkOrAmoled) Color.Black.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.55f),
        offset = Offset(0f, 1f),
        blurRadius = 2f
    )
    FontVisibilityLevel.HIGH_CONTRAST -> Shadow(
        color = if (isDarkOrAmoled) Color.Black.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.70f),
        offset = Offset(0f, 1.2f),
        blurRadius = 3f
    )
}

@Composable
fun cardShadowElevationDp(softDefault: Dp, strongFallback: Dp = softDefault * 1.6f): Dp {
    return when (DisplayPreferences.cardShadowLevel) {
        CardShadowLevel.FLAT -> 0.dp
        CardShadowLevel.SOFT -> softDefault
        CardShadowLevel.STRONG -> if (softDefault > 0.dp) softDefault * 1.6f else strongFallback
    }
}

@Composable
fun appCardShape(): CornerBasedShape {
    val radius = LocalAppCardCornerDp.current
    return if (LiquidGlassPreference.enabled && !MaterialLookPreference.enabled) {
        ContinuousRoundedShape(radius, smoothing = 0.60f)
    } else {
        RoundedCornerShape(radius)
    }
}

@Composable
fun appMediumShape(): CornerBasedShape {
    val radius = (LocalAppCardCornerDp.current * 0.72f).coerceIn(6.dp, 24.dp)
    return if (LiquidGlassPreference.enabled && !MaterialLookPreference.enabled) {
        ContinuousRoundedShape(radius, smoothing = 0.60f)
    } else {
        RoundedCornerShape(radius)
    }
}

@Composable
fun appInputShape(): RoundedCornerShape = RoundedCornerShape((LocalAppCardCornerDp.current * 0.62f).coerceIn(6.dp, 20.dp))

@Composable
fun appSmallShape(): RoundedCornerShape = RoundedCornerShape((LocalAppCardCornerDp.current * 0.45f).coerceIn(4.dp, 14.dp))

@Composable
fun appDialogShape(): CornerBasedShape {
    val radius = (LocalAppCardCornerDp.current * 1.05f).coerceIn(10.dp, 34.dp)
    return if (LiquidGlassPreference.enabled && !MaterialLookPreference.enabled) {
        ContinuousRoundedShape(radius, smoothing = 0.60f)
    } else {
        RoundedCornerShape(radius)
    }
}

private val StandardMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

internal fun getContrastingOnColor(color: Color): Color {
    return if (color.luminance() > 0.55f) Color.Black else Color.White
}

fun Color.toHexRgb(): String {
    val r = (red * 255f).toInt().coerceIn(0, 255)
    val g = (green * 255f).toInt().coerceIn(0, 255)
    val b = (blue * 255f).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}

@Composable
fun MyApplicationTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    pureBlackEnabled: Boolean = false,
    accentColor: Color = AgriRedPrimary,
    palette: AppPalette? = null,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.AMOLED -> true
    }
    val isAmoled = (themeMode == AppThemeMode.AMOLED) || (isDark && pureBlackEnabled)

    // Derive effective palette: if explicit palette is provided use it, otherwise wrap accentColor
    val accentHex = accentColor.toHexRgb()
    val effectivePalette = palette ?: AppPalette(
        id = "solid_active",
        name = "Solid Accent",
        isTwoColor = false,
        primaryHex = accentHex,
        secondaryHex = accentHex,
        tertiaryHex = accentHex,
        neutralHex = "#E2E8F0",
        primaryName = "Primary",
        secondaryName = "Secondary",
        tertiaryName = "Tertiary",
        neutralName = "Neutral"
    )

    val effectivePrimary = effectivePalette.getPrimary(isDark, isAmoled)
    val effectiveSecondary = effectivePalette.getSecondary(isDark, isAmoled)
    val effectiveTertiary = effectivePalette.getTertiary(isDark, isAmoled)

    val isMaterialLook = MaterialLookPreference.enabled
    val hasManualPalette = palette?.isPredefinedPalette == true
    val useDynamicColor = (dynamicColor || isMaterialLook) && !hasManualPalette

    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            val base = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (isAmoled) {
                base.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF0A0A0C),
                    surfaceContainer = Color(0xFF111114),
                    surfaceContainerHigh = Color(0xFF18181C),
                    surfaceContainerHighest = Color(0xFF222228)
                )
            } else {
                base
            }
        }
        isAmoled -> {
            val amoledBg = Color.Black
            darkColorScheme(
                primary = effectivePrimary,
                onPrimary = getContrastingOnColor(effectivePrimary),
                primaryContainer = effectivePrimary.copy(alpha = 0.25f),
                onPrimaryContainer = Color.White,
                secondary = effectiveSecondary,
                onSecondary = getContrastingOnColor(effectiveSecondary),
                secondaryContainer = effectiveSecondary.copy(alpha = 0.18f),
                onSecondaryContainer = Color.White,
                tertiary = effectiveTertiary,
                onTertiary = getContrastingOnColor(effectiveTertiary),
                tertiaryContainer = effectiveTertiary.copy(alpha = 0.20f),
                onTertiaryContainer = Color.White,
                background = amoledBg,
                surface = amoledBg,
                surfaceVariant = if (effectivePalette.isTwoColor) Color(0xFF161619) else lerp(Color(0xFF141418), effectiveSecondary, 0.10f),
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF0A0A0C),
                surfaceContainer = Color(0xFF111114),
                surfaceContainerHigh = Color(0xFF18181C),
                surfaceContainerHighest = Color(0xFF222228),
                onBackground = effectivePalette.getNeutralTextColor(isDark = true),
                onSurface = effectivePalette.getNeutralTextColor(isDark = true),
                onSurfaceVariant = effectivePalette.getNeutralMutedTextColor(isDark = true),
                outline = effectivePalette.getNeutralBorderColor(isDark = true),
                outlineVariant = effectivePalette.getNeutralBorderColor(isDark = true).copy(alpha = 0.35f)
            )
        }
        isDark -> {
            val darkBg = getAppDimBackgroundColor(effectivePrimary, isDark = true, isAmoled = false)
            val isNeutralTwo = effectivePalette.isTwoColor
            val darkSurface = if (isNeutralTwo) Color(0xFF141416) else lerp(Color(0xFF151519), effectivePrimary, 0.035f)
            val darkSurfaceVariant = if (isNeutralTwo) Color(0xFF27272A) else lerp(Color(0xFF222227), effectiveSecondary, 0.09f)
            val darkContainerLowest = if (isNeutralTwo) Color(0xFF0C0C0E) else lerp(Color(0xFF0D0D10), effectivePrimary, 0.02f)
            val darkContainerLow = if (isNeutralTwo) Color(0xFF141416) else lerp(Color(0xFF151519), effectivePrimary, 0.035f)
            val darkContainer = if (isNeutralTwo) Color(0xFF1C1C1F) else lerp(Color(0xFF1C1C22), effectivePrimary, 0.05f)
            val darkContainerHigh = if (isNeutralTwo) Color(0xFF26262A) else lerp(Color(0xFF25252C), effectivePrimary, 0.065f)
            val darkContainerHighest = if (isNeutralTwo) Color(0xFF323237) else lerp(Color(0xFF303039), effectivePrimary, 0.08f)
            darkColorScheme(
                primary = effectivePrimary,
                onPrimary = getContrastingOnColor(effectivePrimary),
                primaryContainer = effectivePrimary.copy(alpha = 0.25f),
                onPrimaryContainer = Color.White,
                secondary = effectiveSecondary,
                onSecondary = getContrastingOnColor(effectiveSecondary),
                secondaryContainer = effectiveSecondary.copy(alpha = 0.18f),
                onSecondaryContainer = Color.White,
                tertiary = effectiveTertiary,
                onTertiary = getContrastingOnColor(effectiveTertiary),
                tertiaryContainer = effectiveTertiary.copy(alpha = 0.20f),
                onTertiaryContainer = Color.White,
                background = darkBg,
                surface = darkSurface,
                surfaceVariant = darkSurfaceVariant,
                surfaceContainerLowest = darkContainerLowest,
                surfaceContainerLow = darkContainerLow,
                surfaceContainer = darkContainer,
                surfaceContainerHigh = darkContainerHigh,
                surfaceContainerHighest = darkContainerHighest,
                onBackground = effectivePalette.getNeutralTextColor(isDark = true),
                onSurface = effectivePalette.getNeutralTextColor(isDark = true),
                onSurfaceVariant = effectivePalette.getNeutralMutedTextColor(isDark = true),
                outline = effectivePalette.getNeutralBorderColor(isDark = true),
                outlineVariant = effectivePalette.getNeutralBorderColor(isDark = true).copy(alpha = 0.35f)
            )
        }
        else -> {
            val lightBg = getAppDimBackgroundColor(effectivePrimary, isDark = false, isAmoled = false)
            val isNeutralTwo = effectivePalette.isTwoColor
            val lightSurfaceVariant = if (isNeutralTwo) Color(0xFFF4F4F5) else lerp(Color(0xFFF4F5F7), effectiveSecondary, 0.08f)
            val lightContainerLowest = Color.White
            val lightContainerLow = if (isNeutralTwo) Color(0xFFFAFAFA) else lerp(Color(0xFFFAFAFC), effectivePrimary, 0.02f)
            val lightContainer = if (isNeutralTwo) Color(0xFFF4F4F5) else lerp(Color(0xFFF3F4F6), effectivePrimary, 0.035f)
            val lightContainerHigh = if (isNeutralTwo) Color(0xFFE4E4E7) else lerp(Color(0xFFEAECEF), effectivePrimary, 0.048f)
            val lightContainerHighest = if (isNeutralTwo) Color(0xFFD4D4D8) else lerp(Color(0xFFDFE3E8), effectivePrimary, 0.06f)
            lightColorScheme(
                primary = effectivePrimary,
                onPrimary = getContrastingOnColor(effectivePrimary),
                primaryContainer = effectivePrimary.copy(alpha = 0.12f),
                onPrimaryContainer = effectivePrimary,
                secondary = effectiveSecondary,
                onSecondary = getContrastingOnColor(effectiveSecondary),
                secondaryContainer = effectiveSecondary.copy(alpha = 0.14f),
                onSecondaryContainer = Color(0xFF1E293B),
                tertiary = effectiveTertiary,
                onTertiary = getContrastingOnColor(effectiveTertiary),
                tertiaryContainer = effectiveTertiary.copy(alpha = 0.15f),
                onTertiaryContainer = Color(0xFF1E293B),
                background = lightBg,
                surface = Color.White,
                surfaceVariant = lightSurfaceVariant,
                surfaceContainerLowest = lightContainerLowest,
                surfaceContainerLow = lightContainerLow,
                surfaceContainer = lightContainer,
                surfaceContainerHigh = lightContainerHigh,
                surfaceContainerHighest = lightContainerHighest,
                onBackground = effectivePalette.getNeutralTextColor(isDark = false),
                onSurface = effectivePalette.getNeutralTextColor(isDark = false),
                onSurfaceVariant = effectivePalette.getNeutralMutedTextColor(isDark = false),
                outline = effectivePalette.getNeutralBorderColor(isDark = false),
                outlineVariant = effectivePalette.getNeutralBorderColor(isDark = false).copy(alpha = 0.35f)
            )
        }
    }

    val isLiquidGlass = LiquidGlassPreference.enabled
    val activeLook = ThemePresets.fromId(DisplayPreferences.activeLookId)
    val useDynamicForLook = isMaterialLook && !isLiquidGlass && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val activeLookColors = if (activeLook != null && !useDynamicForLook) {
        if (isDark) activeLook.dark else activeLook.light
    } else {
        null
    }

    val effectiveColorScheme = if (activeLookColors != null) {
        val lookAccent = Color(activeLookColors.accentArgb)
        val lookBg = Color(activeLookColors.backgroundArgb)
        val lookSurface = Color(activeLookColors.surfaceArgb)
        val lookOnSurface = Color(activeLookColors.onSurfaceArgb)
        val lookSecondaryText = Color(activeLookColors.secondaryTextArgb)
        val lookOutline = Color(activeLookColors.outlineArgb)
        val containerShiftTarget = if (isDark) Color.White else Color.Black
        val lookContainerLowest = if (isDark) lerp(lookBg, Color.Black, 0.25f) else lookSurface
        val lookContainerLow = lookSurface
        val lookContainerHigh = lerp(lookSurface, containerShiftTarget, if (isDark) 0.06f else 0.04f)
        val lookContainerHighest = lerp(lookSurface, containerShiftTarget, if (isDark) 0.11f else 0.08f)
        colorScheme.copy(
            primary = lookAccent,
            onPrimary = getContrastingOnColor(lookAccent),
            primaryContainer = lookAccent.copy(alpha = if (isDark) 0.24f else 0.14f),
            onPrimaryContainer = if (isDark) Color.White else lookAccent,
            background = lookBg,
            onBackground = lookOnSurface,
            surface = lookSurface,
            onSurface = lookOnSurface,
            surfaceVariant = lookContainerHigh,
            onSurfaceVariant = lookSecondaryText,
            surfaceContainerLowest = lookContainerLowest,
            surfaceContainerLow = lookContainerLow,
            surfaceContainer = lookSurface,
            surfaceContainerHigh = lookContainerHigh,
            surfaceContainerHighest = lookContainerHighest,
            outline = lookOutline,
            outlineVariant = lookOutline.copy(alpha = 0.45f)
        )
    } else {
        colorScheme
    }

    val localPalette = when {
        activeLook != null && activeLookColors != null -> {
            val lookAccentHex = Color(activeLookColors.accentArgb).toHexRgb()
            AppPalette(
                id = "look_${activeLook.id}",
                name = activeLook.name,
                isTwoColor = false,
                primaryHex = lookAccentHex,
                secondaryHex = lookAccentHex,
                tertiaryHex = lookAccentHex,
                neutralHex = Color(activeLookColors.outlineArgb).toHexRgb(),
                primaryName = "Primary",
                secondaryName = "Secondary",
                tertiaryName = "Tertiary",
                neutralName = "Neutral"
            )
        }
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            AppPalette(
                id = "material_you_dynamic",
                name = "Material You",
                isTwoColor = false,
                primaryHex = colorScheme.primary.toHexRgb(),
                secondaryHex = colorScheme.secondary.toHexRgb(),
                tertiaryHex = colorScheme.tertiary.toHexRgb(),
                neutralHex = colorScheme.outlineVariant.toHexRgb(),
                primaryName = "Wallpaper Primary",
                secondaryName = "Wallpaper Secondary",
                tertiaryName = "Wallpaper Tertiary",
                neutralName = "Wallpaper Neutral"
            )
        }
        else -> {
            effectivePalette
        }
    }

    val liquidGlassConfig = LiquidGlassSettings.resolveConfig(isDark = isDark)
    val visibilityLevel = DisplayPreferences.fontVisibilityLevel
    val fontOption = DisplayPreferences.selectedFontFamily
    val fontScaleMultiplier = DisplayPreferences.fontScaleMultiplier.coerceIn(
        DisplayPreferences.MIN_FONT_SCALE,
        DisplayPreferences.MAX_FONT_SCALE
    )
    val hapticsEnabled = DisplayPreferences.hapticsEnabled
    val context = LocalContext.current
    val cornerPreset = DisplayPreferences.cornerRoundnessPreset
    val customCorner = DisplayPreferences.customCornerDp
    val useStandardShapes = DisplayPreferences.standardMaterialShapes
    val targetCardCornerDp = if (useStandardShapes) {
        12.dp
    } else {
        (customCorner ?: cornerPreset.cardDp).coerceIn(
            DisplayPreferences.MIN_CORNER_DP,
            DisplayPreferences.MAX_CORNER_DP
        ).dp
    }
    val animateCorners = DisplayPreferences.animationsEnabled && !IosMotion.isReducedMotion(context)
    val animatedCardCornerDp by animateDpAsState(
        targetValue = targetCardCornerDp,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 460f),
        label = "AppCardCornerDp"
    )
    val cardCornerDp = if (animateCorners) animatedCardCornerDp else targetCardCornerDp
    val mediumCornerDp = if (useStandardShapes) {
        10.dp
    } else {
        (cardCornerDp * 0.72f).coerceIn(6.dp, 24.dp)
    }
    val smallCornerDp = if (useStandardShapes) {
        8.dp
    } else {
        (cardCornerDp * 0.45f).coerceIn(4.dp, 14.dp)
    }
    val dynamicShapes = when {
        isMaterialLook -> Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(28.dp)
        )
        useStandardShapes -> StandardMaterialShapes
        LiquidGlassPreference.enabled -> Shapes(
            extraSmall = ContinuousRoundedShape((smallCornerDp * 0.6f).coerceAtLeast(4.dp), smoothing = 0.60f),
            small = ContinuousRoundedShape(smallCornerDp, smoothing = 0.60f),
            medium = ContinuousRoundedShape(mediumCornerDp, smoothing = 0.60f),
            large = ContinuousRoundedShape(cardCornerDp, smoothing = 0.60f),
            extraLarge = ContinuousRoundedShape((cardCornerDp * 1.05f).coerceIn(10.dp, 34.dp), smoothing = 0.60f)
        )
        else -> Shapes(
            extraSmall = RoundedCornerShape((smallCornerDp * 0.6f).coerceAtLeast(4.dp)),
            small = RoundedCornerShape(smallCornerDp),
            medium = RoundedCornerShape(mediumCornerDp),
            large = RoundedCornerShape(cardCornerDp),
            extraLarge = RoundedCornerShape((cardCornerDp * 1.05f).coerceIn(10.dp, 34.dp))
        )
    }

    val expressiveColorScheme = when {
        !isMaterialLook -> effectiveColorScheme
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isAmoled) {
                val seed = effectiveColorScheme.primary
                effectiveColorScheme.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = lerp(Color(0xFF0B0B0E), seed, 0.045f),
                    surfaceContainer = lerp(Color(0xFF121216), seed, 0.07f),
                    surfaceContainerHigh = lerp(Color(0xFF1A1A20), seed, 0.095f),
                    surfaceContainerHighest = lerp(Color(0xFF24242C), seed, 0.12f),
                    outlineVariant = lerp(Color(0xFF333642), seed, 0.14f).copy(alpha = 0.55f)
                )
            } else {
                effectiveColorScheme
            }
        }
        else -> effectiveColorScheme.toMaterial3ExpressiveScheme(
            primarySeed = effectiveColorScheme.primary,
            secondarySeed = effectiveColorScheme.secondary,
            tertiarySeed = effectiveColorScheme.tertiary,
            isDark = isDark,
            isAmoled = isAmoled
        )
    }

    val boostedColorScheme = when (visibilityLevel) {
        FontVisibilityLevel.HIGH_CONTRAST -> if (isDark || isAmoled) {
            expressiveColorScheme.copy(
                onBackground = Color.White,
                onSurface = Color.White,
                onSurfaceVariant = Color(0xFFF1F5F9)
            )
        } else {
            expressiveColorScheme.copy(
                onBackground = Color.Black,
                onSurface = Color.Black,
                onSurfaceVariant = Color(0xFF0F172A)
            )
        }
        FontVisibilityLevel.CRISP -> expressiveColorScheme.copy(
            onSurfaceVariant = lerp(
                expressiveColorScheme.onSurfaceVariant,
                if (isDark || isAmoled) Color.White else Color.Black,
                0.50f
            )
        )
        FontVisibilityLevel.NORMAL -> expressiveColorScheme
    }

    val customTextArgb = DisplayPreferences.customTextColorArgb
    val finalColorScheme = if (customTextArgb != 0) {
        val customPrimaryText = Color(customTextArgb)
        boostedColorScheme.copy(
            onBackground = customPrimaryText,
            onSurface = customPrimaryText,
            onSurfaceVariant = customPrimaryText.copy(alpha = 0.72f)
        )
    } else {
        boostedColorScheme
    }

    val expressiveExtendedColors = remember(
        finalColorScheme.primary,
        finalColorScheme.tertiary,
        isDark,
        isAmoled
    ) {
        buildExpressiveExtendedColors(
            primary = finalColorScheme.primary,
            tertiary = finalColorScheme.tertiary,
            isDark = isDark,
            isAmoled = isAmoled
        )
    }

    val appTypography = buildAppTypography(
        fontOption = fontOption,
        visibility = visibilityLevel,
        isDarkOrAmoled = isDark || isAmoled
    )
    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale * fontScaleMultiplier
    )
    val currentHaptics = LocalHapticFeedback.current
    val strengthAwareHaptics = remember(context, currentHaptics) {
        object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                if (!DisplayPreferences.hapticsEnabled) return
                playSystemScaledHaptic(
                    context = context,
                    isLongPress = hapticFeedbackType == HapticFeedbackType.LongPress
                )
            }
        }
    }

    CompositionLocalProvider(
        LocalAppPalette provides localPalette,
        LocalAppLookColors provides activeLookColors,
        LocalExpressiveExtendedColors provides expressiveExtendedColors,
        LocalLiquidGlassConfig provides liquidGlassConfig,
        LocalFontVisibilityLevel provides visibilityLevel,
        LocalAppCardCornerDp provides cardCornerDp,
        LocalUiDensityScale provides DisplayPreferences.densityLevel.scale,
        LocalDensity provides scaledDensity,
        LocalHapticFeedback provides (if (hapticsEnabled) strengthAwareHaptics else NoOpHapticFeedback)
    ) {
        MaterialTheme(
            colorScheme = finalColorScheme,
            shapes = dynamicShapes,
            typography = appTypography,
            content = content
        )
    }
}

/**
 * Ensures top status bar and navigation bar icons stay clearly legible over dark themes
 * or active custom wallpapers (which may be dark/dimmed behind the transparent status bar).
 */
@Composable
fun EnsureLegibleStatusBarIcons(
    isDark: Boolean,
    isAmoled: Boolean = false,
    forceSolidLightCanvas: Boolean = false
) {
    val view = LocalView.current
    val context = LocalContext.current
    val darkTheme = isDark || isAmoled
    val hasCustomWallpaper = !forceSolidLightCanvas && CustomBackgroundPreference.enabled && if (darkTheme) {
        CustomBackgroundPreference.hasDark(context)
    } else {
        CustomBackgroundPreference.hasLight(context)
    }
    val useLightIcons = !forceSolidLightCanvas && (darkTheme || hasCustomWallpaper)

    DisposableEffect(view, useLightIcons) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevLightStatus = controller?.isAppearanceLightStatusBars
        val prevLightNav = controller?.isAppearanceLightNavigationBars
        if (controller != null) {
            controller.isAppearanceLightStatusBars = !useLightIcons
            controller.isAppearanceLightNavigationBars = !useLightIcons
        }
        onDispose {
            if (controller != null) {
                if (prevLightStatus != null) controller.isAppearanceLightStatusBars = prevLightStatus
                if (prevLightNav != null) controller.isAppearanceLightNavigationBars = prevLightNav
            }
        }
    }
}
