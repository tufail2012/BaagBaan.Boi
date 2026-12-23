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
import kotlin.math.roundToInt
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

    internal fun scaledStiffness(baseStiffness: Float): Float {
        val style = DisplayPreferences.motionStyle
        val speed = DisplayPreferences.animationSpeed.coerceIn(
            DisplayPreferences.MIN_ANIMATION_SPEED,
            DisplayPreferences.MAX_ANIMATION_SPEED
        )
        return (baseStiffness * style.stiffnessMultiplier * speed * speed).coerceAtLeast(60f)
    }

    private fun shouldSkipMotion(reducedMotion: Boolean): Boolean =
        reducedMotion || !DisplayPreferences.animationsEnabled

    // Glasmio iOS 27 navigation parallax springs (response = 0.35s -> base stiffness ~322f, critically damped)
    val IosParallaxSlide
        get() = spring<IntOffset>(
            dampingRatio = 1.0f,
            stiffness = scaledStiffness(322f)
        )

    val IosParallaxFade
        get() = spring<Float>(
            dampingRatio = 1.0f,
            stiffness = scaledStiffness(360f)
        )

    val TabGlideSlide
        get() = spring<IntOffset>(
            dampingRatio = 1.0f,
            stiffness = scaledStiffness(480f)
        )

    val TabGlideFade
        get() = spring<Float>(
            dampingRatio = 1.0f,
            stiffness = scaledStiffness(480f)
        )

    // Dynamic Mochy-Music physics spring tokens responding live to Motion & Feel Studio
    val NavSlide
        get() = spring<IntOffset>(
            dampingRatio = 0.92f,
            stiffness = scaledStiffness(520f)
        )

    val NavFade
        get() = spring<Float>(
            dampingRatio = 1.0f,
            stiffness = scaledStiffness(600f)
        )

    fun navSlideSpec(): SpringSpec<IntOffset> = NavSlide

    fun navFadeSpec(): SpringSpec<Float> = NavFade

    fun tabPagerSpring(): SpringSpec<Float> = spring(
        dampingRatio = 0.96f,
        stiffness = scaledStiffness(420f)
    )

    val SheetSpring
        get() = spring<Float>(
            dampingRatio = DisplayPreferences.motionStyle.dampingRatio.coerceIn(0.88f, 0.92f),
            stiffness = scaledStiffness(300f),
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
     * Forward push transition (_UINavigationParallaxTransition):
     * incoming foreground page slides in full-width (+fullWidth -> 0) completely solid
     * above the outgoing page, which slides left 30% with subtle depth dimming (0.82f).
     */
    fun forwardTransition(reducedMotion: Boolean = false): ContentTransform {
        if (shouldSkipMotion(reducedMotion)) {
            return fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
        }
        val slideSpec = IosParallaxSlide
        val fadeSpec = IosParallaxFade
        val enter = slideInHorizontally(animationSpec = slideSpec) { fullWidth -> fullWidth }
        val exit = slideOutHorizontally(animationSpec = slideSpec) { fullWidth -> -(fullWidth * 0.30f).roundToInt() } +
            fadeOut(animationSpec = fadeSpec, targetAlpha = 0.82f)
        return (enter togetherWith exit).apply {
            targetContentZIndex = 1f
        }
    }

    /**
     * Back pop transition: exact physical reverse of [forwardTransition].
     * Outgoing foreground page slides solidly off-screen to the right above the returning
     * underlay page, which glides back from -30% parallax and restores full brightness.
     */
    fun backTransition(reducedMotion: Boolean = false): ContentTransform {
        if (shouldSkipMotion(reducedMotion)) {
            return fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
        }
        val slideSpec = IosParallaxSlide
        val fadeSpec = IosParallaxFade
        val enter = slideInHorizontally(animationSpec = slideSpec) { fullWidth -> -(fullWidth * 0.30f).roundToInt() } +
            fadeIn(animationSpec = fadeSpec, initialAlpha = 0.82f)
        val exit = slideOutHorizontally(animationSpec = slideSpec) { fullWidth -> fullWidth }
        return (enter togetherWith exit).apply {
            targetContentZIndex = -1f
        }
    }

    /**
     * Directional top-level tab settle: subtle 6% horizontal glide (fullWidth / 16)
     * with a crisp critically damped crossfade.
     */
    fun tabCrossfade(reducedMotion: Boolean = false, direction: Int = 1): ContentTransform {
        if (shouldSkipMotion(reducedMotion)) {
            return fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
        }
        val sign = if (direction >= 0) 1 else -1
        val slideSpec = TabGlideSlide
        val fadeSpec = TabGlideFade
        val enter = slideInHorizontally(animationSpec = slideSpec) { fullWidth -> sign * (fullWidth / 16) } +
            fadeIn(animationSpec = fadeSpec)
        val exit = slideOutHorizontally(animationSpec = slideSpec) { fullWidth -> -sign * (fullWidth / 16) } +
            fadeOut(animationSpec = fadeSpec)
        return (enter togetherWith exit).apply {
            targetContentZIndex = sign.toFloat()
        }
    }

    /**
     * Crisp directional glide for segmented switches (e.g. New Entry <-> Records):
     * +/-14% width slide paired with a critically damped crossfade.
     */
    fun segmentedGlide(reducedMotion: Boolean = false, direction: Int = 1): ContentTransform {
        if (shouldSkipMotion(reducedMotion)) {
            return fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
        }
        val sign = if (direction >= 0) 1 else -1
        val slideSpec = TabGlideSlide
        val fadeSpec = TabGlideFade
        val enter = slideInHorizontally(animationSpec = slideSpec) { fullWidth ->
            sign * (fullWidth * 0.14f).roundToInt()
        } + fadeIn(animationSpec = fadeSpec)
        val exit = slideOutHorizontally(animationSpec = slideSpec) { fullWidth ->
            -sign * (fullWidth * 0.14f).roundToInt()
        } + fadeOut(animationSpec = fadeSpec)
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
