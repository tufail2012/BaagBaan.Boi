package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class CompletionBurstEvent(
    val id: Long,
    val title: String,
    val subtitle: String? = null,
    val accentColor: Color? = null
)

/**
 * Controller for the centered milestone Completion Burst celebration badge.
 */
@Stable
class CompletionBurstController {
    private val idGenerator = AtomicLong(1L)
    private val _currentEvent = MutableStateFlow<CompletionBurstEvent?>(null)
    val currentEvent: StateFlow<CompletionBurstEvent?> = _currentEvent.asStateFlow()

    fun trigger(
        title: String,
        subtitle: String? = null,
        accentColor: Color? = null
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        _currentEvent.value = CompletionBurstEvent(
            id = idGenerator.getAndIncrement(),
            title = trimmedTitle,
            subtitle = subtitle?.trim()?.takeIf { it.isNotEmpty() },
            accentColor = accentColor
        )
    }

    fun dismiss() {
        _currentEvent.value = null
    }
}

val LocalCompletionBurstController = compositionLocalOf<CompletionBurstController?> { null }

/**
 * Centered non-blocking ~1050ms celebration badge rendered across Liquid Glass,
 * Material 3 Expressive, and Pure Flat/AMOLED modes.
 *
 * Phase 1 (0-320ms): sine-modulated liquid-rise wave fill inside a 72.dp circle + organic ring pulse.
 * Phase 2 (320-720ms): PathMeasure checkmark stroke draw + 8 radial burst dots + title/subtitle reveal.
 * Phase 3 (720-1050ms): smooth scale-out and fade-out exit.
 */
