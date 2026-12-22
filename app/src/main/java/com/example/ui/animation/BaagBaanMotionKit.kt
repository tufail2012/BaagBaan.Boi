package com.example.ui.animation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * BaagBaan Boi Unified Motion Kit.
 * Combines M3 Expressive spring tokens, directional rolling currency counters,
 * physics confetti bursts, ambient mesh aurora, swipe-to-reveal rows, and morphing FABs.
 */
object BaagBaanMotion {
    // Spatial springs (position, size, shape) — subtle expressive bounce
    fun <T> spatialFast() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> spatialDefault() = spring<T>(
        dampingRatio = 0.68f,
        stiffness = Spring.StiffnessMediumLow
    )

    // Effects springs (color, alpha) — critically damped, zero bounce
    fun <T> effectsDefault() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    val OrchardPalette = listOf(
        Color(0xFFD97736), // Warm Copper
        Color(0xFFF59E0B), // Orchard Amber
        Color(0xFF10B981), // Leaf Emerald
        Color(0xFF38BDF8), // Sky Dew
        Color(0xFFFDE68A)  // Soft Gold
    )
}

/**
 * 1. Directional Rolling Currency / Counter Text
 * Each character animates independently; digits climb up on increase and drop down on decrease.
 * Ideal for PayFlow balances and Dashboard KPI cards.
 */
