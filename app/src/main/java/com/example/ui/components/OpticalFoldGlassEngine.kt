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
        val isFloatingChrome = !isMenu && !isCardOrForm
        val areaBlurOverride = com.example.ui.theme.LiquidGlassScopePreferences.getAreaBlurOverrideDp(area)
        val rawGlobalBlur = config.blurRadius.coerceIn(0f, 24f)
        val defaultTierBlur = when {
            isMenu || area == LiquidGlassArea.NOTIFICATION_CENTER -> 1.5f
            isCardOrForm -> 1.25f
            else -> 1.0f
        }
        val globalScaledBlur = if (rawGlobalBlur <= 3.0f) {
            (rawGlobalBlur / 3.0f) * defaultTierBlur
        } else {
            defaultTierBlur + ((rawGlobalBlur - 3.0f) / 21.0f) * (24.0f - defaultTierBlur)
        }
        val baseBlurDp = if (areaBlurOverride >= 0f) areaBlurOverride.coerceIn(0f, 24f) else globalScaledBlur
        val adjustedBlurDp = when {
            clarity < 0f -> (baseBlurDp + (-clarity) * 10f).coerceIn(0f, 24f)
            clarity > 0f -> (baseBlurDp * (1f - clarity * 0.72f)).coerceAtLeast(if (baseBlurDp > 0f) 0.35f else 0f)
            else -> baseBlurDp
        }
        val resolvedBlurDp = adjustedBlurDp.dp

        val hasExplicitCustomTint = com.example.ui.theme.LiquidGlassSettings.surfaceTintColor != 0 &&
            config.surfaceTintColor != Color.Unspecified &&
            config.surfaceTintColor.alpha > 0f &&
            config.surfaceOpacity > 0.01f
        val hasCustomHighlightColor = com.example.ui.theme.LiquidGlassSettings.highlightColor != 0 &&
            config.highlightColor != Color.Unspecified &&
            config.highlightColor.alpha > 0f
        val customHighlightColor = config.highlightColor
        val customTintColor = config.surfaceTintColor
        val highlightScale = (config.highlightOpacity * 1.5f).coerceIn(0f, 1f)

        val isInteractiveArea = !isSheet && (
            area == LiquidGlassArea.NAV_AND_HEADER ||
                area == LiquidGlassArea.CONTROLS_AND_SLIDERS
            )
        val context = LocalContext.current
        val animationsEnabled = DisplayPreferences.animationsEnabled
        val isReducedMotion = IosMotion.isReducedMotion(context)
        val enablePressedInteraction = isInteractiveArea && animationsEnabled && !isReducedMotion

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

        val resolvedTint = when {
            hasExplicitCustomTint -> {
                val baseAlpha = (config.surfaceOpacity * 0.60f).coerceIn(0.02f, 0.60f)
                val frostExtra = if (clarity < 0f) (-clarity) * 0.24f else 0f
                customTintColor.copy(alpha = (baseAlpha + frostExtra).coerceIn(0.02f, 0.72f))
            }
            clarity < 0f || config.surfaceOpacity > 0.18f -> {
                val opacityExtra = ((config.surfaceOpacity - 0.18f) * 0.65f).coerceAtLeast(0f)
                val frostExtra = if (clarity < 0f) (-clarity) * 0.24f else 0f
                val baseMenuAlpha = if (isMenu && !isSheet) {
                    if (isDarkOrAmoled) (if (isAmoled) 0.10f else 0.06f) else 0.04f
                } else {
                    0f
                }
                val totalAlpha = (baseMenuAlpha + opacityExtra + frostExtra).coerceIn(0f, 0.65f)
                val neutralColor = if (isDarkOrAmoled) {
                    if (isAmoled) Color(0xFF0A0C12) else Color(0xFF141822)
                } else {
                    Color.White
                }
                neutralColor.copy(alpha = totalAlpha)
            }
            isMenu && !isSheet -> {
                if (isDarkOrAmoled) {
                    Color.Black.copy(alpha = if (isAmoled) 0.10f else 0.06f)
                } else {
                    Color.White.copy(alpha = 0.04f)
                }
            }
            else -> Color.Transparent
        }

        val resolvedEdgeOutlineColor = when {
            hasCustomHighlightColor -> customHighlightColor.copy(
                alpha = (config.highlightOpacity * if (isDarkOrAmoled) 0.70f else 0.90f).coerceIn(0.08f, 1f)
            )
            isDarkOrAmoled -> Color.White.copy(alpha = 0.14f)
            lightDarkEdgesActive -> Color(0xFF0F172A).copy(alpha = if (isFloatingChrome) 0.22f else 0.18f)
            else -> Color(0xFF0F172A).copy(alpha = 0.10f)
        }

        if (isSheet) {
            val sheetBlurDp = when {
                config.glassStyle == GlassStyle.TRANSPARENT -> 0.dp
                areaBlurOverride >= 0f -> resolvedBlurDp
                else -> adjustedBlurDp.coerceAtLeast(4f).dp
            }
            val sheetBaseTint = if (isDarkOrAmoled) {
                if (isAmoled) Color(0xFF0E1016) else themeContainer
            } else {
                Color.White
            }
            val sheetSurfaceTint = when {
                config.glassStyle == GlassStyle.TRANSPARENT -> Color.Transparent
                hasExplicitCustomTint -> {
                    val baseAlpha = (config.surfaceOpacity * 0.55f).coerceIn(0.02f, 0.55f)
                    val frostExtra = if (clarity < 0f) (-clarity) * 0.24f else 0f
                    customTintColor.copy(alpha = (baseAlpha + frostExtra).coerceIn(0.02f, 0.68f))
                }
                else -> {
                    val defaultSheetAlpha = if (isDarkOrAmoled) (if (isAmoled) 0.30f else 0.24f) else 0.18f
                    val opacityDelta = (config.surfaceOpacity - 0.18f) * 0.65f
                    val frostExtra = if (clarity < 0f) (-clarity) * 0.24f else 0f
                    val finalAlpha = (defaultSheetAlpha + opacityDelta + frostExtra).coerceIn(0.04f, 0.72f)
                    val tintColor = if (isDarkOrAmoled) {
                        sheetBaseTint
                    } else {
                        androidx.compose.ui.graphics.lerp(Color.White, uiColoredBase, 0.14f)
                    }
                    tintColor.copy(alpha = finalAlpha)
                }
            }
            val sheetBlurStyle = remember(
                sheetBlurDp,
                sheetSurfaceTint,
                clarity,
                config.surfaceOpacity,
                config.glassStyle,
                areaBlurOverride
            ) {
                HazeBlurStyle {
                    backgroundColor(Color.Transparent)
                    blurRadius(sheetBlurDp)
                    colorEffects(listOf(HazeColorEffect.tint(sheetSurfaceTint)))
                    noiseFactor(0.0f)
                }
            }
            val sheenBaseColor = if (hasCustomHighlightColor) customHighlightColor else Color.White
            val sheetSheenBrush = remember(isDarkOrAmoled, highlightScale, sheenBaseColor) {
                Brush.verticalGradient(
                    0f to sheenBaseColor.copy(alpha = (if (isDarkOrAmoled) 0.16f else 0.26f) * highlightScale),
                    0.32f to Color.Transparent,
                    1f to sheenBaseColor.copy(alpha = (if (isDarkOrAmoled) 0.05f else 0.14f) * highlightScale)
                )
            }
            val sheetEdgeBorder = when {
                hasCustomHighlightColor -> Modifier.border(
                    width = 1.25.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            customHighlightColor.copy(alpha = (config.highlightOpacity * 0.90f).coerceIn(0.10f, 1f)),
                            customHighlightColor.copy(alpha = (config.highlightOpacity * 0.30f).coerceIn(0.05f, 0.45f)),
                            customHighlightColor.copy(alpha = (config.highlightOpacity * 0.20f).coerceIn(0.04f, 0.35f))
                        )
                    ),
                    shape = shape
                )
                lightDarkEdgesActive -> Modifier.border(width = 1.25.dp, brush = lightDarkGlassEdgeBrush(), shape = shape)
                else -> Modifier.border(
                    width = 1.25.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = (if (isDarkOrAmoled) 0.42f else 0.85f) * highlightScale),
                            Color.White.copy(alpha = (if (isDarkOrAmoled) 0.10f else 0.30f) * highlightScale),
                            Color.White.copy(alpha = (if (isDarkOrAmoled) 0.06f else 0.22f) * highlightScale)
                        )
                    ),
                    shape = shape
                )
            }
            return this
                .clip(shape)
                .then(
                    if (config.glassStyle == GlassStyle.TRANSPARENT) {
                        Modifier.background(Color.Transparent, shape)
                    } else {
                        Modifier.hazeBlur(
                            input = HazeInput.Sources(activeHazeState),
                            style = sheetBlurStyle
                        )
                    }
                )
                .background(sheetSheenBrush, shape)
                .then(sheetEdgeBorder)
        }

        if (config.glassStyle == GlassStyle.TRANSPARENT) {
            val transparentRimColor = when {
                hasCustomHighlightColor -> customHighlightColor.copy(alpha = (config.highlightOpacity * 0.90f).coerceIn(0.10f, 0.95f))
                lightDarkEdgesActive -> Color(0xFF0F172A).copy(alpha = 0.20f)
                else -> Color.White.copy(alpha = (if (isDarkOrAmoled) 0.26f else 0.72f) * highlightScale.coerceAtLeast(0.25f))
            }
            val transparentBorder = if (lightDarkEdgesActive && !hasCustomHighlightColor) {
                Modifier.border(width = 0.75.dp, brush = lightDarkGlassEdgeBrush(), shape = shape)
            } else {
                Modifier.border(width = 0.75.dp, color = transparentRimColor, shape = shape)
            }
            return this
                .clip(shape)
                .background(Color.Transparent, shape)
                .then(transparentBorder)
        }

        if (config.glassStyle == GlassStyle.BLUR) {
            val blurModeStyle = remember(
                resolvedBlurDp,
                resolvedTint,
                clarity,
                config.surfaceOpacity,
                areaBlurOverride
            ) {
                HazeBlurStyle {
                    backgroundColor(Color.Transparent)
                    blurRadius(resolvedBlurDp)
                    colorEffects(listOf(HazeColorEffect.tint(resolvedTint)))
                    noiseFactor(0.0f)
                }
            }
            val blurBorder = if (lightDarkEdgesActive && !hasCustomHighlightColor) {
                Modifier.border(width = 0.85.dp, brush = lightDarkGlassEdgeBrush(), shape = shape)
            } else {
                Modifier.border(width = 0.85.dp, color = resolvedEdgeOutlineColor, shape = shape)
            }
            return this
                .clip(shape)
                .hazeBlur(
                    input = HazeInput.Sources(activeHazeState),
                    style = blurModeStyle
                )
                .then(blurBorder)
        }

        val resolvedHazeGlassStyle = remember(
            shape,
            area,
            isSheet,
            isMenu,
            isCardOrForm,
            isFloatingChrome,
            clarity,
            isDarkOrAmoled,
            isAmoled,
            lightDarkEdgesActive,
            hasExplicitCustomTint,
            customTintColor,
            hasCustomHighlightColor,
            customHighlightColor,
            resolvedEdgeOutlineColor,
            resolvedTint,
            resolvedBlurDp,
            areaBlurOverride,
            config.blurRadius,
            config.vibrancy,
            config.lensHeight,
            config.lensAmount,
            config.chromaticAberration,
            config.depthEffect,
            config.surfaceOpacity,
            config.highlightOpacity,
            config.glassStyle,
            enablePressedInteraction,
            themeContainer,
            themePrimaryTint,
            themePrimary,
            uiColoredBase
        ) {
            val baseStyle = HazeGlassStyle.clear
            val resolvedEdgeOutlineWidth = 0.7.dp
            val resolvedEdgeOutlineTopBottomStrength = when {
                isDarkOrAmoled -> 0.35f
                lightDarkEdgesActive -> 0.35f
                else -> 0.25f
            }
            val resolvedFallbackColor = if (isDarkOrAmoled) {
                Color.Black.copy(alpha = if (isAmoled) 0.12f else 0.10f)
            } else {
                Color.White.copy(alpha = 0.10f)
            }

            val chromaMult = (0.60f + config.vibrancy * 0.48f).coerceIn(0.60f, 1.56f)
            val lensHeightFrac = (0.12f + config.lensHeight * 0.65f).coerceIn(0.06f, 0.68f)
            val lensStrength = (config.lensAmount * 1.15f).coerceIn(0f, 1f)
            val lensDispDp = (config.lensAmount * 84f).coerceIn(0f, 88f).dp
            val depthVal = if (config.depthEffect) 1f else 0.30f
            val detailIntensity = if (config.depthEffect) 0.80f else 0f
            val caStrength = if (!config.chromaticAberration) {
                0f
            } else {
                when {
                    isMenu || area == LiquidGlassArea.NOTIFICATION_CENTER -> 0.08f
                    isFloatingChrome -> 0.06f
                    else -> 0.03f
                }
            }
            val specBase = when {
                isFloatingChrome || isMenu -> if (isDarkOrAmoled) 0.48f else 0.62f
                else -> if (isDarkOrAmoled) 0.38f else 0.52f
            }
            val resolvedSpecular = (specBase * highlightScale).coerceIn(0f, 1f)
            val rimBase = when {
                isMenu -> if (isDarkOrAmoled) 0.72f else 1.0f
                isCardOrForm -> if (isDarkOrAmoled) 0.48f else 0.85f
                else -> if (isDarkOrAmoled) 0.68f else 1.0f
            }
            val resolvedRimIntensity = (rimBase * highlightScale).coerceIn(0f, 1f)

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
                    copy(
                        depth = OpticalSizeValue.Fixed(depthVal),
                        blurRadius = OpticalSizeValue.Fixed(resolvedBlurDp),
                        refractionStrength = lensStrength,
                        refractionDisplacement = lensDispDp,
                        refractionProfile = RefractionProfile.Edge(if (isCardOrForm) 26.dp else 28.dp),
                        refractionHeightFraction = lensHeightFrac,
                        refractionFoldStrength = 0f,
                        refractionDetailIntensity = detailIntensity,
                    )
                }
                backgroundColor(Color.Transparent)
                whitePoint(
                    when {
                        isAmoled -> -0.10f
                        isDarkOrAmoled -> -0.06f
                        else -> 0.06f
                    }
                )
                contrast(
                    when {
                        isAmoled -> -0.14f
                        isDarkOrAmoled -> -0.10f
                        else -> 0.08f
                    }
                )
                chromaMultiplier(
                    if (isDarkOrAmoled) (chromaMult * 1.12f).coerceIn(0.60f, 1.56f) else chromaMult
                )
                ambientResponse(0.08f)
                specularExponent(18f)
                fresnelExponent(2.6f)
                edgeSoftness(1.dp)
                chromaticAberrationStrength(caStrength)
                specularIntensity(resolvedSpecular)
                tint(resolvedTint)
                when {
                    isMenu -> rimHighlight(
                        intensity = resolvedRimIntensity,
                        width = 1.1.dp,
                        sides = 0.35f
                    )
                    isCardOrForm -> rimHighlight(
                        intensity = resolvedRimIntensity,
                        width = 0.9.dp,
                        sides = 0.12f
                    )
                    else -> rimHighlight(
                        intensity = resolvedRimIntensity,
                        width = 1.dp,
                        sides = 0.18f
                    )
                }
                edgeOutline(
                    color = resolvedEdgeOutlineColor,
                    width = resolvedEdgeOutlineWidth,
                    topAndBottomStrength = resolvedEdgeOutlineTopBottomStrength
                )
                edgeShadow(
                    Color.Black.copy(
                        alpha = when {
                            isAmoled -> 0.34f
                            isDarkOrAmoled -> 0.28f
                            else -> 0.10f
                        }
                    )
                )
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

    if (com.example.ui.theme.isRealGlassActive() && activeHazeState == null) {
        logMissingHazeSource("opticalFoldLiquidGlass($area)")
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
    val effectiveTintAlpha = if (com.example.ui.theme.isRealGlassActive() && activeHazeState == null) {
        0f
    } else {
        (preset.tintAlpha * opacityRatio * styleAlphaFactor).coerceIn(0f, 0.12f)
    }
    val resolvedTintColor = if (config.surfaceTintColor != Color.Unspecified) {
        config.surfaceTintColor
    } else {
        preset.tintColor
    }

    val fallbackColor = if (effectiveTintAlpha <= 0f) {
        Color.Transparent
    } else {
        resolvedTintColor.copy(alpha = effectiveTintAlpha.coerceIn(0f, 0.12f))
    }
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
