/*
 * Rendering half of the selection pill.
 *
 * The motion half (spring / lift / squash / hand-off) is in GlassPillMotion.kt.
 */
package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.LocalLiquidGlassConfig
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.glass.GlassStyle as HazeGlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import kotlin.math.roundToInt

/** How much taller than the bar the pill stands while it is lifted. */
internal val PILL_GROW_HEIGHT = 9.dp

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
    val tintColor = config.selectionPillColor.copy(alpha = config.selectionPillOpacity.coerceIn(0f, 1f))
    val isLiquid = config.glassStyle == GlassStyle.LIQUID

    val isLightMode = !isAppInDarkMode() && !isAppInAmoledMode()
    val shape = remember { RoundedCornerShape(percent = 50) }
    val liftAmount = motion.lift.coerceIn(0f, 1f)
    val isLiftedLens = liftAmount > 0.05f
    val restingTint = tintColor.copy(alpha = (tintColor.alpha * (1f - liftAmount)).coerceIn(0f, 1f))

    val hazeState = LocalAppGlassHazeState.current
    val canRenderRealGlass = com.example.ui.theme.isRealGlassActive() &&
        isGlassSupported() &&
        hazeState != null
    val lensGlassStyle = remember(shape) {
        HazeGlassStyle.clear.then {
            this.shape(shape)
        }
    }

    Box(
        modifier
            .graphicsLayer {
                scaleX = motion.squashScaleX
                scaleY = motion.squashScaleY
            }
            .then(
                if (isLiftedLens && isLiquid && canRenderRealGlass && hazeState != null) {
                    Modifier
                        .shadow(
                            elevation = (6f * liftAmount).dp,
                            shape = shape,
                            clip = false,
                            ambientColor = Color.Black.copy(alpha = (0.10f * liftAmount).coerceIn(0f, 0.10f)),
                            spotColor = Color.Black.copy(alpha = (0.10f * liftAmount).coerceIn(0f, 0.10f))
                        )
                        .hazeGlass(
                            input = HazeInput.Sources(hazeState),
                            style = lensGlassStyle
                        )
                } else {
                    Modifier.background(color = restingTint, shape = shape)
                }
            ),
    )
}
