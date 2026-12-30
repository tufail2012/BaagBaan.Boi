// Optical lens shader and surface presets adapted from teddcmphig (Apache License 2.0).
package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.BackdropEffectScope
import com.example.ui.components.backdrop.drawBackdrop
import com.example.ui.components.backdrop.effects.blur
import com.example.ui.components.backdrop.effects.colorControls
import com.example.ui.components.backdrop.effects.effect
import com.example.ui.components.backdrop.effects.vibrancy
import com.example.ui.components.backdrop.isRuntimeShaderSupported
import com.example.ui.components.backdrop.shadow.Shadow
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassSettings
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import kotlin.math.abs

@Composable
internal fun isLightDarkGlassEdgeActive(isDark: Boolean, isAmoled: Boolean): Boolean =
    !isDark && !isAmoled &&
        LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        LocalLiquidGlassConfig.current.ios27DarkEdgesEnabled

internal fun lightDarkGlassEdgeBrush(): Brush = Brush.verticalGradient(
    colors = listOf(
        Color.Black.copy(alpha = 0.14f),
        Color.Black.copy(alpha = 0.07f),
        Color.Black.copy(alpha = 0.18f)
    )
)

internal enum class HigRimStyle {
    Lit,
    Flat,
    LitOver,
    Ambient
}

private data class HigSurfacePreset(
    val saturation: Float,
    val brightness: Float,
    val blurDp: Float,
    val lensDepthDp: Float,
    val lensAmountDp: Float,
    val centerBias: Float,
    val rimWidth: Dp,
    val rimStyle: HigRimStyle,
    val rimAlphaLight: Float,
    val rimAlphaDark: Float,
    val shadow: Shadow
)

private val TAB_BAR_PRESET = HigSurfacePreset(
    saturation = 1.5f,
    brightness = 0f,
    blurDp = 2.0f,
    lensDepthDp = 24.0f,
    lensAmountDp = 24.0f,
    centerBias = 0f,
    rimWidth = 0.5.dp,
    rimStyle = HigRimStyle.Lit,
    rimAlphaLight = 0.50f,
    rimAlphaDark = 0.42f,
    shadow = Shadow(
        radius = 13.dp,
        offset = DpOffset(0.dp, 10.dp),
        color = Color.Black.copy(alpha = 0.105f)
    )
)

private val PANEL_PRESET = HigSurfacePreset(
    saturation = 1.5f,
    brightness = 0f,
    blurDp = 4.0f,
    lensDepthDp = 16.0f,
    lensAmountDp = 32.0f,
    centerBias = 0f,
    rimWidth = 0.5.dp,
    rimStyle = HigRimStyle.Flat,
    rimAlphaLight = 0.36f,
    rimAlphaDark = 0.28f,
    shadow = Shadow(
        radius = 12.dp,
        offset = DpOffset(0.dp, 4.dp),
        color = Color.Black.copy(alpha = 0.09f)
    )
)

private val SHEET_PANEL_PRESET = HigSurfacePreset(
    saturation = 1.87f,
    brightness = 0f,
    blurDp = 9.5f,
    lensDepthDp = 16.0f,
    lensAmountDp = 32.0f,
    centerBias = 0f,
    rimWidth = 0.5.dp,
    rimStyle = HigRimStyle.Flat,
    rimAlphaLight = 0.38f,
    rimAlphaDark = 0.30f,
    shadow = Shadow(
        radius = 24.dp,
        offset = DpOffset(0.dp, 4.dp),
        color = Color.Black.copy(alpha = 0.10f)
    )
)

private fun dialogPreset(isLightMode: Boolean) = HigSurfacePreset(
    saturation = 1.5f,
    brightness = if (isLightMode) 0.2f else 0.0f,
    blurDp = if (isLightMode) 16.0f else 8.0f,
    lensDepthDp = 24.0f,
    lensAmountDp = 48.0f,
    centerBias = 1.0f,
    rimWidth = 0.5.dp,
    rimStyle = HigRimStyle.Lit,
    rimAlphaLight = 0.50f,
    rimAlphaDark = 0.42f,
    shadow = Shadow(
        radius = 24.dp,
        offset = DpOffset(0.dp, 4.dp),
        color = Color.Black.copy(alpha = 0.10f)
    )
)

