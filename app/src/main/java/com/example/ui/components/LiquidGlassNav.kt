package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference

/** RenderEffect/RenderNode backdrop blur requires Android 12 (API 31). */
fun isGlassSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean =
    sdkInt >= Build.VERSION_CODES.S && LiquidGlassPreference.enabled && !MaterialLookPreference.enabled

fun Modifier.glassEdge(shape: CornerBasedShape): Modifier =
    if (MaterialLookPreference.enabled || !LiquidGlassPreference.enabled) this else border(GLASS_EDGE_WIDTH, GLASS_EDGE_COLOR, shape)

@Composable
fun Modifier.glassEdge(
    shape: CornerBasedShape,
    area: LiquidGlassArea
): Modifier =
    if (MaterialLookPreference.enabled || !LiquidGlassPreference.enabled || !LiquidGlassScopePreferences.isEnabled(area)) {
        this
    } else {
        border(GLASS_EDGE_WIDTH, GLASS_EDGE_COLOR, shape)
    }

internal val GLASS_EDGE_WIDTH = 0.5.dp
internal val GLASS_EDGE_COLOR: Brush = Brush.verticalGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.22f),
        Color.White.copy(alpha = 0.06f)
    )
)

@Composable
fun glassContentColor(): Color {
    if (MaterialLookPreference.enabled || !LiquidGlassPreference.enabled) return MaterialTheme.colorScheme.onSurface
    val config = LocalLiquidGlassConfig.current
    val isDarkOrAmoled = isAppInDarkMode() || isAppInAmoledMode()
    val themeInk = if (isDarkOrAmoled) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    return if (config.adaptiveContrast) {
        themeInk
    } else if (config.glassTextColor != Color.Unspecified && config.glassTextColor.alpha > 0.1f) {
        config.glassTextColor
    } else {
        themeInk
    }
}

@Composable
fun glassIndicatorColor(): Color =
    if (isAppInDarkMode() || isAppInAmoledMode()) Color.Black else Color.White

/**
 * Liquid glass surface reading all parameters from [LocalLiquidGlassConfig].
 * Returns a solid opaque flat surface if Pure Flat is active or if the specified
 * [area] has Liquid Glass disabled.
 */
@Composable
fun Modifier.liquidGlassNav(
    shape: CornerBasedShape,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER,
    allowOverlayGlass: Boolean = false,
    asCardSurface: Boolean = false
): Modifier {
    val isPureFlat = !MaterialLookPreference.enabled && !LiquidGlassPreference.enabled
    val areaDisabled = LiquidGlassPreference.enabled && !MaterialLookPreference.enabled && !LiquidGlassScopePreferences.isEnabled(area)
    if (isPureFlat || areaDisabled) {
        val flatBg = if (isAppInAmoledMode()) {
            if (isMenu) Color(0xFF1A1A1E) else Color(0xFF141416)
        } else {
            if (isMenu) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceContainerHigh
        }
        val flatBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        return this
            .clip(shape)
            .background(flatBg, shape)
            .border(0.75.dp, flatBorder, shape)
    }
    if (!isGlassSupported()) return this
    return this.navLiquidGlass(
        shape = shape,
        isMenu = isMenu,
        area = area,
        allowOverlayGlass = allowOverlayGlass,
        asCardSurface = asCardSurface
    )
}
