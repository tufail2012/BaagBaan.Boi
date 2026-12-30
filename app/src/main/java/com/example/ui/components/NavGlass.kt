/*
 * Glass rendering for the bottom nav bar and app-wide glass surfaces routed
 * unconditionally through the canonical Kyant0 Liquid Glass engine on top of
 * the vendored Kyant0/backdrop v2.0.0 source (Apache-2.0) in
 * com.example.ui.components.backdrop.
 */
package com.example.ui.components

import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.LayerBackdrop
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference

/**
 * Where a [navLiquidGlass] surface composed under it also records the glass it
 * draws, so the travelling selection pill can refract the bar's glass rather
 * than only the page behind it.
 */
internal val LocalNavGlassExport = compositionLocalOf<LayerBackdrop?> { null }

/** The selection-pill / tab spring. */
internal val NavGlassSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 320f)

/**
 * Renders this composable as a Kyant0 Liquid Glass surface sampling [backdrop],
 * reading all optical and material parameters from [LocalLiquidGlassConfig].
 *
 * [shape] must be a [CornerBasedShape] - the lens effect throws otherwise.
 */
@Composable
fun Modifier.navLiquidGlass(
    shape: CornerBasedShape,
    backdrop: Backdrop,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER,
    maxSurfaceOpacity: Float = 1f,
    isSheet: Boolean = false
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
    return this.kyant0LiquidGlass(
        shape = shape,
        backdrop = backdrop,
        config = resolvedConfig,
        isMenu = isMenu,
        area = area,
        isSheet = isSheet
    )
}
