package com.example.ui.animation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.ui.theme.DisplayPreferences

/**
 * Reusable GPU-only frost-in materialize reveal inspired by iOS 26/27 Liquid Glass overlays.
 * Animates alpha, scale, and a subtle vertical lift inside [graphicsLayer] so cards, dialogs,
 * and floating toasts materialize crisply without relayout or negative animated Dp padding.
 */
@Composable
fun Modifier.glassMaterialize(
    visible: Boolean = true,
    initialScale: Float = 0.94f
): Modifier {
    val context = LocalContext.current
    val reduceMotion = remember(context) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    var entered by remember { mutableStateOf(reduceMotion && visible) }
    LaunchedEffect(visible, reduceMotion) {
        entered = visible
    }
    val effectiveVisible = if (reduceMotion) visible else (visible && entered)
    val progress by animateFloatAsState(
        targetValue = if (effectiveVisible) 1f else 0f,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            spring(dampingRatio = 0.86f, stiffness = 400f)
        },
        label = "GlassMaterializeProgress"
    )
    return this.graphicsLayer {
        alpha = progress.coerceIn(0f, 1f)
        val scale = lerp(initialScale, 1f, progress)
        scaleX = scale
        scaleY = scale
        translationY = (1f - progress) * 10.dp.toPx()
    }
}
