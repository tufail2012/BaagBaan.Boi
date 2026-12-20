package com.example.ui.animation

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.MaterialLookPreference
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Shared iOS-style motion and animation specifications for Baagbaan Boi.
 */
object IosMotion {
    const val PressDampingRatio: Float = 0.6f
    const val PressStiffness: Float = Spring.StiffnessMedium

    val PressSpring = spring<Float>(
        dampingRatio = PressDampingRatio,
        stiffness = PressStiffness
    )

    const val EnterDampingRatio: Float = 0.6f
    const val EnterStiffness: Float = Spring.StiffnessMedium

    val EnterSpring = spring<Float>(
        dampingRatio = EnterDampingRatio,
        stiffness = EnterStiffness
    )

    val ScreenTransitionEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    const val ScreenTransitionDurationMillis: Int = 350

    val ScreenSlideSpec = tween<IntOffset>(
        durationMillis = ScreenTransitionDurationMillis,
        easing = ScreenTransitionEasing
    )

    val ScreenFadeSpec = tween<Float>(
        durationMillis = ScreenTransitionDurationMillis,
        easing = ScreenTransitionEasing
    )

    /**
     * Checks if the user or system has enabled reduced motion / disabled animations.
     */
    fun isReducedMotion(context: Context): Boolean {
        return try {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
            )
            scale == 0f
        } catch (_: Exception) {
            false
        }
    }

    private fun scaledStiffness(baseStiffness: Float): Float {
        val style = DisplayPreferences.motionStyle
        val speed = DisplayPreferences.animationSpeed.coerceIn(
            DisplayPreferences.MIN_ANIMATION_SPEED,
            DisplayPreferences.MAX_ANIMATION_SPEED
        )
        return (baseStiffness * style.stiffnessMultiplier * speed * speed).coerceAtLeast(60f)
    }

    private fun shouldSkipMotion(reducedMotion: Boolean): Boolean =
        reducedMotion || !DisplayPreferences.animationsEnabled

    // Dynamic Mochy-Music physics spring tokens responding live to Motion & Feel Studio
    val NavSlide
        get() = spring<IntOffset>(
            dampingRatio = DisplayPreferences.motionStyle.dampingRatio,
            stiffness = scaledStiffness(420f)
        )

    val NavFade
        get() = spring<Float>(
            dampingRatio = DisplayPreferences.motionStyle.dampingRatio.coerceAtLeast(0.95f),
            stiffness = scaledStiffness(480f)
        )

    fun navSlideSpec(): SpringSpec<IntOffset> = NavSlide

    fun navFadeSpec(): SpringSpec<Float> = NavFade

    fun tabPagerSpring(): SpringSpec<Float> {
        val damping = (0.88f + (DisplayPreferences.motionStyle.dampingRatio - 0.78f) * 0.45f)
            .coerceIn(0.76f, 0.98f)
        return spring(
            dampingRatio = damping,
            stiffness = scaledStiffness(380f)
        )
    }

    val SheetSpring
        get() = spring<Float>(
            dampingRatio = DisplayPreferences.motionStyle.dampingRatio,
            stiffness = scaledStiffness(340f),
            visibilityThreshold = 0.0005f
        )

    val HeaderSpring
        get() = spring<Float>(
            dampingRatio = DisplayPreferences.motionStyle.dampingRatio.coerceAtLeast(0.84f),
            stiffness = scaledStiffness(360f),
            visibilityThreshold = 0.001f
        )

    val MorphSpring
        get() = spring<Float>(
            dampingRatio = DisplayPreferences.motionStyle.dampingRatio,
            stiffness = scaledStiffness(300f),
            visibilityThreshold = 0.0005f
        )

    val SnappySpring
        get() = spring<Float>(
            dampingRatio = DisplayPreferences.motionStyle.dampingRatio,
            stiffness = scaledStiffness(460f),
            visibilityThreshold = 0.001f
        )

    val ExpressivePressSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    val ExpressiveEnterSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    val ExpressiveSlideSpring = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    /**
     * Forward screen transition using dynamic Motion & Feel physics springs:
     * incoming screen glides in from +1/8th width while outgoing glides out to -1/8th width,
     * paired with smooth fade.
     */
    fun forwardTransition(reducedMotion: Boolean = false): ContentTransform {
        if (shouldSkipMotion(reducedMotion)) {
            return fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
        }
        val slideSpec = NavSlide
        val fadeSpec = NavFade
        val enter = slideInHorizontally(animationSpec = slideSpec) { fullWidth -> fullWidth / 8 } +
            fadeIn(animationSpec = fadeSpec)
        val exit = slideOutHorizontally(animationSpec = slideSpec) { fullWidth -> -fullWidth / 8 } +
            fadeOut(animationSpec = fadeSpec)
        return (enter togetherWith exit).apply {
            targetContentZIndex = 1f
        }
    }

    /**
     * Back screen transition: exact mirror of [forwardTransition].
     */
    fun backTransition(reducedMotion: Boolean = false): ContentTransform {
        if (shouldSkipMotion(reducedMotion)) {
            return fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
        }
        val slideSpec = NavSlide
        val fadeSpec = NavFade
        val enter = slideInHorizontally(animationSpec = slideSpec) { fullWidth -> -fullWidth / 8 } +
            fadeIn(animationSpec = fadeSpec)
        val exit = slideOutHorizontally(animationSpec = slideSpec) { fullWidth -> fullWidth / 8 } +
            fadeOut(animationSpec = fadeSpec)
        return (enter togetherWith exit).apply {
            targetContentZIndex = -1f
        }
    }

    /**
     * Directional top-level tab transition using dynamic subtle 1/8th-width
     * spring glide and fade. Pass `direction >= 0` for forward/rightward tab switches
     * and `direction < 0` for backward/leftward switches.
     */
    fun tabCrossfade(reducedMotion: Boolean = false, direction: Int = 1): ContentTransform {
        if (shouldSkipMotion(reducedMotion)) {
            return fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
        }
        val sign = if (direction >= 0) 1 else -1
        val slideSpec = NavSlide
        val fadeSpec = NavFade
        val enter = slideInHorizontally(animationSpec = slideSpec) { fullWidth -> sign * (fullWidth / 8) } +
            fadeIn(animationSpec = fadeSpec)
        val exit = slideOutHorizontally(animationSpec = slideSpec) { fullWidth -> -sign * (fullWidth / 8) } +
            fadeOut(animationSpec = fadeSpec)
        return (enter togetherWith exit).apply {
            targetContentZIndex = sign.toFloat()
        }
    }
}

