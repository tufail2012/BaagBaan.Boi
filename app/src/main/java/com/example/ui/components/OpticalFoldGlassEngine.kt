// Optical Fold Liquid Glass engine adapted from the Apache-2.0 measured optical model
// (GlassMaterial, GlassStyle) running over the shared non-cyclic drawBackdrop pipeline.
package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.BackdropEffectScope
import com.example.ui.components.backdrop.drawBackdrop
import com.example.ui.components.backdrop.effects.blur
import com.example.ui.components.backdrop.effects.colorControls
import com.example.ui.components.backdrop.effects.effect
import com.example.ui.components.backdrop.isRuntimeShaderSupported
import com.example.ui.components.backdrop.shadow.Shadow
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassSettings
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import kotlin.math.hypot

private data class OpticalFoldPreset(
    val tintColor: Color,
    val tintAlpha: Float,
    val lift: Float,
    val blurRadiusDp: Float,
    val backdropSigmaDp: Float,
    val formation: Float,
    val edgeFold: Float,
    val aberration: Float,
    val bevelDp: Float,
    val bevelPeak: Float,
    val specular: Float,
    val specularPow: Float,
    val counterLight: Float,
    val edgeLight: Float,
    val hiChroma: Float,
    val innerShadow: Float,
    val legibility: Float,
    val shadow: Shadow
)

private fun resolveOpticalFoldPreset(
    area: LiquidGlassArea,
    isMenu: Boolean,
    isSheet: Boolean,
    isDark: Boolean
): OpticalFoldPreset = when {
    // Bottom sheets
    isSheet -> OpticalFoldPreset(
        tintColor = if (isDark) Color.Black else Color(0xFFF1F1F1),
        tintAlpha = if (isDark) 0.54f else 0.62f,
        lift = if (isDark) 35f / 255f else 0f,
        blurRadiusDp = 1.46f,
        backdropSigmaDp = 6.0f,
        formation = 0.25f,
        edgeFold = 0.35f,
        aberration = 0.07f,
        bevelDp = 1.5f,
        bevelPeak = 0.20f,
        specular = 0.22f,
        specularPow = 6f,
        counterLight = 1f,
        edgeLight = 0.8f,
        hiChroma = 0.45f,
        innerShadow = 0.04f,
        legibility = 0.6f,
        shadow = Shadow(
            radius = 24.dp,
            offset = DpOffset(0.dp, 4.dp),
            color = Color.Black.copy(alpha = 0.10f)
        )
    )
    // Menus & dialogs — exact GlassStyle.menu() base with calibrated edge fold
    isMenu || area == LiquidGlassArea.MENUS_AND_DIALOGS -> OpticalFoldPreset(
        tintColor = if (isDark) Color.Black else Color(0xFFF1F1F1),
        tintAlpha = 0.76f,
        lift = if (isDark) 48f / 255f else 0f,
        blurRadiusDp = 0f,
        backdropSigmaDp = 9.5f,
        formation = 0.20f,
        edgeFold = 0.25f,
        aberration = 0.07f,
        bevelDp = 1.0f,
        bevelPeak = 0f,
        specular = 0.18f,
        specularPow = 6f,
        counterLight = 1f,
        edgeLight = 1.5f,
        hiChroma = 0.40f,
        innerShadow = 0f,
        legibility = 0.6f,
        shadow = Shadow(
            radius = 24.dp,
            offset = DpOffset(0.dp, 4.dp),
            color = Color.Black.copy(alpha = 0.10f)
        )
    )
    // Toolbar / nav bar / header — measured tint/lift with visible edge-folding refraction
    area == LiquidGlassArea.NAV_AND_HEADER -> OpticalFoldPreset(
        tintColor = if (isDark) Color.Black else Color.White,
        tintAlpha = if (isDark) 0.408f else 0.579f,
        lift = if (isDark) 35f / 255f else 0f,
        blurRadiusDp = 1.46f,
        backdropSigmaDp = 0f,
        formation = 0.35f,
        edgeFold = 0.55f,
        aberration = 0.07f,
        bevelDp = 1.33f,
        bevelPeak = 0.25f,
        specular = 0.28f,
        specularPow = 6f,
        counterLight = 1f,
        edgeLight = 0.45f,
        hiChroma = 0.55f,
        innerShadow = 0f,
        legibility = 0.6f,
        shadow = Shadow(
            radius = 13.dp,
            offset = DpOffset(0.dp, 10.dp),
            color = Color.Black.copy(alpha = 0.105f)
        )
    )
    // All other in-app glass surfaces (cards, chips, controls, pills)
    else -> OpticalFoldPreset(
        tintColor = if (isDark) Color.Black else Color(0xFFF1F1F1),
        tintAlpha = if (isDark) 0.451f else 0.565f,
        lift = if (isDark) 35f / 255f else 0f,
        blurRadiusDp = 1.46f,
        backdropSigmaDp = 0f,
        formation = 0.25f,
        edgeFold = 0.35f,
        aberration = 0.07f,
        bevelDp = 1.33f,
        bevelPeak = 0.25f,
        specular = 0.25f,
        specularPow = 6f,
        counterLight = 1f,
        edgeLight = 0.35f,
        hiChroma = 0.50f,
        innerShadow = 0f,
        legibility = 0.6f,
        shadow = Shadow(
            radius = 12.dp,
            offset = DpOffset(0.dp, 4.dp),
            color = Color.Black.copy(alpha = 0.09f)
        )
    )
}

