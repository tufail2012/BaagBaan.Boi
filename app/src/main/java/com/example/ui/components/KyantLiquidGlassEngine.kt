package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.ui.components.backdrop.Backdrop as VendoredBackdrop
import com.example.ui.components.backdrop.drawBackdrop
import com.example.ui.components.backdrop.effects.blur
import com.example.ui.components.backdrop.effects.colorControls
import com.example.ui.components.backdrop.effects.lens
import com.example.ui.components.backdrop.highlight.Highlight
import com.example.ui.components.backdrop.highlight.HighlightStyle
import com.example.ui.components.backdrop.shadow.InnerShadow
import com.example.ui.components.backdrop.shadow.Shadow
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LocalLiquidGlassConfig
import com.kyant.backdrop.Backdrop

/**
 * Option 2 (`Kyant0 Liquid Glass`) optical engine built on Kyant0's `drawBackdrop` pipeline
 * with high-clarity capture resolution, crisp vibrancy/contrast boost, optical convex lens
 * magnification & optional dispersion (API 33+), directional specular rim highlight,
 * inner depth shadow for real glass thickness, and ultra-clear translucent surface tint.
 *
 * All live sliders in [config] (`blurRadius`, `vibrancy`, `lensHeight`, `lensAmount`,
 * `chromaticAberration`, `depthEffect`, `surfaceTintColor`, `surfaceOpacity`,
 * `highlightColor`, `highlightOpacity`, `menuBackdropResolution`, `glassStyle`) are honored.
 */
@Composable
fun Modifier.kyant0LiquidGlass(
    shape: CornerBasedShape,
    backdrop: Backdrop,
    config: LiquidGlassConfig = LocalLiquidGlassConfig.current,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER
): Modifier {
    val vendoredBackdrop = remember(backdrop) { backdrop.asVendoredBackdrop() }
    return this.kyant0LiquidGlassVendored(
        shape = shape,
        backdrop = vendoredBackdrop,
        config = config,
        isMenu = isMenu,
        area = area
    )
}

@Composable
internal fun Modifier.kyant0LiquidGlassVendored(
    shape: CornerBasedShape,
    backdrop: VendoredBackdrop,
    config: LiquidGlassConfig,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER
): Modifier {
    val isDark = isAppInDarkMode() || isAppInAmoledMode()
    val ultraClearAlpha = (config.surfaceOpacity * 0.72f).coerceIn(0.06f, 0.78f)
    val surfaceColor = config.surfaceTintColor.copy(alpha = ultraClearAlpha)

    if (config.glassStyle == GlassStyle.TRANSPARENT) {
        return this
            .clip(shape)
            .background(surfaceColor, shape)
    }

    val density = LocalDensity.current
    val isCardsArea = area == LiquidGlassArea.RECORDS_AND_CARDS

    // Higher-fidelity optical capture: 1.0f for nav/headers/menus when blurRadius <= 16f,
    // scaling gently down to 0.65f for heavy blur, and 0.65f for cards.
    val heavyBlurFactor = ((config.blurRadius - 16f) / 84f).coerceIn(0f, 1f)
    val dynamicScale = (1.0f - heavyBlurFactor * 0.35f).coerceIn(0.65f, 1.0f)
    val captureScale = when {
        isCardsArea -> 0.65f
        isMenu -> config.menuBackdropResolution.coerceIn(0.45f, 1.0f).coerceAtMost(dynamicScale)
        else -> dynamicScale
    }

    val rawBlurPx = with(density) { config.blurRadius.dp.toPx() }
    val clampedRawPx = mochyClampedBlurPx(rawBlurPx)
    val blurPx = clampedRawPx * captureScale

    // Tuned optical convex lens scaling for crisp liquid-edge magnification without washing out text.
    val lensHeightPx = with(density) { (config.lensRefractionHeightDp * 1.08f).dp.toPx() } * captureScale
    val lensAmountPx = with(density) { (config.lensRefractionAmountDp * 1.18f).dp.toPx() } * captureScale

    val isLiquid = config.glassStyle == GlassStyle.LIQUID
    val isBlurStyle = config.glassStyle == GlassStyle.BLUR
    val clampedHighlightAlpha = (config.highlightOpacity * 1.15f).coerceIn(0f, 1f)
    val opticalSaturation = (config.backdropSaturation * 1.15f).coerceIn(0.5f, 2.8f)
    val opticalBrightness = if (isDark) 0.015f else 0.025f
    val opticalContrast = 1.06f

    val exportedBackdrop = LocalNavGlassExport.current

    val sheenBrush = remember(isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark) 0.08f else 0.16f),
                Color.Transparent
            )
        )
    }

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            colorControls(
                brightness = opticalBrightness,
                contrast = opticalContrast,
                saturation = opticalSaturation
            )
            if (blurPx > 0.5f) {
                blur(radius = blurPx, edgeTreatment = TileMode.Clamp)
            }
            if (isLiquid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                lens(
                    refractionHeight = lensHeightPx,
                    refractionAmount = lensAmountPx,
                    depthEffect = config.depthEffect,
                    chromaticAberration = config.chromaticAberration
                )
            }
        },
        highlight = if (isLiquid && clampedHighlightAlpha > 0f) {
            {
                Highlight(
                    width = 0.75.dp,
                    alpha = clampedHighlightAlpha,
                    style = HighlightStyle.Default(
                        color = config.highlightColor,
                        falloff = 1.2f
                    )
                )
            }
        } else {
            null
        },
        innerShadow = if (isLiquid) {
            {
                InnerShadow(
                    radius = if (isCardsArea) 6.dp else 10.dp,
                    offset = DpOffset(0.dp, if (isCardsArea) 1.dp else 2.dp),
                    color = if (isDark) {
                        Color.White.copy(alpha = 0.09f)
                    } else {
                        Color.Black.copy(alpha = 0.08f)
                    },
                    alpha = 1f
                )
            }
        } else {
            null
        },
        shadow = if (isLiquid) {
            {
                if (isCardsArea) {
                    Shadow(
                        radius = 10.dp,
                        offset = DpOffset(0.dp, 3.dp),
                        color = Color.Black.copy(alpha = if (isDark) 0.22f else 0.10f)
                    )
                } else {
                    Shadow(
                        radius = 18.dp,
                        offset = DpOffset(0.dp, 6.dp),
                        color = Color.Black.copy(alpha = if (isDark) 0.28f else 0.14f)
                    )
                }
            }
        } else {
            null
        },
        onDrawSurface = {
            drawRect(color = surfaceColor, size = size)
            if (isLiquid) {
                drawRect(brush = sheenBrush, size = size)
            }
            if (isBlurStyle) {
                drawRect(brush = FrostGrainBrush, alpha = 0.03f, size = size)
            }
        },
        exportedBackdrop = if (isCardsArea) null else exportedBackdrop,
        backdropScale = captureScale
    )
}