/**
 * iOS-style spring pressable modifier.
 * Tracks pressed state via MutableInteractionSource + collectIsPressedAsState,
 * animates scale with animateFloatAsState using spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
 * applies it via graphicsLayer (scaleX/scaleY) so it causes no recomposition.
 * Sets indication = null (iOS has no ripple).
 */
@Composable
fun Modifier.iosPressable(
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    enabled: Boolean = true,
    scaleDown: Float = 0.96f,
    onClick: () -> Unit
): Modifier {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && enabled && isPressed) scaleDown else 1f,
        animationSpec = if (MaterialLookPreference.enabled) IosMotion.ExpressivePressSpring else IosMotion.PressSpring,
        label = "iosPressableScale"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Convenient overload of iosPressable with onClick as first parameter.
 */
@Composable
fun Modifier.iosPressable(
    onClick: () -> Unit,
    scaleDown: Float = 0.96f
): Modifier = iosPressable(
    interactionSource = remember { MutableInteractionSource() },
    enabled = true,
    scaleDown = scaleDown,
    onClick = onClick
)

/**
 * Modifier for components that already manage their own click handling (e.g. Button, FAB, Card)
 * to provide iOS spring press feedback.
 */
@Composable
fun Modifier.iosPressScale(
    interactionSource: InteractionSource,
    scaleDown: Float = 0.96f,
    enabled: Boolean = true
): Modifier {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && enabled && isPressed) scaleDown else 1f,
        animationSpec = if (MaterialLookPreference.enabled) IosMotion.ExpressivePressSpring else IosMotion.PressSpring,
        label = "iosPressScaleOnly"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * iOS-style list entrance animation modifier:
 * Fade + slide-up (24dp) using IosMotion.EnterSpring,
 * staggered 40ms per item, only for the first 8 items (index < 8),
 * and only on first composition (not on every scroll).
 */
@Composable
fun Modifier.iosListEntrance(
    index: Int,
    key: Any? = null,
    animatedKeys: MutableSet<Any>? = null
): Modifier {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    if (reducedMotion || index >= 8) return this

    val itemKey = key ?: index
    val alreadyAnimated = remember(itemKey) {
        animatedKeys?.contains(itemKey) == true
    }
    if (alreadyAnimated) return this

    val alphaAnim = remember(itemKey) { Animatable(0f) }
    val offsetAnim = remember(itemKey) { Animatable(24f) }
    val density = LocalDensity.current
    val offsetPx = with(density) { 24.dp.toPx() }

    LaunchedEffect(itemKey) {
        val delayMillis = index * 40L
        if (delayMillis > 0L) {
            delay(delayMillis)
        }
        animatedKeys?.add(itemKey)
        val enterSpring = if (MaterialLookPreference.enabled) IosMotion.ExpressiveEnterSpring else IosMotion.EnterSpring
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = enterSpring
            )
        }
        launch {
            offsetAnim.animateTo(
                targetValue = 0f,
                animationSpec = enterSpring
            )
        }
    }

    return this.graphicsLayer {
        alpha = alphaAnim.value
        translationY = (offsetAnim.value / 24f) * offsetPx
    }
}
