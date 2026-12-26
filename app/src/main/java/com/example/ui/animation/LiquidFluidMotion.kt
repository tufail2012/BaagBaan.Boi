package com.example.ui.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayPreferences
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.hypot

private val WaterDropRippleEasing = CubicBezierEasing(0.16f, 0.88f, 0.24f, 1.0f)

/**
 * Passive dual-ring liquid water-drop tap ripple clipped to [shape].
 *
 * Uses [PointerEventPass.Initial] with `requireUnconsumed = false` so it NEVER interferes
 * with clicks, long-presses, or vertical/horizontal scrolling. Draws 3 crisp layered liquid
 * elements over 540ms ([WaterDropRippleEasing]):
 *  1) Luminous radial water bloom at the tap origin.
 *  2) Primary expanding droplet ring blending [color] with a specular white highlight.
 *  3) Secondary trailing concentric ripple ring starting at progress > 0.16f.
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
            val maxTapSlop = viewConfiguration.touchSlop * 1.15f
            awaitEachGesture {
                val down = awaitFirstDown(
                    requireUnconsumed = false,
                    pass = PointerEventPass.Initial
                )
                val pointerId = down.id
                val startPos = down.position
                var cancelledByDrag = false
                var liftedCleanly = false

                while (true) {
                    val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                    if (!change.pressed) {
                        liftedCleanly = !cancelledByDrag
                        break
                    }
                    val moved = hypot(
                        (change.position.x - startPos.x).toDouble(),
                        (change.position.y - startPos.y).toDouble()
                    ).toFloat()
                    if (moved > maxTapSlop) {
                        cancelledByDrag = true
                        break
                    }
                }

                if (liftedCleanly) {
                    originState.value = startPos
                    activeJob[0]?.cancel()
                    val job = scope.launch {
                        progressAnim.snapTo(0f)
                        progressAnim.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = 540,
                                easing = WaterDropRippleEasing
                            )
                        )
                    }
                    activeJob[0] = job
                }
            }
        }
        .drawWithContent {
            drawContent()
            val progress = progressAnim.value
            val origin = originState.value
            if (progress < 0.999f && origin != Offset.Unspecified) {
                val fade = (1f - progress).coerceIn(0f, 1f)
                val maxRadius = hypot(size.width.toDouble(), size.height.toDouble()).toFloat() * 0.92f
                val startRadius = 10.dp.toPx()
                val currentRadius = (startRadius + maxRadius * progress).coerceAtLeast(1f)

                // 1) Luminous radial water bloom at tap origin
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.20f * fade),
                            resolvedColor.copy(alpha = 0.24f * fade),
                            Color.Transparent
                        ),
                        center = origin,
                        radius = currentRadius * 1.08f
                    ),
                    radius = currentRadius * 1.08f,
                    center = origin
                )

                // 2) Primary expanding droplet ring (4.0.dp -> 1.0.dp) with white specular blend
                val primaryStroke = 1.0.dp.toPx() + 3.0.dp.toPx() * fade
                val primaryRingColor = lerp(
                    resolvedColor.copy(alpha = 0.62f * fade),
                    Color.White.copy(alpha = 0.45f * fade),
                    0.32f
                )
                drawCircle(
                    color = primaryRingColor,
                    radius = currentRadius,
                    center = origin,
                    style = Stroke(width = primaryStroke)
                )

                // 3) Secondary trailing concentric ripple ring starting at progress > 0.16f
                if (progress > 0.16f) {
                    val p2 = ((progress - 0.16f) / 0.84f).coerceIn(0f, 1f)
                    val fade2 = 1f - p2
                    val secondaryRadius = (startRadius * 0.8f + maxRadius * 0.86f * p2).coerceAtLeast(1f)
                    val secondaryStroke = 0.6.dp.toPx() + 1.6.dp.toPx() * fade2
                    drawCircle(
                        color = resolvedColor.copy(alpha = 0.40f * fade2),
                        radius = secondaryRadius,
                        center = origin,
                        style = Stroke(width = secondaryStroke)
                    )
                }
            }
        }
}
