package com.example.ui.animation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayPreferences
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Interactive iOS 27 left-edge swipe-back gesture modeled on Glasmio's
 * `_UIParallaxTransitionPanGestureRecognizer`.
 *
 * - Only activates within the leading 28.dp edge strip (left in LTR, right in RTL),
 *   so horizontal pagers, sliders, and inner scrollables are never hijacked.
 * - Immediately yields to vertical scrolling whenever vertical delta dominates.
 * - Updates translation synchronously inside `graphicsLayer` with zero per-frame coroutines.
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
    val haptic = LocalHapticFeedback.current
    val currentHaptic by rememberUpdatedState(haptic)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scope = rememberCoroutineScope()
    val currentOnBack by rememberUpdatedState(onBack)
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipMotion = reduceMotion || !DisplayPreferences.animationsEnabled

    if (!enabled || skipMotion) return this

    val edgeZonePx = with(density) { 28.dp.toPx() }
    val dragOffsetState = remember { mutableFloatStateOf(0f) }
    val settleJob = remember { arrayOfNulls<Job>(1) }
    var containerWidthPx by remember { mutableFloatStateOf(0f) }
    val currentWidthPx by rememberUpdatedState(containerWidthPx)

    DisposableEffect(Unit) {
        onDispose {
            settleJob[0]?.cancel()
            settleJob[0] = null
        }
    }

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

                // Cancel any active settle animation immediately when the user touches the edge again.
                settleJob[0]?.cancel()
                settleJob[0] = null

                val pointerId = down.id
                var dragging = false
                var thresholdHapticFired = false
                val startOffset = dragOffsetState.floatValue.coerceAtLeast(0f)
                val velocityTracker = VelocityTracker()

                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break

                    if (!change.pressed) {
                        thresholdHapticFired = false
                        if (dragging) {
                            val currentOffset = dragOffsetState.floatValue.coerceAtLeast(0f)
                            val progress = (currentOffset / width).coerceIn(0f, 1f)
                            val vx = velocityTracker.calculateVelocity().x * direction
                            val shouldComplete = progress >= 0.35f || vx >= 1.5f * width

                            settleJob[0]?.cancel()
                            lateinit var job: Job
                            job = scope.launch {
                                try {
                                    if (shouldComplete) {
                                        animate(
                                            initialValue = currentOffset,
                                            targetValue = width,
                                            initialVelocity = vx.coerceAtLeast(0f),
                                            animationSpec = spring(
                                                dampingRatio = 1.0f,
                                                stiffness = IosMotion.scaledStiffness(340f)
                                            )
                                        ) { value, _ ->
                                            dragOffsetState.floatValue = value
                                        }
                                        dragOffsetState.floatValue = 0f
                                        currentOnBack()
                                    } else {
                                        animate(
                                            initialValue = currentOffset,
                                            targetValue = 0f,
                                            initialVelocity = vx.coerceAtMost(0f),
                                            animationSpec = spring(
                                                dampingRatio = 0.92f,
                                                stiffness = IosMotion.scaledStiffness(380f)
                                            )
                                        ) { value, _ ->
                                            dragOffsetState.floatValue = value
                                        }
                                        dragOffsetState.floatValue = 0f
                                    }
                                } finally {
                                    if (settleJob[0] === job) settleJob[0] = null
                                }
                            }
                            settleJob[0] = job
                        } else if (dragOffsetState.floatValue != 0f) {
                            val currentOffset = dragOffsetState.floatValue.coerceAtLeast(0f)
                            settleJob[0]?.cancel()
                            lateinit var job: Job
                            job = scope.launch {
                                try {
                                    animate(
                                        initialValue = currentOffset,
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = 0.92f,
                                            stiffness = IosMotion.scaledStiffness(380f)
                                        )
                                    ) { value, _ ->
                                        dragOffsetState.floatValue = value
                                    }
                                    dragOffsetState.floatValue = 0f
                                } finally {
                                    if (settleJob[0] === job) settleJob[0] = null
                                }
                            }
                            settleJob[0] = job
                        }
                        break
                    }

                    val dx = (change.position.x - down.position.x) * direction
                    val dy = change.position.y - down.position.y

                    if (!dragging) {
                        if (abs(dy) > touchSlop && abs(dy) > abs(dx)) {
                            // Yield immediately to vertical scrolling without consuming events.
                            break
                        }
                        if (dx > touchSlop && dx > abs(dy) * 1.25f) {
                            dragging = true
                            velocityTracker.resetTracking()
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            dragOffsetState.floatValue = (startOffset + dx).coerceIn(0f, width)
                            change.consume()
                        }
                    } else {
                        val nextOffset = (startOffset + dx).coerceIn(0f, width)
                        val progress = (nextOffset / width).coerceIn(0f, 1f)
                        if (!thresholdHapticFired && progress >= 0.35f) {
                            thresholdHapticFired = true
                            currentHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        } else if (thresholdHapticFired && progress < 0.30f) {
                            thresholdHapticFired = false
                        }
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        dragOffsetState.floatValue = nextOffset
                        change.consume()
                    }
                }
            }
        }
        .graphicsLayer {
            val offset = dragOffsetState.floatValue.coerceAtLeast(0f)
            translationX = if (isRtl) -offset else offset
        }
        .drawBehind {
            val offset = dragOffsetState.floatValue.coerceAtLeast(0f)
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
                val shadowAlpha = 0.22f * remaining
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

private const val RUBBER_BAND_COEFFICIENT = 0.45f

private fun applyRubberBand(rawPull: Float, maxPull: Float): Float {
    if (maxPull <= 0f || rawPull == 0f) return 0f
    return (maxPull * rawPull * RUBBER_BAND_COEFFICIENT) / (maxPull + abs(rawPull) * RUBBER_BAND_COEFFICIENT)
}

private fun invertRubberBand(visualOffset: Float, maxPull: Float): Float {
    if (maxPull <= 0f || abs(visualOffset) <= 0.5f) return 0f
    val clampedAbs = abs(visualOffset).coerceAtMost(maxPull * 0.99f)
    val rawAbs = (clampedAbs * maxPull) / (RUBBER_BAND_COEFFICIENT * (maxPull - clampedAbs))
    return sign(visualOffset) * rawAbs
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
 * Role assigned to children participating in Squishy-inspired staggered elastic
 * overscroll separation driven by [IosElasticOverscrollState].
 */
enum class SquishyOverscrollRole {
    HEADER,
    CARD
}

/**
 * Draw-phase shared state backing [iosElasticOverscroll] and [squishyOverscrollItem].
 * Writes and reads happen inside scroll callbacks / `graphicsLayer` with zero recomposition.
 */
@Stable
class IosElasticOverscrollState {
    val offsetPxState = mutableFloatStateOf(0f)
    val maxPullPxState = mutableFloatStateOf(1f)

    val offsetPx: Float
        get() = offsetPxState.floatValue

    val progress: Float
        get() = (abs(offsetPx) / maxPullPxState.floatValue.coerceAtLeast(1f)).coerceIn(0f, 1f)
}

@Composable
fun rememberIosElasticOverscrollState(): IosElasticOverscrollState = remember {
    IosElasticOverscrollState()
}

/**
 * Authentic iOS 27 non-blocking, instant-interruptible rubber-band overscroll rebound
 * for vertical `LazyColumn` / `verticalScroll` containers.
 *
 * - Updates visual offset synchronously inside `onPreScroll` / `onPostScroll` (zero per-frame coroutines).
 * - Immediately cancels any active rebound animation on new `UserInput` and syncs raw pull with
 *   no visual jump.
 * - Never suspends inside `onPreFling` or `onPostFling`; rebounds run asynchronously so rapid
 *   up/down flicking never freezes or stutters.
 * - Renders strictly inside `graphicsLayer { translationY = ... }`.
 * - Set `allowTopPull = false` on lists wrapped inside PullToRefresh so top pulls
 *   never compete with the refresh gesture.
 * - When [state] is supplied and `containerEffect = false` (while
 *   [DisplayPreferences.squishyCardOverscrollEnabled] is true), the container skips rigid
 *   whole-list translation so child items drive staggered elastic separation via
 *   [squishyOverscrollItem].
 */
@Composable
fun Modifier.iosElasticOverscroll(
    enabled: Boolean = true,
    allowTopPull: Boolean = true,
    allowBottomPull: Boolean = true,
    state: IosElasticOverscrollState? = null,
    containerEffect: Boolean = true,
): Modifier {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val currentHaptic by rememberUpdatedState(haptic)
    val scope = rememberCoroutineScope()
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipMotion = reduceMotion || !DisplayPreferences.animationsEnabled

    if (!enabled || skipMotion) {
        if (state != null && state.offsetPxState.floatValue != 0f) {
            state.offsetPxState.floatValue = 0f
        }
        return this
    }

    val maxPullPx = with(density) { 96.dp.toPx() }
    val maxBouncePx = with(density) { 42.dp.toPx() }
    if (state != null && state.maxPullPxState.floatValue != maxPullPx) {
        state.maxPullPxState.floatValue = maxPullPx
    }
    val visualOffsetState = remember { mutableFloatStateOf(0f) }
    val rawPullHolder = remember { floatArrayOf(0f) }
    val pullHapticFired = remember { booleanArrayOf(false) }
    val reboundJob = remember { arrayOfNulls<Job>(1) }

    DisposableEffect(state) {
        onDispose {
            reboundJob[0]?.cancel()
            reboundJob[0] = null
            state?.offsetPxState?.floatValue = 0f
        }
    }

    val connection = remember(maxPullPx, maxBouncePx, allowTopPull, allowBottomPull, state) {
        fun setVisualOffset(value: Float) {
            visualOffsetState.floatValue = value
            if (state != null) {
                state.maxPullPxState.floatValue = maxPullPx
                state.offsetPxState.floatValue = value
            }
        }
        fun cancelReboundAndSyncRaw() {
            val active = reboundJob[0]
            if (active != null) {
                active.cancel()
                reboundJob[0] = null
                val currentVisual = visualOffsetState.floatValue
                rawPullHolder[0] = if (abs(currentVisual) > 0.5f) {
                    invertRubberBand(currentVisual, maxPullPx)
                } else {
                    0f
                }
            }
        }

        fun launchReboundToZero() {
            reboundJob[0]?.cancel()
            val start = visualOffsetState.floatValue
            if (abs(start) <= 0.5f) {
                setVisualOffset(0f)
                reboundJob[0] = null
                return
            }
            lateinit var job: Job
            job = scope.launch {
                try {
                    animate(
                        initialValue = start,
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = IosMotion.scaledStiffness(380f),
                            visibilityThreshold = 0.5f
                        )
                    ) { value, _ ->
                        setVisualOffset(value)
                    }
                    setVisualOffset(0f)
                    pullHapticFired[0] = false
                } finally {
                    if (reboundJob[0] === job) reboundJob[0] = null
                }
            }
            reboundJob[0] = job
        }

        fun launchEdgeBounce(velocityY: Float) {
            reboundJob[0]?.cancel()
            val impulse = (velocityY * 0.014f).coerceIn(-maxBouncePx, maxBouncePx)
            if (abs(impulse) <= 1f) {
                reboundJob[0] = null
                return
            }
            lateinit var job: Job
            job = scope.launch {
                try {
                    animate(
                        initialValue = visualOffsetState.floatValue,
                        targetValue = impulse,
                        animationSpec = tween(
                            durationMillis = 70,
                            easing = FastOutSlowInEasing
                        )
                    ) { value, _ ->
                        setVisualOffset(value)
                    }
                    animate(
                        initialValue = visualOffsetState.floatValue,
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = IosMotion.scaledStiffness(380f),
                            visibilityThreshold = 0.5f
                        )
                    ) { value, _ ->
                        setVisualOffset(value)
                    }
                    setVisualOffset(0f)
                    pullHapticFired[0] = false
                } finally {
                    if (reboundJob[0] === job) reboundJob[0] = null
                }
            }
            reboundJob[0] = job
        }

        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    cancelReboundAndSyncRaw()
                    val raw = rawPullHolder[0]
                    if (abs(raw) > 0.5f && available.y != 0f && sign(raw) != sign(available.y)) {
                        val nextRaw = if (abs(available.y) >= abs(raw)) 0f else raw + available.y
                        val consumedY = nextRaw - raw
                        rawPullHolder[0] = nextRaw
                        setVisualOffset(if (nextRaw == 0f) 0f else applyRubberBand(nextRaw, maxPullPx))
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
                cancelReboundAndSyncRaw()
                val isTopPull = available.y > 0f
                if (isTopPull && !allowTopPull) return Offset.Zero
                if (!isTopPull && !allowBottomPull) return Offset.Zero

                val nextRaw = (rawPullHolder[0] + available.y).coerceIn(-maxPullPx * 6f, maxPullPx * 6f)
                rawPullHolder[0] = nextRaw
                val visual = applyRubberBand(nextRaw, maxPullPx)
                setVisualOffset(visual)
                if (!pullHapticFired[0] && abs(visual) >= maxPullPx * 0.60f) {
                    pullHapticFired[0] = true
                    currentHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                } else if (pullHapticFired[0] && abs(visual) <= 0.5f) {
                    pullHapticFired[0] = false
                }
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val visual = visualOffsetState.floatValue
                val raw = rawPullHolder[0]
                if (abs(raw) <= 4f && abs(visual) <= 4f) {
                    reboundJob[0]?.cancel()
                    reboundJob[0] = null
                    rawPullHolder[0] = 0f
                    setVisualOffset(0f)
                    return Velocity.Zero
                }
                val effectiveOffset = if (abs(visual) > 4f) visual else raw
                val flingingBackIntoList =
                    (effectiveOffset > 4f && available.y < 0f) ||
                        (effectiveOffset < -4f && available.y > 0f)
                rawPullHolder[0] = 0f
                launchReboundToZero()
                return if (flingingBackIntoList) {
                    Velocity.Zero
                } else {
                    Velocity(0f, available.y)
                }
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (abs(visualOffsetState.floatValue) > 0.5f) {
                    rawPullHolder[0] = 0f
                    launchReboundToZero()
                    return Velocity.Zero
                }
                val vy = available.y
                val canBounce = (vy > 450f && allowTopPull) || (vy < -450f && allowBottomPull)
                if (canBounce) {
                    launchEdgeBounce(vy)
                }
                return Velocity.Zero
            }
        }
    }

    val applyContainerTranslation = containerEffect || !DisplayPreferences.squishyCardOverscrollEnabled
    return this
        .nestedScroll(connection)
        .graphicsLayer {
            val visualOffset = visualOffsetState.floatValue
            translationY = if (!applyContainerTranslation || abs(visualOffset) <= 0.1f) {
                0f
            } else {
                visualOffset
            }
        }
}