/**
 * Optical Fold Liquid Glass engine using calibrated edge-bending refraction, Oklab
 * perceptual rim highlights, and dark-mode luminance lift per surface role.
 *
 * Out-of-the-box calibrated presets apply cleanly at default (`1.0x`) slider positions,
 * and every [LiquidGlassConfig] setting adjusts the material live as a smooth relative
 * multiplier around those defaults.
 */
@Composable
fun Modifier.opticalFoldLiquidGlass(
    shape: CornerBasedShape,
    backdrop: Backdrop,
    config: LiquidGlassConfig = LocalLiquidGlassConfig.current,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER,
    isSheet: Boolean = false
): Modifier {
    val isDarkOrAmoled = isAppInDarkMode() || isAppInAmoledMode()
    val isLightMode = !isDarkOrAmoled
    val preset = resolveOpticalFoldPreset(
        area = area,
        isMenu = isMenu,
        isSheet = isSheet,
        isDark = isDarkOrAmoled
    )

    val lightDarkEdgesActive = isLightMode &&
        LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        config.ios27DarkEdgesEnabled

    // Smooth 1.0x-centered relative multipliers derived from LiquidGlassConfig
    val safeBlurRadius = if (config.blurRadius.isFinite()) config.blurRadius.coerceAtLeast(0f) else LiquidGlassSettings.DEFAULT_BLUR_RADIUS
    val blurRatio = (safeBlurRadius / LiquidGlassSettings.DEFAULT_BLUR_RADIUS)
        .let { if (it.isFinite()) it.coerceIn(0f, 3f) else 1f }

    val safeLensHeight = if (config.lensHeight.isFinite()) config.lensHeight else LiquidGlassSettings.DEFAULT_LENS_HEIGHT
    val lensBandRatio = (safeLensHeight / LiquidGlassSettings.DEFAULT_LENS_HEIGHT)
        .let { if (it.isFinite()) it.coerceIn(0f, 2.5f) else 1f }

    val safeLensAmount = if (config.lensAmount.isFinite()) config.lensAmount else LiquidGlassSettings.DEFAULT_LENS_AMOUNT
    val lensBendRatio = (safeLensAmount / LiquidGlassSettings.DEFAULT_LENS_AMOUNT)
        .let { if (it.isFinite()) it.coerceIn(0f, 2.5f) else 1f }
    val effectiveFormation = (preset.formation * lensBendRatio).coerceIn(0f, 1f)
    val effectiveEdgeFold = (preset.edgeFold * lensBendRatio).coerceIn(0f, 1.2f)

    val defaultOpacityRef = if (isDarkOrAmoled) {
        LiquidGlassSettings.DARK_SURFACE_OPACITY_RESET
    } else {
        LiquidGlassSettings.LIGHT_SURFACE_OPACITY_RESET
    }
    val safeOpacity = if (config.surfaceOpacity.isFinite()) config.surfaceOpacity else defaultOpacityRef
    val opacityRatio = (safeOpacity / defaultOpacityRef)
        .let { if (it.isFinite()) it.coerceIn(0f, 2.2f) else 1f }
    val styleAlphaFactor = if (config.glassStyle == GlassStyle.TRANSPARENT) 0.35f else 1f
    val effectiveTintAlpha = (preset.tintAlpha * opacityRatio * styleAlphaFactor).coerceIn(0.04f, 0.88f)

    val defaultHighlightRef = if (isDarkOrAmoled) {
        LiquidGlassSettings.DARK_HIGHLIGHT_OPACITY_RESET
    } else {
        LiquidGlassSettings.LIGHT_HIGHLIGHT_OPACITY_RESET
    }
    val safeHighlight = if (config.highlightOpacity.isFinite()) config.highlightOpacity else defaultHighlightRef
    val highlightRatio = (safeHighlight / defaultHighlightRef)
        .let { if (it.isFinite()) it.coerceIn(0f, 2.2f) else 1f }
    val effectiveSpecular = (preset.specular * highlightRatio).coerceIn(0f, 0.90f)

    val resolvedTintColor = if (LiquidGlassSettings.surfaceTintColor != 0) {
        config.surfaceTintColor
    } else {
        preset.tintColor
    }
    val effectiveAberration = if (config.chromaticAberration) preset.aberration else 0f
    val effectiveInnerShadow = if (config.depthEffect) maxOf(preset.innerShadow, 0.04f) else 0f

    // API < 33 or environments without RuntimeShader support: graceful tinted fallback
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !isRuntimeShaderSupported()) {
        val fallbackColor = resolvedTintColor.copy(alpha = effectiveTintAlpha.coerceIn(0f, 0.90f))
        val edgeBorder = if (lightDarkEdgesActive) {
            Modifier.border(width = 0.65.dp, brush = lightDarkGlassEdgeBrush(), shape = shape)
        } else {
            Modifier
        }
        return this
            .clip(shape)
            .background(fallbackColor, shape)
            .then(edgeBorder)
    }

    val density = LocalDensity.current
    val isCardsArea = area == LiquidGlassArea.RECORDS_AND_CARDS && !isSheet
    val captureScale = if (isCardsArea) 0.85f else 1.0f
    val exportedBackdrop = LocalNavGlassExport.current

    val maxBlurPx = with(density) { 16.dp.toPx() }
    val effectiveBlurPx = (with(density) { (preset.blurRadiusDp * blurRatio).dp.toPx() } * captureScale)
        .let { if (it.isFinite()) it.coerceIn(0f, maxBlurPx) else 0f }

    val effectiveBackdropBlurRadiusPx = when {
        config.glassStyle == GlassStyle.BLUR ->
            (with(density) { (safeBlurRadius * 0.8f).dp.toPx() } * captureScale)
                .let { if (it.isFinite()) it.coerceAtLeast(1f) else 1f }
        preset.backdropSigmaDp > 0f -> {
            val sigmaPx = with(density) { (preset.backdropSigmaDp * blurRatio).dp.toPx() } * captureScale
            ((sigmaPx - 0.5f) / 0.57735f).let { if (it.isFinite()) it.coerceAtLeast(0f) else 0f }
        }
        else -> 0f
    }

    val bevelPx = (with(density) { preset.bevelDp.dp.toPx() } * captureScale)
        .let { if (it.isFinite()) it.coerceAtLeast(0.5f) else 1f }
    val rimSoftPx = (0.75f * density.density * captureScale)
        .let { if (it.isFinite()) it.coerceAtLeast(0f) else 0f }
    val minRefractBandPx = with(density) { 9.dp.toPx() }
    val maxRefractBandPx = with(density) { 30.dp.toPx() }

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            if (config.vibrancy != 1f) {
                colorControls(saturation = config.backdropSaturation)
            }
            if (effectiveBackdropBlurRadiusPx > 0.5f) {
                blur(radius = effectiveBackdropBlurRadiusPx, edgeTreatment = TileMode.Clamp)
            }
            applyOpticalFoldEffect(
                shape = shape,
                preset = preset,
                captureScale = captureScale,
                blurPx = effectiveBlurPx,
                bevelPx = bevelPx,
                rimSoftPx = rimSoftPx,
                edgeShadow = if (lightDarkEdgesActive) 0.10f else 0f,
                refractEnabled = config.glassStyle != GlassStyle.BLUR,
                lensBandRatio = lensBandRatio,
                minRefractBandPx = minRefractBandPx,
                maxRefractBandPx = maxRefractBandPx,
                formation = effectiveFormation,
                edgeFold = effectiveEdgeFold,
                aberration = effectiveAberration,
                tintColor = resolvedTintColor,
                tintAlpha = effectiveTintAlpha,
                specular = effectiveSpecular,
                innerShadow = effectiveInnerShadow
            )
        },
        highlight = null,
        innerShadow = null,
        shadow = { preset.shadow },
        onDrawSurface = {
            if (lightDarkEdgesActive && size.width > 2f && size.height > 2f) {
                val strokePx = 0.65.dp.toPx()
                val insetPx = strokePx * 0.5f
                val insetSize = Size(
                    width = (size.width - strokePx).coerceAtLeast(0f),
                    height = (size.height - strokePx).coerceAtLeast(0f)
                )
                if (insetSize.width > 0f && insetSize.height > 0f) {
                    inset(left = insetPx, top = insetPx, right = insetPx, bottom = insetPx) {
                        val outline = shape.createOutline(insetSize, layoutDirection, this)
                        drawOutline(
                            outline = outline,
                            brush = lightDarkGlassEdgeBrush(),
                            style = Stroke(width = strokePx)
                        )
                    }
                }
            }
        },
        exportedBackdrop = if (isCardsArea) null else exportedBackdrop,
        backdropScale = captureScale
    )
}

