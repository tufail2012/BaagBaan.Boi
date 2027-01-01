/*
 * Rendering half of the selection pill.
 *
 * The motion half (spring / lift / squash / hand-off) is in GlassPillMotion.kt.
 */
package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.LocalLiquidGlassConfig
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.glass.GlassStyle as HazeGlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.hazeGlass
import kotlin.math.roundToInt

/** How much taller than the bar the pill stands while it is lifted. */
internal val PILL_GROW_HEIGHT = 6.dp

/**
 * Places a pill-sized child centred on [center] at [size], inside a parent it
 * matches the size of - so the pill can move and grow past that parent's
 * edges without ever changing its measured size.
 */
internal fun Modifier.pillPlacement(center: () -> Offset, size: () -> Size): Modifier =
    layout { measurable, constraints ->
        val s = size()
        val w = s.width.roundToInt().coerceAtLeast(1)
        val h = s.height.roundToInt().coerceAtLeast(1)
        val placeable = measurable.measure(Constraints.fixed(w, h))
        layout(constraints.minWidth, constraints.minHeight) {
            val c = center()
            placeable.place((c.x - w / 2f).roundToInt(), (c.y - h / 2f).roundToInt())
        }
    }

/**
 * Adapts an active accent color for vibrant legibility over the adaptive resting pill:
 * - Dark / AMOLED (soft-white pill): deepens very bright accents slightly.
 * - Light (soft-dark pill): lifts dark accents slightly so they glow vibrantly.
 */
internal fun adaptiveGlassPillAccent(
    accent: Color,
    isDarkOrAmoled: Boolean
): Color = if (isDarkOrAmoled) {
    if (accent.luminance() > 0.65f) lerp(accent, Color(0xFF0F172A), 0.24f) else accent
} else {
    if (accent.luminance() < 0.32f) lerp(accent, Color.White, 0.28f) else accent
}

/** The resting active pill: flat tint in the section's accent color, with no border, shadow, or gradient. */
@Composable
internal fun FlatSelectionPill(
    color: Color,
    modifier: Modifier,
    isGlassMode: Boolean = false,
) {
    val isDarkOrAmoled = isAppInDarkMode() || isAppInAmoledMode()
    val shape = remember { RoundedCornerShape(percent = 50) }
    val fillColor = if (isGlassMode) {
        val config = LocalLiquidGlassConfig.current
        config.selectionPillColor.copy(alpha = config.selectionPillOpacity.coerceIn(0f, 1f))
    } else {
        color.copy(alpha = if (isDarkOrAmoled) 0.26f else 0.18f)
    }

    Box(
        modifier.background(color = fillColor, shape = shape)
    )
}

/**
 * The lifted pill: a clear crystal iOS 26 magnifying lens over the tab bar that
 * refracts `barGlass` and the tab row with dynamic convex lens bending, light
 * optical blur (so icons & text labels stay razor-sharp), chromatic dispersion,
 * directional specular rim, and soft elevation while lifted (`lift > 0.05f`),
 * settling smoothly back to the clean resting pill at rest.
 */
@Composable
internal fun GlassSelectionPill(
    motion: GlassPillMotion,
    fillColor: Color,
    modifier: Modifier,
) {
    val config = LocalLiquidGlassConfig.current
    val isDarkOrAmoled = isAppInDarkMode() || isAppInAmoledMode()
    val effectivePillAlpha = config.selectionPillOpacity.coerceIn(0f, 1f).let { raw ->
        if (raw > 0.01f) raw.coerceAtLeast(if (isDarkOrAmoled) 0.14f else 0.11f) else raw
    }
    val tintColor = config.selectionPillColor.copy(alpha = effectivePillAlpha)
    val isLiquid = config.glassStyle == GlassStyle.LIQUID

    val shape = remember { RoundedCornerShape(percent = 50) }
    val liftAmount = motion.lift.coerceIn(0f, 1f)
    val isLiftedLens = liftAmount > 0.05f
    val restingTint = tintColor.copy(alpha = (tintColor.alpha * (1f - liftAmount)).coerceIn(0f, 1f))

    val hazeState = LocalAppGlassHazeState.current
    val canRenderRealGlass = com.example.ui.theme.isRealGlassActive() &&
        isGlassSupported() &&
        hazeState != null
    val lensGlassStyle = remember(shape, isDarkOrAmoled) {
        HazeGlassStyle.clear.then {
            this.shape(shape)
            optics {
                copy(
                    blurRadius = OpticalSizeValue.Fixed(0.dp),
                    refractionStrength = 0.95f,
                    refractionFoldStrength = 0f
                )
            }
            backgroundColor(Color.Transparent)
            tint(if (isDarkOrAmoled) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.22f))
            whitePoint(if (isDarkOrAmoled) 0.08f else 0.14f)
            contrast(0.08f)
            chromaMultiplier(1.06f)
            chromaticAberrationStrength(0.03f)
            specularIntensity(if (isDarkOrAmoled) 0.52f else 0.48f)
            rimHighlight(
                intensity = if (isDarkOrAmoled) 0.62f else 0.55f,
                width = 1.0.dp,
                sides = 0.35f
            )
            edgeOutline(
                color = if (isDarkOrAmoled) {
                    Color.White.copy(alpha = 0.36f)
                } else {
                    Color(0xFF0F172A).copy(alpha = 0.18f)
                },
                width = 0.75.dp,
                topAndBottomStrength = if (isDarkOrAmoled) 0.85f else 0.40f
            )
            edgeShadow(Color.Black.copy(alpha = if (isDarkOrAmoled) 0.24f else 0.12f))
        }
    }

    Box(
        modifier
            .graphicsLayer {
                scaleX = motion.squashScaleX
                scaleY = motion.squashScaleY
            }
    ) {
        if (restingTint.alpha > 0.005f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(color = restingTint, shape = shape)
            )
        }
        if (isLiquid && canRenderRealGlass && hazeState != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        alpha = (0.85f + 0.15f * liftAmount).coerceIn(0f, 1f)
                    }
                    .shadow(
                        elevation = (5f * liftAmount).dp,
                        shape = shape,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = (0.12f * liftAmount).coerceIn(0f, 0.12f)),
                        spotColor = Color.Black.copy(alpha = (0.12f * liftAmount).coerceIn(0f, 0.12f))
                    )
                    .hazeGlass(
                        input = HazeInput.Sources(hazeState),
                        style = lensGlassStyle
                    )
            )
        }
    }
}
