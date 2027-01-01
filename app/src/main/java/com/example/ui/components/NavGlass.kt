package com.example.ui.components

import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference

/** The selection-pill / tab spring. */
internal val NavGlassSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 320f)

/**
 * Renders this composable as a Liquid Glass surface powered by Haze 2.2.0 `Modifier.hazeGlass`,
 * reading all optical and material parameters from [LocalLiquidGlassConfig].
 */
@Composable
fun Modifier.navLiquidGlass(
    shape: CornerBasedShape,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER,
    maxSurfaceOpacity: Float = 1f,
    isSheet: Boolean = false,
    allowOverlayGlass: Boolean = true,
    asCardSurface: Boolean = false
): Modifier {
    if (LiquidGlassPreference.enabled && !MaterialLookPreference.enabled && !LiquidGlassScopePreferences.isEnabled(area)) {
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
    val config = LocalLiquidGlassConfig.current
    val resolvedConfig = if (maxSurfaceOpacity < 1f) {
        config.copy(surfaceOpacity = config.surfaceOpacity.coerceIn(0f, maxSurfaceOpacity.coerceIn(0f, 1f)))
    } else {
        config
    }
    return this.opticalFoldLiquidGlass(
        shape = shape,
        config = resolvedConfig,
        isMenu = isMenu,
        area = area,
        isSheet = isSheet,
        allowOverlayGlass = allowOverlayGlass,
        asCardSurface = asCardSurface
    )
}