private fun resolveHigPreset(
    area: LiquidGlassArea,
    isMenu: Boolean,
    isSheet: Boolean,
    isLightMode: Boolean
): HigSurfacePreset = when {
    isSheet -> SHEET_PANEL_PRESET
    isMenu || area == LiquidGlassArea.MENUS_AND_DIALOGS -> dialogPreset(isLightMode)
    area == LiquidGlassArea.RECORDS_AND_CARDS -> PANEL_PRESET
    else -> TAB_BAR_PRESET
}

/**
 * 7-tap spectral Liquid Glass engine built on pure Kotlin +
 * [HIG_LENS_SHADER_SOURCE] (chromatic prism dispersion + calibrated 0.5dp rim lighting).
 *
 * Uses the existing non-cyclic `drawBackdrop` pipeline across every screen, dialog,
 * menu, bottom sheet, and floating bottom navigation bar.
 */
@Composable
internal fun Modifier.higLiquidGlass(
    shape: CornerBasedShape,
    backdrop: Backdrop,
    config: LiquidGlassConfig,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER,
    isSheet: Boolean = false
): Modifier {
    val surfaceColor = config.surfaceTintColor.copy(alpha = config.surfaceOpacity.coerceIn(0f, 0.85f))

    if (config.glassStyle == GlassStyle.TRANSPARENT) {
        return this
            .clip(shape)
            .background(surfaceColor, shape)
    }

    val density = LocalDensity.current
    val isCardsArea = area == LiquidGlassArea.RECORDS_AND_CARDS && !isSheet
    val captureScale = if (isCardsArea) 0.85f else 1.0f

    val isLiquid = config.glassStyle == GlassStyle.LIQUID
    val isLightMode = !isAppInDarkMode() && !isAppInAmoledMode()
    val isLightSurface = if (config.surfaceOpacity > 0.15f) {
        config.surfaceTintColor.luminance() > 0.5f
    } else {
        isLightMode
    }

    val preset = resolveHigPreset(
        area = area,
        isMenu = isMenu,
        isSheet = isSheet,
        isLightMode = isLightMode
    )

    val safeBlurRadius = if (config.blurRadius.isFinite()) config.blurRadius.coerceIn(0f, 32f) else LiquidGlassSettings.DEFAULT_BLUR_RADIUS
    val safeLensHeight = if (config.lensHeight.isFinite()) config.lensHeight.coerceIn(0f, 2f) else LiquidGlassSettings.DEFAULT_LENS_HEIGHT
    val safeLensAmount = if (config.lensAmount.isFinite()) config.lensAmount.coerceIn(0f, 2f) else LiquidGlassSettings.DEFAULT_LENS_AMOUNT
    val safeVibrancy = if (config.vibrancy.isFinite()) config.vibrancy.coerceIn(0f, 2f) else LiquidGlassSettings.DEFAULT_VIBRANCY

    val blurScale = (safeBlurRadius / LiquidGlassSettings.DEFAULT_BLUR_RADIUS).let { if (it.isFinite()) it else 1f }
    val lensHeightScale = (safeLensHeight / LiquidGlassSettings.DEFAULT_LENS_HEIGHT).let { if (it.isFinite()) it else 1f }
    val lensAmountScale = (safeLensAmount / LiquidGlassSettings.DEFAULT_LENS_AMOUNT).let { if (it.isFinite()) it else 1f }

    val resolvedBlurDp = (preset.blurDp * blurScale).let { if (it.isFinite()) it.coerceIn(0f, 32f) else preset.blurDp }
    val resolvedLensHeightDp = (preset.lensDepthDp * lensHeightScale).let { if (it.isFinite()) it.coerceIn(0f, 48f) else preset.lensDepthDp }
    val resolvedLensAmountDp = (preset.lensAmountDp * lensAmountScale).let { if (it.isFinite()) it.coerceIn(0f, 64f) else preset.lensAmountDp }
    val resolvedSaturation = (1f + (preset.saturation - 1f) * safeVibrancy).let { if (it.isFinite()) it.coerceIn(0f, 3f) else preset.saturation }
    val resolvedCenterBias = if (config.depthEffect) preset.centerBias else 0f

    val defaultHighlightAlpha = LiquidGlassSettings.defaultHighlightOpacity(isDark = !isLightSurface)
    val safeHighlightOpacity = if (config.highlightOpacity.isFinite()) config.highlightOpacity else defaultHighlightAlpha
    val highlightScale = if (defaultHighlightAlpha > 0f) {
        (safeHighlightOpacity / defaultHighlightAlpha).let { if (it.isFinite()) it.coerceIn(0f, 1.5f) else 1f }
    } else {
        1f
    }
    val baseRimAlpha = if (isLightSurface) preset.rimAlphaLight else preset.rimAlphaDark
    val resolvedRimAlpha = (baseRimAlpha * highlightScale).let { if (it.isFinite()) it.coerceIn(0f, 0.85f) else baseRimAlpha }

    val blurPx = (with(density) { resolvedBlurDp.dp.toPx() } * captureScale).let { if (it.isFinite()) it.coerceAtLeast(0f) else 0f }
    val lensHeightPx = (with(density) { resolvedLensHeightDp.dp.toPx() } * captureScale).let { if (it.isFinite()) it else 0f }
    val lensAmountPx = (with(density) { resolvedLensAmountDp.dp.toPx() } * captureScale).let { if (it.isFinite()) it else 0f }
    val exportedBackdrop = LocalNavGlassExport.current
    val showDarkEdge = isLiquid && isLightMode && config.ios27DarkEdgesEnabled
    val darkEdgeModifier = if (showDarkEdge) {
        Modifier.border(
            width = 0.85.dp,
            brush = lightDarkGlassEdgeBrush(),
            shape = shape
        )
    } else {
        Modifier
    }

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            if (preset.brightness == 0f && abs(resolvedSaturation - 1.5f) <= 0.01f) {
                vibrancy()
            } else if (preset.brightness != 0f || abs(resolvedSaturation - 1f) > 0.01f) {
                colorControls(brightness = preset.brightness, saturation = resolvedSaturation)
            }
            if (blurPx > 0.5f) {
                blur(radius = blurPx, edgeTreatment = TileMode.Clamp)
            }
            if (isLiquid) {
                applyHigLensEffect(
                    shape = shape,
                    captureScale = captureScale,
                    lensHeightPx = lensHeightPx,
                    lensAmountPx = lensAmountPx,
                    centerBias = resolvedCenterBias,
                    dispersion = if (config.chromaticAberration) 1.0f else 0f
                )
            }
        },
        highlight = null,
        innerShadow = null,
        shadow = if (isLiquid) {
            { preset.shadow }
        } else {
            null
        },
        onDrawSurface = {
            drawRect(color = surfaceColor, size = size)

            if (isLiquid && size.width > 2f && size.height > 2f) {
                drawHigRimStroke(
                    shape = shape,
                    style = preset.rimStyle,
                    width = preset.rimWidth,
                    alpha = resolvedRimAlpha,
                    isLightSurface = isLightSurface,
                    highlightColor = config.highlightColor,
                    extraInset = if (showDarkEdge) 0.85.dp else 0.dp
                )
            }
        },
        exportedBackdrop = if (isCardsArea) null else exportedBackdrop,
        backdropScale = captureScale
    ).then(darkEdgeModifier)
}

