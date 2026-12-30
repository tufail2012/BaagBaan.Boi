package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Lightweight state holder allowing child screens (e.g., FarmerRecordsScreen)
 * to publish an optional contextual bottom bar that smoothly morphs out of the
 * persistent bottom navigation capsule via [BottomBarMorphHost].
 */
@Stable
class BottomBarMorphController {
    var expandedContent by mutableStateOf<(@Composable () -> Unit)?>(null)
        private set

    var expandedCornerRadiusDp by mutableFloatStateOf(22f)
        private set

    var ownerKey by mutableStateOf<Any?>(null)
        private set

    val isExpanded: Boolean
        get() = expandedContent != null

    fun setExpandedContent(
        owner: Any,
        cornerRadiusDp: Float = 22f,
        content: @Composable () -> Unit
    ) {
        ownerKey = owner
        expandedCornerRadiusDp = cornerRadiusDp.coerceAtLeast(0f)
        expandedContent = content
    }

    fun clearExpandedContent(owner: Any? = null) {
        if (owner == null || ownerKey == owner) {
            expandedContent = null
            ownerKey = null
        }
    }
}

val LocalBottomBarMorphController = compositionLocalOf<BottomBarMorphController?> { null }

private enum class BottomBarMorphSlot {
    COLLAPSED,
    EXPANDED
}

/**
 * Spring-driven SubcomposeLayout container that morphs width, height, and corner radius
 * between the persistent [collapsedContent] (AgriBottomNav) and an optional contextual
 * bar published on [controller], using a progressive blur dissolve on API 31+ and a
 * crisp alpha/scale cross-fade fallback on API 26-30.
 *
 * When resting in the collapsed state, [collapsedContent] is rendered with zero extra
 * alpha, scale, clip, or blur layers so bottom-bar gestures, glass refraction, and
 * Classic Pill dimensions remain 100% intact.
 */
@Composable
fun BottomBarMorphHost(
    controller: BottomBarMorphController,
    collapsedContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    collapsedCornerRadius: Dp = 32.dp
) {
    val context = LocalContext.current
    val activeExpanded = controller.expandedContent
    var lastExpandedContent by remember { mutableStateOf<(@Composable () -> Unit)?>(null) }
    var lastExpandedCornerDp by remember { mutableFloatStateOf(22f) }
    if (activeExpanded != null) {
        lastExpandedContent = activeExpanded
        lastExpandedCornerDp = controller.expandedCornerRadiusDp
    }

    val animateMorph = DisplayPreferences.animationsEnabled && !IosMotion.isReducedMotion(context)
    val rawProgress by animateFloatAsState(
        targetValue = if (activeExpanded != null) 1f else 0f,
        animationSpec = if (animateMorph) {
            spring(dampingRatio = 0.82f, stiffness = 360f)
        } else {
            snap()
        },
        label = "bottom_bar_morph_progress"
    )
    val t = rawProgress.coerceIn(0f, 1f)

    // Cleanly drop retained expanded composable once fully collapsed back.
    if (activeExpanded == null && t <= 0.001f && lastExpandedContent != null) {
        lastExpandedContent = null
    }

    // Fast path when fully collapsed: zero wrapper overhead, exact original hierarchy.
    if (activeExpanded == null && t <= 0.001f) {
        Box(modifier = modifier, contentAlignment = Alignment.BottomCenter) {
            collapsedContent()
        }
        return
    }

    // Fast path when fully expanded: render contextual bar cleanly without blur/clip overhead.
    val retainedExpanded = lastExpandedContent
    if (activeExpanded != null && t >= 0.999f) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            activeExpanded()
        }
        return
    }

    // Mid-transition progressive blur dissolve (API 31+) + alpha/scale cross-fade (all APIs).
    val blurPeak = if (animateMorph) sin(t * PI).toFloat().coerceIn(0f, 1f) else 0f
    val blurRadius = (6f * blurPeak).coerceAtLeast(0f).dp
    val useHardwareBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.25.dp

    val collapsedAlpha = (1f - t * 1.45f).coerceIn(0f, 1f)
    val collapsedScale = 0.96f + 0.04f * (1f - t)
    val expandedAlpha = ((t - 0.12f) / 0.88f).coerceIn(0f, 1f)
    val expandedScale = 0.96f + 0.04f * t

    val cornerDp = (
        collapsedCornerRadius.value + (lastExpandedCornerDp - collapsedCornerRadius.value) * t
        ).coerceAtLeast(0f).dp

    SubcomposeLayout(modifier = modifier) { constraints ->
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)

        val collapsedPlaceables = subcompose(BottomBarMorphSlot.COLLAPSED) {
            val layerMod = Modifier
                .graphicsLayer {
                    alpha = collapsedAlpha
                    scaleX = collapsedScale
                    scaleY = collapsedScale
                }
                .let { mod ->
                    if (useHardwareBlur) {
                        mod.blur(
                            radius = blurRadius,
                            edgeTreatment = BlurredEdgeTreatment.Unbounded
                        )
                    } else {
                        mod
                    }
                }
            Box(modifier = layerMod) {
                collapsedContent()
            }
        }.map { it.measure(looseConstraints) }

        val expandedPlaceables = if (retainedExpanded != null) {
            subcompose(BottomBarMorphSlot.EXPANDED) {
                val layerMod = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .graphicsLayer {
                        alpha = expandedAlpha
                        scaleX = expandedScale
                        scaleY = expandedScale
                    }
                    .clip(RoundedCornerShape(cornerDp))
                    .let { mod ->
                        if (useHardwareBlur) {
                            mod.blur(
                                radius = blurRadius,
                                edgeTreatment = BlurredEdgeTreatment.Unbounded
                            )
                        } else {
                            mod
                        }
                    }
                Box(modifier = layerMod, contentAlignment = Alignment.BottomCenter) {
                    retainedExpanded()
                }
            }.map { it.measure(looseConstraints) }
        } else {
            emptyList()
        }

        val collapsedW = collapsedPlaceables.maxOfOrNull { it.width } ?: 0
        val collapsedH = collapsedPlaceables.maxOfOrNull { it.height } ?: 0
        val expandedW = expandedPlaceables.maxOfOrNull { it.width } ?: collapsedW
        val expandedH = expandedPlaceables.maxOfOrNull { it.height } ?: collapsedH

        val layoutW = (collapsedW + (expandedW - collapsedW) * rawProgress)
            .roundToInt()
            .coerceIn(0, constraints.maxWidth.takeIf { it != Constraints.Infinity } ?: Int.MAX_VALUE)
        val layoutH = (collapsedH + (expandedH - collapsedH) * rawProgress)
            .roundToInt()
            .coerceIn(0, constraints.maxHeight.takeIf { it != Constraints.Infinity } ?: Int.MAX_VALUE)

        layout(layoutW, layoutH) {
            if (collapsedAlpha > 0.01f) {
                collapsedPlaceables.forEach { placeable ->
                    placeable.placeRelative(
                        x = (layoutW - placeable.width) / 2,
                        y = layoutH - placeable.height
                    )
                }
            }
            if (expandedAlpha > 0.01f) {
                expandedPlaceables.forEach { placeable ->
                    placeable.placeRelative(
                        x = (layoutW - placeable.width) / 2,
                        y = layoutH - placeable.height
                    )
                }
            }
        }
    }
}
