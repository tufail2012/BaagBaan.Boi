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
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.hypot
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

    // Apple-calibrated interactive physics presets responding live to DisplayPreferences.
    val IosInteractiveSpring: SpringSpec<Float>
        get() = spring(
            dampingRatio = 0.78f,
            stiffness = scaledStiffness(420f),
            visibilityThreshold = 0.0005f
        )

    val IosElasticTapSpring: SpringSpec<Float>
        get() = spring(
            dampingRatio = 0.56f,
            stiffness = scaledStiffness(Spring.StiffnessMedium),
            visibilityThreshold = 0.0005f
        )

    val IosCascadeSpring: SpringSpec<Float>
        get() = spring(
            dampingRatio = 0.74f,
            stiffness = scaledStiffness(340f),
            visibilityThreshold = 0.0005f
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
 * iOS-style organic squash-and-stretch pressable modifier.
 * Pressed: scaleX = 1.028f, scaleY = 0.948f (scaled gently if a custom [scaleDown] is passed).
 * Released: rebounds smoothly to (1.0f, 1.0f) via [IosMotion.IosElasticTapSpring].
 * Strictly GPU-side inside `graphicsLayer` with zero relayout and `indication = null`.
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
    val skipMotion = reducedMotion || !DisplayPreferences.animationsEnabled
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressFactor = ((1f - scaleDown) / 0.04f).coerceIn(0.6f, 1.5f)
    val pressedScaleX = 1f + 0.028f * pressFactor
    val pressedScaleY = 1f - 0.052f * pressFactor
    val activePress = !skipMotion && enabled && isPressed
    val scaleXAnim by animateFloatAsState(
        targetValue = if (activePress) pressedScaleX else 1f,
        animationSpec = IosMotion.IosElasticTapSpring,
        label = "iosPressableScaleX"
    )
    val scaleYAnim by animateFloatAsState(
        targetValue = if (activePress) pressedScaleY else 1f,
        animationSpec = IosMotion.IosElasticTapSpring,
        label = "iosPressableScaleY"
    )
    return this
        .graphicsLayer {
            scaleX = scaleXAnim
            scaleY = scaleYAnim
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
 * Organic squash-and-stretch press feedback for components managing their own [InteractionSource].
 */
@Composable
fun Modifier.iosPressScale(
    interactionSource: InteractionSource,
    scaleDown: Float = 0.96f,
    enabled: Boolean = true
): Modifier {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipMotion = reducedMotion || !DisplayPreferences.animationsEnabled
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressFactor = ((1f - scaleDown) / 0.04f).coerceIn(0.6f, 1.5f)
    val pressedScaleX = 1f + 0.028f * pressFactor
    val pressedScaleY = 1f - 0.052f * pressFactor
    val activePress = !skipMotion && enabled && isPressed
    val scaleXAnim by animateFloatAsState(
        targetValue = if (activePress) pressedScaleX else 1f,
        animationSpec = IosMotion.IosElasticTapSpring,
        label = "iosPressScaleX"
    )
    val scaleYAnim by animateFloatAsState(
        targetValue = if (activePress) pressedScaleY else 1f,
        animationSpec = IosMotion.IosElasticTapSpring,
        label = "iosPressScaleY"
    )
    return this.graphicsLayer {
        scaleX = scaleXAnim
        scaleY = scaleYAnim
    }
}

/**
 * Passive, zero-interference organic squash-and-stretch press feedback for any interactive
 * card, pill, row, or FAB that does not expose its own [InteractionSource].
 * Uses `PointerEventPass.Initial` without consuming pointer events so scrolling and clicks
 * work identically.
 */
@Composable
fun Modifier.iosPressScale(
    enabled: Boolean = true,
    scaleDown: Float = 0.96f
): Modifier {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    if (!enabled || reducedMotion || !DisplayPreferences.animationsEnabled) return this

    val isPressedState = remember { mutableStateOf(false) }
    val currentEnabled by rememberUpdatedState(enabled)
    val pressFactor = ((1f - scaleDown) / 0.04f).coerceIn(0.6f, 1.5f)
    val pressedScaleX = 1f + 0.028f * pressFactor
    val pressedScaleY = 1f - 0.052f * pressFactor
    val activePress = currentEnabled && isPressedState.value
    val scaleXAnim by animateFloatAsState(
        targetValue = if (activePress) pressedScaleX else 1f,
        animationSpec = IosMotion.IosElasticTapSpring,
        label = "iosPassivePressScaleX"
    )
    val scaleYAnim by animateFloatAsState(
        targetValue = if (activePress) pressedScaleY else 1f,
        animationSpec = IosMotion.IosElasticTapSpring,
        label = "iosPassivePressScaleY"
    )
    return this
        .pointerInput(enabled) {
            val slop = viewConfiguration.touchSlop
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                isPressedState.value = true
                val pointerId = down.id
                val startPos = down.position
                try {
                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) break
                        val moved = hypot(
                            (change.position.x - startPos.x).toDouble(),
                            (change.position.y - startPos.y).toDouble()
                        ).toFloat()
                        if (moved > slop * 1.4f) {
                            break
                        }
                    }
                } finally {
                    isPressedState.value = false
                }
            }
        }
        .graphicsLayer {
            scaleX = scaleXAnim
            scaleY = scaleYAnim
        }
}

/**
 * Top-down iOS gravity cascade list entrance animation:
 * Drops from -22.dp -> 0.dp with subtle squash settle (scaleX 0.96 -> 1, scaleY 0.93 -> 1)
 * using [IosMotion.IosCascadeSpring] and fast 200ms alpha fade.
 * Stagger is capped to index 0..7 at 28ms per step so below-the-fold items never lag.
 * Preserves [animatedKeys] guard keyed by `(key ?: index)` so scrolling never replays.
 */
@Composable
fun Modifier.iosListEntrance(
    index: Int,
    key: Any? = null,
    animatedKeys: MutableSet<Any>? = null
): Modifier {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    if (reducedMotion || !DisplayPreferences.animationsEnabled) return this

    val itemKey = key ?: index
    val alreadyAnimated = remember(itemKey) {
        animatedKeys?.contains(itemKey) == true
    }
    if (alreadyAnimated) return this

    val cappedIndex = index.coerceIn(0, 7)
    val density = LocalDensity.current
    val startOffsetPx = with(density) { (-22).dp.toPx() }
    val alphaAnim = remember(itemKey) { Animatable(0f) }
    val progressAnim = remember(itemKey) { Animatable(0f) }

    LaunchedEffect(itemKey) {
        val delayMillis = cappedIndex * 28L
        if (delayMillis > 0L) {
            delay(delayMillis)
        }
        animatedKeys?.add(itemKey)
        val cascadeSpring = IosMotion.IosCascadeSpring
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
            )
        }
        launch {
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = cascadeSpring
            )
        }
    }

    return this.graphicsLayer {
        val p = progressAnim.value
        alpha = alphaAnim.value
        translationY = startOffsetPx * (1f - p)
        scaleX = 0.96f + 0.04f * p
        scaleY = 0.93f + 0.07f * p
    }
}
