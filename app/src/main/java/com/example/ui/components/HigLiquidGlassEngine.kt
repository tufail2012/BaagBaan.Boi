package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.BackdropEffectScope
import com.example.ui.components.backdrop.drawBackdrop
import com.example.ui.components.backdrop.effects.blur
import com.example.ui.components.backdrop.effects.colorControls
import com.example.ui.components.backdrop.effects.effect
import com.example.ui.components.backdrop.effects.vibrancy
import com.example.ui.components.backdrop.internal.RuntimeShaderEffect
import com.example.ui.components.backdrop.isRuntimeShaderSupported
import com.example.ui.components.backdrop.shadow.Shadow
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassConfig
import kotlin.math.abs

/**
 * Standalone switchable iOS 26 HIG Liquid Glass engine built on pure Kotlin +
 * [HIG_LENS_SHADER_SOURCE] (7-tap spectral prism dispersion + 45° dual-tone rim lighting).
 *
 * Uses the existing non-cyclic `drawBackdrop` pipeline so every screen, dialog,
 * menu, bottom sheet, and bottom navigation bar switches live without rewiring backdrops.
 */
@Composable
internal fun Modifier.higLiquidGlass(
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
    val isLightSurface = if (config.surfaceOpacity > 0.15f) {
        config.surfaceTintColor.luminance() > 0.5f
    } else {
        isLightMode
    }
    val exportedBackdrop = LocalNavGlassExport.current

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
            if (isLiquid &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                isRuntimeShaderSupported() &&
                lensHeightPx > 0.5f &&
                lensAmountPx > 0.5f
            ) {
                applyHigLensShader(
                    shape = shape,
                    captureScale = captureScale,
                    lensHeightPx = lensHeightPx,
                    lensAmountPx = lensAmountPx,
                    depthEffect = config.depthEffect,
                    chromaticAberration = config.chromaticAberration
                )
            }
        },
        highlight = null,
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

            if (isLiquid && size.width > 2f && size.height > 2f) {
                val strokePx = (if (isLightSurface) 1.15.dp else 1.0.dp).toPx()
                val insetPx = strokePx * 0.5f
                val insetSize = Size(
                    width = (size.width - strokePx).coerceAtLeast(0f),
                    height = (size.height - strokePx).coerceAtLeast(0f)
                )
                if (insetSize.width > 0f && insetSize.height > 0f) {
                    val rimBrush = Brush.linearGradient(
                        colors = if (isLightSurface) {
                            listOf(
                                Color.White.copy(alpha = (0.72f * config.highlightOpacity).coerceIn(0f, 0.85f)),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.14f)
                            )
                        } else {
                            listOf(
                                config.highlightColor.copy(alpha = (0.45f * config.highlightOpacity).coerceIn(0f, 0.65f)),
                                Color.White.copy(alpha = 0.06f),
                                Color.White.copy(alpha = (0.18f * config.highlightOpacity).coerceIn(0f, 0.28f))
                            )
                        },
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                    inset(left = insetPx, top = insetPx, right = insetPx, bottom = insetPx) {
                        drawOutline(
                            outline = shape.createOutline(insetSize, layoutDirection, this),
                            brush = rimBrush,
                            style = Stroke(width = strokePx)
                        )
                    }

                    if (isLightSurface && config.ios27DarkEdgesEnabled) {
                        val outerStrokePx = 0.6.dp.toPx()
                        val outerInsetPx = outerStrokePx * 0.5f
                        val outerSize = Size(
                            width = (size.width - outerStrokePx).coerceAtLeast(0f),
                            height = (size.height - outerStrokePx).coerceAtLeast(0f)
                        )
                        if (outerSize.width > 0f && outerSize.height > 0f) {
                            inset(
                                left = outerInsetPx,
                                top = outerInsetPx,
                                right = outerInsetPx,
                                bottom = outerInsetPx
                            ) {
                                drawOutline(
                                    outline = shape.createOutline(outerSize, layoutDirection, this),
                                    color = Color.Black.copy(alpha = 0.08f),
                                    style = Stroke(width = outerStrokePx)
                                )
                            }
                        }
                    }
                }
            }
        },
        exportedBackdrop = if (isCardsArea) null else exportedBackdrop,
        backdropScale = captureScale
    )
}

private fun BackdropEffectScope.applyHigLensShader(
    shape: CornerBasedShape,
    captureScale: Float,
    lensHeightPx: Float,
    lensAmountPx: Float,
    depthEffect: Boolean,
    chromaticAberration: Boolean
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    if (size == Size.Unspecified ||
        !size.width.isFinite() ||
        !size.height.isFinite() ||
        size.width <= 0f ||
        size.height <= 0f
    ) {
        return
    }
    if (!lensHeightPx.isFinite() || !lensAmountPx.isFinite()) return

    if (padding > 0f) {
        padding = (padding - lensHeightPx).coerceAtLeast(0f)
    }

    val maxRadius = size.minDimension / 2f
    val rawTl: Float
    val rawTr: Float
    val rawBr: Float
    val rawBl: Float
    if (shape is AbsoluteRoundedCornerShape) {
        rawTl = shape.topStart.toPx(size, this)
        rawTr = shape.topEnd.toPx(size, this)
        rawBr = shape.bottomEnd.toPx(size, this)
        rawBl = shape.bottomStart.toPx(size, this)
    } else {
        val isLtr = layoutDirection == LayoutDirection.Ltr
        rawTl = if (isLtr) shape.topStart.toPx(size, this) else shape.topEnd.toPx(size, this)
        rawTr = if (isLtr) shape.topEnd.toPx(size, this) else shape.topStart.toPx(size, this)
        rawBr = if (isLtr) shape.bottomEnd.toPx(size, this) else shape.bottomStart.toPx(size, this)
        rawBl = if (isLtr) shape.bottomStart.toPx(size, this) else shape.bottomEnd.toPx(size, this)
    }
    val cornerRadii = floatArrayOf(
        (rawTl * captureScale).coerceIn(0f, maxRadius),
        (rawTr * captureScale).coerceIn(0f, maxRadius),
        (rawBr * captureScale).coerceIn(0f, maxRadius),
        (rawBl * captureScale).coerceIn(0f, maxRadius)
    )

    val shader = obtainRuntimeShader("HigLensShader", HIG_LENS_SHADER_SOURCE)
    shader.apply {
        setFloatUniform("size", size.width, size.height)
        setFloatUniform("offset", -padding, -padding)
        setFloatUniform("cornerRadii", cornerRadii)
        setFloatUniform("lens", lensHeightPx, lensAmountPx, if (depthEffect) 0.45f else 0f)
        setFloatUniform("dispersion", if (chromaticAberration) 1.0f else 0f)
    }
    effect(RuntimeShaderEffect(shader, "content"))
}
