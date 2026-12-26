package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.ui.AppThemeMode

/**
 * Shared overlay entry so pager-hosted screens can render their [FloatingLeafRefreshIndicator]
 * above a parent screen's floating top header without modifying backdrop hierarchies.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Stable
class FloatingRefreshEntry(
    val state: PullToRefreshState,
    initialRefreshing: Boolean
) {
    var isRefreshing by mutableStateOf(initialRefreshing)
}

@OptIn(ExperimentalMaterial3Api::class)
@Stable
class FloatingRefreshOverlayState {
    val entries = mutableStateListOf<FloatingRefreshEntry>()
}

val LocalFloatingRefreshOverlay = compositionLocalOf<FloatingRefreshOverlayState?> { null }

/**
 * Registers a screen's pull-to-refresh state with the enclosing [LocalFloatingRefreshOverlay] host
 * (if present) so the leaf badge draws above the parent's floating header.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterFloatingRefreshOverlay(
    state: PullToRefreshState,
    isRefreshing: Boolean
): Boolean {
    val host = LocalFloatingRefreshOverlay.current ?: return false
    val entry = remember(state) { FloatingRefreshEntry(state, isRefreshing) }
    entry.isRefreshing = isRefreshing
    DisposableEffect(host, entry) {
        host.entries.add(entry)
        onDispose {
            host.entries.remove(entry)
        }
    }
    return true
}

/**
 * High-performance, lightweight Branded Pull-to-Refresh container.
 *
 * Utilizes Material 3's native PullToRefreshBox with a clean, floating circular Eco/Leaf badge.
 * All translations, scale, and rotations are decoupled from the composition phase and driven
 * directly via draw-phase `Modifier.graphicsLayer` for stutter-free 60/120fps performance.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandedPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    themeMode: AppThemeMode? = null,
    state: PullToRefreshState = rememberPullToRefreshState(),
    showInternalIndicator: Boolean = true,
    indicatorTopOffset: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    if (!enabled) {
        Box(modifier = modifier) {
            content()
        }
        return
    }

    @Suppress("UNUSED_EXPRESSION")
    themeMode

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            if (showInternalIndicator) {
                FloatingLeafRefreshIndicator(
                    state = state,
                    isRefreshing = isRefreshing,
                    topOffset = indicatorTopOffset,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(100f)
                )
            }
        }
    ) {
        content()
    }
}

/**
 * Crisp floating circular badge hosting the Eco leaf indicator.
 * Renders cleanly above floating headers and status bars, with zero background animation ticks when idle.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingLeafRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    topOffset: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val spinningAngle = if (isRefreshing) {
        val infiniteTransition = rememberInfiniteTransition(label = "leaf_spin_transition")
        val angle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "leaf_rotation_angle"
        )
        angle
    } else {
        0f
    }

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val primaryColor = MaterialTheme.colorScheme.primary
    val badgeBgColor = when {
        isAmoled -> Color(0xFF121418).copy(alpha = 0.94f)
        isDark -> Color(0xFF1E222A).copy(alpha = 0.92f)
        else -> Color.White.copy(alpha = 0.92f)
    }
    val badgeBorderColor = when {
        isAmoled -> Color.White.copy(alpha = 0.16f)
        isDark -> Color.White.copy(alpha = 0.14f)
        else -> Color.Black.copy(alpha = 0.08f)
    }

    Box(
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 10.dp + topOffset)
            .zIndex(100f)
            .graphicsLayer {
                val fraction = state.distanceFraction.coerceIn(0f, 2f)
                val isVisible = isRefreshing || fraction > 0.05f

                alpha = if (!isVisible) {
                    0f
                } else if (isRefreshing) {
                    1f
                } else {
                    (fraction * 1.6f).coerceIn(0f, 1f)
                }

                val scale = if (isRefreshing) {
                    1.0f
                } else {
                    (0.45f + fraction * 0.55f).coerceIn(0.45f, 1.05f)
                }
                scaleX = scale
                scaleY = scale

                translationY = if (isRefreshing) {
                    28.dp.toPx()
                } else {
                    (fraction * 36.dp.toPx()).coerceAtMost(64.dp.toPx())
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            color = badgeBgColor,
            shadowElevation = if (isDark || isAmoled) 8.dp else 6.dp,
            border = BorderStroke(0.75.dp, badgeBorderColor)
        ) {
            Box(contentAlignment = Alignment.Center) {
                ThemedIcon(
                    imageVector = Icons.Default.Eco,
                    contentDescription = if (isRefreshing) "Refreshing..." else "Pull down to refresh",
                    tint = primaryColor,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            val fraction = state.distanceFraction.coerceIn(0f, 2f)
                            rotationZ = if (isRefreshing) {
                                spinningAngle
                            } else {
                                fraction * 220f
                            }
                        }
                )
            }
        }
    }
}
