package com.example.ui.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayPreferences
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.hypot

/**
 * Passive liquid water-drop tap ripple clipped to [shape].
 *
 * Uses [PointerEventPass.Initial] with `requireUnconsumed = false` so it NEVER interferes
 * with clicks, long-presses, or vertical/horizontal scrolling. Draws an expanding circular
 * liquid droplet ring plus a soft radial sheen over 400ms (FastOutSlowInEasing), fading to 0f.
 * Skips completely when reduced motion is enabled or app animations are turned off.
 */
@Composable
fun Modifier.waterDropRipple(
    color: Color = Color.Unspecified,
    shape: Shape = RoundedCornerShape(20.dp)
): Modifier {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    if (reducedMotion || !DisplayPreferences.animationsEnabled) return this

    val resolvedColor = if (color == Color.Unspecified) {
        MaterialTheme.colorScheme.primary
    } else {
        color
    }

    val scope = rememberCoroutineScope()
    val originState = remember { mutableStateOf(Offset.Unspecified) }
    val progressAnim = remember { Animatable(1f) }
    val activeJob = remember { arrayOfNulls<Job>(1) }

    return this
        .clip(shape)
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(
                    requireUnconsumed = false,
                    pass = PointerEventPass.Initial
                )
                originState.value = down.position
                activeJob[0]?.cancel()
                val job = scope.launch {
                    progressAnim.snapTo(0f)
                    progressAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = 400,
                            easing = FastOutSlowInEasing
                        )
                    )
                }
                activeJob[0] = job
            }
        }
        .drawWithContent {
            drawContent()
            val progress = progressAnim.value
            val origin = originState.value
            if (progress < 0.999f && origin != Offset.Unspecified) {
                val fade = (1f - progress).coerceIn(0f, 1f)
                val maxRadius = hypot(size.width.toDouble(), size.height.toDouble()).toFloat() * 0.72f
                val currentRadius = (12.dp.toPx() + maxRadius * progress).coerceAtLeast(1f)
                val ringWidth = (1.6.dp.toPx() + 2.4.dp.toPx() * fade)

                // Soft liquid radial sheen expanding from tap origin
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            resolvedColor.copy(alpha = 0.14f * fade),
                            Color.White.copy(alpha = 0.18f * fade),
                            Color.Transparent
                        ),
                        center = origin,
                        radius = currentRadius * 1.05f
                    ),
                    radius = currentRadius * 1.05f,
                    center = origin
                )

                // Crisp expanding droplet ring
                drawCircle(
                    color = resolvedColor.copy(alpha = 0.34f * fade),
                    radius = currentRadius,
                    center = origin,
                    style = Stroke(width = ringWidth)
                )
            }
        }
}
