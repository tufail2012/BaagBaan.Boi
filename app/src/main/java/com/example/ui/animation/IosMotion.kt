package com.example.ui.animation

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayPreferences
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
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

    const val GlassPressDampingRatio: Float = 1.0f
    const val GlassPressStiffness: Float = 14400f // omega = 120f, zeta = 1.0f (instant critically-damped press)
    val GlassPressSpring = spring<Float>(
        dampingRatio = GlassPressDampingRatio,
        stiffness = GlassPressStiffness
    )

    const val GlassReleaseDampingRatio: Float = 0.52f
    const val GlassReleaseStiffness: Float = 338.56f // omega = 18.4f, zeta = 0.52f (soft elastic rebound)
    val GlassReleaseSpring = spring<Float>(
        dampingRatio = GlassReleaseDampingRatio,
        stiffness = GlassReleaseStiffness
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
        dampingRatio = 0.92f,
        stiffness = scaledStiffness(620f)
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
            dampingRatio = 0.42f,
            stiffness = scaledStiffness(380f),
            visibilityThreshold = 0.0005f
        )

    val IosCascadeSpring: SpringSpec<Float>
        get() = spring(
            dampingRatio = 0.52f,
            stiffness = scaledStiffness(260f),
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

private const val ELASTIC_TAP_MIN_IMPULSE_MS = 65L

private class ElasticTapImpulseState(
    val scaleX: Animatable<Float, AnimationVector1D>,
    val scaleY: Animatable<Float, AnimationVector1D>,
    private val scope: CoroutineScope
) {
    private var activeJob: Job? = null
    private var pressedAtMs: Long = 0L
    private var isHolding: Boolean = false

    fun onPressDown(targetScaleX: Float, targetScaleY: Float) {
        if (isHolding) return
        isHolding = true
        pressedAtMs = SystemClock.uptimeMillis()
        activeJob?.cancel()
        activeJob = scope.launch {
            val pressSpec = tween<Float>(
                durationMillis = ELASTIC_TAP_MIN_IMPULSE_MS.toInt(),
                easing = FastOutSlowInEasing
            )
            launch { scaleX.animateTo(targetScaleX, pressSpec) }
            launch { scaleY.animateTo(targetScaleY, pressSpec) }
        }
    }

    fun onRelease(targetScaleX: Float, targetScaleY: Float) {
        if (!isHolding && scaleX.value == 1f && scaleY.value == 1f) return
        val elapsed = (SystemClock.uptimeMillis() - pressedAtMs).coerceAtLeast(0L)
        val remainingMs = if (pressedAtMs > 0L) {
            (ELASTIC_TAP_MIN_IMPULSE_MS - elapsed).coerceAtLeast(0L)
        } else {
            0L
        }
        isHolding = false
        pressedAtMs = 0L
        activeJob?.cancel()
        val releaseSpec = IosMotion.IosElasticTapSpring
        activeJob = scope.launch {
            if (remainingMs > 0L) {
                val finishPressSpec = tween<Float>(
                    durationMillis = remainingMs.toInt(),
                    easing = FastOutSlowInEasing
                )
                val xJob = launch { scaleX.animateTo(targetScaleX, finishPressSpec) }
                val yJob = launch { scaleY.animateTo(targetScaleY, finishPressSpec) }
                xJob.join()
                yJob.join()
            }
            launch { scaleX.animateTo(1f, releaseSpec) }
            launch { scaleY.animateTo(1f, releaseSpec) }
        }
    }

    fun isCurrentlyHolding(): Boolean = isHolding

    fun cancelAndSnapToRest() {
        isHolding = false
        pressedAtMs = 0L
        activeJob?.cancel()
        activeJob = scope.launch {
            scaleX.snapTo(1f)
            scaleY.snapTo(1f)
        }
    }

    fun cancelAndReset() {
        isHolding = false
        pressedAtMs = 0L
        activeJob?.cancel()
        activeJob = null
    }
}

@Composable
private fun rememberElasticTapImpulseState(): ElasticTapImpulseState {
    val scope = rememberCoroutineScope()
    val state = remember(scope) {
        ElasticTapImpulseState(
            scaleX = Animatable(1f),
            scaleY = Animatable(1f),
            scope = scope
        )
    }
    DisposableEffect(state) {
        onDispose { state.cancelAndReset() }
    }
    return state
}

private fun elasticTargetScales(scaleDown: Float): Pair<Float, Float> {
    val pressFactor = ((1f - scaleDown) / 0.04f).coerceIn(0.6f, 1.5f)
    val pressedScaleX = 1f + 0.06f * pressFactor
    val pressedScaleY = 1f - 0.095f * pressFactor
    return pressedScaleX to pressedScaleY
}

/**
 * iOS-style organic squash-and-stretch pressable modifier with guaranteed minimum 65ms impulse.
 * Pressed: scaleX = 1.06f, scaleY = 0.905f (scaled proportionally if custom [scaleDown] is passed).
 * Released: rebounds smoothly to (1.0f, 1.0f) via [IosMotion.IosElasticTapSpring] (dampingRatio = 0.42f).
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
    val (pressedScaleX, pressedScaleY) = elasticTargetScales(scaleDown)
    val impulse = rememberElasticTapImpulseState()

    LaunchedEffect(isPressed, enabled, skipMotion) {
        if (skipMotion || !enabled) {
            impulse.cancelAndReset()
            impulse.scaleX.snapTo(1f)
            impulse.scaleY.snapTo(1f)
        } else if (isPressed) {
            impulse.onPressDown(pressedScaleX, pressedScaleY)
        } else {
            impulse.onRelease(pressedScaleX, pressedScaleY)
        }
    }

    return this
        .graphicsLayer {
            scaleX = impulse.scaleX.value
            scaleY = impulse.scaleY.value
            transformOrigin = TransformOrigin.Center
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
 * Organic squash-and-stretch press feedback for components managing their own [InteractionSource],
 * with a guaranteed 65ms minimum impulse so even rapid 30-50ms taps visibly squash and spring back.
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
    val (pressedScaleX, pressedScaleY) = elasticTargetScales(scaleDown)
    val impulse = rememberElasticTapImpulseState()

    LaunchedEffect(isPressed, enabled, skipMotion) {
        if (skipMotion || !enabled) {
            impulse.cancelAndReset()
            impulse.scaleX.snapTo(1f)
            impulse.scaleY.snapTo(1f)
        } else if (isPressed) {
            impulse.onPressDown(pressedScaleX, pressedScaleY)
        } else {
            impulse.onRelease(pressedScaleX, pressedScaleY)
        }
    }

    return this.graphicsLayer {
        scaleX = impulse.scaleX.value
        scaleY = impulse.scaleY.value
        transformOrigin = TransformOrigin.Center
    }
}

/**
 * Passive, zero-interference organic squash-and-stretch press feedback for any interactive
 * card, pill, row, or FAB that does not expose its own [InteractionSource].
 * Uses `PointerEventPass.Initial` without consuming pointer events so scrolling and clicks
 * work identically, and triggers the impulse directly so even fast 30-50ms taps show the
 * full elastic squash-and-rebound.
 */
@Composable
fun Modifier.iosPressScale(
    enabled: Boolean = true,
    scaleDown: Float = 0.96f
): Modifier {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    if (!enabled || reducedMotion || !DisplayPreferences.animationsEnabled) return this

    val (pressedScaleX, pressedScaleY) = elasticTargetScales(scaleDown)
    val currentTargetX by rememberUpdatedState(pressedScaleX)
    val currentTargetY by rememberUpdatedState(pressedScaleY)
    val scope = rememberCoroutineScope()
    val impulse = rememberElasticTapImpulseState()

    return this
        .pointerInput(enabled) {
            val slop = viewConfiguration.touchSlop * 1.1f
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val pointerId = down.id
                val startPos = down.position
                var cancelledByScroll = false
                var liftedCleanly = false
                val pendingPressJob = scope.launch {
                    delay(35L)
                    impulse.onPressDown(currentTargetX, currentTargetY)
                }
                try {
                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) {
                            liftedCleanly = !cancelledByScroll
                            break
                        }
                        val moved = hypot(
                            (change.position.x - startPos.x).toDouble(),
                            (change.position.y - startPos.y).toDouble()
                        ).toFloat()
                        if (moved > slop) {
                            cancelledByScroll = true
                            pendingPressJob.cancel()
                            impulse.cancelAndSnapToRest()
                            break
                        }
                    }
                } finally {
                    pendingPressJob.cancel()
                    if (liftedCleanly) {
                        if (!impulse.isCurrentlyHolding()) {
                            impulse.onPressDown(currentTargetX, currentTargetY)
                        }
                        impulse.onRelease(currentTargetX, currentTargetY)
                    } else if (!cancelledByScroll) {
                        impulse.cancelAndSnapToRest()
                    }
                }
            }
        }
        .graphicsLayer {
            scaleX = impulse.scaleX.value
            scaleY = impulse.scaleY.value
            transformOrigin = TransformOrigin.Center
        }
}

