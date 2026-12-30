package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.drawBackdrop
import com.example.ui.components.backdrop.effects.blur
import com.example.ui.components.backdrop.effects.colorControls
import com.example.ui.components.backdrop.effects.lens
import com.example.ui.components.backdrop.effects.vibrancy
import com.example.ui.components.backdrop.highlight.Highlight
import com.example.ui.components.backdrop.highlight.HighlightStyle
import com.example.ui.components.backdrop.shadow.Shadow
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LocalLiquidGlassConfig
import kotlin.math.abs

/**
 * Option 2 (`Kyant0 Liquid Glass`) optical engine built on the canonical
 * Kyant0/AndroidLiquidGlass (`backdrop`) `drawBackdrop` recipe — clean optical
 * refraction with `vibrancy()`, crisp blur, convex lens + optional dispersion
 * (API 33+), `HighlightStyle.Default`, and `Shadow.Default`, with no artificial
 * specular gradients or milky white inner shadows.
 *
 * All live sliders in [config] (`vibrancy`, `blurRadius`, `lensHeight`,
 * `lensAmount`, `chromaticAberration`, `depthEffect`, `surfaceTintColor`,
 * `surfaceOpacity`, `highlightColor`, `highlightOpacity`, `glassStyle`) are honored.
 */
@Composable
fun Modifier.kyant0LiquidGlass(
    shape: CornerBasedShape,
    backdrop: Backdrop,
    config: LiquidGlassConfig = LocalLiquidGlassConfig.current,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER,
    isSheet: Boolean = false
): Modifier = if (config.higGlassEngineEnabled) {
    this.higLiquidGlass(
        shape = shape,
        backdrop = backdrop,
        config = config,
        isMenu = isMenu,
        area = area,
        isSheet = isSheet
    )
} else {
    this.kyant0LiquidGlassVendored(
        shape = shape,
        backdrop = backdrop,
        config = config,
        isMenu = isMenu,
        area = area
    )
}

@Composable
internal fun Modifier.kyant0LiquidGlassVendored(
    shape: CornerBasedShape,
    backdrop: Backdrop,
    config: LiquidGlassConfig,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER
): Modifier {
    val surfaceColor = config.surfaceTintColor.copy(alpha = config.surfaceOpacity.coerceIn(0f, 0.85f))

    if (config.glassStyle == GlassStyle.TRANSPARENT) {
        return this
            .clip(shape)
            .background(surfaceColor, shape)
    }

    val density = LocalDensity.current
    val isCardsArea = area == LiquidGlassArea.RECORDS_AND_CARDS
    val captureScale = if (isCardsArea) 0.85f else 1.0f

    val blurPx = with(density) { config.blurRadius.coerceIn(0f, 32f).dp.toPx() } * captureScale
    val lensHeightPx = with(density) { config.lensRefractionHeightDp.coerceIn(0f, 48f).dp.toPx() } * captureScale
    val lensAmountPx = with(density) { config.lensRefractionAmountDp.coerceIn(0f, 64f).dp.toPx() } * captureScale
    val isLiquid = config.glassStyle == GlassStyle.LIQUID
    val isLightMode = !isAppInDarkMode() && !isAppInAmoledMode()
    val exportedBackdrop = LocalNavGlassExport.current
    val darkEdgeModifier = if (isLiquid && isLightMode && config.ios27DarkEdgesEnabled) {
        Modifier.border(
            width = 0.85.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.12f),
                    Color.Black.copy(alpha = 0.06f),
                    Color.Black.copy(alpha = 0.16f)
                )
            ),
            shape = shape
        )
    } else {
        Modifier
    }

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            if (abs(config.vibrancy - 1.0f) <= 0.05f) {
                vibrancy()
            } else if (config.vibrancy > 0.01f) {
                colorControls(saturation = config.backdropSaturation)
            }
            if (blurPx > 0.5f) {
                blur(radius = blurPx, edgeTreatment = TileMode.Clamp)
            }
            if (isLiquid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && lensHeightPx > 0.5f && lensAmountPx > 0.5f) {
                lens(
                    refractionHeight = lensHeightPx,
                    refractionAmount = lensAmountPx,
                    depthEffect = config.depthEffect,
                    chromaticAberration = config.chromaticAberration
                )
            }
        },
        highlight = if (isLiquid && config.highlightOpacity > 0.01f) {
            {
                Highlight(
                    alpha = config.highlightOpacity.coerceIn(0f, 1f),
                    style = HighlightStyle.Default(color = config.highlightColor)
                )
            }
        } else {
            null
        },
        innerShadow = null,
        shadow = if (isLiquid) {
            {
                if (isCardsArea) {
                    Shadow(radius = 8.dp, color = Color.Black.copy(alpha = 0.08f))
                } else {
                    Shadow.Default
                }
            }
        } else {
            null
        },
        onDrawSurface = {
            drawRect(color = surfaceColor, size = size)
        },
        exportedBackdrop = if (isCardsArea) null else exportedBackdrop,
        backdropScale = captureScale
    ).then(darkEdgeModifier)
}
