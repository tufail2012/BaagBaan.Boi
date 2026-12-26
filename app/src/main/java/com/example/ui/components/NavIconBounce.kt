package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences

/** Subtle lift height reserved for legacy callers. */
internal val NAV_ICON_BOUNCE_LIFT = 2.dp

/**
 * Value for one nav icon's crisp iOS 27 micro-pop scale.
 * Rests at 1.0f. When the tab becomes selected it dips quickly to 0.90f then
 * springs smoothly through ~1.06f back to 1.0f (dampingRatio = 0.52f, stiffness = 520f).
 * Skips entirely on initial composition and when reduced motion or animations are disabled.
 */
@Composable
fun rememberSelectionBounce(isSelected: Boolean): Animatable<Float, AnimationVector1D> {
    val context = LocalContext.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val popScale = remember { Animatable(1f) }
    var skippedFirst by remember { mutableStateOf(false) }

    LaunchedEffect(isSelected, reduceMotion) {
        if (!skippedFirst) {
            skippedFirst = true
            return@LaunchedEffect
        }
        if (!isSelected) {
            popScale.snapTo(1f)
            return@LaunchedEffect
        }
        if (reduceMotion || !DisplayPreferences.animationsEnabled) {
            popScale.snapTo(1f)
            return@LaunchedEffect
        }
        popScale.animateTo(0.93f, tween(durationMillis = 30))
        popScale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 700f))
    }
    return popScale
}