internal fun DrawScope.drawHigRimStroke(
    shape: CornerBasedShape,
    style: HigRimStyle,
    width: Dp,
    alpha: Float,
    isLightSurface: Boolean,
    highlightColor: Color = Color.White,
    extraInset: Dp = 0.dp
) {
    if (size.width <= 2f || size.height <= 2f || alpha <= 0.005f) return

    val strokePx = width.toPx()
    val extraInsetPx = extraInset.toPx()
    val insetPx = strokePx * 0.5f + extraInsetPx
    val insetSize = Size(
        width = (size.width - strokePx - extraInsetPx * 2f).coerceAtLeast(0f),
        height = (size.height - strokePx - extraInsetPx * 2f).coerceAtLeast(0f)
    )
    if (insetSize.width <= 0f || insetSize.height <= 0f) return

    val clampedAlpha = alpha.coerceIn(0f, 1f)
    inset(left = insetPx, top = insetPx, right = insetPx, bottom = insetPx) {
        val outline = shape.createOutline(insetSize, layoutDirection, this)
        when (style) {
            HigRimStyle.Lit -> {
                val rimBrush = Brush.linearGradient(
                    colors = if (isLightSurface) {
                        listOf(
                            Color.White.copy(alpha = clampedAlpha),
                            Color.Transparent,
                            Color.White.copy(alpha = (clampedAlpha * 0.25f).coerceIn(0f, 1f))
                        )
                    } else {
                        listOf(
                            highlightColor.copy(alpha = clampedAlpha),
                            Color.White.copy(alpha = (clampedAlpha * 0.14f).coerceIn(0f, 1f)),
                            Color.White.copy(alpha = (clampedAlpha * 0.42f).coerceIn(0f, 1f))
                        )
                    },
                    start = Offset.Zero,
                    end = Offset(insetSize.width, insetSize.height)
                )
                drawOutline(
                    outline = outline,
                    brush = rimBrush,
                    style = Stroke(width = strokePx)
                )
            }

            HigRimStyle.LitOver -> {
                val rimBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = clampedAlpha),
                        Color.White.copy(alpha = (clampedAlpha * 0.18f).coerceIn(0f, 1f)),
                        Color.White.copy(alpha = (clampedAlpha * 0.65f).coerceIn(0f, 1f))
                    ),
                    start = Offset.Zero,
                    end = Offset(insetSize.width, insetSize.height)
                )
                drawOutline(
                    outline = outline,
                    brush = rimBrush,
                    style = Stroke(width = strokePx),
                    blendMode = BlendMode.SrcOver
                )
            }

            HigRimStyle.Flat -> {
                val color = if (isLightSurface) {
                    Color.White.copy(alpha = clampedAlpha)
                } else {
                    highlightColor.copy(alpha = clampedAlpha)
                }
                drawOutline(
                    outline = outline,
                    color = color,
                    style = Stroke(width = strokePx)
                )
            }

            HigRimStyle.Ambient -> {
                drawOutline(
                    outline = outline,
                    color = Color.White.copy(alpha = clampedAlpha),
                    style = Stroke(width = strokePx)
                )
            }
        }
    }
}

