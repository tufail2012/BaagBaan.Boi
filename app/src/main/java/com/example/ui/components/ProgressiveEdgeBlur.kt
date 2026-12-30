package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.drawBackdrop
import com.example.ui.components.backdrop.effects.blur
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference

enum class EdgePlacement {
    TOP,
    BOTTOM
}

private fun smoothstep01(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    return c * c * (3f - 2f * c)
}

/**
 * Renders an iOS 26/27 style progressive edge blur and depth fade beneath floating headers
 * or above the floating bottom navigation bar.
 *
 * Non-interactive pass-through overlay: never consumes pointer events.
 * Only renders when Liquid Glass is active, Material Look is disabled, and the
 * `progressiveEdgeBlurEnabled` preference is turned on.
 */
@Composable
fun ProgressiveScrollEdgeScrim(
    edge: EdgePlacement,
    height: Dp,
    visibleFraction: Float,
    backdrop: Backdrop? = null,
    modifier: Modifier = Modifier
) {
    if (!LiquidGlassPreference.enabled ||
        MaterialLookPreference.enabled ||
        !DisplayPreferences.progressiveEdgeBlurEnabled
    ) {
        return
    }

    val clampedTarget = visibleFraction.coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = clampedTarget,
        animationSpec = tween(durationMillis = if (DisplayPreferences.animationsEnabled) 180 else 0),
        label = "progressive_edge_fraction"
    )
    if (animatedFraction <= 0.005f) return

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val baseVeilColor = when {
        isAmoled -> Color.Black.copy(alpha = 0.28f)
        isDark -> MaterialTheme.colorScheme.background.copy(alpha = 0.34f)
        else -> MaterialTheme.colorScheme.background.copy(alpha = 0.48f)
    }

    val veilBrush = remember(edge, baseVeilColor) {
        val stops = arrayOf(
            0.00f to 1.00f,
            0.22f to smoothstep01(0.78f),
            0.46f to smoothstep01(0.54f),
            0.72f to smoothstep01(0.28f),
            1.00f to 0.00f
        ).map { (pos, strength) ->
            val mappedPos = if (edge == EdgePlacement.TOP) pos else 1f - pos
            mappedPos to baseVeilColor.copy(alpha = baseVeilColor.alpha * strength)
        }.sortedBy { it.first }.toTypedArray()
        Brush.verticalGradient(colorStops = stops)
    }

    val isTop = edge == EdgePlacement.TOP
    val bandAlignment = if (isTop) Alignment.TopCenter else Alignment.BottomCenter
    val canUseBackdropBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && backdrop != null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer { alpha = animatedFraction }
    ) {
        if (canUseBackdropBlur) {
            val density = LocalDensity.current
            val captureScale = 0.5f
            val bands = remember(density, captureScale) {
                listOf(
                    Triple(1.00f, with(density) { 4.dp.toPx() } * captureScale, 0.72f),
                    Triple(0.72f, with(density) { 9.dp.toPx() } * captureScale, 0.86f),
                    Triple(0.44f, with(density) { 14.dp.toPx() } * captureScale, 1.00f)
                )
            }

            bands.forEach { (heightFraction, blurPx, maxAlpha) ->
                val bandMaskBrush = remember(isTop, maxAlpha) {
                    val stops = if (isTop) {
                        arrayOf(
                            0.00f to Color.White.copy(alpha = maxAlpha),
                            0.45f to Color.White.copy(alpha = maxAlpha * 0.76f),
                            0.78f to Color.White.copy(alpha = maxAlpha * 0.28f),
                            1.00f to Color.Transparent
                        )
                    } else {
                        arrayOf(
                            0.00f to Color.Transparent,
                            0.22f to Color.White.copy(alpha = maxAlpha * 0.28f),
                            0.55f to Color.White.copy(alpha = maxAlpha * 0.76f),
                            1.00f to Color.White.copy(alpha = maxAlpha)
                        )
                    }
                    Brush.verticalGradient(colorStops = stops)
                }

                Box(
                    modifier = Modifier
                        .align(bandAlignment)
                        .fillMaxWidth()
                        .height(height * heightFraction)
                        .graphicsLayer {
                            compositingStrategy = CompositingStrategy.Offscreen
                        }
                        .drawWithContent {
                            drawContent()
                            drawRect(brush = bandMaskBrush, blendMode = BlendMode.DstIn)
                        }
                        .drawBackdrop(
                            backdrop = backdrop,
                            shape = { RectangleShape },
                            highlight = null,
                            shadow = null,
                            innerShadow = null,
                            backdropScale = captureScale,
                            effects = {
                                blur(radius = blurPx, edgeTreatment = TileMode.Clamp)
                            }
                        )
                )
            }
        }

        // Smooth cubic luminance veil blended seamlessly to transparent on all API levels
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fallbackBoost = if (canUseBackdropBlur) 1.0f else 1.25f
            drawRect(brush = veilBrush, alpha = fallbackBoost.coerceAtMost(1.0f))
        }
    }
}
