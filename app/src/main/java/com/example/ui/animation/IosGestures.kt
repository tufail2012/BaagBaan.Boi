package com.example.ui.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayPreferences
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.launch

/**
 * Interactive iOS 27 left-edge swipe-back gesture modeled on Glasmio's
 * `_UIParallaxTransitionPanGestureRecognizer`.
 *
 * - Only activates within the leading 28.dp edge strip (left in LTR, right in RTL),
 *   so horizontal pagers, sliders, and inner scrollables are never hijacked.
 * - Clearly yields to vertical scroll whenever vertical delta dominates.
 * - Translates foreground 1:1 with the finger and draws a soft leading-edge shadow
 *   plus subtle underlay dim scrim proportional to `(1 - progress)`.
 * - Completes back navigation when `progress >= 0.35f` or rightward flick velocity
 *   reaches `>= 1.5f * containerWidth/sec`.
 */
@Composable
fun Modifier.iosSwipeBack(
    enabled: Boolean = true,
    onBack: () -> Unit,
): Modifier {
    val context = LocalContext.current
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scope = rememberCoroutineScope()
    val currentOnBack by rememberUpdatedState(onBack)
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipMotion = reduceMotion || !DisplayPreferences.animationsEnabled

    if (!enabled || skipMotion) return this

    val edgeZonePx = with(density) { 28.dp.toPx() }
    val dragOffsetPx = remember { Animatable(0f) }
    var containerWidthPx by remember { mutableFloatStateOf(0f) }
    val currentWidthPx by rememberUpdatedState(containerWidthPx)

    return this
        .onSizeChanged { size ->
            if (size.width > 0) containerWidthPx = size.width.toFloat()
        }
        .pointerInput(enabled, isRtl, edgeZonePx) {
            val touchSlop = viewConfiguration.touchSlop
            val direction = if (isRtl) -1f else 1f
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val width = currentWidthPx
                if (width <= 0f) return@awaitEachGesture

                val isInEdgeZone = if (isRtl) {
                    down.position.x >= width - edgeZonePx
                } else {
                    down.position.x <= edgeZonePx
                }
                if (!isInEdgeZone) return@awaitEachGesture

                val pointerId = down.id
                var dragging = false
                val velocityTracker = VelocityTracker()

                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break

                    if (!change.pressed) {
                        if (dragging) {
                            val currentOffset = dragOffsetPx.value.coerceAtLeast(0f)
                            val progress = (currentOffset / width).coerceIn(0f, 1f)
                            val vx = velocityTracker.calculateVelocity().x * direction
                            val shouldComplete = progress >= 0.35f || vx >= 1.5f * width

                            scope.launch {
                                if (shouldComplete) {
                                    dragOffsetPx.animateTo(
                                        targetValue = width,
                                        animationSpec = spring(
                                            dampingRatio = 1.0f,
                                            stiffness = IosMotion.scaledStiffness(340f)
                                        )
                                    )
                                    dragOffsetPx.snapTo(0f)
                                    currentOnBack()
                                } else {
                                    dragOffsetPx.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = 0.92f,
                                            stiffness = IosMotion.scaledStiffness(380f)
                                        )
                                    )
                                }
                            }
                        }
                        break
                    }

                    val dx = (change.position.x - down.position.x) * direction
                    val dy = change.position.y - down.position.y

                    if (!dragging) {
                        if (abs(dy) > touchSlop && abs(dy) > abs(dx)) {
                            // Yield cleanly to vertical scrolling.
                            break
                        }
                        if (dx > touchSlop && dx > abs(dy) * 1.25f) {
                            dragging = true
                            velocityTracker.resetTracking()
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            change.consume()
                        }
                    } else {
                        val nextOffset = dx.coerceIn(0f, width)
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        scope.launch {
                            dragOffsetPx.snapTo(nextOffset)
                        }
                        change.consume()
                    }
                }
            }
        }
        .graphicsLayer {
            val offset = dragOffsetPx.value.coerceAtLeast(0f)
            translationX = if (isRtl) -offset else offset
        }
        .drawBehind {
            val offset = dragOffsetPx.value.coerceAtLeast(0f)
            val width = size.width
            if (offset > 0.5f && width > 0f) {
                val progress = (offset / width).coerceIn(0f, 1f)
                val remaining = 1f - progress
                // Subtle underlay dim scrim on the uncovered previous page edge.
                drawRect(
                    color = Color.Black.copy(alpha = 0.14f * remaining),
                    topLeft = Offset(-offset, 0f),
                    size = Size(offset, size.height)
                )
                // Crisp soft leading-edge drop shadow lifting the foreground screen.
                val shadowW = 18.dp.toPx()
                val shadowAlpha = 0.24f * remaining
                if (isRtl) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Black.copy(alpha = shadowAlpha), Color.Transparent),
                            startX = size.width,
                            endX = size.width + shadowW
                        ),
                        topLeft = Offset(size.width, 0f),
                        size = Size(shadowW, size.height)
                    )
                } else {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = shadowAlpha)),
                            startX = -shadowW,
                            endX = 0f
                        ),
                        topLeft = Offset(-shadowW, 0f),
                        size = Size(shadowW, size.height)
                    )
                }
            }
        }
}

private const val RUBBER_BAND_COEFFICIENT = 0.42f

private fun applyRubberBand(rawPull: Float, maxPull: Float): Float {
    if (maxPull <= 0f || rawPull == 0f) return 0f
    return (maxPull * rawPull * RUBBER_BAND_COEFFICIENT) / (maxPull + abs(rawPull) * RUBBER_BAND_COEFFICIENT)
}

