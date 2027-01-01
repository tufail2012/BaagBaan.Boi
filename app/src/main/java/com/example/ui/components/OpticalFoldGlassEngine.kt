package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import dev.chrisbanes.haze.glass.GlassReducedMotionPolicy
import dev.chrisbanes.haze.glass.GlassStyle as HazeGlassStyle
import dev.chrisbanes.haze.glass.OpticalSizePoint
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.RefractionProfile
import dev.chrisbanes.haze.glass.hazeGlass

/**
 * Tracks whether the current composition is already rendered inside a glass overlay
 * (such as a [LiquidGlassBottomSheet] or [MorphDialog] body) so child surfaces do not
 * nest a second `hazeGlass` RuntimeShader pass inside the overlay.
 */
val LocalInsideGlassOverlay = compositionLocalOf { false }

@Composable
internal fun isLightDarkGlassEdgeActive(isDark: Boolean, isAmoled: Boolean): Boolean =
    !isDark && !isAmoled &&
        LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        LocalLiquidGlassConfig.current.ios27DarkEdgesEnabled

internal fun lightDarkGlassEdgeBrush(): Brush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF0F172A).copy(alpha = 0.09f),
        Color(0xFF0F172A).copy(alpha = 0.05f),
        Color(0xFF0F172A).copy(alpha = 0.12f)
    )
)

internal enum class GlassRimStyle {
    Lit,
    Flat,
    LitOver,
    Ambient
}

