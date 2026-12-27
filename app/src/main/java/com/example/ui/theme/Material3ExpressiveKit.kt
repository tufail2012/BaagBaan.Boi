package com.example.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.animation.IosMotion

/**
 * Pixel Material 3 Expressive motion & shape kit.
 * Strictly gated behind [MaterialLookPreference.enabled] so Liquid Glass and
 * Pure Flat modes remain completely untouched.
 */
object ExpressiveSprings {
    /** Fast spatial spring for crisp press morphs, toggles, and segment pills. */
    fun <T> fastSpatial(): SpringSpec<T> = spring(
        dampingRatio = 0.62f,
        stiffness = 780f
    )

    /** Default spatial spring for cards, rolling digits, and larger layout motion. */
    fun <T> defaultSpatial(): SpringSpec<T> = spring(
        dampingRatio = 0.72f,
        stiffness = 380f
    )

    /** Critically damped effects spring for color, opacity, and tonal transitions. */
    fun <T> effects(): SpringSpec<T> = spring(
        dampingRatio = 1.0f,
        stiffness = 500f
    )
}

/**
 * Expressive press-to-tighten corner shape morph + subtle scale feedback.
 * No-op when [MaterialLookPreference.enabled] is false.
 */
fun Modifier.expressivePressMorph(
    interactionSource: MutableInteractionSource,
    restingCornerDp: Dp = 24.dp,
    pressedCornerDp: Dp = 12.dp,
    pressedScale: Float = 0.965f
): Modifier = composed {
    if (!MaterialLookPreference.enabled) return@composed this

    val context = LocalContext.current
    val reduceMotion = IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    val isPressed by interactionSource.collectIsPressedAsState()

    val safeResting = restingCornerDp.coerceAtLeast(0.dp)
    val safePressed = pressedCornerDp.coerceAtLeast(0.dp)

    val cornerDp by animateDpAsState(
        targetValue = (if (isPressed) safePressed else safeResting).coerceAtLeast(0.dp),
        animationSpec = if (reduceMotion) snap() else ExpressiveSprings.fastSpatial(),
        label = "expressive_press_corner"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) pressedScale else 1f,
        animationSpec = if (reduceMotion) snap() else ExpressiveSprings.fastSpatial(),
        label = "expressive_press_scale"
    )

    this.graphicsLayer {
        val clampedCorner = cornerDp.coerceAtLeast(0.dp)
        scaleX = scale
        scaleY = scale
        shape = RoundedCornerShape(clampedCorner)
        clip = true
    }
}

/**
 * Subtle draw-phase scale pulse (`1f -> 1.045f -> 1f`) when [triggerKey] changes,
 * skipping initial composition. No-op when [MaterialLookPreference.enabled] is false.
 */
fun Modifier.expressiveStatePulse(triggerKey: Any?): Modifier = composed {
    if (!MaterialLookPreference.enabled) return@composed this

    val context = LocalContext.current
    val reduceMotion = IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    var hasComposed by remember { mutableStateOf(false) }
    val pulseScale = remember { Animatable(1f) }

    LaunchedEffect(triggerKey) {
        if (!hasComposed) {
            hasComposed = true
            return@LaunchedEffect
        }
        if (reduceMotion) {
            pulseScale.snapTo(1f)
            return@LaunchedEffect
        }
        pulseScale.animateTo(
            targetValue = 1.045f,
            animationSpec = ExpressiveSprings.fastSpatial()
        )
        pulseScale.animateTo(
            targetValue = 1f,
            animationSpec = ExpressiveSprings.defaultSpatial()
        )
    }

    this.graphicsLayer {
        val s = pulseScale.value
        scaleX = s
        scaleY = s
    }
}

/**
 * Digit-by-digit vertical rolling odometer text for Material 3 Expressive mode.
 * Falls back cleanly to standard [Text] when [MaterialLookPreference.enabled] is false
 * or motion is reduced/disabled.
 */
@Composable
fun ExpressiveDigitRoll(
    text: String,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    color: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    textAlign: TextAlign? = null,
    softWrap: Boolean = false
) {
    val context = LocalContext.current
    val reduceMotion = IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    val resolvedStyle = remember(style, fontWeight) {
        val withTnum = if (style.fontFeatureSettings.isNullOrEmpty()) {
            style.copy(fontFeatureSettings = "tnum")
        } else {
            style
        }
        if (fontWeight != null) withTnum.copy(fontWeight = fontWeight) else withTnum
    }

    if (!MaterialLookPreference.enabled || reduceMotion) {
        Text(
            text = text,
            style = resolvedStyle,
            color = color,
            modifier = modifier,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign,
            softWrap = softWrap
        )
        return
    }

    val currentNumeric = remember(text) { parseExpressiveNumericValue(text) }
    var previousNumeric by remember { mutableStateOf(currentNumeric) }
    val isIncreasing = currentNumeric >= previousNumeric

    SideEffect {
        previousNumeric = currentNumeric
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        text.forEachIndexed { index, ch ->
            if (ch.isDigit()) {
                AnimatedContent(
                    targetState = ch,
                    transitionSpec = {
                        val direction = if (isIncreasing) 1 else -1
                        (slideInVertically(
                            animationSpec = ExpressiveSprings.defaultSpatial(),
                            initialOffsetY = { fullHeight -> direction * fullHeight }
                        ) + fadeIn(animationSpec = ExpressiveSprings.effects()))
                            .togetherWith(
                                slideOutVertically(
                                    animationSpec = ExpressiveSprings.defaultSpatial(),
                                    targetOffsetY = { fullHeight -> -direction * fullHeight }
                                ) + fadeOut(animationSpec = ExpressiveSprings.effects())
                            ) using SizeTransform(clip = true)
                    },
                    label = "expressive_digit_$index"
                ) { digit ->
                    Text(
                        text = digit.toString(),
                        style = resolvedStyle,
                        color = color,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            } else {
                Text(
                    text = ch.toString(),
                    style = resolvedStyle,
                    color = color,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

private fun parseExpressiveNumericValue(raw: String): Double {
    val cleaned = buildString(raw.length) {
        var seenDot = false
        for (ch in raw) {
            when {
                ch.isDigit() -> append(ch)
                ch == '-' && isEmpty() -> append(ch)
                ch == '.' && !seenDot -> {
                    seenDot = true
                    append(ch)
                }
            }
        }
    }
    return cleaned.toDoubleOrNull() ?: 0.0
}
