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
import com.example.ui.components.backdrop.effects.effect
import com.example.ui.components.backdrop.isRuntimeShaderSupported
import com.example.ui.components.backdrop.shadow.Shadow
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LiquidGlassPreference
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
    val aberration: Float,
    val bevelDp: Float,
    val bevelPeak: Float,
    val specular: Float,
    val specularPow: Float,
    val counterLight: Float,
    val edgeLight: Float,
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
        formation = 0f,
        aberration = 0.07f,
        bevelDp = 1.5f,
        bevelPeak = 0.20f,
        specular = 0.20f,
        specularPow = 6f,
        counterLight = 1f,
        edgeLight = 0.8f,
        innerShadow = 0.04f,
        legibility = 0.6f,
        shadow = Shadow(
            radius = 24.dp,
            offset = DpOffset(0.dp, 4.dp),
            color = Color.Black.copy(alpha = 0.10f)
        )
    )
    // Menus & dialogs — exact GlassStyle.menu()
    isMenu || area == LiquidGlassArea.MENUS_AND_DIALOGS -> OpticalFoldPreset(
        tintColor = if (isDark) Color.Black else Color(0xFFF1F1F1),
        tintAlpha = 0.76f,
        lift = if (isDark) 48f / 255f else 0f,
        blurRadiusDp = 0f,
        backdropSigmaDp = 9.5f,
        formation = 0f,
        aberration = 0.07f,
        bevelDp = 1.0f,
        bevelPeak = 0f,
        specular = 0.15f,
        specularPow = 6f,
        counterLight = 1f,
        edgeLight = 1.5f,
        innerShadow = 0f,
        legibility = 0.6f,
        shadow = Shadow(
            radius = 24.dp,
            offset = DpOffset(0.dp, 4.dp),
            color = Color.Black.copy(alpha = 0.10f)
        )
    )
    // Toolbar / nav bar / header — exact GlassStyle.toolbar(dark, tintAmount = 50f)
    area == LiquidGlassArea.NAV_AND_HEADER -> OpticalFoldPreset(
        tintColor = if (isDark) Color.Black else Color.White,
        tintAlpha = if (isDark) 0.408f else 0.579f,
        lift = if (isDark) 35f / 255f else 0f,
        blurRadiusDp = 1.46f,
        backdropSigmaDp = 0f,
        formation = 0f,
        aberration = 0.07f,
        bevelDp = 1.33f,
        bevelPeak = 0.25f,
        specular = 0.25f,
        specularPow = 6f,
        counterLight = 1f,
        edgeLight = 0f,
        innerShadow = 0f,
        legibility = 0.6f,
        shadow = Shadow(
            radius = 13.dp,
            offset = DpOffset(0.dp, 10.dp),
            color = Color.Black.copy(alpha = 0.105f)
        )
    )
    // All other in-app glass surfaces (cards, chips, controls, pills) — exact GlassStyle.inApp(dark, tintAmount = 50f)
    else -> OpticalFoldPreset(
        tintColor = if (isDark) Color.Black else Color(0xFFF1F1F1),
        tintAlpha = if (isDark) 0.451f else 0.565f,
        lift = if (isDark) 35f / 255f else 0f,
        blurRadiusDp = 1.46f,
        backdropSigmaDp = 0f,
        formation = 0f,
        aberration = 0.07f,
        bevelDp = 1.33f,
        bevelPeak = 0.25f,
        specular = 0.25f,
        specularPow = 6f,
        counterLight = 1f,
        edgeLight = 0f,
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
 * Optical Fold Liquid Glass engine using built-in measured presets per surface role.
 *
 * Manual legacy sliders (`blurRadius`, `lensHeight`, `lensAmount`, `surfaceOpacity`,
 * `highlightOpacity`, `surfaceTintColor`, `vibrancy`, `glassStyle`) are intentionally
 * bypassed when this engine is active so calibrated optical fidelity applies out of the box.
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

    // API < 33 or environments without RuntimeShader support: graceful tinted fallback
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !isRuntimeShaderSupported()) {
        val fallbackColor = preset.tintColor.copy(alpha = preset.tintAlpha.coerceIn(0f, 0.90f))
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

    val blurPx = (with(density) { preset.blurRadiusDp.dp.toPx() } * captureScale)
        .let { if (it.isFinite()) it.coerceAtLeast(0f) else 0f }
    val backdropBlurRadiusPx = if (preset.backdropSigmaDp > 0f) {
        val sigmaPx = with(density) { preset.backdropSigmaDp.dp.toPx() } * captureScale
        ((sigmaPx - 0.5f) / 0.57735f).let { if (it.isFinite()) it.coerceAtLeast(0f) else 0f }
    } else {
        0f
    }
    val bevelPx = (with(density) { preset.bevelDp.dp.toPx() } * captureScale)
        .let { if (it.isFinite()) it.coerceAtLeast(0.5f) else 1f }
    val rimSoftPx = (0.75f * density.density * captureScale)
        .let { if (it.isFinite()) it.coerceAtLeast(0f) else 0f }

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            if (backdropBlurRadiusPx > 0.5f) {
                blur(radius = backdropBlurRadiusPx, edgeTreatment = TileMode.Clamp)
            }
            applyOpticalFoldEffect(
                shape = shape,
                preset = preset,
                captureScale = captureScale,
                blurPx = blurPx,
                bevelPx = bevelPx,
                rimSoftPx = rimSoftPx,
                edgeShadow = if (lightDarkEdgesActive) 0.10f else 0f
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
    edgeShadow: Float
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
    val refractBandPx = (0.6f * maxCornerRadiusPx).let { if (it.isFinite()) it.coerceAtLeast(0f) else 0f }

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
            setFloatUniform("uFormation", preset.formation)
            setFloatUniform("uAberration", preset.aberration)
            setFloatUniform("uBlur", blurPx)
            setFloatUniform("uRimSoft", rimSoftPx)
            setFloatUniform(
                "uTint",
                preset.tintColor.red,
                preset.tintColor.green,
                preset.tintColor.blue,
                preset.tintAlpha
            )
            setFloatUniform("uLift", preset.lift)
            setFloatUniform("uLegibility", preset.legibility)
            setFloatUniform("uBevel", bevelPx)
            setFloatUniform("uBevelPeak", preset.bevelPeak)
            setFloatUniform("uLight", lightX / lightLen, lightY / lightLen)
            setFloatUniform("uSpecular", preset.specular)
            setFloatUniform("uSpecularPow", preset.specularPow)
            setFloatUniform("uCounterLight", preset.counterLight)
            setFloatUniform("uEdgeLight", preset.edgeLight)
            setFloatUniform("uHiChroma", 0f)
            setFloatUniform("uEdgeShadow", edgeShadow)
            setFloatUniform("uInnerShadow", preset.innerShadow)
        }
        effect(
            android.graphics.RenderEffect
                .createRuntimeShaderEffect(shader, "content")
                .asComposeRenderEffect()
        )
    }
}
