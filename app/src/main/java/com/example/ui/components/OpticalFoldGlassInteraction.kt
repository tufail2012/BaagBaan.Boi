// Passive tactile interaction modifiers for Optical Fold Liquid Glass surfaces.
package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot

@Immutable
internal data class OpticalTouchState(
    val position: Offset = Offset.Zero,
    val amount: Float = 0f
)

@Immutable
internal data class OpticalFuseNeighbor(
    val centerX: Float,
    val centerY: Float,
    val halfWidth: Float,
    val halfHeight: Float,
    val cornerRadiusPx: Float,
    val fuseWidthPx: Float
)

/**
 * Passively tracks pointer press position and smooth press intensity on
 * [PointerEventPass.Initial] without consuming clicks, drags, or scroll gestures.
 */
@Composable
internal fun rememberOpticalTouchModifier(
    enabled: Boolean = true
): Pair<Modifier, OpticalTouchState> {
    val context = LocalContext.current
    val motionEnabled = enabled &&
        !com.example.ui.animation.IosMotion.isReducedMotion(context) &&
        com.example.ui.theme.DisplayPreferences.animationsEnabled
    if (!motionEnabled) {
        return Modifier to OpticalTouchState()
    }
    val scope = rememberCoroutineScope()
    var touchPos by remember { mutableStateOf(Offset.Zero) }
    val amountAnim = remember { Animatable(0f) }

    val gestureMod = Modifier.pointerInput(motionEnabled) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                val activeChange = event.changes.firstOrNull { it.pressed }
                if (activeChange != null) {
                    val wasIdle = amountAnim.targetValue < 0.5f
                    touchPos = activeChange.position
                    if (wasIdle) {
                        scope.launch {
                            amountAnim.animateTo(
                                1f,
                                spring(dampingRatio = 0.68f, stiffness = 750f, visibilityThreshold = 0.001f)
                            )
                        }
                    }
                } else if (amountAnim.targetValue > 0f || amountAnim.value > 0.001f) {
                    scope.launch {
                        amountAnim.animateTo(
                            0f,
                            spring(dampingRatio = 0.64f, stiffness = 360f, visibilityThreshold = 0.001f)
                        )
                    }
                }
            }
        }
    }

    return gestureMod to OpticalTouchState(
        position = touchPos,
        amount = amountAnim.value.coerceIn(0f, 1.15f)
    )
}

/**
 * Area-preserving elastic glass pull adapted from the Apache-2.0 glass pull model.
 *
 * Observes press-and-drag passively in [PointerEventPass.Initial] (never consuming
 * clicks, drags, or scrolls), gently shifts up to `3.dp`, and stretches along the
 * drag axis with `scaleX * scaleY == 1f`.
 */
fun Modifier.opticalGlassElasticPull(
    enabled: Boolean = true,
    maxPullPx: Float = 36f
): Modifier = if (!enabled) {
    this
} else {
    composed {
        val scope = rememberCoroutineScope()
        val dxAnim = remember { Animatable(0f) }
        val dyAnim = remember { Animatable(0f) }
        val amtAnim = remember { Animatable(0f) }
        val safeMaxPull = maxPullPx.coerceAtLeast(1f)

        this
            .pointerInput(safeMaxPull) {
                awaitPointerEventScope {
                    var origin: Offset? = null
                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val active = event.changes.firstOrNull { it.pressed }
                        if (active != null) {
                            val start = origin ?: active.position.also { origin = it }
                            val dx = active.position.x - start.x
                            val dy = active.position.y - start.y
                            val amt = (hypot(dx, dy) / safeMaxPull).coerceIn(0f, 1f)
                            scope.launch {
                                dxAnim.snapTo(dx)
                                dyAnim.snapTo(dy)
                                amtAnim.snapTo(amt)
                            }
                        } else if (origin != null) {
                            origin = null
                            val releaseSpring = spring<Float>(
                                dampingRatio = 0.65f,
                                stiffness = 420f,
                                visibilityThreshold = 0.001f
                            )
                            scope.launch { dxAnim.animateTo(0f, releaseSpring) }
                            scope.launch { dyAnim.animateTo(0f, releaseSpring) }
                            scope.launch { amtAnim.animateTo(0f, releaseSpring) }
                        }
                    }
                }
            }
            .graphicsLayer {
                val amt = amtAnim.value.coerceIn(0f, 1f)
                if (amt > 0.0005f) {
                    val dx = dxAnim.value
                    val dy = dyAnim.value
                    val len = hypot(dx, dy).coerceAtLeast(0.001f)
                    val axisBias = ((abs(dx) - abs(dy)) / len).coerceIn(-1f, 1f)
                    val sx = exp(amt * 0.047f * axisBias)
                    val sy = 1f / sx
                    scaleX = sx
                    scaleY = sy
                    val shiftPx = amt * 3.dp.toPx()
                    translationX = (dx / len) * shiftPx
                    translationY = (dy / len) * shiftPx
                } else {
                    scaleX = 1f
                    scaleY = 1f
                    translationX = 0f
                    translationY = 0f
                }
            }
    }
}
