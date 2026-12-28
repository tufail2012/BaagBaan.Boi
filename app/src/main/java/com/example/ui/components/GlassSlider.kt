package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.animation.IosMotion
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.components.backdrop.Backdrop
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalDensity
import com.example.ui.theme.DisplayPreferences
import kotlinx.coroutines.launch
import kotlin.math.abs

private val SLIDER_TOUCH_HEIGHT = 48.dp
private val SLIDER_TRACK_HEIGHT = 6.dp
private val SLIDER_LENS_HEIGHT = 10.dp
private val SLIDER_LENS_AMOUNT = 18.dp
private const val SLIDER_VELOCITY_DIVISOR = 10f
private const val SLIDER_TRACK_SCALE_MAX = 1f

private fun Density.sliderThumbTranslationX(trackWidthPx: Float, fraction: Float): Float {
    val w = GLASS_THUMB_WIDTH.toPx()
    val raw = -w / 2f + trackWidthPx * fraction.coerceIn(0f, 1f)
    val minX = -w / 4f
    val maxX = (trackWidthPx - 3f * w / 4f).coerceAtLeast(minX)
    return raw.coerceIn(minX, maxX)
}

@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = Color(0xFF787880).copy(alpha = 0.36f),
    backdrop: Backdrop? = null,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) } || !DisplayPreferences.animationsEnabled
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val maxOvershootPx = with(density) { 4.dp.toPx() }
    val edgeOvershootPx = remember { Animatable(0f) }
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0f)
    val targetFraction = if (span > 0f && value.isFinite()) {
        ((value - valueRange.start) / span).coerceIn(0f, 1f)
    } else {
        0f
    }

    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)
    val currentRange by rememberUpdatedState(valueRange)
    val currentTargetFraction by rememberUpdatedState(targetFraction)

    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    val currentTrackWidthPx by rememberUpdatedState(trackWidthPx)

    val thumbState = rememberGlassDragThumbState(
        value = targetFraction,
        reduceMotion = reduceMotion,
    )
    val capsuleShape = remember { RoundedCornerShape(percent = 50) }
    val glassSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        isGlassSupported() &&
        !reduceMotion &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.CONTROLS_AND_SLIDERS
        )
    val trackBackdrop = rememberLayerBackdrop()
    val vendoredBackdrop = backdrop

    fun fractionToValue(fraction: Float): Float {
        val range = currentRange
        val rangeSpan = (range.endInclusive - range.start).coerceAtLeast(0f)
        val safeFraction = if (fraction.isFinite()) fraction.coerceIn(0f, 1f) else 0f
        return (range.start + safeFraction * rangeSpan)
            .coerceIn(range.start, range.endInclusive)
    }

    fun positionToFraction(x: Float, width: Float): Float {
        val rawFraction = if (width > 0f && width.isFinite()) x / width else 0f
        return (if (isRtl) 1f - rawFraction else rawFraction).coerceIn(0f, 1f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(SLIDER_TOUCH_HEIGHT)
            .alpha(if (enabled) 1f else 0.4f)
            .onSizeChanged { trackWidthPx = it.width.toFloat() }
            // Single unified scroll-safe gesture handler for tap, hold-to-scrub, and horizontal drag.
            // Never keyed on value/targetFraction/trackWidthPx so active drags never restart.
            .pointerInput(enabled, isRtl, reduceMotion) {
                if (!enabled) return@pointerInput
                val touchSlop = viewConfiguration.touchSlop
                val direction = if (isRtl) -1f else 1f
                val holdEngageMs = 120L

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val pointerId = down.id
                    var isDragging = false
                    var lastPosition = down.position
                    var lastUptime = down.uptimeMillis
                    val velocityTracker = if (!reduceMotion) VelocityTracker() else null

                    fun engageDrag(position: Offset, uptimeMillis: Long) {
                        isDragging = true
                        thumbState.dragging = true
                        thumbState.startPress()
                        haptics.play(Haptic.Tick, HapticArea.SWITCHES_AND_SLIDERS)
                        val width = currentTrackWidthPx
                        if (width > 0f && width.isFinite()) {
                            val startFraction = positionToFraction(position.x, width)
                            thumbState.snapValue(startFraction)
                            currentOnValueChange(fractionToValue(startFraction))
                            velocityTracker?.resetTracking()
                            velocityTracker?.addPosition(uptimeMillis, position)
                        }
                    }

                    while (true) {
                        val event = if (!isDragging) {
                            val elapsed = (lastUptime - down.uptimeMillis).coerceAtLeast(0L)
                            val remaining = holdEngageMs - elapsed
                            if (remaining <= 0L) {
                                null
                            } else {
                                withTimeoutOrNull(remaining) { awaitPointerEvent() }
                            }
                        } else {
                            awaitPointerEvent()
                        }

                        if (event == null) {
                            // Stationary hold for ~120ms without vertical scrolling -> engage scrubbing.
                            if (!isDragging) {
                                engageDrag(lastPosition, lastUptime)
                            }
                            continue
                        }

                        val change = event.changes.firstOrNull { it.id == pointerId } ?: run {
                            if (isDragging) {
                                thumbState.dragging = false
                                thumbState.resetVelocity()
                                thumbState.finishRelease(currentTargetFraction)
                                scope.launch {
                                    if (reduceMotion) {
                                        edgeOvershootPx.snapTo(0f)
                                    } else {
                                        edgeOvershootPx.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = 0.68f,
                                                stiffness = IosMotion.scaledStiffness(480f)
                                            )
                                        )
                                    }
                                }
                            }
                            break
                        }

                        val width = currentTrackWidthPx
                        lastPosition = change.position
                        lastUptime = change.uptimeMillis

                        if (!change.pressed) {
                            if (!isDragging) {
                                val dx = abs(change.position.x - down.position.x)
                                val dy = abs(change.position.y - down.position.y)
                                // Release before exceeding touch slop and unconsumed -> clean stationary tap
                                if (!change.isConsumed && dx < touchSlop && dy < touchSlop && width > 0f && width.isFinite()) {
                                    val tappedFraction = positionToFraction(down.position.x, width)
                                    thumbState.startPress()
                                    currentOnValueChange(fractionToValue(tappedFraction))
                                    thumbState.finishRelease(tappedFraction, holdPressForTap = true)
                                    haptics.play(Haptic.Select, HapticArea.SWITCHES_AND_SLIDERS)
                                    currentOnValueChangeFinished?.invoke()
                                }
                            } else {
                                thumbState.dragging = false
                                thumbState.resetVelocity()
                                val releasedFraction = thumbState.value.value.coerceIn(0f, 1f)
                                haptics.play(Haptic.Tick, HapticArea.SWITCHES_AND_SLIDERS)
                                currentOnValueChangeFinished?.invoke()
                                thumbState.finishRelease(releasedFraction)
                                scope.launch {
                                    if (reduceMotion) {
                                        edgeOvershootPx.snapTo(0f)
                                    } else {
                                        edgeOvershootPx.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = 0.68f,
                                                stiffness = IosMotion.scaledStiffness(480f)
                                            )
                                        )
                                    }
                                }
                            }
                            break
                        }

                        if (change.isConsumed) {
                            if (isDragging) {
                                thumbState.dragging = false
                                thumbState.resetVelocity()
                                thumbState.finishRelease(currentTargetFraction)
                                scope.launch {
                                    if (reduceMotion) {
                                        edgeOvershootPx.snapTo(0f)
                                    } else {
                                        edgeOvershootPx.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = 0.68f,
                                                stiffness = IosMotion.scaledStiffness(480f)
                                            )
                                        )
                                    }
                                }
                            }
                            break
                        }

                        if (!isDragging) {
                            val dx = change.position.x - down.position.x
                            val dy = change.position.y - down.position.y
                            val isVerticalFirst = abs(dy) > touchSlop * 0.65f && abs(dy) > abs(dx) * 1.15f
                            val isDeliberateHorizontal = abs(dx) > touchSlop * 1.1f && abs(dx) > abs(dy) * 1.6f
                            if (isVerticalFirst) {
                                // Vertical scroll won first — yield immediately without consuming events.
                                break
                            } else if (isDeliberateHorizontal) {
                                engageDrag(change.position, change.uptimeMillis)
                                change.consume()
                            }
                        } else {
                            if (width > 0f && width.isFinite()) {
                                val rawLinear = if (isRtl) 1f - (change.position.x / width) else (change.position.x / width)
                                val nextFraction = rawLinear.coerceIn(0f, 1f)
                                val overshootPx = when {
                                    rawLinear < 0f -> ((rawLinear * width) * 0.20f).coerceIn(-maxOvershootPx, 0f)
                                    rawLinear > 1f -> (((rawLinear - 1f) * width) * 0.20f).coerceIn(0f, maxOvershootPx)
                                    else -> 0f
                                }
                                scope.launch {
                                    edgeOvershootPx.snapTo(if (reduceMotion) 0f else overshootPx)
                                }
                                thumbState.snapValue(nextFraction)
                                currentOnValueChange(fractionToValue(nextFraction))
                                if (velocityTracker != null) {
                                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                                    val pixelVelocity = velocityTracker.calculateVelocity().x
                                    val fractionVelocity = (pixelVelocity / width) * direction
                                    if (fractionVelocity.isFinite()) {
                                        thumbState.snapVelocity(fractionVelocity)
                                    }
                                }
                            }
                            change.consume()
                        }
                    }
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val trackModifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .height(SLIDER_TRACK_HEIGHT)
            .then(
                if (glassSupported) {
                    Modifier.layerBackdrop(trackBackdrop)
                } else {
                    Modifier
                }
            )
            .clip(capsuleShape)
            .drawBehind {
                drawRect(color = inactiveColor)
                val progress = thumbState.animatedValue
                val fillWidth = size.width * progress
                if (fillWidth > 0f) {
                    val startX = if (isRtl) size.width - fillWidth else 0f
                    drawRect(
                        color = activeColor,
                        topLeft = Offset(startX, 0f),
                        size = Size(fillWidth, size.height),
                    )
                }
            }

        Box(modifier = trackModifier)

        if (glassSupported) {
            GlassDragThumb(
                state = thumbState,
                thumbSize = GLASS_THUMB_SIZE,
                travelPx = trackWidthPx,
                value = targetFraction,
                enabled = enabled,
                reduceMotion = reduceMotion,
                velocityDivisor = SLIDER_VELOCITY_DIVISOR,
                backdrop = vendoredBackdrop,
                trackBackdrop = trackBackdrop,
                trackScaleMax = SLIDER_TRACK_SCALE_MAX,
                lensHeight = SLIDER_LENS_HEIGHT,
                lensAmount = SLIDER_LENS_AMOUNT,
                shadowAlpha = if (enabled) 0.15f else 0.05f,
                translationX = { fraction ->
                    sliderThumbTranslationX(trackWidthPx, fraction)
                },
                onValueChange = { nextFraction ->
                    currentOnValueChange(fractionToValue(nextFraction))
                },
                onRelease = { releasedFraction ->
                    haptics.play(Haptic.Tick, HapticArea.SWITCHES_AND_SLIDERS)
                    currentOnValueChangeFinished?.invoke()
                    releasedFraction
                },
                extraTranslationX = {
                    val v = edgeOvershootPx.value
                    if (isRtl) -v else v
                },
            )
        } else {
            val fallbackScale by animateFloatAsState(
                targetValue = if (thumbState.dragging) 1.14f else 1f,
                animationSpec = if (reduceMotion) {
                    snap()
                } else {
                    spring(dampingRatio = 0.68f, stiffness = IosMotion.scaledStiffness(480f))
                },
                label = "sliderFallbackThumbScale"
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(GLASS_THUMB_SIZE)
                    .graphicsLayer {
                        val ltrOffset = sliderThumbTranslationX(trackWidthPx, thumbState.animatedValue)
                        val extra = edgeOvershootPx.value
                        translationX = if (isRtl) -(ltrOffset + extra) else (ltrOffset + extra)
                        scaleX = fallbackScale
                        scaleY = fallbackScale
                    }
                    .shadow(elevation = 4.dp, shape = capsuleShape)
                    .background(color = Color.White, shape = capsuleShape),
            )
        }
    }
}