@Composable
fun CompletionBurstHost(
    controller: CompletionBurstController,
    modifier: Modifier = Modifier
) {
    val event by controller.currentEvent.collectAsState()
    val currentEvent = event ?: return
    val context = LocalContext.current

    // Respect master animation toggle, completion burst toggle, and OS reduced motion.
    if (!DisplayPreferences.animationsEnabled ||
        !DisplayPreferences.completionBurstAnimationEnabled ||
        IosMotion.isReducedMotion(context)
    ) {
        LaunchedEffect(currentEvent.id) {
            controller.dismiss()
        }
        return
    }

    val haptics = rememberHaptics()
    val containerAlpha = remember(currentEvent.id) { Animatable(0f) }
    val containerScale = remember(currentEvent.id) { Animatable(0.84f) }
    val liquidRise = remember(currentEvent.id) { Animatable(0f) }
    val wavePhase = remember(currentEvent.id) { Animatable(0f) }
    val blobPulse = remember(currentEvent.id) { Animatable(0f) }
    val checkProgress = remember(currentEvent.id) { Animatable(0f) }
    val dotsProgress = remember(currentEvent.id) { Animatable(0f) }
    val textAlpha = remember(currentEvent.id) { Animatable(0f) }

    LaunchedEffect(currentEvent.id) {
        // Phase 1 (0-320ms): Container entrance + sine liquid rise + organic ring pulse
        launch {
            containerAlpha.animateTo(1f, tween(durationMillis = 160, easing = FastOutSlowInEasing))
        }
        launch {
            containerScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.74f, stiffness = 400f)
            )
        }
        launch {
            wavePhase.animateTo(
                targetValue = (PI * 4.0).toFloat(),
                animationSpec = tween(durationMillis = 720, easing = LinearEasing)
            )
        }
        launch {
            blobPulse.animateTo(1f, tween(durationMillis = 180, easing = FastOutSlowInEasing))
            blobPulse.animateTo(0f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        }
        liquidRise.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing))

        // Phase 2 (320-720ms): PathMeasure checkmark draw + 8 radial dots + text reveal
        launch {
            dotsProgress.animateTo(1f, tween(durationMillis = 400, easing = FastOutSlowInEasing))
        }
        launch {
            textAlpha.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180)
            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
        }
        checkProgress.animateTo(1f, tween(durationMillis = 280, easing = FastOutSlowInEasing))

        // Hold briefly until 720ms mark
        delay(120)

        // Phase 3 (720-1050ms): Smooth scale-out + fade-out
        launch {
            containerScale.animateTo(0.90f, tween(durationMillis = 330, easing = FastOutSlowInEasing))
        }
        containerAlpha.animateTo(0f, tween(durationMillis = 330, easing = FastOutSlowInEasing))

        if (controller.currentEvent.value?.id == currentEvent.id) {
            controller.dismiss()
        }
    }

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val accent = currentEvent.accentColor ?: Color(0xFF10B981)
    val burstHighlightColor = MaterialTheme.colorScheme.tertiary
    val titleColor = MaterialTheme.colorScheme.onSurface
    val subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant
    val badgeShape = RoundedCornerShape(28.dp)

    Column(
        modifier = modifier
            .widthIn(min = 188.dp, max = 264.dp)
            .graphicsLayer {
                alpha = containerAlpha.value
                scaleX = containerScale.value
                scaleY = containerScale.value
            }
            .morphDialogGlassSurface(shape = badgeShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { controller.dismiss() }
            )
            .padding(horizontal = 24.dp, vertical = 22.dp)
            .testTag("completion_burst_badge"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(modifier = Modifier.size(96.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val circleRadius = 36.dp.toPx()

            // Organic blob-ring stroke pulse (Phase 1)
            val ringPath = Path()
            val ringSteps = 48
            val pulseAmp = blobPulse.value * 3.5.dp.toPx()
            for (i in 0..ringSteps) {
                val angle = (i.toDouble() / ringSteps) * 2.0 * PI
                val r = circleRadius + 3.dp.toPx() +
                    pulseAmp * sin(angle * 3.0 + wavePhase.value).toFloat()
                val px = center.x + cos(angle).toFloat() * r
                val py = center.y + sin(angle).toFloat() * r
                if (i == 0) ringPath.moveTo(px, py) else ringPath.lineTo(px, py)
            }
            ringPath.close()
            drawPath(
                path = ringPath,
                color = burstHighlightColor.copy(alpha = 0.24f + blobPulse.value * 0.26f),
                style = Stroke(width = 2.dp.toPx())
            )

            // 8 radial burst dots expanding outward and fading (Phase 2)
            val dpVal = dotsProgress.value
            if (dpVal > 0f && dpVal < 1f) {
                val dotAlpha = (1f - dpVal).coerceIn(0f, 1f)
                val dotRadius = (3.4f - dpVal * 1.4f).coerceAtLeast(1f).dp.toPx()
                val travelDist = circleRadius + 5.dp.toPx() + dpVal * 12.dp.toPx()
                for (i in 0 until 8) {
                    val angle = i * (PI / 4.0) - (PI / 2.0)
                    val dotPos = Offset(
                        x = center.x + cos(angle).toFloat() * travelDist,
                        y = center.y + sin(angle).toFloat() * travelDist
                    )
                    drawCircle(
                        color = (if (i % 2 == 0) accent else burstHighlightColor).copy(alpha = dotAlpha * 0.85f),
                        radius = dotRadius,
                        center = dotPos
                    )
                }
            }

            // Base subtle circle backdrop inside 72.dp bounds
            drawCircle(
                color = accent.copy(alpha = 0.12f),
                radius = circleRadius,
                center = center
            )

            // Sine-modulated liquid-rise wave fill clipped to the 72.dp circle
            val clipCircle = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = center.x - circleRadius,
                        top = center.y - circleRadius,
                        right = center.x + circleRadius,
                        bottom = center.y + circleRadius
                    )
                )
            }
            val rise = liquidRise.value.coerceIn(0f, 1f)
            if (rise > 0f) {
                clipPath(clipCircle) {
                    if (rise >= 0.99f) {
                        drawCircle(
                            color = accent,
                            radius = circleRadius + 1f,
                            center = center
                        )
                    } else {
                        val circleTop = center.y - circleRadius
                        val circleBottom = center.y + circleRadius
                        val waterY = circleBottom - (circleRadius * 2f * rise)
                        val waveAmp = (1f - rise * 0.65f) * 5.dp.toPx()
                        val leftX = center.x - circleRadius - 2f
                        val rightX = center.x + circleRadius + 2f
                        val wavePath = Path().apply {
                            moveTo(leftX, circleBottom + 2f)
                            lineTo(leftX, waterY)
                            val segments = 24
                            for (i in 0..segments) {
                                val frac = i.toFloat() / segments
                                val x = leftX + (rightX - leftX) * frac
                                val y = waterY + sin(frac * PI * 2.0 + wavePhase.value).toFloat() * waveAmp
                                lineTo(x, y)
                            }
                            lineTo(rightX, circleBottom + 2f)
                            close()
                        }
                        drawPath(path = wavePath, color = accent)
                    }
                }
            }

            // Animated checkmark drawn via PathMeasure
            val ck = checkProgress.value.coerceIn(0f, 1f)
            if (ck > 0f) {
                val r = circleRadius
                val fullCheck = Path().apply {
                    moveTo(center.x - r * 0.42f, center.y + r * 0.04f)
                    lineTo(center.x - r * 0.12f, center.y + r * 0.34f)
                    lineTo(center.x + r * 0.44f, center.y - r * 0.28f)
                }
                val pm = PathMeasure()
                pm.setPath(fullCheck, false)
                val seg = Path()
                pm.getSegment(0f, pm.length * ck, seg, true)
                drawPath(
                    path = seg,
                    color = Color.White,
                    style = Stroke(
                        width = 4.2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        Column(
            modifier = Modifier.graphicsLayer {
                alpha = textAlpha.value
                translationY = (1f - textAlpha.value) * 6.dp.toPx()
            },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = currentEvent.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!currentEvent.subtitle.isNullOrBlank()) {
                Text(
                    text = currentEvent.subtitle,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = subtitleColor,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
