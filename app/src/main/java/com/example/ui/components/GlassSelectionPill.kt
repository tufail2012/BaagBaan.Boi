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
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.LayerBackdrop
import com.example.ui.components.backdrop.drawBackdrop
import com.example.ui.components.backdrop.effects.blur
import com.example.ui.components.backdrop.effects.lens
import com.example.ui.components.backdrop.highlight.Highlight
import com.example.ui.components.backdrop.highlight.HighlightStyle
import com.example.ui.components.backdrop.shadow.Shadow
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.LocalLiquidGlassConfig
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
    page: Backdrop,
    barGlass: LayerBackdrop,
    tabRow: LayerBackdrop,
    modifier: Modifier,
) {
    val config = LocalLiquidGlassConfig.current
    val tintColor = config.selectionPillColor.copy(alpha = config.selectionPillOpacity.coerceIn(0f, 1f))
    val isLiquid = config.glassStyle == GlassStyle.LIQUID

    val useHig = config.higGlassEngineEnabled
    val isLightMode = !isAppInDarkMode() && !isAppInAmoledMode()
    val shape = remember { RoundedCornerShape(percent = 50) }
    val liftAmount = motion.lift.coerceIn(0f, 1f)
    val isLiftedLens = liftAmount > 0.05f

    val backdrop = remember(page, barGlass, tabRow, tintColor, motion) {
        SelectionPillBackdrop(page, barGlass, tabRow) {
            val l = motion.lift.coerceIn(0f, 1f)
            tintColor.copy(alpha = tintColor.alpha * (1f - l))
        }
    }

    Box(
        modifier
            .graphicsLayer {
                scaleX = motion.squashScaleX
                scaleY = motion.squashScaleY
            }
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    if (isLiftedLens && isLiquid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val activeLift = motion.lift.coerceIn(0f, 1f)
                        if (useHig) {
                            applyHigLensEffect(
                                shape = shape,
                                captureScale = 1f,
                                lensHeightPx = (6.1.dp * activeLift).toPx(),
                                lensAmountPx = (-3.1.dp * activeLift).toPx(),
                                centerBias = 0f,
                                dispersion = 1.0f,
                            )
                        } else {
                            val blurPx = (1.5.dp * activeLift).toPx()
                            if (blurPx > 0.25f) {
                                blur(radius = blurPx, edgeTreatment = TileMode.Clamp)
                            }
                            lens(
                                refractionHeight = (14.dp * activeLift).toPx(),
                                refractionAmount = (28.dp * activeLift).toPx(),
                                depthEffect = true,
                                chromaticAberration = true,
                            )
                        }
                    }
                },
                highlight = if (isLiftedLens && isLiquid && !useHig) {
                    {
                        Highlight(
                            width = 1.dp,
                            alpha = (0.72f * motion.lift.coerceIn(0f, 1f)).coerceIn(0f, 1f),
                            style = HighlightStyle.Default(color = config.highlightColor)
                        )
                    }
                } else {
                    null
                },
                shadow = if (isLiftedLens && isLiquid) {
                    {
                        val activeLift = motion.lift.coerceIn(0f, 1f)
                        if (useHig) {
                            HIG_TAB_CHIP_SHADOW.copy(alpha = (0.10f * activeLift).coerceIn(0f, 0.10f))
                        } else {
                            PILL_SHADOW.copy(alpha = (0.34f * activeLift).coerceIn(0f, 0.34f))
                        }
                    }
                } else {
                    null
                },
                onDrawSurface = if (useHig && isLiftedLens && isLiquid) {
                    {
                        val activeLift = motion.lift.coerceIn(0f, 1f)
                        drawHigRimStroke(
                            shape = shape,
                            style = HigRimStyle.LitOver,
                            width = 1.25.dp,
                            alpha = (0.37f * activeLift).coerceIn(0f, 0.37f),
                            isLightSurface = isLightMode,
                        )
                    }
                } else {
                    null
                },
            ),
    )
}

private val PILL_SHADOW = Shadow(
    radius = 12.dp,
    offset = DpOffset(0.dp, 3.dp),
    color = Color.Black.copy(alpha = 0.34f),
)

private val HIG_TAB_CHIP_SHADOW = Shadow(
    radius = 6.dp,
    offset = DpOffset(0.dp, 5.dp),
    color = Color.Black.copy(alpha = 0.10f),
)

/**
 * What the pill refracts, bottom to top: the page, the bar's glass, the
 * selection fill, and the tab row.
 */
private class SelectionPillBackdrop(
    private val page: Backdrop,
    private val bar: Backdrop,
    private val tabs: Backdrop,
    private val fill: () -> Color,
) : Backdrop {

    override val isCoordinatesDependent: Boolean = true

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
    ) {
        with(page) { drawBackdrop(density, coordinates, layerBlock) }
        with(bar) { drawBackdrop(density, coordinates, layerBlock) }
        val color = fill()
        if (color.alpha > 0f) {
            // Past every edge: the recorded area includes the lens's padding.
            drawRect(
                color = color,
                topLeft = Offset(-size.width, -size.height),
                size = Size(size.width * 3, size.height * 3),
            )
        }
        with(tabs) { drawBackdrop(density, coordinates, layerBlock) }
    }
}
