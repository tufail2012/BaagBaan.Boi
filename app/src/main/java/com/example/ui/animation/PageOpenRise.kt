package com.example.ui.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayPreferences
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first

/**
 * After a bottom-nav tap lands on [page], that page settles cleanly from -8.dp into place
 * with a crisp spring (dampingRatio = 0.88f, stiffness = 560f) without scale distortion.
 * Only the target page moves; swipes do not trigger it.
 */
@Composable
fun Modifier.pageOpenRise(
    pagerState: PagerState,
    page: Int,
    navTarget: Int,
    navTick: Int
): Modifier {
    val context = LocalContext.current
    val density = LocalDensity.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val risePx = with(density) { (-8).dp.toPx() }
    val progress = remember { Animatable(1f) }

    LaunchedEffect(navTick) {
        if (navTick == 0) return@LaunchedEffect
        // Skip page open settle animation when global or page animations are disabled.
        if (page != navTarget || reduceMotion || !DisplayPreferences.animationsEnabled || !DisplayPreferences.pageAnimationsEnabled) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        snapshotFlow { pagerState.settledPage == page && !pagerState.isScrollInProgress }
            .filter { it }
            .first()
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.88f,
                stiffness = IosMotion.scaledStiffness(560f)
            )
        )
    }

    return this.graphicsLayer {
        translationY = risePx * (1f - progress.value)
    }
}
