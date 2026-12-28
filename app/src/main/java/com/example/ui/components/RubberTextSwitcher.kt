package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.animation.IosMotion
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import kotlin.math.abs
import kotlin.math.tanh
import kotlinx.coroutines.launch

/**
 * Physics state for [RubberTextSwitcher] holding the non-linear damped horizontal
 * drag offset and snappy tap-to-cycle elastic stretch pulse.
 */
@Stable
class RubberDragState(initialMaxPullPx: Float = 120f) {
    val offsetX = Animatable(0f)
    val stretchPulse = Animatable(0f)
    var maxPullPx: Float = initialMaxPullPx.coerceAtLeast(1f)
        internal set

    fun rubberDamp(rawDeltaPx: Float, limitPx: Float = maxPullPx): Float {
        val safeMax = limitPx.coerceAtLeast(1f)
        return (safeMax * tanh((rawDeltaPx / safeMax).toDouble())).toFloat()
    }

    val normalizedProgress: Float
        get() = (offsetX.value / maxPullPx.coerceAtLeast(1f)).coerceIn(-1f, 1f)
}

@Composable
fun rememberRubberDragState(): RubberDragState {
    val density = LocalDensity.current
    val maxPullPx = with(density) { 46.dp.toPx() }
    return remember { RubberDragState(maxPullPx) }.also { state ->
        state.maxPullPx = maxPullPx
    }
}

/**
 * Elastic rubber-band text switcher supporting:
 * - Instant tap to cycle forward with a brief elastic snap + crossfade.
 * - Long-press & horizontal drag (zero conflict with parent `LazyRow` scrolling)
 *   to stretch elastically and preview/commit previous or next options.
 *
 * Automatically degrades to a plain static clickable label when disabled or when
 * reduced motion is enabled.
 */
@Composable
fun RubberTextSwitcher(
    currentLabel: String,
    previousLabel: String,
    nextLabel: String,
    onStepNext: () -> Unit,
    onStepPrevious: () -> Unit,
    textColor: Color,
    textStyle: TextStyle = MaterialTheme.typography.labelMedium,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val animateEnabled = DisplayPreferences.rubberTextEnabled &&
        DisplayPreferences.animationsEnabled &&
        !reduceMotion

    val currentOnStepNext by rememberUpdatedState(onStepNext)
    val currentOnStepPrev by rememberUpdatedState(onStepPrevious)

    if (!animateEnabled) {
        Row(
            modifier = modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                currentOnStepNext()
            },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            leadingIcon?.invoke()
            Text(
                text = currentLabel,
                style = textStyle,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        return
    }

    val rubberState = rememberRubberDragState()
    val coroutineScope = rememberCoroutineScope()
    var lastDirection by remember { mutableIntStateOf(1) }
    var isDragging by remember { mutableStateOf(false) }
    var rawDragX by remember { mutableFloatStateOf(0f) }
    var didCrossThreshold by remember { mutableStateOf(false) }

    val commitThreshold = 0.55f

    Row(
        modifier = modifier
            .pointerInput(rubberState) {
                detectDragGesturesAfterLongPress(
                    onDragStart = {
                        isDragging = true
                        rawDragX = 0f
                        didCrossThreshold = false
                        haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        rawDragX += dragAmount.x
                        val damped = rubberState.rubberDamp(rawDragX, rubberState.maxPullPx)
                        val progress = abs(damped / rubberState.maxPullPx.coerceAtLeast(1f))
                        if (progress >= commitThreshold && !didCrossThreshold) {
                            didCrossThreshold = true
                            haptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                        } else if (progress < commitThreshold * 0.8f && didCrossThreshold) {
                            didCrossThreshold = false
                        }
                        coroutineScope.launch {
                            rubberState.offsetX.snapTo(damped)
                        }
                    },
                    onDragEnd = {
                        val finalProgress = rubberState.normalizedProgress
                        isDragging = false
                        rawDragX = 0f
                        didCrossThreshold = false
                        coroutineScope.launch {
                            rubberState.offsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                        when {
                            finalProgress <= -commitThreshold -> {
                                lastDirection = 1
                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                currentOnStepNext()
                            }
                            finalProgress >= commitThreshold -> {
                                lastDirection = -1
                                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                currentOnStepPrev()
                            }
                        }
                    },
                    onDragCancel = {
                        isDragging = false
                        rawDragX = 0f
                        didCrossThreshold = false
                        coroutineScope.launch {
                            rubberState.offsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                    }
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                lastDirection = 1
                haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                currentOnStepNext()
                coroutineScope.launch {
                    rubberState.stretchPulse.snapTo(0f)
                    rubberState.stretchPulse.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 70)
                    )
                    rubberState.stretchPulse.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        leadingIcon?.invoke()

        Box(
            modifier = Modifier.graphicsLayer {
                val dragProg = rubberState.normalizedProgress
                val pulse = rubberState.stretchPulse.value
                val stretchMag = maxOf(abs(dragProg), pulse * 0.55f)
                translationX = rubberState.offsetX.value + (if (lastDirection >= 0) -1f else 1f) * pulse * 5f
                scaleX = 1f + stretchMag * 0.16f
                scaleY = 1f - stretchMag * 0.06f
            },
            contentAlignment = Alignment.Center
        ) {
            val dragProg = rubberState.normalizedProgress
            val previewProgress = ((abs(dragProg) - 0.18f) / 0.42f).coerceIn(0f, 1f)
            val showPreview = isDragging && previewProgress > 0.01f
            val previewText = if (dragProg < 0f) nextLabel else previousLabel

            // Current label fades smoothly out while long-press dragging toward next/previous
            Box(
                modifier = Modifier.graphicsLayer {
                    alpha = if (showPreview) (1f - previewProgress).coerceIn(0f, 1f) else 1f
                }
            ) {
                AnimatedContent(
                    targetState = currentLabel,
                    transitionSpec = {
                        val dir = if (lastDirection >= 0) 1 else -1
                        (slideInHorizontally(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            initialOffsetX = { fullWidth -> (fullWidth * 0.42f * dir).toInt() }
                        ) + fadeIn(animationSpec = tween(140))) togetherWith
                            (slideOutHorizontally(
                                animationSpec = tween(110),
                                targetOffsetX = { fullWidth -> (-fullWidth * 0.36f * dir).toInt() }
                            ) + fadeOut(animationSpec = tween(90)))
                    },
                    label = "rubberTextContent"
                ) { targetLabel ->
                    Text(
                        text = targetLabel,
                        style = textStyle,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Live neighbor label preview faded in as the rubber band stretches toward commit
            if (showPreview) {
                Text(
                    text = previewText,
                    style = textStyle,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer {
                        alpha = previewProgress
                        translationX = (if (dragProg < 0f) 1f else -1f) * (1f - previewProgress) * 14f
                    }
                )
            }
        }
    }
}
