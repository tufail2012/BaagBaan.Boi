/*
 * Glass rendering for the bottom nav bar and app-wide glass surfaces on top
 * of the vendored Kyant0/backdrop v2.0.0 source (Apache-2.0) that lives in
 * com.example.ui.components.backdrop.
 */
package com.example.ui.components

import android.os.Build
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
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.LayerBackdrop
import com.example.ui.components.backdrop.drawBackdrop
import com.example.ui.components.backdrop.effects.blur
import com.example.ui.components.backdrop.effects.colorControls
import com.example.ui.components.backdrop.effects.lens
import com.example.ui.components.backdrop.highlight.Highlight
import com.example.ui.components.backdrop.highlight.HighlightStyle
import com.example.ui.components.backdrop.shadow.Shadow
import com.example.ui.theme.GlassStyle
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
 * Renders this composable as a liquid glass surface sampling [backdrop], reading
 * all optical and material parameters from [LocalLiquidGlassConfig].
 *
 * [shape] must be a [CornerBasedShape] - the lens effect throws otherwise.
 */
@Composable
fun Modifier.navLiquidGlass(
    shape: CornerBasedShape,
    backdrop: Backdrop,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER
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
    val surfaceColor = config.surfaceTintColor.copy(alpha = config.surfaceOpacity.coerceIn(0f, 1f))

    if (config.glassStyle == GlassStyle.TRANSPARENT) {
        return this
            .clip(shape)
            .background(surfaceColor, shape)
    }

    val density = LocalDensity.current
    val rawBlurPx = with(density) { config.blurRadius.dp.toPx() }
    val clampedRawPx = mochyClampedBlurPx(rawBlurPx)

    if (area == LiquidGlassArea.RECORDS_AND_CARDS) {
        val cardScale = 0.25f
        val cardBlurPx = (clampedRawPx * cardScale).coerceAtMost(12f)
        val isDarkGlass = isAppInDarkMode() || isAppInAmoledMode()
        val cardBorderBrush = androidx.compose.runtime.remember(isDarkGlass, config.highlightColor, config.highlightOpacity) {
            val topAlpha = (config.highlightOpacity.coerceIn(0f, 1f) * if (isDarkGlass) 0.34f else 0.72f).coerceIn(0.14f, 0.75f)
            val bottomAlpha = topAlpha * 0.22f
            androidx.compose.ui.graphics.Brush.verticalGradient(
                colors = listOf(
                    config.highlightColor.copy(alpha = topAlpha),
                    config.highlightColor.copy(alpha = bottomAlpha)
                )
            )
        }
        return this
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    if (cardBlurPx > 0.5f) {
                        blur(radius = cardBlurPx, edgeTreatment = TileMode.Clamp)
                    }
                },
                highlight = null,
                shadow = null,
                onDrawSurface = {
                    drawRect(color = surfaceColor, size = size)
                },
                backdropScale = cardScale,
            )
            .border(0.75.dp, cardBorderBrush, shape)
    }

    val exportedBackdrop = LocalNavGlassExport.current
    val mochyScale = mochyBackdropScale(clampedRawPx)
    val captureScale = if (isMenu) {
        config.menuBackdropResolution.coerceIn(0.25f, 1.0f).coerceAtMost(mochyScale)
    } else {
        mochyScale
    }
    val saturation = config.backdropSaturation
    val blurPx = clampedRawPx * captureScale
    val lensHeightPx = with(density) { config.lensRefractionHeightDp.dp.toPx() } * captureScale
    val lensAmountPx = with(density) { config.lensRefractionAmountDp.dp.toPx() } * captureScale
    val isLiquid = config.glassStyle == GlassStyle.LIQUID
    val isBlurStyle = config.glassStyle == GlassStyle.BLUR
    val clampedHighlightAlpha = config.highlightOpacity.coerceIn(0f, 1f)

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            colorControls(saturation = saturation)
            if (blurPx > 0.5f) {
                blur(radius = blurPx, edgeTreatment = TileMode.Clamp)
            }
            if (isLiquid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                lens(
                    refractionHeight = lensHeightPx,
                    refractionAmount = lensAmountPx,
                    depthEffect = config.depthEffect,
                    chromaticAberration = config.chromaticAberration,
                )
            }
        },
        highlight = if (isLiquid && clampedHighlightAlpha > 0f) {
            {
                Highlight(
                    alpha = clampedHighlightAlpha,
                    style = HighlightStyle.Default(color = config.highlightColor)
                )
            }
        } else {
            null
        },
        shadow = if (isLiquid) {
            { Shadow.Default }
        } else {
            null
        },
        onDrawSurface = {
            drawRect(color = surfaceColor, size = size)
            if (isBlurStyle) {
                drawRect(brush = FrostGrainBrush, alpha = 0.035f, size = size)
            }
        },
        exportedBackdrop = exportedBackdrop,
        backdropScale = captureScale,
    )
}
