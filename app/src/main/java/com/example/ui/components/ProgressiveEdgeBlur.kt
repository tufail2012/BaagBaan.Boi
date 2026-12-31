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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer { alpha = animatedFraction }
    ) {
        // Smooth cubic luminance veil blended seamlessly to transparent on all API levels
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = veilBrush)
        }
    }
}
