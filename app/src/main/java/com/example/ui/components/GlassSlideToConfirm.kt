package com.example.ui.components

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Reusable Liquid Glass "Slide to Confirm" capsule control for high-stakes
 * confirmations across BaagBaan Boi.
 *
 * Adapts cleanly across all three visual modes (Liquid Glass with iOS 27 Dark
 * Edges, Material 3 Expressive, and Pure Flat/AMOLED), drives all drag motion
 * through GPU-only `graphicsLayer` / `drawBehind` reads for 120fps scrolling,
 * and supports reduced-motion & TalkBack tap-to-confirm accessibility.
 */
@Composable
fun GlassSlideToConfirm(
    label: String,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    confirmedLabel: String = "Confirmed",
    accentColor: Color = MaterialTheme.colorScheme.primary,
    icon: ImageVector = Icons.AutoMirrored.Rounded.ArrowForward,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val latestOnConfirmed by rememberUpdatedState(onConfirmed)

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isLightMode = !isDark && !isAmoled
    val isGlassActive = isMorphDialogGlassActive()
    val isMaterialExpressive = MaterialLookPreference.enabled
    val glassConfig = LocalLiquidGlassConfig.current
    val darkEdgesEnabled = isGlassActive && isLightMode && glassConfig.ios27DarkEdgesEnabled

    val reduceMotion = remember(context, DisplayPreferences.animationsEnabled) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    val isTalkBackActive = remember(context) {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        am != null && am.isEnabled && am.isTouchExplorationEnabled
    }

    val trackShape = remember { RoundedCornerShape(999.dp) }
    val trackHeight = 56.dp
    val inset = 4.dp
    val thumbSize = 48.dp

    val insetPx = with(density) { inset.toPx() }
    val thumbSizePx = with(density) { thumbSize.toPx() }
    val touchSlopExtraPx = with(density) { 28.dp.toPx() }

    val dragOffset = remember { Animatable(0f) }
    val thumbScale = remember { Animatable(1f) }
    val lastMilestone = remember { mutableIntStateOf(0) }
    var isConfirmed by remember { mutableStateOf(false) }
    var hasDispatchedConfirm by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }

    val trackFallbackColor = when {
        isMaterialExpressive -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
        isAmoled -> Color(0xFF1A1B1F)
        isDark -> Color(0xFF20222A)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }

    val trackBorderBrush = when {
        darkEdgesEnabled -> Brush.verticalGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.14f),
                Color.Black.copy(alpha = 0.08f),
                Color.Black.copy(alpha = 0.18f)
            )
        )
        isDark || isAmoled -> Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.12f)
            )
        )
        else -> Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            )
        )
    }

    val trackSurfaceModifier = when {
        isGlassActive -> Modifier
            .morphDialogGlassSurface(shape = trackShape)
            .background(
                color = if (isDark || isAmoled) {
                    Color.White.copy(alpha = 0.06f)
                } else {
                    Color.Black.copy(alpha = 0.055f)
                },
                shape = trackShape
            )
        else -> Modifier
            .clip(trackShape)
            .background(color = trackFallbackColor, shape = trackShape)
            .border(width = 0.85.dp, brush = trackBorderBrush, shape = trackShape)
    }

    val idleShimmerProgress: Float = if (!reduceMotion && !isConfirmed && enabled) {
        val transition = rememberInfiniteTransition(label = "slide_confirm_shimmer")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "slide_confirm_shimmer_phase"
        )
        anim
    } else {
        0f
    }

    val labelColor = when {
        isConfirmed -> accentColor
        isDark || isAmoled -> Color.White.copy(alpha = 0.86f)
        else -> Color(0xFF0F172A).copy(alpha = 0.84f)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(trackHeight)
            .alpha(if (enabled || isConfirmed) 1f else 0.5f)
            .testTag("glass_slide_to_confirm")
    ) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxDragPx = (maxWidthPx - thumbSizePx - insetPx * 2f).coerceAtLeast(1f)

        fun triggerConfirm() {
            if (isConfirmed || !enabled || hasDispatchedConfirm) return
            isConfirmed = true
            hasDispatchedConfirm = true
            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
            scope.launch {
                if (reduceMotion) {
                    dragOffset.snapTo(maxDragPx)
                    thumbScale.snapTo(1f)
                } else {
                    launch {
                        thumbScale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f)
                        )
                    }
                    dragOffset.animateTo(
                        targetValue = maxDragPx,
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f)
                    )
                    delay(140L)
                }
                latestOnConfirmed()
            }
        }

        val accessibilityModifier = Modifier.semantics {
            role = Role.Button
            contentDescription = if (isConfirmed) confirmedLabel else label
            stateDescription = if (isConfirmed) confirmedLabel else "Slide right to confirm"
            if (enabled && !isConfirmed) {
                onClick(label = label) {
                    triggerConfirm()
                    true
                }
            }
        }

        val tapFallbackModifier = if ((reduceMotion || isTalkBackActive) && enabled && !isConfirmed) {
            Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { triggerConfirm() }
            )
        } else {
            Modifier
        }

        val dragModifier = if (enabled && !isConfirmed) {
            Modifier.pointerInput(maxDragPx, enabled, isConfirmed) {
                detectHorizontalDragGestures(
                    onDragStart = { startOffset ->
                        val thumbHitRight = dragOffset.value + thumbSizePx + insetPx * 2f + touchSlopExtraPx
                        if (startOffset.x <= thumbHitRight) {
                            isDragging = true
                            if (!reduceMotion) {
                                scope.launch {
                                    thumbScale.animateTo(
                                        targetValue = 1.08f,
                                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 480f)
                                    )
                                }
                            }
                        } else {
                            isDragging = false
                        }
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        if (!isDragging || isConfirmed) return@detectHorizontalDragGestures
                        val next = (dragOffset.value + dragAmount).coerceIn(0f, maxDragPx)
                        val progress = (next / maxDragPx).coerceIn(0f, 1f)
                        val milestone = when {
                            progress >= 0.75f -> 3
                            progress >= 0.50f -> 2
                            progress >= 0.25f -> 1
                            else -> 0
                        }
                        if (milestone > lastMilestone.intValue) {
                            lastMilestone.intValue = milestone
                            haptics.play(Haptic.Tick, HapticArea.BUTTONS_AND_ACTIONS)
                        } else if (milestone < lastMilestone.intValue) {
                            lastMilestone.intValue = milestone
                        }
                        scope.launch { dragOffset.snapTo(next) }
                    },
                    onDragEnd = {
                        if (!isDragging) return@detectHorizontalDragGestures
                        isDragging = false
                        val progress = (dragOffset.value / maxDragPx).coerceIn(0f, 1f)
                        if (progress >= 0.85f) {
                            triggerConfirm()
                        } else {
                            lastMilestone.intValue = 0
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            scope.launch {
                                launch {
                                    thumbScale.animateTo(
                                        targetValue = 1f,
                                        animationSpec = spring(dampingRatio = 0.88f, stiffness = 400f)
                                    )
                                }
                                if (reduceMotion) {
                                    dragOffset.snapTo(0f)
                                } else {
                                    dragOffset.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(dampingRatio = 0.92f, stiffness = 380f)
                                    )
                                }
                            }
                        }
                    },
                    onDragCancel = {
                        if (!isDragging) return@detectHorizontalDragGestures
                        isDragging = false
                        lastMilestone.intValue = 0
                        scope.launch {
                            launch {
                                thumbScale.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 400f)
                                )
                            }
                            if (reduceMotion) {
                                dragOffset.snapTo(0f)
                            } else {
                                dragOffset.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(dampingRatio = 0.92f, stiffness = 380f)
                                )
                            }
                        }
                    }
                )
            }
        } else {
            Modifier
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(trackSurfaceModifier)
                .then(accessibilityModifier)
                .then(tapFallbackModifier)
                .then(dragModifier)
                .drawBehind {
                    val progress = if (isConfirmed) {
                        1f
                    } else {
                        (dragOffset.value / maxDragPx).coerceIn(0f, 1f)
                    }

                    // Dynamic tinted progress capsule behind the thumb
                    if (progress > 0.005f) {
                        val fillWidth = (insetPx * 2f + thumbSizePx + dragOffset.value)
                            .coerceIn(thumbSizePx, size.width)
                        val fillAlpha = if (isConfirmed) 0.28f else (0.22f * progress)
                        drawRoundRect(
                            color = accentColor.copy(alpha = fillAlpha),
                            topLeft = Offset.Zero,
                            size = Size(width = fillWidth, height = size.height),
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                        )
                    }

                    // Subtle idle shimmer sweep across the track
                    if (!reduceMotion && !isConfirmed && enabled && progress < 0.1f) {
                        val bandWidth = size.width * 0.32f
                        val startX = -bandWidth + (size.width + bandWidth * 2f) * idleShimmerProgress
                        val shimmerBrush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = if (isDark || isAmoled) 0.09f else 0.32f),
                                Color.Transparent
                            ),
                            startX = startX,
                            endX = startX + bandWidth
                        )
                        drawRoundRect(
                            brush = shimmerBrush,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                        )
                    }
                }
        ) {
            // Centered idle label + soft chevron cue (fades via graphicsLayer with drag progress)
            if (!isConfirmed) {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = thumbSize + inset + 6.dp, end = 16.dp)
                        .graphicsLayer {
                            val progress = (dragOffset.value / maxDragPx).coerceIn(0f, 1f)
                            alpha = (1f - progress * 1.45f).coerceIn(0f, 1f)
                            translationX = if (!reduceMotion && enabled) {
                                (kotlin.math.sin(idleShimmerProgress * Math.PI * 2.0) * 3.0).toFloat()
                            } else {
                                0f
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        letterSpacing = 0.1.sp
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = labelColor.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Text(
                    text = confirmedLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(end = thumbSize / 2f)
                )
            }

            // Draggable glass thumb (48.dp circle) — GPU-only translationX & scale
            val thumbBg = when {
                isConfirmed -> accentColor
                isGlassActive -> if (isDark || isAmoled) {
                    Color.White.copy(alpha = 0.22f)
                } else {
                    Color.White.copy(alpha = 0.94f)
                }
                isDark || isAmoled -> Color(0xFF2D313C)
                else -> Color.White
            }

            val thumbRimBrush = when {
                isConfirmed -> Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.45f),
                        Color.Transparent
                    )
                )
                darkEdgesEnabled -> Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color.Black.copy(alpha = 0.10f),
                        Color.Black.copy(alpha = 0.20f)
                    )
                )
                isDark || isAmoled -> Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.42f),
                        Color.White.copy(alpha = 0.10f)
                    )
                )
                else -> Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f),
                        Color.Black.copy(alpha = 0.08f)
                    )
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = inset)
                    .size(thumbSize)
                    .graphicsLayer {
                        translationX = dragOffset.value
                        scaleX = thumbScale.value
                        scaleY = thumbScale.value
                    }
                    .shadow(
                        elevation = if (isAmoled) 0.dp else 4.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.18f),
                        spotColor = accentColor.copy(alpha = 0.22f)
                    )
                    .clip(CircleShape)
                    .background(color = thumbBg, shape = CircleShape)
                    .border(
                        width = if (darkEdgesEnabled) 1.dp else 0.9.dp,
                        brush = thumbRimBrush,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(
                    targetState = isConfirmed,
                    animationSpec = tween(durationMillis = if (reduceMotion) 0 else 180),
                    label = "slide_confirm_icon_morph"
                ) { confirmed ->
                    Icon(
                        imageVector = if (confirmed) Icons.Rounded.Check else icon,
                        contentDescription = null,
                        tint = if (confirmed) Color.White else accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
