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
                sheetBaseTint.copy(alpha = if (isAmoled) 0.78f else 0.74f)
            } else {
                androidx.compose.ui.graphics.lerp(Color.White, uiColoredBase, 0.16f).copy(alpha = 0.78f)
            }
            val sheetBlurStyle = remember(sheetBaseTint, sheetSurfaceTint) {
                HazeBlurStyle {
                    backgroundColor(sheetBaseTint)
                    blurRadius(20.dp)
                    colorEffects(listOf(HazeColorEffect.tint(sheetSurfaceTint)))
                    noiseFactor(0.03f)
                }
            }
            val sheetEdgeBorder = if (lightDarkEdgesActive) {
                Modifier.border(width = 0.85.dp, brush = lightDarkGlassEdgeBrush(), shape = shape)
            } else {
                Modifier.border(
                    width = 0.85.dp,
                    color = Color.White.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.65f),
                    shape = shape
                )
            }
            return this
                .clip(shape)
                .hazeBlur(
                    input = HazeInput.Sources(activeHazeState),
                    style = sheetBlurStyle
                )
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
            themePrimary,
            uiColoredBase
        ) {
            val baseStyle = if (isSheet || isMenu) HazeGlassStyle.regular else HazeGlassStyle.clear
            val isFloatingChrome = !isSheet && !isMenu && !isCardOrForm
            val resolvedTint = when {
                isSheet -> {
                    androidx.compose.ui.graphics.lerp(
                        if (isDarkOrAmoled) (if (isAmoled) Color(0xFF0E1016) else themeContainer) else Color.White,
                        uiColoredBase,
                        0.24f
                    ).copy(alpha = if (isAmoled) 0.84f else 0.82f)
                }
                isMenu -> {
                    if (hasExplicitCustomTint) {
                        customTintColor.copy(alpha = (effectiveTintAlpha * 0.75f).coerceIn(0.10f, 0.26f))
                    } else {
                        when {
                            isAmoled -> androidx.compose.ui.graphics.lerp(
                                Color(0xFF0E1016),
                                uiColoredBase,
                                0.24f
                            ).copy(alpha = 0.26f)
                            isDarkOrAmoled -> uiColoredBase.copy(
                                alpha = (effectiveTintAlpha * 0.70f).coerceIn(0.10f, 0.22f)
                            )
                            else -> androidx.compose.ui.graphics.lerp(
                                Color.White,
                                uiColoredBase,
                                0.20f
                            ).copy(alpha = (effectiveTintAlpha * 0.55f).coerceIn(0.08f, 0.18f))
                        }
                    }
                }
                isCardOrForm -> {
                    if (hasExplicitCustomTint) {
                        customTintColor.copy(alpha = effectiveTintAlpha)
                    } else {
                        uiColoredBase.copy(alpha = effectiveTintAlpha.coerceIn(0.06f, 0.30f))
                    }
                }
                else -> {
                    if (hasExplicitCustomTint) {
                        customTintColor.copy(alpha = (effectiveTintAlpha * 0.45f).coerceIn(0.08f, 0.28f))
                    } else {
                        val navTintAlpha = if (isDarkOrAmoled) {
                            effectiveTintAlpha.coerceIn(0.06f, 0.24f)
                        } else {
                            (effectiveTintAlpha * 0.4f).coerceIn(0.02f, 0.07f)
                        }
                        uiColoredBase.copy(alpha = navTintAlpha)
                    }
                }
            }
            val resolvedEdgeOutlineColor = when {
                lightDarkEdgesActive -> when {
                    isFloatingChrome -> Color(0xFF0F172A).copy(alpha = 0.24f)
                    isMenu -> Color(0xFF0F172A).copy(alpha = 0.20f)
                    else -> Color(0xFF0F172A).copy(alpha = 0.16f)
                }
                isFloatingChrome -> if (isDarkOrAmoled) Color.White.copy(alpha = 0.32f) else themePrimary.copy(alpha = 0.26f)
                else -> if (isDarkOrAmoled) {
                    androidx.compose.ui.graphics.lerp(Color.White, themePrimary, 0.30f).copy(alpha = 0.34f)
                } else {
                    themePrimary.copy(alpha = 0.28f)
                }
            }
            val resolvedEdgeOutlineWidth = if (lightDarkEdgesActive || isFloatingChrome) 0.75.dp else 0.8.dp
            val resolvedEdgeOutlineTopBottomStrength = if (lightDarkEdgesActive) {
                when {
                    isFloatingChrome -> 0.35f
                    isMenu -> 0.45f
                    else -> 0.50f
                }
            } else {
                1f
            }
            val resolvedFallbackColor = if (isDarkOrAmoled) Color(0xE6161922) else Color(0xEBF5F7FA)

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
                        isSheet -> copy(
                            blurRadius = OpticalSizeValue.Fixed(26.dp),
                            refractionStrength = 0.25f,
                            refractionFoldStrength = 0f
                        )
                        isMenu -> copy(
                            depth = OpticalSizeValue.Responsive(
                                OpticalSizePoint(64.dp, 0.72f),
                                OpticalSizePoint(176.dp, 1f),
                                OpticalSizePoint(220.dp, 1f),
                            ),
                            blurRadius = OpticalSizeValue.Responsive(
                                OpticalSizePoint(64.dp, 14.dp),
                                OpticalSizePoint(176.dp, 18.dp),
                                OpticalSizePoint(220.dp, 20.dp),
                            ),
                            refractionStrength = 0.76f,
                            refractionDisplacement = 48.dp,
                            refractionProfile = RefractionProfile.Edge(22.dp),
                            refractionHeightFraction = 0.20f,
                            refractionFoldStrength = 0f,
                            refractionDetailIntensity = 0f,
                        )
                        isCardOrForm -> copy(
                            blurRadius = OpticalSizeValue.Fixed(1.5.dp),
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
                        whitePoint(if (isDarkOrAmoled) -0.14f else 0.18f)
                        contrast(if (isDarkOrAmoled) -0.14f else 0.02f)
                        chromaMultiplier(if (isDarkOrAmoled) 1.25f else 1.22f)
                    }
                    !isSheet -> {
                        whitePoint(if (isDarkOrAmoled) 0f else -0.02f)
                        contrast(if (isFloatingChrome) 0.08f else 0.06f)
                        chromaMultiplier(if (isFloatingChrome) 1.08f else 1.0f)
                    }
                }
                chromaticAberrationStrength(
                    when {
                        isFloatingChrome -> 0.06f
                        isMenu -> 0.03f
                        isCardOrForm -> 0.0f
                        else -> 0f
                    }
                )
                specularIntensity(
                    when {
                        isFloatingChrome -> if (isDarkOrAmoled) 0.55f else 0.42f
                        isSheet -> if (isDarkOrAmoled) 0.62f else 0.56f
                        isMenu -> if (isDarkOrAmoled) 0.40f else 0.42f
                        else -> if (isDarkOrAmoled) 0.42f else 0.36f
                    }
                )
                tint(resolvedTint)
                when {
                    isSheet -> rimHighlight(
                        intensity = if (isDarkOrAmoled) 0.85f else 0.75f,
                        width = 1.25.dp,
                        sides = 0.75f
                    )
                    isMenu -> rimHighlight(
                        intensity = if (isDarkOrAmoled) 0.42f else 0.55f,
                        width = 1.0.dp,
                        sides = 0.25f
                    )
                    isCardOrForm -> rimHighlight(
                        intensity = if (isDarkOrAmoled) 0.50f else 0.45f,
                        width = 0.8.dp,
                        sides = 0.25f
                    )
                    else -> rimHighlight(
                        intensity = if (isDarkOrAmoled) 0.75f else 0.55f,
                        width = 1.2.dp,
                        sides = 0.25f
                    )
                }
                edgeOutline(
                    color = resolvedEdgeOutlineColor,
                    width = resolvedEdgeOutlineWidth,
                    topAndBottomStrength = resolvedEdgeOutlineTopBottomStrength
                )
                if (isMenu) {
                    edgeShadow(Color.Black.copy(alpha = if (isDarkOrAmoled) 0.30f else 0.14f))
                }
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