@Composable
fun RollingCurrencyText(
    formattedAmount: String,
    numericValue: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null
) {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }

    if (reducedMotion) {
        Text(
            text = formattedAmount,
            modifier = modifier,
            style = style,
            color = color,
            fontWeight = fontWeight,
            maxLines = 1
        )
        return
    }

    var previousValue by remember { mutableStateOf(numericValue) }
    val isIncreasing = numericValue >= previousValue
    LaunchedEffect(numericValue) { previousValue = numericValue }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        formattedAmount.forEachIndexed { index, char ->
            AnimatedContent(
                targetState = char,
                transitionSpec = {
                    val direction = if (isIncreasing) 1 else -1
                    (slideInVertically(
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        initialOffsetY = { fullHeight -> direction * (fullHeight / 2) }
                    ) + fadeIn(tween(180))) togetherWith
                        (slideOutVertically(
                            animationSpec = tween(180, easing = FastOutSlowInEasing),
                            targetOffsetY = { fullHeight -> -direction * (fullHeight / 2) }
                        ) + fadeOut(tween(140))) using SizeTransform(clip = false)
                },
                label = "rolling_char_$index"
            ) { targetChar ->
                Text(
                    text = targetChar.toString(),
                    style = style,
                    color = color,
                    fontWeight = fontWeight,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 2. Expressive Card Expansion Modifier
 * Smooth spatial-spring height morphing for expandable Booking, Notification, and Ledger cards.
 */
fun Modifier.expressiveExpand(): Modifier = composed {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    if (reducedMotion) this
    else this.animateContentSize(
        animationSpec = spring<IntSize>(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow
        )
    )
}

/**
 * 3. Subtle State Pulse Modifier
 * Ideal for unread notification badges, active sync dots, or pending follow-up indicators.
 */
fun Modifier.statePulse(
    enabled: Boolean = true,
    minScale: Float = 0.92f,
    maxScale: Float = 1.08f,
    durationMillis: Int = 1100
): Modifier = composed {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    if (!enabled || reducedMotion) return@composed this

    val transition = rememberInfiniteTransition(label = "state_pulse")
    val scale by transition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val alpha by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
        this.alpha = alpha
    }
}

/**
 * 4. Smooth List Item Scale Reveal Modifier
 * Lightweight spring entrance for LazyColumn cards (PayFlow parties, Records, Garden Planning).
 */
fun Modifier.scrollScaleReveal(
    key: Any,
    initialScale: Float = 0.94f
): Modifier = composed {
    val context = LocalContext.current
    val reducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    if (reducedMotion) return@composed this

    val scaleAnim = remember(key) { Animatable(initialScale) }
    val alphaAnim = remember(key) { Animatable(0f) }

    LaunchedEffect(key) {
        launch {
            scaleAnim.animateTo(1f, animationSpec = BaagBaanMotion.spatialFast())
        }
        launch {
            alphaAnim.animateTo(1f, animationSpec = BaagBaanMotion.effectsDefault())
        }
    }

    this.graphicsLayer {
        scaleX = scaleAnim.value
        scaleY = scaleAnim.value
        alpha = alphaAnim.value
    }
}

/**
 * 5. Physics Swipe-to-Reveal Action Row with Haptic Detent
 * Great for NotificationCenterSheet (Mark Read / Delete) and PayFlowPartyCard (Remind / Settle).
 */
@Composable
fun SwipeRevealActionRow(
    modifier: Modifier = Modifier,
    thresholdDp: Dp = 84.dp,
    maxDragDp: Dp = 128.dp,
    startActionColor: Color = Color(0xFF10B981),
    endActionColor: Color = Color(0xFFEF4444),
    startActionContent: @Composable BoxScope.(progress: Float) -> Unit,
    endActionContent: @Composable BoxScope.(progress: Float) -> Unit,
    onSwipeStartToEnd: () -> Unit,
    onSwipeEndToStart: () -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()

    val thresholdPx = with(density) { thresholdDp.toPx() }
    val maxDragPx = with(density) { maxDragDp.toPx() }
    val offsetX = remember { Animatable(0f) }
    var crossedThreshold by remember { mutableStateOf(false) }

    val progress = (abs(offsetX.value) / thresholdPx).coerceIn(0f, 1f)
    val isSwipingRight = offsetX.value >= 0f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
    ) {
        if (abs(offsetX.value) > 2f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        (if (isSwipingRight) startActionColor else endActionColor)
                            .copy(alpha = 0.18f + 0.72f * progress)
                    )
                    .padding(horizontal = 20.dp),
                contentAlignment = if (isSwipingRight) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                if (isSwipingRight) {
                    startActionContent(progress)
                } else {
                    endActionContent(progress)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(thresholdPx, maxDragPx) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            val current = offsetX.value
                            crossedThreshold = false
                            when {
                                current >= thresholdPx -> {
                                    haptics.play(Haptic.Select)
                                    onSwipeStartToEnd()
                                }
                                current <= -thresholdPx -> {
                                    haptics.play(Haptic.Select)
                                    onSwipeEndToStart()
                                }
                            }
                            scope.launch {
                                offsetX.animateTo(0f, animationSpec = BaagBaanMotion.spatialFast())
                            }
                        },
                        onDragCancel = {
                            crossedThreshold = false
                            scope.launch {
                                offsetX.animateTo(0f, animationSpec = BaagBaanMotion.spatialFast())
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val next = (offsetX.value + dragAmount).coerceIn(-maxDragPx, maxDragPx)
                            val nowCrossed = abs(next) >= thresholdPx
                            if (nowCrossed && !crossedThreshold) {
                                haptics.play(Haptic.Tick)
                            }
                            crossedThreshold = nowCrossed
                            scope.launch { offsetX.snapTo(next) }
                        }
                    )
                }
        ) {
            content()
        }
    }
}

/**
 * 6. Spring Morphing FAB
 * Smoothly morphs corner radius, rotation, and scale on toggle (inspired by skydoves FAB Spring Morph).
 */
@Composable
fun SpringMorphFab(
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable BoxScope.(rotationDegrees: Float) -> Unit
) {
    val haptics = rememberHaptics()
    val cornerRadius by animateDpAsState(
        targetValue = if (expanded) 16.dp else 28.dp,
        animationSpec = BaagBaanMotion.spatialDefault(),
        label = "fab_corner"
    )
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        animationSpec = BaagBaanMotion.spatialDefault(),
        label = "fab_rotation"
    )
    val scale by animateFloatAsState(
        targetValue = if (expanded) 1.06f else 1f,
        animationSpec = BaagBaanMotion.spatialFast(),
        label = "fab_scale"
    )

    Box(
        modifier = modifier
            .size(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptics.play(if (expanded) Haptic.ToggleOff else Haptic.ToggleOn)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        content(rotation)
    }
}

/**
 * 7. Frame-Rate-Independent Orchard Confetti Burst
 * Increment [triggerKey] (e.g. 0 -> 1) on PayFlow Settle Balance or Booking Confirmation.
 */