/**
 * Top-down iOS gravity cascade list entrance animation:
 * Drops from -46.dp -> 0.dp with noticeable squash settle (scaleX 0.91 -> 1, scaleY 0.85 -> 1)
 * using [IosMotion.IosCascadeSpring] (dampingRatio = 0.52f) and a 240ms alpha fade.
 * Starts after an initial 55ms settle delay + capped 45ms per-step stagger (index 0..8)
 * so the cascade plays visibly after screen transitions open.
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
    if (index > 7 || reducedMotion || !DisplayPreferences.animationsEnabled) return this

    val itemKey = key ?: index
    val hasPlayed = rememberSaveable(key = "ios_ent_$itemKey") { mutableStateOf(false) }
    val alreadyAnimated = hasPlayed.value || remember(itemKey) {
        animatedKeys?.contains(itemKey) == true
    }
    if (alreadyAnimated) return this

    val cappedIndex = index.coerceIn(0, 7)
    val density = LocalDensity.current
    val startOffsetPx = with(density) { (-46).dp.toPx() }
    val alphaAnim = remember(itemKey) { Animatable(0f) }
    val progressAnim = remember(itemKey) { Animatable(0f) }

    LaunchedEffect(itemKey) {
        val delayMillis = 55L + cappedIndex * 45L
        delay(delayMillis)
        hasPlayed.value = true
        animatedKeys?.add(itemKey)
        val cascadeSpring = IosMotion.IosCascadeSpring
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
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
        scaleX = 0.91f + 0.09f * p
        scaleY = 0.85f + 0.15f * p
        transformOrigin = TransformOrigin.Center
    }
}