/**
 * Provides `LocalOverscrollFactory = null` inside its scope so Android's native
 * stretch/glow effect does not double-apply on top of [iosElasticOverscroll].
 */
@Composable
fun DisablePlatformOverscroll(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalOverscrollFactory provides null,
        content = content
    )
}

/**
 * Authentic iOS 27 rubber-band overscroll rebound for vertical `LazyColumn` /
 * `verticalScroll` containers.
 *
 * - Applies progressive rubber-band resistance (max pull `96.dp`, factor `0.42f`).
 * - Translates content strictly inside `graphicsLayer { translationY = ... }`.
 * - Rebounds smoothly with `spring(dampingRatio = 0.88f, stiffness = scaledStiffness(320f))`.
 * - Set `allowTopPull = false` on lists wrapped inside PullToRefresh so top pulls
 *   never compete with the refresh gesture.
 */
@Composable
fun Modifier.iosElasticOverscroll(
    enabled: Boolean = true,
    allowTopPull: Boolean = true,
    allowBottomPull: Boolean = true,
): Modifier {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipMotion = reduceMotion || !DisplayPreferences.animationsEnabled

    if (!enabled || skipMotion) return this

    val maxPullPx = with(density) { 96.dp.toPx() }
    val overscrollPx = remember { Animatable(0f) }
    val rawPullHolder = remember { floatArrayOf(0f) }

    val connection = remember(maxPullPx, allowTopPull, allowBottomPull) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val raw = rawPullHolder[0]
                if (source == NestedScrollSource.UserInput && abs(raw) > 0.5f && available.y != 0f) {
                    val pullingBack = sign(raw) != sign(available.y)
                    if (pullingBack) {
                        val nextRaw = if (abs(available.y) >= abs(raw)) 0f else raw + available.y
                        val consumedY = nextRaw - raw
                        rawPullHolder[0] = nextRaw
                        val targetVisual = applyRubberBand(nextRaw, maxPullPx)
                        scope.launch { overscrollPx.snapTo(targetVisual) }
                        return Offset(0f, consumedY)
                    }
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source != NestedScrollSource.UserInput || available.y == 0f) {
                    return Offset.Zero
                }
                val isTopPull = available.y > 0f
                if (isTopPull && !allowTopPull) return Offset.Zero
                if (!isTopPull && !allowBottomPull) return Offset.Zero

                val nextRaw = (rawPullHolder[0] + available.y).coerceIn(-maxPullPx * 4f, maxPullPx * 4f)
                rawPullHolder[0] = nextRaw
                val visual = applyRubberBand(nextRaw, maxPullPx)
                scope.launch { overscrollPx.snapTo(visual) }
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (abs(rawPullHolder[0]) > 0.5f || abs(overscrollPx.value) > 0.5f) {
                    rawPullHolder[0] = 0f
                    overscrollPx.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = 0.88f,
                            stiffness = IosMotion.scaledStiffness(320f)
                        )
                    )
                    return Velocity(0f, available.y)
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                val vy = available.y
                val canBounce = (vy > 220f && allowTopPull) || (vy < -220f && allowBottomPull)
                if (canBounce) {
                    val impulse = (vy * 0.018f).coerceIn(-maxPullPx * 0.5f, maxPullPx * 0.5f)
                    overscrollPx.animateTo(
                        targetValue = impulse,
                        animationSpec = spring(
                            dampingRatio = 0.90f,
                            stiffness = IosMotion.scaledStiffness(420f)
                        )
                    )
                }
                if (abs(overscrollPx.value) > 0.5f) {
                    rawPullHolder[0] = 0f
                    overscrollPx.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = 0.88f,
                            stiffness = IosMotion.scaledStiffness(320f)
                        )
                    )
                }
                return Velocity.Zero
            }
        }
    }

    return this
        .nestedScroll(connection)
        .graphicsLayer {
            translationY = overscrollPx.value
        }
}

/**
 * Adds subtle upward rubber-band resistance (`~0.25f`) when dragging upward past
 * a bottom sheet's full expansion detent, settling back cleanly with [IosMotion.SheetSpring].
 */
@Composable
fun Modifier.iosSheetUpwardRubberBand(enabled: Boolean = true): Modifier {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipMotion = reduceMotion || !DisplayPreferences.animationsEnabled

    if (!enabled || skipMotion) return this

    val maxUpPx = with(density) { 40.dp.toPx() }
    val offsetPx = remember { Animatable(0f) }
    val rawUpHolder = remember { floatArrayOf(0f) }

    val connection = remember(maxUpPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val raw = rawUpHolder[0]
                if (source == NestedScrollSource.UserInput && raw < -0.5f && available.y > 0f) {
                    val nextRaw = (raw + available.y).coerceAtMost(0f)
                    val consumedY = nextRaw - raw
                    rawUpHolder[0] = nextRaw
                    scope.launch {
                        offsetPx.snapTo((nextRaw * 0.25f).coerceAtLeast(-maxUpPx))
                    }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y < 0f) {
                    val nextRaw = (rawUpHolder[0] + available.y).coerceAtLeast(-maxUpPx * 4f)
                    rawUpHolder[0] = nextRaw
                    scope.launch {
                        offsetPx.snapTo((nextRaw * 0.25f).coerceAtLeast(-maxUpPx))
                    }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (abs(offsetPx.value) > 0.5f || abs(rawUpHolder[0]) > 0.5f) {
                    rawUpHolder[0] = 0f
                    offsetPx.animateTo(
                        targetValue = 0f,
                        animationSpec = IosMotion.SheetSpring
                    )
                }
                return Velocity.Zero
            }
        }
    }

    return this
        .nestedScroll(connection)
        .graphicsLayer {
            translationY = offsetPx.value
        }
}