internal fun BackdropEffectScope.applyHigLensEffect(
    shape: CornerBasedShape,
    captureScale: Float = 1f,
    lensHeightPx: Float,
    lensAmountPx: Float,
    centerBias: Float = 0f,
    dispersion: Float = 1.0f
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    if (!isRuntimeShaderSupported()) return
    if (size == Size.Unspecified ||
        !size.width.isFinite() ||
        !size.height.isFinite() ||
        size.width <= 0f ||
        size.height <= 0f
    ) {
        return
    }
    if (!lensHeightPx.isFinite() || !lensAmountPx.isFinite() || !centerBias.isFinite() || !dispersion.isFinite()) return
    if (lensHeightPx <= 0.5f || abs(lensAmountPx) <= 0.01f) return

    if (padding > 0f) {
        padding = (padding - abs(lensHeightPx)).coerceAtLeast(0f)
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

    runCatching {
        val shader = android.graphics.RuntimeShader(HIG_LENS_SHADER_SOURCE).apply {
            setFloatUniform("size", size.width, size.height)
            setFloatUniform("offset", -padding, -padding)
            setFloatUniform("cornerRadii", cornerRadii)
            setFloatUniform("lens", lensHeightPx, lensAmountPx, centerBias)
            setFloatUniform("dispersion", dispersion.coerceIn(0f, 2f))
        }
        effect(
            android.graphics.RenderEffect
                .createRuntimeShaderEffect(shader, "content")
                .asComposeRenderEffect()
        )
    }
}