/**
 * Pure draw-phase zero-recomposition modifier that drives Squishy-inspired staggered
 * per-card elastic separation during vertical rubber-band overscroll.
 *
 * - Reads [state] and [DisplayPreferences] strictly inside `graphicsLayer`.
 * - [SquishyOverscrollRole.HEADER] gently anchors the top title/summary (`0.24f`).
 * - [SquishyOverscrollRole.CARD] separates cards progressively with subtle `scaleX` compression.
 */
fun Modifier.squishyOverscrollItem(
    state: IosElasticOverscrollState,
    index: Int = 0,
    role: SquishyOverscrollRole = SquishyOverscrollRole.CARD,
    enabled: Boolean = true
): Modifier = this.graphicsLayer {
    if (!enabled || !DisplayPreferences.animationsEnabled || !DisplayPreferences.squishyCardOverscrollEnabled) {
        translationY = 0f
        scaleX = 1f
        return@graphicsLayer
    }
    val offset = state.offsetPx
    val progress = state.progress
    if (abs(offset) <= 0.1f) {
        translationY = 0f
        scaleX = 1f
        return@graphicsLayer
    }
    when (role) {
        SquishyOverscrollRole.HEADER -> {
            translationY = offset * 0.24f
            scaleX = 1f
        }
        SquishyOverscrollRole.CARD -> {
            val step = index.coerceIn(0, 8)
            val factor = if (offset > 0f) {
                0.42f + (step * 0.068f)
            } else {
                0.42f + ((8 - step) * 0.068f)
            }
            translationY = offset * factor
            scaleX = 1f - (progress * 0.008f)
        }
    }
}