@Composable
fun OrchardConfettiBurst(
    triggerKey: Int,
    modifier: Modifier = Modifier,
    particleCount: Int = 48,
    palette: List<Color> = BaagBaanMotion.OrchardPalette
) {
    val context = LocalContext.current
    if (triggerKey <= 0 || remember(context) { IosMotion.isReducedMotion(context) }) return

    class ConfettiPiece(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var rotation: Float,
        val rotSpeed: Float,
        val width: Float,
        val height: Float,
        val color: Color,
        var life: Float = 1f
    )

    var particles by remember(triggerKey) { mutableStateOf<List<ConfettiPiece>>(emptyList()) }
    var frameTick by remember(triggerKey) { mutableLongStateOf(0L) }

    LaunchedEffect(triggerKey) {
        val rng = Random(System.nanoTime())
        val spawned = List(particleCount) {
            val angleRad = (-90f + rng.nextFloat() * 120f - 60f) * (PI / 180.0)
            val speed = 650f + rng.nextFloat() * 950f
            ConfettiPiece(
                x = 0.5f, // normalized until first draw size is known
                y = 0.35f,
                vx = (cos(angleRad) * speed).toFloat(),
                vy = (sin(angleRad) * speed).toFloat(),
                rotation = rng.nextFloat() * 360f,
                rotSpeed = (rng.nextFloat() - 0.5f) * 540f,
                width = 10f + rng.nextFloat() * 10f,
                height = 6f + rng.nextFloat() * 8f,
                color = palette[rng.nextInt(palette.size)]
            )
        }
        particles = spawned

        var lastNanos = 0L
        var initializedPositions = false
        while (particles.any { it.life > 0.02f }) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                    val drag = exp(-1.6f * dt)
                    for (p in particles) {
                        if (initializedPositions) {
                            p.vx *= drag
                            p.vy = p.vy * drag + 1450f * dt
                            p.x += p.vx * dt
                            p.y += p.vy * dt
                            p.rotation += p.rotSpeed * dt
                            p.life = (p.life - dt * 0.65f).coerceAtLeast(0f)
                        }
                    }
                    initializedPositions = true
                }
                lastNanos = now
                frameTick = now
            }
        }
        particles = emptyList()
    }

    if (particles.isEmpty()) return

    Canvas(modifier = modifier.fillMaxSize()) {
        frameTick // subscribe to frame updates
        for (p in particles) {
            if (p.x in 0f..1f && p.y in 0f..1f) {
                p.x = size.width * p.x
                p.y = size.height * p.y
            }
            if (p.life > 0f) {
                rotate(degrees = p.rotation, pivot = Offset(p.x, p.y)) {
                    drawRect(
                        color = p.color.copy(alpha = p.life),
                        topLeft = Offset(p.x - p.width / 2f, p.y - p.height / 2f),
                        size = Size(p.width, p.height)
                    )
                }
            }
        }
    }
}

/**
 * 8. Subtle Ambient Mesh Aurora Backdrop
 * Softly orbiting warm copper, amber, and midnight-slate glow orbs for Liquid Glass headers/dashboards.
 */
@Composable
fun MeshAuroraBackdrop(
    modifier: Modifier = Modifier,
    intensity: Float = 0.22f,
    colors: List<Color> = listOf(
        Color(0xFFD97736), // Copper
        Color(0xFF1E3A5F), // Deep Slate Blue
        Color(0xFFF59E0B)  // Warm Amber
    )
) {
    val context = LocalContext.current
    if (remember(context) { IosMotion.isReducedMotion(context) }) return

    val transition = rememberInfiniteTransition(label = "mesh_aurora")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    ) {
        val radius = size.minDimension * 0.55f
        colors.forEachIndexed { index, color ->
            val angle = phase + index * (2f * PI.toFloat() / colors.size)
            val cx = size.width * (0.5f + 0.26f * cos(angle))
            val cy = size.height * (0.45f + 0.18f * sin(angle * 1.3f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = intensity), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = radius
                ),
                radius = radius,
                center = Offset(cx, cy),
                blendMode = BlendMode.Plus
            )
        }
    }
}