internal fun DrawScope.drawGlassRimStroke(
    shape: CornerBasedShape,
    style: GlassRimStyle,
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
            GlassRimStyle.Lit -> {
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

            GlassRimStyle.LitOver -> {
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

            GlassRimStyle.Flat -> {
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

            GlassRimStyle.Ambient -> {
                drawOutline(
                    outline = outline,
                    color = Color.White.copy(alpha = clampedAlpha),
                    style = Stroke(width = strokePx)
                )
            }
        }
    }
}

private data class OpticalFoldPreset(
    val tintColor: Color,
    val tintAlpha: Float
)

private fun resolveOpticalFoldPreset(
    area: LiquidGlassArea,
    isMenu: Boolean,
    isSheet: Boolean,
    isDark: Boolean
): OpticalFoldPreset = when {
    isSheet -> OpticalFoldPreset(
        tintColor = if (isDark) Color.Black else Color.White,
        tintAlpha = if (isDark) 0.30f else 0.44f
    )
    isMenu || area == LiquidGlassArea.MENUS_AND_DIALOGS -> OpticalFoldPreset(
        tintColor = if (isDark) Color.Black else Color.White,
        tintAlpha = if (isDark) 0.44f else 0.56f
    )
    area == LiquidGlassArea.NAV_AND_HEADER -> OpticalFoldPreset(
        tintColor = if (isDark) Color.Black else Color.White,
        tintAlpha = if (isDark) 0.14f else 0.24f
    )
    else -> OpticalFoldPreset(
        tintColor = if (isDark) Color.Black else Color.White,
        tintAlpha = if (isDark) 0.16f else 0.28f
    )
}

/**
 * Central Liquid Glass adapter powered by Haze 2.2.0 `Modifier.hazeGlass`.
 * Scrolling cards/forms/inputs render in-place so text stays razor-sharp and
 * pager/tab animations stay locked inside their containers.
 */
@Composable
internal fun Modifier.opticalFoldLiquidGlass(
    shape: CornerBasedShape,
    config: LiquidGlassConfig = LocalLiquidGlassConfig.current,
    isMenu: Boolean = false,
    area: LiquidGlassArea = if (isMenu) LiquidGlassArea.MENUS_AND_DIALOGS else LiquidGlassArea.NAV_AND_HEADER,
    isSheet: Boolean = false,
    allowOverlayGlass: Boolean = true,
    touchState: OpticalTouchState? = null,
    fuseNeighbor: OpticalFuseNeighbor? = null,
    asCardSurface: Boolean = false
): Modifier {
    val isDarkOrAmoled = isAppInDarkMode() || isAppInAmoledMode()
    val isLightMode = !isDarkOrAmoled
    val lightDarkEdgesActive = isLightMode &&
        com.example.ui.theme.isRealGlassActive() &&
        config.ios27DarkEdgesEnabled

    val activeHazeState = LocalAppGlassHazeState.current
    val isInSeparateDialogWindow = (LocalView.current.parent as? DialogWindowProvider) != null
    val insideGlassOverlay = LocalInsideGlassOverlay.current
    val useHazeGlass = com.example.ui.theme.isRealGlassActive() &&
        isGlassSupported() &&
        activeHazeState != null &&
        !isInSeparateDialogWindow &&
        !insideGlassOverlay

    if (useHazeGlass) {
        val clarity = config.glassClarity.coerceIn(-1f, 1f)
        val isAmoled = isAppInAmoledMode()
        val isCardOrForm = !isSheet && !isMenu && (
            asCardSurface ||
                area == LiquidGlassArea.RECORDS_AND_CARDS ||
                area == LiquidGlassArea.NEW_ENTRY_FORMS ||
                area == LiquidGlassArea.DASHBOARD_AND_TOOLS
            )
        val effectiveTintAlpha = when {
            clarity < 0f -> {
                val frostT = -clarity
                (config.surfaceOpacity + frostT * 0.36f).coerceIn(0f, 0.72f)
            }
            clarity > 0f -> {
                val clearFactor = (1f - clarity * 0.78f).coerceIn(0.18f, 1f)
                (config.surfaceOpacity * clearFactor).coerceIn(0f, 0.85f)
            }
            else -> config.surfaceOpacity.coerceIn(0f, 0.85f)
        }
        val hasExplicitCustomTint = com.example.ui.theme.LiquidGlassSettings.surfaceTintColor != 0 &&
            config.surfaceTintColor != Color.Unspecified &&
            config.surfaceTintColor.alpha > 0f &&
            effectiveTintAlpha > 0.01f
        val isInteractiveArea = !isSheet && (
            area == LiquidGlassArea.NAV_AND_HEADER ||
                area == LiquidGlassArea.CONTROLS_AND_SLIDERS
            )
        val context = LocalContext.current
        val animationsEnabled = DisplayPreferences.animationsEnabled
        val isReducedMotion = IosMotion.isReducedMotion(context)
        val enablePressedInteraction = isInteractiveArea && animationsEnabled && !isReducedMotion
        val customTintColor = config.surfaceTintColor

        val themeContainer = MaterialTheme.colorScheme.surfaceContainerHigh
        val themePrimaryTint = MaterialTheme.colorScheme.primaryContainer
        val themePrimary = MaterialTheme.colorScheme.primary
        val uiColoredBase = remember(themeContainer, themePrimaryTint, themePrimary, isDarkOrAmoled) {
            androidx.compose.ui.graphics.lerp(
                androidx.compose.ui.graphics.lerp(
                    themeContainer,
                    themePrimaryTint,
                    if (isDarkOrAmoled) 0.42f else 0.34f
                ),
                themePrimary,
                if (isDarkOrAmoled) 0.22f else 0.14f
            )
        }

        if (isSheet) {
            val sheetBaseTint = if (isDarkOrAmoled) {
                if (isAmoled) Color(0xFF0E1016) else themeContainer
            } else {
                Color.White
            }
            val sheetSurfaceTint = if (isDarkOrAmoled) {
                sheetBaseTint.copy(alpha = if (isAmoled) 0.46f else 0.38f)
            } else {
                androidx.compose.ui.graphics.lerp(Color.White, uiColoredBase, 0.14f).copy(alpha = 0.34f)
            }
            val sheetBlurStyle = remember(sheetSurfaceTint) {
                HazeBlurStyle {
                    backgroundColor(Color.Transparent)
                    blurRadius(12.dp)
                    colorEffects(listOf(HazeColorEffect.tint(sheetSurfaceTint)))
                    noiseFactor(0.03f)
                }
            }
            val sheetSheenBrush = remember(isDarkOrAmoled) {
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.48f),
                    0.32f to Color.Transparent,
                    1f to Color.White.copy(alpha = if (isDarkOrAmoled) 0.05f else 0.14f)
                )
            }
            val sheetEdgeBorder = if (lightDarkEdgesActive) {
                Modifier.border(width = 1.25.dp, brush = lightDarkGlassEdgeBrush(), shape = shape)
            } else {
                Modifier.border(
                    width = 1.25.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (isDarkOrAmoled) 0.42f else 0.85f),
                            Color.White.copy(alpha = if (isDarkOrAmoled) 0.10f else 0.30f),
                            Color.White.copy(alpha = if (isDarkOrAmoled) 0.06f else 0.22f)
                        )
                    ),
                    shape = shape
                )
            }
            return this
                .clip(shape)
                .hazeBlur(
                    input = HazeInput.Sources(activeHazeState),
                    style = sheetBlurStyle
                )
                .background(sheetSheenBrush, shape)
                .then(sheetEdgeBorder)
        }

        val resolvedHazeGlassStyle = remember(
            shape,
            isSheet,
            isMenu,
            isCardOrForm,
            clarity,
            isDarkOrAmoled,
            isAmoled,
            lightDarkEdgesActive,
            hasExplicitCustomTint,
            customTintColor,
            effectiveTintAlpha,
            enablePressedInteraction,
            themeContainer,
            themePrimaryTint,
            themePrimary,
            uiColoredBase
        ) {
            val baseStyle = HazeGlassStyle.clear
            val isFloatingChrome = !isMenu && !isCardOrForm
            val resolvedTint = when {
                isMenu -> {
                    if (hasExplicitCustomTint) {
                        customTintColor.copy(alpha = (effectiveTintAlpha * 0.45f).coerceIn(0.06f, 0.18f))
                    } else if (isDarkOrAmoled) {
                        androidx.compose.ui.graphics.lerp(
                            if (isAmoled) Color(0xFF06070A) else Color(0xFF0D1017),
                            themePrimary,
                            0.08f
                        ).copy(alpha = if (isAmoled) 0.22f else 0.16f)
                    } else {
                        androidx.compose.ui.graphics.lerp(
                            Color.White,
                            themePrimaryTint,
                            0.06f
                        ).copy(alpha = 0.10f)
                    }
                }
                isCardOrForm -> {
                    if (hasExplicitCustomTint) {
                        customTintColor.copy(alpha = effectiveTintAlpha.coerceIn(0.06f, 0.26f))
                    } else if (isDarkOrAmoled) {
                        androidx.compose.ui.graphics.lerp(
                            if (isAmoled) Color(0xFF08090D) else Color(0xFF10131C),
                            themePrimary,
                            0.10f
                        ).copy(alpha = effectiveTintAlpha.coerceIn(0.14f, 0.32f))
                    } else {
                        androidx.compose.ui.graphics.lerp(
                            Color.White,
                            themePrimaryTint,
                            0.08f
                        ).copy(alpha = effectiveTintAlpha.coerceIn(0.24f, 0.38f))
                    }
                }
                else -> {
                    if (hasExplicitCustomTint) {
                        customTintColor.copy(alpha = (effectiveTintAlpha * 0.40f).coerceIn(0.06f, 0.22f))
                    } else if (isDarkOrAmoled) {
                        androidx.compose.ui.graphics.lerp(
                            if (isAmoled) Color(0xFF06070A) else Color(0xFF0C0F16),
                            themePrimary,
                            0.08f
                        ).copy(alpha = effectiveTintAlpha.coerceIn(0.12f, 0.26f))
                    } else {
                        androidx.compose.ui.graphics.lerp(
                            Color.White,
                            themePrimaryTint,
                            0.06f
                        ).copy(alpha = (effectiveTintAlpha * 0.50f).coerceIn(0.08f, 0.16f))
                    }
                }
            }
            val resolvedEdgeOutlineColor = when {
                isDarkOrAmoled -> Color.White.copy(alpha = 0.14f)
                lightDarkEdgesActive -> Color(0xFF0F172A).copy(alpha = if (isFloatingChrome) 0.22f else 0.18f)
                else -> Color(0xFF0F172A).copy(alpha = 0.10f)
            }
            val resolvedEdgeOutlineWidth = 0.7.dp
            val resolvedEdgeOutlineTopBottomStrength = when {
                isDarkOrAmoled -> 0.35f
                lightDarkEdgesActive -> 0.35f
                else -> 0.25f
            }
            val resolvedFallbackColor = if (isDarkOrAmoled) Color(0xE60E1016) else Color(0xEBF5F7FA)

            baseStyle.then {
                when (val targetShape = shape) {
                    is RoundedCornerShape -> this.shape(targetShape)
                    is ContinuousRoundedCornerShape -> this.shape(targetShape)
                    else -> this.shape(
                        RoundedCornerShape(
                            targetShape.topStart,
                            targetShape.topEnd,
                            targetShape.bottomEnd,
                            targetShape.bottomStart
                        )
                    )
                }
                optics {
                    when {
                        isMenu -> copy(
                            depth = OpticalSizeValue.Responsive(
                                OpticalSizePoint(64.dp, 0.85f),
                                OpticalSizePoint(176.dp, 1f),
                                OpticalSizePoint(220.dp, 1f),
                            ),
                            blurRadius = OpticalSizeValue.Responsive(
                                OpticalSizePoint(64.dp, 2.2.dp),
                                OpticalSizePoint(176.dp, 3.0.dp),
                                OpticalSizePoint(220.dp, 3.5.dp),
                            ),
                            refractionStrength = 1.0f,
                            refractionDisplacement = 68.dp,
                            refractionProfile = RefractionProfile.Edge(30.dp),
                            refractionHeightFraction = 0.36f,
                            refractionFoldStrength = 0f,
                            refractionDetailIntensity = 0.85f,
                        )
                        isCardOrForm -> copy(
                            blurRadius = OpticalSizeValue.Fixed(if (isDarkOrAmoled) 2.5.dp else 6.dp),
                            refractionStrength = 0.72f,
                            refractionFoldStrength = 0f
                        )
                        else -> copy(
                            blurRadius = OpticalSizeValue.Fixed(1.25.dp),
                            refractionStrength = 0.95f,
                            refractionDisplacement = 64.dp,
                            refractionFoldStrength = 0f
                        )
                    }
                }
                backgroundColor(Color.Transparent)
                when {
                    isMenu -> {
                        whitePoint(if (isDarkOrAmoled) -0.14f else 0.08f)
                        contrast(if (isDarkOrAmoled) -0.18f else 0.04f)
                        chromaMultiplier(if (isDarkOrAmoled) 1.28f else 1.22f)
                        ambientResponse(if (isDarkOrAmoled) 0.14f else 0.16f)
                    }
                    isCardOrForm -> {
                        whitePoint(if (isDarkOrAmoled) -0.18f else 0.12f)
                        contrast(if (isDarkOrAmoled) -0.20f else 0.02f)
                        chromaMultiplier(if (isDarkOrAmoled) 1.12f else 1.15f)
                        ambientResponse(if (isDarkOrAmoled) 0.06f else 0.12f)
                    }
                    else -> {
                        whitePoint(if (isDarkOrAmoled) -0.16f else 0.10f)
                        contrast(if (isDarkOrAmoled) -0.22f else 0.06f)
                        chromaMultiplier(if (isDarkOrAmoled) 1.15f else 1.08f)
                        ambientResponse(if (isDarkOrAmoled) 0.07f else 0.12f)
                    }
                }
                chromaticAberrationStrength(
                    when {
                        isFloatingChrome -> 0.06f
                        isMenu -> 0.10f
                        else -> 0f
                    }
                )
                specularIntensity(
                    when {
                        isFloatingChrome -> if (isDarkOrAmoled) 0.36f else 0.52f
                        isMenu -> if (isDarkOrAmoled) 0.58f else 0.68f
                        else -> if (isDarkOrAmoled) 0.28f else 0.42f
                    }
                )
                tint(resolvedTint)
                when {
                    isMenu -> rimHighlight(
                        intensity = if (isDarkOrAmoled) 0.62f else 0.90f,
                        width = 1.35.dp,
                        sides = 0.60f
                    )
                    isCardOrForm -> rimHighlight(
                        intensity = if (isDarkOrAmoled) 0.22f else 0.58f,
                        width = 0.85.dp,
                        sides = 0.10f
                    )
                    else -> rimHighlight(
                        intensity = if (isDarkOrAmoled) 0.30f else 0.80f,
                        width = 1.0.dp,
                        sides = 0.15f
                    )
                }
                edgeOutline(
                    color = resolvedEdgeOutlineColor,
                    width = resolvedEdgeOutlineWidth,
                    topAndBottomStrength = resolvedEdgeOutlineTopBottomStrength
                )
                edgeShadow(Color.Black.copy(alpha = if (isDarkOrAmoled) 0.34f else 0.12f))
                fallbackColor(resolvedFallbackColor)
                if (enablePressedInteraction) {
                    pressed {
                        animate(
                            toSpec = IosMotion.GlassPressSpring,
                            fromSpec = IosMotion.GlassReleaseSpring
                        ) {
                            scale(1.04f)
                            lightingIntensity(0.85f)
                        }
                    }
                }
            }
        }
        return this
            .hazeGlass(
                input = HazeInput.Sources(activeHazeState),
                style = resolvedHazeGlassStyle,
                interactionReducedMotionPolicy = if (!animationsEnabled || isReducedMotion) {
                    GlassReducedMotionPolicy.Reduced
                } else {
                    GlassReducedMotionPolicy.Full
                }
            )
    }

    val preset = resolveOpticalFoldPreset(
        area = area,
        isMenu = isMenu,
        isSheet = isSheet,
        isDark = isDarkOrAmoled
    )
    val defaultOpacityRef = 0.25f
    val safeOpacity = config.surfaceOpacity.coerceIn(0f, 1f)
    val opacityRatio = (safeOpacity / defaultOpacityRef).coerceIn(0f, 3.5f)
    val styleAlphaFactor = when (config.glassStyle) {
        GlassStyle.LIQUID -> 1f
        GlassStyle.BLUR -> 1.35f
        GlassStyle.TRANSPARENT -> 0.50f
    }
    val effectiveTintAlpha = (preset.tintAlpha * opacityRatio * styleAlphaFactor).coerceIn(0f, 0.90f)
    val resolvedTintColor = if (config.surfaceTintColor != Color.Unspecified) {
        config.surfaceTintColor
    } else {
        preset.tintColor
    }

    val fallbackColor = resolvedTintColor.copy(alpha = effectiveTintAlpha.coerceIn(0f, 0.90f))
    val edgeBorder = if (lightDarkEdgesActive) {
        Modifier.border(width = 0.65.dp, brush = lightDarkGlassEdgeBrush(), shape = shape)
    } else {
        Modifier.border(
            width = 0.75.dp,
            color = Color.White.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.45f),
            shape = shape
        )
    }
    return this
        .clip(shape)
        .background(fallbackColor, shape)
        .then(edgeBorder)
}
