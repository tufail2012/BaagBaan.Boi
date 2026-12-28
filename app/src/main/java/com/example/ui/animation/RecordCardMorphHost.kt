package com.example.ui.animation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.ui.theme.DisplayPreferences

/**
 * Tracks the exact root-space screen bounds of the most recently tapped farmer booking
 * card in Records or Garden Planning so the detail overlay can morph directly out of
 * (and shrink back into) that card.
 */
class RecordCardMorphController {
    var cropSourceBounds by mutableStateOf<Rect?>(null)
        private set

    var gardenSourceBounds by mutableStateOf<Rect?>(null)
        private set

    fun captureCropBounds(bounds: Rect) {
        cropSourceBounds = bounds
    }

    fun captureGardenBounds(bounds: Rect) {
        gardenSourceBounds = bounds
    }

    fun clearCropBounds() {
        cropSourceBounds = null
    }

    fun clearGardenBounds() {
        gardenSourceBounds = null
    }
}

val LocalRecordCardMorphController = compositionLocalOf<RecordCardMorphController?> { null }

/**
 * GPU-only shared-element card-to-detail morph overlay driven by a single [graphicsLayer]
 * transform (zero per-frame layout re-measurement). Falls back cleanly to standard
 * [AnimatedVisibility] when the toggle is disabled, reduced motion is active, or no
 * source card bounds were captured (for example, opening a result from Global Search).
 */
@Composable
fun RecordCardMorphOverlay(
    visible: Boolean,
    sourceBounds: Rect?,
    skipAnimation: Boolean,
    fallbackEnter: EnterTransition,
    fallbackExit: ExitTransition,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Latch source bounds while closing so the shrink-back targets the tapped card cleanly,
    // while resetting to null immediately when opened without bounds (e.g. Global Search).
    var lastBounds by remember { mutableStateOf<Rect?>(null) }
    var lastVisible by remember { mutableStateOf(false) }
    if (visible && !lastVisible) {
        lastBounds = sourceBounds
    } else if (visible && sourceBounds != null) {
        lastBounds = sourceBounds
    }
    lastVisible = visible

    val activeBounds = if (visible) sourceBounds else lastBounds
    val useMorph = DisplayPreferences.sharedElementCardMorphEnabled &&
        !skipAnimation &&
        activeBounds != null

    if (!useMorph) {
        AnimatedVisibility(
            visible = visible,
            enter = fallbackEnter,
            exit = fallbackExit,
            modifier = modifier
        ) {
            content()
        }
        return
    }

    val progress = remember { Animatable(0f) }
    var fullSize by remember { mutableStateOf(IntSize.Zero) }
    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(visible) {
        if (visible) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.84f,
                    stiffness = 420f
                )
            )
        } else {
            progress.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.94f,
                    stiffness = 560f
                )
            )
            lastBounds = null
        }
    }

    val isMounted = visible || progress.value > 0.005f
    if (!isMounted) return

    val rect = activeBounds

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { fullSize = it }
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    overlayOrigin = coords.boundsInRoot().topLeft
                }
            }
    ) {
        // Soft dimmed scrim behind the morphing detail surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = progress.value.coerceIn(0f, 1f)
                }
                .background(Color.Black.copy(alpha = 0.38f))
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = progress.value.coerceIn(0f, 1f)
                    val fullW = fullSize.width.toFloat()
                    val fullH = fullSize.height.toFloat()
                    if (fullW > 0f && fullH > 0f) {
                        val localCenterX = rect.center.x - overlayOrigin.x
                        val localCenterY = rect.center.y - overlayOrigin.y
                        val startScaleX = (rect.width / fullW).coerceIn(0.25f, 1f)
                        val startScaleY = (rect.height / fullH).coerceIn(0.12f, 1f)
                        val deltaX = localCenterX - fullW * 0.5f
                        val deltaY = localCenterY - fullH * 0.5f

                        scaleX = lerp(startScaleX, 1f, p)
                        scaleY = lerp(startScaleY, 1f, p)
                        translationX = lerp(deltaX, 0f, p)
                        translationY = lerp(deltaY, 0f, p)
                        transformOrigin = TransformOrigin.Center
                        alpha = (p * 2.4f).coerceIn(0f, 1f)
                        val cornerDp = lerp(22f, 0f, p).dp
                        shape = RoundedCornerShape(cornerDp)
                        clip = p < 0.995f
                    } else {
                        alpha = 0f
                    }
                }
        ) {
            content()
        }
    }
}
