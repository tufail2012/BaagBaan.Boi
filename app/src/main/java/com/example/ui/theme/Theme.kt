package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.ui.AppThemeMode

private val MaterialExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

private fun getContrastingOnColor(color: Color): Color {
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
    val isAmoled = themeMode == AppThemeMode.AMOLED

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
    val useDynamicColor = dynamicColor || isMaterialLook

    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            val base = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (isAmoled) {
                base.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF0A0A0A),
                    surfaceContainer = Color(0xFF121212),
                    surfaceContainerHigh = Color(0xFF1B1B1B),
                    surfaceContainerHighest = Color(0xFF242424)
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
                surfaceVariant = if (effectivePalette.isTwoColor) Color(0xFF121212) else effectiveSecondary.copy(alpha = 0.14f),
                surfaceContainer = Color(0xFF0A0A0A),
                surfaceContainerHigh = Color(0xFF141414),
                onBackground = effectivePalette.getNeutralTextColor(isDark = true),
                onSurface = effectivePalette.getNeutralTextColor(isDark = true),
                onSurfaceVariant = effectivePalette.getNeutralMutedTextColor(isDark = true),
                outline = effectivePalette.getNeutralBorderColor(isDark = true),
                outlineVariant = effectivePalette.getNeutralBorderColor(isDark = true).copy(alpha = 0.35f)
            )
        }
        isDark -> {
            val darkBg = getAppDimBackgroundColor(effectivePrimary, isDark = true, isAmoled = false)
            val darkSurface = Color(0xFF1E1C24)
            val darkSurfaceVariant = if (effectivePalette.isTwoColor) Color(0xFF282531) else effectiveSecondary.copy(alpha = 0.16f)
            val darkSurfaceContainer = Color(0xFF22202A)
            val darkSurfaceContainerHigh = Color(0xFF2D2A37)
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
                surfaceContainer = darkSurfaceContainer,
                surfaceContainerHigh = darkSurfaceContainerHigh,
                onBackground = effectivePalette.getNeutralTextColor(isDark = true),
                onSurface = effectivePalette.getNeutralTextColor(isDark = true),
                onSurfaceVariant = effectivePalette.getNeutralMutedTextColor(isDark = true),
                outline = effectivePalette.getNeutralBorderColor(isDark = true),
                outlineVariant = effectivePalette.getNeutralBorderColor(isDark = true).copy(alpha = 0.35f)
            )
        }
        else -> {
            val lightBg = getAppDimBackgroundColor(effectivePrimary, isDark = false, isAmoled = false)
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
                surfaceVariant = if (effectivePalette.isTwoColor) Color(0xFFF1F5F9) else effectiveSecondary.copy(alpha = 0.10f),
                surfaceContainerHigh = Color(0xFFE2E8F0),
                onBackground = effectivePalette.getNeutralTextColor(isDark = false),
                onSurface = effectivePalette.getNeutralTextColor(isDark = false),
                onSurfaceVariant = effectivePalette.getNeutralMutedTextColor(isDark = false),
                outline = effectivePalette.getNeutralBorderColor(isDark = false),
                outlineVariant = effectivePalette.getNeutralBorderColor(isDark = false).copy(alpha = 0.35f)
            )
        }
    }

    val localPalette = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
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
    } else {
        effectivePalette
    }

    val liquidGlassConfig = LiquidGlassSettings.resolveConfig(isDark = isDark)

    CompositionLocalProvider(
        LocalAppPalette provides localPalette,
        LocalLiquidGlassConfig provides liquidGlassConfig
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = if (isMaterialLook) MaterialExpressiveShapes else MaterialTheme.shapes,
            typography = Typography,
            content = content
        )
    }
}

/**
 * Ensures top status bar and navigation bar icons stay clearly legible over dark themes
 * or active custom wallpapers (which may be dark/dimmed behind the transparent status bar).
 */
@Composable
fun EnsureLegibleStatusBarIcons(isDark: Boolean, isAmoled: Boolean = false) {
    val view = LocalView.current
    val context = LocalContext.current
    val darkTheme = isDark || isAmoled
    val hasCustomWallpaper = CustomBackgroundPreference.enabled && if (darkTheme) {
        CustomBackgroundPreference.hasDark(context)
    } else {
        CustomBackgroundPreference.hasLight(context)
    }
    val useLightIcons = darkTheme || hasCustomWallpaper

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
