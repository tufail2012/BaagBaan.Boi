package com.example.ui.components.security

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.isAppInAmoledMode
import com.example.ui.components.isAppInDarkMode
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.components.backdrop.backdrops.LayerBackdrop
import kotlinx.coroutines.delay
import kotlin.math.hypot

data class PatternDot(val row: Int, val col: Int) {
    val id: Int get() = row * 3 + col
}

private val PatternErrorRed = Color(0xFFFF453A)

@Composable
fun PatternLockView(
    onPatternCompleted: (List<Int>) -> Unit,
    isError: Boolean = false,
    errorMessage: String? = null,
    backdrop: LayerBackdrop? = null,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val selectedDots = remember { mutableStateListOf<PatternDot>() }
    var currentTouchPosition by remember { mutableStateOf<Offset?>(null) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val activeColor = if (isError) PatternErrorRed else primaryColor
    val dotFillColor = if (isDark || isAmoled) Color.White.copy(alpha = 0.14f) else Color.White
    val dotRimColor = if (isDark || isAmoled) Color.White.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.16f)
    val plateBg = if (isDark || isAmoled) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.72f)
    val plateBorder = if (isDark || isAmoled) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.06f)

    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(isError, errorMessage) {
        if (isError || !errorMessage.isNullOrBlank()) {
            haptics.play(Haptic.Error)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 360
                    0f at 0
                    -14f at 50
                    14f at 110
                    -10f at 180
                    10f at 240
                    -5f at 300
                    0f at 360
                }
            )
            delay(250)
            selectedDots.clear()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val plateShape = RoundedCornerShape(28.dp)
        Box(
            modifier = Modifier
                .size(286.dp)
                .graphicsLayer { translationX = shakeOffset.value.dp.toPx() }
                .appLockGlassSurface(
                    shape = plateShape,
                    backdrop = backdrop,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    fallbackBg = plateBg,
                    fallbackBorder = plateBorder,
                    accentBorder = if (isError) PatternErrorRed.copy(alpha = 0.65f) else null
                )
                .padding(8.dp)
                .testTag("pattern_lock_canvas")
                .pointerInput(isError) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            selectedDots.clear()
                            val dot = findClosestDot(offset, size.width.toFloat(), size.height.toFloat())
                            if (dot != null) {
                                selectedDots.add(dot)
                                haptics.play(Haptic.Tick)
                            }
                            currentTouchPosition = offset
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val offset = change.position
                            currentTouchPosition = offset
                            val dot = findClosestDot(offset, size.width.toFloat(), size.height.toFloat())
                            if (dot != null && !selectedDots.contains(dot)) {
                                selectedDots.add(dot)
                                haptics.play(Haptic.Tick)
                            }
                        },
                        onDragEnd = {
                            currentTouchPosition = null
                            if (selectedDots.isNotEmpty()) {
                                onPatternCompleted(selectedDots.map { it.id })
                            }
                        },
                        onDragCancel = {
                            currentTouchPosition = null
                            selectedDots.clear()
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.size(270.dp)) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val dotOuterRadius = 11.dp.toPx()
                val activeDotRadius = 12.dp.toPx()
                val haloRadius = 26.dp.toPx()
                val lineWidth = 4.dp.toPx()

                fun getDotCenter(dot: PatternDot): Offset {
                    val x = (dot.col + 0.5f) * (canvasWidth / 3f)
                    val y = (dot.row + 0.5f) * (canvasHeight / 3f)
                    return Offset(x, y)
                }

                // Soft glowing outer trail + crisp core line between selected dots
                for (i in 0 until selectedDots.size - 1) {
                    val start = getDotCenter(selectedDots[i])
                    val end = getDotCenter(selectedDots[i + 1])
                    drawLine(
                        color = activeColor.copy(alpha = 0.24f),
                        start = start,
                        end = end,
                        strokeWidth = lineWidth * 2.4f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = activeColor,
                        start = start,
                        end = end,
                        strokeWidth = lineWidth,
                        cap = StrokeCap.Round
                    )
                }

                // Active elastic trail to current finger position
                currentTouchPosition?.let { touchPos ->
                    if (selectedDots.isNotEmpty()) {
                        val lastDotCenter = getDotCenter(selectedDots.last())
                        drawLine(
                            color = activeColor.copy(alpha = 0.65f),
                            start = lastDotCenter,
                            end = touchPos,
                            strokeWidth = lineWidth,
                            cap = StrokeCap.Round
                        )
                    }
                }

                // 3x3 frosted glass dots
                for (row in 0..2) {
                    for (col in 0..2) {
                        val dot = PatternDot(row, col)
                        val center = getDotCenter(dot)
                        val isSelected = selectedDots.contains(dot)

                        if (isSelected) {
                            drawCircle(
                                color = activeColor.copy(alpha = 0.20f),
                                radius = haloRadius,
                                center = center
                            )
                            drawCircle(
                                color = activeColor.copy(alpha = 0.45f),
                                radius = haloRadius * 0.72f,
                                center = center,
                                style = Stroke(width = 1.dp.toPx())
                            )
                            drawCircle(
                                color = activeColor,
                                radius = activeDotRadius,
                                center = center
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.85f),
                                radius = 4.dp.toPx(),
                                center = center
                            )
                        } else {
                            drawCircle(
                                color = dotFillColor,
                                radius = dotOuterRadius,
                                center = center
                            )
                            drawCircle(
                                color = dotRimColor,
                                radius = dotOuterRadius,
                                center = center,
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun findClosestDot(touch: Offset, width: Float, height: Float, thresholdDp: Float = 44f): PatternDot? {
    val hitRadiusPx = thresholdDp * 2.5f
    for (row in 0..2) {
        for (col in 0..2) {
            val cx = (col + 0.5f) * (width / 3f)
            val cy = (row + 0.5f) * (height / 3f)
            val distance = hypot(touch.x - cx, touch.y - cy)
            if (distance <= hitRadiusPx) {
                return PatternDot(row, col)
            }
        }
    }
    return null
}