private fun BackdropEffectScope.applyOpticalFoldEffect(
    shape: CornerBasedShape,
    preset: OpticalFoldPreset,
    captureScale: Float,
    blurPx: Float,
    bevelPx: Float,
    rimSoftPx: Float,
    edgeShadow: Float,
    refractEnabled: Boolean,
    lensBandRatio: Float,
    minRefractBandPx: Float,
    maxRefractBandPx: Float,
    formation: Float,
    edgeFold: Float,
    aberration: Float,
    tintColor: Color,
    tintAlpha: Float,
    specular: Float,
    innerShadow: Float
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

    val tl = (rawTl * captureScale).coerceIn(0f, maxRadius)
    val tr = (rawTr * captureScale).coerceIn(0f, maxRadius)
    val br = (rawBr * captureScale).coerceIn(0f, maxRadius)
    val bl = (rawBl * captureScale).coerceIn(0f, maxRadius)
    val maxCornerRadiusPx = maxOf(tl, tr, br, bl)
    val refractBandPx = if (refractEnabled) {
        ((0.6f * maxCornerRadiusPx).coerceIn(minRefractBandPx, maxRefractBandPx) * lensBandRatio)
            .let { if (it.isFinite()) it.coerceAtLeast(0f) else 0f }
    } else {
        0f
    }

    val lightX = -0.35f
    val lightY = -0.94f
    val lightLen = hypot(lightX.toDouble(), lightY.toDouble()).toFloat().coerceAtLeast(0.001f)

    // Always instantiate a fresh RuntimeShader per RenderEffect build for SDK 36 RenderThread safety.
    runCatching {
        val shader = android.graphics.RuntimeShader(OPTICAL_FOLD_SHADER_SOURCE).apply {
            setFloatUniform("uSize", size.width, size.height)
            setFloatUniform("uOffset", -padding, -padding)
            setFloatUniform("uRadii", tl, tr, br, bl)
            setFloatUniform("uRefractBand", refractBandPx)
            setFloatUniform("uFormation", formation)
            setFloatUniform("uEdgeFold", edgeFold)
            setFloatUniform("uAberration", aberration)
            setFloatUniform("uBlur", blurPx)
            setFloatUniform("uRimSoft", rimSoftPx)
            setFloatUniform("uTint", tintColor.red, tintColor.green, tintColor.blue, tintAlpha)
            setFloatUniform("uLift", preset.lift)
            setFloatUniform("uLegibility", preset.legibility)
            setFloatUniform("uBevel", bevelPx)
            setFloatUniform("uBevelPeak", preset.bevelPeak)
            setFloatUniform("uLight", lightX / lightLen, lightY / lightLen)
            setFloatUniform("uSpecular", specular)
            setFloatUniform("uSpecularPow", preset.specularPow)
            setFloatUniform("uCounterLight", preset.counterLight)
            setFloatUniform("uEdgeLight", preset.edgeLight)
            setFloatUniform("uHiChroma", preset.hiChroma)
            setFloatUniform("uEdgeShadow", edgeShadow)
            setFloatUniform("uInnerShadow", innerShadow)
        }
        effect(
            android.graphics.RenderEffect
                .createRuntimeShaderEffect(shader, "content")
                .asComposeRenderEffect()
        )
    }
}