/**
 * Adds subtle non-blocking upward rubber-band resistance (`~0.25f`) when dragging upward past
 * a bottom sheet's full expansion detent, settling back asynchronously with [IosMotion.SheetSpring].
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
    val offsetState = remember { mutableFloatStateOf(0f) }
    val rawUpHolder = remember { floatArrayOf(0f) }
    val reboundJob = remember { arrayOfNulls<Job>(1) }

    DisposableEffect(Unit) {
        onDispose {
            reboundJob[0]?.cancel()
            reboundJob[0] = null
        }
    }

    val connection = remember(maxUpPx) {
        fun cancelReboundAndSyncRaw() {
            val active = reboundJob[0]
            if (active != null) {
                active.cancel()
                reboundJob[0] = null
                val currentVisual = offsetState.floatValue
                rawUpHolder[0] = if (currentVisual < -0.5f) {
                    (currentVisual / 0.25f).coerceIn(-maxUpPx * 4f, 0f)
                } else {
                    0f
                }
            }
        }

        fun launchReboundToZero() {
            reboundJob[0]?.cancel()
            val start = offsetState.floatValue
            if (abs(start) <= 0.5f) {
                offsetState.floatValue = 0f
                reboundJob[0] = null
                return
            }
            lateinit var job: Job
            job = scope.launch {
                try {
                    animate(
                        initialValue = start,
                        targetValue = 0f,
                        animationSpec = IosMotion.SheetSpring
                    ) { value, _ ->
                        offsetState.floatValue = value
                    }
                    offsetState.floatValue = 0f
                } finally {
                    if (reboundJob[0] === job) reboundJob[0] = null
                }
            }
            reboundJob[0] = job
        }

        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    cancelReboundAndSyncRaw()
                    val raw = rawUpHolder[0]
                    if (raw < -0.5f && available.y > 0f) {
                        val nextRaw = (raw + available.y).coerceAtMost(0f)
                        val consumedY = nextRaw - raw
                        rawUpHolder[0] = nextRaw
                        offsetState.floatValue = if (nextRaw == 0f) 0f else (nextRaw * 0.25f).coerceAtLeast(-maxUpPx)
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
                if (source != NestedScrollSource.UserInput || available.y >= 0f) {
                    return Offset.Zero
                }
                cancelReboundAndSyncRaw()
                val nextRaw = (rawUpHolder[0] + available.y).coerceAtLeast(-maxUpPx * 4f)
                rawUpHolder[0] = nextRaw
                offsetState.floatValue = (nextRaw * 0.25f).coerceAtLeast(-maxUpPx)
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (rawUpHolder[0] < -0.5f || abs(offsetState.floatValue) > 0.5f) {
                    rawUpHolder[0] = 0f
                    launchReboundToZero()
                    return Velocity(0f, available.y)
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (abs(offsetState.floatValue) > 0.5f || abs(rawUpHolder[0]) > 0.5f) {
                    rawUpHolder[0] = 0f
                    launchReboundToZero()
                }
                return Velocity.Zero
            }
        }
    }

    return this
        .nestedScroll(connection)
        .graphicsLayer {
            translationY = offsetState.floatValue
        }
}
