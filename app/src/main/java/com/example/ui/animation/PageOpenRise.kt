package com.example.ui.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayPreferences
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first

/**
 * After a bottom-nav tap lands on [page], that page drops from -24.dp into place
 * with a subtle elastic scaleY settle (0.96f -> 1.0f) using [IosMotion.IosCascadeSpring]
 * once the pager settles. Only the target page moves; swipes do not trigger it.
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
    val risePx = with(density) { (-24).dp.toPx() }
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
        progress.animateTo(1f, IosMotion.IosCascadeSpring)
    }

    return this.graphicsLayer {
        val p = progress.value
        translationY = risePx * (1f - p)
        scaleY = 0.96f + 0.04f * p
        transformOrigin = TransformOrigin.Center
    }
}
