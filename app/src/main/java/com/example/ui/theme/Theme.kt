package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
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
import com.example.ui.components.ScalePressIndication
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
fun appCardShape(): RoundedCornerShape = RoundedCornerShape(LocalAppCardCornerDp.current)

@Composable
fun appMediumShape(): RoundedCornerShape = RoundedCornerShape((LocalAppCardCornerDp.current * 0.72f).coerceIn(6.dp, 24.dp))

@Composable
fun appInputShape(): RoundedCornerShape = RoundedCornerShape((LocalAppCardCornerDp.current * 0.62f).coerceIn(6.dp, 20.dp))

@Composable
fun appSmallShape(): RoundedCornerShape = RoundedCornerShape((LocalAppCardCornerDp.current * 0.45f).coerceIn(4.dp, 14.dp))

@Composable
fun appDialogShape(): RoundedCornerShape = RoundedCornerShape((LocalAppCardCornerDp.current * 1.05f).coerceIn(10.dp, 34.dp))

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

@OptIn(ExperimentalMaterial3Api::class)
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
            val isNeutralTwo = effectivePalette.isTwoColor
            val amoledLow = if (isNeutralTwo) Color(0xFF0D0D0F) else lerp(Color(0xFF0C0D10), effectivePrimary, 0.04f)
            val amoledContainer = if (isNeutralTwo) Color(0xFF141417) else lerp(Color(0xFF14151A), effectiveSecondary, 0.055f)
            val amoledHigh = if (isNeutralTwo) Color(0xFF1C1C21) else lerp(Color(0xFF1C1E24), effectiveSecondary, 0.07f)
            val amoledHighest = if (isNeutralTwo) Color(0xFF25252B) else lerp(Color(0xFF252730), effectiveSecondary, 0.085f)
            val amoledPrimaryContainer = lerp(Color(0xFF181B22), effectivePrimary, 0.30f)
            val amoledSecondaryContainer = lerp(Color(0xFF181B22), effectiveSecondary, 0.26f)
            val amoledTertiaryContainer = lerp(Color(0xFF181B22), effectiveTertiary, 0.26f)
            darkColorScheme(
                primary = effectivePrimary,
                onPrimary = getContrastingOnColor(effectivePrimary),
                primaryContainer = amoledPrimaryContainer,
                onPrimaryContainer = lerp(effectivePrimary, Color.White, 0.72f),
                secondary = effectiveSecondary,
                onSecondary = getContrastingOnColor(effectiveSecondary),
                secondaryContainer = amoledSecondaryContainer,
                onSecondaryContainer = lerp(effectiveSecondary, Color.White, 0.75f),
                tertiary = effectiveTertiary,
                onTertiary = getContrastingOnColor(effectiveTertiary),
                tertiaryContainer = amoledTertiaryContainer,
                onTertiaryContainer = lerp(effectiveTertiary, Color.White, 0.75f),
                background = amoledBg,
                surface = amoledBg,
                surfaceVariant = amoledHigh,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = amoledLow,
                surfaceContainer = amoledContainer,
                surfaceContainerHigh = amoledHigh,
                surfaceContainerHighest = amoledHighest,
                onBackground = effectivePalette.getNeutralTextColor(isDark = true),
                onSurface = effectivePalette.getNeutralTextColor(isDark = true),
                onSurfaceVariant = effectivePalette.getNeutralMutedTextColor(isDark = true),
                outline = effectivePalette.getNeutralBorderColor(isDark = true),
                outlineVariant = effectivePalette.getNeutralBorderColor(isDark = true).copy(alpha = 0.35f)
            )
        }
        isDark -> {
            val isNeutralTwo = effectivePalette.isTwoColor
            val darkBg = getAppDimBackgroundColor(
                accentColor = effectivePrimary,
                isDark = true,
                isAmoled = false,
                isNeutral = isNeutralTwo
            )
            val darkSurface = if (isNeutralTwo) Color(0xFF18181B) else lerp(Color(0xFF191B20), effectivePrimary, 0.055f)
            val darkContainerLowest = if (isNeutralTwo) Color(0xFF0C0D10) else lerp(Color(0xFF0C0E12), effectivePrimary, 0.03f)
            val darkContainerLow = darkSurface
            val darkContainer = if (isNeutralTwo) Color(0xFF1F2024) else lerp(Color(0xFF20232A), effectiveSecondary, 0.065f)
            val darkContainerHigh = if (isNeutralTwo) Color(0xFF27282E) else lerp(Color(0xFF282B34), effectiveSecondary, 0.08f)
            val darkContainerHighest = if (isNeutralTwo) Color(0xFF31323A) else lerp(Color(0xFF323642), effectiveSecondary, 0.095f)
            val darkPrimaryContainer = lerp(Color(0xFF181B22), effectivePrimary, 0.30f)
            val darkSecondaryContainer = lerp(Color(0xFF181B22), effectiveSecondary, 0.26f)
            val darkTertiaryContainer = lerp(Color(0xFF181B22), effectiveTertiary, 0.26f)
            darkColorScheme(
                primary = effectivePrimary,
                onPrimary = getContrastingOnColor(effectivePrimary),
                primaryContainer = darkPrimaryContainer,
                onPrimaryContainer = lerp(effectivePrimary, Color.White, 0.72f),
                secondary = effectiveSecondary,
                onSecondary = getContrastingOnColor(effectiveSecondary),
                secondaryContainer = darkSecondaryContainer,
                onSecondaryContainer = lerp(effectiveSecondary, Color.White, 0.75f),
                tertiary = effectiveTertiary,
                onTertiary = getContrastingOnColor(effectiveTertiary),
                tertiaryContainer = darkTertiaryContainer,
                onTertiaryContainer = lerp(effectiveTertiary, Color.White, 0.75f),
                background = darkBg,
                surface = darkSurface,
                surfaceVariant = darkContainerHigh,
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
            val isNeutralTwo = effectivePalette.isTwoColor
            val lightBg = getAppDimBackgroundColor(
                accentColor = effectivePrimary,
                isDark = false,
                isAmoled = false,
                isNeutral = isNeutralTwo
            )
            val lightSurface = if (isNeutralTwo) Color.White else lerp(Color.White, effectivePrimary, 0.008f)
            val lightContainerLow = if (isNeutralTwo) Color(0xFFF7F8FA) else lerp(Color(0xFFF7F8FA), effectiveSecondary, 0.045f)
            val lightContainer = if (isNeutralTwo) Color(0xFFF1F3F6) else lerp(Color(0xFFF1F3F6), effectiveSecondary, 0.06f)
            val lightContainerHigh = if (isNeutralTwo) Color(0xFFE9ECF1) else lerp(Color(0xFFE9ECF1), effectiveSecondary, 0.08f)
            val lightContainerHighest = if (isNeutralTwo) Color(0xFFE0E4EB) else lerp(Color(0xFFE0E4EB), effectiveSecondary, 0.10f)
            val lightPrimaryContainer = lerp(Color.White, effectivePrimary, 0.14f)
            val lightSecondaryContainer = lerp(Color.White, effectiveSecondary, 0.16f)
            val lightTertiaryContainer = lerp(Color.White, effectiveTertiary, 0.16f)
            lightColorScheme(
                primary = effectivePrimary,
                onPrimary = getContrastingOnColor(effectivePrimary),
                primaryContainer = lightPrimaryContainer,
                onPrimaryContainer = lerp(effectivePrimary, Color(0xFF0F172A), 0.35f),
                secondary = effectiveSecondary,
                onSecondary = getContrastingOnColor(effectiveSecondary),
                secondaryContainer = lightSecondaryContainer,
                onSecondaryContainer = lerp(effectiveSecondary, Color(0xFF0F172A), 0.42f),
                tertiary = effectiveTertiary,
                onTertiary = getContrastingOnColor(effectiveTertiary),
                tertiaryContainer = lightTertiaryContainer,
                onTertiaryContainer = lerp(effectiveTertiary, Color(0xFF0F172A), 0.42f),
                background = lightBg,
                surface = lightSurface,
                surfaceVariant = lightContainer,
                surfaceContainerLowest = lightSurface,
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
        val lookSecondary = lerp(lookAccent, Color(activeLookColors.onSurfaceArgb), if (isDark) 0.22f else 0.18f)
        val lookTertiary = lerp(lookAccent, if (isDark) Color(0xFF38BDF8) else Color(0xFF0F766E), 0.28f)
        val lookBg = if (isAmoled) Color.Black else Color(activeLookColors.backgroundArgb)
        val lookSurface = if (isAmoled) Color.Black else Color(activeLookColors.surfaceArgb)
        val lookOnSurface = Color(activeLookColors.onSurfaceArgb)
        val lookSecondaryText = Color(activeLookColors.secondaryTextArgb)
        val lookOutline = Color(activeLookColors.outlineArgb)
        val lookContainerLowest = if (isAmoled) {
            Color.Black
        } else if (isDark) {
            lerp(lookBg, Color.Black, 0.25f)
        } else {
            lookSurface
        }
        val lookContainerLow = if (isAmoled) lerp(Color(0xFF0C0D10), lookAccent, 0.04f) else lookSurface
        val lookContainer = if (isAmoled) {
            lerp(Color(0xFF14151A), lookSecondary, 0.055f)
        } else if (isDark) {
            lerp(lookSurface, Color.White, 0.04f)
        } else {
            lerp(lookSurface, Color.Black, 0.03f)
        }
        val lookContainerHigh = if (isAmoled) {
            lerp(Color(0xFF1C1E24), lookSecondary, 0.07f)
        } else if (isDark) {
            lerp(lookSurface, Color.White, 0.075f)
        } else {
            lerp(lookSurface, Color.Black, 0.055f)
        }
        val lookContainerHighest = if (isAmoled) {
            lerp(Color(0xFF252730), lookSecondary, 0.085f)
        } else if (isDark) {
            lerp(lookSurface, Color.White, 0.115f)
        } else {
            lerp(lookSurface, Color.Black, 0.085f)
        }
        colorScheme.copy(
            primary = lookAccent,
            onPrimary = getContrastingOnColor(lookAccent),
            primaryContainer = if (isDark || isAmoled) lerp(Color(0xFF181B22), lookAccent, 0.30f) else lerp(Color.White, lookAccent, 0.14f),
            onPrimaryContainer = if (isDark || isAmoled) lerp(lookAccent, Color.White, 0.72f) else lerp(lookAccent, Color(0xFF0F172A), 0.35f),
            secondary = lookSecondary,
            onSecondary = getContrastingOnColor(lookSecondary),
            secondaryContainer = if (isDark || isAmoled) lerp(Color(0xFF181B22), lookSecondary, 0.26f) else lerp(Color.White, lookSecondary, 0.16f),
            onSecondaryContainer = if (isDark || isAmoled) lerp(lookSecondary, Color.White, 0.75f) else lerp(lookSecondary, Color(0xFF0F172A), 0.42f),
            tertiary = lookTertiary,
            onTertiary = getContrastingOnColor(lookTertiary),
            tertiaryContainer = if (isDark || isAmoled) lerp(Color(0xFF181B22), lookTertiary, 0.26f) else lerp(Color.White, lookTertiary, 0.16f),
            onTertiaryContainer = if (isDark || isAmoled) lerp(lookTertiary, Color.White, 0.75f) else lerp(lookTertiary, Color(0xFF0F172A), 0.42f),
            background = lookBg,
            onBackground = lookOnSurface,
            surface = lookSurface,
            onSurface = lookOnSurface,
            surfaceVariant = lookContainerHigh,
            onSurfaceVariant = lookSecondaryText,
            surfaceContainerLowest = lookContainerLowest,
            surfaceContainerLow = lookContainerLow,
            surfaceContainer = lookContainer,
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

    val glassReadableColorScheme = if (
        com.example.ui.theme.isRealGlassActive() &&
        !isDark &&
        !isAmoled &&
        visibilityLevel != FontVisibilityLevel.HIGH_CONTRAST
    ) {
        val baseVariant = if (visibilityLevel == FontVisibilityLevel.CRISP) {
            lerp(Color(0xFF283345), Color.Black, 0.50f)
        } else {
            Color(0xFF283345)
        }
        boostedColorScheme.copy(
            onBackground = Color(0xFF0B1220),
            onSurface = Color(0xFF0B1220),
            onSurfaceVariant = baseVariant
        )
    } else {
        boostedColorScheme
    }

    val customTextArgb = DisplayPreferences.customTextColorArgb
    val finalColorScheme = if (customTextArgb != 0) {
        val customPrimaryText = Color(customTextArgb)
        glassReadableColorScheme.copy(
            onBackground = customPrimaryText,
            onSurface = customPrimaryText,
            onSurfaceVariant = customPrimaryText.copy(alpha = 0.72f)
        )
    } else {
        glassReadableColorScheme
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
            typography = appTypography
        ) {
            CompositionLocalProvider(
                LocalRippleConfiguration provides null,
                LocalIndication provides ScalePressIndication,
                content = content
            )
        }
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
