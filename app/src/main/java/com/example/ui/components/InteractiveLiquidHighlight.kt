package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.LiquidGlassEngine
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference

/**
 * Passive, zero-conflict 120fps Liquid Glass press-bulge and touch-point luminous glow
 * inspired by Kyant0/AndroidLiquidGlass.
 *
 * - Listens on [PointerEventPass.Initial] without consuming events so `clickable`,
 *   `IconButton`, ripples, and parent scrolling continue to work identically.
 * - Automatically disables itself in Material 3 Expressive mode, Pure Flat mode,
 *   when app animations are disabled, or when system reduced motion is enabled.
 * - Honors both Option 1 (`Current Glass`) and Option 2 (`Kyant0 Liquid Glass`),
 *   boosting the touch highlight rim glint by +18% under Option 2.
 */
fun Modifier.interactiveLiquidPress(
    shape: Shape = RoundedCornerShape(percent = 50),
    enabled: Boolean = true,
    maxScale: Float = 1.045f,
    isWidePill: Boolean = false
): Modifier = composed {
    val context = LocalContext.current
    val config = LocalLiquidGlassConfig.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val active = enabled &&
        LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        DisplayPreferences.animationsEnabled &&
        !reduceMotion

    if (!active) return@composed this

    val isDark = isAppInDarkMode() || isAppInAmoledMode()
    val isKyantCrystal = config.glassEngine == LiquidGlassEngine.KYANT0_LIQUID_GLASS
    val resolvedMaxScale = if (isWidePill) 1.035f else maxScale
    val basePeakAlpha = if (isDark) 0.26f else 0.38f
    val peakAlpha = (basePeakAlpha * if (isKyantCrystal) 1.18f else 1.0f).coerceIn(0f, 0.65f)
    val rimPeakAlpha = ((if (isDark) 0.22f else 0.34f) * if (isKyantCrystal) 1.18f else 1.0f).coerceIn(0f, 0.6f)

    var isPressed by remember { mutableStateOf(false) }
    var touchOffset by remember { mutableStateOf(Offset.Unspecified) }

    DisposableEffect(Unit) {
        onDispose {
            isPressed = false
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) resolvedMaxScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = 620f
        ),
        label = "InteractiveLiquidPressScale"
    )

    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(durationMillis = if (isPressed) 90 else 180),
        label = "InteractiveLiquidPressGlow"
    )

    val clipPath = remember { Path() }

    this
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val pointerId = down.id
                touchOffset = down.position
                isPressed = true

                try {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val activeChange = event.changes.firstOrNull { it.id == pointerId }
                        if (activeChange == null || !activeChange.pressed) {
                            break
                        }
                        touchOffset = activeChange.position
                    }
                } finally {
                    isPressed = false
                }
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawWithContent {
            drawContent()
            val alpha = glowAlpha
            if (alpha <= 0.005f || size.width <= 0f || size.height <= 0f) return@drawWithContent

            val center = if (touchOffset == Offset.Unspecified) {
                Offset(size.width * 0.5f, size.height * 0.5f)
            } else {
                touchOffset
            }
            val radius = (size.minDimension * 1.35f).coerceAtLeast(1f)
            val outline = shape.createOutline(size, layoutDirection, this)
            clipPath.reset()
            when (outline) {
                is Outline.Rectangle -> clipPath.addRect(outline.rect)
                is Outline.Rounded -> clipPath.addRoundRect(outline.roundRect)
                is Outline.Generic -> clipPath.addPath(outline.path)
            }

            clipPath(clipPath) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = peakAlpha * alpha),
                            Color.White.copy(alpha = peakAlpha * 0.38f * alpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius
                    ),
                    size = size
                )
                drawPath(
                    path = clipPath,
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = rimPeakAlpha * alpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius * 1.15f
                    ),
                    style = Stroke(width = (if (isKyantCrystal) 1.5.dp else 1.1.dp).toPx())
                )
            }
        }
}
