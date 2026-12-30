package com.example.ui.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.DisplayPreferences

/**
 * GPU-only 120fps scroll-in card entrance modifier inspired by Compose-Animations.
 *
 * Applies smooth spring scale, fade, vertical lift, and subtle 3D tilt strictly inside
 * `graphicsLayer` (zero layout recalculations, zero negative animated Dp padding).
 * Returns `this` unchanged when toggled off or when reduced motion is active.
 */
@Composable
fun Modifier.scrollCardEntrance(
    itemKey: Any,
    enabled: Boolean = DisplayPreferences.scrollCardAnimationEnabled
): Modifier {
    val context = LocalContext.current
    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    val active = enabled && !reduceMotion
    if (!active) return this

    val progress = remember(itemKey) { Animatable(0f) }
    LaunchedEffect(itemKey, active) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.86f,
                stiffness = 360f,
                visibilityThreshold = 0.002f
            )
        )
    }

    return this.graphicsLayer {
        val p = progress.value.coerceIn(0f, 1f)
        alpha = 0.25f + (0.75f * p)
        val scale = 0.945f + (0.055f * p)
        scaleX = scale
        scaleY = scale
        translationY = (1f - p) * (24f * density)
        rotationX = (1f - p) * 3.5f
        cameraDistance = 14f * density
        transformOrigin = TransformOrigin(0.5f, 0.35f)
    }
}
