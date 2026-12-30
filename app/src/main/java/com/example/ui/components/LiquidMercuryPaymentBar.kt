package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences
import kotlinx.coroutines.launch

/**
 * Single-pass 120fps Canvas payment progress bar with "Liquid Mercury Fill + Tip Glow":
 * - Smoothly fills from 0% to [targetProgress] and settles calmly with zero ongoing GPU work.
 * - Lights up a soft radial liquid bead glow on the leading edge while filling, then fades it out.
 * - Runs one crisp specular sheen sweep when a booking reaches 100% paid (`>= 0.995f`).
 * - Honors [DisplayPreferences.paymentBarAnimationEnabled] and reduced-motion preferences.
 */
@Composable
fun LiquidMercuryPaymentBar(
    targetProgress: Float,
    fillColor: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = Color.Unspecified,
    barHeight: Dp = 6.dp,
    animationKey: Any = Unit
) {
    val context = LocalContext.current
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val target = targetProgress.coerceIn(0f, 1f)

    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    val shouldAnimate = DisplayPreferences.paymentBarAnimationEnabled && !reduceMotion

    val tertiaryHighlight = MaterialTheme.colorScheme.tertiary
    val resolvedTrackColor = when {
        trackColor != Color.Unspecified -> trackColor
        isDark || isAmoled -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f)
    }

    val progressAnim = remember(animationKey) {
        Animatable(if (shouldAnimate) 0f else target)
    }
    val tipGlowAlpha = remember(animationKey) { Animatable(0f) }
    val sheenProgress = remember(animationKey) { Animatable(0f) }
    val sheenClipPath = remember { Path() }

    LaunchedEffect(animationKey, target, shouldAnimate) {
        if (!shouldAnimate) {
            progressAnim.snapTo(target)
            tipGlowAlpha.snapTo(0f)
            sheenProgress.snapTo(0f)
            return@LaunchedEffect
        }
        if (target <= 0.001f) {
            progressAnim.snapTo(0f)
            tipGlowAlpha.snapTo(0f)
            sheenProgress.snapTo(0f)
            return@LaunchedEffect
        }

        val delta = kotlin.math.abs(target - progressAnim.value)
        if (delta <= 0.001f && tipGlowAlpha.value <= 0.01f) {
            return@LaunchedEffect
        }

        // Light up the leading-edge mercury bead while flowing toward target.
        launch { tipGlowAlpha.animateTo(1f, tween(durationMillis = 120)) }

        val durationMs = (520 + (target * 340f).toInt()).coerceIn(520, 860)
        progressAnim.animateTo(
            targetValue = target,
            animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
        )

        // Settle the bead glow smoothly to zero so idle cards cost zero GPU frames.
        tipGlowAlpha.animateTo(0f, tween(durationMillis = 260))

        // For 100% Paid bookings, run one crisp specular sheen sweep and stop cleanly.
        if (target >= 0.995f) {
            sheenProgress.snapTo(0f)
            sheenProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
            )
            sheenProgress.snapTo(0f)
        } else {
            sheenProgress.snapTo(0f)
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
    ) {
        val h = size.height
        val w = size.width
        if (w <= 0f || h <= 0f) return@Canvas

        val radiusPx = h / 2f
        val cornerRadius = CornerRadius(radiusPx, radiusPx)

        // 1. Rounded capsule track
        drawRoundRect(
            color = resolvedTrackColor,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = cornerRadius
        )

        val progress = progressAnim.value.coerceIn(0f, 1f)
        if (progress > 0.002f) {
            val fillWidth = (w * progress).coerceIn(h, w)
            val fillSize = Size(fillWidth, h)

            // 2. Liquid fill gradient (deeper tail -> luminous leading edge)
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        fillColor.copy(alpha = 0.85f),
                        fillColor
                    ),
                    startX = 0f,
                    endX = fillWidth
                ),
                topLeft = Offset.Zero,
                size = fillSize,
                cornerRadius = cornerRadius
            )

            // 3. Hairline top specular lip inside the filled capsule
            val specHeight = (h * 0.24f).coerceAtLeast(1f)
            val specInset = (h * 0.16f).coerceAtLeast(0.5f)
            val specWidth = (fillWidth - specInset * 2f).coerceAtLeast(0f)
            if (specWidth > h * 0.5f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = if (isDark || isAmoled) 0.28f else 0.36f),
                    topLeft = Offset(specInset, h * 0.16f),
                    size = Size(specWidth, specHeight),
                    cornerRadius = CornerRadius(specHeight / 2f, specHeight / 2f)
                )
            }

            // 4. One-time specular sheen sweep when 100% Paid settles
            val sheen = sheenProgress.value
            if (sheen in 0.01f..0.99f) {
                sheenClipPath.reset()
                sheenClipPath.addRoundRect(
                    RoundRect(
                        left = 0f,
                        top = 0f,
                        right = fillWidth,
                        bottom = h,
                        cornerRadius = cornerRadius
                    )
                )
                clipPath(sheenClipPath) {
                    val bandWidth = (fillWidth * 0.28f).coerceAtLeast(h * 3f)
                    val bandStartX = -bandWidth + (fillWidth + bandWidth * 2f) * sheen
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                tertiaryHighlight.copy(alpha = 0.30f),
                                Color.White.copy(alpha = 0.38f),
                                Color.Transparent
                            ),
                            startX = bandStartX,
                            endX = bandStartX + bandWidth
                        ),
                        topLeft = Offset.Zero,
                        size = fillSize
                    )
                }
            }

            // 5. Radial liquid bead glow at leading edge (fades out once settled)
            val glowAlpha = tipGlowAlpha.value
            if (glowAlpha > 0.01f) {
                val glowRadius = h * 1.45f
                val tipCenter = Offset(fillWidth.coerceAtMost(w), h / 2f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.88f * glowAlpha),
                            tertiaryHighlight.copy(alpha = 0.42f * glowAlpha),
                            fillColor.copy(alpha = 0.25f * glowAlpha),
                            Color.Transparent
                        ),
                        center = tipCenter,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = tipCenter
                )
            }
        }
    }
}
