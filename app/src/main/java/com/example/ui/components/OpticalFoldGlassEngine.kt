package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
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
import com.wexpa.liquidglass.Glass as WexpaGlass
import com.wexpa.liquidglass.GlassInteraction
import com.wexpa.liquidglass.glassEffect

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
 * Central Liquid Glass adapter powered by `com.wexpa.liquidglass.glassEffect`.
 * Separate-window popup menus (`isMenu == true`) use a safe frosted surface so they
 * never lose their `LiquidGlassTheme` host across Android windows.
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
    fuseNeighbor: OpticalFuseNeighbor? = null
): Modifier {
    val isDarkOrAmoled = isAppInDarkMode() || isAppInAmoledMode()
    val isLightMode = !isDarkOrAmoled
    val lightDarkEdgesActive = isLightMode &&
        LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        config.ios27DarkEdgesEnabled

    val useWexpaGlass = LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        !isMenu &&
        isGlassSupported()

    if (useWexpaGlass) {
        // Scrolling cards, form sections, and input fields MUST render in-place (never hoisted
        // into LiquidGlassTheme's root overlay) so input text stays razor-sharp and pager/tab
        // animations stay locked cleanly inside their own containers.
        val useInPlaceSurface = !isSheet && (
            !allowOverlayGlass ||
                area == LiquidGlassArea.RECORDS_AND_CARDS ||
                area == LiquidGlassArea.NEW_ENTRY_FORMS ||
                area == LiquidGlassArea.DASHBOARD_AND_TOOLS
            )
        if (useInPlaceSurface) {
            val isAmoled = isAppInAmoledMode()
            val clarity = config.glassClarity.coerceIn(-1f, 1f)
            val baseCardColor = if (isDarkOrAmoled) Color(0xFF161A22) else Color.White
            val baseCardAlpha = when {
                isAmoled -> 0.78f
                isDarkOrAmoled -> 0.72f
                else -> 0.84f
            }
            val clarityAdjustedAlpha = when {
                clarity < 0f -> (baseCardAlpha + (-clarity) * 0.14f).coerceIn(0.45f, 0.94f)
                clarity > 0f -> (baseCardAlpha * (1f - clarity * 0.34f)).coerceIn(0.42f, 0.92f)
                else -> baseCardAlpha
            }
            val hasCustomCardTint = com.example.ui.theme.LiquidGlassSettings.surfaceTintColor != 0 &&
                config.surfaceTintColor != Color.Unspecified &&
                config.surfaceTintColor.alpha > 0f &&
                config.surfaceOpacity > 0.01f
            val cardSurfaceColor = if (hasCustomCardTint) {
                androidx.compose.ui.graphics.lerp(
                    baseCardColor,
                    config.surfaceTintColor.copy(alpha = 1f),
                    (config.surfaceOpacity * 0.25f).coerceIn(0f, 0.32f)
                ).copy(alpha = clarityAdjustedAlpha)
            } else {
                baseCardColor.copy(alpha = clarityAdjustedAlpha)
            }
            val cardRimBrush = when {
                isDarkOrAmoled -> Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.06f),
                        Color.White.copy(alpha = 0.12f)
                    )
                )
                lightDarkEdgesActive -> lightDarkGlassEdgeBrush()
                else -> Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.10f),
                        Color.Black.copy(alpha = 0.05f),
                        Color.Black.copy(alpha = 0.12f)
                    )
                )
            }
            return this
                .clip(shape)
                .background(cardSurfaceColor, shape)
                .border(width = 0.75.dp, brush = cardRimBrush, shape = shape)
        }

        val clarity = config.glassClarity.coerceIn(-1f, 1f)
        val useClearGlass = !isSheet && clarity >= 0.85f
        val baseGlass = if (useClearGlass) WexpaGlass.Clear else WexpaGlass.Regular
        val effectiveTintAlpha = when {
            clarity < 0f -> {
                // Frosted (-1f) -> Balanced (0f): boost tint veil smoothly for frosted readability
                val frostT = -clarity
                (config.surfaceOpacity + frostT * 0.36f).coerceIn(0f, 0.72f)
            }
            clarity > 0f -> {
                // Balanced (0f) -> Crystal Clear (+1f): reduce tint veil proportionally
                val clearFactor = (1f - clarity * 0.78f).coerceIn(0.18f, 1f)
                (config.surfaceOpacity * clearFactor).coerceIn(0f, 0.85f)
            }
            else -> config.surfaceOpacity.coerceIn(0f, 0.85f)
        }
        val hasExplicitCustomTint = com.example.ui.theme.LiquidGlassSettings.surfaceTintColor != 0 &&
            config.surfaceTintColor != Color.Unspecified &&
            config.surfaceTintColor.alpha > 0f &&
            effectiveTintAlpha > 0.01f
        val tintedGlass = if (hasExplicitCustomTint) {
            baseGlass.tint(config.surfaceTintColor.copy(alpha = effectiveTintAlpha))
        } else if (clarity < 0.90f) {
            val baseAlpha = if (isDarkOrAmoled) 0.08f else 0.36f
            val resolvedDefaultAlpha = if (isDarkOrAmoled) {
                when {
                    clarity < 0f -> (baseAlpha + (-clarity) * (0.22f - baseAlpha)).coerceIn(0.08f, 0.22f)
                    clarity > 0f -> (baseAlpha - clarity * (baseAlpha - 0.02f)).coerceIn(0.02f, 0.08f)
                    else -> baseAlpha
                }
            } else {
                when {
                    clarity < 0f -> (baseAlpha + (-clarity) * (0.62f - baseAlpha)).coerceIn(0.36f, 0.62f)
                    clarity > 0f -> (baseAlpha - clarity * (baseAlpha - 0.10f)).coerceIn(0.10f, 0.36f)
                    else -> baseAlpha
                }
            }
            baseGlass.tint(Color.White.copy(alpha = resolvedDefaultAlpha))
        } else {
            baseGlass
        }
        val isInteractiveArea = !isSheet && (
            area == LiquidGlassArea.NAV_AND_HEADER ||
                area == LiquidGlassArea.CONTROLS_AND_SLIDERS
            )
        val context = LocalContext.current
        val resolvedGlass = if (isInteractiveArea && DisplayPreferences.animationsEnabled) {
            if (IosMotion.isReducedMotion(context)) {
                tintedGlass.interactive(true, GlassInteraction.ReducedMotion)
            } else {
                tintedGlass.interactive()
            }
        } else {
            tintedGlass
        }
        val edgeBorder = if (lightDarkEdgesActive) {
            Modifier.border(width = 0.65.dp, brush = lightDarkGlassEdgeBrush(), shape = shape)
        } else {
            val rimBrush = if (isDarkOrAmoled) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.26f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color.Black.copy(alpha = 0.10f)
                    )
                )
            }
            Modifier.border(width = 0.85.dp, brush = rimBrush, shape = shape)
        }
        return this
            .glassEffect(resolvedGlass, shape)
            .then(edgeBorder)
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
