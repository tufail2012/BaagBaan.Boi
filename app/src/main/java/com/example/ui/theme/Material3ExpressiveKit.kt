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
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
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

/**
 * Semantic extended color roles for Pixel Material 3 Expressive look.
 * Strictly consumed when [MaterialLookPreference.enabled] is true.
 */
@Immutable
data class ExpressiveExtendedColors(
    val highlight: Color,
    val onHighlight: Color,
    val highlightContainer: Color,
    val onHighlightContainer: Color,
    val positive: Color,
    val onPositive: Color,
    val positiveContainer: Color,
    val onPositiveContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val mutedEyebrow: Color
)

fun defaultExpressiveExtendedColors(isDark: Boolean): ExpressiveExtendedColors =
    buildExpressiveExtendedColors(
        primary = if (isDark) Color(0xFFD0BCFF) else Color(0xFF6750A4),
        tertiary = if (isDark) Color(0xFFEFB8C8) else Color(0xFFB5437A),
        isDark = isDark,
        isAmoled = false
    )

val LocalExpressiveExtendedColors = staticCompositionLocalOf {
    defaultExpressiveExtendedColors(isDark = true)
}

fun buildExpressiveExtendedColors(
    primary: Color,
    tertiary: Color,
    isDark: Boolean,
    isAmoled: Boolean
): ExpressiveExtendedColors {
    return if (isDark || isAmoled) {
        ExpressiveExtendedColors(
            highlight = lerp(tertiary, Color.White, 0.22f),
            onHighlight = Color(0xFF111318),
            highlightContainer = lerp(
                if (isAmoled) Color(0xFF141418) else Color(0xFF1E1E24),
                tertiary,
                0.30f
            ),
            onHighlightContainer = lerp(Color.White, tertiary, 0.15f),
            positive = Color(0xFF6DD58C),
            onPositive = Color(0xFF003915),
            positiveContainer = Color(0xFF0F3D1E),
            onPositiveContainer = Color(0xFFC4EED0),
            warning = Color(0xFFFFB951),
            onWarning = Color(0xFF452B00),
            warningContainer = Color(0xFF422900),
            onWarningContainer = Color(0xFFFFDDB3),
            mutedEyebrow = lerp(Color(0xFF94A3B8), primary, 0.30f)
        )
    } else {
        ExpressiveExtendedColors(
            highlight = tertiary,
            onHighlight = getContrastingOnColor(tertiary),
            highlightContainer = lerp(Color.White, tertiary, 0.18f),
            onHighlightContainer = lerp(Color(0xFF111318), tertiary, 0.35f),
            positive = Color(0xFF146C2E),
            onPositive = Color.White,
            positiveContainer = Color(0xFFC4EED0),
            onPositiveContainer = Color(0xFF072711),
            warning = Color(0xFF8A5100),
            onWarning = Color.White,
            warningContainer = Color(0xFFFFE0B2),
            onWarningContainer = Color(0xFF2D1600),
            mutedEyebrow = lerp(Color(0xFF475569), primary, 0.25f)
        )
    }
}

/**
 * Harmonizes a [ColorScheme] with opaque Pixel Material 3 Expressive tonal containers
 * and distinct tinted surface container steps (keeping pure [Color.Black] on background,
 * surface, and surfaceContainerLowest when [isAmoled] is true).
 */
fun ColorScheme.toMaterial3ExpressiveScheme(
    primarySeed: Color,
    secondarySeed: Color,
    tertiarySeed: Color,
    isDark: Boolean,
    isAmoled: Boolean
): ColorScheme {
    return if (isDark || isAmoled) {
        copy(
            primaryContainer = lerp(Color(0xFF181B22), primarySeed, 0.30f),
            onPrimaryContainer = lerp(primarySeed, Color.White, 0.72f),
            secondaryContainer = lerp(Color(0xFF181B22), secondarySeed, 0.26f),
            onSecondaryContainer = lerp(secondarySeed, Color.White, 0.75f),
            tertiaryContainer = lerp(Color(0xFF181B22), tertiarySeed, 0.26f),
            onTertiaryContainer = lerp(tertiarySeed, Color.White, 0.75f),
            background = if (isAmoled) Color.Black else background,
            surface = if (isAmoled) Color.Black else lerp(Color(0xFF191B20), primarySeed, 0.055f),
            surfaceContainerLowest = if (isAmoled) Color.Black else lerp(Color(0xFF0C0E12), primarySeed, 0.03f),
            surfaceContainerLow = lerp(
                if (isAmoled) Color(0xFF0C0D10) else Color(0xFF191B20),
                primarySeed,
                if (isAmoled) 0.04f else 0.055f
            ),
            surfaceContainer = lerp(
                if (isAmoled) Color(0xFF14151A) else Color(0xFF20232A),
                secondarySeed,
                if (isAmoled) 0.055f else 0.065f
            ),
            surfaceContainerHigh = lerp(
                if (isAmoled) Color(0xFF1C1E24) else Color(0xFF282B34),
                secondarySeed,
                if (isAmoled) 0.07f else 0.08f
            ),
            surfaceContainerHighest = lerp(
                if (isAmoled) Color(0xFF252730) else Color(0xFF323642),
                secondarySeed,
                if (isAmoled) 0.085f else 0.095f
            ),
            outlineVariant = lerp(Color(0xFF333642), primarySeed, 0.14f).copy(alpha = 0.55f)
        )
    } else {
        copy(
            primaryContainer = lerp(Color.White, primarySeed, 0.14f),
            onPrimaryContainer = lerp(primarySeed, Color(0xFF0F172A), 0.35f),
            secondaryContainer = lerp(Color.White, secondarySeed, 0.16f),
            onSecondaryContainer = lerp(secondarySeed, Color(0xFF0F172A), 0.42f),
            tertiaryContainer = lerp(Color.White, tertiarySeed, 0.16f),
            onTertiaryContainer = lerp(tertiarySeed, Color(0xFF0F172A), 0.42f),
            background = lerp(Color(0xFFF5F6F8), primarySeed, 0.038f),
            surface = lerp(Color.White, primarySeed, 0.008f),
            surfaceContainerLowest = lerp(Color.White, primarySeed, 0.008f),
            surfaceContainerLow = lerp(Color(0xFFF7F8FA), secondarySeed, 0.045f),
            surfaceContainer = lerp(Color(0xFFF1F3F6), secondarySeed, 0.06f),
            surfaceContainerHigh = lerp(Color(0xFFE9ECF1), secondarySeed, 0.08f),
            surfaceContainerHighest = lerp(Color(0xFFE0E4EB), secondarySeed, 0.10f),
            outlineVariant = lerp(Color(0xFFCBD5E1), primarySeed, 0.18f).copy(alpha = 0.65f)
        )
    }
}

